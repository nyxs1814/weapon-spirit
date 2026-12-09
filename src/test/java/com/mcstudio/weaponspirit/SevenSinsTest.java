package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.evolution.SevenSins;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 七大罪里可以纯函数验证的那部分。
 */
class SevenSinsTest {

    /** 怠惰：刚握住是 0，60 秒满档 666%，之后不再增长（有上限）。 */
    @Test
    void slothChargeCurveIsMonotonicAndCapped() {
        assertEquals(0.0D, SevenSins.slothBonus(0L), 1.0E-9D);
        assertTrue(SevenSins.slothBonus(600L) > 1.5D, "30 秒应有明显加成");
        assertEquals(SevenSins.SLOTH_MAX_BONUS, SevenSins.slothBonus(1_200L), 1.0E-9D);
        assertEquals(SevenSins.SLOTH_MAX_BONUS, SevenSins.slothBonus(99_999L), 1.0E-9D,
                "蓄势必须有上限，不能一直涨");
        double prev = -1.0D;
        for (long t = 0L; t <= 1_200L; t += 100L) {
            double v = SevenSins.slothBonus(t);
            assertTrue(v >= prev, "蓄势加成必须单调不减，t=" + t);
            prev = v;
        }
    }

    /** 暴食：每 10 点换 0.1 基础攻击力；一天 24000 tick；翻不到食物咬一半血。 */
    @Test
    void gluttonyConstants() {
        assertEquals(0.1D, SevenSins.GLUTTONY_ATTACK_PER_10, 1.0E-9D);
        assertEquals(24_000L, SevenSins.GLUTTONY_HUNGRY_TICKS);
        assertEquals(0.5F, SevenSins.GLUTTONY_BITE_RATIO, 1.0E-9F);
    }

    @Test
    void lustDrainsOneKillPerTenSeconds() {
        assertEquals(200L, SevenSins.LUST_DRAIN_TICKS);
    }

    @Test
    void wrathBurnsTwoPercentPerSecond() {
        assertEquals(0.02D, SevenSins.WRATH_BURN_RATIO, 1.0E-9D);
    }

    @Test
    void slothCapIsSixSixtySix() {
        assertEquals(6.66D, SevenSins.SLOTH_MAX_BONUS, 1.0E-9D);
    }
}
