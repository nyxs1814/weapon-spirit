package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.evolution.EvolutionManager;
import com.mcstudio.weaponspirit.evolution.Perk;
import com.mcstudio.weaponspirit.evolution.PerkSet;
import com.mcstudio.weaponspirit.evolution.UltimateManager;
import com.mcstudio.weaponspirit.frenzy.FrenzyManager;
import com.mcstudio.weaponspirit.net.LifeNetwork;
import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.util.LifeBreakRules;
import com.mcstudio.weaponspirit.util.LifeDamageTypes;
import com.mcstudio.weaponspirit.util.GuardEffects;
import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeGrowth;
import com.mcstudio.weaponspirit.util.LifeGuard;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

import static com.mcstudio.weaponspirit.util.LifeHelper.PD_ARROW_EXP;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_ATTACK_HOLD;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_ARROW_MULT;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_BOW_SUPPRESS;
import static com.mcstudio.weaponspirit.util.LifeHelper.TAG_SHIELD_PIERCE;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_COOLDOWN;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_LAST_ACTION;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_HUMANITY_SPOKEN;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_LAST_COMBAT;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_NEXT_TALK;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_POS_X;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_POS_Y;
import static com.mcstudio.weaponspirit.util.LifeHelper.PD_POS_Z;
import static com.mcstudio.weaponspirit.util.LifeHelper.TAG_ANVIL_ACK;
import static com.mcstudio.weaponspirit.util.LifeHelper.TAG_ARROW_MULT;

