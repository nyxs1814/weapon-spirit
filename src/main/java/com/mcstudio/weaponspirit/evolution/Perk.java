package com.mcstudio.weaponspirit.evolution;

/**
 * 进化词条池。近战与弓箭分开，避免弓吃到近战专属词条（反之亦然）。
 *
 * 稀有度完全由“掷出的数值”决定：同一条词条数值越高越稀有。
 */
public enum Perk {

    // ---------------- 近战 ----------------
    VOID_EDGE("void_edge", Pool.MELEE, 0.08D, 0.30D),
    EXECUTE("execute", Pool.MELEE, 0.15D, 0.60D),
    CRIT("crit_master", Pool.MELEE, 0.20D, 0.80D),
    HASTE("haste", Pool.MELEE, 0.05D, 0.20D),
    FRENZY_COOLDOWN("frenzy_cooldown", Pool.MELEE, 0.10D, 0.35D),
    FRENZY_POWER("frenzy_power", Pool.MELEE, 0.10D, 0.40D),
    FRENZY_THRESHOLD("frenzy_threshold", Pool.MELEE, 0.10D, 0.35D),
    SWEEP("sweep_mastery", Pool.MELEE, 0.15D, 0.50D),
    /** 剑气：挥砍时打出一道继承攻击力百分比的范围剑气。 */
    SWORD_WAVE("sword_wave", Pool.MELEE, 0.20D, 0.60D),
    BLOODTHIRST("bloodthirst", Pool.MELEE, 1.0D, 4.0D),

    // ---------------- 弓箭 ----------------
    VOID_ARROW("void_arrow", Pool.BOW, 0.08D, 0.30D),
    PIERCE("pierce", Pool.BOW, 1.0D, 3.0D),
    /** 肘击（弓专属）：拿弓近战时的额外击退 +X%（弓的近战几乎没有用处，给它一个能打的位置）。 */
    ELBOW("elbow", Pool.BOW, 0.15D, 0.60D),
    /**
     * 末影猎杀者（弓专属 · 隐藏）：**不能抽奖获得**，只能用弓近战打死末影人。
     * 自己的弹射物命中末影人时不再触发末影闪避。
     */
    ENDER_HUNTER("ender_hunter", Pool.BOW, 1.0D, 1.0D),
    RAPID("rapid", Pool.BOW, 0.10D, 0.35D),
    MARKSMAN("marksman", Pool.BOW, 0.10D, 0.40D),
    CRIT_ARROW("crit_arrow", Pool.BOW, 0.15D, 0.45D),
    QUICK_DRAW("quick_draw", Pool.BOW, 0.15D, 0.45D),

    // ---------------- 通用 ----------------
    FATE("fate", Pool.BOTH, 1.0D, 2.0D),
    /** 命中后削减敌人的无敌帧（单位：秒）。 */
    PENETRATE("penetrate", Pool.BOTH, 0.10D, 0.40D),
    /** 大招耐久消耗降低（比例，0.10~0.40）。 */
    ULT_COST("ult_cost", Pool.BOTH, 0.10D, 0.40D),
    /** 大招冷却缩短（比例，0.08~0.30）。 */
    ULT_CD("ult_cooldown", Pool.BOTH, 0.08D, 0.30D),
    /** 护主：手持该武器时受到的伤害按百分比减少。 */
    GUARD("guard", Pool.BOTH, 0.05D, 0.20D),
    /** 格挡：每次受击按“固定值 × (1 + 攻击力加成)”减伤，0.2 秒内置冷却。 */
    BLOCK("block", Pool.BOTH, 1.0D, 4.0D),
    /** 坚韧：耐久耗尽时有几率不碎（等效 +X% 耐久）。 */
    TOUGHNESS("toughness", Pool.BOTH, 0.10D, 0.50D),
    /** 巨大化：攻击距离 +X%。 */
    REACH("reach", Pool.MELEE, 0.10D, 0.50D),
    /** 饕宴：击杀后按目标最大生命恢复饱食度与饱和度。 */
    FEAST("feast", Pool.BOTH, 0.20D, 1.00D),
    /** 巨人杀手：附加目标最大生命 X% 的伤害。 */
    GIANT_SLAYER("giant_slayer", Pool.BOTH, 0.01D, 0.05D),
    /** 重力无视：箭矢受到的重力 -X%。 */
    LOW_GRAVITY("low_gravity", Pool.BOW, 0.20D, 0.60D),
    /** 阻力无视：箭矢受到的空气/水阻力 -X%。 */
    NO_DRAG("no_drag", Pool.BOW, 0.20D, 0.60D),
    /** 神速：箭矢初速 +X%，同时下坠 -X%。 */
    SWIFT("swift", Pool.BOW, 0.10D, 0.35D),
    /** 爆炸箭：箭矢落点炸开一片区域伤害。 */
    EXPLOSIVE_ARROW("explosive_arrow", Pool.BOW, 0.30D, 0.70D),

    // ---------------- 传说专属（只能从史诗保底里以极低概率刷出） ----------------
    /** 摄魂夺魄：命中时短暂清空敌人 AI，多次叠加延长。 */
    SOUL_SNATCH("soul_snatch", Pool.BOTH, 0.7D, 2.0D, true, 0.15D),
    /** 无限制：把百分比伤害转成 setHealth 强破限伤，叠加上限 100%。 */
    BYPASS_LIMIT("bypass_limit", Pool.BOTH, 0.20D, 0.50D, true, 0.12D),
    /** 杀戮光环：拿在手里自动攻击范围内生物 / 自动发射锁头箭。 */
    KILL_AURA("kill_aura", Pool.BOTH, 1.0D, 1.0D, true, 0.10D),
    /** 朗基努斯之枪：极低概率，部分伤害削减目标生命上限，归零强制死亡。 */
    LONGINUS("longinus", Pool.BOTH, 0.05D, 0.20D, true, 0.02D);

    public enum Pool {
        MELEE, BOW, BOTH
    }

    public enum Rarity {
        COMMON("common", 0.55D),
        RARE("rare", 0.10D),
        EPIC("epic", 0.02D),
        LEGENDARY("legendary", 0.0D);

        private final String key;
        private final double weight;

        Rarity(String key, double weight) {
            this.key = key;
            this.weight = weight;
        }

        public String key() {
            return key;
        }
    }

    private final String id;
    private final Pool pool;
    private final double min;
    private final double max;
    /** 传说专属：普通选择刷不到，只能在史诗保底里按 legendChance 概率出现。 */
    private final boolean legendary;
    private final double legendChance;

    Perk(String id, Pool pool, double min, double max) {
        this(id, pool, min, max, false, 0.0D);
    }

    Perk(String id, Pool pool, double min, double max, boolean legendary, double legendChance) {
        this.id = id;
        this.pool = pool;
        this.min = min;
        this.max = max;
        this.legendary = legendary;
        this.legendChance = legendChance;
    }

    public boolean legendary() {
        return legendary;
    }

    public double legendChance() {
        return legendChance;
    }

    public String id() {
        return id;
    }

    public Pool pool() {
        return pool;
    }

    public double min() {
        return min;
    }

    public double max() {
        return max;
    }

    public boolean fits(boolean bow) {
        return pool == Pool.BOTH || (bow ? pool == Pool.BOW : pool == Pool.MELEE);
    }

    public static Perk byId(String id) {
        for (Perk perk : values()) {
            if (perk.id.equals(id)) {
                return perk;
            }
        }
        return null;
    }
}
