package com.mcstudio.weaponspirit.event;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.registry.ModItems;
import com.mcstudio.weaponspirit.registry.ModTransferStation;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 把灵体转移台的方块物品放进本模组的创造物品栏。
 *
 * <p>用事件追加而不是改 {@code ModItems.TAB.displayItems}：那个文件头写明
 * “资源生成器会重写它”，我们不碰它。</p>
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModTransferStationTab {

    private ModTransferStationTab() {
    }

    @SubscribeEvent
    public static void onBuildTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == ModItems.TAB.get()) {
            event.accept(ModTransferStation.TABLE_ITEM.get());
        }
    }
}
