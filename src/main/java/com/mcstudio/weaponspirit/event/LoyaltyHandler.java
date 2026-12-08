package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 「生命 + 忠诚」的武器回流。
 *
 *  - 被别的玩家拿走：每 2 秒检查主人是否在 16 格内，在就直接飞回主人物品栏（瞬间）；
 *  - 掉在地上（死亡掉落 / 被丢出）：一旦进入主人 24 格就**登记为“回手中”**，
 *    之后每 tick 朝主人加速飞行（失重、不被地面和摩擦拖住），靠近 1.5 格自动进背包。
 *    主人走远 / 下线 / 换维度就取消回手，恢复普通掉落物行为。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LoyaltyHandler {

    private static final String TAG_RETURNING = "life_returning";
    private static final int SCAN_INTERVAL_TICKS = 40;
    private static final double STOLEN_RANGE = 16.0D;
    private static final double DROP_RANGE = 24.0D;
    private static final double HOME_RANGE = 1.5D;
    private static final double GIVE_UP_RANGE = 64.0D;

    /** 正在回手的掉落物（按维度分桶），每 tick 只处理这几个实体，不做全服扫描。 */
    private static final Map<ResourceKey<Level>, Set<UUID>> RETURNING = new ConcurrentHashMap<>();
    /** 玩家死亡时刻（判断掉落物是不是「意外掉落」）。 */
    private static final Map<UUID, Long> LAST_DEATH = new ConcurrentHashMap<>();
    /** 死亡后多久内掉出来的东西算「意外掉落」。 */
    private static final long DEATH_DROP_WINDOW = 200L;

    private LoyaltyHandler() {
    }

    /**
     * 忠诚 = **原版 {@code minecraft:loyalty}**（不再是我们自己的同名附魔）。
     *
     * 顺手做老存档迁移：以前注册过 `weapon_spirit:loyalty`，那一版的武器 NBT 里存的是旧 id，
     * 不迁移的话这些武器会突然失去回流能力。
     */
    public static boolean hasLoyalty(ItemStack stack) {
        if (!LifeHelper.isLifeWeapon(stack)) {
            return false;
        }
        LifeHelper.migrateLegacyLoyalty(stack);
        if (EnchantmentHelper.getItemEnchantmentLevel(
                net.minecraft.world.item.enchantment.Enchantments.LOYALTY, stack) <= 0) {
            return false;
        }
        /*
         * 统一规则（用户要求）：**只有百杀觉醒后的武器才回手**。
         * 之前只有弓这边暗含了“觉醒后”的条件，剑/三叉戟只要带生命 + 忠诚就回手 —— 表现不一致。
         */
        return LifeHelper.isAwakened(stack);
    }

    // ------------------------------------------------------------------ 落地即登记

    /** 记下死亡时刻：死亡掉落也会带 thrower，只能靠时间窗口区分「主动丢」和「意外掉」。 */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onPlayerDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        LAST_DEATH.put(player.getUUID(), player.level().getGameTime());
    }

    @SubscribeEvent
    public static void onItemJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ItemEntity item)) {
            return;
        }
        if (hasLoyalty(item.getItem()) && LifeHelper.owner(item.getItem()) != null) {
            item.getPersistentData().putBoolean(TAG_RETURNING, true);
            stampCause(item);
            register(item);
        }
    }

    /**
     * 最常见的“回来”其实不是飞回来，而是主人走过去顺手捡起来 ——
     * 所以拾取时也要按登记的原因说一句（飞回主人物品栏那条路同样会说）。
     */
    @SubscribeEvent
    public static void onPickup(net.minecraftforge.event.entity.player.PlayerEvent.ItemPickupEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getStack();
        if (!hasLoyalty(stack)) {
            return;
        }
        UUID ownerId = LifeHelper.owner(stack);
        if (ownerId == null || !ownerId.equals(player.getUUID())) {
            return;
        }
        /*
         * **不**在这里发回手成就（用户第 52 期后明确要求）：自己走过去把武器捡起来属于正常拾取，
         * 不算“回手”。成就只在武器自己飞回背包时发（{@link #homeTowards}）。
         */
        ItemEntity source = event.getOriginalEntity();
        if (source == null || !source.getPersistentData().contains(LifeHelper.TAG_RETURN_CAUSE)) {
            return;
        }
        String cause = source.getPersistentData().getString(LifeHelper.TAG_RETURN_CAUSE);
        LifeEvents.say(player, stack, LifeHelper.returnCat(cause));
    }

    /** 登记时就把「为什么回来的」写进 NBT，回手时直接按它选台词。 */    private static void stampCause(ItemEntity item) {
        if (item.getPersistentData().contains(LifeHelper.TAG_RETURN_CAUSE)) {
            return;
        }
        UUID ownerId = LifeHelper.owner(item.getItem());
        long now = item.level().getGameTime();
        Long diedAt = ownerId == null ? null : LAST_DEATH.get(ownerId);
        boolean deathRecent = diedAt != null && now - diedAt <= DEATH_DROP_WINDOW;
        boolean thrownByOwner = ownerId != null && ownerId.equals(item.getOwner());
        item.getPersistentData().putString(LifeHelper.TAG_RETURN_CAUSE,
                LifeHelper.classifyReturn(deathRecent, thrownByOwner));
    }

    // ------------------------------------------------------------------ 每 tick 持续回手

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        Set<UUID> ids = RETURNING.get(level.dimension());
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (UUID id : Set.copyOf(ids)) {
            Entity entity = level.getEntity(id);
            if (!(entity instanceof ItemEntity item) || !item.isAlive()) {
                forget(level, id);
                continue;
            }
            if (!hasLoyalty(item.getItem())) {
                stopReturning(item);
                continue;
            }
            UUID ownerId = LifeHelper.owner(item.getItem());
            ServerPlayer owner = ownerId == null ? null : level.getServer().getPlayerList().getPlayer(ownerId);
            if (owner == null || !owner.isAlive() || owner.level() != level
                    || owner.distanceTo(item) > GIVE_UP_RANGE) {
                stopReturning(item); // 主人不在 / 跑太远：交回普通掉落物
                continue;
            }
            if (item.getAge() < LifeHelper.LOYALTY_RETURN_DELAY_TICKS) {
                continue; // 落地满 2 秒才起飞，之前这一步正常受重力下落
            }
            homeTowards(level, item, owner);
        }
    }

    /** 持续朝主人飞，靠近就进背包。 */
    private static void homeTowards(ServerLevel level, ItemEntity item, ServerPlayer owner) {
        Vec3 target = owner.getEyePosition().add(0.0D, -0.3D, 0.0D);
        Vec3 delta = target.subtract(item.position());
        double distance = delta.length();
        if (distance <= HOME_RANGE) {
            ItemStack stack = item.getItem().copy();
            if (stack.isEmpty()) {
                // 同一 tick 里被别的途径拿走/合并了：直接收尾，不发言
                item.discard();
                forget(level, item.getUUID());
                return;
            }
            // 关键：`Inventory.add` 会把传入的栈**消耗掉**（装完就 shrink 到 0）。
            // 先留一份副本专供台词/名字使用，否则回手提示会显示成「空气」（用户报的 bug）。
            ItemStack spoken = stack.copy();
            String cause = item.getPersistentData().contains(LifeHelper.TAG_RETURN_CAUSE)
                    ? item.getPersistentData().getString(LifeHelper.TAG_RETURN_CAUSE)
                    : LifeHelper.RETURN_LOST;
            item.discard();
            if (!owner.getInventory().add(stack)) {
                owner.drop(stack, false);
            }
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, owner.getX(), owner.getY() + 1.0D, owner.getZ(),
                    30, 0.5D, 0.7D, 0.5D, 0.2D);
            level.playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                    SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.9F, 1.2F);
            speakReturn(owner, spoken, cause);
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(owner, spoken, com.mcstudio.weaponspirit.util.AdvancementGrants.LOYALTY);
            forget(level, item.getUUID());
            return;
        }
        item.setNoGravity(true);
        item.setDeltaMovement(delta.normalize().scale(LifeHelper.homingSpeed(distance)));
        item.hasImpulse = true;
        item.hurtMarked = true;
        if (item.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, item.getX(), item.getY() + 0.3D, item.getZ(),
                    3, 0.12D, 0.12D, 0.12D, 0.01D);
        }
    }

    /**
     * 回手时的反馈。
     *
     * 觉醒的武器自己开口（人格台词）；**没觉醒**的武器也要给一条动作栏提示，
     * 否则玩家会以为“忠诚回手坏了”（第 7 期改成百杀觉醒后，新武器回手是静默的，就是这个现象）。
     */
    private static void speakReturn(net.minecraft.server.level.ServerPlayer owner, ItemStack stack, String cause) {
        if (LifeHelper.speechMuted(owner)) {
            return; // 发言频率 0 倍：动作栏这句也算台词，一起静音
        }
        if (LifeHelper.isAwakened(stack)) {
            LifeEvents.say(owner, stack, LifeHelper.returnCat(cause));
            return;
        }
        owner.displayClientMessage(Component.literal("「" + stack.getHoverName().getString() + com.mcstudio.weaponspirit.util.WsText.get("ui.LoyaltyHandler.237.1"))
                .withStyle(ChatFormatting.DARK_AQUA), true);
    }

    private static void stopReturning(ItemEntity item) {        item.getPersistentData().putBoolean(TAG_RETURNING, false);
        item.setNoGravity(false);
        if (item.level() instanceof ServerLevel level) {
            forget(level, item.getUUID());
        }
    }

    private static void register(ItemEntity item) {
        if (item.level() instanceof ServerLevel level) {
            RETURNING.computeIfAbsent(level.dimension(), key -> ConcurrentHashMap.newKeySet()).add(item.getUUID());
        }
    }

    private static void forget(ServerLevel level, UUID id) {
        Set<UUID> ids = RETURNING.get(level.dimension());
        if (ids != null) {
            ids.remove(id);
        }
    }

    // ------------------------------------------------------------------ 被别人拿走：低频扫描

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.level().isClientSide || player.tickCount % SCAN_INTERVAL_TICKS != 0) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        returnStolenWeapons(player, level);
        adoptDroppedWeapons(player, level);
    }

    /** 别人背包里的：主人靠近就飞回去。 */
    private static void returnStolenWeapons(ServerPlayer holder, ServerLevel level) {
        UUID holderId = holder.getUUID();
        for (int slot = 0; slot < holder.getInventory().getContainerSize(); slot++) {
            ItemStack stack = holder.getInventory().getItem(slot);
            if (!hasLoyalty(stack)) {
                continue;
            }
            UUID ownerId = LifeHelper.owner(stack);
            if (ownerId == null || ownerId.equals(holderId)) {
                continue;
            }
            ServerPlayer owner = holder.server.getPlayerList().getPlayer(ownerId);
            if (owner == null || owner.level() != level) {
                continue;
            }
            if (owner.distanceTo(holder) > STOLEN_RANGE) {
                continue;
            }
            ItemStack returned = stack.copy();
            // 同上：add() 会吃掉这个栈，台词要用副本
            ItemStack spoken = returned.copy();
            holder.getInventory().setItem(slot, ItemStack.EMPTY);
            if (!owner.getInventory().add(returned)) {
                owner.drop(returned, false);
            }
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, owner.getX(), owner.getY() + 1.0D, owner.getZ(),
                    40, 0.6D, 0.8D, 0.6D, 0.2D);
            level.playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                    SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.0F, 1.2F);
            speakReturn(owner, spoken, LifeHelper.RETURN_STOLEN);
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(owner, spoken, com.mcstudio.weaponspirit.util.AdvancementGrants.LOYALTY);
            holder.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LoyaltyHandler.310.0"))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** 地上的：主人进入 24 格就登记回手（之后由每 tick 的 homeTowards 持续拉回）。 */
    private static void adoptDroppedWeapons(ServerPlayer owner, ServerLevel level) {
        var items = level.getEntitiesOfClass(ItemEntity.class, owner.getBoundingBox().inflate(DROP_RANGE),
                entity -> entity.isAlive() && hasLoyalty(entity.getItem())
                        && owner.getUUID().equals(LifeHelper.owner(entity.getItem())));
        for (ItemEntity item : items) {
            if (!item.getPersistentData().getBoolean(TAG_RETURNING)) {
                item.getPersistentData().putBoolean(TAG_RETURNING, true);
            }
            stampCause(item);
            register(item);
        }
    }
}
