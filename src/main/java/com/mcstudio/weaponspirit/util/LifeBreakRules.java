package com.mcstudio.weaponspirit.util;

/**
 * 武器“会不会在这一下碎掉”的纯判定，独立出来便于单测。
 * 1.20.1 的 hurtAndBreak 不触发 PlayerDestroyItemEvent，只能自己在最后一击前预判。
 */
public final class LifeBreakRules {

    private LifeBreakRules() {
    }

    /** 这一下耐久会不会被打光（damageValue + 1 >= maxDamage）。 */
    public static boolean breaksThisHit(int damageValue, int maxDamage) {
        if (maxDamage <= 0) {
            return false;
        }
        return damageValue + 1 >= maxDamage;
    }
}
