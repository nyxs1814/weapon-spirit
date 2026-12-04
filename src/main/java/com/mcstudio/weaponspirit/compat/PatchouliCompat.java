package com.mcstudio.weaponspirit.compat;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/**
 * 帕秋莉手册软兼容。
 *
 * 刻意**不把 Patchouli 写进依赖**：没装的玩家照常玩，只是拿不到手册。
 * 这里用反射调用 {@code PatchouliAPI.get().getBookStack(id)}，
 * 任何异常都吞掉并返回空，保证不会因为缺前置而崩服。
 */
public final class PatchouliCompat {

    /** 手册 id 必须和 data/weapon_spirit/patchouli_books/<name>/book.json 的目录名一致。 */
    public static final ResourceLocation BOOK_ID =
            new ResourceLocation(LifeEnchant.MOD_ID, "weapon_guide");

    private static boolean reflectionBroken;

    private PatchouliCompat() {
    }

    public static boolean available() {
        return !reflectionBroken && ModList.get().isLoaded("patchouli");
    }

    /** 拿一本手册物品；帕秋莉不存在或反射失败时返回空栈。 */
    public static ItemStack createBook() {
        if (!available()) {
            return ItemStack.EMPTY;
        }
        try {
            Class<?> apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            Object api = apiClass.getMethod("get").invoke(null);
            Object stack = api.getClass()
                    .getMethod("getBookStack", ResourceLocation.class)
                    .invoke(api, BOOK_ID);
            return stack instanceof ItemStack itemStack ? itemStack : ItemStack.EMPTY;
        } catch (Throwable throwable) {
            reflectionBroken = true;
            LifeEnchant.LOGGER.warn("[weapon_spirit] 帕秋莉手册获取失败（将不再尝试）：{}", throwable.toString());
            return ItemStack.EMPTY;
        }
    }
}
