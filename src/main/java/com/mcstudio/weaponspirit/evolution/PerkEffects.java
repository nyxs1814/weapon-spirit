package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 词条的实际效果。
 *
 * 普通词条：坚韧、巨大化、巨人杀手、重力无视、阻力无视。
 * 传说词条：摄魂夺魄（删 AI）、无限制（setHealth 破限伤）、杀戮光环（自动攻击/自动锁头箭）、
 *          朗基努斯之枪（削减生命上限，归零强制死亡）。
 */
@Mod.EventBusSubscriber(modid = com.mcstudio.weaponspirit.LifeEnchant.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PerkEffects {



    /** 带「重力/阻力无视」的箭矢：记录修正比例。 */
    private record ArrowMod(double gravityCut, double dragCut) {
    }

    private static final Map<UUID, ArrowMod> ARROWS = new ConcurrentHashMap<>();

    // ------------------------------------------------------------------ 近战 / 通用命中

    /** 攻击命中：巨人杀手、摄魂夺魄、朗基努斯之枪。调用点在 LivingHurtEvent（玩家造成伤害）。 */
    public static void onPlayerDealtDamage(ServerPlayer player, ItemStack weapon, LivingEntity target,
                                           LivingHurtEvent event) {
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
            return;
        }
        float amount = event.getAmount();

        // 巨人杀手：附加目标最大生命的一定比例
        if (PerkSet.isEnabled(weapon, Perk.GIANT_SLAYER)) {
            double pct = PerkSet.total(weapon, Perk.GIANT_SLAYER);
            if (pct > 0.0D) {
                amount += (float) (target.getMaxHealth() * Math.min(0.05D, pct));
            }
        }

        // 摄魂夺魄：短暂清空 AI
        if (PerkSet.isEnabled(weapon, Perk.SOUL_SNATCH)) {
            double seconds = PerkSet.total(weapon, Perk.SOUL_SNATCH);
            if (seconds > 0.0D) {
                lockAi(target, (long) (Math.min(6.0D, seconds) * 20.0D));
            }
        }

        event.setAmount(Math.max(0.0F, amount));

        // 剑气：这次近战命中再打出一片范围伤害（不吃友军）
        if (PerkSet.isEnabled(weapon, Perk.SWORD_WAVE)
                && event.getSource().getDirectEntity() instanceof ServerPlayer) {
            double pct = PerkSet.total(weapon, Perk.SWORD_WAVE);
            int stacks = PerkSet.stacks(weapon, Perk.SWORD_WAVE);
            if (pct > 0.0D) {
                double radius = 2.5D + 1.0D * stacks;
                swordWave(player, target, (float) (event.getAmount() * pct), radius);
            }
        }

        // 朗基努斯之枪：削减生命上限
        if (PerkSet.isEnabled(weapon, Perk.LONGINUS)
                && !LifeRuntime.of(player).virtuePatienceFirstHitTargets.contains(target.getUUID())) {
            double pct = Math.min(0.20D, PerkSet.total(weapon, Perk.LONGINUS));
            if (pct > 0.0D) {
                if (LifeHelper.hasBloodLonginus(weapon)) {
                    // 染血的朗基努斯之枪：连创造模式与「伤害免疫」也能强行扣血
                    forceDamage(player, target, (float) (target.getMaxHealth() * pct));
                }
                pierceMaxHealth(player, target, (float) (target.getMaxHealth() * pct));
            }
        }
    }

    /** 无限制：伤害被上限压掉时，按比例用 setHealth 补回来。 */
    public static void applyBypass(ServerPlayer player, ItemStack weapon, LivingEntity target,
                                   float intended, float actual) {
        if (!PerkSet.isEnabled(weapon, Perk.BYPASS_LIMIT)) {
            return;
        }
        double ratio = PerkSet.multiplicative(weapon, Perk.BYPASS_LIMIT);
        if (ratio <= 0.0D || intended <= 0.0F) {
            return;
        }
        if (actual >= intended * 0.9F) {
            return; // 没被压，不需要强破
        }
        float missing = (float) ((intended - actual) * ratio);
        if (missing <= 0.25F) {
            return;
        }
        float floor = target instanceof ServerPlayer ? 1.0F : 0.0F;
        float next = Math.max(floor, target.getHealth() - missing);
        target.setHealth(next);
        if (next <= 0.0F && next + 1.0E-4F <= target.getHealth() && target.level() instanceof ServerLevel level
                && bloodFxAllowed(player)) {
            level.sendParticles(bloodDust(), target.getX(), target.getY() + 1.0D, target.getZ(),
                    16, 0.4D, 0.5D, 0.4D, 0.02D);
        }
    }

    /**
     * 染血朗基努斯之枪 · **对创造/无敌玩家**生效的入口。
     *
     * 为什么必须放在 `AttackEntityEvent`：玩家的 `hurt()` 会先判 `isInvulnerableTo`，
     * 创造模式直接 return，`LivingHurtEvent` 根本不会派发，之前那套「减生命上限」压根没跑
     * （用户实测：创造玩家连上限都不掉）。`Player.attack()` 一定会在伤害前触发本事件，
     * 所以我们在这里直接改属性/血量，绕开免疫。
     */
    /**
     * 把「被攻击的实体」解析成真正的 LivingEntity。
     *
     * 末影龙是特例：玩家打到的是 `EnderDragonPart`（部件，不是 LivingEntity），
     * 不映射回母体的话，染血之枪永远打不到龙（用户报的“无法彻底击杀”）。
     */
    public static LivingEntity resolveAttackTarget(net.minecraft.world.entity.Entity raw) {
        if (raw instanceof net.minecraft.world.entity.boss.EnderDragonPart part) {
            return part.parentMob;
        }
        return raw instanceof LivingEntity living ? living : null;
    }

    @SubscribeEvent
    public static void onAttackEntity(net.minecraftforge.event.entity.player.AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        LivingEntity target = resolveAttackTarget(event.getTarget());
        if (target == null || target == player) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.hasBloodLonginus(weapon)
                || !PerkSet.isEnabled(weapon, Perk.LONGINUS)) {
            return;
        }
        double pct = Math.min(0.20D, PerkSet.total(weapon, Perk.LONGINUS));
        if (pct <= 0.0D) {
            return;
        }

        boolean immune = target.isInvulnerableTo(player.damageSources().playerAttack(player));
        if (target instanceof ServerPlayer other && other.getAbilities().invulnerable) {
            immune = true;
        }
        // 末影龙特例：伤害走的是「部件」，`LivingHurtEvent` 那条链路可能完全收不到，
        // 所以哪怕是可受伤目标也在这里强制削上限（不然永远打不死，用户报的 bug）。
        boolean bossTarget = target instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon;
        if (!immune && !bossTarget) {
            return; // 普通目标走原来的 hurt 链路即可
        }

        if (SevenVirtues.active(weapon, Perk.VIRTUE_PATIENCE)
                && SevenVirtues.nextPatienceHit(player, weapon, target) == 1) {
            return; // This forced-damage entry bypasses hurt events, so protect its first hit here.
        }
        // 免疫目标：直接削生命上限（没有 2 点保护，可以真的压死）
        double amount = target.getMaxHealth() * pct;
        pierceMaxHealthForced(player, target, (float) Math.max(1.0D, amount));
    }

    /** 强制削生命上限：对玩家不保留 2 点下限，归零即死（专供染血之枪打免疫目标）。 */
    public static void pierceMaxHealthForced(ServerPlayer player, LivingEntity target, float amount) {
        var attribute = target.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null || amount <= 0.0F) {
            return;
        }
        double next = attribute.getBaseValue() - amount;
        if (next <= 0.0D) {
            attribute.setBaseValue(0.001D);
            target.setHealth(0.0F);
            target.die(target.damageSources().magic());
        } else {
            attribute.setBaseValue(next);
            if (target.getHealth() > next) {
                target.setHealth((float) next);
            }
        }
        if (target.level() instanceof ServerLevel level) {
            if (bloodFxAllowed(player)) {
                level.sendParticles(bloodDust(), target.getX(), target.getY() + 1.0D, target.getZ(),
                        36, 0.5D, 0.7D, 0.5D, 0.04D);
            }
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.7F, 1.3F);
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        com.mcstudio.weaponspirit.util.WsText.get("ui.PerkEffects.211.0") + String.format(java.util.Locale.ROOT, "%.1f",
                                Math.max(0.0D, attribute.getBaseValue())))
                .withStyle(net.minecraft.ChatFormatting.DARK_RED), true);
    }

    /** 朗基努斯：削减生命上限；归零或负数时强制死亡（玩家保留 2 点上限，不直接处决）。 */
    public static void pierceMaxHealth(ServerPlayer player, LivingEntity target, float amount) {
        var attribute = target.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) {
            return;
        }
        double base = attribute.getBaseValue();
        double next = base - amount;
        if (target instanceof ServerPlayer other) {
            // 玩家：最多压到 2 点，不直接处决，但会造成实质压制
            next = Math.max(2.0D, next);
            attribute.setBaseValue(next);
            if (target.getHealth() > next) {
                target.setHealth((float) next);
            }
            return;
        }
        if (next <= 0.0D) {
            attribute.setBaseValue(0.001D);
            target.setHealth(0.0F);
            target.die(target.damageSources().magic());
            if (target.level() instanceof ServerLevel level) {
                if (bloodFxAllowed(player)) {
                    level.sendParticles(bloodDust(), target.getX(), target.getY() + 1.0D, target.getZ(),
                            48, 0.6D, 0.8D, 0.6D, 0.05D);
                }
                level.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.WITHER_DEATH, SoundSource.PLAYERS, 0.6F, 1.4F);
            }
            return;
        }
        attribute.setBaseValue(next);
        if (target.getHealth() > next) {
            target.setHealth((float) next);
        }
    }

    /** 摄魂夺魄的 AI 锁定标记（写在实体自己的持久数据里，子体会继承同一个到期时间）。 */
    public static final String TAG_AI_LOCK_UNTIL = "ws_ai_lock_until";

    /**
     * 摄魂夺魄：短暂清空 AI。
     *
     * 第 37 期修法：到期时间写在**实体自己的持久数据**里，由实体 tick 自己恢复。
     * 之前用「全局表 + 强引用」，史莱姆类生物把母体的 NBT（含 NoAI）复制给子体时，
     * 子体继承了 noAi 却不在表里，于是永久失去 AI（用户报的 bug）。
     * 现在子体身上也带着同一个到期时间，到点会一起恢复。
     */
    public static void lockAi(LivingEntity target, long ticks) {
        if (ticks <= 0L || !(target.level() instanceof ServerLevel)
                || !(target instanceof net.minecraft.world.entity.Mob mob)) {
            return;
        }
        mob.setNoAi(true);
        target = mob;
        long until = target.level().getGameTime() + ticks;
        target.getPersistentData().putLong(TAG_AI_LOCK_UNTIL, until);
        if (target.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + 1.2D, target.getZ(),
                    24, 0.4D, 0.6D, 0.4D, 0.02D);
        }
    }

    // ------------------------------------------------------------------ 箭矢

    /** 玩家射出的箭：按词条记录重力/阻力修正。 */
    @SubscribeEvent
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof AbstractArrow arrow)) {
            return;
        }
        if (!(arrow.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        if (arrow.getPersistentData().getBoolean("ws_kill_aura_arrow")) return;
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon)) {
            return;
        }
        double gravityCut = (PerkSet.isEnabled(weapon, Perk.LOW_GRAVITY)
                ? Math.min(0.75D, PerkSet.total(weapon, Perk.LOW_GRAVITY)) : 0.0D)
                + (PerkSet.isEnabled(weapon, Perk.SWIFT)
                ? Math.min(0.6D, PerkSet.total(weapon, Perk.SWIFT)) : 0.0D);
        gravityCut = Math.min(0.85D, gravityCut);
        double dragCut = PerkSet.isEnabled(weapon, Perk.NO_DRAG)
                ? Math.min(0.75D, PerkSet.total(weapon, Perk.NO_DRAG)) : 0.0D;
        if (gravityCut > 0.0D || dragCut > 0.0D) {
            ARROWS.put(arrow.getUUID(), new ArrowMod(gravityCut, dragCut));
        }
    }

    /** 每 tick 修正箭矢：抵消部分重力、补回部分速度衰减。 */
    public static void tickArrows(ServerLevel level, long now) {
        if (ARROWS.isEmpty()) {
            return;
        }
        for (Map.Entry<UUID, ArrowMod> entry : new java.util.HashMap<>(ARROWS).entrySet()) {
            var entity = level.getEntity(entry.getKey());
            if (!(entity instanceof AbstractArrow arrow) || !arrow.isAlive()) {
                ARROWS.remove(entry.getKey());
                continue;
            }
            Vec3 motion = arrow.getDeltaMovement();
            ArrowMod mod = entry.getValue();
            double gravityCut = mod.gravityCut();
            double dragCut = mod.dragCut();
            if (gravityCut > 0.0D) {
                // 抵消一部分重力（原版每 tick -0.05）
                motion = motion.add(0.0D, 0.05D * gravityCut, 0.0D);
            }
            if (dragCut > 0.0D && motion.lengthSqr() > 1.0E-6D) {
                // 补回被空气阻力吃掉的速度（原版每 tick ×0.99）
                motion = motion.scale(1.0D + 0.01D * dragCut);
            }
            arrow.setDeltaMovement(motion);
            arrow.hurtMarked = true;
            if (arrow.getPersistentData().getBoolean("ws_kill_aura_arrow")) {
                com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info("[KILL_AURA_TRACE][SERVER][TICK] tick={} id={} pos={} motion={} speed={} owner={} onGround={} removed={} bbox={}",
                        now, arrow.getUUID(), arrow.position(), arrow.getDeltaMovement(), arrow.getDeltaMovement().length(),
                        arrow.getOwner() == null ? "null" : arrow.getOwner().getUUID(), arrow.onGround(),
                        arrow.isRemoved(), arrow.getBoundingBox());
                com.mcstudio.weaponspirit.dev.LifeProbe.logThrottled("ka:" + arrow.getUUID(), 50L, "KILL_AURA", "SERVER TICK tick=%d id=%s pos=%s motion=%s speed=%.4f owner=%s onGround=%s inGround=%s removed=%s bbox=%s",
                        now, arrow.getUUID(), arrow.position(), arrow.getDeltaMovement(), arrow.getDeltaMovement().length(),
                        arrow.getOwner() == null ? "null" : arrow.getOwner().getUUID(), arrow.onGround(),
                        arrow.isRemoved(), arrow.getBoundingBox());
            }
        }
    }

    // ------------------------------------------------------------------ 每 tick 维护

    public static void tick(ServerLevel level, long now) {
        tickArrows(level, now);
        tickSplitCleanup(level, now);
    }

    /** 待清扫的「刚死不久的锁定生物」：史莱姆类分裂出来的子体会继承 NoAI，需要兜底清一次。 */
    private record SplitCleanup(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                                net.minecraft.world.phys.Vec3 pos, net.minecraft.world.entity.EntityType<?> type,
                                long untilTick) {
    }

    private static final List<SplitCleanup> SPLIT_CLEANUPS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * 摄魂夺魄把目标冻住后，目标**死亡时**要先把自己的 `NoAI` 清掉。
     *
     * 原版 `Slime#remove` 在分裂时会执行 `slime.setNoAi(noAiAtDeath)`——
     * 也就是把母体临死那一刻的 NoAI **显式复制**给每个子体，而且不会复制我们的持久标签。
     * 所以子体会带着 NoAi=1 出生、身上又没有到期时间，永远站着不动（用户实测的现象）。
     * 这里在死亡事件里先复位母体，再登记一次短时清扫，处理已经被复制出来的子体。
     */
    @SubscribeEvent
    public static void onLivingDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.Mob mob)
                || mob.level().isClientSide) {
            return;
        }
        var data = mob.getPersistentData();
        if (!data.contains(TAG_AI_LOCK_UNTIL)) {
            return;
        }
        data.remove(TAG_AI_LOCK_UNTIL);
        mob.setNoAi(false); // 让接下来分裂出的子体复制到 false
        SPLIT_CLEANUPS.add(new SplitCleanup(mob.level().dimension(), mob.position(), mob.getType(),
                mob.level().getGameTime() + 20L));
    }

    /** 清扫：刚分裂出来的同类型子体若还是 NoAi，立刻放开（只碰 12 tick 内的新实体）。 */
    private static void tickSplitCleanup(ServerLevel level, long now) {
        if (SPLIT_CLEANUPS.isEmpty()) {
            return;
        }
        for (SplitCleanup cleanup : SPLIT_CLEANUPS) {
            if (now > cleanup.untilTick()) {
                SPLIT_CLEANUPS.remove(cleanup);
                continue;
            }
            if (!cleanup.dimension().equals(level.dimension())) {
                continue;
            }
            for (net.minecraft.world.entity.Mob child : level.getEntitiesOfClass(
                    net.minecraft.world.entity.Mob.class,
                    new net.minecraft.world.phys.AABB(cleanup.pos(), cleanup.pos()).inflate(8.0D),
                    e -> e.getType() == cleanup.type() && e.isNoAi() && e.tickCount <= 12)) {
                child.setNoAi(false);
            }
        }
    }

    /**
     * 摄魂夺魄的 AI 复位：任何带着 {@link #TAG_AI_LOCK_UNTIL} 的生物到点都会自己恢复。
     * 史莱姆 / 岩浆怪这类「母体死亡生成子体」的生物，子体会复制母体的持久数据，
     * 因此也会在同一时刻恢复，不会永久失去 AI。
     */
    @SubscribeEvent
    public static void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        if (entity instanceof net.minecraft.world.entity.Mob carrier) {
            ItemStack main = carrier.getMainHandItem();
            ItemStack off = carrier.getOffhandItem();
            ItemStack bound = SevenVirtues.active(main, Perk.VIRTUE_CHASTITY) ? main
                    : SevenVirtues.active(off, Perk.VIRTUE_CHASTITY) ? off : ItemStack.EMPTY;
            if (!bound.isEmpty()) {
                UUID owner = LifeHelper.owner(bound);
                if (owner != null && (carrier.getTarget() == null
                        || !(carrier.getTarget() instanceof ServerPlayer targetPlayer)
                        || !owner.equals(targetPlayer.getUUID()))) {
                    carrier.setItemSlot(bound == main
                            ? net.minecraft.world.entity.EquipmentSlot.MAINHAND
                            : net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                    if (carrier.level() instanceof ServerLevel server) {
                        net.minecraft.world.entity.item.ItemEntity dropped = new net.minecraft.world.entity.item.ItemEntity(
                                server, carrier.getX(), carrier.getY(), carrier.getZ(), bound.copy());
                        server.addFreshEntity(dropped);
                    }
                }
            }
        }
        if (!(entity instanceof net.minecraft.world.entity.Mob mob)) {
            return;
        }
        var data = mob.getPersistentData();
        if (!data.contains(TAG_AI_LOCK_UNTIL)) {
            return;
        }
        if (mob.level().getGameTime() >= data.getLong(TAG_AI_LOCK_UNTIL)) {
            mob.setNoAi(false);
            data.remove(TAG_AI_LOCK_UNTIL);
        }
    }

    /** 击杀结算：饕宴（按目标最大生命回饱食度/饱和度）。 */
    public static void onKill(ServerPlayer player, ItemStack weapon, LivingEntity victim) {
        if (!LifeHelper.isLifeWeapon(weapon) || !PerkSet.isEnabled(weapon, Perk.FEAST)) {
            return;
        }
        double ratio = PerkSet.total(weapon, Perk.FEAST);
        if (ratio <= 0.0D) {
            return;
        }
        float food = (float) Math.min(20.0D, victim.getMaxHealth() * ratio);
        if (food <= 0.0F) {
            return;
        }
        player.getFoodData().eat((int) Math.ceil(food), food * 0.5F);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.6F, 1.0F);
    }

    /** 攻击距离加成：由 LifeEvents 在手持切换时套用。 */
    public static void applyReach(ServerPlayer player, ItemStack weapon) {
        var reach = player.getAttribute(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get());
        if (reach == null) {
            return;
        }
        UUID id = UUID.fromString("3f2b1c4d-5e6f-4a7b-8c9d-0e1f2a3b4c5d");
        reach.removeModifier(id);
        if (!LifeHelper.isLifeWeapon(weapon) || !PerkSet.isEnabled(weapon, Perk.REACH)) {
            return;
        }
        double pct = PerkSet.multiplicative(weapon, Perk.REACH);
        if (pct > 0.0D) {
            reach.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    id, "life_reach", pct, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    /** 杀戮光环：拿在手里自动攻击 / 自动放箭。 */
    public static void killAura(ServerPlayer player, ItemStack weapon) {
        // Guard this entry independently from the generic rapid-fire toggle.
        if (!LifeHelper.isLifeWeapon(weapon) || PerkSet.stacks(weapon, Perk.KILL_AURA) <= 0
                || !PerkSet.isEnabled(weapon, Perk.KILL_AURA)) {
            return;
        }
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        if (now < state.nextMeleeTick) {
            return;
        }
        if (weapon.getItem() instanceof net.minecraft.world.item.BowItem) {
            LivingEntity target = UltimateManager.lockOnTarget(player, 32.0D);
            if (target == null) {
                return;
            }
            if (!(player.level() instanceof ServerLevel level)) {
                return;
            }
            AbstractArrow arrow = new KillAuraArrow(level, player);
            Vec3 spawnDirection = player.getLookAngle().normalize();
            arrow.setPos(player.getEyePosition().add(spawnDirection.scale(player.getBbWidth() * 0.5D + 0.35D)));
            /*
             * 以前是「朝目标 + 固定上抬 0.15」，那是按原版重力拍的常数。
             * 一旦这把弓有「无视重力 / 神速」，下坠变小，固定的上抬就会把箭送到目标头顶。
             * 现在按**实际重力**算下坠补偿：t ≈ 水平距离 / 初速，drop = ½·g·t²。
             */
            Vec3 dir = auraAimDirection(player, target, 3.0F, auraGravityCut(weapon));
            arrow.shoot(dir.x, dir.y, dir.z, 3.0F, 0.0F);
            arrow.setBaseDamage(Math.max(2.0D, player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.35D));
            arrow.getPersistentData().putBoolean("ws_kill_aura_arrow", true);
            arrow.getPersistentData().putUUID("ws_kill_aura_owner", player.getUUID());
            com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info("[KILL_AURA_TRACE][SERVER][SPAWN] dim={} tick={} id={} owner={} pos={} motion={} target={} targetPos={} speed={} box={}",
                    level.dimension().location(), now, arrow.getUUID(), player.getUUID(), arrow.position(),
                    arrow.getDeltaMovement(), target.getUUID(), target.position(), arrow.getDeltaMovement().length(),
                    arrow.getBoundingBox());
            com.mcstudio.weaponspirit.dev.LifeProbe.log("KILL_AURA", "SERVER SPAWN dim=%s tick=%d id=%s owner=%s pos=%s motion=%s target=%s targetPos=%s speed=%.4f box=%s",
                    level.dimension().location(), now, arrow.getUUID(), player.getUUID(), arrow.position(),
                    arrow.getDeltaMovement(), target.getUUID(), target.position(), arrow.getDeltaMovement().length(), arrow.getBoundingBox());
            level.addFreshEntity(arrow);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.8F, 1.2F);
            state.nextMeleeTick = now + 20L;
            return;
        }
        LivingEntity target = nearestEnemy(player, 4.0D + PerkSet.total(weapon, Perk.REACH) * 3.0D);
        if (target == null) {
            return;
        }
        int interval = LifeHelper.meleeIntervalTicks(player.getAttributeValue(Attributes.ATTACK_SPEED));
        state.nextMeleeTick = now + interval;
        player.attack(target);
        player.resetAttackStrengthTicker();
    }

    /** 杀戮光环的弓箭：按实际重力做的下坠补偿（越近越不该抬）。 */
    static Vec3 auraAimDirection(ServerPlayer player, LivingEntity target, double speed, double gravityCut) {
        Vec3 start = player.getEyePosition();
        Vec3 to = target.getEyePosition().subtract(start);
        double horizontal = Math.hypot(to.x, to.z);
        // 原版箭矢每 tick 下坠 0.05，词条按比例削减
        double gravity = 0.05D * (1.0D - Math.max(0.0D, Math.min(0.85D, gravityCut)));
        double flightTicks = speed <= 0.0D ? 0.0D : horizontal / speed;
        double drop = 0.5D * gravity * flightTicks * flightTicks;
        return new Vec3(to.x, to.y + drop, to.z).normalize();
    }

    /** 这把武器对箭矢重力的削减比例（与 onArrowJoin 的算法保持一致）。 */
    static double auraGravityCut(ItemStack weapon) {
        double cut = (PerkSet.isEnabled(weapon, Perk.LOW_GRAVITY)
                ? Math.min(0.75D, PerkSet.total(weapon, Perk.LOW_GRAVITY)) : 0.0D)
                + (PerkSet.isEnabled(weapon, Perk.SWIFT)
                ? Math.min(0.6D, PerkSet.total(weapon, Perk.SWIFT)) : 0.0D);
        return Math.min(0.85D, cut);
    }

    private static LivingEntity nearestEnemy(ServerPlayer player, double radius) {
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                e -> e != player                       // ★ 必须先排掉自己：isAlliedTo(自己) 在无队伍时是 false，
                        //   之前就是这样把施法者当成了“最近的敌人”，杀戮光环把自己打死了（用户报的 bug）
                        && e.isAlive() && !e.isSpectator()
                        && !e.isAlliedTo(player)
                        && !(e instanceof net.minecraft.world.entity.OwnableEntity ownable
                        && player.getUUID().equals(ownable.getOwnerUUID())))) {
            double distance = candidate.distanceTo(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private PerkEffects() {
    }

    /** 每 tick：箭矢修正 + AI 恢复。 */
    @SubscribeEvent
    public static void onLevelTick(net.minecraftforge.event.TickEvent.LevelTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        if (event.level instanceof ServerLevel level) {
            tick(level, level.getGameTime());
        }
    }

    /** 玩家造成伤害时挂词条（巨人杀手 / 摄魂 / 朗基努斯）。 */
    @SubscribeEvent
    public static void onDealtDamage(LivingHurtEvent event) {
        // 我们自己追加伤害时触发的事件，直接忽略（否则无限递归 / 双倍结算）
        if (IN_HANDLER.get() || LifeEvents.applyingSecondaryDamage()
                || com.mcstudio.weaponspirit.evolution.SevenSins.inTrueDamage()
                || LifeEvents.isEndCrystalExplosion(event.getSource())) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
            return;
        }
        LivingEntity target = event.getEntity();
        com.mcstudio.weaponspirit.event.LifeEvents.applyVirtueDamage(event, player, weapon);
        if (event.isCanceled()) return;
        /*
         * 七大罪 · 嫉妒：目标最大生命更高 → 追加真实伤害；更低 → 按差距削减。
         * 放在最前面，后面的其它词条按调整后的数值继续算。
         */
        float[] envy = com.mcstudio.weaponspirit.evolution.SevenSins.envySplit(
                weapon, player, target, event.getAmount());
        event.setAmount(envy[0]);
        if (envy[1] > 0.0F) {
            // 追加的那一段是真伤：走原版虚空伤害，护甲/抗性都吃不到
            boolean outer = IN_HANDLER.get();
            IN_HANDLER.set(Boolean.TRUE);
            try {
                com.mcstudio.weaponspirit.evolution.SevenSins.trueDamage(player, target, envy[1]);
            } finally {
                IN_HANDLER.set(outer);
            }
        }
        INTENDED.put(target.getUUID(), event.getAmount());
        onPlayerDealtDamage(player, weapon, target, event);
    }

    /** 伤害被上限压掉时用 setHealth 强破（「无限制」）。 */
    @SubscribeEvent
    public static void onDamageApplied(net.minecraftforge.event.entity.living.LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (event.getSource().getEntity() instanceof ServerPlayer attacker) {
            var patience = com.mcstudio.weaponspirit.util.LifeRuntime.of(attacker);
            if (patience.virtuePatienceFirstHitTargets.contains(target.getUUID())) {
                if (!IN_HANDLER.get() && !SevenSins.inTrueDamage())
                    patience.virtuePatienceFirstHitTargets.remove(target.getUUID());
                event.setAmount(Math.min(event.getAmount(), Math.max(0.0F, target.getHealth() - 1.0F)));
                INTENDED.remove(target.getUUID());
                return; // A bypass perk must not turn the protected first hit into a kill.
            }
        }
        if (IN_HANDLER.get()) return;
        Float intended = INTENDED.remove(target.getUUID());
        if (intended == null || !(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
            return;
        }
        applyBypass(player, weapon, target, intended, event.getAmount());
    }

    private static final Map<UUID, Float> INTENDED = new ConcurrentHashMap<>();

    /**
     * 重入护栏。
     *
     * 我们的技能会在 LivingHurtEvent 里再调用 hurt() 追加伤害（剑气、爆炸、朗基努斯强制伤害……），
     * 而 hurt() 会再次触发 LivingHurtEvent —— 不加护栏就是无限递归，最终 StackOverflowError 崩服。
     * 客户端/服务端可能在不同线程触发事件，所以用 ThreadLocal 而不是普通布尔字段。
     */
    private static final ThreadLocal<Boolean> IN_HANDLER = ThreadLocal.withInitial(() -> Boolean.FALSE);

    /** 被染血之枪命中后，禁止回血的截止时间（实体 UUID → gameTime）。 */
    private static final Map<UUID, Long> HEAL_LOCK = new ConcurrentHashMap<>();

    public static void lockHealing(LivingEntity target, int ticks) {
        long until = target.level().getGameTime() + Math.max(0, ticks);
        HEAL_LOCK.put(target.getUUID(), until);
    }

    public static boolean healingLocked(LivingEntity target) {
        Long until = HEAL_LOCK.get(target.getUUID());
        if (until == null) {
            return false;
        }
        if (target.level().getGameTime() > until || !target.isAlive()) {
            HEAL_LOCK.remove(target.getUUID());
            return false;
        }
        return true;
    }

    /**
     * 空挥剑气（词条 sword_wave）：挥空也能打出一道**单体小剑气**。
     *
     * <p>形状取前方一个窄锥（长 {@link #AIR_WAVE_LENGTH}、半宽 {@link #AIR_WAVE_HALF_WIDTH}），
     * 伤害 = 攻击力 × 词条百分比（与命中版同源），内置 {@link #AIR_WAVE_COOLDOWN} 冷却防止刷伤害。</p>
     *
     * <p>**表现层**走 {@link #broadcastSlash}：左右交替的半月光刃，不再撒原版粒子。
     * 伤害有冷却，特效只受 {@link #WAVE_VISUAL_COOLDOWN} 限制——所以“每一次挥砍都能看见剑气”，
     * 但同一把刀不会因为连点而在同一次伤害窗口里叠出一堆特效。</p>
     */
    public static void airSwordWave(ServerPlayer player) {
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon) || !PerkSet.isEnabled(weapon, Perk.SWORD_WAVE)) {
            return;
        }
        double pct = PerkSet.total(weapon, Perk.SWORD_WAVE);
        if (pct <= 0.0D || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        com.mcstudio.weaponspirit.util.LifeRuntime.State state =
                com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        // 特效先发（挥空这一刀本身就该看见剑气），伤害再按冷却结算
        broadcastSlash(player, LifeHelper.personaOrCold(weapon), now, (float) AIR_WAVE_LENGTH);
        if (now < state.nextSwordWaveTick) {
            return;
        }
        state.nextSwordWaveTick = now + AIR_WAVE_COOLDOWN;

        float damage = (float) (player.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * pct);
        sweepCone(player, damage, AIR_WAVE_LENGTH, AIR_WAVE_HALF_WIDTH);
    }

    /**
     * 扇形剑气伤害（空挥词条与怠惰蓄力共用）。
     *
     * @param length    长度（格）
     * @param halfWidth 半宽（格）
     */
    private static void sweepCone(ServerPlayer player, float damage, double length, double halfWidth) {
        if (!(player.level() instanceof ServerLevel level) || damage <= 0.0F) {
            return;
        }
        Vec3 look = player.getLookAngle().normalize();
        boolean outer = IN_HANDLER.get();
        IN_HANDLER.set(Boolean.TRUE);
        try {
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(length + 1.0D),
                    e -> e.isAlive() && !e.isSpectator() && !isFriendly(player, e))) {
                Vec3 to = victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D)
                        .subtract(player.getEyePosition());
                double forward = to.dot(look);
                if (forward < 0.0D || forward > length) {
                    continue;
                }
                Vec3 lateral = to.subtract(look.scale(forward));
                if (lateral.length() > halfWidth + victim.getBbWidth() * 0.5D) {
                    continue;
                }
                LifeEvents.applyVirtueSecondaryDamage(player, victim, damage);
            }
        } finally {
            IN_HANDLER.set(outer);
        }
    }

    /**
     * 怠惰蓄势的剑气：**不要求**武器带「剑气」词条，伤害按攻击力 × 倍率结算，
     * 长度与半宽一起按 {@code scale} 放大（半蓄力 5 倍、满蓄力 10 倍）。
     *
     * @param scale 大小与射程倍率
     */
    public static void sinSwordWave(ServerPlayer player, double scale) {
        sinSwordWave(player, scale, 0.0D);
    }

    /**
     * @param slothBonus 蓄势的伤害加成（0~6.66），**必须在消耗之前取好**
     */
    public static void sinSwordWave(ServerPlayer player, double scale, double slothBonus) {
        if (!(player.level() instanceof ServerLevel level) || scale <= 0.0D) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        double pct = PerkSet.total(weapon, Perk.SWORD_WAVE);
        if (pct <= 0.0D) {
            pct = 0.6D;      // 没有剑气词条也照样打出，取词条区间上限作为默认倍率
        }
        long now = level.getGameTime();
        // 十字剑气：从玩家视角看是一个大 X
        broadcastSlash(player, LifeHelper.personaOrCold(weapon), now,
                (float) (AIR_WAVE_LENGTH * scale), true);
        float damage = (float) (player.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                * pct * scale * 0.35D * (1.0D + Math.max(0.0D, slothBonus)));
        sweepCone(player, damage, AIR_WAVE_LENGTH * scale, AIR_WAVE_HALF_WIDTH * scale);
    }

    /** 空挥剑气的长度（格）。翻倍增强：4.5 → 9.0。 */
    public static final double AIR_WAVE_LENGTH = 9.0D;
    /** 空挥剑气的半宽（格）。跟着长度一起放大，否则会变成一根针。 */
    public static final double AIR_WAVE_HALF_WIDTH = 2.2D;
    /** 空挥剑气的内置冷却（tick）。 */
    public static final long AIR_WAVE_COOLDOWN = 8L;

    /** 剑气特效的最小间隔（tick）：0.15 秒，保证“每挥一刀都有”，又不至于连点时糊成一片。 */
    public static final long WAVE_VISUAL_COOLDOWN = 3L;

    /**
     * 广播一道**左右交替的半月光刃**给附近客户端（含自己）。
     *
     * <p>左右由服务端轮换并写进包里，所以所有客户端看到的方向一致。
     * 纯表现层：不结算伤害、不碰方块，客户端关掉屏幕特效时也不会画。</p>
     *
     * @param length 剑气长度（格），决定光刃推进多远、扩散多大
     */
    private static void broadcastSlash(ServerPlayer player, LifePersona persona, long now, float length) {
        broadcastSlash(player, persona, now, length, false);
    }

    private static void broadcastSlash(ServerPlayer player, LifePersona persona, long now, float length,
                                       boolean cross) {
        com.mcstudio.weaponspirit.util.LifeRuntime.State state =
                com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
        if (now < state.nextWaveVisualTick) {
            return;
        }
        state.nextWaveVisualTick = now + WAVE_VISUAL_COOLDOWN;

        boolean fromRight = state.waveFromRight;
        state.waveFromRight = !fromRight;   // 下一次换另一边

        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition().subtract(0.0D, 0.15D, 0.0D);
        com.mcstudio.weaponspirit.net.LifeNetwork.sendSwordWave(player,
                origin.x, origin.y, origin.z,
                (float) look.x, (float) look.y, (float) look.z, cross,
                fromRight, persona.ordinal(), length);
        player.level().playSound(null, origin.x, origin.y, origin.z,
                net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.45F, 1.35F);
    }

    /** 供测试/排查：这支箭被登记的重力削减比例（0 = 没登记）。 */
    public static double gravityCutFor(net.minecraft.world.entity.projectile.AbstractArrow arrow) {
        ArrowMod mod = ARROWS.get(arrow.getUUID());
        return mod == null ? 0.0D : mod.gravityCut();
    }

    /** 供测试/排查：这支箭被登记的阻力削减比例（0 = 没登记）。 */
    public static double dragCutFor(net.minecraft.world.entity.projectile.AbstractArrow arrow) {
        ArrowMod mod = ARROWS.get(arrow.getUUID());
        return mod == null ? 0.0D : mod.dragCut();
    }

    /** 剑气：以目标为中心，对附近非友军造成一次范围伤害。 */
    public static void swordWave(ServerPlayer player, LivingEntity center, float damage, double radius) {
        boolean outer = IN_HANDLER.get();
        IN_HANDLER.set(Boolean.TRUE);
        try {
        if (!(center.level() instanceof ServerLevel level) || damage <= 0.0F) {
            return;
        }
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                center.getBoundingBox().inflate(radius),
                e -> e.isAlive() && !e.isSpectator() && !isFriendly(player, e))) {
            LifeEvents.applyVirtueSecondaryDamage(player, victim, damage);
        }
        // 表现层：命中这一刀同样甩出一道半月光刃（不再用原版 SWEEP_ATTACK 粒子）
        broadcastSlash(player, LifeHelper.personaOrCold(player.getMainHandItem()),
                level.getGameTime(), (float) radius * 2.0F);
        } finally {
            IN_HANDLER.set(outer);
        }
    }


    /** 爆炸箭：落点炸开一片区域伤害（无友军伤害）。 */
    public static void explode(ServerPlayer player, Vec3 center, float damage, double radius, LifePersona persona) {
        boolean outer = IN_HANDLER.get();
        IN_HANDLER.set(Boolean.TRUE);
        try {
        if (!(player.level() instanceof ServerLevel level) || damage <= 0.0F) {
            return;
        }
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(center, center).inflate(radius),
                e -> e.isAlive() && !e.isSpectator() && !isFriendly(player, e))) {
            LifeEvents.applyVirtueSecondaryDamage(player, victim, damage);
        }
        /*
         * 特效强度跟着半径走：普通爆炸箭半径 3.2 格，怠惰半档 5 倍、满档 10 倍。
         * 之前粒子数是写死的（1 个 emitter + 6 个爆炸），半径再大看起来也还是"一个小炸点"。
         */
        float boom = (float) Math.max(1.0D, radius / 3.2D);
        int emitters = Math.min(10, 1 + (int) Math.round(boom * 1.5D));
        int bursts = Math.min(60, Math.round(6 * boom * boom));
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,
                center.x, center.y + 0.2D, center.z, emitters,
                radius * 0.35D, 0.4D, radius * 0.35D, 0.0D);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                center.x, center.y + 0.3D, center.z, bursts, radius * 0.4D, 0.25D, radius * 0.4D, 0.0D);
        net.minecraft.core.particles.ParticleOptions extra = switch (persona) {
            case SUNNY -> net.minecraft.core.particles.ParticleTypes.END_ROD;
            case TAUNT -> net.minecraft.core.particles.ParticleTypes.CRIT;
            case COLD -> net.minecraft.core.particles.ParticleTypes.SNOWFLAKE;
            case YANDERE -> net.minecraft.core.particles.ParticleTypes.SOUL;
        };
        level.sendParticles(extra, center.x, center.y + 0.4D, center.z,
                Math.min(200, Math.round(30 * boom)), radius * 0.45D, 0.5D, radius * 0.45D, 0.05D);
        // 大爆炸额外补一圈向外扩散的尘埃，让"范围"看得出来
        if (boom > 1.5F) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                    center.x, center.y + 0.6D, center.z,
                    Math.min(240, Math.round(24 * boom * boom)), radius * 0.55D, 0.9D, radius * 0.55D, 0.12D);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK,
                    center.x, center.y + 0.5D, center.z,
                    Math.min(24, Math.round(4 * boom)), radius, 0.4D, radius, 0.0D);
        }
        // Deterministic positions, not Gaussian spread: expose the actual blast footprint.
        int samples = Math.min(128, Math.max(32, (int) Math.ceil(radius * 5.0D)));
        for (int i = 0; i < samples; i++) {
            double angle = Math.PI * 2.0D * i / samples;
            double x = Math.cos(angle), z = Math.sin(angle);
            // Concentric shock fronts fill the footprint and a bright outer ring marks the radius.
            for (double fraction : new double[]{0.35D, 0.7D, 1.0D}) {
                double distance = radius * fraction;
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                        center.x + x * distance, center.y + 0.25D, center.z + z * distance,
                        1, 0, 0, 0, 0);
            }
            if (i % 4 == 0) {
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                        center.x + x * radius * 0.7D, center.y + 0.4D,
                        center.z + z * radius * 0.7D, 1, 0, 0, 0, 0);
            }
            // Damage uses an AABB: mark its square perimeter as well, including the corners.
            double edgeX = x / Math.max(Math.abs(x), Math.abs(z)) * radius;
            double edgeZ = z / Math.max(Math.abs(x), Math.abs(z)) * radius;
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                    center.x + edgeX, center.y + 0.35D, center.z + edgeZ, 1, 0, 0, 0, 0);
        }
        level.playSound(null, center.x, center.y, center.z,
                net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                net.minecraft.sounds.SoundSource.PLAYERS,
                1.0F, Math.max(0.45F, 1.0F - 0.08F * boom));
        } finally {
            IN_HANDLER.set(outer);
        }
    }


    /** 是不是自己人（自己 / 自己的宠物 / 同队伍）。 */
    public static boolean isFriendly(ServerPlayer player, LivingEntity entity) {
        if (entity == player) {
            return true;
        }
        if (entity instanceof net.minecraft.world.entity.OwnableEntity ownable
                && player.getUUID().equals(ownable.getOwnerUUID())) {
            return true;
        }
        return entity.isAlliedTo(player);
    }

    /**
     * 染血之枪的伤害来源：自定义伤害类型 + 全套 bypasses_* 标签，
     * 思路参考「终末环」的 fepower —— 在造成伤害时就带上可绕过的标签，
     * 从而穿透护甲、盾牌、抗性提升、受击冷却与对应效果的减伤。
     */
    public static net.minecraft.world.damagesource.DamageSource bloodSource(LivingEntity source, LivingEntity attacker) {
        var registry = source.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
        var holder = registry.getHolder(com.mcstudio.weaponspirit.util.LifeDamageTypes.BLOOD_LONGINUS)
                .orElse(registry.getHolderOrThrow(net.minecraft.world.damagesource.DamageTypes.GENERIC));
        return new net.minecraft.world.damagesource.DamageSource(holder, attacker, attacker);
    }

    /**
     * 强制造伤（染血的朗基努斯之枪）。
     * 先用带 bypasses_* 标签的自定义伤害源打一次；如果连这样都被硬编码无敌挡住
     * （部分首领的终局阶段、创造模式玩家），再直接扣血，保证「能打穿」。
     */
    public static void forceDamage(LivingEntity attacker, LivingEntity target, float amount) {
        if (amount <= 0.0F || !target.isAlive()) {
            return;
        }
        float before = target.getHealth();
        // 染血之枪的压制：命中后一段时间内禁止任何回血
        lockHealing(target, (int) (com.mcstudio.weaponspirit.config.LifeConfig.healLockSeconds() * 20L));
        boolean outer = IN_HANDLER.get();
        IN_HANDLER.set(Boolean.TRUE);
        try {
            target.invulnerableTime = 0;
            target.hurt(bloodSource(target, attacker), amount);
        } finally {
            IN_HANDLER.set(outer);
        }
        if (target.getHealth() >= before - 1.0E-4F) {
            target.setHealth(Math.max(0.0F, before - amount));
        }
        if (target.level() instanceof ServerLevel level && bloodFxAllowed(attacker)) {
            // 血枪命中：改成血红色尘（原来是青色的灵魂火，看着像「冰」）
            level.sendParticles(bloodDust(),
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    16, 0.4D, 0.4D, 0.4D, 0.02D);
        }
    }

    /** 神之名：中英文都算。 */
    private static final java.util.Set<String> GOD_NAMES = java.util.Set.of(
            "jesus", "jehovah", "joshua", "yahweh",
            com.mcstudio.weaponspirit.util.WsText.get("ui.PerkEffects.845.0"), com.mcstudio.weaponspirit.util.WsText.get("ui.PerkEffects.845.1"), com.mcstudio.weaponspirit.util.WsText.get("ui.PerkEffects.845.2"), com.mcstudio.weaponspirit.util.WsText.get("ui.PerkEffects.845.3"));

    /** 名字里是否带“神之名”（中英文都算）。供弑神者 / 耶稣与犹大两个成就共用。 */
    public static boolean bearsGodName(LivingEntity victim) {
        if (victim == null) {
            return false;
        }
        String name = victim.getName().getString().toLowerCase(java.util.Locale.ROOT);
        return GOD_NAMES.stream().anyMatch(name::contains);
    }

    /** 是不是“人类”类目标：村民 / 灾厄村民 / 玩家。 */
    public static boolean isHumanoidTarget(LivingEntity victim) {
        return victim instanceof net.minecraft.world.entity.npc.AbstractVillager
                || victim instanceof net.minecraft.world.entity.monster.Pillager
                || victim instanceof net.minecraft.world.entity.monster.Vindicator
                || victim instanceof net.minecraft.world.entity.monster.Ravager
                || victim instanceof net.minecraft.world.entity.monster.Illusioner
                || victim instanceof net.minecraft.world.entity.monster.Evoker
                || victim instanceof net.minecraft.world.entity.monster.Witch
                || victim instanceof ServerPlayer;
    }

    /** 弑神者：用朗基努斯之枪击杀一个「神之名」的村民 / 灾厄村民 / 玩家。 */
    public static void checkGodSlayer(ServerPlayer player, ItemStack weapon, LivingEntity victim) {
        if (!LifeHelper.isLifeWeapon(weapon)) {
            return;
        }
        // 之前只判 isEnabled —— 那个方法的意思是“没被面板关掉”，武器根本没有这个传说词条时也会返回 true，
        // 于是随便一把器灵武器杀神名村民就能拿弑神者（用户报的 bug）。必须真的带词条（层数 > 0）。
        if (PerkSet.stacks(weapon, Perk.LONGINUS) <= 0 || !PerkSet.isEnabled(weapon, Perk.LONGINUS)) {
            return;
        }
        if (!isHumanoidTarget(victim) || !bearsGodName(victim)) {
            return;
        }
        // 激活演出只做一次：一把武器一旦成了「染血的朗基努斯之枪」，后续击杀不再重复播报
        boolean firstTime = !LifeHelper.hasBloodLonginus(weapon);
        LifeHelper.setBloodLonginus(weapon);
        if (!firstTime) {
            return;
        }
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, "godslayer");
        player.displayClientMessage(net.minecraft.network.chat.Component
                .literal(com.mcstudio.weaponspirit.util.WsText.get("ui.PerkEffects.889.0"))
                .withStyle(net.minecraft.ChatFormatting.DARK_RED), false);
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(bloodDust(), player.getX(), player.getY() + 1.0D, player.getZ(),
                    40, 0.6D, 0.9D, 0.6D, 0.05D);
        }
    }

    /** 血红色尘（1.20.1 没有原生“血”粒子，用可染色 DUST 调）。 */
    public static net.minecraft.core.particles.ParticleOptions bloodDust() {
        return new net.minecraft.core.particles.DustParticleOptions(
                new org.joml.Vector3f(0.62F, 0.02F, 0.04F), 1.4F);
    }

    /** 血枪特效是否允许（客户端面板「血枪粒子」开关 → 玩家持久化标记）。 */
    private static boolean bloodFxAllowed(net.minecraft.world.entity.Entity attacker) {
        return !(attacker instanceof ServerPlayer sp && LifeHelper.bloodFxDisabled(sp));
    }
}
