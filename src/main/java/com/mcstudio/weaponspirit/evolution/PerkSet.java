package com.mcstudio.weaponspirit.evolution;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 词条在武器 NBT 里的存取与掷取。稀有度由数值高低决定，不额外抽稀有度。
 */
public final class PerkSet {

    public static final String TAG_PERKS = "life_perks";
    public static final String TAG_TOKENS = "life_evo_tokens";
    public static final String TAG_EPIC_TOKENS = "life_evo_epic_tokens";
    public static final String TAG_MILESTONES = "life_evo_milestones";
    public static final String TAG_STAGE = "life_evo_stage";
    public static final String TAG_REROLLS = "life_rerolls";
    /** 被玩家在面板里关掉的词条 id 列表。 */
    public static final String TAG_DISABLED = "life_perk_off";

    private PerkSet() {
    }

    public record Instance(Perk perk, double value) {
        public Perk.Rarity rarity() {
            return rarityOf(perk, value);
        }

        public String key() {
            return perk.id();
        }
    }

    /** 数值在词条区间里的位置 → 稀有度（用极小容差避免取整后掉档）。 */
    public static Perk.Rarity rarityOf(Perk perk, double value) {
        double span = perk.max() - perk.min();
        double t = span <= 0.0D ? 1.0D : Mth.clamp((value - perk.min()) / span, 0.0D, 1.0D);
        final double eps = 1.0E-6D;
        if (t < 0.35D - eps) {
            return Perk.Rarity.COMMON;
        }
        if (t < 0.70D - eps) {
            return Perk.Rarity.RARE;
        }
        if (t < 0.92D - eps) {
            return Perk.Rarity.EPIC;
        }
        return Perk.Rarity.LEGENDARY;
    }

    public static List<Instance> list(ItemStack stack) {
        List<Instance> result = new ArrayList<>();
        if (!stack.hasTag() || !stack.getTag().contains(TAG_PERKS, Tag.TAG_LIST)) {
            return result;
        }
        ListTag tags = stack.getTag().getList(TAG_PERKS, Tag.TAG_COMPOUND);
        for (int i = 0; i < tags.size(); i++) {
            CompoundTag entry = tags.getCompound(i);
            Perk perk = Perk.byId(entry.getString("id"));
            if (perk != null) {
                result.add(new Instance(perk, entry.getDouble("v")));
            }
        }
        return result;
    }

    /**
     * 同名词条可以叠加，取总和。
     *
     * <p>「贪婪之罪」在这里统一结算：持有该罪时，
     * <b>史诗以下的词条一律失效</b>，史诗及以上的词条数值翻倍；
     * 七大罪自身与其它传说词条（朗基努斯、杀戮光环……）不享受翻倍。</p>
     */
    public static double total(ItemStack stack, Perk perk) {
        if (!isEnabled(stack, perk)) return 0.0D;
        boolean greedy = perk != Perk.SIN_GREED && hasSin(stack, Perk.SIN_GREED);
        double sum = 0.0D;
        for (Instance instance : list(stack)) {
            if (instance.perk() != perk) {
                continue;
            }
            if (greedy && doubledByGreed(perk)) {
                // 普通词条：史诗以下失效，史诗以上翻倍
                Perk.Rarity rarity = instance.rarity();
                if (rarity == Perk.Rarity.COMMON || rarity == Perk.Rarity.RARE) {
                    continue;
                }
                sum += instance.value() * 2.0D;
                continue;
            }
            // 传说词条与七大罪自身：既不失灵也不翻倍，按原值结算
            sum += instance.value();
        }
        return sum;
    }

    /** 贪婪翻倍只作用于“普通词条”，传说/七大罪例外。 */
    private static boolean doubledByGreed(Perk perk) {
        return !perk.legendary() && !perk.sin();
    }

    /** 这把武器是否带着某一罪（不看数值，只看有没有）。 */
    public static boolean hasSin(ItemStack stack, Perk sin) {
        if (!isEnabled(stack, sin)) return false;
        for (Instance instance : list(stack)) {
            if (instance.perk() == sin && isEnabled(stack, sin)) {
                return true;
            }
        }
        return false;
    }

