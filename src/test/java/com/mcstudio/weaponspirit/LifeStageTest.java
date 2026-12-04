package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mcstudio.weaponspirit.util.LifeStage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 成长阶段（大招 / 替死特效 / 阶段名都按它成长）。 */
class LifeStageTest {

    @Test
    void ladderFollowsFinalAnchors() {
        assertArrayEquals(new int[]{0, 100, 1_000, 10_000, 20_000, 30_000, 40_000, 50_000},
                LifeStage.anchors(), "用户定稿的门槛：0 / 100 / 1k / 1w / 2w / 3w / 4w / 5w");
    }

    @Test
    void stageFollowsKillAnchors() {
        assertEquals(0, LifeStage.of(0, 1));
        assertEquals(0, LifeStage.of(99, 1));
        assertEquals(1, LifeStage.of(100, 1));
        assertEquals(2, LifeStage.of(1_000, 1));
        assertEquals(3, LifeStage.of(10_000, 1));
        assertEquals(4, LifeStage.of(20_000, 1));
        assertEquals(7, LifeStage.of(50_000, 1));
        assertEquals(7, LifeStage.of(5_000_000, 1));
    }

    @Test
    void levelTwoAddsOneStageAndCapsAtTopTier() {
        assertEquals(1, LifeStage.of(0, 2));
        assertEquals(4, LifeStage.of(10_000, 2));
        assertEquals(8, LifeStage.of(50_000, 2));
    }

    @Test
    void ultimateUnlocksAtTenThousandByDefault() {
        assertEquals(10_000, LifeConfig.ultimateUnlockKills());
        assertTrue(LifeStage.of(LifeConfig.ultimateUnlockKills(), 1) >= 3);
    }

    @Test
    void stageAnchorsComeFromConfig() {
        assertEquals(8, LifeStage.anchors().length);
        assertEquals(0, LifeStage.anchors()[0], "第一个门槛必须是 0");
    }

    @Test
    void nextAnchorFollowsTheSameLadderAsTooltip() {
        assertEquals(100, LifeStage.nextAnchor(0, 1));
        assertEquals(1_000, LifeStage.nextAnchor(100, 1));
        assertEquals(10_000, LifeStage.nextAnchor(1_000, 1));
        assertEquals(20_000, LifeStage.nextAnchor(15_000, 1));
        assertEquals(-1, LifeStage.nextAnchor(50_000, 1), "到顶阶后不应再显示下一档");
    }

    @Test
    void stageNamesDifferByPersona() {
        // 阳光：百杀初识 / 千杀熟悉 / 万杀恋慕
        assertEquals("初识", LifeStage.label(LifePersona.SUNNY, 1));
        assertEquals("熟悉", LifeStage.label(LifePersona.SUNNY, 2));
        assertEquals("恋慕", LifeStage.label(LifePersona.SUNNY, 3));
        // 病娇：喜爱 / 爱不释手 / 至死不渝
        assertEquals("喜爱", LifeStage.label(LifePersona.YANDERE, 1));
        assertEquals("爱不释手", LifeStage.label(LifePersona.YANDERE, 2));
        assertEquals("至死不渝", LifeStage.label(LifePersona.YANDERE, 3));
        // 四种性格同一阶段说法不同
        assertNotEquals(LifeStage.label(LifePersona.SUNNY, 2), LifeStage.label(LifePersona.COLD, 2));
        assertNotEquals(LifeStage.label(LifePersona.TAUNT, 2), LifeStage.label(LifePersona.YANDERE, 2));
    }
}