/**
 * 生命附魔的全部玩法逻辑。
 *
 * 关键约定：每秒 tick 绝不写物品 NBT（会触发客户端同步 → 手里武器重新渲染的“抽动”）。
 * 计时都在 LifeRuntime 里，物品 NBT 只在觉醒 / 击杀 / 修复 / 挡刀这些真事件上改。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeEvents {

    private static final int REGEN_TICKS = 1200;
    private static final int IDLE_AFTER = 600;
    private static final long LONG_IDLE_TICKS = 12_000L;
    private static final int FORCE_LIMIT = 3;
    private static final int GUARD_COOLDOWN = 40;
    private static final double[] PROMOTION_ANCHORS = {100.0D, 1_000.0D, 10_000.0D, 100_000.0D, 1_000_000.0D};
    /** 处理自己触发的二次伤害（虚空 / 横扫）时，别把加成再算一遍。 */
    private static boolean applyingSecondary = false;

    public static boolean applyingSecondaryDamage() { return applyingSecondary; }

    private LifeEvents() {
    }

    // ------------------------------------------------------------------ 每秒服务端 tick

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // tick 结束清空语言上下文，避免串到别的玩家身上
        // （台词出口自己用 try-with-resources 精确设置，不依赖这里）
        com.mcstudio.weaponspirit.util.WsText.clearContext();
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        CompoundTag pd = player.getPersistentData();

        // 破碎兜底：上一 tick 排队检查的武器若已从背包消失，就补发残片
        resolvePendingBreak(player);
        // 「人性」铁砧保险：确认成品进背包后，若人性被吞就补回
        resolveHumanityRestore(player);
        // 大招领域：每 tick 检查是否该结算 / 该结束
        com.mcstudio.weaponspirit.evolution.UltimateDomain.tick(player, now);
        // 自动化：弓箭拉弓加速/连发 + 近战自动连击（每 tick 判定，先于 1 秒节流）
        automateBow(player);
        automateMelee(player);
        com.mcstudio.weaponspirit.evolution.UltimateManager.tickCharge(player);
        com.mcstudio.weaponspirit.evolution.PerkEffects.killAura(player, player.getMainHandItem());
        // 七大罪：暴食饥饿 / 色欲掉击杀 / 怠惰蓄势 / 暴怒自伤 / 傲慢清 buff
        com.mcstudio.weaponspirit.evolution.SevenSins.tick(player, player.getMainHandItem(),
                LifeHelper.isLifeWeapon(player.getMainHandItem())
                        || LifeHelper.isLifeWeapon(player.getOffhandItem()));
        com.mcstudio.weaponspirit.evolution.SevenVirtues.tick(player);

        if (player.level().isClientSide || player.tickCount % 20 != 0) {
            return;
        }
        trackMovement(player, now, pd);
        FrenzyManager.tick(player);
        tickSoulSatiety(player);
        checkPendingRestore(player);

        ItemStack held = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(held)) {
            LifeRuntime.of(player).repairTicks = 0;
            return;
        }

        tickDurability(player, held, now, pd);

        if (!LifeHelper.isAwakened(held)) {
            return;
        }

        // 进化：攻速词条 + 攻击距离词条 + 有攒着的机会就弹选择
        EvolutionManager.applyAttackSpeed(player, held);
        com.mcstudio.weaponspirit.evolution.PerkEffects.applyReach(player, held);
        EvolutionManager.tryOffer(player, held);
        GuardEffects.tickRepel(player, now);
        timeoutGuardBonus(player, now);

        // 铁砧上修好 / 强化过 → 第一次上手时开口
        if (held.getTag() != null && held.getTag().getBoolean(TAG_ANVIL_ACK)) {
            held.getTag().remove(TAG_ANVIL_ACK);
            forceSpeak(player, held, LifeDialogues.Cat.ANVIL);
        }
        // 「人性」重铸：铁砧预览时打标记，真正拿到手后说一次（四种性格各有一套台词）
        // 第 29 期：这句**只在玩家第一次用「人性」重铸时**触发（之后重铸不再重复台词）
        if (held.getTag() != null && held.getTag().getBoolean("life_humanity_ack")) {
            held.getTag().remove("life_humanity_ack");
            if (!pd.getBoolean(PD_HUMANITY_SPOKEN)) {
                pd.putBoolean(PD_HUMANITY_SPOKEN, true);
                forceSpeak(player, held, LifeDialogues.Cat.HUMANITY_RESTORE);
            }
        }

        long lastAction = pd.getLong(PD_LAST_ACTION);
        if (lastAction > 0L && now - lastAction > IDLE_AFTER) {
            tryTalk(player, held, LifeDialogues.Cat.IDLE);
        }

        long nextTalk = pd.getLong(PD_NEXT_TALK);
        if (nextTalk == 0L || now >= nextTalk) {
            if (tryTalk(player, held, LifeDialogues.Cat.PERIODIC)) {
                pd.putLong(PD_NEXT_TALK, now + 2400L + player.getRandom().nextInt(2400));
            } else {
                // 判定失败后的重试间隔：原来只有 10 秒，挂机时几乎每 10 秒摇一次，
                // 是“话说得太密”的主要来源之一，拉到 30 秒。
                pd.putLong(PD_NEXT_TALK, now + 1200L);
            }
        }

        if (LifeHelper.personaOrCold(held).isYandere() && hasOtherLifeWeapon(player, held)) {
            tryTalk(player, held, LifeDialogues.Cat.YANDERE_DETECT);
        }
    }

    // ------------------------------------------------------------------ 破碎兜底

    /**
     * 1.20.1 的 ItemStack.hurtAndBreak 不会触发 PlayerDestroyItemEvent（那是挖方块路径才发的），
     * 所以武器碎掉后没人接。这里在“最后一击”前登记这把武器，下一 tick 发现它从背包消失，
     * 就补发破碎的残片。
     */
    private static void queueBreakCheck(ServerPlayer player, ItemStack weapon) {
        if (!weapon.isDamageableItem() || !LifeHelper.isLifeWeapon(weapon)) {
            return;
        }
        if (!LifeBreakRules.breaksThisHit(weapon.getDamageValue(), weapon.getMaxDamage())) {
            return;
        }
        LifeRuntime.State state = LifeRuntime.of(player);
        state.pendingBreakId = LifeHelper.weaponId(weapon);
        state.pendingBreakStack = weapon.copy();
    }

    private static void resolvePendingBreak(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        UUID id = state.pendingBreakId;
        if (id == null) {
            return;
        }
        ItemStack snapshot = state.pendingBreakStack;
        state.pendingBreakId = null;
        state.pendingBreakStack = ItemStack.EMPTY;
        if (snapshot.isEmpty() || containsWeaponId(player, id)) {
            return;
        }
        // 勤奋：直接取消所有耐久耗尽结果并恢复原耐久。
        if (com.mcstudio.weaponspirit.evolution.SevenVirtues.active(snapshot,
                Perk.VIRTUE_DILIGENCE)) {
            ItemStack saved = snapshot.copy();
            saved.setDamageValue(Math.max(0, saved.getMaxDamage() - 1));
            if (!player.getInventory().add(saved)) player.drop(saved, false);
            return;
        }
        // 「坚韧」：耐久耗尽时按概率不碎（等效 +耐久），把武器救回来
        if (com.mcstudio.weaponspirit.evolution.PerkSet.isEnabled(snapshot, com.mcstudio.weaponspirit.evolution.Perk.TOUGHNESS)) {
            double chance = Math.min(0.5D, com.mcstudio.weaponspirit.evolution.PerkSet.total(
                    snapshot, com.mcstudio.weaponspirit.evolution.Perk.TOUGHNESS));
            if (chance > 0.0D && player.getRandom().nextDouble() < chance) {
                ItemStack saved = snapshot.copy();
                saved.setDamageValue(Math.max(0, saved.getMaxDamage() - 1));
                if (!player.getInventory().add(saved)) {
                    player.drop(saved, false);
                }
                player.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.232.0"))
                        .withStyle(ChatFormatting.GOLD), true);
                return;
            }
        }
        ItemStack fragment = LifeHelper.createFragment(snapshot);
        if (!player.getInventory().add(fragment)) {
            player.drop(fragment, false);
        }
        forceSpeak(player, snapshot, LifeDialogues.Cat.BROKEN);
    }

    private static boolean containsWeaponId(ServerPlayer player, UUID id) {
        for (ItemStack stack : player.getInventory().items) {
            if (id.equals(LifeHelper.weaponIdOrNull(stack))) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (id.equals(LifeHelper.weaponIdOrNull(stack))) {
                return true;
            }
        }
        return false;
    }

    /** 开关类按键（自动连击）在服务端落地。 */
    public static void applyToggle(ServerPlayer player, String key) {
        CompoundTag pd = player.getPersistentData();
        if ("rapid".equals(key)) {
            boolean enabled = !pd.getBoolean("life_rapid_fire");
            pd.putBoolean("life_rapid_fire", enabled);
            player.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.264.0") + (enabled ? com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.264.1") : com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifePanelScreen.167.0")))
                    .withStyle(ChatFormatting.AQUA), true);
        }
    }

    /**
     * 服务端正在替玩家放箭（连发）。
     *
     * <p>连发时我们直接调 {@code BowItem.releaseUsing}，它会**同步**触发 {@code ArrowLooseEvent}。
     * 而 {@link #onArrowLoose} 里的“抑制窗口”本来是为了挡掉客户端松手时补发的那支废箭 ——
     * 如果不加这个标记，连发自己也会被挡住（表现就是一发之后再也不射了）。</p>
     */
    private static boolean autoFiring;

    /** 自动连击自己发起的攻击：标记期间不把 AttackEntityEvent 当成“玩家手动攻击”。 */
    private static boolean autoComboSwinging;

    @SubscribeEvent
    public static void onPlayerAttack(net.minecraftforge.event.entity.player.AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (autoComboSwinging) {
            return;
        }
        LifeRuntime.of(player).lastManualAttackTick = player.level().getGameTime();
    }

    /**
     * 近战自动连击：千杀后和弓箭共用同一个开关（G），并且**长按左键**才触发。
     *
     * 服务端读不到按键，所以客户端每 tick 变化 / 每 10 tick 心跳把“左键按住”发过来，
     * 这里记一个 12 tick 的有效期（丢一两个包也不会断）。
     * 攻速加成直接生效 —— 间隔按 ATTACK_SPEED 属性换算（疾风词条、狂热、药水都算）。
     * 玩家自己那一刀会记在 lastManualAttackTick，本 tick 起一个攻速间隔内不再补刀，
     * 否则按住左键时原版和这里会各打一次，变成双倍伤害。
     */
    public static void applyAttackHold(ServerPlayer player, boolean held) {
        CompoundTag pd = player.getPersistentData();
        if (held) {
            pd.putLong(PD_ATTACK_HOLD, player.level().getGameTime() + 12L);
        } else {
            pd.putLong(PD_ATTACK_HOLD, 0L);
        }
    }

    public static void automateMeleeForTest(ServerPlayer player) {
        automateMelee(player);
    }

    private static void automateMelee(ServerPlayer player) {
        CompoundTag pd = player.getPersistentData();
        if (!pd.getBoolean("life_rapid_fire")) {
            return;
        }
        if (!LifeHelper.isLifeWeapon(player.getMainHandItem())) return;
        long now = player.level().getGameTime();
        if (pd.getLong(PD_ATTACK_HOLD) < now) {
            return; // 没按住左键
        }
        if (player.isUsingItem() || player.isSpectator() || !player.isAlive()) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon)
                || !(weapon.getItem() instanceof SwordItem
                || weapon.getItem() instanceof net.minecraft.world.item.TridentItem)) {
            return;
        }
        if (LifeHelper.kills(weapon) < LifeConfig.rapidFireKills()) {
            return;
        }
        LifeRuntime.State state = LifeRuntime.of(player);
        if (now < state.nextMeleeTick) {
            return; // 这一刀还没到时间
        }
        int interval = LifeHelper.meleeIntervalTicks(player.getAttributeValue(Attributes.ATTACK_SPEED));
        if (state.lastManualAttackTick != Long.MIN_VALUE && now - state.lastManualAttackTick < interval) {
            return; // 玩家自己刚砍过，别叠刀
        }
        if (player.getAttackStrengthScale(0.5F) < 0.9F) {
            return;
        }
        LivingEntity target = pickMeleeTarget(player);
        if (target == null) {
            return;
        }
        state.nextMeleeTick = now + interval;
        // 原版：冲刺中攻击会把冲刺状态清掉（setSprinting(false)），每 13 tick 一次就会顿挫。
        // 自动连击不该替玩家松开冲刺键，打完把冲刺状态还原。
        boolean wasSprinting = player.isSprinting();
        autoComboSwinging = true;
        try {
            player.attack(target);
        } finally {
            autoComboSwinging = false;
        }
        if (wasSprinting && !player.isSprinting()) {
            player.setSprinting(true);
        }
        // 不再额外 swing / 重置攻击条：player.attack 自己会挥一次，
        // 再多挥一次会变成双份挥击音，重置攻击条会和客户端冷却打架。
    }

    public static boolean isMeleeTargetEligible(ServerPlayer player, LivingEntity entity) {
        if (player == entity || !entity.isAlive() || !entity.isAttackable() || entity.isSpectator()
                || entity instanceof net.minecraft.world.entity.decoration.ArmorStand
                || com.mcstudio.weaponspirit.evolution.PerkEffects.isFriendly(player, entity)) {
            return false;
        }
        // Never auto-swing at owned animals: owners may be offline, so resolving a teammate's
        // UUID through the live player list or profile cache is not reliable enough for safety.
        if (entity instanceof net.minecraft.world.entity.OwnableEntity ownable
                && ownable.getOwnerUUID() != null) {
            return false;
        }
        return true;
    }

    /** 前方最近的可攻击目标（近似原版挥击范围 + 视角锥）。 */
    private static LivingEntity pickMeleeTarget(ServerPlayer player) {
        double reach = Math.max(3.0D, player.getEntityReach()) + 0.6D;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (LivingEntity candidate : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(reach + 1.0D),
                e -> isMeleeTargetEligible(player, e))) {
            Vec3 to = candidate.position().add(0.0D, candidate.getBbHeight() * 0.5D, 0.0D).subtract(eye);
            double distance = to.length();
            if (distance > reach || distance < 0.05D) {
                continue;
            }
            double dot = to.normalize().dot(look);
            if (dot < 0.35D) {
                continue; // 背后和侧后方不自动打
            }
            double score = dot * 2.0D - distance * 0.2D;
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    /**
     * 弓箭自动化。
     *
     * <p>行为按用户要求分成两种：</p>
     * <ul>
     *   <li><b>连发开</b>（且杀敌数够）：按住不放就按间隔自动出箭；</li>
     *   <li><b>连发关</b>：**完全不介入**，和原版一模一样——按住蓄力、不发射，松手才射出去。
     *       疾弦（QUICK_DRAW）不再“替玩家放箭”，只在 {@link #onArrowLoose} 里按满蓄力结算威力。</li>
     * </ul>
     */
    private static void automateBow(ServerPlayer player) {
        if (!player.isUsingItem()) {
            com.mcstudio.weaponspirit.dev.LifeProbe.logThrottled("rapid-idle", 2000L, "RAPID",
                    com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEvents.402.0"));
            return;
        }
        ItemStack bow = player.getUseItem();
        if (!LifeHelper.isLifeWeapon(bow) || !(bow.getItem() instanceof BowItem)) {
            com.mcstudio.weaponspirit.dev.LifeProbe.logThrottled("rapid-notbow", 2000L, "RAPID",
                    com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEvents.408.0"),
                    bow.getItem(), bow.getItem().getClass().getName(), LifeHelper.isLifeWeapon(bow));
            return;
        }
        boolean auto = player.getPersistentData().getBoolean("life_rapid_fire");
        boolean rapid = auto && LifeHelper.kills(bow) >= LifeConfig.rapidFireKills();
        if (!rapid) {
            com.mcstudio.weaponspirit.dev.LifeProbe.logThrottled("rapid-off", 2000L, "RAPID",
                    com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEvents.416.0"),
                    player.getPersistentData().getBoolean("life_rapid_fire"),
                    LifeHelper.kills(bow), LifeConfig.rapidFireKills());
            return; // 非连发：交给原版蓄力（用户要求），这里一 tick 都不碰
        }
        int elapsed = 72000 - player.getUseItemRemainingTicks();
        // 疾弦：上限 150%（用户要求），与连发开关无关
        double quick = Math.min(1.5D, PerkSet.total(bow, Perk.QUICK_DRAW));
        long now = player.level().getGameTime();
        LifeRuntime.State state = LifeRuntime.of(player);

        /*
         * 连发：保持「正在拉弓」的状态，按冷却间隔出箭。
         *
         * 之前每发都 stopUsingItem + 通知客户端松手，结果只能射出一发、之后 isUsingItem 变 false
         * 再也不进这个分支（表现就是“抽搐一下不射了”）。现在不打断拉弓，只加冷却。
         */
        if (now < state.nextBowTick) {
            return;
        }
        int interval = LifeHelper.bowDrawTicks(quick, LifeConfig.rapidFireTicks());
        if (elapsed < Math.max(1, interval)) {
            com.mcstudio.weaponspirit.dev.LifeProbe.logThrottled("rapid-charge", 500L, "RAPID",
                    com.mcstudio.weaponspirit.util.WsText.get("ui.LifeEvents.439.0"),
                    elapsed, Math.max(1, interval), quick, LifeConfig.rapidFireTicks());
            return;
        }
        fireOneRapidArrow(player, bow, now, interval);
    }

    /**
     * 连发的「放一箭」。
     *
     * <p>{@code autoFiring} 保证这一箭不会被 {@link #onArrowLoose} 的抑制窗口挡掉；
     * 抑制窗口本身仍然写给客户端，用来吃掉它松手时补发的那支废箭。</p>
     */
    private static void fireOneRapidArrow(ServerPlayer player, ItemStack bow, long now, int interval) {
        LifeRuntime.State state = LifeRuntime.of(player);
        state.nextBowTick = now + Math.max(1, interval);
        int before = countOwnArrows(player);
        autoFiring = true;
        try {
            bow.getItem().releaseUsing(bow, player.level(), player, 0);
        } finally {
            autoFiring = false;
        }
        int after = countOwnArrows(player);
        realignFreshArrows(player);
        player.getPersistentData().putLong(PD_BOW_SUPPRESS, now + 12L);
        com.mcstudio.weaponspirit.dev.LifeProbe.log("RAPID", "放箭 now=%d 间隔=%d 放出=%d 手头弹药=%d 耐久=%d/%d 抑制到=%d",
                now, interval, Math.max(0, after - before), player.getProjectile(bow).getCount(),
                bow.getMaxDamage() - bow.getDamageValue(), bow.getMaxDamage(), now + 12L);
    }

    /** 探针用：统计玩家自己射出的箭。 */
    private static int countOwnArrows(ServerPlayer player) {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return 0;
        }
        return level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,
                player.getBoundingBox().inflate(6.0D), a -> a.getOwner() == player).size();
    }

    /**
     * 仅供自动化测试/排查：不要求玩家正在拉弓，直接走一次「连发放一箭」。
     */
    public static void rapidFireStepForTest(ServerPlayer player, ItemStack bow) {
        fireOneRapidArrow(player, bow, player.level().getGameTime(),
                LifeHelper.bowDrawTicks(Math.min(1.5D, PerkSet.total(bow, Perk.QUICK_DRAW)),
                        LifeConfig.rapidFireTicks()));
    }

    /**
     * 致命箭的「浮游炮」：在玩家身侧偏上出现一个小炮位，从那里射出一支额外箭。
     *
     * <p>不是从玩家手上射出，所以弹道与准星解耦、也不会和主箭重合；颜色按性格走（粒子近似）。</p>
     */
    public static void spawnCritFunnel(ServerPlayer player, ItemStack bow) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        LifePersona persona = LifeHelper.personaOrCold(bow);
        Vec3 look = player.getLookAngle().normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 origin = player.getEyePosition()
                .add(right.scale(0.9D))
                .add(0.0D, 0.55D, 0.0D)
                .add(look.scale(-0.35D));

        AbstractArrow extra = new net.minecraft.world.entity.projectile.Arrow(level, player);
        extra.setPos(origin.x, origin.y, origin.z);
        extra.shoot(look.x, look.y, look.z, 3.0F, 0.0F);
        extra.setBaseDamage(Math.max(2.0D,
                player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6D));
        // 主箭的成长倍率也带过去（额外箭同样吃成长）
        CompoundTag pd = player.getPersistentData();
        double mult = pd.getDouble(PD_ARROW_MULT);
        if (mult > 1.0D) {
            extra.getPersistentData().putDouble(TAG_ARROW_MULT, mult);
        }
        extra.getPersistentData().putBoolean("life_crit_funnel", true);
        level.addFreshEntity(extra);

        // 炮位特效：按性格选颜色（与远程高冷浮游炮同一套观感）
        var particle = switch (persona) {
            case SUNNY -> ParticleTypes.END_ROD;
            case TAUNT -> ParticleTypes.CRIT;
            case COLD -> ParticleTypes.SNOWFLAKE;
            case YANDERE -> ParticleTypes.SOUL;
        };
        level.sendParticles(particle, origin.x, origin.y, origin.z, 18, 0.18D, 0.18D, 0.18D, 0.02D);
        level.sendParticles(ParticleTypes.END_ROD, origin.x, origin.y, origin.z, 6, 0.1D, 0.1D, 0.1D, 0.01D);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 0.7F, 1.5F);
    }

    /**
     * 出箭初速：满蓄力 3.0 格/tick，再乘词条加成（「快速」+「神速」，合计上限 1.4）。
     *
     * <p>连射模式下箭是服务端替玩家放的，放完要用 {@link #realignFreshArrows} 把散布清零；
     * 之前那段写死 `3.0F`，正好把词条的加速**覆盖掉**——这就是“连射不继承初速度”的原因。</p>
     */
    public static float arrowLaunchSpeed(ItemStack bow) {
        double bonus = 0.0D;
        if (PerkSet.isEnabled(bow, Perk.RAPID)) {
            bonus += Math.min(0.8D, PerkSet.total(bow, Perk.RAPID));
        }
        if (PerkSet.isEnabled(bow, Perk.SWIFT)) {
            bonus += Math.min(0.6D, PerkSet.total(bow, Perk.SWIFT));
        }
        return (float) (3.0D * (1.0D + Math.min(1.4D, bonus)));
    }

    /** 把刚生成（tickCount ≤ 2）的自家箭矢按当前准星重设速度（零散布，但**保留**词条加速）。 */
    public static void realignFreshArrows(ServerPlayer player) {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }
        ItemStack bow = player.getMainHandItem();
        float speed = arrowLaunchSpeed(bow);
        Vec3 look = player.getLookAngle().normalize();
        for (net.minecraft.world.entity.projectile.AbstractArrow arrow : level.getEntitiesOfClass(
                net.minecraft.world.entity.projectile.AbstractArrow.class,
                player.getBoundingBox().inflate(2.5D),
                a -> a.getOwner() == player && a.tickCount <= 2)) {
            arrow.shoot(look.x, look.y, look.z, speed, 0.0F); // 词条加成后的初速、零散布
        }
    }

    /** 阳光替死给的额外生命值到点回收。 */
    private static void timeoutGuardBonus(ServerPlayer player, long now) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.guardBonusExpire <= 0L || now < state.guardBonusExpire) {
            return;
        }
        var maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.removeModifier(java.util.UUID.fromString("7c3d1e2f-4a5b-4c6d-8e7f-90a1b2c3d4e5"));
        }
        state.guardBonusApplied = 0.0F;
        state.guardBonusExpire = 0L;
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void trackMovement(ServerPlayer player, long now, CompoundTag pd) {        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();
        if (pd.contains(PD_POS_X)) {
            double dx = px - pd.getDouble(PD_POS_X);
            double dy = py - pd.getDouble(PD_POS_Y);
            double dz = pz - pd.getDouble(PD_POS_Z);
            if (dx * dx + dy * dy + dz * dz > 1.0D) {
                pd.putLong(PD_LAST_ACTION, now);
            }
        }
        pd.putDouble(PD_POS_X, px);
        pd.putDouble(PD_POS_Y, py);
        pd.putDouble(PD_POS_Z, pz);
    }

    private static void tickDurability(ServerPlayer player, ItemStack stack, long now, CompoundTag pd) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (!stack.isDamageableItem()
                || com.mcstudio.weaponspirit.evolution.SevenVirtues.active(stack, Perk.VIRTUE_DILIGENCE)) {
            state.repairTicks = 0;
            return;
        }
        long lastCombat = pd.getLong(PD_LAST_COMBAT);
        boolean outOfCombat = lastCombat == 0L || now - lastCombat > LifeConfig.combatWindowSeconds() * 20L;
        if (!outOfCombat) {
            state.repairTicks = 0;
            return;
        }
        state.repairTicks += 20;
        int regenTicks = Math.max(20, LifeConfig.regenSeconds() * 20);
        if (state.repairTicks >= regenTicks && stack.getDamageValue() > 0) {
            double percent = LifeConfig.regenPercent() * LifeHelper.level(stack) / 100.0D;
            int amount = Math.max(1, (int) Math.round(stack.getMaxDamage() * percent));
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - amount));
            state.repairTicks = 0;
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        LifeRuntime.forget(event.getEntity().getUUID());
    }

    // ------------------------------------------------------------------ 杀敌

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (victim == player) {
            return;
        }
        ItemStack weapon = creditedWeapon(player, event.getSource().getDirectEntity());
        if (weapon == null) {
            return;
        }
        grantEnderHunter(player, weapon, victim, event.getSource().getDirectEntity());
        com.mcstudio.weaponspirit.evolution.PerkEffects.onKill(player, weapon, victim);
        handleKill(player, weapon, victim);
        grantKillMilestones(player, weapon);
        com.mcstudio.weaponspirit.evolution.PerkEffects.checkGodSlayer(player, weapon, victim);
        // 隐藏线三个成就（大卫与歌莉娅 / 耶稣与犹大 / 查拉图斯特拉）
        LifeEndgame.onKill(player, weapon, victim);
    }

    /**
     * 「末影猎杀者」的唯一获取方式：**用弓近战打死末影人**。
     *
     * 注意：这里必须排除箭矢击杀（`direct` 是箭），只有直接近战（direct 是玩家本体）才算，
     * 否则拿弓射死末影人就能白嫖这个词条。
     */
    private static void grantEnderHunter(ServerPlayer player, ItemStack weapon, LivingEntity victim, Entity direct) {
        if (!(victim instanceof net.minecraft.world.entity.monster.EnderMan)) {
            return;
        }
        boolean tridentKill = weapon.getItem() instanceof net.minecraft.world.item.TridentItem
                && (direct == player || direct instanceof net.minecraft.world.entity.projectile.ThrownTrident);
        boolean bowMeleeKill = weapon.getItem() instanceof BowItem && direct == player;
        if (!tridentKill && !bowMeleeKill) {
            return; // 箭矢击杀不算；三叉戟近战/投掷都算
        }
        if (com.mcstudio.weaponspirit.evolution.PerkSet.stacks(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER) > 0) {
            return;
        }
        com.mcstudio.weaponspirit.evolution.PerkSet.add(weapon,
                com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER, 1.0D);
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.END_HUNTER);
        player.sendSystemMessage(Component.literal("「" + weapon.getHoverName().getString()
                        + com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.676.0"))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    private static ItemStack creditedWeapon(ServerPlayer player, Entity direct) {
        // 投掷三叉戟：武器还在玩家背包/手上（原版投掷不消耗），走同一套判定
        if (direct instanceof net.minecraft.world.entity.projectile.ThrownTrident) {
            ItemStack heldTrident = player.getMainHandItem();
            if (LifeHelper.isLifeWeapon(heldTrident)
                    && heldTrident.getItem() instanceof net.minecraft.world.item.TridentItem) {
                return heldTrident;
            }
            for (ItemStack candidate : player.getInventory().items) {
                if (LifeHelper.isLifeWeapon(candidate)
                        && candidate.getItem() instanceof net.minecraft.world.item.TridentItem) {
                    return candidate;
                }
            }
            return null;
        }
        if (direct instanceof AbstractArrow arrow && arrow.getPersistentData().getDouble(TAG_ARROW_MULT) > 1.0D) {
            for (ItemStack stack : player.getInventory().items) {
                if (LifeHelper.isLifeWeapon(stack) && stack.getItem() instanceof BowItem) {
                    return stack;
                }
            }
            return null;
        }
        ItemStack held = player.getMainHandItem();
        return LifeHelper.isLifeWeapon(held) ? held : null;
    }

    private static void handleKill(ServerPlayer player, ItemStack weapon, LivingEntity victim) {
        UUID owner = LifeHelper.owner(weapon);
        if (owner != null && !owner.equals(player.getUUID())) {
            tryTalk(player, weapon, LifeDialogues.Cat.NOT_OWNER);
            return;
        }
        if (owner == null) {
            LifeHelper.setOwner(weapon, player.getUUID(), player.getName().getString());
        }

        com.mcstudio.weaponspirit.evolution.ChoiceDrops.onSpiritKill(player, victim);
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        UUID weaponId = LifeHelper.weaponId(weapon);
        long lastUse = state.lastUse.getOrDefault(weaponId, 0L);
        boolean longIdle = lastUse > 0L && now - lastUse > LONG_IDLE_TICKS;

        int kills = LifeHelper.kills(weapon) + 1;
        LifeHelper.setKills(weapon, kills);
        com.mcstudio.weaponspirit.dev.LifeProbe.log("KILL", "击杀 item=%s 杀敌=%d 等级=%d 已觉醒=%s 可觉醒=%s",
                weapon.getItem(), kills, LifeHelper.level(weapon),
                LifeHelper.isAwakened(weapon), LifeHelper.canAwaken(weapon));

        // 觉醒：**器灵 II + 百杀**（先判附魔等级，不是二级就永远不觉醒）。
        // 只用一个普通击杀数，所以旧存档里已有的击杀数照样算数。
        if (LifeHelper.canAwaken(weapon)) {
            LifeHelper.awaken(weapon, LifePersona.random(player.getRandom()));
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.ROOT);
            // 觉醒是必发事件，不走随机闲聊通道
            forceSpeak(player, weapon, LifeDialogues.Cat.AWAKEN);
        }

        // 每 1000 杀给一次进化机会
        int milestones = kills / 1000;
        int granted = PerkSet.getInt(weapon, PerkSet.TAG_MILESTONES);
        if (milestones > granted) {
            PerkSet.setInt(weapon, PerkSet.TAG_MILESTONES, milestones);
            EvolutionManager.grantToken(player, weapon, milestones - granted);
        }
        // 每跨过一个大阶段：额外一次「史诗保底」三选一
        int stage = com.mcstudio.weaponspirit.util.LifeStage.of(kills, LifeHelper.level(weapon));
        int grantedStage = PerkSet.getInt(weapon, PerkSet.TAG_STAGE);
        if (stage > grantedStage) {
            PerkSet.setInt(weapon, PerkSet.TAG_STAGE, stage);
            EvolutionManager.grantEpicToken(player, weapon, stage - grantedStage);
            forceSpeak(player, weapon, LifeDialogues.Cat.MILESTONE, kills);
        }
        double bloodthirst = PerkSet.total(weapon, Perk.BLOODTHIRST);
        if (bloodthirst > 0.0D) {
            player.heal((float) Math.min(8.0D, bloodthirst));
        }

        boolean friendly = isFriendly(victim);
        double before = LifeHelper.points(weapon);
        double after = before + (friendly ? 0.3D : 1.0D);
        LifeHelper.setPoints(weapon, after);

        if (weapon.isDamageableItem() && weapon.getDamageValue() > 0) {
            double fraction = LifeConfig.killRepairPerHp() * victim.getMaxHealth() * LifeHelper.level(weapon);
            int repair = (int) Math.round(weapon.getMaxDamage() * fraction);
            if (repair > 0) {
                weapon.setDamageValue(Math.max(0, weapon.getDamageValue() - repair));
            }
        }

        boolean yandere = LifeHelper.personaOrCold(weapon).isYandere();
        double growth = yandere ? LifeGrowth.YANDERE_GROWTH : 1.0D;
        boolean promoted = false;
        for (double anchor : PROMOTION_ANCHORS) {
            if (before * growth < anchor && after * growth >= anchor) {
                promoted = true;
                break;
            }
        }

        double damage = Math.max(1.0D, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
        boolean strongFoe = victim.getMaxHealth() > LifeConfig.strongFoeMultiplier() * damage;

        FrenzyManager.onKill(player, weapon, victim);
        boolean frenzied = state.frenzy;

        // 首杀凋零 / 末影龙：各给一次进化机会
        if (victim instanceof WitherBoss) {
            boolean first = !LifeHelper.hasFlag(weapon, LifeHelper.TAG_FLAG_WITHER);
            firstTime(player, weapon, LifeHelper.TAG_FLAG_WITHER, LifeDialogues.Cat.FIRST_WITHER,
                    victim.getDisplayName().getString());
            if (first) {
                EvolutionManager.grantToken(player, weapon, 1);
            }
        } else if (victim instanceof EnderDragon) {
            boolean first = !LifeHelper.hasFlag(weapon, LifeHelper.TAG_FLAG_DRAGON);
            firstTime(player, weapon, LifeHelper.TAG_FLAG_DRAGON, LifeDialogues.Cat.FIRST_DRAGON,
                    victim.getDisplayName().getString());
            if (first) {
                EvolutionManager.grantToken(player, weapon, 1);
            }
        }

        if (strongFoe) {
            tryTalk(player, weapon, LifeDialogues.Cat.STRONG_FOE, victim.getDisplayName().getString());
        }
        if (promoted) {
            tryTalk(player, weapon, LifeDialogues.Cat.MILESTONE, kills);
        }
        if (!strongFoe && !promoted && !frenzied) {
            if (longIdle) {
                tryTalk(player, weapon, LifeDialogues.Cat.LONG_IDLE);
            } else if (friendly) {
                tryTalk(player, weapon, LifeDialogues.Cat.FRIENDLY);
            } else {
                tryTalk(player, weapon, LifeDialogues.Cat.KILL);
            }
        }

        state.lastUse.put(weaponId, now);
        player.getPersistentData().putLong(PD_LAST_COMBAT, now);
        player.getPersistentData().putLong(PD_LAST_ACTION, now);
    }

    private static boolean isFriendly(LivingEntity victim) {
        if (victim instanceof Villager || victim instanceof AbstractVillager) {
            return true;
        }
        MobCategory category = victim.getType().getCategory();
        return category == MobCategory.CREATURE || category == MobCategory.AMBIENT || category == MobCategory.WATER_CREATURE;
    }

    // ------------------------------------------------------------------ 伤害

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        // 我们自己的真伤（原版虚空伤害）会再触发一次事件，必须在这里截住，否则会重复结算
        if (applyingSecondary || com.mcstudio.weaponspirit.evolution.SevenSins.inTrueDamage()
                || event.getSource().is(LifeDamageTypes.VOID)) {
            return;
        }
        long now = event.getEntity().level().getGameTime();

        if (event.getEntity() instanceof ServerPlayer victim) {
            victim.getPersistentData().putLong(PD_LAST_COMBAT, now);
        }

        Entity direct = event.getSource().getDirectEntity();
        // 三叉戟投掷：ThrownTrident 也是 AbstractArrow 的子类，必须先拦它，
        // 否则会被当成普通箭矢走弓箭词条，永远吃不到近战加成（用户报的问题）。
        if (direct instanceof net.minecraft.world.entity.projectile.ThrownTrident trident) {
            applyThrownTrident(event, trident, now);
            return;
        }
        if (direct instanceof AbstractArrow arrow) {
            if (arrow.getPersistentData().getBoolean("ws_kill_aura_arrow")
                    && event.getEntity().getUUID().equals(
                    arrow.getPersistentData().getUUID("ws_kill_aura_owner"))) {
                event.setCanceled(true);
                return;
            }
            applyArrowPerks(event, arrow, now);
            return;
        }

        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() == player
                || isEndCrystalExplosion(event.getSource())) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon)) {
            return;
        }
        if (isBlocked(player, weapon)) {
            event.setCanceled(true);
            return;
        }
        markUsed(player, weapon, now);
        queueBreakCheck(player, weapon);

        // 肘击（弓专属）：拿弓近战时按乘积型叠加给额外击退
        if (weapon.getItem() instanceof BowItem && PerkSet.isEnabled(weapon, Perk.ELBOW)) {
            LivingEntity elbowVictim = event.getEntity();
            double elbow = PerkSet.multiplicative(weapon, Perk.ELBOW);
            if (elbow > 0.0D) {
                Vec3 away = elbowVictim.position().subtract(player.position());
                if (away.lengthSqr() < 1.0E-4D) {
                    away = player.getLookAngle();
                }
                Vec3 push = away.normalize().scale(0.35D + 2.4D * elbow);
                elbowVictim.push(push.x, 0.22D + 0.45D * elbow, push.z);
                elbowVictim.hurtMarked = true;
                if (player.level() instanceof ServerLevel elbowLevel) {
                    elbowLevel.playSound(null, elbowVictim.getX(), elbowVictim.getY(), elbowVictim.getZ(),
                            SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.9F, 0.8F);
                }
            }
        }

        applyMeleeScaling(event, player, weapon, true);

        tryTalk(player, weapon, LifeDialogues.Cat.COMBAT);
    }

    /**
     * 近战伤害结算（成长 / 处决 / 暴击 / 虚空 / 横扫 / 破防）。
     *
     * 抽出来给「投掷三叉戟」复用：三叉戟是近战武器，扔出去也该吃近战加成，
     * 但它走的是弹射物路径，之前只能吃到弓箭词条（用户报的问题）。
     */
    public static void applyVirtueDamage(LivingHurtEvent event, ServerPlayer player, ItemStack weapon) {
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) return;
        double multiplier = com.mcstudio.weaponspirit.evolution.SevenVirtues.humilityMultiplier(weapon);
        LifeRuntime.State state = LifeRuntime.of(player);
        if (com.mcstudio.weaponspirit.evolution.SevenVirtues.active(weapon, Perk.VIRTUE_CHASTITY)
                && java.util.Objects.equals(state.virtueHeldId, LifeHelper.weaponIdOrNull(weapon)))
            multiplier *= com.mcstudio.weaponspirit.evolution.SevenVirtues.chastityMultiplier(
                    player.level().getGameTime() - state.virtueHeldSince);
        if (com.mcstudio.weaponspirit.evolution.SevenVirtues.active(weapon, Perk.VIRTUE_PATIENCE)) {
            int hits = com.mcstudio.weaponspirit.evolution.SevenVirtues.nextPatienceHit(
                    player, weapon, event.getEntity());
            if (hits == 1) {
                state.virtuePatienceFirstHitTargets.add(event.getEntity().getUUID());
                event.setAmount((float) (event.getAmount() * multiplier));
                return;
            }
            multiplier *= com.mcstudio.weaponspirit.evolution.SevenVirtues.patienceMultiplier(hits);
        }
        event.setAmount((float) (event.getAmount() * multiplier));
    }

    private static void applyMeleeScaling(LivingHurtEvent event, ServerPlayer player, ItemStack weapon,
                                          boolean sweepAllowed) {
        double mult = meleeMultiplier(player, weapon, event.getEntity());
        // Virtue damage modifiers are applied once in PerkEffects' final damage phase,
        // shared with every player-originated damage source.
        /*
         * 怠惰：蓄势加成已经吃到这一刀里了，立刻取走并清零。
         * 近战武器顺便把蓄势化成剑气（半档 5 倍 / 满档 10 倍大小与射程）；
         * 弓箭不走这里 —— 弓是拉弓松手时触发放大爆炸箭。
         */
        double slothBonus = com.mcstudio.weaponspirit.evolution.SevenSins.currentSlothBonus(player);
        int slothTier = com.mcstudio.weaponspirit.evolution.SevenSins.consumeSloth(player);
        if (slothTier > 0 && !(weapon.getItem() instanceof BowItem)) {
            com.mcstudio.weaponspirit.evolution.PerkEffects.sinSwordWave(player,
                    slothTier == 2 ? 10.0D : 5.0D, slothBonus);
        }

        float base = (float) (event.getAmount() * mult);
        double voidPct = PerkSet.multiplicative(weapon, Perk.VOID_EDGE);
        if (voidPct > 0.0D) {
            event.setAmount((float) (base * (1.0D - voidPct)));
            applyVoid(player, event.getEntity(), (float) (base * voidPct));
        } else {
            event.setAmount(base);
        }

        /*
         * 傲慢：**造成的伤害也是真实伤害**。
         * 把这一击整体改成原版虚空伤害（bypasses_armor / resistance / effects / invulnerability），
         * 护甲、抗性提升、保护附魔全部无效。
         */
        if (PerkSet.hasSin(weapon, Perk.SIN_PRIDE)) {
            float trueAmount = event.getAmount();
            event.setCanceled(true);
            com.mcstudio.weaponspirit.evolution.SevenSins.trueDamage(player, event.getEntity(), trueAmount);
            return;
        }

        double sweep = Math.min(1.0D, PerkSet.total(weapon, Perk.SWEEP));
        if (sweepAllowed && sweep > 0.0D && !player.isSprinting() && player.onGround() && mult > 1.0D) {
            sweepHit(player, event.getEntity(), (float) ((mult - 1.0D) * event.getAmount() * sweep));
        }
        double penetrate = PerkSet.total(weapon, Perk.PENETRATE);
        if (penetrate > 0.0D) {
            LifeHelper.reduceInvulnerableTime(event.getEntity(), penetrate);
        }
    }

    /** 投掷三叉戟：按**近战**结算（成长/处决/暴击/虚空/破防），不再走弓箭那条路。 */
    private static void applyThrownTrident(LivingHurtEvent event,
                                           net.minecraft.world.entity.projectile.ThrownTrident trident, long now) {
        if (trident.getPersistentData().getBoolean("life_trident_done")) {
            return; // 命中事件已经结算过，别重复扣血
        }
        com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info(
                "[weapon_spirit] trident-hurt: entered, owner={}", trident.getOwner());
        if (!(trident.getOwner() instanceof ServerPlayer player) || event.getEntity() == player) {
            return;
        }
        // 投掷三叉戟会把物品从背包拿走，所以先用“投掷瞬间缓存”的那把；
        // 缓存过期再退回手部 / 背包查找。
        ItemStack weapon = shooterWeapon(player, trident);
        if (weapon == null || !LifeHelper.isLifeWeapon(weapon)) {
            return;
        }
        if (isBlocked(player, weapon)) {
            event.setCanceled(true);
            return;
        }
        markUsed(player, weapon, now);
        applyMeleeScaling(event, player, weapon, false);
        tryTalk(player, weapon, LifeDialogues.Cat.COMBAT);
    }

    /**
     * 末影猎杀者：在**弹射物命中事件**里拦。
     *
     * 原版对末影人的“闪避”写在弹射物的 `onHitEntity` 里：检测到目标是末影人就直接 `return`，
     * 既不结算伤害也不派发 `LivingHurtEvent`（见 MC-109147）。所以之前那套 hurt 层拦截永远不会被触发。
     * 这里取消 impact 并自己结算伤害 + 上锁，末影人既不会闪、也会正常掉血。
     */
    @SubscribeEvent
    public static void onProjectileImpact(net.minecraftforge.event.entity.ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow)) return;
        if (arrow.getPersistentData().getBoolean("ws_kill_aura_arrow")) {
            LifeEnchant.LOGGER.info("[KILL_AURA_TRACE][SERVER][IMPACT] tick={} id={} pos={} motion={} result={} target={} hit={} owner={} removed={}",
                    arrow.level().getGameTime(), arrow.getUUID(), arrow.position(), arrow.getDeltaMovement(),
                    event.getRayTraceResult().getType(),
                    event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult h ? h.getEntity().getUUID() : "none",
                    event.getRayTraceResult().getLocation(), arrow.getOwner() == null ? "null" : arrow.getOwner().getUUID(),
                    arrow.isRemoved());
            com.mcstudio.weaponspirit.dev.LifeProbe.log("KILL_AURA", "SERVER IMPACT tick=%d id=%s pos=%s motion=%s target=%s hit=%s owner=%s removed=%s",
                    arrow.level().getGameTime(), arrow.getUUID(), arrow.position(), arrow.getDeltaMovement(),
                    event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult h ? h.getEntity().getUUID() : "none",
                    event.getRayTraceResult().getLocation(), arrow.getOwner() == null ? "null" : arrow.getOwner().getUUID(), arrow.isRemoved());
        }
        if (arrow.level().isClientSide) {
            return;
        }
        // 先处理「落点类」效果：方块命中与实体命中都算落点
        var ray = event.getRayTraceResult();
        net.minecraft.world.phys.Vec3 hitPos = null;
        LivingEntity target = null;
        if (ray instanceof net.minecraft.world.phys.EntityHitResult entityHit) {
            hitPos = entityHit.getLocation();
            if (entityHit.getEntity() instanceof LivingEntity living) {
                target = living;
            }
        } else if (ray instanceof net.minecraft.world.phys.BlockHitResult blockHit) {
            hitPos = blockHit.getLocation();
        }
        if (hitPos != null) {
            onArrowLanded(arrow, hitPos);
        }
        if (target == null) {
            return;
        }
        if (!tryHunterImpact(arrow, target)) {
            // 投掷三叉戟：不走 hurt 事件也能保证吃到近战加成（一次成型，不依赖事件细节）
            if (arrow instanceof net.minecraft.world.entity.projectile.ThrownTrident trident) {
                if (tryTridentImpact(trident, target)) {
                    event.setImpactResult(
                            net.minecraftforge.event.entity.ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                }
            }
            return;
        }
        // 跳过原版的 onHitEntity（末影人的“闪避 + 直接 return”就写在那里），伤害已经在里面结算
        event.setImpactResult(net.minecraftforge.event.entity.ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
    }

    /**
     * 爆炸箭的落点伤害 = 这支箭**实际会打出的伤害**（基础伤害 × 成长/暴击/神射倍率）× 爆炸比例。
     *
     * <p>抽成独立方法：一方便单测钉住“继承倍率”，二来落点结算只读一次，不会重复叠乘。</p>
     */
    public static float explosiveDamageOf(AbstractArrow arrow) {
        CompoundTag pd = arrow.getPersistentData();
        double explosive = pd.getDouble("life_arrow_explosive");
        if (explosive <= 0.0D) {
            return 0.0F;
        }
        double arrowMult = Math.max(1.0D, arrowMultiplier(arrow));
        double arrowDamage = Math.max(1.0D, arrow.getBaseDamage() * arrowMult);
        return (float) Math.max(1.0D, arrowDamage * explosive);
    }

    /**
     * 箭矢**落点**结算（实体命中与方块命中都走这里）：
     *
     * <ul>
     *   <li>爆炸箭：在落点炸一片区域伤害（之前只在箭上写了标记，从来没读取过 → 词条等于没有）；</li>
     *   <li>病娇弓箭大招：在落点生成黑洞（改成命中才触发，不再施法瞬间凭空开洞）。</li>
     * </ul>
     */
    public static void onArrowLanded(AbstractArrow arrow, net.minecraft.world.phys.Vec3 pos) {
        CompoundTag pd = arrow.getPersistentData();
        boolean handled = false;

        double explosive = pd.getDouble("life_arrow_explosive");
        if (explosive > 0.0D && !pd.getBoolean("life_arrow_exploded")) {
            pd.putBoolean("life_arrow_exploded", true);
            handled = true;
            if (arrow.getOwner() instanceof ServerPlayer shooter) {
                ItemStack bow = shooterWeapon(shooter, arrow);
                int stacks = Math.max(1, pd.getInt("life_arrow_explosive_radius"));
                int scale = Math.max(1, pd.getInt("life_arrow_explosive_scale"));
                double radius = (2.0D + 0.6D * stacks) * scale;
                float damage = explosiveDamageOf(arrow);
                // explode 内部走 applySecondaryDamage：只结算伤害，不触发任何词条副作用（剥夺 AI 等）
                com.mcstudio.weaponspirit.evolution.PerkEffects.explode(shooter, pos, damage, radius,
                        bow == null ? com.mcstudio.weaponspirit.util.LifePersona.COLD
                                : LifeHelper.personaOrCold(bow));
            }
        }

        if (handled) {
            arrow.discard(); // 落点效果已经结算，箭不再继续飞
        }
    }

    /**
     * 投掷三叉戟命中：直接按**近战**结算（三叉戟是近战武器，扔出去也该吃成长/词条）。
     *
     * @return true 表示已经处理，调用方应跳过原版 onHitEntity
     */
    public static boolean tryTridentImpact(net.minecraft.world.entity.projectile.ThrownTrident trident,
                                           LivingEntity target) {
        if (!(trident.getOwner() instanceof ServerPlayer player) || target == player) {
            return false;
        }
        if (trident.getPersistentData().getBoolean("life_trident_done")) {
            return false;
        }
        ItemStack weapon = shooterWeapon(player, trident);
        com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info(
                "[weapon_spirit] trident-impact: target={} weapon={} life={} baseDamage(vanilla-onhit)={}",
                target.getName().getString(), weapon == null ? "null" : weapon.getHoverName().getString(),
                weapon != null && LifeHelper.isLifeWeapon(weapon), trident.getBaseDamage());
        if (weapon == null || !LifeHelper.isLifeWeapon(weapon)) {
            return false;
        }
        if (isBlocked(player, weapon)) {
            trident.getPersistentData().putBoolean("life_trident_done", true);
            return true; // 被病娇独占拦下：这次不结算伤害
        }
        trident.getPersistentData().putBoolean("life_trident_done", true);
        double mult = meleeMultiplier(player, weapon, target);
        double damage = tridentBaseDamage(weapon, target) * mult;
        com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info(
                "[weapon_spirit] trident-impact: mult={} damage={} points={} level={}",
                mult, damage, LifeHelper.points(weapon), LifeHelper.level(weapon));
        applySecondaryDamage(player, target, (float) damage);
        // 三叉戟保留实体（它会继续飞/落地可捡），不 discard
        return true;
    }

    /**
     * 末影猎杀者的命中判定（抽出来给事件与测试共用）。
     *
     * @return true 表示这是一次「末影猎杀者」命中，伤害已由本方法结算
     */
    public static boolean tryHunterImpact(AbstractArrow arrow, LivingEntity target) {
        if (!(target instanceof net.minecraft.world.entity.monster.EnderMan ender)) {
            return false;
        }
        if (!(arrow.getOwner() instanceof ServerPlayer shooter)) {
            return false;
        }
        if (arrow.getPersistentData().getBoolean("life_hunter_done")) {
            return false; // 同一发弹射物只结算一次
        }
        ItemStack weapon = shooterWeapon(shooter, arrow);
        if (weapon == null || !hasEnderHunter(weapon)) {
            return false;
        }
        arrow.getPersistentData().putBoolean("life_hunter_done", true);
        com.mcstudio.weaponspirit.util.EnderLock.lock(ender,
                ender.level().getGameTime() + com.mcstudio.weaponspirit.util.EnderLock.LOCK_TICKS);

        /*
         * 关键：这里不能用 getBaseDamage() 直接结算，否则绕过成长/词条加成
         * ——用户实测“命中了但没伤害加成”就是这个原因。
         * 箭矢用弹射物上的词条倍率，投掷三叉戟用近战倍率（它本体是近战武器）。
         */
        double base;
        if (arrow instanceof net.minecraft.world.entity.projectile.ThrownTrident) {
            base = tridentBaseDamage(weapon, ender);
        } else {
            /*
             * 原版箭矢的伤害不是 baseDamage，而是 **速度 × baseDamage**（见 AbstractArrow#onHitEntity），
             * 之前只取 baseDamage 会让“命中末影人”的伤害低得离谱（用户报的“只继承特效”）。
             */
            double speed = arrow.getDeltaMovement().length();
            base = Math.max(1.0D, Math.ceil(speed * Math.max(1.0D, arrow.getBaseDamage())));
        }
        double mult;
        double voidPct;
        if (arrow instanceof net.minecraft.world.entity.projectile.ThrownTrident) {
            mult = meleeMultiplier(shooter, weapon, ender);
            voidPct = PerkSet.multiplicative(weapon, Perk.VOID_EDGE);
        } else {
            mult = arrowMultiplier(arrow);
            voidPct = Math.min(0.8D, arrow.getPersistentData().getDouble("life_arrow_void"));
        }
        float damage = (float) (base * mult * (1.0D - voidPct));
        if (voidPct > 0.0D) {
            applyVoid(shooter, ender, (float) (base * mult * voidPct));
        }

        /*
         * 注意：**必须用近战源**（playerAttack）结算。
         * 用箭/三叉戟的源会再次走进末影人 hurt 里那段“弹射物 → 闪避 return false”，伤害变成 0。
         */
        applySecondaryDamage(shooter, ender, damage);
        // 三叉戟不能 discard：投掷后物品已经离开背包，discard 会让它彻底消失（用户实测丢了）
        if (!(arrow instanceof net.minecraft.world.entity.projectile.ThrownTrident)) {
            arrow.discard();
        }
        if (ender.level() instanceof ServerLevel impactLevel) {
            impactLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                    ender.getX(), ender.getY() + 1.0D, ender.getZ(), 20, 0.4D, 0.6D, 0.4D, 0.3D);
        }
        return true;
    }

    /** 近战倍率（成长 / 处决 / 暴击），投掷三叉戟与近战共用。 */
    private static double meleeMultiplier(ServerPlayer player, ItemStack weapon, LivingEntity target) {
        double mult = com.mcstudio.weaponspirit.evolution.SevenVirtues.growthMultiplier(weapon);
        double execute = Math.min(3.0D, PerkSet.total(weapon, Perk.EXECUTE));
        if (execute > 0.0D && target.getHealth() < target.getMaxHealth() * 0.3F) {
            mult *= 1.0D + execute;
        }
        double crit = Math.min(3.0D, PerkSet.total(weapon, Perk.CRIT));
        if (com.mcstudio.weaponspirit.evolution.SevenSins.forcesCrit(weapon)) {
            // 暴怒之罪：必定暴击，且暴击伤害翻倍
            mult *= 1.0D + (crit > 0.0D ? crit * 2.0D : 1.0D);
        } else if (crit > 0.0D && isCrit(player)) {
            mult *= 1.0D + crit;
        }
        // 怠惰之罪：蓄势加成
        if (PerkSet.hasSin(weapon, Perk.SIN_SLOTH)) {
            com.mcstudio.weaponspirit.util.LifeRuntime.State sinState =
                    com.mcstudio.weaponspirit.util.LifeRuntime.of(player);
            if (sinState.sinSlothSince != Long.MIN_VALUE) {
                mult *= 1.0D + com.mcstudio.weaponspirit.evolution.SevenSins.slothBonus(
                        player.level().getGameTime() - sinState.sinSlothSince);
            }
        }
        return mult;
    }

    /**
     * 三叉戟的原版基础伤害。
     *
     * 注意：ThrownTrident#getBaseDamage() 返回的是 **2.0**（那个值给箭用的），
     * 真正打在生物身上的 8 点写在 ThrownTrident#onHitEntity 里：
     * loat f = 8.0F; if (living) f += EnchantmentHelper.getDamageBonus(tridentItem, living.getMobType());
     * 之前直接用 getBaseDamage() 所以“怎么都没有加成”（2×倍率 还是很小）。
     */
    private static double tridentBaseDamage(ItemStack weapon, LivingEntity target) {
        double base = 8.0D;
        if (weapon != null && !weapon.isEmpty() && target != null) {
            base += net.minecraft.world.item.enchantment.EnchantmentHelper.getDamageBonus(
                    weapon, target.getMobType());
        }
        return Math.max(1.0D, base);
    }

    /** 箭矢倍率（发射时写进弹射物 NBT 的那套：暴击 / 神射）。 */
    private static double arrowMultiplier(AbstractArrow arrow) {
        CompoundTag pd = arrow.getPersistentData();
        double mult = Math.max(1.0D, pd.getDouble(TAG_ARROW_MULT));
        // 致命箭不再给同一支箭加倍，改成额外一支「浮游炮箭」（见 spawnCritFunnel）
        double marksman = Math.min(1.5D, pd.getDouble("life_arrow_marksman"));
        if (marksman > 0.0D && arrow.getOwner() != null) {
            double distance = Math.sqrt(arrow.distanceToSqr(arrow.getOwner()));
            mult *= 1.0D + marksman * Math.min(1.0D, distance / 30.0D);
        }
        return mult;
    }

    /** 记录“刚刚投掷出去的三叉戟”（投掷后物品会离开背包，只能靠这份 NBT）。 */
    public static void rememberThrownTrident(ServerPlayer player, ItemStack stack, long expireAt) {
        // 必须存**完整的物品 NBT**（含 id/Count），只存 stack.getTag() 是取不回来的
        THROWN_TRIDENTS.put(player.getUUID(),
                new CachedTrident(stack.copy().save(new CompoundTag()), expireAt));
    }

    /**
     * 弹射物对应的「器灵武器」。
     *
     * 投掷三叉戟会把物品从手上拿走，所以不能只看主手：优先用投掷时缓存下来的那把。
     */
    private static ItemStack shooterWeapon(ServerPlayer player, AbstractArrow arrow) {
        if (arrow instanceof net.minecraft.world.entity.projectile.ThrownTrident) {
            // ① 弹射物上钉的 NBT（生成瞬间写入，最可靠）
            CompoundTag onArrow = arrow.getPersistentData().getCompound("life_trident_weapon");
            com.mcstudio.weaponspirit.LifeEnchant.LOGGER.info(
                    "[weapon_spirit] trident-weapon: arrowNbt={} cache={}",
                    onArrow.isEmpty() ? "empty" : "yes",
                    THROWN_TRIDENTS.containsKey(player.getUUID()));
            if (!onArrow.isEmpty()) {
                ItemStack fromArrow = ItemStack.of(onArrow);
                if (!fromArrow.isEmpty() && LifeHelper.isLifeWeapon(fromArrow)) {
                    return fromArrow;
                }
            }
            // ② 投掷瞬间的玩家缓存
            CachedTrident cached = THROWN_TRIDENTS.get(player.getUUID());
            if (cached != null && player.level().getGameTime() <= cached.expireAt()) {
                ItemStack restored = ItemStack.of(cached.tag());
                if (!restored.isEmpty() && LifeHelper.isLifeWeapon(restored)) {
                    return restored;
                }
            }
        }
        return creditedWeapon(player, arrow);
    }

    /** 投掷瞬间缓存的三叉戟（投出去之后物品会离开背包，之后只能靠这份 NBT）。 */
    private record CachedTrident(CompoundTag tag, long expireAt) {
    }

    private static final java.util.Map<UUID, CachedTrident> THROWN_TRIDENTS =
            new java.util.concurrent.ConcurrentHashMap<>();


    /** 这个词条只有弓与三叉戟能吃（箭矢 / 投掷三叉戟都算它的弹射物）。 */
    @SubscribeEvent
    public static void onRightClickTrident(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        // 投掷三叉戟会把物品从背包里拿走，所以必须在“准备投掷”的瞬间把 NBT 存下来
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof net.minecraft.world.item.TridentItem)
                || !LifeHelper.isLifeWeapon(stack)
                || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        THROWN_TRIDENTS.put(player.getUUID(),
                new CachedTrident(stack.copy().save(new CompoundTag()),
                        player.level().getGameTime() + 400L));
    }
    private static boolean hasEnderHunter(ItemStack stack) {
        return LifeHelper.isLifeWeapon(stack)
                && (stack.getItem() instanceof BowItem
                || stack.getItem() instanceof net.minecraft.world.item.TridentItem)
                && com.mcstudio.weaponspirit.evolution.PerkSet.stacks(stack,
                com.mcstudio.weaponspirit.evolution.Perk.ENDER_HUNTER) > 0;
    }

    /** 弓箭词条：击中时结算暴击 / 神射 / 虚空。 */
    private static void applyArrowPerks(LivingHurtEvent event, AbstractArrow arrow, long now) {
        CompoundTag pd = arrow.getPersistentData();
            double mult = pd.getDouble(TAG_ARROW_MULT);
        // 末影猎杀者：命中末影人时直接绕过它的闪避。
        // 取消原始 hurt（闪避就在它内部）+ 用 setHealth 结算伤害 + 给末影人上“禁止瞬移”的锁，
        // 否则取消伤害只是让它没掉血，人照样闪走（上一版实测无效就是这个原因）。
        if (event.getEntity() instanceof net.minecraft.world.entity.monster.EnderMan ender
                && arrow.getOwner() instanceof ServerPlayer hunter) {
            ItemStack hunterWeapon = creditedWeapon(hunter, arrow);
            if (hunterWeapon != null && hasEnderHunter(hunterWeapon)) {
                float amount = event.getAmount() * (float) Math.max(1.0D, mult);
                event.setCanceled(true);
                applySecondaryDamage(hunter, ender, amount);
                com.mcstudio.weaponspirit.util.EnderLock.lock(ender,
                        event.getEntity().level().getGameTime() + com.mcstudio.weaponspirit.util.EnderLock.LOCK_TICKS);
                return;
            }
        }
        // 致命箭不再给同一支箭加倍，改成额外一支「浮游炮箭」（见 spawnCritFunnel）
        double marksman = Math.min(1.5D, pd.getDouble("life_arrow_marksman"));
        if (marksman > 0.0D && arrow.getOwner() != null) {
            double distance = Math.sqrt(arrow.distanceToSqr(arrow.getOwner()));
            mult *= 1.0D + marksman * Math.min(1.0D, distance / 30.0D);
        }
        if (mult > 1.0D) {
            double voidPct = Math.min(0.8D, pd.getDouble("life_arrow_void"));
            float base = (float) (event.getAmount() * mult);
            if (voidPct > 0.0D && arrow.getOwner() instanceof ServerPlayer shooter) {
                event.setAmount((float) (base * (1.0D - voidPct)));
                applyVoid(shooter, event.getEntity(), (float) (base * voidPct));
            } else {
                event.setAmount(base);
            }
        }
        if (event.getSource().getEntity() instanceof ServerPlayer shooter) {
            shooter.getPersistentData().putLong(PD_LAST_COMBAT, now);
        }
        double penetrate = Math.min(1.0D, pd.getDouble("life_arrow_penetrate"));
        if (penetrate > 0.0D) {
            LifeHelper.reduceInvulnerableTime(event.getEntity(), penetrate);
        }
    }

    private static boolean isCrit(ServerPlayer player) {
        return player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable()
                && !player.isInWater() && !player.hasEffect(MobEffects.BLINDNESS)
                && !player.isPassenger() && !player.isSprinting();
    }

    /** 虚空伤害：走自定义 damage_type（已加入 bypasses_armor / bypasses_invulnerability 标签）。 */
    private static void applyVoid(ServerPlayer player, LivingEntity victim, float amount) {
        if (amount <= 0.0F || !victim.isAlive()) {
            return;
        }
        var registry = player.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
        var holder = registry.getHolderOrThrow(LifeDamageTypes.VOID);
        applyingSecondary = true;
        try {
            victim.hurt(new net.minecraft.world.damagesource.DamageSource(holder, player), amount);
        } finally {
            applyingSecondary = false;
        }
    }

    /** 横扫继承：对主目标附近的其他敌对生物补一段加成伤害。 */
    private static void sweepHit(ServerPlayer player, LivingEntity mainTarget, float damage) {
        if (damage <= 0.0F) {
            return;
        }
        var victims = player.level().getEntitiesOfClass(LivingEntity.class,
                mainTarget.getBoundingBox().inflate(1.0D),
                e -> e != mainTarget && e != player && e.isAlive() && !(e instanceof Player));
        for (LivingEntity victim : victims) {
            applyingSecondary = true;
            try {
                victim.hurt(player.damageSources().playerAttack(player), damage);
            } finally {
                applyingSecondary = false;
            }
        }
    }

    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getEntity().level().isClientSide) {
            return;
        }
        // 连发/拉弓加速自己放箭后的十几 tick 内，原版还会补一发最小蓄力的废箭 —— 掐掉。
        // 注意：**自己放的那一箭不能掐**（autoFiring），否则连发会一发之后就哑火。
        if (!autoFiring) {
            long suppressUntil = player.getPersistentData().getLong(PD_BOW_SUPPRESS);
            if (suppressUntil > 0L && player.level().getGameTime() < suppressUntil) {
                com.mcstudio.weaponspirit.dev.LifeProbe.log("ARROW", "ArrowLoose 被抑制窗口取消：now=%d 抑制到=%d", 
                        player.level().getGameTime(), suppressUntil);
                event.setCanceled(true);
                return;
            }
        }
        ItemStack bow = event.getBow();
        if (!LifeHelper.isLifeWeapon(bow)) {
            return;
        }
        if (isBlocked(player, bow)) {
            event.setCanceled(true);
            return;
        }
        long now = player.level().getGameTime();
        CompoundTag pd = player.getPersistentData();
        /*
         * 疾弦（QUICK_DRAW）：现在不再替玩家放箭（非连发时和原版一致，松手才发射），
         * 改成**松手时按满蓄力结算威力**——蓄力到词条要求的时间就算拉满。
         * 这样词条依然有用（拉得快），但手感与原版完全一致。
         */
        double quick = Math.min(1.5D, PerkSet.total(bow, Perk.QUICK_DRAW));
        if (quick > 0.0D && event.getCharge() > 0 && event.getCharge() < 20) {
            int required = LifeHelper.bowDrawTicks(quick, 20);
            if (event.getCharge() >= Math.max(1, required)) {
                event.setCharge(20);
            }
        }
        pd.putDouble(PD_ARROW_MULT, com.mcstudio.weaponspirit.evolution.SevenVirtues.growthMultiplier(bow));
        // 弓箭词条快照到玩家身上，等箭矢生成时再搬到箭上
        pd.putDouble("life_arrow_void", Math.min(0.8D, PerkSet.total(bow, Perk.VOID_ARROW)));
        pd.putDouble("life_arrow_marksman", Math.min(1.5D, PerkSet.total(bow, Perk.MARKSMAN)));
        pd.putDouble("life_arrow_rapid", Math.min(0.8D, PerkSet.total(bow, Perk.RAPID)));
        pd.putDouble("life_arrow_swift", Math.min(0.6D, PerkSet.total(bow, Perk.SWIFT)));
        pd.putDouble("life_arrow_explosive", PerkSet.isEnabled(bow, Perk.EXPLOSIVE_ARROW)
                ? Math.min(0.9D, PerkSet.total(bow, Perk.EXPLOSIVE_ARROW)) : 0.0D);
        pd.putInt("life_arrow_explosive_radius", PerkSet.stacks(bow, Perk.EXPLOSIVE_ARROW));
        /*
         * 怠惰 · 弓形态：**拉弓松手出箭**这一步消耗蓄势，把这一箭变成放大爆炸范围的爆炸箭
         * （半档 5 倍 / 满档 10 倍半径）。近战那条路径不管弓。
         */
        double slothBonus = com.mcstudio.weaponspirit.evolution.SevenSins.currentSlothBonus(player);
        int slothTier = com.mcstudio.weaponspirit.evolution.SevenSins.consumeSloth(player);
        if (slothTier > 0) {
            pd.putDouble("life_arrow_explosive",
                    Math.max(pd.getDouble("life_arrow_explosive"), 0.6D));
            pd.putInt("life_arrow_explosive_scale", slothTier == 2 ? 10 : 5);
        } else {
            pd.putInt("life_arrow_explosive_scale", 1);
        }
        // Snapshot before consumeSloth clears the charge; also applies below the area-effect threshold.
        pd.putDouble(PD_ARROW_MULT, pd.getDouble(PD_ARROW_MULT) * (1.0D + slothBonus));
        pd.putInt("life_arrow_pierce", PerkSet.stacks(bow, Perk.PIERCE));
        pd.putDouble("life_arrow_penetrate", Math.min(1.0D, PerkSet.total(bow, Perk.PENETRATE)));
        pd.putBoolean("life_arrow_crit",
                PerkSet.total(bow, Perk.CRIT_ARROW) > 0.0D
                        && player.getRandom().nextDouble() < Math.min(0.9D, PerkSet.total(bow, Perk.CRIT_ARROW)));
        pd.putLong(PD_ARROW_EXP, now + 60L);
        if (pd.getBoolean("life_arrow_crit")) {
            spawnCritFunnel(player, bow);
        }
        markUsed(player, bow, now);
        queueBreakCheck(player, bow);
        tryTalk(player, bow, LifeDialogues.Cat.COMBAT);
    }

    /** 杀敌里程碑成就：百杀 / 千杀 / 万杀。 */
    /**
     * 杀敌里程碑成就（修罗之恋 / 千本樱 / 血色婚礼）。
     *
     * <p>成就文案是「**与器灵**并肩杀掉 N 个敌人」，所以**必须已经觉醒**才发。
     * 之前只看总击杀数：1 级武器（没有魔力、永远不会觉醒）杀满 100 只也会拿到「修罗之恋」，
     * 玩家看到的却是“成就到手但武器没觉醒”（用户报的问题）。
     * 现在觉醒之前的击杀只累计数值；觉醒那一刻之后，每次击杀都会把已达成的里程碑补发一遍。</p>
     */
    private static void grantKillMilestones(ServerPlayer player, ItemStack weapon) {
        /*
         * 成就文案是「与器灵并肩」，所以**必须已经觉醒**，而觉醒的前提本来就是「器灵 II」。
         * 这里两个条件都显式判一遍：1 级武器（永远不觉醒）不可能再拿到任何杀敌里程碑成就。
         */
        if (weapon == null || weapon.isEmpty()
                || LifeHelper.level(weapon) < 2
                || !LifeHelper.isAwakened(weapon)) {
            return;
        }
        int kills = LifeHelper.kills(weapon);
        if (kills >= 100) {
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_100);
        }
        if (kills >= 1_000) {
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_1000);
        }
        if (kills >= 10_000) {
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.KILLS_10000);
        }
    }

    private static void markUsed(ServerPlayer player, ItemStack weapon, long now) {
        player.getPersistentData().putLong(PD_LAST_COMBAT, now);
        player.getPersistentData().putLong(PD_LAST_ACTION, now);
        if (LifeHelper.isAwakened(weapon)) {
            LifeRuntime.of(player).lastUse.put(LifeHelper.weaponId(weapon), now);
        }
    }

    @SubscribeEvent
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof AbstractArrow arrow)) {
            return;
        }
        if (!(arrow.getOwner() instanceof ServerPlayer shooter)) {
            return;
        }
        // 投掷三叉戟：一生成就把“这把三叉戟的物品 NBT”钉在弹射物上（最可靠，不依赖任何时序）
        if (arrow instanceof net.minecraft.world.entity.projectile.ThrownTrident) {
            ItemStack held = shooter.getMainHandItem();
            if (LifeHelper.isLifeWeapon(held) && held.getItem() instanceof net.minecraft.world.item.TridentItem) {
                arrow.getPersistentData().put("life_trident_weapon", held.copy().save(new CompoundTag()));
            }
        }
        CompoundTag pd = shooter.getPersistentData();
        long exp = pd.getLong(PD_ARROW_EXP);
        if (exp > 0L && shooter.level().getGameTime() <= exp) {
            double mult = pd.getDouble(PD_ARROW_MULT);
            if (mult > 1.0D) {
                arrow.getPersistentData().putDouble(TAG_ARROW_MULT, mult);
            }
            arrow.getPersistentData().putDouble("life_arrow_void", pd.getDouble("life_arrow_void"));
            arrow.getPersistentData().putDouble("life_arrow_marksman", pd.getDouble("life_arrow_marksman"));
            arrow.getPersistentData().putDouble("life_arrow_penetrate", pd.getDouble("life_arrow_penetrate"));
            arrow.getPersistentData().putBoolean("life_arrow_crit", pd.getBoolean("life_arrow_crit"));
            int pierce = pd.getInt("life_arrow_pierce");
            if (pierce > 0) {
                arrow.setPierceLevel((byte) Math.min(7, arrow.getPierceLevel() + pierce));
            }
            double rapid = pd.getDouble("life_arrow_rapid");
            double swift = pd.getDouble("life_arrow_swift");
            double explosive = pd.getDouble("life_arrow_explosive");
            if (explosive > 0.0D) {
                arrow.getPersistentData().putDouble("life_arrow_explosive", explosive);
                arrow.getPersistentData().putInt("life_arrow_explosive_radius", pd.getInt("life_arrow_explosive_radius"));
                arrow.getPersistentData().putInt("life_arrow_explosive_scale", pd.getInt("life_arrow_explosive_scale"));
            }
            if (rapid > 0.0D || swift > 0.0D) {
                arrow.setDeltaMovement(arrow.getDeltaMovement().scale(1.0D + rapid + swift));
            }
            // 千杀以上：箭矢可以穿透「免疫弹射物」的护盾（凋零半血护盾等）
            ItemStack bow = shooter.getMainHandItem();
            if (LifeHelper.isLifeWeapon(bow) && bow.getItem() instanceof BowItem
                    && LifeHelper.kills(bow) >= com.mcstudio.weaponspirit.config.LifeConfig.shieldPierceKills()) {
                arrow.getPersistentData().putBoolean(TAG_SHIELD_PIERCE, true);
            }
        }
    }

    /** 这个目标是否处于「免疫弹射物」的状态（目前只有原版凋零半血，外加模组自定义标记）。 */
    private static boolean isShieldedTarget(LivingEntity target) {
        if (target.getPersistentData().getBoolean("weapon_spirit_shield_pierce_target")) {
            return true;
        }
        return target.getType() == net.minecraft.world.entity.EntityType.WITHER
                && target.getHealth() <= target.getMaxHealth() / 2.0F;
    }

    /** 待确认的重铸（武器 UUID + 过期 time）。 */
    private record RestoreCheck(java.util.UUID weaponId, long expireAt) {
    }

    /** 打在这次“重铸成品”上的标记：玩家从铁砧里取走时据此发成就（比轮询背包可靠）。 */
    private static final String TAG_RESTORED_PENDING = "life_restored_pending";

    private static final java.util.Map<java.util.UUID, RestoreCheck> RESTORE_PENDING =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 重铸成就的真正触发点：玩家**从铁砧里取走**成品的那一刻。
     *
     * <p>之前只靠 {@link #checkPendingRestore} 每秒扫一次背包，遇到“1 个灵魂精粹修出来只剩 1 点耐久”
     * 的武器时经常还没扫到就被打碎/换手，表现就是“必须修满耐久才给成就”。</p>
     */
    @SubscribeEvent
    public static void onAnvilTaken(net.minecraftforge.event.entity.player.AnvilRepairEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack result = event.getOutput();
        if (result.isEmpty() || !result.hasTag()
                || !result.getTag().getBoolean(TAG_RESTORED_PENDING)) {
            return;
        }
        result.getTag().remove(TAG_RESTORED_PENDING);
        RESTORE_PENDING.remove(player.getUUID());
        com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, result, com.mcstudio.weaponspirit.util.AdvancementGrants.RESTORED);
    }

    private static final java.util.Map<java.util.UUID, Integer> PIERCE_PENDING = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 穿透「免疫弹射物」的护盾。
     *
     * 原版里这类免疫是在 hurt() 内部直接 return false（不触发 LivingHurtEvent），
     * 所以判据是：命中后一 tick 内如果这把箭没有触发过伤害事件，就认定被挡了，
     * 改用非弹射物伤害强制穿透。普通命中绝不会走到这里。
     */
    @SubscribeEvent
    public static void onShieldPierce(net.minecraftforge.event.entity.ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || arrow.level().isClientSide) {
            return;
        }
        if (!arrow.getPersistentData().getBoolean(TAG_SHIELD_PIERCE)) {
            return;
        }
        if (!(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)) {
            return;
        }
        if (!(arrow.getOwner() instanceof ServerPlayer shooter) || !(arrow.level() instanceof ServerLevel level)) {
            return;
        }
        // 只有真正会免疫弹射物的目标才走穿透：凋零半血、或被别的模组标记过的目标
        if (!isShieldedTarget(target)) {
            return;
        }
        // 记下「这把箭打这个目标」，同 tick 内如果 LivingHurtEvent 触发过就说明正常命中了
        PIERCE_PENDING.put(target.getUUID(), arrow.getId());
        float expected = (float) Math.max(1.0D, arrow.getBaseDamage());
        int arrowId = arrow.getId();
        level.getServer().execute(() -> {
            Integer pending = PIERCE_PENDING.get(target.getUUID());
            if (pending == null || pending != arrowId) {
                return; // 已经被伤害事件确认（或被别的箭覆盖）
            }
            PIERCE_PENDING.remove(target.getUUID());
            if (!target.isAlive() || target.level() != level) {
                return;
            }
            // 完全没触发伤害事件 = 被「免疫弹射物」挡了：用非弹射物伤害强制穿透
            arrow.discard();
            float before = target.getHealth();
            target.invulnerableTime = 0;
            target.hurt(level.damageSources().indirectMagic(shooter, shooter), expected);
            if (target.getHealth() >= before - 1.0E-4F) {
                target.setHealth(Math.max(0.0F, before - expected));
            }
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    24, 0.4D, 0.4D, 0.4D, 0.3D);
            shooter.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(shooter), "ui.LifeEvents.1591.0")).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(shooter, shooter.getMainHandItem(), com.mcstudio.weaponspirit.util.AdvancementGrants.PIERCE);
        });
    }

    /** 我们的箭真的造成伤害了 → 撤销穿盾待办（普通命中绝不再弹提示、不再补伤害）。 */
    @SubscribeEvent
    public static void onArrowReallyHit(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            PIERCE_PENDING.remove(event.getEntity().getUUID(), arrow.getId());
        }
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        // 染血之枪的压制：命中后一段时间内该实体无法回血（含生命恢复、瞬间治疗、饱和回复）
        if (com.mcstudio.weaponspirit.evolution.PerkEffects.healingLocked(event.getEntity())) {
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            FrenzyManager.onHeal(player, event.getAmount());
        }
    }

    /** 非大招的二级攻击（剑气/光环）：套用贞洁、谦逊、慷慨与宽容规则。 */
    public static void applyVirtueSecondaryDamage(ServerPlayer player, LivingEntity target, float amount) {
        if (target == null || !target.isAlive() || amount <= 0.0F) return;
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon)) {
            applySecondaryDamage(player, target, amount);
            return;
        }
        double multiplier = com.mcstudio.weaponspirit.evolution.SevenVirtues.humilityMultiplier(weapon);
        LifeRuntime.State state = LifeRuntime.of(player);
        if (com.mcstudio.weaponspirit.evolution.SevenVirtues.active(weapon, Perk.VIRTUE_CHASTITY)
                && java.util.Objects.equals(state.virtueHeldId, LifeHelper.weaponIdOrNull(weapon)))
            multiplier *= com.mcstudio.weaponspirit.evolution.SevenVirtues.chastityMultiplier(
                    player.level().getGameTime() - state.virtueHeldSince);
        if (com.mcstudio.weaponspirit.evolution.SevenVirtues.active(weapon, Perk.VIRTUE_PATIENCE)) {
            int hits = com.mcstudio.weaponspirit.evolution.SevenVirtues.nextPatienceHit(player, weapon, target);
            if (hits == 1) {
                float health = target.getHealth();
                amount = (float) (Math.min(amount * multiplier, Math.max(0.0F, health - 1.0F))
                        / Math.max(0.000001D, multiplier));
            } else {
                multiplier *= com.mcstudio.weaponspirit.evolution.SevenVirtues.patienceMultiplier(hits);
            }
        }
        applySecondaryDamage(player, target, (float) (amount * multiplier));
    }

    /** 供大招 / 横扫 / 挡刀使用：施加一段不再吃本模组加成的伤害。 */
    public static void applySecondaryDamage(ServerPlayer player, LivingEntity target, float amount) {
        applySecondaryDamage(player, target, player.damageSources().playerAttack(player), amount);
    }

    /** 指定伤害来源的二次结算（箭矢用箭的源、三叉戟用三叉戟的源，护甲/附魔才算得对）。 */
    public static void applySecondaryDamage(ServerPlayer player, LivingEntity target,
                                            net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (amount <= 0.0F || !target.isAlive()) {
            return;
        }
        applyingSecondary = true;
        try {
            // 关键：目标刚被箭/刀打过时 invulnerableTime=20，不清掉这段伤害会被无敌帧吞掉
            target.invulnerableTime = 0;
            target.hurt(source, amount);
        } finally {
            applyingSecondary = false;
        }
    }

    // ------------------------------------------------------------------ 大招（Shift + 右键）



    /**
     * 万杀阶段之后：连 /kill、虚空这类“特殊击杀”也能挡掉 —— 直接取消这次死亡事件。
     *
     * 之前失效的原因：它和普通挡刀共用 lastGuardTick（挡过一次刀就进 5 分钟冷却），
     * 而普通挡刀会把耐久打到 1，又撞上“非病娇低于半耐久不挡”的门槛；不可破坏的武器还被
     * isDamageableItem() 直接排除。现在改成：
     *  - 独立计时，唯一限制是 30 秒内置冷却（不毁武器也没法让主人一直赖着不死）；
     *  - 不看耐久门槛；能损坏的武器挡完照样掉到 1 耐久，病娇半耐久以下仍自毁掉残片；
     *  - HIGHEST 优先级，抢在别的模组之前处理。
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (event.isCanceled() || player.isSpectator()) {
            return;
        }
        ItemStack weapon = findGuardian(player);
        if (weapon == null) {
            return;
        }
        LifePersona persona = LifeHelper.persona(weapon);
        if (persona == null) {
            return;
        }
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        if (!LifeGuard.canSuperGuard(LifeHelper.kills(weapon), LifeConfig.ultimateUnlockKills(),
                state.lastSuperGuardTick, now)) {
            return; // 没到万杀档，或 30 秒内置冷却还没走完
        }
        int maxDamage = weapon.getMaxDamage();
        boolean yandere = persona.isYandere();
        boolean diligence = com.mcstudio.weaponspirit.evolution.SevenVirtues.active(weapon, Perk.VIRTUE_DILIGENCE);
        boolean sacrifice = !diligence && yandere && weapon.isDamageableItem()
                && LifeGuard.durabilityBelowHalf(weapon.getDamageValue(), maxDamage);

        event.setCanceled(true);
        state.lastSuperGuardTick = now;
        player.setHealth(1.0F);
        // 表现层（buff / 提示 / 发包）需要连接；断线竞态下 connection 可能不可用，跳过即可
        boolean online = LifeHelper.hasConnection(player);
        if (online) {
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(), player.getY() + 1.0D, player.getZ(), 120, 0.8D, 1.2D, 0.8D, 0.6D);
        }
        LifeHelper.addGuardCount(weapon);
        GuardEffects.apply(player, sacrifice ? weapon.copy() : weapon);

        if (sacrifice) {
            ItemStack shattered = weapon.copy();
            removeFromInventory(player, weapon);
            ItemStack fragment = LifeHelper.createFragment(shattered);
            if (!player.getInventory().add(fragment)) {
                player.drop(fragment, false);
            }
            if (online) {
                LifeNetwork.sendGuard(player, shattered, true);
                forceSpeak(player, shattered, LifeDialogues.Cat.SAVE_SACRIFICE);
                com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, shattered, com.mcstudio.weaponspirit.util.AdvancementGrants.GUARD_SAVE);
            }
        } else {
            if (!diligence && weapon.isDamageableItem() && maxDamage > 0) {
                weapon.setDamageValue(Math.max(0, maxDamage - 1));
            }
            if (online) {
                LifeNetwork.sendGuard(player, weapon, false);
                forceSpeak(player, weapon, LifeDialogues.Cat.SAVE);
                com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, weapon, com.mcstudio.weaponspirit.util.AdvancementGrants.GUARD_SAVE);
            }
        }
    }

    /** 领域每秒结算用的伤害入口：走魔法伤害，不吃护甲，也不会因为 i-frame 被吞。 */
    public static void applySecondaryDomainDamage(ServerPlayer player, LivingEntity target, float amount) {
        if (target == null || !target.isAlive() || amount <= 0.0F) {
            return;
        }
        var source = target.damageSources().indirectMagic(player, player);
        target.invulnerableTime = 0;
        target.hurt(source, amount);
    }

    /**
     * 「护主」+「格挡」+ 传说词条：手持器灵武器时按词条减伤。
     *
     *  - 护主：受击伤害 × (1 - 百分比)，多词条叠加，但总减伤封顶 60%；
     *  - 格挡：每次受击固定减伤 = 基础值 × (1 + 0.15 × 攻击力)，0.2 秒（4 tick）内置冷却；
     *    完全挡下时按配置播放铁砧音效。
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon)) {
            return;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F) {
            return;
        }
        double guardPct = PerkSet.multiplicative(weapon, Perk.GUARD);
        if (guardPct > 0.0D) {
            amount = LifeGuard.applyGuard(amount, guardPct);
        }
        double blockBase = PerkSet.total(weapon, Perk.BLOCK);
        if (blockBase > 0.0D) {
            LifeRuntime.State state = LifeRuntime.of(player);
            long now = player.level().getGameTime();
            if (LifeHelper.devNoCooldown(player) || now >= state.nextBlockTick) {
                state.nextBlockTick = now + 4L; // 0.2 秒内置冷却
                float reduction = LifeGuard.blockReduction(blockBase,
                        player.getAttributeValue(Attributes.ATTACK_DAMAGE));
                if (reduction >= amount) {
                    event.setCanceled(true);
                    event.setAmount(0.0F);
                    if (LifeConfig.blockSound()) {
                        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7F, 1.6F);
                    }
                    return;
                }
                amount -= reduction;
            }
        }
        event.setAmount(Math.max(0.0F, amount));
    }

    // ------------------------------------------------------------------ 替死

    @SubscribeEvent
    public static void onLethalDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (player.isCreative() || player.isSpectator() || player.isInvulnerable()) {
            return;
        }
        if (event.getAmount() <= 0.0F || event.getAmount() < player.getHealth()) {
            return;
        }
        LifeRuntime.State state = LifeRuntime.of(player);
        long now = player.level().getGameTime();
        if (state.lastGuardTick != Long.MIN_VALUE && now - state.lastGuardTick < GUARD_COOLDOWN) {
            return;
        }
        ItemStack weapon = findGuardian(player);
        if (weapon == null) {
            return;
        }
        LifePersona persona = LifeHelper.persona(weapon);
        if (persona == null || !weapon.isDamageableItem() || weapon.getMaxDamage() <= 0) {
            return;
        }
        int maxDamage = weapon.getMaxDamage();
        boolean yandere = persona.isYandere();
        if (!LifeGuard.canGuard(LifeHelper.kills(weapon), yandere, weapon.getDamageValue(), maxDamage)) {
            return;
        }
        boolean diligence = com.mcstudio.weaponspirit.evolution.SevenVirtues.active(weapon, Perk.VIRTUE_DILIGENCE);
        boolean sacrifice = !diligence && LifeGuard.sacrifices(yandere, weapon.getDamageValue(), maxDamage);

        event.setAmount(0.0F);
        event.setCanceled(true);
        state.lastGuardTick = now;

        player.setHealth(1.0F);
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(), player.getY() + 1.0D, player.getZ(), 80, 0.6D, 1.0D, 0.6D, 0.5D);
        }
        LifeHelper.addGuardCount(weapon);
        GuardEffects.apply(player, sacrifice ? weapon.copy() : weapon);

        if (sacrifice) {
            ItemStack shattered = weapon.copy();
            removeFromInventory(player, weapon);
            // 自毁也要留下残片（保留全部标签），否则病娇挡一次刀就彻底没了
            ItemStack fragment = LifeHelper.createFragment(shattered);
            if (!player.getInventory().add(fragment)) {
                player.drop(fragment, false);
            }
            LifeNetwork.sendGuard(player, shattered, true);
            forceSpeak(player, shattered, LifeDialogues.Cat.SAVE_SACRIFICE);
        } else {
            if (!diligence) weapon.setDamageValue(Math.max(0, maxDamage - 1));
            LifeNetwork.sendGuard(player, weapon, false);
            forceSpeak(player, weapon, LifeDialogues.Cat.SAVE);
        }
    }

    /**
     * 找“守护者”：主手优先，其次副手、快捷栏、背包、护甲槽 —— 放背包里也能挡刀，不必手持。
     */
    /** 死亡时快照的武器 NBT（key = 玩家 UUID），重生后第一刻取出来开口。 */
    private static final java.util.Map<java.util.UUID, CompoundTag> PENDING_DEATH_WEAPON =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 玩家真的死了（没被挡刀救回来）：把当时那把器灵快照下来，留到重生再说话。
     *
     * <p>死亡界面会盖住聊天框，死亡瞬间说的台词玩家基本看不见，所以这里只记账。
     * 快照的是物品 NBT 副本，武器掉在原地/被岩浆吞了都不影响它把这句话说完。</p>
     *
     * <p>优先级 LOWEST：必须跑在 {@link #onPlayerDeath}（HIGHEST，挡刀会 setCanceled）之后，
     * 否则每次挡刀成功都会误记一次死亡。</p>
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void recordDeathWeapon(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (event.isCanceled()) {
            return; // 挡刀救回来了，不是真的死
        }
        ItemStack weapon = findGuardian(player);
        if (weapon == null) {
            return;
        }
        PENDING_DEATH_WEAPON.put(player.getUUID(), weapon.copy().save(new CompoundTag()));
    }

    /** 重生：取出死亡时那份快照，让器灵说一句（走 tryTalk，吃概率与冷却）。 */
    @SubscribeEvent
    public static void onRespawn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag snapshot = PENDING_DEATH_WEAPON.remove(player.getUUID());
        if (snapshot == null) {
            return;
        }
        ItemStack weapon = ItemStack.of(snapshot);
        if (weapon.isEmpty()) {
            return;
        }
        tryTalk(player, weapon, LifeDialogues.Cat.PLAYER_DEATH);
    }

    /** 测试与诊断用：当前有没有挂着的死亡快照。 */
    public static boolean hasPendingDeathWeapon(java.util.UUID playerId) {
        return PENDING_DEATH_WEAPON.containsKey(playerId);
    }

    /** 测试用：清空死亡快照，避免用例之间互相影响。 */
    public static void clearPendingDeathWeapons() {
        PENDING_DEATH_WEAPON.clear();
    }

    private static ItemStack findGuardian(ServerPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (isGuardian(main)) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (isGuardian(off)) {
            return off;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (isGuardian(stack)) {
                return stack;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (isGuardian(stack)) {
                return stack;
            }
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (isGuardian(stack)) {
                return stack;
            }
        }
        return null;
    }

    private static boolean isGuardian(ItemStack stack) {
        return LifeHelper.isLifeWeapon(stack) && LifeHelper.isAwakened(stack);
    }

    private static void removeFromInventory(ServerPlayer player, ItemStack stack) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (LifeHelper.sameWeapon(player.getInventory().getItem(i), stack)) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
                break;
            }
        }
        if (LifeHelper.sameWeapon(player.getMainHandItem(), stack)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        if (LifeHelper.sameWeapon(player.getOffhandItem(), stack)) {
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
    }

    /** 死亡时收起领域与灵光，避免原地留光。 */
    @SubscribeEvent
    public static void onDeathCleanup(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        com.mcstudio.weaponspirit.evolution.UltimateManager.cancelCharge(player);
        com.mcstudio.weaponspirit.evolution.UltimateDomain.clear(player);
        if (player.level() instanceof ServerLevel level) {
            com.mcstudio.weaponspirit.registry.ModBlocks.clear(level, player.getUUID());
        }
    }

    /** 下线时同样清干净。 */
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        com.mcstudio.weaponspirit.evolution.UltimateDomain.clear(player);
        if (player.level() instanceof ServerLevel level) {
            com.mcstudio.weaponspirit.registry.ModBlocks.clear(level, player.getUUID());
        }
    }

    /** 换维度也会把旧世界的灵光清掉。 */
    @SubscribeEvent
    public static void onDimensionCleanup(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getFrom() != null && player.server != null) {
            ServerLevel from = player.server.getLevel(event.getFrom());
            if (from != null) {
                com.mcstudio.weaponspirit.registry.ModBlocks.clear(from, player.getUUID());
            }
        }
        com.mcstudio.weaponspirit.evolution.UltimateDomain.clear(player);
    }

    /** 全局清扫：GLOW 方块残留超过 15 秒自动收回。 */
    @SubscribeEvent
    public static void onLevelSweep(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        if (level.getGameTime() % 100L == 0L) {
            com.mcstudio.weaponspirit.registry.ModBlocks.sweep(level, level.getGameTime());
        }
        // 末影猎杀者的兜底：被锁定的末影人一旦瞬移走就被拉回来
        com.mcstudio.weaponspirit.util.EnderLock.tick();
    }

    /**
     * 末影猎杀者锁定期间，末影人的瞬移一律取消。
     *
     * 1.20.1 里末影人的瞬移会派发 `EntityTeleportEvent.EnderEntity`（Forge 在 `EnderMan.teleport` 打的补丁），
     * 这里取消它；万一还有别的传送路径（比如被别的模组托管），
     * `EnderLock.tick()` 的「位移超过 6 格就拉回」兜底。
     */
    @SubscribeEvent
    public static void onEnderEntityTeleport(net.minecraftforge.event.entity.EntityTeleportEvent.EnderEntity event) {
        if (com.mcstudio.weaponspirit.util.EnderLock.locked(event.getEntityLiving())) {
            event.setCanceled(true);
        }
    }
    // ------------------------------------------------------------------ 破碎 / 铁砧 / 睡觉 / 钓鱼

    /** 耐久掉光：不毁掉，换成保留全部标签的残片。 */
    @SubscribeEvent
    public static void onDestroyed(PlayerDestroyItemEvent event) {
        ItemStack original = event.getOriginal();
        if (original.isEmpty() || !LifeHelper.isLifeWeapon(original)) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack fragment = LifeHelper.createFragment(original);
        if (!player.getInventory().add(fragment)) {
            player.drop(fragment, false);
        }
        forceSpeak(player, original, LifeDialogues.Cat.BROKEN);
    }

    /** 「人性」重铸的保险：万一被原版铁砧吃掉，下一 tick 补回来。 */
    private record HumanityRestore(java.util.UUID weaponId, int humanityBefore, long expireAt) {
    }

    private static final java.util.Map<java.util.UUID, HumanityRestore> HUMANITY_PENDING =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** 数背包（含副手）里「人性」的总数。 */
    private static int countHumanity(ServerPlayer player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.HUMANITY.get())) {
                count += stack.getCount();
            }
        }
        if (player.getOffhandItem().is(ModItems.HUMANITY.get())) {
            count += player.getOffhandItem().getCount();
        }
        return count;
    }

    /** 背包 + 铁砧材料格里的「人性」总数（材料格里的也要算，否则统计会漏）。 */
    private static int humanityTotal(ServerPlayer player) {
        int total = countHumanity(player);
        if (player.containerMenu instanceof net.minecraft.world.inventory.AnvilMenu anvil) {
            ItemStack inSlot = anvil.getSlot(1).getItem();
            if (inSlot.is(ModItems.HUMANITY.get())) {
                total += inSlot.getCount();
            }
        }
        return total;
    }

    /**
     * 铁砧取走成品后核对「人性」数量：少了就补回来。
     *
     * 之前只统计背包、不统计铁砧材料格，导致“取走瞬间材料格被清空”这件事完全看不出来
     * —— 所以上一版的保险逻辑形同虚设（用户实测人性还是没了）。
     * 现在基准值 = 背包 + 材料格；取完后总量变小就补差额。
     */
    private static void resolveHumanityRestore(ServerPlayer player) {
        HumanityRestore pending = HUMANITY_PENDING.get(player.getUUID());
        if (pending == null) {
            return;
        }
        long now = player.level().getGameTime();
        boolean hasWeapon = false;
        for (ItemStack stack : player.getInventory().items) {
            if (LifeHelper.isLifeWeapon(stack) && pending.weaponId().equals(LifeHelper.weaponIdOrNull(stack))) {
                hasWeapon = true;
                break;
            }
        }
        if (!hasWeapon) {
            if (now > pending.expireAt()) {
                HUMANITY_PENDING.remove(player.getUUID());
            }
            return;
        }
        HUMANITY_PENDING.remove(player.getUUID());
        int nowTotal = humanityTotal(player);
        if (nowTotal < pending.humanityBefore()) {
            int missing = pending.humanityBefore() - nowTotal;
            ItemStack refund = new ItemStack(ModItems.HUMANITY.get(), missing);
            if (!player.getInventory().add(refund)) {
                player.drop(refund, false);
            }
            player.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.2101.0"))
                    .withStyle(ChatFormatting.DARK_PURPLE), true);
        }
    }

    /** 附魔书里是否有原版「忠诚」（必须读 StoredEnchantments，getItemEnchantmentLevel 对书恒为 0）。 */
    private static boolean bookHasLoyalty(ItemStack book) {
        return bookLoyaltyLevel(book) > 0;
    }

    /** 附魔书里「忠诚」的等级（没有则 0）。 */
    private static int bookLoyaltyLevel(ItemStack book) {
        if (!book.is(net.minecraft.world.item.Items.ENCHANTED_BOOK)) {
            return 0;
        }
        var list = net.minecraft.world.item.EnchantedBookItem.getEnchantments(book);
        for (int i = 0; i < list.size(); i++) {
            var tag = list.getCompound(i);
            var id = net.minecraft.resources.ResourceLocation.tryParse(tag.getString("id"));
            if (id == null || !"minecraft:loyalty".equals(id.toString())) {
                continue;
            }
            return Math.max(1, tag.getInt("lvl"));
        }
        return 0;
    }

    /** 铁砧：残片 + 灵魂精粹 → 还原武器；普通修复 / 强化 → 打个“上手要说话”的标记。 */
    @SubscribeEvent
    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        // 「器灵武器 + 原版忠诚附魔书」：原版只允许三叉戟吃忠诚，这里由我们自己产出结果绕开限制，
        // 让「生命 + 忠诚」能落在剑/弓上（用户要求忠诚就是原版附魔，不再搞同名自定义附魔）。
        boolean creative = event.getPlayer() != null && event.getPlayer().getAbilities().instabuild;

        boolean loyaltyBook = right.is(net.minecraft.world.item.Items.ENCHANTED_BOOK)
                && bookHasLoyalty(right);
        if (loyaltyBook && LifeHelper.isWeaponLike(left)) {
            int current = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                    net.minecraft.world.item.enchantment.Enchantments.LOYALTY, left);
            int fromBook = Math.max(1, bookLoyaltyLevel(right));
            int level = Math.min(3, Math.max(current, fromBook) + (current > 0 ? 1 : 0));
            if (current >= 3) {
                return;
            }
            ItemStack combined = left.copy();
            // 用“重建附魔表”的方式写入：直接 enchant() 在已有同名条目时会留下两条，
            // 而 getItemEnchantmentLevel 只取第一条 → 界面上看着合并了、实际还是旧等级。
            java.util.Map<net.minecraft.world.item.enchantment.Enchantment, Integer> enchants =
                    new java.util.LinkedHashMap<>(
                            net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(combined));
            enchants.put(net.minecraft.world.item.enchantment.Enchantments.LOYALTY, level);
            net.minecraft.world.item.enchantment.EnchantmentHelper.setEnchantments(enchants, combined);
            combined.getOrCreateTag().putBoolean(TAG_ANVIL_ACK, true);
            event.setOutput(combined);
            event.setCost(creative ? 1 : Math.min(39, 8 + level * 2));
            event.setMaterialCost(1);
            return;
        }

        ItemStack fragment = null;
        // 创造模式 / 无经验惩罚：创造玩家默认 0 级，铁砧会显示「太贵了」，看起来就像功能坏了
        // 原版 mayPickup 要求 cost > 0 才能取走成品；instabuild 会免掉经验消耗，
        // 所以创造模式用 1（不是 0——0 会导致“看得到却拿不出来”）。
        int restoreCost = creative ? 1 : Math.max(1, LifeConfig.anvilRestoreCost());

        /*
         * 关键：**只接受「残片在左、材料在右」**。
         *
         * 原版铁砧取走成品时会无条件清空**左格**；如果把人性 / 精粹放在左边、残片放右边，
         * 即使我们把 materialCost 设成 0，左格里的那件东西也会整栈消失
         * —— 这就是实测「人性在铁砧里被吃掉」的真正原因。
         * 现在材料放错边就不产出（什么都不会被消耗），tooltip 与图鉴里写明了正确摆法。
         */
        if ((left.is(ModItems.HUMANITY.get()) || left.is(ModItems.SOUL_ESSENCE.get()))
                && right.is(ModItems.LIFE_FRAGMENT.get())) {
            return;
        }
        // 修「没碎但掉耐久」的器灵武器：精粹按数量修、人性直接修满
        boolean repairWithEssence = LifeHelper.isLifeWeapon(left) && right.is(ModItems.SOUL_ESSENCE.get())
                && left.getDamageValue() > 0;
        boolean repairWithHumanity = LifeHelper.isLifeWeapon(left) && right.is(ModItems.HUMANITY.get())
                && left.getDamageValue() > 0;
        if (!repairWithEssence && !repairWithHumanity
                && LifeHelper.isLifeWeapon(left) && left.getDamageValue() <= 0
                && (right.is(ModItems.HUMANITY.get()) || right.is(ModItems.SOUL_ESSENCE.get()))
                && event.getPlayer() instanceof ServerPlayer fullPlayer) {
            fullPlayer.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(fullPlayer), "ui.LifeEvents.2190.0"))
                    .withStyle(ChatFormatting.GRAY), true);
        }
        if (repairWithEssence || repairWithHumanity) {
            ItemStack repaired = left.copy();
            int material = 0;
            if (repairWithHumanity) {
                repaired.setDamageValue(0);
            } else {
                material = Math.min(3, Math.max(1, right.getCount()));
                int max = Math.max(1, repaired.getMaxDamage());
                int repair = (int) Math.ceil(max * 0.34D * material);
                repaired.setDamageValue(Math.max(0, repaired.getDamageValue() - repair));
            }
            repaired.getOrCreateTag().putBoolean(TAG_ANVIL_ACK, true);
            event.setOutput(repaired);
            event.setCost(restoreCost);
            event.setMaterialCost(material);
            if (repairWithHumanity && event.getPlayer() instanceof ServerPlayer anvilPlayer) {
                java.util.UUID weaponId = LifeHelper.weaponIdOrNull(repaired);
                if (weaponId != null) {
                    HUMANITY_PENDING.put(anvilPlayer.getUUID(), new HumanityRestore(weaponId,
                            humanityTotal(anvilPlayer), anvilPlayer.level().getGameTime() + 100L));
                }
            }
            return;
        }
        // 「人性」优先：它不消耗、而且直接修满（不看材料数量）
        ItemStack humanityFragment = null;
        // 只认「残片左、人性右」这个摆法（反向会让左格被原版清空）
        if (left.is(ModItems.LIFE_FRAGMENT.get()) && right.is(ModItems.HUMANITY.get())) {
            humanityFragment = left;
        }
        if (humanityFragment != null) {
            ItemStack restored = LifeHelper.restoreFromFragment(humanityFragment, 1, true);
            if (restored == null) {
                return;
            }
            restored.getOrCreateTag().putBoolean("life_humanity_ack", true);
            restored.getOrCreateTag().putBoolean(TAG_RESTORED_PENDING, true);
            if (event.getPlayer() instanceof ServerPlayer anvilPlayer) {
                java.util.UUID weaponId = LifeHelper.weaponIdOrNull(restored);
                if (weaponId != null) {
                    // 重铸成就：等武器真的回到背包再发（铁砧事件只是预览）
                    RESTORE_PENDING.put(anvilPlayer.getUUID(),
                            new RestoreCheck(weaponId, anvilPlayer.level().getGameTime() + 200L));
                    // 「人性」不消耗：万一原版铁砧还是把它扣了，下一 tick 核对并补回来
                    HUMANITY_PENDING.put(anvilPlayer.getUUID(), new HumanityRestore(weaponId,
                            humanityTotal(anvilPlayer), anvilPlayer.level().getGameTime() + 100L));
                }
            }
            event.setOutput(restored);
            event.setCost(restoreCost);
            event.setMaterialCost(0); // 「人性」不消耗
            return;
        }

        if (left.is(ModItems.LIFE_FRAGMENT.get()) && right.is(ModItems.SOUL_ESSENCE.get())) {
            fragment = left;
        }
        if (fragment != null) {
            // 灵魂精粹放几个就修多少：1 个 → 剩 1 点耐久，每多 1 个 +50% 上限耐久，单次最多吃 3 个
            ItemStack essenceStack = right;
            int essence = Math.max(1, Math.min(3, essenceStack.getCount()));
            ItemStack restored = LifeHelper.restoreFromFragment(fragment, essence);
            if (restored == null) {
                return;
            }
            restored.getOrCreateTag().putBoolean(TAG_ANVIL_ACK, true);
            // 取走成品时由 onAnvilTaken 发成就（不依赖每秒扫背包，1 点耐久的成品也不会漏）
            restored.getOrCreateTag().putBoolean(TAG_RESTORED_PENDING, true);
            // 注意：AnvilUpdateEvent 只是“预览”（摆上材料就触发），真正的敲取在之后。
            // 这里先记下要验证的武器 UUID，下一 tick 确认它真的进了背包再发成就。
            if (event.getPlayer() instanceof ServerPlayer anvilPlayer) {
                java.util.UUID weaponId = LifeHelper.weaponIdOrNull(restored);
                if (weaponId != null) {
                    RESTORE_PENDING.put(anvilPlayer.getUUID(),
                            new RestoreCheck(weaponId, anvilPlayer.level().getGameTime() + 200L));
                }
            }
            event.setOutput(restored);
            event.setCost(restoreCost);
            // 消耗的材料数量必须与「实际用到的精粹数」一致，否则会出现「放 3 个只扣 1 个却修满」
            event.setMaterialCost(essence);
            return;
        }

        ItemStack output = event.getOutput();
        if (output == null || !LifeHelper.isLifeWeapon(output) || left.isEmpty()) {
            return;
        }
        boolean repaired = output.getDamageValue() < left.getDamageValue();
        boolean upgraded = LifeHelper.level(output) > LifeHelper.level(left);
        if (repaired || upgraded) {
            output.getOrCreateTag().putBoolean(TAG_ANVIL_ACK, true);
        }
    }

    @SubscribeEvent
    public static void onSleep(PlayerSleepInBedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        ItemStack weapon = LifeHelper.findAnyLifeWeapon(player);
        if (weapon != null) {
            tryTalk(player, weapon, LifeDialogues.Cat.SLEEP);
        }
    }

    @SubscribeEvent
    public static void onFished(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        ItemStack weapon = LifeHelper.findAnyLifeWeapon(player);
        if (weapon != null) {
            tryTalk(player, weapon, LifeDialogues.Cat.FISH);
        }
    }

    /**
     * 灵魂饱满：每秒清掉一个负面效果（每 20 tick 一次）。
     */
    /** 重铸成就：等武器真的回到背包里再发（AnvilUpdateEvent 只是预览）。 */
    private static void checkPendingRestore(ServerPlayer player) {
        RestoreCheck check = RESTORE_PENDING.get(player.getUUID());
        if (check == null) {
            return;
        }
        if (player.level().getGameTime() > check.expireAt()) {
            RESTORE_PENDING.remove(player.getUUID());
            return;
        }
        for (ItemStack stack : player.getInventory().items) {
            // 只认真正的武器：残片 / 精粹带着同一份 NBT（含 weaponId），不能拿它们当成“重铸完成”
            if (!stack.isEmpty() && LifeHelper.isLifeWeapon(stack)
                    && check.weaponId().equals(LifeHelper.weaponIdOrNull(stack))) {
                RESTORE_PENDING.remove(player.getUUID());
                com.mcstudio.weaponspirit.util.AdvancementGrants.grant(player,
                        com.mcstudio.weaponspirit.util.AdvancementGrants.RESTORED);
                return;
            }
        }
        if (LifeHelper.isLifeWeapon(player.getOffhandItem())
                && check.weaponId().equals(LifeHelper.weaponIdOrNull(player.getOffhandItem()))) {
            RESTORE_PENDING.remove(player.getUUID());
            com.mcstudio.weaponspirit.util.AdvancementGrants.grant(player,
                    com.mcstudio.weaponspirit.util.AdvancementGrants.RESTORED);
        }
    }

    private static void tickSoulSatiety(ServerPlayer player) {
        if (!player.hasEffect(com.mcstudio.weaponspirit.registry.ModEffects.SOUL_FULL.get())) {
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        for (var effect : java.util.List.copyOf(player.getActiveEffects())) {
            if (effect.getEffect().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) {
                player.removeEffect(effect.getEffect());
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL,
                            player.getX(), player.getY() + 1.0D, player.getZ(), 6, 0.3D, 0.5D, 0.3D, 0.01D);
                }
                return;
            }
        }
    }
    // ------------------------------------------------------------------ 主人 / 病娇

    /** 供大招等“非攻击入口”复用的病娇独占判定（会照常警告 / 计数 / 到次数就捏碎）。 */
    public static boolean tryBlockUse(ServerPlayer player, ItemStack used) {
        return isBlocked(player, used);
    }

    /** End Crystal explosion is environmental, even if another mod attributes the igniter as its cause. */
    public static boolean isEndCrystalExplosion(net.minecraft.world.damagesource.DamageSource source) {
        return source != null
                && source.getDirectEntity() instanceof net.minecraft.world.entity.boss.enderdragon.EndCrystal
                && source.getEntity() instanceof ServerPlayer
                && "explosion.player".equals(source.type().msgId());
    }

    private static boolean isBlocked(ServerPlayer player, ItemStack used) {
        // 投掷三叉戟时传进来的是“从缓存 NBT 还原的副本”：所有计数/自毁都要落到真栈上，
        // 否则会出现「算在副本上、真栈不动」或「把同一把武器当别人」的问题。
        used = LifeHelper.findSameWeapon(player, used);
        if (!LifeHelper.ownedBy(used, player.getUUID())) {
            tryTalk(player, used, LifeDialogues.Cat.NOT_OWNER);
            return true;
        }
        ItemStack yandere = findYandere(player, used);
        if (yandere == null) {
            return false;
        }
        // 被禁用的武器杀敌数更高 → 允许使用，只留一句“让步”台词（60 秒冷却）
        if (LifeGuard.outranks(LifeHelper.kills(used), LifeHelper.kills(yandere))) {
            // 让步台词 + 动作栏共用 20 秒冷却（YANDERE_YIELD 的 cooldownTicks），免得每次挥砍刷屏
            boolean allowed = notOnCooldown(player, LifeDialogues.Cat.YANDERE_YIELD);
            forceSpeak(player, yandere, LifeDialogues.Cat.YANDERE_YIELD);
            if (allowed) {
                actionBar(player, yandere, "「" + used.getHoverName().getString() + com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.2384.1"),
                        ChatFormatting.GRAY);
            }
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, yandere, com.mcstudio.weaponspirit.util.AdvancementGrants.YANDERE_OUTRANKED);
            return false;
        }
        int force = LifeHelper.forceCount(used) + 1;
        LifeHelper.setForceCount(used, force);
        // 关键反馈一律必发（forceSpeak），不再走随机 + 冷却的闲聊通道：
        // 之前用 tryTalk 时，YANDERE_BLOCK 有 200 tick 冷却、还要过概率，玩家连杀时连续两下就“什么都不说”，
        // 看起来就像“拦截文案失效”。
        if (force >= FORCE_LIMIT) {
            forceSpeak(player, yandere, LifeDialogues.Cat.YANDERE_DESTROY);
            if ("drop".equalsIgnoreCase(LifeConfig.yandereDestroyMode())) {
                dropOutOfInventory(player, used);
            } else {
                breakOtherWeapon(player, used);
            }
            return true;
        }
        forceSpeak(player, yandere, LifeDialogues.Cat.YANDERE_BLOCK);
        actionBar(player, yandere, com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.2405.0") + used.getHoverName().getString() + com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.2405.1")
                + force + "/" + (FORCE_LIMIT - 1) + "）", ChatFormatting.DARK_PURPLE);
        return true;
    }

    /** 该台词现在是否不在冷却里（只读判断，用于让动作栏和台词同步）。 */
    private static boolean notOnCooldown(ServerPlayer player, LifeDialogues.Cat cat) {
        CompoundTag cooldowns = player.getPersistentData().getCompound(PD_COOLDOWN);
        String key = cat.name();
        return !cooldowns.contains(key) || player.level().getGameTime() >= cooldowns.getLong(key);
    }

    /** 病娇的关键反馈：动作栏一行，避免被聊天刷屏盖掉。 */
    private static void actionBar(ServerPlayer player, ItemStack speaker, String text, ChatFormatting color) {
        player.displayClientMessage(Component.literal("「" + speaker.getHoverName().getString() + "」")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal(text).withStyle(color)), true);
    }

    /** 把玩家的某把武器打碎成残片（大招耗碎、病娇捏碎都用它）。 */
    public static void shatterWeapon(ServerPlayer player, ItemStack weapon) {
        ItemStack snapshot = weapon.copy();
        removeFromInventory(player, weapon);
        ItemStack fragment = LifeHelper.createFragment(snapshot);
        if (!player.getInventory().add(fragment)) {
            player.drop(fragment, false);
        }
        forceSpeak(player, snapshot, LifeDialogues.Cat.BROKEN);
    }

    /** 病娇把别的器灵武器直接破碎成残片（保留全部进度）。 */
    private static void breakOtherWeapon(ServerPlayer player, ItemStack used) {
        ItemStack yandere = findYandere(player, used);
        ItemStack snapshot = used.copy();
        removeFromInventory(player, used);
        ItemStack fragment = LifeHelper.createFragment(snapshot);
        if (!player.getInventory().add(fragment)) {
            player.drop(fragment, false);
        }
        player.displayClientMessage(Component.literal("「" + snapshot.getHoverName().getString()
                        + com.mcstudio.weaponspirit.util.WsText.get(com.mcstudio.weaponspirit.util.WsText.of(player), "ui.LifeEvents.2445.0"))
                .withStyle(ChatFormatting.DARK_PURPLE), true);
        if (yandere != null) {
            com.mcstudio.weaponspirit.util.AdvancementGrants.grantForSpirit(player, yandere, com.mcstudio.weaponspirit.util.AdvancementGrants.YANDERE_BREAK);
        }
    }

    private static ItemStack findYandere(ServerPlayer player, ItemStack used) {
        for (ItemStack stack : player.getInventory().items) {
            if (!LifeHelper.sameWeapon(stack, used) && LifeHelper.isLifeWeapon(stack)
                    && LifeHelper.personaOrCold(stack).isYandere()) {
                return stack;
            }
        }
        ItemStack off = player.getOffhandItem();
        if (!LifeHelper.sameWeapon(off, used) && LifeHelper.isLifeWeapon(off)
                && LifeHelper.personaOrCold(off).isYandere()) {
            return off;
        }
        return null;
    }

    private static boolean hasOtherLifeWeapon(ServerPlayer player, ItemStack exclude) {
        for (ItemStack stack : player.getInventory().items) {
            if (!LifeHelper.sameWeapon(stack, exclude) && LifeHelper.isLifeWeapon(stack)) {
                return true;
            }
        }
        ItemStack off = player.getOffhandItem();
        return !LifeHelper.sameWeapon(off, exclude) && LifeHelper.isLifeWeapon(off);
    }

    private static void dropOutOfInventory(ServerPlayer player, ItemStack stack) {
        ItemStack copy = stack.copy();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (LifeHelper.sameWeapon(player.getInventory().getItem(i), stack)) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
                break;
            }
        }
        if (LifeHelper.sameWeapon(player.getMainHandItem(), stack)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        if (LifeHelper.sameWeapon(player.getOffhandItem(), stack)) {
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
        ItemEntity drop = player.drop(copy, false);
        if (drop != null) {
            drop.setNoPickUpDelay();
        }
    }

    // ------------------------------------------------------------------ 台词出口

    private static boolean gated(LifeDialogues.Cat cat) {
        return switch (cat) {
            case PERIODIC, IDLE, COMBAT, KILL, FRIENDLY, LONG_IDLE, SLEEP, FISH, PLAYER_DEATH -> true;
            default -> false;
        };
    }

    public static boolean tryTalk(ServerPlayer player, ItemStack stack, LifeDialogues.Cat cat, Object... args) {
        if (stack == null || stack.isEmpty() || !LifeHelper.isAwakened(stack) || LifeHelper.chatDisabled(player)) {
            return false;
        }
        if (gated(cat) && !LifeHelper.canTalk(stack)) {
            return false;
        }
        LifePersona persona = LifeHelper.personaOrCold(stack);
        CompoundTag pd = player.getPersistentData();
        CompoundTag cooldowns = pd.getCompound(PD_COOLDOWN);
        long now = player.level().getGameTime();
        String key = cat.name();
        if (cooldowns.contains(key) && now < cooldowns.getLong(key)) {
            return false;
        }
        if (LifeHelper.speechMuted(player)) {
            return false;
        }
        double mult = LifeHelper.chatMultiplier(player);
        if (player.getRandom().nextDouble() >= Math.min(1.0D, cat.chance(persona) * mult)) {
            return false;
        }
        String line;
        try (var scope = com.mcstudio.weaponspirit.util.WsText.with(player)) {
            line = LifeDialogues.format(
                    LifeDialogues.pick(persona, cat, player.getRandom(), LifeHelper.kills(stack)), args);
        }
        if (line.isEmpty()) {
            return false;
        }
        cooldowns.putLong(key, now + cat.cooldownTicks());
        pd.put(PD_COOLDOWN, cooldowns);
        player.sendSystemMessage(compose(stack, persona, decorate(persona, cat, line, player.getRandom())));
        return true;
    }

    /** 必发台词（觉醒 / 晋升 / 挡刀 / 狂热 / 破碎……），仍遵守各自 CD。 */
    public static void forceSpeak(ServerPlayer player, ItemStack stack, LifeDialogues.Cat cat, Object... args) {
        if (stack == null || stack.isEmpty() || !LifeHelper.isAwakened(stack)) {
            return;
        }
        // 发言频率 0 倍是硬开关：连必发台词也一起关掉
        if (LifeHelper.speechMuted(player)) {
            return;
        }
        CompoundTag pd = player.getPersistentData();
        CompoundTag cooldowns = pd.getCompound(PD_COOLDOWN);
        long now = player.level().getGameTime();
        String key = cat.name();
        if (cooldowns.contains(key) && now < cooldowns.getLong(key)) {
            return;
        }
        LifePersona persona = LifeHelper.personaOrCold(stack);
        String line;
        try (var scope = com.mcstudio.weaponspirit.util.WsText.with(player)) {
            line = LifeDialogues.format(
                    LifeDialogues.pick(persona, cat, player.getRandom(), LifeHelper.kills(stack)), args);
        }
        if (line.isEmpty()) {
            return;
        }
        cooldowns.putLong(key, now + cat.cooldownTicks());
        pd.put(PD_COOLDOWN, cooldowns);
        player.sendSystemMessage(compose(stack, persona, decorate(persona, cat, line, player.getRandom())));
    }

    /** 聊天框里的前缀用武器自己的名字（铁砧改名会跟着变），性格不上聊天框，只在上色里体现。 */
    private static Component compose(ItemStack stack, LifePersona persona, String line) {
        return namePrefix(stack).append(Component.literal(line)
                .withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(persona.color())));
    }

    /**
     * 武器名的聊天前缀。
     * 带「染血的朗基努斯之枪」的武器：名字用暗红色，其余武器保持灰色。
     * （注意：这里不要再加 OBFUSCATED —— 样式会被后面 append 的整句继承，句子会一起变乱码。）
     */
    private static net.minecraft.network.chat.MutableComponent namePrefix(ItemStack stack) {
        String name = stack.getHoverName().getString();
        ChatFormatting color = LifeHelper.hasBloodLonginus(stack) ? ChatFormatting.DARK_RED : ChatFormatting.GRAY;
        return Component.literal("「" + name + "」").withStyle(color);
    }

    // 阳光 / 傲娇的颜文字，病娇的符号 —— 让语气更活
    private static final String[] SUNNY_FACES = {" (๑•̀ㅂ•́)و✧", " (*^▽^*)", " ヽ(≧∀≦)ノ", " (๑˃̵ᴗ˂̵)"};
    private static final String[] TAUNT_FACES = {" (￣^￣)", " (¬‿¬)", " 哼(◔_◔)"};
    private static final String[] YANDERE_MARKS = {"♡", "♡♡", "！！", "〜♡", "☆"};

    private static String decorate(LifePersona persona, String line, net.minecraft.util.RandomSource random) {
        return switch (persona) {
            case SUNNY -> random.nextFloat() < 0.7F ? line + SUNNY_FACES[random.nextInt(SUNNY_FACES.length)] : line;
            case TAUNT -> random.nextFloat() < 0.5F ? line + TAUNT_FACES[random.nextInt(TAUNT_FACES.length)] : line;
            case YANDERE -> line;
            case COLD -> line;
        };
    }

    /**
     * 病娇的符号按情景给：亲昵的场合才加爱心，闹别扭 / 警告 / 破碎这类场合一个符号都不加。
     * 原来是无脑 80% 加 ♡，导致「别碰我」后面也挂个爱心，很出戏。
     */
    private static String decorate(LifePersona persona, LifeDialogues.Cat cat, String line,
                                   net.minecraft.util.RandomSource random) {
        // 死亡台词一句颜文字都不要：阳光的 ✧ 脸、傲娇的哼脸、病娇的 ♡ 都会把气氛毁掉
        if (cat == LifeDialogues.Cat.PLAYER_DEATH) {
            return line;
        }
        String decorated = decorate(persona, line, random);
        if (persona != LifePersona.YANDERE) {
            return decorated;
        }
        return switch (cat) {
            case AWAKEN, SAVE, SAVE_SACRIFICE, MILESTONE, EVOLVE, RESTORED, ULTIMATE, ULTIMATE_CAST,
                 FRENZY_START, FRENZY_KILL -> random.nextFloat() < 0.7F
                    ? decorated + YANDERE_MARKS[random.nextInt(YANDERE_MARKS.length)]
                    : decorated;
            case PERIODIC, IDLE, LONG_IDLE, SLEEP, FISH, RETURN_DROP, RETURN_LOST, RETURN_STOLEN,
                 KILL, COMBAT, STRONG_FOE, FRIENDLY, ANVIL -> random.nextFloat() < 0.25F
                    ? decorated + "♡"
                    : decorated;
            // 闹别扭、警告、破碎、被别人拿着：不加任何符号
            default -> decorated;
        };
    }

    /** 指令 / 调试用：无视概率直接说一句。 */
    public static void say(ServerPlayer player, ItemStack stack, LifeDialogues.Cat cat) {
        if (stack == null || stack.isEmpty()) {
            return; // 空手/空气栈不能说台词（死亡回手时曾有概率拿空栈来发言）
        }
        if (LifeHelper.speechMuted(player)) {
            return; // 发言频率 0 倍 = 全静音，包括这种“直接说”的必定发言
        }
        LifePersona persona = LifeHelper.personaOrCold(stack);
        String line = LifeDialogues.pick(persona, cat, player.getRandom(), LifeHelper.kills(stack));
        if (line.isEmpty()) {
            return;
        }
        player.sendSystemMessage(compose(stack, persona, decorate(persona, cat, line, player.getRandom())));
    }

    // ------------------------------------------------------------------ 维度 / Boss 首杀

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        ItemStack weapon = LifeHelper.findAnyLifeWeapon(player);
        if (weapon == null) {
            return;
        }
        ResourceKey<Level> to = event.getTo();
        if (Level.NETHER.equals(to)) {
            firstTime(player, weapon, LifeHelper.TAG_FLAG_NETHER, LifeDialogues.Cat.FIRST_NETHER);
        } else if (Level.END.equals(to)) {
            firstTime(player, weapon, LifeHelper.TAG_FLAG_END, LifeDialogues.Cat.FIRST_END);
        }
    }

    private static void firstTime(ServerPlayer player, ItemStack weapon, String flag, LifeDialogues.Cat cat,
                                  Object... args) {
        if (LifeHelper.hasFlag(weapon, flag)) {
            return;
        }
        LifeHelper.setFlag(weapon, flag);
        forceSpeak(player, weapon, cat, args);
    }

    /** 供指令读取的“有没有在狂热里”的信息。 */
    public static boolean frenzy(Player player) {
        return player instanceof ServerPlayer sp && FrenzyManager.isFrenzy(sp);
    }
}
