package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.evolution.UltimateNumbers;
import com.mcstudio.weaponspirit.util.LifePersona;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 第 4 期大招的数值规格（统一基准 + 阳光光柱 + 高冷浮游炮）。
 *
 * 这些断言的目的是把“四个性格保持同一水平、都吃攻击力与阶段”这件事钉死：
 * 以后谁想把某个性格单独调强，就必然先改坏这里。
 */
class UltimateNumbersTest {

    private static final double EPS = 1.0E-9D;

    @Test
    void coreDpsScalesWithAttackAndStage() {
        assertEquals(2.0D, UltimateNumbers.coreDps(100.0D, 0), EPS, "阶段 0：攻击力 × 2%");
        assertEquals(6.0D, UltimateNumbers.coreDps(100.0D, 8), EPS, "阶段 8：攻击力 × 6%");
        assertTrue(UltimateNumbers.coreDps(200.0D, 3) > UltimateNumbers.coreDps(100.0D, 3), "攻击力越高越疼");
        assertTrue(UltimateNumbers.coreDps(100.0D, 4) > UltimateNumbers.coreDps(100.0D, 3), "阶段越高越疼");
        assertEquals(0.0D, UltimateNumbers.coreDps(-50.0D, 3), EPS, "负攻击力不能算出负伤害");
        // 超过 8 阶按 8 阶算，避免配置被乱填后数值失控
        assertEquals(UltimateNumbers.coreDps(100.0D, 8), UltimateNumbers.coreDps(100.0D, 99), EPS);
    }

    @Test
    void personaFactorsKeepEverySchoolOnOneLevel() {
        assertEquals(0.0D, UltimateNumbers.damageFactor(LifePersona.SUNNY), EPS, "阳光纯辅助，不造成伤害");
        assertEquals(1.2D, UltimateNumbers.damageFactor(LifePersona.TAUNT), EPS);
        assertEquals(1.0D, UltimateNumbers.damageFactor(LifePersona.COLD), EPS);
        assertEquals(1.6D, UltimateNumbers.damageFactor(LifePersona.YANDERE), EPS);
        // 统一水平：四个性格的伤害系数都落在 1.0 ~ 1.6 之间（阳光除外），没有任何一个是“另一个的两倍”
        for (LifePersona persona : LifePersona.values()) {
            double factor = UltimateNumbers.damageFactor(persona);
            assertTrue(factor == 0.0D || (factor >= 1.0D && factor <= 1.6D),
                    persona + " 的伤害系数跑出了统一区间：" + factor);
        }
    }

    @Test
    void burstIsExactlyTwelveSecondsOfDps() {
        for (LifePersona persona : LifePersona.values()) {
            for (int stage = 0; stage <= 8; stage++) {
                double dps = UltimateNumbers.dps(80.0D, stage, persona);
                assertEquals(dps * 12.0D, UltimateNumbers.burstTotal(80.0D, stage, persona), EPS,
                        "单次爆发必须等于每秒伤害 ×12（" + persona + " 阶段 " + stage + "）");
            }
        }
    }

    @Test
    void sustainedDamageMatchesBurstBudgetOverTime() {
        // 同一把武器、同一阶段：持续 12 秒的秒伤总和 == 一次爆发
        for (LifePersona persona : new LifePersona[]{LifePersona.COLD, LifePersona.TAUNT}) {
            double dps = UltimateNumbers.dps(90.0D, 4, persona);
            assertEquals(UltimateNumbers.burstTotal(90.0D, 4, persona), dps * UltimateNumbers.BURST_MULTIPLE, EPS,
                    persona + " 的持续输出与单次爆发必须能对上账");
        }
    }

    @Test
    void healScalesWithAttackAndStage() {
        assertEquals(25.0D, UltimateNumbers.healPerSecond(100.0D, 0, LifePersona.SUNNY), EPS);
        assertEquals(65.0D, UltimateNumbers.healPerSecond(100.0D, 8, LifePersona.SUNNY), EPS);
        assertTrue(UltimateNumbers.healPerSecond(100.0D, 0, LifePersona.SUNNY)
                        > UltimateNumbers.healPerSecond(100.0D, 0, LifePersona.COLD),
                "阳光奶量最高");
        assertEquals(0.0D, UltimateNumbers.healPerSecond(-10.0D, 3, LifePersona.SUNNY), EPS);
    }

