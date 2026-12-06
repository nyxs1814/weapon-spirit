package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.util.LifePersona;

/**
 * 大招数值的唯一来源（第 4 期重做）。
 *
 * 设计原则：**四个性格共用同一条基准曲线**，只靠性格系数与形态（持续 / 单次）区分，
 * 这样“统一水平”不是一句口号，而是一条能被单测钉住的公式：
 *
 * <pre>
 *   基准每秒伤害 coreDps = 攻击力 × (2% + 0.5% × 阶段)
 *   实际每秒伤害 dps     = coreDps × 性格系数
 *   单次爆发 burst       = dps × 12          （= 把 12 秒的持续输出压成一击）
 *   持续型总伤害         = dps × 持续秒数 × 每个目标
 *   每秒治疗 heal        = 攻击力 × (25% + 5% × 阶段) × 治疗系数
 * </pre>
 *
 * 结论：同一把武器、同一阶段、同一个目标身上，四种性格打出来的秒伤差距只有性格系数那么大
 * （阳光 0 是设计上的“纯辅助”，不参与伤害比较）。攻击力、阶段都同时进公式，改配置立刻全体生效。
 */
public final class UltimateNumbers {

    /** 阶段上限（与 LifeStage 的档位数一致）。 */
    public static final int MAX_STAGE = 8;

    /** 单次爆发 = 每秒伤害 × 12。 */
    public static final double BURST_MULTIPLE = 12.0D;

    /**
     * 浮游炮每次齐射的倍率。
     *
     * <p>浮游炮是「每秒一次、按目标分配」的持续输出，和傲娇/病娇那种一次性爆发（×12）本来就不是一回事；
     * 但它每秒的伤害数字太小（个位数）会让人以为技能坏了，所以给一个 3 倍的基础倍率。</p>
     */
    public static final double FUNNEL_VOLLEY_MULTIPLE = 3.0D;

    public static int clampStage(int stage) {
        return Math.max(0, Math.min(MAX_STAGE, stage));
    }

    // ------------------------------------------------------------------ 统一基准

    /** 基准每秒伤害：攻击力 × (2% + 0.5% × 阶段)。不含性格系数。 */
    public static double coreDps(double attack, int stage) {
        return Math.max(0.0D, attack) * (0.02D + 0.005D * clampStage(stage));
    }

