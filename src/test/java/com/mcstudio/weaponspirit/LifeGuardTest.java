package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeGuard;
import com.mcstudio.weaponspirit.util.LifePersona;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 替死规则 + 台词触发概率的确定性测试。
 */
class LifeGuardTest {

    @Test
    void normalWeaponNeedsThousandKillsAndHealthyDurability() {
        assertFalse(LifeGuard.canGuard(999, false, 0, 1000));
        assertTrue(LifeGuard.canGuard(1_000, false, 0, 1000));
        // 耐久掉到一半以下就拒绝出场
        assertTrue(LifeGuard.canGuard(1_000, false, 499, 1000));
        assertFalse(LifeGuard.canGuard(1_000, false, 500, 1000));
        assertFalse(LifeGuard.canGuard(5_000, false, 900, 1000));
    }

    @Test
    void yandereJumpsInEarlyAtAnyDurability() {
        assertFalse(LifeGuard.canGuard(99, true, 0, 1000));
        assertTrue(LifeGuard.canGuard(100, true, 0, 1000));
        assertTrue(LifeGuard.canGuard(100, true, 999, 1000));
    }

    @Test
    void onlyYandereSacrificesItselfBelowHalf() {
        assertTrue(LifeGuard.sacrifices(true, 900, 1000));
        assertTrue(LifeGuard.sacrifices(true, 500, 1000));
        assertFalse(LifeGuard.sacrifices(true, 100, 1000));
        assertFalse(LifeGuard.sacrifices(false, 900, 1000));
    }

    @Test
    void sunnyAndYandereTalkMoreOftenThanCold() {
        LifeDialogues.Cat[] chatty = {
                LifeDialogues.Cat.KILL, LifeDialogues.Cat.COMBAT, LifeDialogues.Cat.IDLE,
                LifeDialogues.Cat.PERIODIC, LifeDialogues.Cat.FRIENDLY
        };
        for (LifeDialogues.Cat cat : chatty) {
            double sunny = cat.chance(LifePersona.SUNNY);
            double yandere = cat.chance(LifePersona.YANDERE);
            double cold = cat.chance(LifePersona.COLD);
            assertTrue(sunny > cold, cat + " sunny should beat cold");
            assertTrue(yandere > cold, cat + " yandere should beat cold");
            assertTrue(cold < 0.2D, cat + " cold should stay quiet");
        }
    }

    /**
     * 默认全局倍率 0.25：非必发台词的判定概率要缩到原来的四分之一。
     *
     * <p>配置未加载时 {@code globalChanceFactor()} 返回内置默认值 0.25，
     * 所以这里算出来的是“新装模组、没动过配置”的真实手感。</p>
     */
    @Test
    void defaultGlobalFactorQuietensChatterToQuarter() {
        assertEquals(0.25D, com.mcstudio.weaponspirit.config.LifeConfig.globalChanceFactor(), 1.0E-9D,
                "default global factor must be 0.25");
        // KILL 基础 0.22 × 阳光 1.6 × 0.25 = 0.088
        assertEquals(0.088D, LifeDialogues.Cat.KILL.chance(LifePersona.SUNNY), 1.0E-9D,
                "KILL/SUNNY should drop to 0.088");
        // COMBAT 基础 0.12 × 高冷 0.4 × 0.25 = 0.012
        assertEquals(0.012D, LifeDialogues.Cat.COMBAT.chance(LifePersona.COLD), 1.0E-9D,
                "COMBAT/COLD should drop to 0.012");
        // 旧版密度（×1.0）下的值，用来对照确认“确实是四分之一”
        double oldKill = 0.22D * 1.6D;
        assertEquals(oldKill / 4.0D, LifeDialogues.Cat.KILL.chance(LifePersona.SUNNY), 1.0E-9D,
                "new density must be exactly a quarter of the old one");
    }

    /** 必发台词不吃全局倍率：降频不能把觉醒/挡刀变成“有时候不说话”。 */
    @Test
    void mandatoryCategoriesIgnoreGlobalFactor() {
        for (LifeDialogues.Cat cat : LifeDialogues.Cat.values()) {
            if (cat.chance() < 1.0D) {
                continue;
            }
            for (LifePersona persona : LifePersona.values()) {
                assertEquals(1.0D, cat.chance(persona), 1.0E-9D,
                        cat + "/" + persona + " is mandatory and must stay at 1.0");
            }
        }
    }

