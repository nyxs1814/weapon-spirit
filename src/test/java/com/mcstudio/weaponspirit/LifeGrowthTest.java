package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeGrowth;
import com.mcstudio.weaponspirit.util.LifePersona;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 数值与文案的确定性测试。这里不碰世界，只验证 M2/M3 的曲线定义和台词库完整性。
 */
class LifeGrowthTest {

    private static final double EPS = 1.0E-6D;

    @Test
    void anchorsMatchTheDesignTable() {
        assertEquals(0.0D, LifeGrowth.bonusPercent(0, false), EPS);
        assertEquals(0.0D, LifeGrowth.bonusPercent(1, false), EPS);
        assertEquals(50.0D, LifeGrowth.bonusPercent(100, false), EPS);
        assertEquals(100.0D, LifeGrowth.bonusPercent(1_000, false), EPS);
        assertEquals(200.0D, LifeGrowth.bonusPercent(10_000, false), EPS);
        assertEquals(500.0D, LifeGrowth.bonusPercent(100_000, false), EPS);
        assertEquals(1_000.0D, LifeGrowth.bonusPercent(1_000_000, false), EPS);
        // 超过最高档就封顶，不会继续膨胀
        assertEquals(1_000.0D, LifeGrowth.bonusPercent(50_000_000, false), EPS);
    }

    @Test
    void curveIsContinuousAndMonotonic() {
        double previous = -1.0D;
        double maxStep = 0.0D;
        for (int exponent = 0; exponent <= 6; exponent++) {
            for (int step = 0; step < 100; step++) {
                double kills = Math.pow(10, exponent + step / 100.0D);
                double percent = LifeGrowth.bonusPercent(kills, false);
                assertTrue(percent >= previous, "curve must not go down at kills=" + kills);
                if (previous >= 0) {
                    maxStep = Math.max(maxStep, percent - previous);
                }
                previous = percent;
            }
        }
        // 每 1/100 个数量级采样下，最大跨步也应该是个位数 —— 也就是没有跳变
        assertTrue(maxStep < 10.0D, "curve jumps too hard between samples: " + maxStep);
    }

    @Test
    void levelTwoDoublesTheWholeBonus() {
        for (double kills : new double[]{100, 1_000, 10_000, 100_000, 1_000_000}) {
            double single = LifeGrowth.damageMultiplier(kills, 1, false);
            double doubled = LifeGrowth.damageMultiplier(kills, 2, false);
            assertEquals(1.0D + (single - 1.0D) * 2.0D, doubled, EPS);
        }
    }

    @Test
    void yandereGrowsFasterAndHigher() {
        for (double kills : new double[]{100, 1_000, 10_000}) {
            double normal = LifeGrowth.bonusPercent(kills, false);
            double yandere = LifeGrowth.bonusPercent(kills, true);
            assertTrue(yandere > normal, "yandere must be stronger at kills=" + kills);
        }
        // 100 杀时正常武器 50%，病娇已经吃到成长加速 + 数值加成
        assertTrue(LifeGrowth.bonusPercent(100, true) > 50.0D);
        // 2 级下病娇的加成百分比依然高于普通武器的 1.2 倍（成长加速 x 数值加成）
        double normalLevel2 = LifeGrowth.bonusPercent(1_000, false) * 2.0D;
        double yandereLevel2 = LifeGrowth.bonusPercent(1_000, true) * 2.0D;
        assertTrue(yandereLevel2 > normalLevel2 * 1.2D);
    }

    @Test
    void nextAnchorWalksUpTheTiers() {
        assertEquals(100.0D, LifeGrowth.nextAnchor(10, false), 1.0E-3D);
        assertEquals(1_000.0D, LifeGrowth.nextAnchor(500, false), 1.0E-3D);
        assertEquals(-1.0D, LifeGrowth.nextAnchor(2_000_000, false), EPS);
    }

    @Test
    void everyPersonaCanSpeakInEveryStoryCategory() {
        RandomSource random = RandomSource.create(1234L);
        for (LifePersona persona : LifePersona.values()) {
            for (LifeDialogues.Cat cat : LifeDialogues.Cat.values()) {
                boolean yandereOnly = cat == LifeDialogues.Cat.YANDERE_DETECT
                        || cat == LifeDialogues.Cat.YANDERE_BLOCK
                        || cat == LifeDialogues.Cat.YANDERE_DESTROY;
                String line = LifeDialogues.pick(persona, cat, random);
                if (yandereOnly && persona != LifePersona.YANDERE) {
                    assertTrue(line.isEmpty(), "only yandere should have lines for " + cat);
                    continue;
                }
                assertTrue(!line.isEmpty(), "missing line for " + persona + "/" + cat);
            }
        }
    }

    /** 玩家死亡台词：4 性格 × 高低好感两层都要有，且两层不能是同一句。 */
    @Test
    void everyPersonaLamentsPlayerDeathInBothLayers() {
        RandomSource random = RandomSource.create(2026L);
        for (LifePersona persona : LifePersona.values()) {
            assertTrue(LifeDialogues.has(persona, LifeDialogues.Cat.PLAYER_DEATH, 0),
                    "low-favor death line missing for " + persona);
            assertTrue(LifeDialogues.has(persona, LifeDialogues.Cat.PLAYER_DEATH, 5_000),
                    "high-favor death line missing for " + persona);
            Set<String> layer0 = new HashSet<>();
            Set<String> layer1 = new HashSet<>();
            for (int i = 0; i < 40; i++) {
                layer0.add(LifeDialogues.pick(persona, LifeDialogues.Cat.PLAYER_DEATH, random, 0));
                layer1.add(LifeDialogues.pick(persona, LifeDialogues.Cat.PLAYER_DEATH, random, 5_000));
            }
            assertEquals(2, layer0.size(), persona + " should have 2 low-favor death lines");
            assertEquals(2, layer1.size(), persona + " should have 2 high-favor death lines");
            Set<String> overlap = new HashSet<>(layer0);
            overlap.retainAll(layer1);
            assertTrue(overlap.isEmpty(), persona + " low/high death lines must not be identical");
        }
    }

    @Test
    void personaWeightsCoverAllFourTypes() {
        RandomSource random = RandomSource.create(42L);
        Set<LifePersona> seen = new HashSet<>();
        for (int i = 0; i < 2_000; i++) {
            seen.add(LifePersona.random(random));
        }
        assertEquals(4, seen.size(), "all four personas should be reachable");
    }
}
