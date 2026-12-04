package com.mcstudio.weaponspirit.enchant;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, LifeEnchant.MOD_ID);

    /** 「生命」附魔，最高 2 级。 */
    public static final RegistryObject<Enchantment> LIFE =
            ENCHANTMENTS.register("life", LifeEnchantment::new);

    /**
     * 「忠诚」**就是原版附魔** {@code minecraft:loyalty}，这里不再注册同名自定义附魔。
     *
     * 之前注册了一个自定义的 `weapon_spirit:loyalty`，名字也叫「忠诚」，
     * 结果和原版忠诚撞名、还多出一套独立数值（用户报的问题）。
     * 现在的做法：
     *  - 回流判定读原版忠诚（见 {@code LoyaltyHandler#hasLoyalty}）；
     *  - 「生命 + 原版忠诚」的武器通过铁砧把原版忠诚敲到剑/弓上（原版只允许三叉戟，
     *    这一条由 {@code LifeEvents#onAnvil} 自己产出结果来绕开限制）；
     *  - 老存档里 `weapon_spirit:loyalty` 的 NBT 会被一次性迁移成 `minecraft:loyalty`。
     */
    public static final java.util.function.Supplier<Enchantment> LOYALTY = () -> Enchantments.LOYALTY;

    private ModEnchantments() {
    }
}
