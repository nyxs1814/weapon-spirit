package com.mcstudio.weaponspirit.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * 所有可调数值都在这里（common 配置：weapon_spirit-common.toml）。
 * 单测 / 无配置环境下用兜底默认值，避免 SPEC 未加载时报错。
 */
public final class LifeConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue STRONG_WILL_HP, STRONG_WILL_CHANCE;
    public static final ForgeConfigSpec.DoubleValue DIVINE_FRAGMENT_HP, DIVINE_FRAGMENT_CHANCE;

    // ---- 成长与耐久 ----
    public static final ForgeConfigSpec.IntValue CHATTER_MIN_KILLS;
    public static final ForgeConfigSpec.IntValue REGEN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue REGEN_PERCENT;
    public static final ForgeConfigSpec.IntValue COMBAT_WINDOW_SECONDS;
    public static final ForgeConfigSpec.DoubleValue KILL_REPAIR_PER_HP;
    public static final ForgeConfigSpec.DoubleValue STRONG_FOE_MULTIPLIER;

    // ---- 台词概率 ----
    public static final ForgeConfigSpec.DoubleValue CHANCE_FACTOR_SUNNY;
    public static final ForgeConfigSpec.DoubleValue CHANCE_FACTOR_YANDERE;
    public static final ForgeConfigSpec.DoubleValue CHANCE_FACTOR_TAUNT;
    public static final ForgeConfigSpec.DoubleValue CHANCE_FACTOR_COLD;
    /** 非必发台词的总倍率。 */
    public static final ForgeConfigSpec.DoubleValue GLOBAL_CHANCE_FACTOR;

    // ---- 替死 ----
    public static final ForgeConfigSpec.IntValue GUARD_NORMAL_KILLS;
    public static final ForgeConfigSpec.IntValue GUARD_YANDERE_KILLS;
    public static final ForgeConfigSpec.IntValue SINS_UNLOCK_KILLS;
    public static final ForgeConfigSpec.IntValue VIRTUES_UNLOCK_KILLS;
    public static final ForgeConfigSpec.BooleanValue MORAL_PERSONALITY_RESTRICTION;

    // ---- 狂热 ----
    public static final ForgeConfigSpec.IntValue FRENZY_WINDOW_SECONDS;
    public static final ForgeConfigSpec.IntValue FRENZY_REQUIRED_KILLS;
    public static final ForgeConfigSpec.IntValue FRENZY_IDLE_SECONDS;
    public static final ForgeConfigSpec.IntValue FRENZY_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FRENZY_DAMAGE_BONUS;
    public static final ForgeConfigSpec.DoubleValue FRENZY_SPEED_BONUS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends Double>> LIFESTEAL_TIERS;
    public static final ForgeConfigSpec.IntValue LIFESTEAL_STEP_KILLS;
    public static final ForgeConfigSpec.IntValue OVERFLOW_SECONDS;
    public static final ForgeConfigSpec.DoubleValue OVERFLOW_MAX_HEALTH;
    public static final ForgeConfigSpec.IntValue COLD_RESISTANCE_LEVEL;
    public static final ForgeConfigSpec.IntValue TAUNT_STRENGTH_LEVEL;
    public static final ForgeConfigSpec.IntValue TAUNT_SPEED_LEVEL;
    public static final ForgeConfigSpec.IntValue SUNNY_REGEN_LEVEL;

    // ---- 铁砧 / 修复 ----
    public static final ForgeConfigSpec.IntValue ANVIL_RESTORE_COST;
    /** 万杀大招解锁所需杀敌数。 */
    public static final ForgeConfigSpec.IntValue ULTIMATE_UNLOCK_KILLS;
    /** 成长阶段阶梯（杀敌数），第一个必须是 0。 */
    public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> STAGE_ANCHORS;
    /** 弓箭连发：解锁杀敌数 与 每发间隔（tick，满蓄力 = 20）。 */
    public static final ForgeConfigSpec.IntValue RAPID_FIRE_KILLS;
    public static final ForgeConfigSpec.IntValue RAPID_FIRE_TICKS;
    /** 弓类武器解锁「穿透弹射物免疫」所需杀敌数（默认 1000，可打穿凋零半血护盾）。 */
    public static final ForgeConfigSpec.IntValue SHIELD_PIERCE_KILLS;
    /** 染血的朗基努斯之枪命中后，禁止目标回血的秒数。 */
    public static final ForgeConfigSpec.IntValue HEAL_LOCK_SECONDS;

    /** 大招：是否破坏方块（剑气/冲击会劈开地形），关掉时技能穿透墙体。 */
    public static final ForgeConfigSpec.BooleanValue ULT_BREAK_BLOCKS;
    /** 单次大招最多破坏多少方块（防止在服务器上炸出大坑）。 */
    public static final ForgeConfigSpec.IntValue ULT_BREAK_LIMIT;
    /** 格挡完全免疫伤害时的铁砧音效开关。 */
    public static final ForgeConfigSpec.BooleanValue BLOCK_SOUND;
    /** 大招特效强度：0 = 精简（低配），1 = 华丽（默认），2 = 极致。 */
    public static final ForgeConfigSpec.IntValue FX_INTENSITY;
    /** 黑洞屏幕空间扭曲后处理开关。 */
    public static final ForgeConfigSpec.BooleanValue FX_WARP_POST;
    /** 大招总开关与数值缩放。 */
    public static final ForgeConfigSpec.BooleanValue ULT_ENABLED;
    public static final ForgeConfigSpec.DoubleValue ULT_DAMAGE_SCALE;
    public static final ForgeConfigSpec.DoubleValue ULT_RADIUS_SCALE;
    public static final ForgeConfigSpec.DoubleValue ULT_DURATION_SCALE;
    public static final java.util.Map<String, ForgeConfigSpec.BooleanValue> ULT_PER_PERSONA = new java.util.LinkedHashMap<>();
    /** 大招蓄力时长（tick，8 = 0.4 秒；0 = 瞬发） */
    public static final ForgeConfigSpec.IntValue ULT_CHARGE_TICKS;
    /** 大招耐久消耗是否允许把武器打碎。 */
    public static final ForgeConfigSpec.BooleanValue ULT_DURABILITY_BREAK;
    /** 成长曲线上限。 */
    public static final ForgeConfigSpec.BooleanValue GROWTH_CAP_ENABLED;
    public static final ForgeConfigSpec.DoubleValue GROWTH_CAP_PERCENT;
    /** 开发者调试模式：允许 OP 在面板里开「所有主动技能无冷却」。 */
    public static final ForgeConfigSpec.BooleanValue DEV_ALLOW_NO_COOLDOWN;
    /** 病娇强制处理其他器灵武器的方式：break（破碎成残片）/ drop（丢到地上）。 */
    public static final ForgeConfigSpec.ConfigValue<String> YANDERE_DESTROY_MODE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("choiceDrops");
        STRONG_WILL_HP = b.comment("Victim maximum health required for Strong Will.").defineInRange("strongWillHealth", 500.0D, 0.0D, 1.0E12D);
        STRONG_WILL_CHANCE = b.comment("Probability from 0 to 1.").defineInRange("strongWillChance", 0.5D, 0.0D, 1.0D);
        DIVINE_FRAGMENT_HP = b.comment("Victim maximum health required for Divine Fragment.").defineInRange("divineFragmentHealth", 1000.0D, 0.0D, 1.0E12D);
        DIVINE_FRAGMENT_CHANCE = b.comment("Probability from 0 to 1.").defineInRange("divineFragmentChance", 0.01D, 0.0D, 1.0D);
        b.pop();

        b.comment("成长与耐久").push("growth");
        CHATTER_MIN_KILLS = b.comment("闲聊台词所需的杀敌数（还要 2 级）").defineInRange("chatterMinKills", 100, 0, 1_000_000);
        REGEN_SECONDS = b.comment("脱战后每多少秒回复一次耐久").defineInRange("regenSeconds", 60, 1, 3600);
        REGEN_PERCENT = b.comment("每次回复最大耐久的百分比（每级）").defineInRange("regenPercent", 1.0D, 0.0D, 100.0D);
        COMBAT_WINDOW_SECONDS = b.comment("多久没挨打/打人算脱战").defineInRange("combatWindowSeconds", 8, 0, 600);
        KILL_REPAIR_PER_HP = b.comment("每 1 点目标最大生命回复的耐久比例（每级）").defineInRange("killRepairPerHp", 0.002D, 0.0D, 1.0D);
        STRONG_FOE_MULTIPLIER = b.comment("强敌判定：目标最大生命 > 当前伤害 × 该倍数").defineInRange("strongFoeMultiplier", 100.0D, 1.0D, 10_000.0D);
        b.pop();

        b.comment("台词触发概率的性格系数").push("dialogue");
        CHANCE_FACTOR_SUNNY = b.defineInRange("sunnyFactor", 1.6D, 0.0D, 10.0D);
        CHANCE_FACTOR_YANDERE = b.defineInRange("yandereFactor", 1.6D, 0.0D, 10.0D);
        CHANCE_FACTOR_TAUNT = b.defineInRange("tauntFactor", 1.0D, 0.0D, 10.0D);
        CHANCE_FACTOR_COLD = b.defineInRange("coldFactor", 0.4D, 0.0D, 10.0D);
        GLOBAL_CHANCE_FACTOR = b.comment("所有非必发台词的总倍率（1.0 = 旧版密度，0.25 = 默认，比旧版安静四倍）。必发台词（觉醒/晋升/挡刀/破碎/维度/转移台……）不受影响。")
                .defineInRange("globalChanceFactor", 0.25D, 0.0D, 10.0D);
        b.pop();

        b.comment("替死").push("guard");
        GUARD_NORMAL_KILLS = b.comment("普通性格挡刀所需杀敌数").defineInRange("normalKills", 1_000, 0, 1_000_000);
        GUARD_YANDERE_KILLS = b.comment("病娇挡刀所需杀敌数").defineInRange("yandereKills", 100, 0, 1_000_000);
        b.pop();

        b.comment("七大罪与七美德抽取门槛（0 = 无杀敌数限制）").push("moralPerks");
        SINS_UNLOCK_KILLS = b.comment("七大罪进入史诗保底抽取池所需击杀数")
                .defineInRange("sinsUnlockKills", 1000, 0, 10_000_000);
        VIRTUES_UNLOCK_KILLS = b.comment("七美德进入史诗保底抽取池所需击杀数")
                .defineInRange("virtuesUnlockKills", 1000, 0, 10_000_000);
        MORAL_PERSONALITY_RESTRICTION = b.comment("是否限制性格：罪恶仅傲娇/病娇，美德仅阳光/高冷")
                .define("personalityRestriction", true);
        b.pop();

        b.comment("狂热模式").push("frenzy");
        FRENZY_WINDOW_SECONDS = b.comment("连杀统计窗口").defineInRange("windowSeconds", 10, 1, 600);
        FRENZY_REQUIRED_KILLS = b.comment("窗口内击杀数达到多少进入狂热").defineInRange("requiredKills", 30, 1, 10_000);
        FRENZY_IDLE_SECONDS = b.comment("多久没有击杀就退出狂热").defineInRange("idleSeconds", 5, 1, 600);
        FRENZY_COOLDOWN_SECONDS = b.comment("狂热冷却").defineInRange("cooldownSeconds", 300, 0, 86_400);
        FRENZY_DAMAGE_BONUS = b.comment("狂热期间攻击力加成（0.5 = +50%）").defineInRange("damageBonus", 0.5D, 0.0D, 10.0D);
        FRENZY_SPEED_BONUS = b.comment("狂热期间攻击速度加成").defineInRange("speedBonus", 0.5D, 0.0D, 10.0D);
        LIFESTEAL_TIERS = b.comment("病娇吸血档位（按等级与连杀数取档）").defineList("lifestealTiers",
                List.of(0.2D, 0.4D, 0.6D, 0.8D), o -> o instanceof Double d && d >= 0.0D && d <= 10.0D);
        LIFESTEAL_STEP_KILLS = b.comment("狂热内每多少击杀升一档吸血").defineInRange("lifestealStepKills", 10, 1, 10_000);
        OVERFLOW_SECONDS = b.comment("溢出的治疗转成的额外生命值持续多少秒").defineInRange("overflowSeconds", 600, 0, 86_400);
        OVERFLOW_MAX_HEALTH = b.comment("溢出额外生命值上限（点）").defineInRange("overflowMaxHealth", 20.0D, 0.0D, 200.0D);
        COLD_RESISTANCE_LEVEL = b.comment("高冷：抗性提升等级（每级附魔 +1）").defineInRange("coldResistanceLevel", 1, 0, 10);
        TAUNT_STRENGTH_LEVEL = b.comment("傲娇：力量等级（每级附魔 +1）").defineInRange("tauntStrengthLevel", 1, 0, 10);
        TAUNT_SPEED_LEVEL = b.comment("傲娇：速度等级（每级附魔 +1）").defineInRange("tauntSpeedLevel", 1, 0, 10);
        SUNNY_REGEN_LEVEL = b.comment("阳光：生命恢复等级（每级附魔 +1）").defineInRange("sunnyRegenLevel", 1, 0, 10);
        b.pop();

        b.comment("铁砧与修复").push("anvil");
        ANVIL_RESTORE_COST = b.comment("用残片 + 灵魂精粹还原武器所需经验等级").defineInRange("restoreCost", 5, 0, 100);
        b.pop();

        b.comment("大招").push("ultimate");
        ULTIMATE_UNLOCK_KILLS = b.comment("解锁 Shift+右键大招所需杀敌数").defineInRange("unlockKills", 10_000, 0, 10_000_000);
        b.pop();

        b.comment("成长阶段（大招范围、替死演出、阳光额外生命值都按它成长）").push("stage");
        STAGE_ANCHORS = b.comment("每个阶段的杀敌门槛，第一个必须是 0（默认 0/100/1k/1w/2w/3w/4w/5w）")
                .defineList("anchors", List.of(0, 100, 1_000, 10_000, 20_000, 30_000, 40_000, 50_000),
                        o -> o instanceof Integer i && i >= 0);
        b.pop();

        b.comment("弓箭连发").push("bow");
        RAPID_FIRE_KILLS = b.comment("解锁弓箭连发所需杀敌数").defineInRange("rapidFireKills", 1_000, 0, 1_000_000);
        RAPID_FIRE_TICKS = b.comment("连发每发间隔（tick，20 = 一秒；默认与正常满蓄力同速，再被疾弦缩短）")
                .defineInRange("rapidFireTicks", 20, 1, 200);
        SHIELD_PIERCE_KILLS = b.comment("弓箭多少杀后可以穿透「免疫弹射物」的护盾（如凋零半血护盾）")
                .defineInRange("shieldPierceKills", 1_000, 0, 1_000_000);
        b.pop();

        b.comment("万杀大招").push("ultimate");
        ULT_BREAK_BLOCKS = b.comment("高威力大招是否破坏方块（剑气/黑洞周围的地形）。关掉时大招可以穿墙，只伤害生物")
                .define("enableBreakBlocks", true);
        ULT_BREAK_LIMIT = b.comment("单次大招最多破坏的方块数，防止服务器被炸出大坑")
                .defineInRange("breakBlocksLimit", 220, 0, 20_000);
        b.pop();

        b.comment("万杀大招（全量可调）").push("ultimate");
        ULT_ENABLED = b.comment("总开关：关掉后所有大招都无法释放").define("enableAll", true);
        ULT_DAMAGE_SCALE = b.comment("大招伤害倍率").defineInRange("damageScale", 1.0D, 0.0D, 100.0D);
        ULT_RADIUS_SCALE = b.comment("大招范围倍率").defineInRange("radiusScale", 1.0D, 0.1D, 10.0D);
        ULT_DURATION_SCALE = b.comment("大招持续时间倍率").defineInRange("durationScale", 1.0D, 0.1D, 10.0D);
        ULT_PER_PERSONA.put("sunny", b.comment("阳光系大招").define("enableSunny", true));
        ULT_PER_PERSONA.put("taunt", b.comment("傲娇系大招").define("enableTaunt", true));
        ULT_PER_PERSONA.put("cold", b.comment("高冷系大招").define("enableCold", true));
        ULT_PER_PERSONA.put("yandere", b.comment("病娇系大招").define("enableYandere", true));
        ULT_CHARGE_TICKS = b.comment("大招蓄力时长（tick，8 = 0.4 秒；0 = 瞬发）")
                .defineInRange("chargeTicks", 8, 0, 60);
        ULT_DURABILITY_BREAK = b.comment("大招消耗耐久时是否允许把武器耗碎（true = 会碎成残片，false = 至少留 1 点耐久）")
                .define("enableDurabilityBreak", true);
        b.pop();

        b.comment("成长曲线").push("growth");
        GROWTH_CAP_ENABLED = b.comment("是否给成长加成设上限").define("enableCap", true);
        GROWTH_CAP_PERCENT = b.comment("成长加成上限（百分比）。默认 2400 = 25 倍：正好覆盖满杀敌 + 等级2 + 病娇，等于不限")
                .defineInRange("capPercent", 2_400.0D, 0.0D, 100_000.0D);
        b.pop();

        b.comment("病娇").push("yandere");
        YANDERE_DESTROY_MODE = b.comment("病娇武器更强时，强制处理的默认方式：break = 直接破碎成残片，drop = 丢到地上")
                .defineInList("destroyMode", "break", java.util.List.of("break", "drop"));
        b.pop();

        b.comment("开发者调试").push("dev");
        DEV_ALLOW_NO_COOLDOWN = b.comment("开发者无冷却：开启后 OP 2 的所有主动技能无冷却（面板里已移除开关，只在这里控制）")
                .define("enableDebugNoCooldown", false);
        b.pop();

        b.comment("视觉效果").push("fx");
        FX_INTENSITY = b.comment("大招特效强度：0 = 精简（低配，粒子峰值约 300），1 = 华丽（默认，约 1100），2 = 极致（约 2600）")
                .defineInRange("intensity", 1, 0, 2);
        FX_WARP_POST = b.comment("黑洞的屏幕空间扭曲后处理：扭曲范围约为黑洞盘面的 3.6 格半径。"
                        + "若与光影包（Oculus/Iris）冲突或掉帧，把它关掉即可只保留几何层的扭曲。")
                .define("enableWarpPost", true);
        b.pop();

        b.comment("词条").push("perks");
        HEAL_LOCK_SECONDS = b.comment("染血的朗基努斯之枪命中后，禁止目标回血的秒数（0 = 不封锁）")
                .defineInRange("healLockSeconds", 5, 0, 300);
        BLOCK_SOUND = b.comment("「格挡」词条完全免疫伤害时是否播放铁砧音效")
                .define("enableBlockSound", true);
        b.pop();

        SPEC = b.build();
    }

    private LifeConfig() {
    }

    private static boolean loaded() {
        return SPEC != null && SPEC.isLoaded();
    }

    public static int chatterMinKills() {
        return loaded() ? CHATTER_MIN_KILLS.get() : 100;
    }

    public static int regenSeconds() {
        return loaded() ? REGEN_SECONDS.get() : 60;
    }

    public static double regenPercent() {
        return loaded() ? REGEN_PERCENT.get() : 1.0D;
    }

    public static int combatWindowSeconds() {
        return loaded() ? COMBAT_WINDOW_SECONDS.get() : 8;
    }

    public static double killRepairPerHp() {
        return loaded() ? KILL_REPAIR_PER_HP.get() : 0.002D;
    }

    public static double strongFoeMultiplier() {
        return loaded() ? STRONG_FOE_MULTIPLIER.get() : 100.0D;
    }

    /** 非必发台词的总倍率：1.0 = 旧版密度，默认 0.25。 */
    public static double globalChanceFactor() {
        return loaded() ? GLOBAL_CHANCE_FACTOR.get() : 0.25D;
    }

    public static double chanceFactor(com.mcstudio.weaponspirit.util.LifePersona persona) {
        if (!loaded()) {
            return switch (persona) {
                case SUNNY -> 1.6D;
                case YANDERE -> 1.6D;
                case TAUNT -> 1.0D;
                case COLD -> 0.4D;
            };
        }
        return switch (persona) {
            case SUNNY -> CHANCE_FACTOR_SUNNY.get();
            case YANDERE -> CHANCE_FACTOR_YANDERE.get();
            case TAUNT -> CHANCE_FACTOR_TAUNT.get();
            case COLD -> CHANCE_FACTOR_COLD.get();
        };
    }

    public static int guardNormalKills() {
        return loaded() ? GUARD_NORMAL_KILLS.get() : 1_000;
    }

    public static int guardYandereKills() {
        return loaded() ? GUARD_YANDERE_KILLS.get() : 100;
    }

    public static int frenzyWindowSeconds() {
        return loaded() ? FRENZY_WINDOW_SECONDS.get() : 10;
    }

    public static int frenzyRequiredKills() {
        return loaded() ? FRENZY_REQUIRED_KILLS.get() : 30;
    }

    public static int frenzyIdleSeconds() {
        return loaded() ? FRENZY_IDLE_SECONDS.get() : 5;
    }

    public static int frenzyCooldownSeconds() {
        return loaded() ? FRENZY_COOLDOWN_SECONDS.get() : 300;
    }

    public static double frenzyDamageBonus() {
        return loaded() ? FRENZY_DAMAGE_BONUS.get() : 0.5D;
    }

    public static double frenzySpeedBonus() {
        return loaded() ? FRENZY_SPEED_BONUS.get() : 0.5D;
    }

    public static double lifestealTier(int index) {
        List<? extends Double> tiers = loaded() ? LIFESTEAL_TIERS.get() : List.of(0.2D, 0.4D, 0.6D, 0.8D);
        if (tiers.isEmpty()) {
            return 0.0D;
        }
        int clamped = Math.max(0, Math.min(tiers.size() - 1, index));
        return tiers.get(clamped);
    }

    public static int lifestealStepKills() {
        return loaded() ? LIFESTEAL_STEP_KILLS.get() : 10;
    }

    public static int overflowSeconds() {
        return loaded() ? OVERFLOW_SECONDS.get() : 600;
    }

    public static double overflowMaxHealth() {
        return loaded() ? OVERFLOW_MAX_HEALTH.get() : 20.0D;
    }

    public static int coldResistanceLevel() {
        return loaded() ? COLD_RESISTANCE_LEVEL.get() : 1;
    }

    public static int tauntStrengthLevel() {
        return loaded() ? TAUNT_STRENGTH_LEVEL.get() : 1;
    }

    public static int tauntSpeedLevel() {
        return loaded() ? TAUNT_SPEED_LEVEL.get() : 1;
    }

    public static int sunnyRegenLevel() {
        return loaded() ? SUNNY_REGEN_LEVEL.get() : 1;
    }

    public static int anvilRestoreCost() {
        return loaded() ? ANVIL_RESTORE_COST.get() : 5;
    }

    public static int ultimateUnlockKills() {
        return loaded() ? ULTIMATE_UNLOCK_KILLS.get() : 10_000;
    }

    public static int sinsUnlockKills() { return loaded() ? SINS_UNLOCK_KILLS.get() : 1000; }
    public static int virtuesUnlockKills() { return loaded() ? VIRTUES_UNLOCK_KILLS.get() : 1000; }
    public static boolean moralPersonalityRestriction() {
        return !loaded() || MORAL_PERSONALITY_RESTRICTION.get();
    }

    public static int rapidFireKills() {
        return loaded() ? RAPID_FIRE_KILLS.get() : 1_000;
    }

    public static int shieldPierceKills() {
        return loaded() ? SHIELD_PIERCE_KILLS.get() : 1_000;
    }

    public static int rapidFireTicks() {
        return loaded() ? RAPID_FIRE_TICKS.get() : 20;
    }

    public static boolean ultimateBreaksBlocks() {
        return !loaded() || ULT_BREAK_BLOCKS.get();
    }

    public static int ultimateBreakLimit() {
        return loaded() ? ULT_BREAK_LIMIT.get() : 220;
    }

    public static boolean blockSound() {
        return !loaded() || BLOCK_SOUND.get();
    }

    public static int fxIntensity() {
        return loaded() ? FX_INTENSITY.get() : 1;
    }

    /** 黑洞空间扭曲后处理是否开启（默认开）。 */
    public static boolean enableWarpPost() {
        return !loaded() || FX_WARP_POST.get();
    }

    public static boolean ultimateEnabled() {
        return !loaded() || ULT_ENABLED.get();
    }

    /** 某个性格的大招是否被单独关掉。 */
    public static boolean ultimateEnabledFor(String key) {
        if (!loaded()) {
            return true;
        }
        ForgeConfigSpec.BooleanValue value = ULT_PER_PERSONA.get(key);
        return value == null || value.get();
    }

    public static double ultimateDamageScale() {
        return loaded() ? ULT_DAMAGE_SCALE.get() : 1.0D;
    }

    public static double ultimateRadiusScale() {
        return loaded() ? ULT_RADIUS_SCALE.get() : 1.0D;
    }

    public static double ultimateDurationScale() {
        return loaded() ? ULT_DURATION_SCALE.get() : 1.0D;
    }

    public static boolean ultimateDurabilityBreak() {
        return !loaded() || ULT_DURABILITY_BREAK.get();
    }

    public static int ultimateChargeTicks() {
        return loaded() ? ULT_CHARGE_TICKS.get() : 8;
    }

    public static boolean growthCapEnabled() {
        return !loaded() || GROWTH_CAP_ENABLED.get();
    }

    public static double growthCapPercent() {
        return loaded() ? GROWTH_CAP_PERCENT.get() : 2_400.0D;
    }

    /** 染血之枪命中后禁止回血的秒数（0 = 不封锁）。 */
    public static int healLockSeconds() {
        return loaded() ? HEAL_LOCK_SECONDS.get() : 5;
    }

    public static String yandereDestroyMode() {
        return loaded() ? YANDERE_DESTROY_MODE.get() : "break";
    }

    public static boolean devAllowNoCooldown() {
        return !loaded() || DEV_ALLOW_NO_COOLDOWN.get();
    }

    public static int[] stageAnchors() {
        List<? extends Integer> values = loaded()
                ? STAGE_ANCHORS.get()
                : java.util.Arrays.stream(com.mcstudio.weaponspirit.util.LifeStage.defaultAnchors())
                        .boxed().toList();
        int[] anchors = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            anchors[i] = Math.max(0, values.get(i));
        }
        return anchors.length == 0 ? new int[]{0} : anchors;
    }
}
