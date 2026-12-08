package com.mcstudio.weaponspirit.util;

import net.minecraft.util.RandomSource;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * 台词库：4 种性格 × **低好感 / 高好感** 两套 × 若干场景。
 *
 * <p>好感分层：千杀（1000 击杀）之前说低好感那套，之后换成高好感那套，
 * 由 {@link #pick(LifePersona, Cat, RandomSource, int)} 按击杀数选择；
 * 调用方不用自己判断，把武器的击杀数传进来即可。</p>
 */
public final class LifeDialogues {

    /** 低好感 / 高好感的分界击杀数。 */
    public static final int HIGH_FAVOR_KILLS = 1_000;

    public enum Cat {
        AWAKEN(1.0, 0),
        /** 击杀：连杀时每只都会判定，冷却必须够长，否则一刀砍死一群就是刷屏。 */
        KILL(0.22, 200),
        COMBAT(0.12, 400),
        IDLE(0.25, 600),
        PERIODIC(0.2, 1200),
        FRIENDLY(0.25, 400),
        MILESTONE(1.0, 0),
        STRONG_FOE(1.0, 0),
        LONG_IDLE(0.6, 2400),
        NOT_OWNER(1.0, 400),
        SAVE(1.0, 0),
        SAVE_SACRIFICE(1.0, 0),
        FRENZY_START(1.0, 0),
        FRENZY_KILL(1.0, 200),
        FRENZY_END(1.0, 0),
        SLEEP(0.85, 1200),
        FISH(0.7, 1200),
        /** 玩家死亡：死亡那一刻记账，重生后再开口；同一把武器 5 分钟内只安慰一次。 */
        PLAYER_DEATH(0.7, 6000),
        ANVIL(1.0, 0),
        BROKEN(1.0, 0),
        RESTORED(1.0, 0),
        FIRST_NETHER(1.0, 0),
        FIRST_END(1.0, 0),
        FIRST_WITHER(1.0, 0),
        FIRST_DRAGON(1.0, 0),
        EVOLVE(1.0, 0),
        ULTIMATE(1.0, 0),
        HUMANITY_RESTORE(1.0, 0),
        /** 病娇让步（对方武器更强）：20 秒冷却，否则每次挥砍都会重复同一句。 */
    YANDERE_YIELD(1.0, 400),
        EVOLVE_HINT(0.35, 400),
        ULTIMATE_CAST(1.0, 0),
        RETURN_DROP(1.0, 0),
        RETURN_LOST(1.0, 0),
        RETURN_STOLEN(1.0, 0),
        YANDERE_DETECT(1.0, 1200),
        YANDERE_BLOCK(1.0, 200),
        YANDERE_DESTROY(1.0, 0),
        /** 灵体转移台：灵体从旧武器搬进新武器的那一刻（必发）。 */
        TRANSFER(1.0, 0),
        ;

        private final double chance;
        private final int cooldownTicks;

        Cat(double chance, int cooldownTicks) {
            this.chance = chance;
            this.cooldownTicks = cooldownTicks;
        }

        public double chance() {
            return chance;
        }

        /**
         * 闲聊概率：按性格系数缩放（阳光/病娇更爱说、高冷更沉默），再乘全局总倍率。
         *
         * <p>必发类别（chance = 1.0）原样返回，不吃全局倍率——觉醒 / 晋升 / 挡刀 / 破碎
         * 这些关键时刻必须出声，不能因为“降频”变成有时沉默。</p>
         */
        public double chance(LifePersona persona) {
            double base = chance;
            if (base >= 1.0D) {
                return 1.0D;
            }
            double scaled = base
                    * com.mcstudio.weaponspirit.config.LifeConfig.chanceFactor(persona)
                    * com.mcstudio.weaponspirit.config.LifeConfig.globalChanceFactor();
            return Math.min(0.95D, scaled);
        }

        public int cooldownTicks() {
            return cooldownTicks;
        }
    }

    private static final Map<LifePersona, Map<Cat, String[]>> LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, Map<Cat, String[]>> HIGH = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_KILLS_LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_KILLS_HIGH = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_NEXT_LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_NEXT_HIGH = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_MAX_LOW = new EnumMap<>(LifePersona.class);
    private static final Map<LifePersona, String> TIP_MAX_HIGH = new EnumMap<>(LifePersona.class);

    static {
        put(LOW, LifePersona.TAUNT, Cat.AWAKEN, "dialogue.low.taunt.awaken.1", "dialogue.low.taunt.awaken.2");
        put(LOW, LifePersona.TAUNT, Cat.KILL, "dialogue.low.taunt.kill.1", "dialogue.low.taunt.kill.2", "dialogue.low.taunt.kill.3");
        put(LOW, LifePersona.TAUNT, Cat.COMBAT, "dialogue.low.taunt.combat.1", "dialogue.low.taunt.combat.2", "dialogue.low.taunt.combat.3");
        put(LOW, LifePersona.TAUNT, Cat.IDLE, "dialogue.low.taunt.idle.1", "dialogue.low.taunt.idle.2", "dialogue.low.taunt.idle.3");
        put(LOW, LifePersona.TAUNT, Cat.PERIODIC, "dialogue.low.taunt.periodic.1", "dialogue.low.taunt.periodic.2", "dialogue.low.taunt.periodic.3");
        put(LOW, LifePersona.TAUNT, Cat.FRIENDLY, "dialogue.low.taunt.friendly.1", "dialogue.low.taunt.friendly.2", "dialogue.low.taunt.friendly.3");
        put(LOW, LifePersona.TAUNT, Cat.MILESTONE, "dialogue.low.taunt.milestone.1", "dialogue.low.taunt.milestone.2");
        put(LOW, LifePersona.TAUNT, Cat.STRONG_FOE, "dialogue.low.taunt.strong_foe.1", "dialogue.low.taunt.strong_foe.2");
        put(LOW, LifePersona.TAUNT, Cat.LONG_IDLE, "dialogue.low.taunt.long_idle.1", "dialogue.low.taunt.long_idle.2", "dialogue.low.taunt.long_idle.3");
        put(LOW, LifePersona.TAUNT, Cat.NOT_OWNER, "dialogue.low.taunt.not_owner.1", "dialogue.low.taunt.not_owner.2", "dialogue.low.taunt.not_owner.3");
        put(LOW, LifePersona.TAUNT, Cat.SAVE, "dialogue.low.taunt.save.1", "dialogue.low.taunt.save.2");
        put(LOW, LifePersona.TAUNT, Cat.SAVE_SACRIFICE, "dialogue.low.taunt.save_sacrifice.1", "dialogue.low.taunt.save_sacrifice.2");
        put(LOW, LifePersona.TAUNT, Cat.FRENZY_START, "dialogue.low.taunt.frenzy_start.1", "dialogue.low.taunt.frenzy_start.2");
        put(LOW, LifePersona.TAUNT, Cat.FRENZY_KILL, "dialogue.low.taunt.frenzy_kill.1", "dialogue.low.taunt.frenzy_kill.2");
        put(LOW, LifePersona.TAUNT, Cat.FRENZY_END, "dialogue.low.taunt.frenzy_end.1", "dialogue.low.taunt.frenzy_end.2");
        put(LOW, LifePersona.TAUNT, Cat.SLEEP, "dialogue.low.taunt.sleep.1", "dialogue.low.taunt.sleep.2");
        put(LOW, LifePersona.TAUNT, Cat.FISH, "dialogue.low.taunt.fish.1", "dialogue.low.taunt.fish.2");
        put(LOW, LifePersona.TAUNT, Cat.ANVIL, "dialogue.low.taunt.anvil.1", "dialogue.low.taunt.anvil.2");
        put(LOW, LifePersona.TAUNT, Cat.BROKEN, "dialogue.low.taunt.broken.1", "dialogue.low.taunt.broken.2");
        put(LOW, LifePersona.TAUNT, Cat.RESTORED, "dialogue.low.taunt.restored.1", "dialogue.low.taunt.restored.2");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_NETHER, "dialogue.low.taunt.first_nether.1", "dialogue.low.taunt.first_nether.2");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_END, "dialogue.low.taunt.first_end.1", "dialogue.low.taunt.first_end.2");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_WITHER, "dialogue.low.taunt.first_wither.1");
        put(LOW, LifePersona.TAUNT, Cat.FIRST_DRAGON, "dialogue.low.taunt.first_dragon.1");
        put(LOW, LifePersona.TAUNT, Cat.EVOLVE, "dialogue.low.taunt.evolve.1", "dialogue.low.taunt.evolve.2");
        put(LOW, LifePersona.TAUNT, Cat.ULTIMATE, "dialogue.low.taunt.ultimate.1", "dialogue.low.taunt.ultimate.2");
        put(LOW, LifePersona.TAUNT, Cat.HUMANITY_RESTORE, "dialogue.low.taunt.humanity_restore.1", "dialogue.low.taunt.humanity_restore.2");
        put(LOW, LifePersona.TAUNT, Cat.YANDERE_YIELD, "dialogue.low.taunt.yandere_yield.1", "dialogue.low.taunt.yandere_yield.2");
        put(LOW, LifePersona.TAUNT, Cat.EVOLVE_HINT, "dialogue.low.taunt.evolve_hint.1", "dialogue.low.taunt.evolve_hint.2");
        put(LOW, LifePersona.TAUNT, Cat.ULTIMATE_CAST, "dialogue.low.taunt.ultimate_cast.1", "dialogue.low.taunt.ultimate_cast.2");
        put(LOW, LifePersona.TAUNT, Cat.RETURN_DROP, "dialogue.low.taunt.return_drop.1", "dialogue.low.taunt.return_drop.2");
        put(LOW, LifePersona.TAUNT, Cat.RETURN_LOST, "dialogue.low.taunt.return_lost.1", "dialogue.low.taunt.return_lost.2");
        put(LOW, LifePersona.TAUNT, Cat.RETURN_STOLEN, "dialogue.low.taunt.return_stolen.1", "dialogue.low.taunt.return_stolen.2");
        put(HIGH, LifePersona.TAUNT, Cat.AWAKEN, "dialogue.high.taunt.awaken.1", "dialogue.high.taunt.awaken.2");
        put(HIGH, LifePersona.TAUNT, Cat.KILL, "dialogue.high.taunt.kill.1", "dialogue.high.taunt.kill.2", "dialogue.high.taunt.kill.3");
        put(HIGH, LifePersona.TAUNT, Cat.COMBAT, "dialogue.high.taunt.combat.1", "dialogue.high.taunt.combat.2", "dialogue.high.taunt.combat.3");
        put(HIGH, LifePersona.TAUNT, Cat.IDLE, "dialogue.high.taunt.idle.1", "dialogue.high.taunt.idle.2", "dialogue.high.taunt.idle.3");
        put(HIGH, LifePersona.TAUNT, Cat.PERIODIC, "dialogue.high.taunt.periodic.1", "dialogue.high.taunt.periodic.2", "dialogue.high.taunt.periodic.3");
        put(HIGH, LifePersona.TAUNT, Cat.FRIENDLY, "dialogue.high.taunt.friendly.1", "dialogue.high.taunt.friendly.2", "dialogue.high.taunt.friendly.3");
        put(HIGH, LifePersona.TAUNT, Cat.MILESTONE, "dialogue.high.taunt.milestone.1", "dialogue.high.taunt.milestone.2");
        put(HIGH, LifePersona.TAUNT, Cat.STRONG_FOE, "dialogue.high.taunt.strong_foe.1", "dialogue.high.taunt.strong_foe.2");
        put(HIGH, LifePersona.TAUNT, Cat.LONG_IDLE, "dialogue.high.taunt.long_idle.1", "dialogue.high.taunt.long_idle.2", "dialogue.high.taunt.long_idle.3");
        put(HIGH, LifePersona.TAUNT, Cat.NOT_OWNER, "dialogue.high.taunt.not_owner.1", "dialogue.high.taunt.not_owner.2", "dialogue.high.taunt.not_owner.3");
        put(HIGH, LifePersona.TAUNT, Cat.SAVE, "dialogue.high.taunt.save.1", "dialogue.high.taunt.save.2");
        put(HIGH, LifePersona.TAUNT, Cat.SAVE_SACRIFICE, "dialogue.high.taunt.save_sacrifice.1", "dialogue.high.taunt.save_sacrifice.2");
        put(HIGH, LifePersona.TAUNT, Cat.FRENZY_START, "dialogue.high.taunt.frenzy_start.1", "dialogue.high.taunt.frenzy_start.2");
        put(HIGH, LifePersona.TAUNT, Cat.FRENZY_KILL, "dialogue.high.taunt.frenzy_kill.1", "dialogue.high.taunt.frenzy_kill.2");
        put(HIGH, LifePersona.TAUNT, Cat.FRENZY_END, "dialogue.high.taunt.frenzy_end.1", "dialogue.high.taunt.frenzy_end.2");
        put(HIGH, LifePersona.TAUNT, Cat.SLEEP, "dialogue.high.taunt.sleep.1", "dialogue.high.taunt.sleep.2");
        put(HIGH, LifePersona.TAUNT, Cat.FISH, "dialogue.high.taunt.fish.1", "dialogue.high.taunt.fish.2");
        put(HIGH, LifePersona.TAUNT, Cat.ANVIL, "dialogue.high.taunt.anvil.1", "dialogue.high.taunt.anvil.2");
        put(HIGH, LifePersona.TAUNT, Cat.BROKEN, "dialogue.high.taunt.broken.1", "dialogue.high.taunt.broken.2");
        put(HIGH, LifePersona.TAUNT, Cat.RESTORED, "dialogue.high.taunt.restored.1", "dialogue.high.taunt.restored.2");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_NETHER, "dialogue.high.taunt.first_nether.1", "dialogue.high.taunt.first_nether.2");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_END, "dialogue.high.taunt.first_end.1", "dialogue.high.taunt.first_end.2");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_WITHER, "dialogue.high.taunt.first_wither.1");
        put(HIGH, LifePersona.TAUNT, Cat.FIRST_DRAGON, "dialogue.high.taunt.first_dragon.1");
        put(HIGH, LifePersona.TAUNT, Cat.EVOLVE, "dialogue.high.taunt.evolve.1", "dialogue.high.taunt.evolve.2");
        put(HIGH, LifePersona.TAUNT, Cat.ULTIMATE, "dialogue.high.taunt.ultimate.1", "dialogue.high.taunt.ultimate.2");
        put(HIGH, LifePersona.TAUNT, Cat.HUMANITY_RESTORE, "dialogue.high.taunt.humanity_restore.1", "dialogue.high.taunt.humanity_restore.2");
        put(HIGH, LifePersona.TAUNT, Cat.YANDERE_YIELD, "dialogue.high.taunt.yandere_yield.1", "dialogue.high.taunt.yandere_yield.2");
        put(HIGH, LifePersona.TAUNT, Cat.EVOLVE_HINT, "dialogue.high.taunt.evolve_hint.1", "dialogue.high.taunt.evolve_hint.2");
        put(HIGH, LifePersona.TAUNT, Cat.ULTIMATE_CAST, "dialogue.high.taunt.ultimate_cast.1", "dialogue.high.taunt.ultimate_cast.2");
        put(HIGH, LifePersona.TAUNT, Cat.RETURN_DROP, "dialogue.high.taunt.return_drop.1", "dialogue.high.taunt.return_drop.2");
        put(HIGH, LifePersona.TAUNT, Cat.RETURN_LOST, "dialogue.high.taunt.return_lost.1", "dialogue.high.taunt.return_lost.2");
        put(HIGH, LifePersona.TAUNT, Cat.RETURN_STOLEN, "dialogue.high.taunt.return_stolen.1", "dialogue.high.taunt.return_stolen.2");
        put(LOW, LifePersona.SUNNY, Cat.AWAKEN, "dialogue.low.sunny.awaken.1", "dialogue.low.sunny.awaken.2");
        put(LOW, LifePersona.SUNNY, Cat.KILL, "dialogue.low.sunny.kill.1", "dialogue.low.sunny.kill.2", "dialogue.low.sunny.kill.3");
        put(LOW, LifePersona.SUNNY, Cat.COMBAT, "dialogue.low.sunny.combat.1", "dialogue.low.sunny.combat.2", "dialogue.low.sunny.combat.3");
        put(LOW, LifePersona.SUNNY, Cat.IDLE, "dialogue.low.sunny.idle.1", "dialogue.low.sunny.idle.2", "dialogue.low.sunny.idle.3");
        put(LOW, LifePersona.SUNNY, Cat.PERIODIC, "dialogue.low.sunny.periodic.1", "dialogue.low.sunny.periodic.2", "dialogue.low.sunny.periodic.3");
        put(LOW, LifePersona.SUNNY, Cat.FRIENDLY, "dialogue.low.sunny.friendly.1", "dialogue.low.sunny.friendly.2", "dialogue.low.sunny.friendly.3");
        put(LOW, LifePersona.SUNNY, Cat.MILESTONE, "dialogue.low.sunny.milestone.1", "dialogue.low.sunny.milestone.2");
        put(LOW, LifePersona.SUNNY, Cat.STRONG_FOE, "dialogue.low.sunny.strong_foe.1", "dialogue.low.sunny.strong_foe.2");
        put(LOW, LifePersona.SUNNY, Cat.LONG_IDLE, "dialogue.low.sunny.long_idle.1", "dialogue.low.sunny.long_idle.2", "dialogue.low.sunny.long_idle.3");
        put(LOW, LifePersona.SUNNY, Cat.NOT_OWNER, "dialogue.low.sunny.not_owner.1", "dialogue.low.sunny.not_owner.2", "dialogue.low.sunny.not_owner.3");
        put(LOW, LifePersona.SUNNY, Cat.SAVE, "dialogue.low.sunny.save.1", "dialogue.low.sunny.save.2");
        put(LOW, LifePersona.SUNNY, Cat.SAVE_SACRIFICE, "dialogue.low.sunny.save_sacrifice.1", "dialogue.low.sunny.save_sacrifice.2");
        put(LOW, LifePersona.SUNNY, Cat.FRENZY_START, "dialogue.low.sunny.frenzy_start.1", "dialogue.low.sunny.frenzy_start.2");
        put(LOW, LifePersona.SUNNY, Cat.FRENZY_KILL, "dialogue.low.sunny.frenzy_kill.1", "dialogue.low.sunny.frenzy_kill.2");
        put(LOW, LifePersona.SUNNY, Cat.FRENZY_END, "dialogue.low.sunny.frenzy_end.1", "dialogue.low.sunny.frenzy_end.2");
        put(LOW, LifePersona.SUNNY, Cat.SLEEP, "dialogue.low.sunny.sleep.1", "dialogue.low.sunny.sleep.2");
        put(LOW, LifePersona.SUNNY, Cat.FISH, "dialogue.low.sunny.fish.1", "dialogue.low.sunny.fish.2");
        put(LOW, LifePersona.SUNNY, Cat.ANVIL, "dialogue.low.sunny.anvil.1", "dialogue.low.sunny.anvil.2");
        put(LOW, LifePersona.SUNNY, Cat.BROKEN, "dialogue.low.sunny.broken.1", "dialogue.low.sunny.broken.2");
        put(LOW, LifePersona.SUNNY, Cat.RESTORED, "dialogue.low.sunny.restored.1", "dialogue.low.sunny.restored.2");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_NETHER, "dialogue.low.sunny.first_nether.1");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_END, "dialogue.low.sunny.first_end.1");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_WITHER, "dialogue.low.sunny.first_wither.1");
        put(LOW, LifePersona.SUNNY, Cat.FIRST_DRAGON, "dialogue.low.sunny.first_dragon.1");
        put(LOW, LifePersona.SUNNY, Cat.EVOLVE, "dialogue.low.sunny.evolve.1", "dialogue.low.sunny.evolve.2");
        put(LOW, LifePersona.SUNNY, Cat.ULTIMATE, "dialogue.low.sunny.ultimate.1", "dialogue.low.sunny.ultimate.2");
        put(LOW, LifePersona.SUNNY, Cat.HUMANITY_RESTORE, "dialogue.low.sunny.humanity_restore.1", "dialogue.low.sunny.humanity_restore.2");
        put(LOW, LifePersona.SUNNY, Cat.YANDERE_YIELD, "dialogue.low.sunny.yandere_yield.1", "dialogue.low.sunny.yandere_yield.2");
        put(LOW, LifePersona.SUNNY, Cat.EVOLVE_HINT, "dialogue.low.sunny.evolve_hint.1", "dialogue.low.sunny.evolve_hint.2");
        put(LOW, LifePersona.SUNNY, Cat.ULTIMATE_CAST, "dialogue.low.sunny.ultimate_cast.1", "dialogue.low.sunny.ultimate_cast.2");
        put(LOW, LifePersona.SUNNY, Cat.RETURN_DROP, "dialogue.low.sunny.return_drop.1", "dialogue.low.sunny.return_drop.2");
        put(LOW, LifePersona.SUNNY, Cat.RETURN_LOST, "dialogue.low.sunny.return_lost.1", "dialogue.low.sunny.return_lost.2");
        put(LOW, LifePersona.SUNNY, Cat.RETURN_STOLEN, "dialogue.low.sunny.return_stolen.1", "dialogue.low.sunny.return_stolen.2");
        put(HIGH, LifePersona.SUNNY, Cat.AWAKEN, "dialogue.high.sunny.awaken.1", "dialogue.high.sunny.awaken.2");
        put(HIGH, LifePersona.SUNNY, Cat.KILL, "dialogue.high.sunny.kill.1", "dialogue.high.sunny.kill.2", "dialogue.high.sunny.kill.3");
        put(HIGH, LifePersona.SUNNY, Cat.COMBAT, "dialogue.high.sunny.combat.1", "dialogue.high.sunny.combat.2", "dialogue.high.sunny.combat.3");
        put(HIGH, LifePersona.SUNNY, Cat.IDLE, "dialogue.high.sunny.idle.1", "dialogue.high.sunny.idle.2", "dialogue.high.sunny.idle.3");
        put(HIGH, LifePersona.SUNNY, Cat.PERIODIC, "dialogue.high.sunny.periodic.1", "dialogue.high.sunny.periodic.2", "dialogue.high.sunny.periodic.3");
        put(HIGH, LifePersona.SUNNY, Cat.FRIENDLY, "dialogue.high.sunny.friendly.1", "dialogue.high.sunny.friendly.2", "dialogue.high.sunny.friendly.3");
        put(HIGH, LifePersona.SUNNY, Cat.MILESTONE, "dialogue.high.sunny.milestone.1", "dialogue.high.sunny.milestone.2");
        put(HIGH, LifePersona.SUNNY, Cat.STRONG_FOE, "dialogue.high.sunny.strong_foe.1", "dialogue.high.sunny.strong_foe.2");
        put(HIGH, LifePersona.SUNNY, Cat.LONG_IDLE, "dialogue.high.sunny.long_idle.1", "dialogue.high.sunny.long_idle.2", "dialogue.high.sunny.long_idle.3");
        put(HIGH, LifePersona.SUNNY, Cat.NOT_OWNER, "dialogue.high.sunny.not_owner.1", "dialogue.high.sunny.not_owner.2", "dialogue.high.sunny.not_owner.3");
        put(HIGH, LifePersona.SUNNY, Cat.SAVE, "dialogue.high.sunny.save.1", "dialogue.high.sunny.save.2");
        put(HIGH, LifePersona.SUNNY, Cat.SAVE_SACRIFICE, "dialogue.high.sunny.save_sacrifice.1", "dialogue.high.sunny.save_sacrifice.2");
        put(HIGH, LifePersona.SUNNY, Cat.FRENZY_START, "dialogue.high.sunny.frenzy_start.1", "dialogue.high.sunny.frenzy_start.2");
        put(HIGH, LifePersona.SUNNY, Cat.FRENZY_KILL, "dialogue.high.sunny.frenzy_kill.1", "dialogue.high.sunny.frenzy_kill.2");
        put(HIGH, LifePersona.SUNNY, Cat.FRENZY_END, "dialogue.high.sunny.frenzy_end.1", "dialogue.high.sunny.frenzy_end.2");
        put(HIGH, LifePersona.SUNNY, Cat.SLEEP, "dialogue.high.sunny.sleep.1", "dialogue.high.sunny.sleep.2");
        put(HIGH, LifePersona.SUNNY, Cat.FISH, "dialogue.high.sunny.fish.1", "dialogue.high.sunny.fish.2");
        put(HIGH, LifePersona.SUNNY, Cat.ANVIL, "dialogue.high.sunny.anvil.1", "dialogue.high.sunny.anvil.2");
        put(HIGH, LifePersona.SUNNY, Cat.BROKEN, "dialogue.high.sunny.broken.1", "dialogue.high.sunny.broken.2");
        put(HIGH, LifePersona.SUNNY, Cat.RESTORED, "dialogue.high.sunny.restored.1", "dialogue.high.sunny.restored.2");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_NETHER, "dialogue.high.sunny.first_nether.1");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_END, "dialogue.high.sunny.first_end.1");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_WITHER, "dialogue.high.sunny.first_wither.1");
        put(HIGH, LifePersona.SUNNY, Cat.FIRST_DRAGON, "dialogue.high.sunny.first_dragon.1");
        put(HIGH, LifePersona.SUNNY, Cat.EVOLVE, "dialogue.high.sunny.evolve.1", "dialogue.high.sunny.evolve.2");
        put(HIGH, LifePersona.SUNNY, Cat.ULTIMATE, "dialogue.high.sunny.ultimate.1", "dialogue.high.sunny.ultimate.2");
        put(HIGH, LifePersona.SUNNY, Cat.HUMANITY_RESTORE, "dialogue.high.sunny.humanity_restore.1", "dialogue.high.sunny.humanity_restore.2");
        put(HIGH, LifePersona.SUNNY, Cat.YANDERE_YIELD, "dialogue.high.sunny.yandere_yield.1", "dialogue.high.sunny.yandere_yield.2");
        put(HIGH, LifePersona.SUNNY, Cat.EVOLVE_HINT, "dialogue.high.sunny.evolve_hint.1", "dialogue.high.sunny.evolve_hint.2");
        put(HIGH, LifePersona.SUNNY, Cat.ULTIMATE_CAST, "dialogue.high.sunny.ultimate_cast.1", "dialogue.high.sunny.ultimate_cast.2");
        put(HIGH, LifePersona.SUNNY, Cat.RETURN_DROP, "dialogue.high.sunny.return_drop.1", "dialogue.high.sunny.return_drop.2");
        put(HIGH, LifePersona.SUNNY, Cat.RETURN_LOST, "dialogue.high.sunny.return_lost.1", "dialogue.high.sunny.return_lost.2");
        put(HIGH, LifePersona.SUNNY, Cat.RETURN_STOLEN, "dialogue.high.sunny.return_stolen.1", "dialogue.high.sunny.return_stolen.2");
        put(LOW, LifePersona.COLD, Cat.AWAKEN, "dialogue.low.cold.awaken.1", "dialogue.low.cold.awaken.2");
        put(LOW, LifePersona.COLD, Cat.KILL, "dialogue.low.cold.kill.1", "dialogue.low.cold.kill.2", "dialogue.low.cold.kill.3");
        put(LOW, LifePersona.COLD, Cat.COMBAT, "dialogue.low.cold.combat.1", "dialogue.low.cold.combat.2", "dialogue.low.cold.combat.3");
        put(LOW, LifePersona.COLD, Cat.IDLE, "dialogue.low.cold.idle.1", "dialogue.low.cold.idle.2", "dialogue.low.cold.idle.3");
        put(LOW, LifePersona.COLD, Cat.PERIODIC, "dialogue.low.cold.periodic.1", "dialogue.low.cold.periodic.2", "dialogue.low.cold.periodic.3");
        put(LOW, LifePersona.COLD, Cat.FRIENDLY, "dialogue.low.cold.friendly.1", "dialogue.low.cold.friendly.2", "dialogue.low.cold.friendly.3");
        put(LOW, LifePersona.COLD, Cat.MILESTONE, "dialogue.low.cold.milestone.1", "dialogue.low.cold.milestone.2");
        put(LOW, LifePersona.COLD, Cat.STRONG_FOE, "dialogue.low.cold.strong_foe.1", "dialogue.low.cold.strong_foe.2");
        put(LOW, LifePersona.COLD, Cat.LONG_IDLE, "dialogue.low.cold.long_idle.1", "dialogue.low.cold.long_idle.2", "dialogue.low.cold.long_idle.3");
        put(LOW, LifePersona.COLD, Cat.NOT_OWNER, "dialogue.low.cold.not_owner.1", "dialogue.low.cold.not_owner.2", "dialogue.low.cold.not_owner.3");
        put(LOW, LifePersona.COLD, Cat.SAVE, "dialogue.low.cold.save.1", "dialogue.low.cold.save.2");
        put(LOW, LifePersona.COLD, Cat.SAVE_SACRIFICE, "dialogue.low.cold.save_sacrifice.1", "dialogue.low.cold.save_sacrifice.2");
        put(LOW, LifePersona.COLD, Cat.FRENZY_START, "dialogue.low.cold.frenzy_start.1", "dialogue.low.cold.frenzy_start.2");
        put(LOW, LifePersona.COLD, Cat.FRENZY_KILL, "dialogue.low.cold.frenzy_kill.1", "dialogue.low.cold.frenzy_kill.2");
        put(LOW, LifePersona.COLD, Cat.FRENZY_END, "dialogue.low.cold.frenzy_end.1", "dialogue.low.cold.frenzy_end.2");
        put(LOW, LifePersona.COLD, Cat.SLEEP, "dialogue.low.cold.sleep.1", "dialogue.low.cold.sleep.2");
        put(LOW, LifePersona.COLD, Cat.FISH, "dialogue.low.cold.fish.1", "dialogue.low.cold.fish.2");
        put(LOW, LifePersona.COLD, Cat.ANVIL, "dialogue.low.cold.anvil.1", "dialogue.low.cold.anvil.2");
        put(LOW, LifePersona.COLD, Cat.BROKEN, "dialogue.low.cold.broken.1", "dialogue.low.cold.broken.2");
        put(LOW, LifePersona.COLD, Cat.RESTORED, "dialogue.low.cold.restored.1", "dialogue.low.cold.restored.2");
        put(LOW, LifePersona.COLD, Cat.FIRST_NETHER, "dialogue.low.cold.first_nether.1");
        put(LOW, LifePersona.COLD, Cat.FIRST_END, "dialogue.low.cold.first_end.1");
        put(LOW, LifePersona.COLD, Cat.FIRST_WITHER, "dialogue.low.cold.first_wither.1");
        put(LOW, LifePersona.COLD, Cat.FIRST_DRAGON, "dialogue.low.cold.first_dragon.1");
        put(LOW, LifePersona.COLD, Cat.EVOLVE, "dialogue.low.cold.evolve.1", "dialogue.low.cold.evolve.2");
        put(LOW, LifePersona.COLD, Cat.ULTIMATE, "dialogue.low.cold.ultimate.1", "dialogue.low.cold.ultimate.2");
        put(LOW, LifePersona.COLD, Cat.HUMANITY_RESTORE, "dialogue.low.cold.humanity_restore.1", "dialogue.low.cold.humanity_restore.2");
        put(LOW, LifePersona.COLD, Cat.YANDERE_YIELD, "dialogue.low.cold.yandere_yield.1", "dialogue.low.cold.yandere_yield.2");
        put(LOW, LifePersona.COLD, Cat.EVOLVE_HINT, "dialogue.low.cold.evolve_hint.1", "dialogue.low.cold.evolve_hint.2");
        put(LOW, LifePersona.COLD, Cat.ULTIMATE_CAST, "dialogue.low.cold.ultimate_cast.1", "dialogue.low.cold.ultimate_cast.2");
        put(LOW, LifePersona.COLD, Cat.RETURN_DROP, "dialogue.low.cold.return_drop.1", "dialogue.low.cold.return_drop.2");
        put(LOW, LifePersona.COLD, Cat.RETURN_LOST, "dialogue.low.cold.return_lost.1", "dialogue.low.cold.return_lost.2");
        put(LOW, LifePersona.COLD, Cat.RETURN_STOLEN, "dialogue.low.cold.return_stolen.1", "dialogue.low.cold.return_stolen.2");
        put(HIGH, LifePersona.COLD, Cat.AWAKEN, "dialogue.high.cold.awaken.1", "dialogue.high.cold.awaken.2");
        put(HIGH, LifePersona.COLD, Cat.KILL, "dialogue.high.cold.kill.1", "dialogue.high.cold.kill.2", "dialogue.high.cold.kill.3");
        put(HIGH, LifePersona.COLD, Cat.COMBAT, "dialogue.high.cold.combat.1", "dialogue.high.cold.combat.2", "dialogue.high.cold.combat.3");
        put(HIGH, LifePersona.COLD, Cat.IDLE, "dialogue.high.cold.idle.1", "dialogue.high.cold.idle.2", "dialogue.high.cold.idle.3");
        put(HIGH, LifePersona.COLD, Cat.PERIODIC, "dialogue.high.cold.periodic.1", "dialogue.high.cold.periodic.2", "dialogue.high.cold.periodic.3");
        put(HIGH, LifePersona.COLD, Cat.FRIENDLY, "dialogue.high.cold.friendly.1", "dialogue.high.cold.friendly.2", "dialogue.high.cold.friendly.3");
        put(HIGH, LifePersona.COLD, Cat.MILESTONE, "dialogue.high.cold.milestone.1", "dialogue.high.cold.milestone.2");
        put(HIGH, LifePersona.COLD, Cat.STRONG_FOE, "dialogue.high.cold.strong_foe.1", "dialogue.high.cold.strong_foe.2");
        put(HIGH, LifePersona.COLD, Cat.LONG_IDLE, "dialogue.high.cold.long_idle.1", "dialogue.high.cold.long_idle.2", "dialogue.high.cold.long_idle.3");
        put(HIGH, LifePersona.COLD, Cat.NOT_OWNER, "dialogue.high.cold.not_owner.1", "dialogue.high.cold.not_owner.2", "dialogue.high.cold.not_owner.3");
        put(HIGH, LifePersona.COLD, Cat.SAVE, "dialogue.high.cold.save.1", "dialogue.high.cold.save.2");
        put(HIGH, LifePersona.COLD, Cat.SAVE_SACRIFICE, "dialogue.high.cold.save_sacrifice.1", "dialogue.high.cold.save_sacrifice.2");
        put(HIGH, LifePersona.COLD, Cat.FRENZY_START, "dialogue.high.cold.frenzy_start.1", "dialogue.high.cold.frenzy_start.2");
        put(HIGH, LifePersona.COLD, Cat.FRENZY_KILL, "dialogue.high.cold.frenzy_kill.1", "dialogue.high.cold.frenzy_kill.2");
        put(HIGH, LifePersona.COLD, Cat.FRENZY_END, "dialogue.high.cold.frenzy_end.1", "dialogue.high.cold.frenzy_end.2");
        put(HIGH, LifePersona.COLD, Cat.SLEEP, "dialogue.high.cold.sleep.1", "dialogue.high.cold.sleep.2");
        put(HIGH, LifePersona.COLD, Cat.FISH, "dialogue.high.cold.fish.1", "dialogue.high.cold.fish.2");
        put(HIGH, LifePersona.COLD, Cat.ANVIL, "dialogue.high.cold.anvil.1", "dialogue.high.cold.anvil.2");
        put(HIGH, LifePersona.COLD, Cat.BROKEN, "dialogue.high.cold.broken.1", "dialogue.high.cold.broken.2");
        put(HIGH, LifePersona.COLD, Cat.RESTORED, "dialogue.high.cold.restored.1", "dialogue.high.cold.restored.2");
        put(HIGH, LifePersona.COLD, Cat.FIRST_NETHER, "dialogue.high.cold.first_nether.1");
        put(HIGH, LifePersona.COLD, Cat.FIRST_END, "dialogue.high.cold.first_end.1");
        put(HIGH, LifePersona.COLD, Cat.FIRST_WITHER, "dialogue.high.cold.first_wither.1");
        put(HIGH, LifePersona.COLD, Cat.FIRST_DRAGON, "dialogue.high.cold.first_dragon.1");
        put(HIGH, LifePersona.COLD, Cat.EVOLVE, "dialogue.high.cold.evolve.1", "dialogue.high.cold.evolve.2");
        put(HIGH, LifePersona.COLD, Cat.ULTIMATE, "dialogue.high.cold.ultimate.1", "dialogue.high.cold.ultimate.2");
        put(HIGH, LifePersona.COLD, Cat.HUMANITY_RESTORE, "dialogue.high.cold.humanity_restore.1", "dialogue.high.cold.humanity_restore.2");
        put(HIGH, LifePersona.COLD, Cat.YANDERE_YIELD, "dialogue.high.cold.yandere_yield.1", "dialogue.high.cold.yandere_yield.2");
        put(HIGH, LifePersona.COLD, Cat.EVOLVE_HINT, "dialogue.high.cold.evolve_hint.1", "dialogue.high.cold.evolve_hint.2");
        put(HIGH, LifePersona.COLD, Cat.ULTIMATE_CAST, "dialogue.high.cold.ultimate_cast.1", "dialogue.high.cold.ultimate_cast.2");
        put(HIGH, LifePersona.COLD, Cat.RETURN_DROP, "dialogue.high.cold.return_drop.1", "dialogue.high.cold.return_drop.2");
        put(HIGH, LifePersona.COLD, Cat.RETURN_LOST, "dialogue.high.cold.return_lost.1", "dialogue.high.cold.return_lost.2");
        put(HIGH, LifePersona.COLD, Cat.RETURN_STOLEN, "dialogue.high.cold.return_stolen.1", "dialogue.high.cold.return_stolen.2");
        put(LOW, LifePersona.YANDERE, Cat.AWAKEN, "dialogue.low.yandere.awaken.1", "dialogue.low.yandere.awaken.2");
        put(LOW, LifePersona.YANDERE, Cat.KILL, "dialogue.low.yandere.kill.1", "dialogue.low.yandere.kill.2", "dialogue.low.yandere.kill.3");
        put(LOW, LifePersona.YANDERE, Cat.COMBAT, "dialogue.low.yandere.combat.1", "dialogue.low.yandere.combat.2", "dialogue.low.yandere.combat.3");
        put(LOW, LifePersona.YANDERE, Cat.IDLE, "dialogue.low.yandere.idle.1", "dialogue.low.yandere.idle.2", "dialogue.low.yandere.idle.3");
        put(LOW, LifePersona.YANDERE, Cat.PERIODIC, "dialogue.low.yandere.periodic.1", "dialogue.low.yandere.periodic.2", "dialogue.low.yandere.periodic.3");
        put(LOW, LifePersona.YANDERE, Cat.FRIENDLY, "dialogue.low.yandere.friendly.1", "dialogue.low.yandere.friendly.2", "dialogue.low.yandere.friendly.3");
        put(LOW, LifePersona.YANDERE, Cat.MILESTONE, "dialogue.low.yandere.milestone.1", "dialogue.low.yandere.milestone.2");
        put(LOW, LifePersona.YANDERE, Cat.STRONG_FOE, "dialogue.low.yandere.strong_foe.1", "dialogue.low.yandere.strong_foe.2");
        put(LOW, LifePersona.YANDERE, Cat.LONG_IDLE, "dialogue.low.yandere.long_idle.1", "dialogue.low.yandere.long_idle.2", "dialogue.low.yandere.long_idle.3");
        put(LOW, LifePersona.YANDERE, Cat.NOT_OWNER, "dialogue.low.yandere.not_owner.1", "dialogue.low.yandere.not_owner.2", "dialogue.low.yandere.not_owner.3");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_DETECT, "dialogue.low.yandere.yandere_detect.1", "dialogue.low.yandere.yandere_detect.2", "dialogue.low.yandere.yandere_detect.3");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_BLOCK, "dialogue.low.yandere.yandere_block.1", "dialogue.low.yandere.yandere_block.2", "dialogue.low.yandere.yandere_block.3");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_DESTROY, "dialogue.low.yandere.yandere_destroy.1", "dialogue.low.yandere.yandere_destroy.2", "dialogue.low.yandere.yandere_destroy.3");
        put(LOW, LifePersona.YANDERE, Cat.SAVE, "dialogue.low.yandere.save.1", "dialogue.low.yandere.save.2");
        put(LOW, LifePersona.YANDERE, Cat.SAVE_SACRIFICE, "dialogue.low.yandere.save_sacrifice.1", "dialogue.low.yandere.save_sacrifice.2");
        put(LOW, LifePersona.YANDERE, Cat.FRENZY_START, "dialogue.low.yandere.frenzy_start.1", "dialogue.low.yandere.frenzy_start.2");
        put(LOW, LifePersona.YANDERE, Cat.FRENZY_KILL, "dialogue.low.yandere.frenzy_kill.1", "dialogue.low.yandere.frenzy_kill.2");
        put(LOW, LifePersona.YANDERE, Cat.FRENZY_END, "dialogue.low.yandere.frenzy_end.1", "dialogue.low.yandere.frenzy_end.2");
        put(LOW, LifePersona.YANDERE, Cat.SLEEP, "dialogue.low.yandere.sleep.1", "dialogue.low.yandere.sleep.2");
        put(LOW, LifePersona.YANDERE, Cat.FISH, "dialogue.low.yandere.fish.1", "dialogue.low.yandere.fish.2");
        put(LOW, LifePersona.YANDERE, Cat.ANVIL, "dialogue.low.yandere.anvil.1", "dialogue.low.yandere.anvil.2");
        put(LOW, LifePersona.YANDERE, Cat.BROKEN, "dialogue.low.yandere.broken.1", "dialogue.low.yandere.broken.2");
        put(LOW, LifePersona.YANDERE, Cat.RESTORED, "dialogue.low.yandere.restored.1", "dialogue.low.yandere.restored.2");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_NETHER, "dialogue.low.yandere.first_nether.1");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_END, "dialogue.low.yandere.first_end.1");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_WITHER, "dialogue.low.yandere.first_wither.1");
        put(LOW, LifePersona.YANDERE, Cat.FIRST_DRAGON, "dialogue.low.yandere.first_dragon.1");
        put(LOW, LifePersona.YANDERE, Cat.EVOLVE, "dialogue.low.yandere.evolve.1", "dialogue.low.yandere.evolve.2");
        put(LOW, LifePersona.YANDERE, Cat.ULTIMATE, "dialogue.low.yandere.ultimate.1", "dialogue.low.yandere.ultimate.2");
        put(LOW, LifePersona.YANDERE, Cat.HUMANITY_RESTORE, "dialogue.low.yandere.humanity_restore.1", "dialogue.low.yandere.humanity_restore.2");
        put(LOW, LifePersona.YANDERE, Cat.YANDERE_YIELD, "dialogue.low.yandere.yandere_yield.1", "dialogue.low.yandere.yandere_yield.2", "dialogue.low.yandere.yandere_yield.3");
        put(LOW, LifePersona.YANDERE, Cat.EVOLVE_HINT, "dialogue.low.yandere.evolve_hint.1", "dialogue.low.yandere.evolve_hint.2");
        put(LOW, LifePersona.YANDERE, Cat.ULTIMATE_CAST, "dialogue.low.yandere.ultimate_cast.1", "dialogue.low.yandere.ultimate_cast.2");
        put(LOW, LifePersona.YANDERE, Cat.RETURN_DROP, "dialogue.low.yandere.return_drop.1", "dialogue.low.yandere.return_drop.2");
        put(LOW, LifePersona.YANDERE, Cat.RETURN_LOST, "dialogue.low.yandere.return_lost.1", "dialogue.low.yandere.return_lost.2");
        put(LOW, LifePersona.YANDERE, Cat.RETURN_STOLEN, "dialogue.low.yandere.return_stolen.1", "dialogue.low.yandere.return_stolen.2");
        put(LOW, LifePersona.TAUNT, Cat.PLAYER_DEATH, "dialogue.low.taunt.player_death.1", "dialogue.low.taunt.player_death.2");
        put(LOW, LifePersona.SUNNY, Cat.PLAYER_DEATH, "dialogue.low.sunny.player_death.1", "dialogue.low.sunny.player_death.2");
        put(LOW, LifePersona.COLD, Cat.PLAYER_DEATH, "dialogue.low.cold.player_death.1", "dialogue.low.cold.player_death.2");
        put(LOW, LifePersona.YANDERE, Cat.PLAYER_DEATH, "dialogue.low.yandere.player_death.1", "dialogue.low.yandere.player_death.2");
        put(HIGH, LifePersona.YANDERE, Cat.AWAKEN, "dialogue.high.yandere.awaken.1", "dialogue.high.yandere.awaken.2");
        put(HIGH, LifePersona.YANDERE, Cat.KILL, "dialogue.high.yandere.kill.1", "dialogue.high.yandere.kill.2", "dialogue.high.yandere.kill.3");
        put(HIGH, LifePersona.YANDERE, Cat.COMBAT, "dialogue.high.yandere.combat.1", "dialogue.high.yandere.combat.2", "dialogue.high.yandere.combat.3");
        put(HIGH, LifePersona.YANDERE, Cat.IDLE, "dialogue.high.yandere.idle.1", "dialogue.high.yandere.idle.2", "dialogue.high.yandere.idle.3");
        put(HIGH, LifePersona.YANDERE, Cat.PERIODIC, "dialogue.high.yandere.periodic.1", "dialogue.high.yandere.periodic.2", "dialogue.high.yandere.periodic.3");
        put(HIGH, LifePersona.YANDERE, Cat.FRIENDLY, "dialogue.high.yandere.friendly.1", "dialogue.high.yandere.friendly.2", "dialogue.high.yandere.friendly.3");
        put(HIGH, LifePersona.YANDERE, Cat.MILESTONE, "dialogue.high.yandere.milestone.1", "dialogue.high.yandere.milestone.2");
        put(HIGH, LifePersona.YANDERE, Cat.STRONG_FOE, "dialogue.high.yandere.strong_foe.1", "dialogue.high.yandere.strong_foe.2");
        put(HIGH, LifePersona.YANDERE, Cat.LONG_IDLE, "dialogue.high.yandere.long_idle.1", "dialogue.high.yandere.long_idle.2", "dialogue.high.yandere.long_idle.3");
        put(HIGH, LifePersona.YANDERE, Cat.NOT_OWNER, "dialogue.high.yandere.not_owner.1", "dialogue.high.yandere.not_owner.2", "dialogue.high.yandere.not_owner.3");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_DETECT, "dialogue.high.yandere.yandere_detect.1", "dialogue.high.yandere.yandere_detect.2", "dialogue.high.yandere.yandere_detect.3");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_BLOCK, "dialogue.high.yandere.yandere_block.1", "dialogue.high.yandere.yandere_block.2", "dialogue.high.yandere.yandere_block.3");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_DESTROY, "dialogue.high.yandere.yandere_destroy.1", "dialogue.high.yandere.yandere_destroy.2", "dialogue.high.yandere.yandere_destroy.3");
        put(HIGH, LifePersona.YANDERE, Cat.SAVE, "dialogue.high.yandere.save.1", "dialogue.high.yandere.save.2");
        put(HIGH, LifePersona.YANDERE, Cat.SAVE_SACRIFICE, "dialogue.high.yandere.save_sacrifice.1", "dialogue.high.yandere.save_sacrifice.2");
        put(HIGH, LifePersona.YANDERE, Cat.FRENZY_START, "dialogue.high.yandere.frenzy_start.1", "dialogue.high.yandere.frenzy_start.2");
        put(HIGH, LifePersona.YANDERE, Cat.FRENZY_KILL, "dialogue.high.yandere.frenzy_kill.1", "dialogue.high.yandere.frenzy_kill.2");
        put(HIGH, LifePersona.YANDERE, Cat.FRENZY_END, "dialogue.high.yandere.frenzy_end.1", "dialogue.high.yandere.frenzy_end.2");
        put(HIGH, LifePersona.YANDERE, Cat.SLEEP, "dialogue.high.yandere.sleep.1", "dialogue.high.yandere.sleep.2");
        put(HIGH, LifePersona.YANDERE, Cat.FISH, "dialogue.high.yandere.fish.1", "dialogue.high.yandere.fish.2");
        put(LOW, LifePersona.TAUNT, Cat.TRANSFER, "dialogue.low.taunt.transfer.1", "dialogue.low.taunt.transfer.2");
        put(HIGH, LifePersona.TAUNT, Cat.TRANSFER, "dialogue.high.taunt.transfer.1", "dialogue.high.taunt.transfer.2");
        put(LOW, LifePersona.SUNNY, Cat.TRANSFER, "dialogue.low.sunny.transfer.1", "dialogue.low.sunny.transfer.2");
        put(HIGH, LifePersona.SUNNY, Cat.TRANSFER, "dialogue.high.sunny.transfer.1", "dialogue.high.sunny.transfer.2");
        put(LOW, LifePersona.COLD, Cat.TRANSFER, "dialogue.low.cold.transfer.1", "dialogue.low.cold.transfer.2");
        put(HIGH, LifePersona.COLD, Cat.TRANSFER, "dialogue.high.cold.transfer.1", "dialogue.high.cold.transfer.2");
        put(LOW, LifePersona.YANDERE, Cat.TRANSFER, "dialogue.low.yandere.transfer.1", "dialogue.low.yandere.transfer.2");
        put(HIGH, LifePersona.YANDERE, Cat.TRANSFER, "dialogue.high.yandere.transfer.1", "dialogue.high.yandere.transfer.2");
        put(HIGH, LifePersona.YANDERE, Cat.ANVIL, "dialogue.high.yandere.anvil.1", "dialogue.high.yandere.anvil.2");
        put(HIGH, LifePersona.YANDERE, Cat.BROKEN, "dialogue.high.yandere.broken.1", "dialogue.high.yandere.broken.2");
        put(HIGH, LifePersona.YANDERE, Cat.RESTORED, "dialogue.high.yandere.restored.1", "dialogue.high.yandere.restored.2");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_NETHER, "dialogue.high.yandere.first_nether.1");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_END, "dialogue.high.yandere.first_end.1");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_WITHER, "dialogue.high.yandere.first_wither.1");
        put(HIGH, LifePersona.YANDERE, Cat.FIRST_DRAGON, "dialogue.high.yandere.first_dragon.1");
        put(HIGH, LifePersona.YANDERE, Cat.EVOLVE, "dialogue.high.yandere.evolve.1", "dialogue.high.yandere.evolve.2");
        put(HIGH, LifePersona.YANDERE, Cat.ULTIMATE, "dialogue.high.yandere.ultimate.1", "dialogue.high.yandere.ultimate.2");
        put(HIGH, LifePersona.YANDERE, Cat.HUMANITY_RESTORE, "dialogue.high.yandere.humanity_restore.1", "dialogue.high.yandere.humanity_restore.2");
        put(HIGH, LifePersona.YANDERE, Cat.YANDERE_YIELD, "dialogue.high.yandere.yandere_yield.1", "dialogue.high.yandere.yandere_yield.2", "dialogue.high.yandere.yandere_yield.3");
        put(HIGH, LifePersona.YANDERE, Cat.EVOLVE_HINT, "dialogue.high.yandere.evolve_hint.1", "dialogue.high.yandere.evolve_hint.2");
        put(HIGH, LifePersona.YANDERE, Cat.ULTIMATE_CAST, "dialogue.high.yandere.ultimate_cast.1", "dialogue.high.yandere.ultimate_cast.2");
        put(HIGH, LifePersona.YANDERE, Cat.RETURN_DROP, "dialogue.high.yandere.return_drop.1", "dialogue.high.yandere.return_drop.2");
        put(HIGH, LifePersona.YANDERE, Cat.RETURN_LOST, "dialogue.high.yandere.return_lost.1", "dialogue.high.yandere.return_lost.2");
        put(HIGH, LifePersona.YANDERE, Cat.RETURN_STOLEN, "dialogue.high.yandere.return_stolen.1", "dialogue.high.yandere.return_stolen.2");
        put(HIGH, LifePersona.TAUNT, Cat.PLAYER_DEATH, "dialogue.high.taunt.player_death.1", "dialogue.high.taunt.player_death.2");
        put(HIGH, LifePersona.SUNNY, Cat.PLAYER_DEATH, "dialogue.high.sunny.player_death.1", "dialogue.high.sunny.player_death.2");
        put(HIGH, LifePersona.COLD, Cat.PLAYER_DEATH, "dialogue.high.cold.player_death.1", "dialogue.high.cold.player_death.2");
        put(HIGH, LifePersona.YANDERE, Cat.PLAYER_DEATH, "dialogue.high.yandere.player_death.1", "dialogue.high.yandere.player_death.2");

        TIP_KILLS_LOW.put(LifePersona.TAUNT, "tip.kills.low.taunt");
        TIP_NEXT_LOW.put(LifePersona.TAUNT, "tip.next.low.taunt");
        TIP_MAX_LOW.put(LifePersona.TAUNT, "tip.max.low.taunt");
        TIP_KILLS_HIGH.put(LifePersona.TAUNT, "tip.kills.high.taunt");
        TIP_NEXT_HIGH.put(LifePersona.TAUNT, "tip.next.high.taunt");
        TIP_MAX_HIGH.put(LifePersona.TAUNT, "tip.max.high.taunt");
        TIP_KILLS_LOW.put(LifePersona.SUNNY, "tip.kills.low.sunny");
        TIP_NEXT_LOW.put(LifePersona.SUNNY, "tip.next.low.sunny");
        TIP_MAX_LOW.put(LifePersona.SUNNY, "tip.max.low.sunny");
        TIP_KILLS_HIGH.put(LifePersona.SUNNY, "tip.kills.high.sunny");
        TIP_NEXT_HIGH.put(LifePersona.SUNNY, "tip.next.high.sunny");
        TIP_MAX_HIGH.put(LifePersona.SUNNY, "tip.max.high.sunny");
        TIP_KILLS_LOW.put(LifePersona.COLD, "tip.kills.low.cold");
        TIP_NEXT_LOW.put(LifePersona.COLD, "tip.next.low.cold");
        TIP_MAX_LOW.put(LifePersona.COLD, "tip.max.low.cold");
        TIP_KILLS_HIGH.put(LifePersona.COLD, "tip.kills.high.cold");
        TIP_NEXT_HIGH.put(LifePersona.COLD, "tip.next.high.cold");
        TIP_MAX_HIGH.put(LifePersona.COLD, "tip.max.high.cold");
        TIP_KILLS_LOW.put(LifePersona.YANDERE, "tip.kills.low.yandere");
        TIP_NEXT_LOW.put(LifePersona.YANDERE, "tip.next.low.yandere");
        TIP_MAX_LOW.put(LifePersona.YANDERE, "tip.max.low.yandere");
        TIP_KILLS_HIGH.put(LifePersona.YANDERE, "tip.kills.high.yandere");
        TIP_NEXT_HIGH.put(LifePersona.YANDERE, "tip.next.high.yandere");
        TIP_MAX_HIGH.put(LifePersona.YANDERE, "tip.max.high.yandere");
    }

    private LifeDialogues() {
    }

    private static void put(Map<LifePersona, Map<Cat, String[]>> target, LifePersona persona,
                            Cat cat, String... lines) {
        target.computeIfAbsent(persona, p -> new EnumMap<>(Cat.class)).put(cat, lines);
    }

    /** 按击杀数选层：千杀之前低好感，之后高好感。 */
    public static String pick(LifePersona persona, Cat cat, RandomSource random, int kills) {
        String id = pickId(persona, cat, random, kills);
        return id.isEmpty() ? "" : WsText.get(id);
    }

    /** 只取 id（表里存的是 id，真正文本由 {@link WsText} 按语言解析）。 */
    public static String pickId(LifePersona persona, Cat cat, RandomSource random, int kills) {
        Map<LifePersona, Map<Cat, String[]>> table = kills >= HIGH_FAVOR_KILLS ? HIGH : LOW;
        Map<Cat, String[]> byCat = table.get(persona);
        if (byCat == null) {
            return "";
        }
        String[] lines = byCat.get(cat);
        if (lines == null || lines.length == 0) {
            // 某一层缺这条场景时退回另一层，避免“突然不说话”
            Map<Cat, String[]> fallback = (table == HIGH ? LOW : HIGH).get(persona);
            lines = fallback == null ? null : fallback.get(cat);
        }
        if (lines == null || lines.length == 0) {
            return "";
        }
        return lines[random.nextInt(lines.length)];
    }

    /** 兼容旧调用：默认按低好感取（内部逻辑都改成了四参版本）。 */
    public static String pick(LifePersona persona, Cat cat, RandomSource random) {
        return pick(persona, cat, random, 0);
    }

    /** 这条场景在某一层是否存在（测试与图鉴用）。 */
    public static boolean has(LifePersona persona, Cat cat, int kills) {
        Map<LifePersona, Map<Cat, String[]>> table = kills >= HIGH_FAVOR_KILLS ? HIGH : LOW;
        Map<Cat, String[]> byCat = table.get(persona);
        return byCat != null && byCat.containsKey(cat);
    }

    public static String format(String template, Object... args) {
        if (template == null || template.isEmpty()) {
            return "";
        }
        return args.length == 0 ? template : String.format(Locale.ROOT, template, args);
    }

    public static String tipKills(LifePersona persona, int kills, int weaponKills) {
        String id = weaponKills >= HIGH_FAVOR_KILLS ? TIP_KILLS_HIGH.get(persona) : TIP_KILLS_LOW.get(persona);
        if (id == null) {
            id = weaponKills >= HIGH_FAVOR_KILLS ? TIP_KILLS_LOW.get(persona) : TIP_KILLS_HIGH.get(persona);
        }
        return format(WsText.get(id), kills);
    }

    public static String tipNext(LifePersona persona, long nextKills, String bonusPercent, int weaponKills) {
        String id = weaponKills >= HIGH_FAVOR_KILLS ? TIP_NEXT_HIGH.get(persona) : TIP_NEXT_LOW.get(persona);
        if (id == null) {
            id = weaponKills >= HIGH_FAVOR_KILLS ? TIP_NEXT_LOW.get(persona) : TIP_NEXT_HIGH.get(persona);
        }
        return format(WsText.get(id), nextKills, bonusPercent);
    }

    public static String tipMax(LifePersona persona, String bonusPercent, int weaponKills) {
        String id = weaponKills >= HIGH_FAVOR_KILLS ? TIP_MAX_HIGH.get(persona) : TIP_MAX_LOW.get(persona);
        if (id == null) {
            id = weaponKills >= HIGH_FAVOR_KILLS ? TIP_MAX_LOW.get(persona) : TIP_MAX_HIGH.get(persona);
        }
        return format(WsText.get(id), bonusPercent);
    }

    /** 兼容旧签名（默认低好感层）。 */
    public static String tipKills(LifePersona persona, int kills) {
        return tipKills(persona, kills, 0);
    }

    public static String tipNext(LifePersona persona, long nextKills, String bonusPercent) {
        return tipNext(persona, nextKills, bonusPercent, 0);
    }

    public static String tipMax(LifePersona persona, String bonusPercent) {
        return tipMax(persona, bonusPercent, 0);
    }
}
