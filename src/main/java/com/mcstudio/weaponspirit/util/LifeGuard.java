package com.mcstudio.weaponspirit.util;

/**
 * 替死（挡致命一击）的纯判定逻辑，独立出来便于单测。
 *
 * 规则：
 *  - 普通器灵武器：杀敌 ≥ 1000，且当前耐久 > 一半，才肯替主人挡；
 *  - 病娇器灵武器：杀敌 ≥ 100 就肯挡，任何耐久都挡；
 *    但如果触发时耐久已经不足一半，挡完会自我销毁。
 */
public final class LifeGuard {

    public static final int NORMAL_KILLS_REQUIRED = 1_000;
    public static final int YANDERE_KILLS_REQUIRED = 100;

    private LifeGuard() {
    }

    public static boolean eligible(int kills, boolean yandere) {
        int required = yandere
                ? com.mcstudio.weaponspirit.config.LifeConfig.guardYandereKills()
                : com.mcstudio.weaponspirit.config.LifeConfig.guardNormalKills();
        return kills >= required;
    }

    /** 耐久是否已经不足一半。 */
    public static boolean durabilityBelowHalf(int damageValue, int maxDamage) {
        if (maxDamage <= 0) {
            return true;
        }
        double left = maxDamage - damageValue;
        return left <= maxDamage / 2.0D;
    }

    public static boolean canGuard(int kills, boolean yandere, int damageValue, int maxDamage) {
        if (!eligible(kills, yandere)) {
            return false;
        }
        // 普通武器只在耐久高于一半时出手
        return yandere || !durabilityBelowHalf(damageValue, maxDamage);
    }

    /** 触发后是否自我销毁：只有病娇、且触发时耐久已不足一半。 */
    public static boolean sacrifices(boolean yandere, int damageValue, int maxDamage) {
        return yandere && durabilityBelowHalf(damageValue, maxDamage);
    }

    /** 病娇禁令：被禁用的武器杀敌数高于病娇武器时可以突破（严格大于）。 */
    public static boolean outranks(int usedKills, int yandereKills) {
        return usedKills > yandereKills;
    }

    /** 「护主」词条：按百分比减伤，最多叠到 60%，防止无敌。 */
    public static float applyGuard(float amount, double percent) {
        double capped = Math.min(0.6D, Math.max(0.0D, percent));
        return (float) (Math.max(0.0F, amount) * (1.0D - capped));
    }

    /**
     * 「格挡」词条：固定减伤，并且吃攻击力加成（攻击力越高挡得越多）。
     * base 是词条掷出的基础值，attackDamage 是玩家当前攻击力。
     */
    public static float blockReduction(double base, double attackDamage) {
        return (float) (Math.max(0.0D, base) * (1.0D + 0.15D * Math.max(0.0D, attackDamage)));
    }

    /**
     * 万杀「超级抵挡」是否可用（取消死亡事件，连 /kill 也挡）。     *
     * 只看两个条件：杀敌数到万杀档 + 自己的 30 秒冷却。
     * **故意不看耐久门槛**（普通挡刀会把耐久打到 1，看一眼就永远轮不到它），
     * **也不看普通挡刀的 lastGuardTick**（之前 /kill 失效就是因为两者共用冷却）。
     */
    public static boolean canSuperGuard(int kills, int unlockKills, long lastSuperGuardTick, long now) {
        return kills >= unlockKills && LifeHelper.superGuardReady(lastSuperGuardTick, now);
    }
}
