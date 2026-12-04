package com.mcstudio.weaponspirit.util;

import net.minecraft.util.Mth;

/**
 * 「生命」的攻击力成长曲线（M2 = 对数插值）。
 *
 * 锚点（有效杀敌数 -> 攻击力加成%）：
 *   1 -> 0, 100 -> 50, 1 000 -> 100, 10 000 -> 200, 100 000 -> 500, 1 000 000 -> 1000
 * 在 log10(有效杀敌数) 轴上做分段线性插值，所以相邻锚点之间是连续斜坡 —— 不会在门槛上突变。
 *
 * 有效杀敌数 = 普通击杀 +1.0、友好生物 +0.3（M5），病娇再乘 1.2（成长更快）。
 * 等级 2 把最终加成整体 x2。
 */
public final class LifeGrowth {

    /** 锚点杀敌数（与 PERCENT 一一对应）。 */
    private static final double[] KILL_ANCHORS = {1.0D, 100.0D, 1_000.0D, 10_000.0D, 100_000.0D, 1_000_000.0D};
    /** 锚点加成百分比。 */
    private static final double[] PERCENT_ANCHORS = {0.0D, 50.0D, 100.0D, 200.0D, 500.0D, 1_000.0D};

    /** 病娇成长加速倍率。 */
    public static final double YANDERE_GROWTH = 1.2D;
    /** 病娇数值倍率。 */
    public static final double YANDERE_VALUES = 1.2D;

    private LifeGrowth() {
    }

    /** 单级（1 级）的加成百分比，不含等级倍率。 */
    public static double bonusPercent(double points, boolean yandere) {
        double effective = Math.max(0.0D, points) * (yandere ? YANDERE_GROWTH : 1.0D);
        if (effective <= 1.0D) {
            return 0.0D;
        }
        double x = Math.log10(effective);
        double value;
        if (x >= Math.log10(KILL_ANCHORS[KILL_ANCHORS.length - 1])) {
            value = PERCENT_ANCHORS[PERCENT_ANCHORS.length - 1];
        } else {
            int i = 0;
            while (i < KILL_ANCHORS.length - 2 && x > Math.log10(KILL_ANCHORS[i + 1])) {
                i++;
            }
            double x0 = Math.log10(KILL_ANCHORS[i]);
            double x1 = Math.log10(KILL_ANCHORS[i + 1]);
            double t = Mth.clamp((x - x0) / (x1 - x0), 0.0D, 1.0D);
            value = Mth.lerp(t, PERCENT_ANCHORS[i], PERCENT_ANCHORS[i + 1]);
        }
        return value * (yandere ? YANDERE_VALUES : 1.0D);
    }

    /** 实际伤害倍率（含等级 2 的 x2 与病娇加成，并受配置上限约束）。 */
    public static double damageMultiplier(double points, int level, boolean yandere) {
        double percent = bonusPercent(points, yandere) * (level >= 2 ? 2.0D : 1.0D);
        if (com.mcstudio.weaponspirit.config.LifeConfig.growthCapEnabled()) {
            percent = Math.min(percent, com.mcstudio.weaponspirit.config.LifeConfig.growthCapPercent());
        }
        return 1.0D + percent / 100.0D;
    }

    /** 下一档门槛（用于 tooltip 与进阶对话），已到顶返回 -1。 */
    public static double nextAnchor(double points, boolean yandere) {
        double effective = Math.max(0.0D, points) * (yandere ? YANDERE_GROWTH : 1.0D);
        for (double anchor : KILL_ANCHORS) {
            if (effective < anchor) {
                return anchor / (yandere ? YANDERE_GROWTH : 1.0D);
            }
        }
        return -1.0D;
    }
}
