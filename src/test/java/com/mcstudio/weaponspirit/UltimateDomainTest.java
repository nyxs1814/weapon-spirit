package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.evolution.UltimateDomain;
import com.mcstudio.weaponspirit.evolution.UltimateManager;
import com.mcstudio.weaponspirit.util.LifePersona;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 大招领域的数值规格：半径 / 时长 / 每秒治疗 / 减益时长与等级都随阶段提升。 */
class UltimateDomainTest {

    @Test
    void radiusAndDurationGrowWithStage() {
        assertEquals(10, UltimateDomain.radius(0), "初始半径 10 格");
        assertEquals(11, UltimateDomain.radius(1));
        assertEquals(13, UltimateDomain.radius(3));
        assertEquals(8 * 20, UltimateDomain.durationTicks(0), "初始 8 秒");
        assertEquals(14 * 20, UltimateDomain.durationTicks(3), "阶段 3 → 14 秒");
    }

    @Test
    void healPerSecondIsTwentyFivePercentPlusFivePerStage() {
        // 攻击力 10 → 初始每秒 2.5，阶段 3 → 4.0
        assertEquals(2.5F, UltimateDomain.healPerSecond(10.0D, 0), 1e-4);
        assertEquals(4.0F, UltimateDomain.healPerSecond(10.0D, 3), 1e-4);
        assertEquals(0.0F, UltimateDomain.healPerSecond(-5.0D, 0), 1e-4, "攻击力异常不能变成负治疗");
    }

    @Test
    void enemyDebuffLastsThirtySecondsPlusTwoPerStage() {
        assertEquals(30 * 20, UltimateDomain.enemyDebuffTicks(0));
        assertEquals(36 * 20, UltimateDomain.enemyDebuffTicks(3));
        // 等级按阶段/2，封顶
        assertEquals(0, UltimateDomain.enemyAmp(0));
        assertEquals(1, UltimateDomain.enemyAmp(2));
        assertEquals(2, UltimateDomain.enemyAmp(5));
        assertEquals(4, UltimateDomain.enemyAmp(9), "虚弱等级封顶 IV");
        assertEquals(3, UltimateDomain.allyAmp(9), "友军增益封顶 III");
    }

    @Test
    void allEightUltimatesHaveDistinctNames() {
        Set<String> names = new HashSet<>();
        for (LifePersona persona : LifePersona.values()) {
            names.add(UltimateDomain.name(persona, false));
            names.add(UltimateDomain.name(persona, true));
        }
        assertEquals(8, names.size(), "4 性格 × 近战/弓 应有 8 个不同的大招名：" + names);
        assertEquals("黎明怒号", UltimateDomain.name(LifePersona.SUNNY, false));
        assertEquals("日轮箭雨", UltimateDomain.name(LifePersona.SUNNY, true));
        assertEquals("黎明怒号", UltimateManager.name(LifePersona.SUNNY, false), "tooltip 与大招表要一致");
    }

    @Test
    void damageScaleStillAtLeastTriple() {
        assertTrue(UltimateManager.damageScale() >= 3.0D);
    }

    @Test
    void onlySunnyAndColdAreDomains() {
        assertTrue(UltimateDomain.isDomain(LifePersona.SUNNY));
        assertTrue(UltimateDomain.isDomain(LifePersona.COLD));
        assertTrue(!UltimateDomain.isDomain(LifePersona.TAUNT), "傲娇是单次爆发");
        assertTrue(!UltimateDomain.isDomain(LifePersona.YANDERE), "病娇是单次爆发");
    }

    @Test
    void sunnyDomainDealsNoDamageAtAll() {
        assertEquals(0.0D, UltimateDomain.dotPerSecond(100.0D, 5, LifePersona.SUNNY), 1e-9,
                "阳光领域完全不造成伤害，只上虚弱与增益");
        assertTrue(UltimateDomain.dotPerSecond(100.0D, 5, LifePersona.COLD) > 0.0D, "高冷仍有少量持续伤害");
    }

