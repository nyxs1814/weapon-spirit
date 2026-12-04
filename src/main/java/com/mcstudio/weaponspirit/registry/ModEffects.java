package com.mcstudio.weaponspirit.registry;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 本模组的状态效果。 */
public final class ModEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, LifeEnchant.MOD_ID);

    /**
     * 灵魂饱满：每秒清理一次身上的负面效果（由 LifeEvents 的每秒 tick 执行）。
     * 吃下灵魂精粹获得，持续 300 秒。
     */
    public static final RegistryObject<MobEffect> SOUL_FULL =
            EFFECTS.register("soul_full", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x8E6BFF) {
            });

    private ModEffects() {
    }

    public static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
        EFFECTS.register(bus);
    }
}