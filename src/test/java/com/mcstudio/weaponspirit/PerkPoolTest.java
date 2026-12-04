package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.evolution.EvolutionManager;
import com.mcstudio.weaponspirit.evolution.Perk;
import com.mcstudio.weaponspirit.evolution.PerkSet;
import com.mcstudio.weaponspirit.util.LifeBreakRules;
import com.mcstudio.weaponspirit.util.LifeGuard;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 进化词条池的确定性测试：近战 / 弓箭池必须分开，稀有度必须随数值单调，重掷次数要能累积。
 */
class PerkPoolTest {

    @Test
    void meleePoolHasNoBowOnlyPerks() {
        RandomSource random = RandomSource.create(7L);
        List<PerkSet.Instance> options = PerkSet.rollOptions(12, false, random, false);
        for (PerkSet.Instance instance : options) {
            Perk.Pool pool = instance.perk().pool();
            assertTrue(pool == Perk.Pool.MELEE || pool == Perk.Pool.BOTH,
                    "melee weapon rolled a bow-only perk: " + instance.perk());
        }
    }

    @Test
    void bowPoolHasNoMeleeOnlyPerks() {
        RandomSource random = RandomSource.create(11L);
        List<PerkSet.Instance> options = PerkSet.rollOptions(12, true, random, false);
        for (PerkSet.Instance instance : options) {
            Perk.Pool pool = instance.perk().pool();
            assertTrue(pool == Perk.Pool.BOW || pool == Perk.Pool.BOTH,
                    "bow rolled a melee-only perk: " + instance.perk());
        }
    }

    @Test
    void optionsAreDistinct() {
        RandomSource random = RandomSource.create(3L);
        List<PerkSet.Instance> options = PerkSet.rollOptions(3, false, random, false);
        long distinct = options.stream().map(PerkSet.Instance::perk).distinct().count();
        assertEquals(options.size(), distinct, "three选项不能重复");
    }

    @Test
    void rarityFollowsValue() {
        for (Perk perk : Perk.values()) {
            if (perk.max() <= perk.min()) {
                // 纯功能词条（如杀戮光环）没有数值区间，恒定传说
                assertEquals(Perk.Rarity.LEGENDARY, PerkSet.rarityOf(perk, perk.min()));
                continue;
            }
            assertEquals(Perk.Rarity.COMMON, PerkSet.rarityOf(perk, perk.min()));
            assertEquals(Perk.Rarity.LEGENDARY, PerkSet.rarityOf(perk, perk.max()));
            assertTrue(PerkSet.rarityOf(perk, perk.min() + (perk.max() - perk.min()) * 0.5).ordinal()
                    > PerkSet.rarityOf(perk, perk.min()).ordinal(), "mid value should be rarer than min");
        }
    }

    @Test
    void rollStaysInsideThePerkRange() {
        RandomSource random = RandomSource.create(99L);
        for (int i = 0; i < 200; i++) {
            for (Perk perk : Perk.values()) {
                PerkSet.Instance rolled = PerkSet.roll(perk, random, i % 2 == 0);
                assertTrue(rolled.value() >= perk.min() - 1.0E-9D, perk + " rolled below min");
                assertTrue(rolled.value() <= perk.max() + 1.0E-9D, perk + " rolled above max");
            }
        }
    }

    @Test
    void epicGuaranteeNeverRollsBelowEpic() {
        RandomSource random = RandomSource.create(2026L);
        for (int i = 0; i < 50; i++) {
            for (PerkSet.Instance instance : PerkSet.rollOptions(3, false, random, false, Perk.Rarity.EPIC)) {
                assertTrue(instance.rarity().ordinal() >= Perk.Rarity.EPIC.ordinal(),
                        "史诗保底掷出了 " + instance.rarity() + ": " + instance.perk());
            }
        }
    }

    @Test
    void rerollBankAccumulatesAndCaps() {        assertEquals(3, EvolutionManager.bankForNewChoice(0));
        assertEquals(6, EvolutionManager.bankForNewChoice(3));
        assertEquals(9, EvolutionManager.bankForNewChoice(7));
        assertEquals(9, EvolutionManager.bankForNewChoice(9));
    }

