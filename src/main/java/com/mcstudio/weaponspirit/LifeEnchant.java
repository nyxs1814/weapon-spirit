package com.mcstudio.weaponspirit;

import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.enchant.ModEnchantments;
import com.mcstudio.weaponspirit.net.LifeNetwork;
import com.mcstudio.weaponspirit.registry.ModBlocks;
import com.mcstudio.weaponspirit.registry.ModEffects;
import com.mcstudio.weaponspirit.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * 生命附魔（Vessel Spirit）
 *
 * 设计要点见 README.md。这里只做装配：配置 + 物品 + 附魔 + 网络通道。
 */
@Mod(LifeEnchant.MOD_ID)
public class LifeEnchant {
    public static final String MOD_ID = "weapon_spirit";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LifeEnchant() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, LifeConfig.SPEC, "weapon_spirit-common.toml");
        ModItems.register(modBus);
        ModBlocks.register(modBus);
        com.mcstudio.weaponspirit.registry.ModTransferStation.register(modBus); // 灵体转移台（第 55 期新增，独立注册表）
        ModEffects.register(modBus);
        ModEnchantments.ENCHANTMENTS.register(modBus);
        LifeNetwork.register();
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("[{}] 生命附魔已加载", MOD_ID);
    }
}
