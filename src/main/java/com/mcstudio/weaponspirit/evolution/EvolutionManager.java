package com.mcstudio.weaponspirit.evolution;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.event.LifeEvents;
import com.mcstudio.weaponspirit.util.LifeDialogues;
import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 进化（词条三选一）：每 1000 杀 / 首杀凋零 / 首杀末影龙各给一次机会。
 *
 * 选择界面走聊天框可点击文本（[1]/[2]/[3] 与 [重掷]），命令入口 /lifeevo，
 * 这样生存玩家也能用（/spirit 是管理员指令）。
 */
public final class EvolutionManager {

    private static final UUID HASTE_ID = UUID.fromString("9f4b2c1d-7a3e-4c52-8b61-0d2e3f4a5b6c");
    private static final int BASE_OPTIONS = 3;
    private static final int REROLLS_PER_CHOICE = 3;
    private static final int REROLL_CAP = 9;

    private record Offer(UUID weaponId, List<PerkSet.Instance> options, boolean epic, boolean fate) {
    }

    private static final Map<UUID, Offer> OFFERS = new HashMap<>();

    private EvolutionManager() {
    }

    // ------------------------------------------------------------------ 发放机会

    /** 击杀触发：每满 1000 杀给一次；由调用方保证只发一次。 */
    public static void grantToken(ServerPlayer player, ItemStack weapon, int amount) {
        if (amount <= 0 || !LifeHelper.isLifeWeapon(weapon)) {
            return;
        }
        int tokens = PerkSet.getInt(weapon, PerkSet.TAG_TOKENS) + amount;
        PerkSet.setInt(weapon, PerkSet.TAG_TOKENS, tokens);
        com.mcstudio.weaponspirit.dev.LifeProbe.log("EVO", "发机会 +%d → 现有 %d 次（杀敌=%d）", amount, tokens,
                LifeHelper.kills(weapon));
        announceNewChance(player, weapon);
    }

    /** 每跨过一个大阶段额外给一次「史诗保底」三选一。 */
    public static void grantEpicToken(ServerPlayer player, ItemStack weapon, int amount) {
        if (amount <= 0 || !LifeHelper.isLifeWeapon(weapon)) {
            return;
        }
        int tokens = PerkSet.getInt(weapon, PerkSet.TAG_EPIC_TOKENS) + amount;
        PerkSet.setInt(weapon, PerkSet.TAG_EPIC_TOKENS, tokens);
        announceNewChance(player, weapon);
    }

