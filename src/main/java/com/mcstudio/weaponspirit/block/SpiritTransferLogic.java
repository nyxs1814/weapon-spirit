package com.mcstudio.weaponspirit.block;

import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.util.LifeHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 灵体转移的**纯逻辑**（不碰世界、不碰 GUI），便于单测与 GameTest。
 *
 * <p>规则：把左武器（源）的**全部附魔**与**全部器灵数据**绑到右武器（目标）上，
 * 然后把左武器清成普通空武器；媒介消耗 1 颗灵魂精粹，「人性」不消耗。</p>
 */
public final class SpiritTransferLogic {

    /** 转移失败的原因（对应语言键 {@code msg.weapon_spirit.transfer.<id>}）。 */
    public enum Result {
        OK("ok"),
        NO_SOURCE("no_source"),
        NO_TARGET("no_target"),
        TARGET_AWAKE("target_awake"),
        SAME_WEAPON("same_weapon"),
        NO_MEDIUM("no_medium");

        private final String id;

        Result(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        public boolean ok() {
            return this == OK;
        }

        public String messageKey() {
            return "msg.weapon_spirit.transfer." + id;
        }
    }

    /** 器灵数据统一前缀：搬移与清空都按这个前缀整片处理，新增词条也不会漏。 */
    public static final String TAG_PREFIX = "life_";

    private SpiritTransferLogic() {
    }

    /** 只校验，不改动任何东西。 */
    public static Result validate(ItemStack source, ItemStack target, ItemStack medium) {
        if (source.isEmpty() || !LifeHelper.isLifeWeapon(source)) {
            return Result.NO_SOURCE;
        }
        if (target.isEmpty() || !LifeHelper.isWeaponLike(target)) {
            return Result.NO_TARGET;
        }
        if (LifeHelper.isAwakened(target)) {
            return Result.TARGET_AWAKE;
        }
        if (LifeHelper.sameWeapon(source, target)) {
            return Result.SAME_WEAPON;
        }
        if (!hasMedium(medium)) {
            return Result.NO_MEDIUM;
        }
        return Result.OK;
    }

    /** 槽 C 是否放对了东西（灵魂精粹 / 人性）。 */
    public static boolean hasMedium(ItemStack medium) {
        return !medium.isEmpty()
                && (medium.is(ModItems.SOUL_ESSENCE.get()) || medium.is(ModItems.HUMANITY.get()));
    }

    /** 媒介是否需要被消耗：人性不消耗。 */
    public static boolean consumesMedium(ItemStack medium) {
        return !medium.isEmpty() && medium.is(ModItems.SOUL_ESSENCE.get());
    }

    /** 把源武器的器灵数据 + 附魔搬到目标武器上，**原地修改** target，返回新的目标栈。 */
    public static ItemStack applyTransfer(ItemStack source, ItemStack target) {
        ItemStack result = target.copy();

        // 1) 器灵数据：源武器所有 life_ 开头的键整体搬过去（含 life_id，回手/成就/残片还原才认人）
        CompoundTag srcTag = source.getTag();
        if (srcTag != null) {
            CompoundTag dstTag = result.getOrCreateTag();
            for (String key : java.util.List.copyOf(srcTag.getAllKeys())) {
                if (key.startsWith(TAG_PREFIX)) {
                    dstTag.put(key, srcTag.get(key).copy());
                }
            }
        }

        // 2) 附魔：并集取高等级
        Map<Enchantment, Integer> merged = new LinkedHashMap<>(EnchantmentHelper.getEnchantments(result));
        for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(source).entrySet()) {
            merged.merge(entry.getKey(), entry.getValue(), Math::max);
        }
        EnchantmentHelper.setEnchantments(merged, result);
        return result;
    }

    /** 把源武器清成普通空武器：器灵数据与附魔全部清掉（不销毁物品本身）。 */
    public static void stripSource(ItemStack source) {
        CompoundTag tag = source.getTag();
        if (tag != null) {
            for (String key : java.util.List.copyOf(tag.getAllKeys())) {
                if (key.startsWith(TAG_PREFIX)) {
                    tag.remove(key);
                }
            }
            if (tag.isEmpty()) {
                source.setTag(null);
            }
        }
        EnchantmentHelper.setEnchantments(Map.of(), source);
    }

    /** 便于调试：把器灵数据键名列表出来（测试断言用）。 */
    public static java.util.List<String> lifeKeys(ItemStack stack) {
        java.util.List<String> keys = new java.util.ArrayList<>();
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return keys;
        }
        for (String key : tag.getAllKeys()) {
            if (key.startsWith(TAG_PREFIX)) {
                keys.add(key);
            }
        }
        java.util.Collections.sort(keys);
        return keys;
    }
}
