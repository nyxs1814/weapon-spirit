package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeGrowth;
import com.mcstudio.weaponspirit.util.LifeHelper;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeRuntime;
import com.mcstudio.weaponspirit.util.LifeStage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 万杀大招：Shift + 右键（或按键）触发。
 *
 * 新版设计为「领域」：释放后在一段时间内每秒结算一次（见 {@link UltimateDomain}），
 * 不再是“放一下就消失”。弓箭系在开领域的同时还会沿锁定的方向打出一道光束作为开幕一击。
 */
public final class UltimateManager {

    /** 开幕光束 / 领域整体伤害倍率。 */
    private static final double DAMAGE_SCALE = 3.0D;

    public static double damageScale() {
        return DAMAGE_SCALE;
    }

    public static String name(LifePersona persona, boolean bow) {
        return UltimateDomain.name(persona, bow);
    }

    /** 冷却（秒）：领域持续时间越长，冷却越长。 */
    private static int cooldownSeconds(LifePersona persona, boolean bow, int stage) {
        int base = switch (persona) {
            case TAUNT -> 45;
            case SUNNY -> 60;
            case COLD -> 50;
            case YANDERE -> 45;
        };
        return base + (bow ? 5 : 0) + stage * 2;
    }

    public static boolean unlocked(ItemStack weapon) {
        return LifeHelper.kills(weapon) >= LifeConfig.ultimateUnlockKills();
    }

    public static boolean ready(ServerPlayer player, ItemStack weapon) {
        if (LifeHelper.devNoCooldown(player)) {
            return true; // 开发者调试：所有主动技能无冷却
        }
        Long readyAt = LifeRuntime.of(player).ultimateReady.get(LifeHelper.weaponIdOrNull(weapon));
        return readyAt == null || player.level().getGameTime() >= readyAt;
    }