    /**
     * 性格伤害系数：阳光纯辅助（0），傲娇 1.2，高冷 1.0（浮游炮自己打，单体偏低但覆盖广），
     * 病娇 1.6（毁灭性一击）。
     */
    public static double damageFactor(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> 0.0D;
            case TAUNT -> 1.2D;
            case COLD -> 1.0D;
            case YANDERE -> 1.6D;
        };
    }

    /** 每次结算（每秒）对单个目标的伤害。 */
    public static double dps(double attack, int stage, LifePersona persona) {
        return coreDps(attack, stage) * damageFactor(persona);
    }

    /** 单次爆发的总伤害（傲娇 / 病娇）。 */
    public static double burstTotal(double attack, int stage, LifePersona persona) {
        return dps(attack, stage, persona) * BURST_MULTIPLE;
    }

    /** 治疗系数：阳光最会奶，病娇只护主人，傲娇最少。 */
    public static double healFactor(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> 1.0D;
            case TAUNT -> 0.4D;
            case COLD -> 0.5D;
            case YANDERE -> 1.2D;
        };
    }

    /** 每秒治疗量（已含性格系数）。 */
    public static double healPerSecond(double attack, int stage, LifePersona persona) {
        return Math.max(0.0D, attack) * (0.25D + 0.05D * clampStage(stage)) * healFactor(persona);
    }

    /**
     * 持续型大招的持续时长（秒）：阳光靠光柱、高冷靠浮游炮。
     * 受配置 ultimate.durationScale 缩放（默认 1.0，不改变原有手感）。
     */
    public static int fieldSeconds(int stage, LifePersona persona, boolean bow) {
        int s = clampStage(stage);
        double scale = com.mcstudio.weaponspirit.config.LifeConfig.ultimateDurationScale();
        return (int) Math.max(1.0D, Math.round(baseSeconds(stage, persona, bow, s) * scale));
    }

    private static int baseSeconds(int stage, LifePersona persona, boolean bow, int s) {
        return switch (persona) {
            case SUNNY -> 10 + 2 * s + (bow ? 2 : 0);
            case COLD -> 12 + 3 * s;
            default -> 8 + 2 * s;
        };
    }

    // ------------------------------------------------------------------ 阳光：落下的光柱

    /** 光柱数量：近战一圈 6 道；弓箭按阶段递增（4 道起，每 2 阶 +1，封顶 8 道）。 */
    public static int pillarCount(int stage, boolean bow) {
        return bow ? Math.min(8, 4 + clampStage(stage) / 2) : 6;
    }

    /** 兼容旧调用：相当于 0 阶段。 */
    public static int pillarCount(boolean bow) {
        return pillarCount(0, bow);
    }

    /** 每道光柱的影响半径（3.5 格起，每阶 +0.5，封顶 7；再乘配置的 radiusScale）。 */
    public static double pillarRadius(int stage) {
        return Math.min(7.0D, 3.5D + 0.5D * clampStage(stage))
                * com.mcstudio.weaponspirit.config.LifeConfig.ultimateRadiusScale();
    }

    /**
     * 光柱落点所在环的半径：近战围自己一圈（5 格起），弓箭落雨覆盖更宽的目标区（6.5 格起）。
     * 弓箭的**中心**在准星命中点（见 UltimateField），所以两者是「更远 + 更散」。
     */
    public static double pillarRingRadius(int stage, boolean bow) {
        return (bow ? 6.5D : 5.0D) + 0.5D * clampStage(stage);
    }

    /** 第 index 道光柱落下的延迟（tick）：近战边打边落，弓箭先射上天再落雨。 */
    public static int pillarDelayTicks(int index, boolean bow) {
        int i = Math.max(0, index);
        return bow ? 24 + i * 3 : 4 + i * 3;
    }

    /** 光柱落点持续时间（tick）：从落地算起。 */
    public static int pillarLifetimeTicks(int stage) {
        return (8 + 2 * clampStage(stage)) * 20;
    }

    /** 压制（虚弱）持续时间：5 秒 + 1 秒/阶。 */
    public static int pillarSuppressTicks(int stage) {
        return (5 + clampStage(stage)) * 20;
    }

    /** 压制等级（虚弱）：阶段/2，封顶 IV。 */
    public static int pillarWeaknessAmp(int stage) {
        return Math.min(4, clampStage(stage) / 2);
    }

    /** 额外的减速等级：阶段到 4 之后才开始有，最高 III。 */
    public static int pillarSlowAmp(int stage) {
        return Math.max(0, Math.min(3, clampStage(stage) / 2 - 1));
    }

    // ------------------------------------------------------------------ 高冷：浮游炮

    /** 浮游炮数量：2 个起步，每 2 阶 +1，封顶 6 个。 */
    public static int funnelCount(int stage) {
        return Math.min(6, 2 + clampStage(stage) / 2);
    }

    /** 浮游炮环绕半径：近战贴身，弓箭拉开距离。 */
    public static double funnelOrbitRadius(boolean bow) {
        return (bow ? 4.6D : 3.4D) * com.mcstudio.weaponspirit.config.LifeConfig.ultimateRadiusScale();
    }

    /** 第 index 个浮游炮的高度（错开成上下两排）。 */
    public static double funnelHeight(int index) {
        return 1.5D + 0.35D * Math.max(0, index);
    }

    /** 浮游炮总输出：统一 dps 再乘阶段加成（每阶 +8%）。 */
    public static double funnelDps(double attack, int stage) {
        return dps(attack, stage, LifePersona.COLD) * (1.0D + 0.08D * clampStage(stage));
    }

    /**
     * 每次齐射里**单个目标**吃到的伤害。
     *
     * <p>之前是 {@code funnelDps / 门数}：一门炮分走 1/4 的输出，实机里单体一发只有 1~2 点，
     * 玩家反馈「高冷弓大招伤害异常偏低」。现在改成每门炮各自按满 dps 结算，
     * 由 {@code UltimateField.tickCold} 保证**同一个目标每秒只挨一发**（不会因门数叠加）。</p>
     */
    public static double funnelHitDamage(double attack, int stage) {
        return funnelDps(attack, stage) * FUNNEL_VOLLEY_MULTIPLE;
    }

    /** 浮游炮射程：弓箭 24 格，近战 5.5 格。 */
    public static double funnelRange(boolean bow) {
        return bow ? 24.0D : 5.5D;
    }

    /** 浮游炮命中附带的减速时长：6 秒 + 1 秒/阶。 */
    public static int funnelDebuffTicks(int stage) {
        return (6 + clampStage(stage)) * 20;
    }

    /** 命中附带的减速等级：3 阶起步、每 2 阶 +1，封顶 III。 */
    public static int funnelSlowAmp(int stage) {
        int s = clampStage(stage);
        return s < 3 ? 0 : Math.min(3, 1 + (s - 3) / 2);
    }

    private UltimateNumbers() {
    }
}
