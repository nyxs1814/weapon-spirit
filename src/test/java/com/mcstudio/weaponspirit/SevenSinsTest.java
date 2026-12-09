package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.evolution.SevenSins;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 七大罪里可以纯函数验证的那部分：怠惰的蓄势曲线、暴食的兑换比例、常数。
 */
class SevenSinsTest {

    /** 怠惰：刚握住是 0，30 秒过半，60 秒满档 666%。 */
    @Test
    void slothChargeCurveIsMonotonicAndCapped() {
        assertEquals(0.0D, SevenSins.slothBonus(0L), 1.0E-9D);
        assertTrue(SevenSins.slothBonus(300L) > 0.9D, "30 秒应有一档明显加成");
        assertEquals(SevenSins.SLOTH_MAX_BONUS, SevenSins.slothBonus(1_200L), 1.0E-9D);
        // 超过满档不再增长
        assertEquals(SevenSins.SLOTH_MAX_BONUS, SevenSins.slothBonus(9_999L), 1.0E-9D);
        // 单调不减
        double prev = -1.0D;
        for (long t = 0L; t <= 1_200L; t += 100L) {
            double v = SevenSins.slothBonus(t);
            assertTrue(v >= prev, "蓄势加成必须单调不减，t=" + t);
            prev = v;
        }
    }

    /** 暴食：每 10 点换 0.1 基础攻击力（比例常数固定）。 */
    @Test
    void gluttonyConversionRate() {
        assertEquals(0.1D, SevenSins.GLUTTONY_ATTACK_PER_10, 1.0E-9D);
        assertEquals(24_000L, SevenSins.GLUTTONY_HUNGRY_TICKS, "一天 = 24000 tick");
        assertEquals(0.5F, SevenSins.GLUTTONY_BITE_RATIO, 1.0E-9F);
    }

    /** 色欲：10 秒扣 1 击杀。 */
    @Test
    void lustDrainsOneKillPerTenSeconds() {
        assertEquals(200L, SevenSins.LUST_DRAIN_TICKS);
    }

    /** 暴怒：狂热期间每秒 2% 最大生命。 */
    @Test
    void wrathBurnsTwoPercentPerSecond() {
        assertEquals(0.02D, SevenSins.WRATH_BURN_RATIO, 1.0E-9D);
    }

    /** 怠惰满档就是 666%。 */
    @Test
    void slothCapIsSixSixtySix() {
        assertEquals(6.66D, SevenSins.SLOTH_MAX_BONUS, 1.0E-9D);
    }
}