    /** 配置里的性格键，用来单独开关某个性格的大招。 */
    public static String personaKey(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> "sunny";
            case TAUNT -> "taunt";
            case COLD -> "cold";
            case YANDERE -> "yandere";
        };
    }

    public static long remainingSeconds(ServerPlayer player, ItemStack weapon) {
        Long readyAt = LifeRuntime.of(player).ultimateReady.get(LifeHelper.weaponIdOrNull(weapon));
        if (readyAt == null) {
            return 0L;
        }
        return Math.max(0L, (readyAt - player.level().getGameTime()) / 20L);
    }

    /** 返回 true 表示这次按键已经被大招消费掉了（开始蓄力或直接释放）。 */
    public static boolean trigger(ServerPlayer player, ItemStack weapon) {
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon) || !unlocked(weapon)) {
            return false;
        }
        // 病娇独占：背包里有病娇器灵时，别的器灵武器连大招都不许放
        // （之前只拦普攻，大招走的是按键→网络包这条独立路径，所以能绕过去——用户报的 bug）
        if (LifeEvents.tryBlockUse(player, weapon)) {
            return true; // 拦下了：这次按键就算用掉，别再走后续逻辑
        }
        LifePersona persona = LifeHelper.personaOrCold(weapon);
        boolean bow = weapon.getItem() instanceof BowItem;
        if (!com.mcstudio.weaponspirit.config.LifeConfig.ultimateEnabled()
                || !com.mcstudio.weaponspirit.config.LifeConfig.ultimateEnabledFor(personaKey(persona))) {
            player.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.106.0"))
                    .withStyle(ChatFormatting.DARK_GRAY), true);
            return true;
        }
        if (!ready(player, weapon)) {
            com.mcstudio.weaponspirit.dev.LifeProbe.log("ULT", "cast 被拒绝：冷却中，还需 %d 秒", remainingSeconds(player, weapon));
            player.displayClientMessage(Component.literal(
                            "「" + name(persona, bow) + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.113.1") + remainingSeconds(player, weapon) + com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.371.1"))
                    .withStyle(ChatFormatting.DARK_GRAY), true);
            return true;
        }
        int chargeTicks = com.mcstudio.weaponspirit.config.LifeConfig.ultimateChargeTicks();
        if (chargeTicks <= 0) {
            return performCast(player, weapon);
        }
        // 开始蓄力：0.4 秒（8 tick）后真正释放
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.chargeWeaponId != null) {
            return true; // 已经在蓄力，忽略重复按键
        }
        state.chargeWeaponId = LifeHelper.weaponId(weapon);
        state.chargeEndTick = player.level().getGameTime() + chargeTicks;
        com.mcstudio.weaponspirit.fx.UltimateFx.playCharge(player, persona, bow, chargeTicks);
        return true;
    }

    /** 每 tick 由 LifeEvents 调用：推进蓄力、到点释放。 */
    public static void tickCharge(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        if (state.chargeWeaponId == null) {
            return;
        }
        long now = player.level().getGameTime();
        ItemStack held = player.getMainHandItem();
        if (!LifeHelper.isLifeWeapon(held) || !LifeHelper.weaponId(held).equals(state.chargeWeaponId)) {
            cancelCharge(player); // 换手 / 收起武器 → 取消
            return;
        }
        if (now < state.chargeEndTick) {
            com.mcstudio.weaponspirit.fx.UltimateFx.chargeTick(player, now);
            return;
        }
        UUID weaponId = state.chargeWeaponId;
        cancelCharge(player);
        if (!player.isAlive()) {
            return;
        }
        performCast(player, held);
        // 蓄力结束后若武器在蓄力期间被替换，performCast 内部会自己校验
        if (!weaponId.equals(LifeHelper.weaponIdOrNull(held))) {
            player.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.156.0")).withStyle(ChatFormatting.GRAY), true);
        }
    }

    /** 取消蓄力（换手 / 死亡 / 下线）。 */
    public static void cancelCharge(ServerPlayer player) {
        LifeRuntime.State state = LifeRuntime.of(player);
        state.chargeWeaponId = null;
        state.chargeEndTick = 0L;
    }

    /** 真正释放。返回 true 表示按键被消费。 */
    private static boolean performCast(ServerPlayer player, ItemStack weapon) {
        if (!LifeHelper.isLifeWeapon(weapon) || !LifeHelper.isAwakened(weapon) || !unlocked(weapon)) {
            return false;
        }
        LifePersona persona = LifeHelper.personaOrCold(weapon);
        boolean bow = weapon.getItem() instanceof BowItem;
        if (!com.mcstudio.weaponspirit.config.LifeConfig.ultimateEnabled()
                || !com.mcstudio.weaponspirit.config.LifeConfig.ultimateEnabledFor(personaKey(persona))) {
            player.displayClientMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.106.0"))
                    .withStyle(ChatFormatting.DARK_GRAY), true);
            return true;
        }
        if (!ready(player, weapon)) {
            player.displayClientMessage(Component.literal(
                            "「" + name(persona, bow) + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.113.1") + remainingSeconds(player, weapon) + com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.371.1"))
                    .withStyle(ChatFormatting.DARK_GRAY), true);
            return true;
        }
        int stage = LifeStage.of(LifeHelper.kills(weapon), LifeHelper.level(weapon));
        double growth = LifeGrowth.damageMultiplier(LifeHelper.points(weapon), LifeHelper.level(weapon),
                persona.isYandere());
        double attack = Math.max(1.0D, player.getAttributeValue(Attributes.ATTACK_DAMAGE)) * DAMAGE_SCALE
                * com.mcstudio.weaponspirit.config.LifeConfig.ultimateDamageScale();

        // 词条：节能（耐久消耗降低）/ 回响（冷却缩短）
        double costFactor = Math.max(0.2D, 1.0D - PerkSet.total(weapon, Perk.ULT_COST));
        double cdFactor = Math.max(0.4D, 1.0D - PerkSet.total(weapon, Perk.ULT_CD));

        // 释放：阳光 / 高冷是领域，傲娇 / 病娇是单次爆发
        if (UltimateDomain.isDomain(persona)) {
            UltimateDomain.cast(player, weapon, persona, bow, stage, attack * growth);
        } else {
            UltimateDomain.burstCast(player, weapon, persona, bow, stage, attack * growth);
        }

        // 耐久消耗：初始一半，词条可以降低；允许耗碎时走残片流程
        com.mcstudio.weaponspirit.dev.LifeProbe.log("ULT",
                com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.205.0"),
                weapon.getItem(), weapon.getItem().getClass().getName(), weapon.isDamageableItem(),
                weapon.getMaxDamage(), weapon.getDamageValue(), costFactor,
                com.mcstudio.weaponspirit.config.LifeConfig.ultimateDurabilityBreak(),
                com.mcstudio.weaponspirit.evolution.PerkSet.total(weapon,
                        com.mcstudio.weaponspirit.evolution.Perk.ULT_COST));
        int durability = consumeDurability(weapon, costFactor);
        com.mcstudio.weaponspirit.dev.LifeProbe.log("ULT", "cast 结束 损耗=%d 本次扣=%d 剩余耐久=%d 会碎=%s",
                weapon.getDamageValue(), durability,
                weapon.getMaxDamage() - weapon.getDamageValue(),
                ultimateShatters(weapon, com.mcstudio.weaponspirit.config.LifeConfig.ultimateDurabilityBreak()));
        if (ultimateShatters(weapon, com.mcstudio.weaponspirit.config.LifeConfig.ultimateDurabilityBreak())) {
            // 允许耗碎：走与耐久耗尽一致的残片流程
            LifeEvents.shatterWeapon(player, weapon);
        }

        int cooldown = LifeHelper.devNoCooldown(player) ? 0
                : (int) Math.round(cooldownSeconds(persona, bow, stage) * cdFactor);
        if (cooldown > 0) {
            LifeRuntime.of(player).ultimateReady.put(LifeHelper.weaponId(weapon),
                    player.level().getGameTime() + cooldown * 20L);
        }

        LifeEvents.forceSpeak(player, weapon, LifeDialogues.Cat.ULTIMATE_CAST, name(persona, bow),
                UltimateNumbers.fieldSeconds(stage, persona, bow),
                UltimateDomain.radius(stage));
        player.displayClientMessage(Component.literal("「" + name(persona, bow) + "」· " + shape(stage, persona, bow)
                        + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.232.0") + durability + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.232.1") + cooldown + com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.371.1"))
                .withStyle(ChatFormatting.GOLD), true);
        return true;
    }

    /** 一句话说清这次大招的“形状”，面板 / 聊天栏共用。 */
    public static String shape(int stage, LifePersona persona, boolean bow) {
        int seconds = UltimateNumbers.fieldSeconds(stage, persona, bow);
        if (UltimateDomain.isDomain(persona)) {
            if (persona == LifePersona.SUNNY) {
                if (!bow) {
                    // 第 40 期：近战只有一根跟着自己走的巨型光柱 + 脚底魔法阵
                    return com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.244.0") + seconds + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.244.1")
                            + String.format(Locale.ROOT, "%.1f", UltimateNumbers.pillarRadius(stage) * 1.45D);
                }
                return UltimateNumbers.pillarCount(bow) + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.247.0") + seconds + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.247.1")
                        + String.format(Locale.ROOT, "%.1f", UltimateNumbers.pillarRadius(stage));
            }
            if (!bow) {
                // 第 40 期：高冷近战没有浮游炮，是跟随型霜狱领域
                return com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.252.0") + seconds + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.244.1")
                        + (int) Math.round(UltimateNumbers.funnelRange(false) * 1.6D) + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.253.0") + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.253.1");
            }
            return UltimateNumbers.funnelCount(stage) + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.255.0") + seconds + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.255.1")
                    + (int) UltimateNumbers.funnelRange(bow) + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.253.0");
        }
        return com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.258.0") + String.format(Locale.ROOT, "%.1f",
                UltimateNumbers.burstTotal(1.0D, stage, persona));
    }

    /**
     * 消耗耐久（默认一半上限，受「节能」词条降低）。
     * 配置 {@code enableDurabilityBreak} 为 true 时允许把武器耗碎：碎掉会按常规流程变成残片。
     */
    private static int consumeDurability(ItemStack weapon, double costFactor) {
        if (!weapon.isDamageableItem() || weapon.getMaxDamage() <= 0
                || SevenVirtues.active(weapon, Perk.VIRTUE_DILIGENCE)) {
            return 0;
        }
        int next = ultimateDamageAfter(weapon.getDamageValue(), weapon.getMaxDamage(), costFactor,
                com.mcstudio.weaponspirit.config.LifeConfig.ultimateDurabilityBreak());
        int spent = Math.max(0, next - weapon.getDamageValue());
        weapon.setDamageValue(next);
        return spent;
    }

    /**
     * 这次大招之后，武器是否应该碎成残片。
     *
     * <p><b>必须排除「不可破坏」物品</b>：某些模组弓 / 无限耐久武器的 {@code getMaxDamage() == 0}，
     * 而 {@code getDamageValue() >= getMaxDamage()} 会退化成 {@code 0 >= 0} → 判成“耐久耗尽”，
     * 于是一次大招就把满状态的弓直接毁掉（探针日志里 {@code 上限=0} 就是证据）。</p>
     */
    public static boolean ultimateShatters(ItemStack weapon, boolean allowBreak) {
        return allowBreak
                && weapon.isDamageableItem()
                && weapon.getMaxDamage() > 0
                && weapon.getDamageValue() >= weapon.getMaxDamage();
    }

    /**
     * 大招结算后的耐久值（纯函数，便于测试）。
     *
     * @param damage    当前损耗值
     * @param max       最大耐久
     * @param costFactor 消耗比例（1.0 = 一半上限，词条「节能」会往下压）
     * @param allowBreak 是否允许这次消耗把武器压到 0（耗碎成残片）
     * @return 新的损耗值：不允许耗碎时**至少留 1 点耐久**
     */
    public static int ultimateDamageAfter(int damage, int max, double costFactor, boolean allowBreak) {
        if (max <= 0) {
            return Math.max(0, damage);
        }
        int cost = (int) Math.round(max * 0.5D * Math.max(0.0D, costFactor));
        int limit = allowBreak ? max : max - 1;
        return Math.min(limit, Math.max(0, damage) + cost);
    }

    // ------------------------------------------------------------------ 弓箭开幕光束



    /**
     * 准星辅助：优先取准星射线命中的目标；打不中就选“前方锥形里最正 + 最近”的目标。
     *
     * <p>只剩「杀戮光环」的自动锁头箭在用；弓箭大招是范围伤害，已经不再调用。</p>
     * 目标范围见 {@link #canLock}：不只看敌对生物。
     */
    static LivingEntity lockOnTarget(ServerPlayer player, double range) {
        LivingEntity ray = raycastTarget(player, range);
        if (ray != null) {
            return ray;
        }
        Vec3 look = player.getLookAngle().normalize();
        LivingEntity best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (LivingEntity candidate : lockCandidatesAround(player, range)) {
            Vec3 toTarget = candidate.getEyePosition().subtract(player.getEyePosition());
            double distance = toTarget.length();
            if (distance < 1.0E-4D) {
                continue;
            }
            double dot = toTarget.normalize().dot(look);
            if (dot < 0.2D) {
                continue;
            }
            double score = dot * 2.0D - distance / range;
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    static void beam(ServerPlayer player, double length, double halfWidth, double damage,
                             ParticleOptions particle, int density,
                             java.util.function.Consumer<LivingEntity> perHit) {
        Vec3 start = player.getEyePosition();
        // 弓箭大招是范围伤害，不需要锁头：一律沿准星方向
        Vec3 end = start.add(player.getLookAngle().scale(length));
        double distance = start.distanceTo(end);

        AABB area = new AABB(start, end).inflate(halfWidth + 1.0D);
        for (LivingEntity victim : player.level().getEntitiesOfClass(LivingEntity.class, area,
                e -> lockableBy(player, e))) {
            if (distanceToSegment(victim.getEyePosition(), start, end) <= halfWidth) {
                LifeEvents.applySecondaryDamage(player, victim, (float) damage);
                if (perHit != null) {
                    perHit.accept(victim);
                }
            }
        }

        if (player.level() instanceof ServerLevel level) {
            int steps = Math.max(10, (int) (distance * 3.0D));
            Vec3 direction = distance < 1.0E-4D ? player.getLookAngle() : end.subtract(start).normalize();
            for (int i = 0; i <= steps; i++) {
                Vec3 point = start.add(direction.scale(distance * i / steps));
                level.sendParticles(particle, point.x, point.y, point.z, density, 0.08D, 0.08D, 0.08D, 0.01D);
            }
            level.sendParticles(particle, end.x, end.y, end.z, density * 6, 0.6D, 0.6D, 0.6D, 0.05D);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.7F);
        }
    }

    private static double distanceToSegment(Vec3 point, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double lengthSqr = ab.lengthSqr();
        if (lengthSqr < 1.0E-6D) {
            return point.distanceTo(a);
        }
        double t = Math.max(0.0D, Math.min(1.0D, point.subtract(a).dot(ab) / lengthSqr));
        return point.distanceTo(a.add(ab.scale(t)));
    }

    // ------------------------------------------------------------------ 工具

    /**
     * 大招能锁谁：**不只看敌对生物** —— 只要不是自己、不是自己队伍里的、不是自己名下的宠物
     * （带主人标签）、也没被模组标记成友方，就都能锁。
     */
    public static boolean canLock(LivingEntity target, UUID ownerId) {
        if (target == null || !target.isAlive() || target.isSpectator()) {
            return false;
        }
        if (target instanceof ServerPlayer self && self.getUUID().equals(ownerId)) {
            return false;
        }
        if (target instanceof net.minecraft.world.entity.OwnableEntity ownable
                && ownerId != null && ownerId.equals(ownable.getOwnerUUID())) {
            return false;
        }
        return !target.getPersistentData().getBoolean("life_friendly");
    }

    private static boolean lockableBy(ServerPlayer player, LivingEntity candidate) {
        return canLock(candidate, player.getUUID()) && !candidate.isAlliedTo(player);
    }

    private static List<LivingEntity> lockCandidatesAround(ServerPlayer player, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> lockableBy(player, e));
    }

    private static LivingEntity raycastTarget(ServerPlayer player, double distance) {
        HitResult result = player.pick(distance, 0.0F, false);
        if (result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living
                && lockableBy(player, living)) {
            return living;
        }
        return null;
    }

    public static String cooldownText(ServerPlayer player, ItemStack weapon) {
        long seconds = remainingSeconds(player, weapon);
        return seconds > 0 ? String.format(Locale.ROOT, com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.428.0"), seconds) : com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.428.1");
    }

    private UltimateManager() {
    }

    /** 供 tooltip 展示：大招名与冷却。 */
    public static Component describe(ServerPlayer player, ItemStack weapon) {
        LifePersona persona = LifeHelper.personaOrCold(weapon);
        boolean bow = weapon.getItem() instanceof BowItem;
        String key = net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
                ? com.mcstudio.weaponspirit.client.LifeClientKeys.ultimateKeyName() : "R";
        return Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifeWorldEvents.145.0") + name(persona, bow) + com.mcstudio.weaponspirit.util.WsText.get("ui.UltimateManager.440.1") + key + " · " + cooldownText(player, weapon))
                .withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    public static void clear(UUID playerId) {
        // 冷却存在 runtime 里，玩家退出时由 LifeRuntime 一起清掉
    }
}