    /**
     * 刚刚发出了新的进化机会：**喊一次**（或首次打开选择）。
     *
     * <p>如果已经有一个同一个武器的待选挂着，就只把菜单重发一次（提示“又有新机会了”），
     * 不再新建第二个 offer —— 否则玩家会看到两套互不相干的选项。</p>
     */
    private static void announceNewChance(ServerPlayer player, ItemStack weapon) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        com.mcstudio.weaponspirit.dev.LifeProbe.log("EVO", "announceNewChance 已挂起待选=%s", OFFERS.containsKey(player.getUUID()));
        Offer pending = OFFERS.get(player.getUUID());
        java.util.UUID weaponId = LifeHelper.weaponIdOrNull(weapon);
        if (pending != null && weaponId != null && weaponId.equals(pending.weaponId())) {
            sendMenu(player, weapon);
            return;
        }
        tryOffer(player, weapon);
    }

    /** 每次开启新选择时，重掷次数 +3 并封顶（没用完的累积到下次）。 */
    public static int bankForNewChoice(int current) {
        return Mth.clamp(current + REROLLS_PER_CHOICE, 0, REROLL_CAP);
    }

    public static void tryOffer(ServerPlayer player, ItemStack weapon) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        Offer pending = OFFERS.get(player.getUUID());
        if (pending != null) {
            if (findWeapon(player, pending.weaponId()) == null) {
                // 那把武器已经不在背包里了：旧选择作废，别让它一直堵着新机会
                OFFERS.remove(player.getUUID());
            } else {
                /*
                 * 已经有一个等玩家点的选择：**什么都不做**。
                 *
                 * 这里绝不能重发菜单 —— `tryOffer` 每 20 tick 都会被调一次，
                 * 重发就会变成刷屏（用户报的“一次性出现多条选择、互相打架”）。
                 * 新机会的提示交给 {@link #announceNewChance}：只有真的发了 token 才会喊一次。
                 */
                return;
            }
        }
        if (PerkSet.getInt(weapon, PerkSet.TAG_TOKENS) <= 0
                && PerkSet.getInt(weapon, PerkSet.TAG_EPIC_TOKENS) <= 0) {
            return;
        }
        if (!LifeHelper.isAwakened(weapon)) {
            return;
        }
        boolean epic = PerkSet.getInt(weapon, PerkSet.TAG_EPIC_TOKENS) > 0;
        open(player, weapon, epic);
    }

    /** 开一次选择；epic = 史诗保底（三个选项都至少史诗）。 */
    private static void open(ServerPlayer player, ItemStack weapon, boolean epic) {
        open(player, weapon, epic, true);
    }

    /**
     * 开一次选择。
     *
     * @param grantRerolls 是否补充重掷次数。**只有“新的选择”才补**；
     *                     重掷是在同一个选择里刷新选项，补了就会变成“越重置越多”。
     */
    private static void open(ServerPlayer player, ItemStack weapon, boolean epic, boolean grantRerolls) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        boolean fate = PerkSet.total(weapon, Perk.FATE) > 0.0D;
        int count = BASE_OPTIONS + (fate ? 1 : 0);
        boolean ultimateUnlocked = UltimateManager.unlocked(weapon);
        // 三叉戟没有横扫机制：随机池里直接排除「横扫继承基础伤害」
        java.util.Set<com.mcstudio.weaponspirit.evolution.Perk> excluded =
                new java.util.LinkedHashSet<>();
        // 三叉戟没有横扫机制：随机池里直接排除「横扫继承基础伤害」
        if (weapon.getItem() instanceof net.minecraft.world.item.TridentItem) {
            excluded.add(com.mcstudio.weaponspirit.evolution.Perk.SWEEP);
        }
        /*
         * 七大罪：传说级、唯一，且只在「千杀后的傲娇 / 病娇武器」上可能出现。
         * 不满足条件的直接排除出池子；已经有某一罪的也排除，避免非作弊情况下刷出第二条。
         */
        if (!com.mcstudio.weaponspirit.evolution.SevenSins.eligible(weapon)) {
            excluded.addAll(com.mcstudio.weaponspirit.evolution.Perk.sins());
        } else {
            for (com.mcstudio.weaponspirit.evolution.Perk sin : com.mcstudio.weaponspirit.evolution.Perk.sins()) {
                if (com.mcstudio.weaponspirit.evolution.PerkSet.stacks(weapon, sin) > 0) {
                    excluded.add(sin);
                }
            }
        }
        /*
         * 注意：**不排除 FATE**（用户确认这是预期行为）。
         * 如果这次选到的就是「命运偏爱」，等于消耗一层又得一层 —— 净收益为 0，不会累积，
         * 所以不需要额外的限制。`pick()` 里仍然只排掉一层旧 FATE。
         */
        for (Perk virtue : Perk.virtues()) {
            if (!SevenVirtues.eligible(weapon) || PerkSet.stacks(weapon, virtue) > 0) excluded.add(virtue);
        }
        List<PerkSet.Instance> options = PerkSet.rollOptions(count, weapon.getItem() instanceof BowItem,
                player.getRandom(), fate, epic ? Perk.Rarity.EPIC : Perk.Rarity.COMMON, ultimateUnlocked, excluded);
        OFFERS.put(player.getUUID(), new Offer(LifeHelper.weaponId(weapon), options, epic, fate));
        // 每次开启**新的**选择：重掷次数 +3（没用完的累积到下次），上限 9
        int bank = grantRerolls
                ? bankForNewChoice(PerkSet.getInt(weapon, PerkSet.TAG_REROLLS))
                : PerkSet.getInt(weapon, PerkSet.TAG_REROLLS);
        PerkSet.setInt(weapon, PerkSet.TAG_REROLLS, bank);
        sendMenu(player, weapon);
    }

    // ------------------------------------------------------------------ 界面

    public static boolean hasOffer(ServerPlayer player) {
        Offer offer = OFFERS.get(player.getUUID());
        ItemStack held = player.getMainHandItem();
        return offer != null && LifeHelper.weaponIdOrNull(held) != null
                && offer.weaponId().equals(LifeHelper.weaponIdOrNull(held))
                && findWeapon(player, offer.weaponId()) != null;
    }

    /** 供面板读取：仅当前主手武器拥有待选项时返回选项，避免快捷栏武器串台。 */
    public static List<PerkSet.Instance> currentOptions(ServerPlayer player, ItemStack selectedWeapon) {
        Offer offer = OFFERS.get(player.getUUID());
        if (offer == null || selectedWeapon == null || selectedWeapon.isEmpty()
                || !offer.weaponId().equals(LifeHelper.weaponIdOrNull(selectedWeapon))) {
            return List.of();
        }
        return offer.options();
    }

    public static List<PerkSet.Instance> currentOptions(ServerPlayer player) {
        return currentOptions(player, player.getMainHandItem());
    }

    public static boolean currentOfferEpic(ServerPlayer player) {
        Offer offer = OFFERS.get(player.getUUID());
        ItemStack held = player.getMainHandItem();
        return offer != null && LifeHelper.weaponIdOrNull(held) != null
                && offer.weaponId().equals(LifeHelper.weaponIdOrNull(held)) && findWeapon(player, offer.weaponId()) != null
                && offer.epic();
    }

    public static void sendMenu(ServerPlayer player, ItemStack weapon) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        Offer offer = OFFERS.get(player.getUUID());
        if (offer == null || !offer.weaponId().equals(LifeHelper.weaponIdOrNull(weapon))
                || findWeapon(player, offer.weaponId()) == null) {
            return;
        }
        if (!offer.weaponId().equals(LifeHelper.weaponIdOrNull(weapon))) return;
        String name = weapon.getHoverName().getString();
        int rerolls = PerkSet.getInt(weapon, PerkSet.TAG_REROLLS);
        // 聊天框只发一句符合性格的提示，具体选择在面板（H）里点
        com.mcstudio.weaponspirit.util.LifePersona persona = com.mcstudio.weaponspirit.util.LifeHelper
                .personaOrCold(weapon);
        String hint = com.mcstudio.weaponspirit.util.LifeDialogues.pick(persona,
                com.mcstudio.weaponspirit.util.LifeDialogues.Cat.EVOLVE_HINT, player.getRandom(),
                com.mcstudio.weaponspirit.util.LifeHelper.kills(weapon));
        if (hint == null || hint.isEmpty()) {
            hint = com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.176.0");
        }
        player.sendSystemMessage(Component.literal("「" + name + "」 ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.format(java.util.Locale.ROOT, hint,
                                offer.epic() ? com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.180.0") : "", rerolls))
                        .withStyle(persona.color())));
        player.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.182.0"))
                .withStyle(ChatFormatting.DARK_GRAY));
        for (int i = 0; i < offer.options().size(); i++) {
            PerkSet.Instance instance = offer.options().get(i);
            String label = " [" + (i + 1) + "] " + PerkText.name(instance) + " · " + PerkText.rarity(instance)
                    + " — " + PerkText.describe(instance);
            MutableComponent line = Component.literal(label)
                    .withStyle(Style.EMPTY.withColor(PerkText.color(instance))
                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/spiritevo pick " + (i + 1)))
                            .withUnderlined(true));
            player.sendSystemMessage(line);
        }
        player.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.194.0") + rerolls + "）]")
                .withStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withUnderlined(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/spiritevo reroll"))));
    }

    public static boolean reroll(ServerPlayer player) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        Offer offer = OFFERS.get(player.getUUID());
        if (offer == null || !offer.weaponId().equals(LifeHelper.weaponIdOrNull(player.getMainHandItem()))) {
            return false;
        }
        ItemStack weapon = findWeapon(player, offer.weaponId());
        if (weapon == null) {
            OFFERS.remove(player.getUUID());
            return false;
        }
        if (!offer.weaponId().equals(LifeHelper.weaponIdOrNull(player.getMainHandItem()))) return false;
        int bank = PerkSet.getInt(weapon, PerkSet.TAG_REROLLS);
        if (bank <= 0) {
            player.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.211.0")).withStyle(ChatFormatting.RED));
            return false;
        }
        PerkSet.setInt(weapon, PerkSet.TAG_REROLLS, bank - 1);
        // 重掷：刷新同一组选项，**不再补次数**（之前这里会 +3，导致越重置越多）
        open(player, weapon, offer.epic(), false);
        return true;
    }

    public static boolean pick(ServerPlayer player, int index) {
        com.mcstudio.weaponspirit.util.WsText.setContext(player);
        Offer offer = OFFERS.get(player.getUUID());
        if (offer == null) {
            player.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.222.0")).withStyle(ChatFormatting.RED));
            return false;
        }
        ItemStack weapon = findWeapon(player, offer.weaponId());
        if (weapon == null) {
            OFFERS.remove(player.getUUID());
            player.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.228.0")).withStyle(ChatFormatting.RED));
            return false;
        }
        if (!offer.weaponId().equals(LifeHelper.weaponIdOrNull(player.getMainHandItem()))) return false;
        if (index < 1 || index > offer.options().size()) {
            player.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.232.0")).withStyle(ChatFormatting.RED));
            return false;
        }
        PerkSet.Instance chosen = offer.options().get(index - 1);
        PerkSet.add(weapon, chosen.perk(), chosen.value());
        SevenVirtues.syncDiligenceDurability(weapon);
        if (chosen.perk() == Perk.VIRTUE_CHASTITY && LifeHelper.owner(weapon) == null) {
            LifeHelper.setOwner(weapon, player.getUUID(), player.getName().getString());
        }
        /*
         * 「命运偏爱」是一次性的：它让**这一次**选择多一个选项（且数值更好），
         * 选完就消耗掉，不能一直白嫖第 4 个选项（用户报的 bug）。
         */
        if (offer.fate()) {
            PerkSet.removeOne(weapon, Perk.FATE);
        }
        if (offer.epic()) {
            PerkSet.setInt(weapon, PerkSet.TAG_EPIC_TOKENS,
                    Math.max(0, PerkSet.getInt(weapon, PerkSet.TAG_EPIC_TOKENS) - 1));
        } else {
            PerkSet.setInt(weapon, PerkSet.TAG_TOKENS,
                    Math.max(0, PerkSet.getInt(weapon, PerkSet.TAG_TOKENS) - 1));
        }
        OFFERS.remove(player.getUUID());
        applyAttackSpeed(player, weapon);
        LifeEvents.forceSpeak(player, weapon, LifeDialogues.Cat.EVOLVE,
                PerkText.name(chosen), PerkText.describe(chosen));
        player.sendSystemMessage(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.255.0") + PerkText.name(chosen) + " · " + PerkText.rarity(chosen))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tryOffer(player, weapon);
        return true;
    }

    public static void forget(UUID playerId) {
        OFFERS.remove(playerId);
    }

    // ------------------------------------------------------------------ 属性

    /** 进攻速度词条：每次词条变化 / 每秒刷新一次，幂等。 */
    public static void applyAttackSpeed(ServerPlayer player, ItemStack weapon) {
        // 怠惰之罪：完全不吃攻速加成（改用蓄势）
        double haste = weapon == null || PerkSet.hasSin(weapon, Perk.SIN_SLOTH)
                ? 0.0D
                : Math.min(0.6D, PerkSet.total(weapon, Perk.HASTE));
        AttributeInstance instance = player.getAttribute(Attributes.ATTACK_SPEED);
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(HASTE_ID);
        if (haste <= 0.0D) {
            if (existing != null) {
                instance.removeModifier(HASTE_ID);
            }
            return;
        }
        if (existing != null && Math.abs(existing.getAmount() - haste) < 1.0E-4D) {
            return;
        }
        if (existing != null) {
            instance.removeModifier(HASTE_ID);
        }
        instance.addTransientModifier(new AttributeModifier(HASTE_ID, "life_perk_haste", haste,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    public static ItemStack findWeapon(ServerPlayer player, UUID weaponId) {
        if (weaponId == null) return null;
        for (ItemStack stack : player.getInventory().items) {
            if (weaponId.equals(LifeHelper.weaponIdOrNull(stack)) && LifeHelper.isLifeWeapon(stack)) {
                return stack;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (weaponId.equals(LifeHelper.weaponIdOrNull(stack)) && LifeHelper.isLifeWeapon(stack)) {
                return stack;
            }
        }
        return null;
    }

    /** 词条文本（名字 / 稀有度 / 效果说明 / 颜色）。 */
    public static final class PerkText {
        private PerkText() {
        }

        public static String name(PerkSet.Instance instance) {
            return Component.translatable("perk." + LifeEnchant.MOD_ID + "." + instance.key()).getString();
        }

        /** 带「染血」状态的武器上，朗基努斯之枪显示成进化后的名字。 */
        public static String name(PerkSet.Instance instance, ItemStack weapon) {
            if (instance.perk() == com.mcstudio.weaponspirit.evolution.Perk.LONGINUS
                    && com.mcstudio.weaponspirit.util.LifeHelper.hasBloodLonginus(weapon)) {
                return Component.translatable("tooltip." + LifeEnchant.MOD_ID + ".blood_longinus").getString();
            }
            return name(instance);
        }

        public static String rarity(PerkSet.Instance instance) {
            return Component.translatable("perk_rarity." + LifeEnchant.MOD_ID + "." + instance.rarity().key()).getString();
        }

        public static ChatFormatting color(PerkSet.Instance instance) {
            return switch (instance.rarity()) {
                case COMMON -> ChatFormatting.WHITE;
                case RARE -> ChatFormatting.AQUA;
                case EPIC -> ChatFormatting.LIGHT_PURPLE;
                case LEGENDARY -> ChatFormatting.GOLD;
            };
        }

        public static String describe(PerkSet.Instance instance) {
            double v = instance.value();
            String pct = String.format(Locale.ROOT, "%.1f%%", v * 100.0D);
            return switch (instance.perk()) {
                case VOID_EDGE, VOID_ARROW -> pct + " 伤害转为虚空伤害";
                case EXECUTE -> "对生命低于 30% 的目标 +" + pct + " 伤害";
                case CRIT -> "跳劈暴击伤害 +" + pct;
                case CRIT_ARROW -> pct + " 概率射出双倍伤害的箭";
                case HASTE -> "+" + pct + " 攻击速度";
                case FRENZY_COOLDOWN -> "狂热冷却 -" + pct;
                case FRENZY_POWER -> "狂热攻击/攻速加成 +" + pct;
                case FRENZY_THRESHOLD -> "狂热所需击杀 -" + pct;
                case SWEEP -> "横扫继承 " + pct + " 的加成伤害";
                case BLOODTHIRST -> "每次击杀回复 " + String.format(Locale.ROOT, "%.1f", v) + " 点生命";
                case PIERCE -> "箭矢额外穿透 " + (int) Math.round(v) + " 个目标";
                case RAPID -> "+" + pct + " 箭矢初速";
                case MARKSMAN -> "远距离最多 +" + pct + " 箭矢伤害";
                case QUICK_DRAW -> "拉弓速度 +" + pct;
                case PENETRATE -> "命中后削减敌人 "
                        + String.format(Locale.ROOT, "%.2f", v) + com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.355.1");
                case FATE -> "下一次进化多一个选项、数值更好；选完即消耗";
                case ULT_COST -> "大招耐久消耗 -" + pct;
                case ULT_CD -> "大招冷却 -" + pct;
                case GUARD -> "手持时受到伤害 -" + pct;
                case TOUGHNESS -> "耐久耗尽时有 " + pct + " 概率不碎（等效 +耐久）";
                case REACH -> "攻击距离 +" + pct;
                case ELBOW -> "拿弓近战时额外击退 +" + pct + "（乘积叠加）";
                case GIANT_SLAYER -> "附加目标最大生命 " + pct + " 的伤害";
                case FEAST -> "击杀后按目标最大生命回复饱食度（" + pct + "）";
                case LOW_GRAVITY -> "箭矢受到的重力 -" + pct;
                case NO_DRAG -> "箭矢受到的空气/水阻力 -" + pct;
                case SWIFT -> "箭矢初速 +" + pct + "，下坠 -" + pct;
                case SWORD_WAVE -> "挥砍打出剑气，造成 " + pct + " 攻击力的范围伤害";
                case EXPLOSIVE_ARROW -> "箭矢落点爆炸，造成 " + pct + " 攻击力的范围伤害";
                case SOUL_SNATCH -> "命中时清空敌人 AI "
                        + String.format(Locale.ROOT, "%.1f", v) + com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.371.1");
                case BYPASS_LIMIT -> "被限伤时把 " + pct + " 的伤害转为强制扣血";
                case KILL_AURA -> "手持时自动攻击附近生物 / 自动发射锁头箭";
                case LONGINUS -> "伤害的 " + pct + " 会削减目标生命上限，归零即死";
                case BLOCK -> "格挡：每次受击减伤 "
                        + String.format(Locale.ROOT, "%.1f", v) + com.mcstudio.weaponspirit.util.WsText.get("ui.EvolutionManager.376.1");
                case ENDER_HUNTER -> "弹射物命中末影人时不再触发末影闪避（只能靠弓近战击杀末影人获得）";
                // ---- 七大罪（传说 · 唯一 · 千杀后 · 仅傲娇/病娇） ----
                case VIRTUE_CHASTITY -> SevenVirtues.describe(Perk.VIRTUE_CHASTITY);
                case VIRTUE_TEMPERANCE -> SevenVirtues.describe(Perk.VIRTUE_TEMPERANCE);
                case VIRTUE_CHARITY -> SevenVirtues.describe(Perk.VIRTUE_CHARITY);
                case VIRTUE_DILIGENCE -> SevenVirtues.describe(Perk.VIRTUE_DILIGENCE);
                case VIRTUE_KINDNESS -> SevenVirtues.describe(Perk.VIRTUE_KINDNESS);
                case VIRTUE_PATIENCE -> SevenVirtues.describe(Perk.VIRTUE_PATIENCE);
                case VIRTUE_HUMILITY -> SevenVirtues.describe(Perk.VIRTUE_HUMILITY);
                case SIN_ENVY -> "对最大生命高于自己的目标追加真实伤害（最多 +50% 目标最大生命）；"
                        + "对更低的目标伤害最多 -90%";
                case SIN_GLUTTONY -> "可吞噬食物：每 10 点饱食+饱和永久 +0.1 基础攻击力；"
                        + "一天没喂会自己翻背包，翻不到食物就咬掉主人一半生命";
                case SIN_GREED -> "史诗以下的词条失效，史诗以上的词条数值翻倍（本罪与其它传说除外）";
                case SIN_LUST -> "成长速度翻倍；不拿在手上时每 10 秒掉 1 点杀敌数";
                case SIN_WRATH -> "必定暴击且暴击伤害翻倍；狂热期间每秒损失 2% 最大生命";
                case SIN_SLOTH -> "不吃攻速加成，改为握持蓄势：最多 60 秒，下一击最高 +666%";
                case SIN_PRIDE -> "免疫所有 buff 与无来源伤害；造成与承受的伤害均为真实伤害，不受任何减免";
            };
        }
    }
}
