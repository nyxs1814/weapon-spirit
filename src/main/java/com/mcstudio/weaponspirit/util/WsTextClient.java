package com.mcstudio.weaponspirit.util;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 客户端语言读取（单独放一个类，服务端永远不会加载它，避免 NoClassDefFoundError）。
 */
@OnlyIn(Dist.CLIENT)
final class WsTextClient {

    private WsTextClient() {
    }

    static WsText.Lang clientLang() {
        var minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getLanguageManager() == null) {
            return WsText.Lang.ZH;
        }
        return WsText.ofCode(minecraft.getLanguageManager().getSelected());
    }
}