    @Test
    void sunnyPillarsGrowWithStageAndBow() {
        assertEquals(6, UltimateNumbers.pillarCount(false), "近战一圈 6 道");
        // 第 14 期：弓箭光柱数量与阶段挂钩（4 道起，每 2 阶 +1，封顶 8 道）
        assertEquals(4, UltimateNumbers.pillarCount(0, true), "0 阶弓箭 4 道");
        assertEquals(5, UltimateNumbers.pillarCount(2, true));
        assertEquals(6, UltimateNumbers.pillarCount(4, true));
        assertEquals(8, UltimateNumbers.pillarCount(8, true), "高阶封顶 8 道");
        assertTrue(UltimateNumbers.pillarCount(8, true) >= UltimateNumbers.pillarCount(0, true),
                "阶段越高光柱越多");
        assertEquals(UltimateNumbers.pillarCount(0, true), UltimateNumbers.pillarCount(true),
                "旧调用等价于 0 阶");
        assertEquals(UltimateNumbers.pillarCount(0, false), UltimateNumbers.pillarCount(false));
        assertEquals(3.5D, UltimateNumbers.pillarRadius(0), EPS);
        assertEquals(6.0D, UltimateNumbers.pillarRadius(5), EPS);
        assertEquals(7.0D, UltimateNumbers.pillarRadius(8), EPS, "半径封顶 7 格");
        assertTrue(UltimateNumbers.pillarRingRadius(3, true) > UltimateNumbers.pillarRingRadius(3, false),
                "弓箭落在更远的目标区");
        assertTrue(UltimateNumbers.pillarDelayTicks(0, true) > UltimateNumbers.pillarDelayTicks(0, false),
                "弓箭要先射上天，落得比近战晚");
        assertTrue(UltimateNumbers.pillarLifetimeTicks(6) > UltimateNumbers.pillarLifetimeTicks(0),
                "阶段越高光柱留得越久");
        assertEquals(0, UltimateNumbers.pillarWeaknessAmp(1));
        assertEquals(2, UltimateNumbers.pillarWeaknessAmp(5));
        assertEquals(4, UltimateNumbers.pillarWeaknessAmp(9), "压制等级封顶 IV");
        assertEquals(0, UltimateNumbers.pillarSlowAmp(3), "低阶只压制不给减速");
        assertEquals(3, UltimateNumbers.pillarSlowAmp(9), "减速封顶 III");
    }

    @Test
    void coldFunnelsGrowInCountAndOutputWithStage() {
        assertEquals(2, UltimateNumbers.funnelCount(0));
        assertEquals(2, UltimateNumbers.funnelCount(1));
        assertEquals(3, UltimateNumbers.funnelCount(2));
        assertEquals(4, UltimateNumbers.funnelCount(4));
        assertEquals(6, UltimateNumbers.funnelCount(8), "浮游炮数量封顶 6 门");
        for (int stage = 0; stage < 8; stage++) {
            assertTrue(UltimateNumbers.funnelCount(stage + 1) >= UltimateNumbers.funnelCount(stage),
                    "浮游炮数量随阶段不下降");
        }
        // 总输出吃阶段加成
        assertTrue(UltimateNumbers.funnelDps(100.0D, 6) > UltimateNumbers.funnelDps(100.0D, 2),
                "浮游炮总输出随阶段提高");
        /*
         * 每次齐射的单体伤害 = 总 dps × 齐射倍率（断言的是新规则：不再除以门数）。
         * 之前的写法是 funnelDps = hit × 门数，实机里单体一发只有 1~2 点伤害（用户报的 bug 2）。
         */
        assertEquals(UltimateNumbers.funnelDps(100.0D, 4) * UltimateNumbers.FUNNEL_VOLLEY_MULTIPLE,
                UltimateNumbers.funnelHitDamage(100.0D, 4), EPS);
        assertTrue(UltimateNumbers.funnelHitDamage(100.0D, 8) > UltimateNumbers.funnelHitDamage(100.0D, 2),
                "高阶每次齐射也更疼");
        assertTrue(UltimateNumbers.funnelHitDamage(100.0D, 4) > UltimateNumbers.funnelDps(100.0D, 4),
                "齐射倍率必须 > 1，否则伤害数字小到像技能坏了");
        assertTrue(UltimateNumbers.funnelRange(true) > UltimateNumbers.funnelRange(false),
                "弓箭浮游炮射得更远");
        assertEquals(0, UltimateNumbers.funnelSlowAmp(2));
        assertEquals(3, UltimateNumbers.funnelSlowAmp(9), "减速等级封顶 III");
    }

    @Test
    void fieldDurationFollowsPersonaAndBow() {
        assertTrue(UltimateNumbers.fieldSeconds(0, LifePersona.SUNNY, true)
                        > UltimateNumbers.fieldSeconds(0, LifePersona.SUNNY, false),
                "日轮箭雨的落区比近战光柱阵更久");
        assertTrue(UltimateNumbers.fieldSeconds(0, LifePersona.COLD, false)
                        > UltimateNumbers.fieldSeconds(0, LifePersona.SUNNY, false),
                "高冷要求“持续时间较长”，必须比阳光长");
        assertTrue(UltimateNumbers.fieldSeconds(4, LifePersona.COLD, true)
                        > UltimateNumbers.fieldSeconds(0, LifePersona.COLD, true),
                "阶段越高浮游炮留得越久");
    }
}