    @Test
    void burstIsTwelveTimesTheDomainPerSecondDamage() {
        for (LifePersona persona : new LifePersona[]{LifePersona.TAUNT, LifePersona.YANDERE}) {
            for (int stage = 0; stage <= 6; stage++) {
                double dot = UltimateDomain.dotPerSecond(50.0D, stage, persona);
                double burst = UltimateDomain.burstDamage(50.0D, stage, persona);
                assertEquals(12.0D, burst / dot, 1.0E-6D,
                        persona + " 阶段 " + stage + " 的爆发应等于「每秒伤害 × 12」");
            }
        }
    }

    @Test
    void ultimatePerksExistInBothPools() {
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.ULT_COST.fits(true));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.ULT_COST.fits(false), "节能近战弓箭都能用");
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.ULT_CD.fits(true));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.ULT_CD.fits(false), "回响近战弓箭都能用");
        // 数值区间：节能 10%~40%，回响 8%~30%
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.ULT_COST.min() >= 0.10D);
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.ULT_CD.max() <= 0.30D);
    }

    @Test
    void allNamesAreFourCharacters() {
        for (LifePersona persona : LifePersona.values()) {
            for (boolean bow : new boolean[]{false, true}) {
                String name = UltimateDomain.name(persona, bow);
                assertEquals(4, name.codePointCount(0, name.length()),
                        persona + (bow ? "/弓" : "/近战") + " 的大招名应为四字词：" + name);
            }
        }
    }

    @Test
    void cleaveGrowsWithStageAndConfigDefaults() {
        assertEquals(14.0D, UltimateDomain.cleaveLength(0), 1e-9);
        assertEquals(38.0D, UltimateDomain.cleaveLength(6), 1e-9);
        assertEquals(3.2D, UltimateDomain.cleaveHalfWidth(0), 1e-9);
        assertEquals(5.6D, UltimateDomain.cleaveHalfWidth(6), 1e-9);
        assertTrue(UltimateDomain.cleaveLength(6) > UltimateDomain.cleaveLength(3), "阶段越高剑气越长");
        // 配置默认：破坏方块开启，且有限额
        assertTrue(com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreaksBlocks());
        assertTrue(com.mcstudio.weaponspirit.config.LifeConfig.ultimateBreakLimit() > 0);
    }

    @Test
    void yandereMeleeIsBelovedBlade() {
        String name = UltimateDomain.name(LifePersona.YANDERE, false);
        assertEquals("挚爱之刃", name);
        assertEquals(4, name.codePointCount(0, name.length()), "挚爱之刃 必须是四字");
    }

    @Test
    void personaSpecialisation() {
        // 傲娇伤害更疼，病娇最具毁灭性，高冷偏低
        assertTrue(UltimateDomain.dotMultiplier(LifePersona.TAUNT) > UltimateDomain.dotMultiplier(LifePersona.COLD));
        assertTrue(UltimateDomain.dotMultiplier(LifePersona.YANDERE) > UltimateDomain.dotMultiplier(LifePersona.TAUNT));
        assertEquals(1.0D, UltimateDomain.healMultiplier(LifePersona.SUNNY), 1e-9);
        assertTrue(UltimateDomain.healMultiplier(LifePersona.TAUNT) < 1.0D, "傲娇治疗比阳光低，靠增伤");
        assertTrue(UltimateDomain.healMultiplier(LifePersona.YANDERE) > 1.0D, "病娇奶量高但只给主人");
        assertEquals(900, UltimateDomain.enemyDebuffTicks(0, LifePersona.COLD));
        assertEquals(600, UltimateDomain.enemyDebuffTicks(0, LifePersona.SUNNY));
    }
    @Test
    void absorptionCapIsTwentyPlusTenPercentAttack() {
        assertEquals(20.0F, UltimateDomain.absorptionCap(0.0D), 1e-4);
        assertEquals(25.0F, UltimateDomain.absorptionCap(50.0D), 1e-4);
        assertEquals(30.0F, UltimateDomain.absorptionCap(100.0D), 1e-4);
        assertEquals(20.0F, UltimateDomain.absorptionCap(-10.0D), 1e-4, "负攻击力不能把上限拉低");
    }

    @Test
    void legendaryPerksNeverAppearInNormalRolls() {
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(4321L);
        for (int i = 0; i < 400; i++) {
            for (com.mcstudio.weaponspirit.evolution.PerkSet.Instance option
                    : com.mcstudio.weaponspirit.evolution.PerkSet.rollOptions(3, i % 2 == 0, random, false)) {
                assertTrue(!option.perk().legendary(),
                        "普通选择不该刷出传说词条：" + option.perk());
            }
        }
    }

    @Test
    void epicRollsCanIncludeLegendaryPerks() {
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(77L);
        boolean sawLegendary = false;
        for (int i = 0; i < 600 && !sawLegendary; i++) {
            for (com.mcstudio.weaponspirit.evolution.PerkSet.Instance option
                    : com.mcstudio.weaponspirit.evolution.PerkSet.rollOptions(3, false, random, false,
                    com.mcstudio.weaponspirit.evolution.Perk.Rarity.EPIC)) {
                if (option.perk().legendary()) {
                    sawLegendary = true;
                }
            }
        }
        assertTrue(sawLegendary, "史诗保底有机会刷出传说词条");
    }

    @Test
    void newPerkPools() {
        var perk = com.mcstudio.weaponspirit.evolution.Perk.class;
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.TOUGHNESS.fits(false));
        // 第 14 期：巨大化改为近战专属（弓用不到），空出来的位置补进弓专属「肘击」
        assertTrue(!com.mcstudio.weaponspirit.evolution.Perk.REACH.fits(true), "巨大化改为近战专属");
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.REACH.fits(false));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.ELBOW.fits(true), "肘击是弓专属");
        assertTrue(!com.mcstudio.weaponspirit.evolution.Perk.ELBOW.fits(false));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.LOW_GRAVITY.fits(true));
        assertTrue(!com.mcstudio.weaponspirit.evolution.Perk.LOW_GRAVITY.fits(false), "重力无视是弓专属");
        assertTrue(!com.mcstudio.weaponspirit.evolution.Perk.NO_DRAG.fits(false), "阻力无视是弓专属");
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.GIANT_SLAYER.fits(true));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.LONGINUS.legendary());
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.LONGINUS.legendChance() <= 0.02D,
                "朗基努斯之枪必须是极低概率");
    }
    @Test
    void soulSnatchIsNerfedToThird() {
        var perk = com.mcstudio.weaponspirit.evolution.Perk.SOUL_SNATCH;
        assertTrue(perk.legendary(), "仍是传说词条");
        assertTrue(perk.max() <= 2.0D, "清空 AI 的时长上限压到 2 秒（原 6 秒的 1/3）");
        assertTrue(perk.min() <= 0.7D + 1.0E-9D, "下限同步压到 0.7 秒");
    }

    @Test
    void swiftBoostsVelocityAndGravity() {
        var perk = com.mcstudio.weaponspirit.evolution.Perk.SWIFT;
        assertTrue(perk.fits(true), "神速是弓专属");
        assertTrue(!perk.fits(false), "近战不该拿到神速");
        assertTrue(perk.min() > 0.0D && perk.max() <= 0.6D);
    }    @Test
    void swordWaveAndExplosiveArrowPools() {
        var wave = com.mcstudio.weaponspirit.evolution.Perk.SWORD_WAVE;
        assertTrue(wave.fits(false), "剑气是近战词条");
        assertTrue(!wave.fits(true), "弓不该拿到剑气");
        var boom = com.mcstudio.weaponspirit.evolution.Perk.EXPLOSIVE_ARROW;
        assertTrue(boom.fits(true), "爆炸箭是弓词条");
        assertTrue(!boom.fits(false), "近战不该拿到爆炸箭");
        // 配置开关统一以 enable 开头，默认允许大招耗碎
        assertTrue(com.mcstudio.weaponspirit.config.LifeConfig.ultimateDurabilityBreak());
        assertTrue(com.mcstudio.weaponspirit.config.LifeConfig.ultimateEnabled());
    }}
