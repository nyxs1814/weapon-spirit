package com.mcstudio.weaponspirit.util;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

/**
 * 自定义「虚空伤害」：数据包里的 damage_type + 加入 minecraft:bypasses_armor /
 * minecraft:bypasses_invulnerability 两个标签，所以无视护甲与无敌帧。
 */
public final class LifeDamageTypes {

    /** 染血的朗基努斯之枪：带全套 bypasses_* 标签，可穿透护甲/无敌/抗性/受击冷却。 */
    public static final ResourceKey<DamageType> BLOOD_LONGINUS =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    new net.minecraft.resources.ResourceLocation(LifeEnchant.MOD_ID, "blood_longinus"));

    public static final ResourceKey<DamageType> VOID =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(LifeEnchant.MOD_ID, "void"));

    private LifeDamageTypes() {
    }
}