    @Test
    void frenzyThresholdConfigIsSane() {
        int base = LifeConfig.frenzyRequiredKills();
        assertTrue(base > 0, "frenzy required kills must be positive");
        assertTrue(base <= 10_000, "frenzy required kills should stay in range");
    }

    @Test
    void guardAndBreakRulesStillHold() {
        assertFalse(LifeGuard.canGuard(999, false, 0, 1000));
        assertTrue(LifeBreakRules.breaksThisHit(1560, 1561));
    }

    @Test
    void quickDrawIsBowOnlyAndPenetrateIsShared() {
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.QUICK_DRAW.fits(true), "弓能拿到拉弓速度");
        assertFalse(com.mcstudio.weaponspirit.evolution.Perk.QUICK_DRAW.fits(false), "近战不该拿到拉弓速度");
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.PENETRATE.fits(true));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.PENETRATE.fits(false), "两边都要有破防节奏");
    }

    @Test
    void iframeReductionClampsAndNeverGrows() {
        assertEquals(20, com.mcstudio.weaponspirit.util.LifeHelper.reduceIframes(20, 0.0D));
        assertEquals(12, com.mcstudio.weaponspirit.util.LifeHelper.reduceIframes(20, 0.4D));
        assertEquals(0, com.mcstudio.weaponspirit.util.LifeHelper.reduceIframes(5, 1.0D));
        assertEquals(0, com.mcstudio.weaponspirit.util.LifeHelper.reduceIframes(0, 0.5D));
        // 超大参数也不会变成负数或反向增长
        assertEquals(0, com.mcstudio.weaponspirit.util.LifeHelper.reduceIframes(20, 999.0D));
        assertEquals(7, com.mcstudio.weaponspirit.util.LifeHelper.reduceIframes(7, -3.0D));
    }

    @Test
    void ultimateDamageIsAtLeastTriple() {
        assertTrue(com.mcstudio.weaponspirit.evolution.UltimateManager.damageScale() >= 3.0D,
                "大招系数至少 3 倍，保证高于平砍");
    }

    @Test
    void rapidFireMatchesNormalFullDraw() {
        // 没有疾弦：连发间隔必须等于正常满蓄力（20 tick），不能比手动更快
        assertEquals(20, com.mcstudio.weaponspirit.util.LifeHelper.bowDrawTicks(0.0D, 20));
        // 有疾弦才缩短，并且有 1 tick 下限
        assertEquals(11, com.mcstudio.weaponspirit.util.LifeHelper.bowDrawTicks(0.45D, 20));
        assertEquals(4, com.mcstudio.weaponspirit.util.LifeHelper.bowDrawTicks(0.9D, 20));
        assertEquals(1, com.mcstudio.weaponspirit.util.LifeHelper.bowDrawTicks(5.0D, 1));
    }

    @Test
    void homingSpeedGrowsWithDistanceAndIsCapped() {
        assertEquals(0.35D, com.mcstudio.weaponspirit.util.LifeHelper.homingSpeed(0.0D), 1e-9);
        assertEquals(0.95D, com.mcstudio.weaponspirit.util.LifeHelper.homingSpeed(10.0D), 1e-9);
        assertEquals(1.6D, com.mcstudio.weaponspirit.util.LifeHelper.homingSpeed(200.0D), 1e-9,
                "远距离上限 1.6 格/tick，不能瞬移");
        assertEquals(0.35D, com.mcstudio.weaponspirit.util.LifeHelper.homingSpeed(-5.0D), 1e-9);
    }

    @Test
    void superGuardHasThirtySecondInternalCooldown() {
        long never = Long.MIN_VALUE;
        assertTrue(com.mcstudio.weaponspirit.util.LifeHelper.superGuardReady(never, 0L), "从未触发过必须可用");
        assertFalse(com.mcstudio.weaponspirit.util.LifeHelper.superGuardReady(1000L, 1000L), "刚挡完不能马上再挡");
        assertFalse(com.mcstudio.weaponspirit.util.LifeHelper.superGuardReady(1000L, 1599L), "29.95 秒仍在冷却");
        assertTrue(com.mcstudio.weaponspirit.util.LifeHelper.superGuardReady(1000L, 1600L), "满 30 秒恢复");
    }

    @Test
    void superGuardIgnoresNormalGuardCooldownAndDurability() {
        // 万杀档 + 自己的冷却就绪 → 可用，即便普通挡刀刚用过、耐久低于一半
        assertTrue(com.mcstudio.weaponspirit.util.LifeGuard.canSuperGuard(10_000, 10_000, Long.MIN_VALUE, 0L));
        assertTrue(com.mcstudio.weaponspirit.util.LifeGuard.canSuperGuard(20_000, 10_000, Long.MIN_VALUE, 500L));
        // 没到万杀档 → 不可用
        assertFalse(com.mcstudio.weaponspirit.util.LifeGuard.canSuperGuard(9_999, 10_000, Long.MIN_VALUE, 0L));
        // 30 秒内置冷却未走完 → 不可用（不毁武器也躲不过）
        assertFalse(com.mcstudio.weaponspirit.util.LifeGuard.canSuperGuard(10_000, 10_000, 100L, 699L));
        assertTrue(com.mcstudio.weaponspirit.util.LifeGuard.canSuperGuard(10_000, 10_000, 100L, 700L));
    }

    @Test
    void loyaltyWaitsTwoSecondsBeforeReturning() {
        assertEquals(40, com.mcstudio.weaponspirit.util.LifeHelper.LOYALTY_RETURN_DELAY_TICKS);
    }

    @Test
    void meleeComboIntervalFollowsAttackSpeed() {
        // 攻速 1.6（铁剑）→ 12.5 tick，向上取整 13
        assertEquals(13, com.mcstudio.weaponspirit.util.LifeHelper.meleeIntervalTicks(1.6D));
        // 攻速 4.0（狂化/高攻速）→ 5 tick
        assertEquals(5, com.mcstudio.weaponspirit.util.LifeHelper.meleeIntervalTicks(4.0D));
        // 攻速 1.0 → 20 tick（和原版满蓄力一致）
        assertEquals(20, com.mcstudio.weaponspirit.util.LifeHelper.meleeIntervalTicks(1.0D));
        // 极端值：0 与负数都不能除爆
        assertEquals(200, com.mcstudio.weaponspirit.util.LifeHelper.meleeIntervalTicks(0.0D));
        assertEquals(200, com.mcstudio.weaponspirit.util.LifeHelper.meleeIntervalTicks(-3.0D));
    }

    @Test
    void returnCauseIsClassifiedBeforeTextIsPicked() {
        var helper = com.mcstudio.weaponspirit.util.LifeHelper.class;
        // 死亡掉落也会带 thrower，所以“刚死过”优先判定为意外掉落
        assertEquals(com.mcstudio.weaponspirit.util.LifeHelper.RETURN_LOST,
                com.mcstudio.weaponspirit.util.LifeHelper.classifyReturn(true, true));
        // 自己按 Q 丢出去的 → 主动丢弃
        assertEquals(com.mcstudio.weaponspirit.util.LifeHelper.RETURN_DROP,
                com.mcstudio.weaponspirit.util.LifeHelper.classifyReturn(false, true));
        // 炸飞 / 漏斗 / 箱子被拆等 → 意外掉落
        assertEquals(com.mcstudio.weaponspirit.util.LifeHelper.RETURN_LOST,
                com.mcstudio.weaponspirit.util.LifeHelper.classifyReturn(false, false));
        // 被玩家拿走是独立路径
        assertEquals(com.mcstudio.weaponspirit.util.LifeDialogues.Cat.RETURN_STOLEN,
                com.mcstudio.weaponspirit.util.LifeHelper.returnCat(
                        com.mcstudio.weaponspirit.util.LifeHelper.RETURN_STOLEN));
        assertEquals(com.mcstudio.weaponspirit.util.LifeDialogues.Cat.RETURN_DROP,
                com.mcstudio.weaponspirit.util.LifeHelper.returnCat(
                        com.mcstudio.weaponspirit.util.LifeHelper.RETURN_DROP));
    }

    @Test
    void everyPersonaHasAllThreeReturnLines() {
        for (com.mcstudio.weaponspirit.util.LifePersona persona
                : com.mcstudio.weaponspirit.util.LifePersona.values()) {
            for (com.mcstudio.weaponspirit.util.LifeDialogues.Cat cat : java.util.List.of(
                    com.mcstudio.weaponspirit.util.LifeDialogues.Cat.RETURN_DROP,
                    com.mcstudio.weaponspirit.util.LifeDialogues.Cat.RETURN_LOST,
                    com.mcstudio.weaponspirit.util.LifeDialogues.Cat.RETURN_STOLEN)) {
                String line = com.mcstudio.weaponspirit.util.LifeDialogues.pick(
                        persona, cat, net.minecraft.util.RandomSource.create(7L));
                assertTrue(line != null && !line.isEmpty(),
                        persona + " 缺少 " + cat + " 的台词");
            }
        }
    }
    @Test
    void guardAndBlockPerks() {
        // 护主：百分比减伤，封顶 60%
        assertEquals(8.0F, com.mcstudio.weaponspirit.util.LifeGuard.applyGuard(10.0F, 0.20D), 1e-4);
        assertEquals(4.0F, com.mcstudio.weaponspirit.util.LifeGuard.applyGuard(10.0F, 0.60D), 1e-4);
        assertEquals(4.0F, com.mcstudio.weaponspirit.util.LifeGuard.applyGuard(10.0F, 0.95D), 1e-4,
                "叠加超过 60% 也按 60% 封顶，防止无敌");
        // 格挡：固定值 x (1 + 0.15 x 攻击力)
        assertEquals(4.0F, com.mcstudio.weaponspirit.util.LifeGuard.blockReduction(4.0D, 0.0D), 1e-4);
        assertEquals(5.2F, com.mcstudio.weaponspirit.util.LifeGuard.blockReduction(4.0D, 2.0D), 1e-4);
        assertEquals(10.0F, com.mcstudio.weaponspirit.util.LifeGuard.blockReduction(4.0D, 10.0D), 1e-4);
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.GUARD.fits(true));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.GUARD.fits(false));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.BLOCK.fits(true));
        assertTrue(com.mcstudio.weaponspirit.evolution.Perk.BLOCK.fits(false));
        assertTrue(com.mcstudio.weaponspirit.config.LifeConfig.blockSound());
    }
    @Test
    void yandereYieldsToStrongerWeapon() {
        // 严格大于才放行：杀敌数相同仍然被禁
        assertTrue(com.mcstudio.weaponspirit.util.LifeGuard.outranks(1_001, 1_000));
        assertTrue(!com.mcstudio.weaponspirit.util.LifeGuard.outranks(1_000, 1_000));
        assertTrue(!com.mcstudio.weaponspirit.util.LifeGuard.outranks(999, 1_000));
        // 默认强制处理方式是「破碎」
        assertEquals("break", com.mcstudio.weaponspirit.config.LifeConfig.yandereDestroyMode());
    }

    @Test
    void tridentNeverRollsSweep() {
        // 三叉戟没有横扫机制：随机池里必须永远刷不到「横扫继承基础伤害」
        var random = net.minecraft.util.RandomSource.create(1234L);
        java.util.Set<com.mcstudio.weaponspirit.evolution.Perk> excluded =
                java.util.Set.of(com.mcstudio.weaponspirit.evolution.Perk.SWEEP);
        for (int round = 0; round < 200; round++) {
            for (var option : com.mcstudio.weaponspirit.evolution.PerkSet.rollOptions(
                    12, false, random, false,
                    com.mcstudio.weaponspirit.evolution.Perk.Rarity.COMMON, true, excluded)) {
                assertFalse(com.mcstudio.weaponspirit.evolution.Perk.SWEEP == option.perk(),
                        "三叉戟不该刷到横扫词条");
            }
        }
    }

}