    /** 是否带任意一罪。 */
    public static boolean hasAnySin(ItemStack stack) {
        for (Perk sin : Perk.sins()) {
            if (hasSin(stack, sin)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 乘积型叠加：{@code 1 - Π(1 - vᵢ)}。
     *
     * 用于「容易超出上限」的词条（免伤、伤害比例继承、虚空化、触及距离…）：
     * 选 50% 一次是 50%，第二次是 75%，第三次 87.5% —— 永远逼近 100% 但到不了，
     * 天然自带软上限，同时削弱了「重复选同一条词条」的收益。
     */
    public static double multiplicative(ItemStack stack, Perk perk) {
        if (!isEnabled(stack, perk)) return 0.0D;
        boolean greedy = hasSin(stack, Perk.SIN_GREED) && doubledByGreed(perk);
        double remain = 1.0D;
        for (Instance instance : list(stack)) {
            if (instance.perk() == perk) {
                if (greedy && (instance.rarity() == Perk.Rarity.COMMON
                        || instance.rarity() == Perk.Rarity.RARE)) continue;
                double value = instance.value() * (greedy ? 2.0D : 1.0D);
                remain *= 1.0D - Mth.clamp(value, 0.0D, 0.99D);
            }
        }
        return 1.0D - remain;
    }

    /** 大招相关词条：万杀解锁大招之后才进池子。 */
    public static boolean ultimateOnly(Perk perk) {
        return perk == Perk.ULT_COST || perk == Perk.ULT_CD;
    }

    /** 只能通过特殊条件获得的词条：永远不进抽奖池。 */
    public static boolean hiddenPerk(Perk perk) {
        return perk == Perk.ENDER_HUNTER;
    }

    /** 某个词条当前是否启用（面板里可以单独关掉，比如虚空伤害对某些模组怪无效时）。 */
    public static boolean isEnabled(ItemStack stack, Perk perk) {
        if (!stack.hasTag() || !stack.getTag().contains(TAG_DISABLED, Tag.TAG_LIST)) {
            return true;
        }
        ListTag off = stack.getTag().getList(TAG_DISABLED, Tag.TAG_STRING);
        for (int i = 0; i < off.size(); i++) {
            if (perk.id().equals(off.getString(i))) {
                return false;
            }
        }
        return true;
    }

    /** 切换启用状态，返回切换后的状态。 */
    public static boolean toggle(ItemStack stack, Perk perk) {
        boolean nowEnabled = !isEnabled(stack, perk);
        ListTag off = stack.hasTag() && stack.getTag().contains(TAG_DISABLED, Tag.TAG_LIST)
                ? stack.getTag().getList(TAG_DISABLED, Tag.TAG_STRING)
                : new ListTag();
        ListTag next = new ListTag();
        for (int i = 0; i < off.size(); i++) {
            String id = off.getString(i);
            if (!perk.id().equals(id)) {
                next.add(net.minecraft.nbt.StringTag.valueOf(id));
            }
        }
        if (!nowEnabled) {
            next.add(net.minecraft.nbt.StringTag.valueOf(perk.id()));
        }
        stack.getOrCreateTag().put(TAG_DISABLED, next);
        return nowEnabled;
    }

    public static int stacks(ItemStack stack, Perk perk) {        int count = 0;
        for (Instance instance : list(stack)) {
            if (instance.perk() == perk) {
                count++;
            }
        }
        return count;
    }

    public static void add(ItemStack stack, Perk perk, double value) {
        CompoundTag tag = stack.getOrCreateTag();
        ListTag tags = tag.contains(TAG_PERKS, Tag.TAG_LIST)
                ? tag.getList(TAG_PERKS, Tag.TAG_COMPOUND)
                : new ListTag();
        CompoundTag entry = new CompoundTag();
        entry.putString("id", perk.id());
        entry.putDouble("v", value);
        tags.add(entry);
        tag.put(TAG_PERKS, tags);
    }

    /** 删除某个词条的全部层数。 */
    public static int remove(ItemStack stack, Perk perk) {
        List<Instance> before = list(stack);
        ListTag tags = new ListTag();
        int removed = 0;
        for (Instance instance : before) {
            if (instance.perk() == perk) {
                removed++;
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putString("id", instance.perk().id());
            entry.putDouble("v", instance.value());
            tags.add(entry);
        }
        if (stack.getTag() != null) {
            stack.getTag().put(TAG_PERKS, tags);
        }
        return removed;
    }

    /** 只删掉**一层**（用于「命运偏爱」这类一次性词条）。返回是否真的删掉了。 */
    public static boolean removeOne(ItemStack stack, Perk perk) {
        List<Instance> before = list(stack);
        ListTag tags = new ListTag();
        boolean removed = false;
        for (Instance instance : before) {
            if (!removed && instance.perk() == perk) {
                removed = true;
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putString("id", instance.perk().id());
            entry.putDouble("v", instance.value());
            tags.add(entry);
        }
        if (removed && stack.getTag() != null) {
            stack.getTag().put(TAG_PERKS, tags);
        }
        return removed;
    }

    /** 把某个词条的总数值设成指定值（保留一层）。 */
    public static void set(ItemStack stack, Perk perk, double value) {
        remove(stack, perk);
        add(stack, perk, Math.max(perk.min(), Math.min(perk.max(), value)));
    }

    public static int getInt(ItemStack stack, String key) {
        return stack.hasTag() ? stack.getTag().getInt(key) : 0;
    }

    public static void setInt(ItemStack stack, String key, int value) {
        stack.getOrCreateTag().putInt(key, Math.max(0, value));
    }

    /** 掷一个词条：偏向低值（越稀有越难出）；fateBoost 时掷两次取高。 */
    public static Instance roll(Perk perk, RandomSource random, boolean fateBoost) {
        return roll(perk, random, fateBoost, Perk.Rarity.COMMON);
    }

    /** minRarity 给「史诗保底」用：数值直接从该稀有度的区间里取。 */
    public static Instance roll(Perk perk, RandomSource random, boolean fateBoost, Perk.Rarity minRarity) {
        double value = rollValue(perk, random, minRarity);
        if (fateBoost) {
            value = Math.max(value, rollValue(perk, random, minRarity));
        }
        // 取整 / 整数化之后可能刚好掉到下一档，这里再兜一次底
        value = Math.max(value, floorFor(perk, minRarity));
        return new Instance(perk, value);
    }

    /** 某稀有度对应的最低数值（取整后向上取，保证不会再掉档）。 */
    private static double floorFor(Perk perk, Perk.Rarity minRarity) {
        double t = switch (minRarity) {
            case RARE -> 0.35D;
            case EPIC -> 0.70D;
            case LEGENDARY -> 0.92D;
            default -> 0.0D;
        };
        double raw = perk.min() + (perk.max() - perk.min()) * t;
        if (perk == Perk.PIERCE) {
            return Math.min(perk.max(), Math.ceil(raw));
        }
        return Math.min(perk.max(), Math.ceil(raw * 1000.0D) / 1000.0D);
    }

    private static double rollValue(Perk perk, RandomSource random, Perk.Rarity minRarity) {
        double lo = switch (minRarity) {
            case RARE -> 0.35D;
            case EPIC -> 0.70D;
            case LEGENDARY -> 0.92D;
            default -> 0.0D;
        };
        // 普通选择仍然偏袒低值（越稀有越难出）；史诗保底则在 [lo, 1] 里均匀取
        double t = minRarity == Perk.Rarity.COMMON
                ? Math.pow(random.nextDouble(), 2.2D)
                : lo + (1.0D - lo) * random.nextDouble();
        double value = perk.min() + (perk.max() - perk.min()) * t;
        if (perk == Perk.PIERCE) {
            value = Math.round(value);
        } else {
            value = Math.round(value * 1000.0D) / 1000.0D;
        }
        return value;
    }

    /** 从对应池子里抽 n 个不重复词条。 */
    public static List<Instance> rollOptions(int count, boolean bow, RandomSource random, boolean fateBoost) {
        return rollOptions(count, bow, random, fateBoost, Perk.Rarity.COMMON);
    }

    public static List<Instance> rollOptions(int count, boolean bow, RandomSource random, boolean fateBoost,
                                             Perk.Rarity minRarity) {
        return rollOptions(count, bow, random, fateBoost, minRarity, false);
    }

    /**
     * @param ultimateUnlocked 是否已经解锁大招（万杀）。为 false 时，大招专属词条（节能 / 回响）不进池子。
     */
    public static List<Instance> rollOptions(int count, boolean bow, RandomSource random, boolean fateBoost,
                                             Perk.Rarity minRarity, boolean ultimateUnlocked) {
        return rollOptions(count, bow, random, fateBoost, minRarity, ultimateUnlocked, java.util.Set.of());
    }

    /**
     * @param excluded 这把武器**不可能刷到**的词条（例如三叉戟没有横扫机制 → 排除 {@link Perk#SWEEP}）。
     */
    public static List<Instance> rollOptions(int count, boolean bow, RandomSource random, boolean fateBoost,
                                             Perk.Rarity minRarity, boolean ultimateUnlocked,
                                             java.util.Set<Perk> excluded) {
        List<Perk> pool = new ArrayList<>();
        for (Perk perk : Perk.values()) {
            if (!perk.fits(bow) || perk.legendary()) {
                continue;
            }
            if (excluded.contains(perk)) {
                continue;
            }
            if (!ultimateUnlocked && ultimateOnly(perk)) {
                continue; // 还没解锁大招，别刷「节能 / 回响」这种用不上的词条
            }
            if (hiddenPerk(perk)) {
                continue; // 末影猎杀者只能靠击杀末影人拿到
            }
            pool.add(perk);
        }
        List<Instance> options = new ArrayList<>();
        while (options.size() < count && !pool.isEmpty()) {
            Perk picked = pool.remove(random.nextInt(pool.size()));
            options.add(roll(picked, random, fateBoost, minRarity));
        }
        // 史诗保底才有机会刷出传说词条（朗基努斯之枪只有 2%）
        if (minRarity != Perk.Rarity.COMMON && !options.isEmpty()) {
            for (Perk perk : Perk.values()) {
                if (!perk.legendary() || !perk.fits(bow)) {
                    continue;
                }
                // 传说词条同样要服从排除集：七大罪的「千杀 / 已有同一条」就是靠这里生效的
                if (excluded.contains(perk)) {
                    continue;
                }
                if (random.nextDouble() >= perk.legendChance()) {
                    continue;
                }
                Instance legendary = roll(perk, random, fateBoost, Perk.Rarity.LEGENDARY);
                options.set(random.nextInt(options.size()), legendary);
            }
        }
        return options;
    }
}