    /** 防刷屏：连杀时每只都会判定，冷却必须够长（至少 8 秒）。 */
    @Test
    void chatterCategoriesHaveSpamCooldown() {
        LifeDialogues.Cat[] spamProne = {
                LifeDialogues.Cat.KILL, LifeDialogues.Cat.COMBAT, LifeDialogues.Cat.FRIENDLY,
                LifeDialogues.Cat.IDLE, LifeDialogues.Cat.PERIODIC
        };
        for (LifeDialogues.Cat cat : spamProne) {
            assertTrue(cat.cooldownTicks() >= 160,
                    cat + " needs at least 8s cooldown to stop kill-streak spam, got " + cat.cooldownTicks());
        }
    }

    @Test
    void eventsAlwaysTriggerRegardlessOfPersona() {
        for (LifeDialogues.Cat cat : new LifeDialogues.Cat[]{
                LifeDialogues.Cat.MILESTONE, LifeDialogues.Cat.STRONG_FOE,
                LifeDialogues.Cat.AWAKEN, LifeDialogues.Cat.SAVE, LifeDialogues.Cat.SAVE_SACRIFICE}) {
            for (LifePersona persona : LifePersona.values()) {
                assertEquals(1.0D, cat.chance(persona), 1.0E-9D, cat + "/" + persona + " must always fire");
            }
        }
    }

    @Test
    void tooltipLinesCarryNumbers() {
        String kills = LifeDialogues.tipKills(LifePersona.SUNNY, 1234);
        assertTrue(kills.contains("1234"), "kill count must appear: " + kills);
        String next = LifeDialogues.tipNext(LifePersona.TAUNT, 5000, "42.0");
        assertTrue(next.contains("5000") && next.contains("42.0"), "next tier and bonus must appear: " + next);
        String max = LifeDialogues.tipMax(LifePersona.COLD, "1000.0");
        assertTrue(max.contains("1000.0"), "max line must show the bonus: " + max);
    }

    @Test
    void frenzyNeedsThresholdAndNoCooldown() {
        int required = com.mcstudio.weaponspirit.config.LifeConfig.frenzyRequiredKills();
        assertFalse(com.mcstudio.weaponspirit.frenzy.FrenzyManager.shouldStart(required - 1, false, true));
        assertTrue(com.mcstudio.weaponspirit.frenzy.FrenzyManager.shouldStart(required, false, true));
        // 已经狂热 / 冷却没好 都不能再进
        assertFalse(com.mcstudio.weaponspirit.frenzy.FrenzyManager.shouldStart(required + 5, true, true));
        assertFalse(com.mcstudio.weaponspirit.frenzy.FrenzyManager.shouldStart(required + 5, false, false));
    }

    @Test
    void lifestealTiersClampToConfiguredRange() {        assertEquals(0.2D, com.mcstudio.weaponspirit.config.LifeConfig.lifestealTier(0), 1.0E-9D);
        assertEquals(0.4D, com.mcstudio.weaponspirit.config.LifeConfig.lifestealTier(1), 1.0E-9D);
        // 超出档位一律取最后一档
        assertEquals(0.8D, com.mcstudio.weaponspirit.config.LifeConfig.lifestealTier(99), 1.0E-9D);
        // 等级决定起始档：2 级起手就是第二档
        assertEquals(1, com.mcstudio.weaponspirit.frenzy.FrenzyManager.lifestealTierIndex(2, 0));
        assertEquals(2, com.mcstudio.weaponspirit.frenzy.FrenzyManager.lifestealTierIndex(2,
                com.mcstudio.weaponspirit.config.LifeConfig.lifestealStepKills()));
    }

    @Test
    void breakDetectionFiresOnTheLastDurabilityPoint() {
        assertFalse(com.mcstudio.weaponspirit.util.LifeBreakRules.breaksThisHit(0, 1561));
        assertFalse(com.mcstudio.weaponspirit.util.LifeBreakRules.breaksThisHit(1558, 1561));
        // 最后一点耐久：这一下一定碎
        assertTrue(com.mcstudio.weaponspirit.util.LifeBreakRules.breaksThisHit(1560, 1561));
        assertTrue(com.mcstudio.weaponspirit.util.LifeBreakRules.breaksThisHit(1561, 1561));
        assertFalse(com.mcstudio.weaponspirit.util.LifeBreakRules.breaksThisHit(5, 0));
    }
}
