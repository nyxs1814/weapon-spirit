package com.mcstudio.weaponspirit.util;

import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 每秒都要变、但绝对不能写进物品 NBT 的运行时状态。
 *
 * 写 ItemStack 的 NBT 会让服务端给客户端发同步包，手里的武器会重新渲染（就是那股“刷新抽动”）。
 * 所以计时器全部留在服务端内存里，物品 NBT 只在真正发生事件（觉醒 / 击杀 / 修复 / 挡刀）时改。
 */
public final class LifeRuntime {

    public static final class State {
        /** 脱战累计 tick，够 REGEN_TICKS 才修一次。 */
        public int repairTicks;
        /** 每把武器上次被“使用”（攻击/射击/击杀）的游戏刻。 */
        public final Map<UUID, Long> lastUse = new HashMap<>();
        /** 上次挡刀的游戏刻，避免同一瞬间连环触发。 */
        public long lastGuardTick = Long.MIN_VALUE;
        /** 万杀超级抵挡（取消死亡事件）上次触发的游戏刻，独立 30 秒冷却。 */
        public long lastSuperGuardTick = Long.MIN_VALUE;
        /** 近战自动连击：下一次允许挥击的游戏刻（由攻速决定间隔）。 */
        public long nextMeleeTick;
    /** 连发模式下下一次可以出箭的时刻。 */
    public long nextBowTick;
        /** 玩家自己砍出去的上一刀（用于避让，避免和原版按住左键的自动攻击叠成双倍伤害）。 */
        public long lastManualAttackTick = Long.MIN_VALUE;

        /** 大招领域：性格 / 是否弓 / 阶段 / 攻击力快照 / 结束刻 / 下次结算刻。 */
        public LifePersona domainPersona;        public boolean domainBow;
        public int domainStage;
        public double domainAttack;
        public long domainEndTick;
        public long domainNextPulse;
        public UUID domainWeaponId;
        /** 「格挡」词条的内置冷却：下次可以生效的游戏刻（0.2 秒 = 4 tick）。 */
        public long nextBlockTick;
        /** 空挥剑气（词条）的内置冷却：下一次允许打出的游戏刻。 */
        public long nextSwordWaveTick;
        /** 下一次剑气从哪一侧挥出（false = 左，true = 右），每出一刀翻转一次。 */
        public boolean waveFromRight;
        /** 剑气**特效**的最小间隔（tick）。伤害有伤害的冷却，特效只要别一帧刷一片。 */
        public long nextWaveVisualTick;

        // ---- 七大罪 ----
        /** 色欲：下一次扣击杀的时间。 */
        public long sinLustNextDrain;
        /** 暴怒：下一次自伤的时间。 */
        public long sinWrathNextBurn;
        /** 怠惰：开始蓄势的游戏刻（0 = 没在蓄势）。 */
        public long sinSlothSince = Long.MIN_VALUE;
        public UUID sinSlothWeaponId;
        /** 怠惰：已经提示过哪一档（0 = 未满 30 秒，1 = 30 秒，2 = 60 秒满档）。 */
        public int sinSlothStage;
        public UUID virtueHeldId;
        public long virtueHeldSince;
        public long virtueNextHeal;
        public long virtueNextAura;
        public final Map<UUID, Float> virtueAbsorptionGranted = new HashMap<>();
        public long virtueNextUse;
        public int virtuePatienceHits;
        public final Map<UUID, Integer> virtuePatienceByTarget = new HashMap<>();
        public final Map<UUID, Long> virtuePatienceTargetLastHit = new HashMap<>();
        public final java.util.Set<UUID> virtuePatienceFirstHitTargets = new java.util.HashSet<>();
        public long virtuePatienceLastHit;
        public UUID virtuePatienceWeaponId;
        public net.minecraft.world.item.ItemStack temperanceRestore = net.minecraft.world.item.ItemStack.EMPTY;
        public net.minecraft.world.InteractionHand temperanceHand;
        public long temperanceRestoreAt;
        public int temperanceCountBefore;
        public boolean temperanceConfirmed;
        /** 大招蓄力：结束刻与目标武器 id（0 表示没在蓄力）。 */
        public long chargeEndTick;
        public UUID chargeWeaponId;

        /** 狂热：窗口内的击杀刻（滑动窗口）。 */
        public final java.util.ArrayDeque<Long> killTicks = new java.util.ArrayDeque<>();
        public boolean frenzy;
        public int frenzyKills;
        public long lastFrenzyKill;
        public long frenzyCooldownUntil;
        /** 狂热结束前溢出治疗累计，结束时转成额外生命值。 */
        public double overflow;
        /** 额外生命值的到期刻与当前已加上的数值。 */
        public long overflowExpire;
        public float overflowApplied;

        /**
         * 武器“最后一击”的预登记：1.20.1 的 hurtAndBreak 不会发 PlayerDestroyItemEvent，
         * 所以我们在攻击前记下这把武器，下一 tick 发现它从背包消失了就补发残片。
         */
        /** 狂热冷却 / 强度词条在进入狂热时快照下来。 */
        public double frenzyCooldownFactor = 1.0D;
        public double frenzyPowerBonus;
        /** 每把武器的大招冷却到期刻。 */
        public final Map<UUID, Long> ultimateReady = new HashMap<>();
        /** 高冷替死后的持续推开。 */
        public long repelUntil;
        /** 阳光替死给的额外生命值。 */
        public float guardBonusApplied;
        public long guardBonusExpire;
        public UUID pendingBreakId;
        public net.minecraft.world.item.ItemStack pendingBreakStack = net.minecraft.world.item.ItemStack.EMPTY;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private LifeRuntime() {
    }

    public static State of(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    public static void forget(UUID playerId) {
        STATES.remove(playerId);
    }
}
