package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 把客户端的界面语言上报给服务端。
 *
 * <p>为什么不用服务端的 {@code ServerPlayer#getLanguage()}：死亡重生会换一个新的 ServerPlayer，
 * 那个字段会回到默认值 {@code en_us}，中文玩家重生后就被切成英文。这里改成
 * <b>客户端主动说、服务端自己记</b>：进世界时报一次，之后语言一变再报。</p>
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientLanguage {

    /** 已经报上去的语言码，避免重复发包。 */
    private static String sent;
    /** 每隔多少 tick 检查一次语言有没有变（切换语言会触发资源重载，没有专门事件）。 */
    private static final int CHECK_INTERVAL = 40;
    private static int ticks;

    private LifeClientLanguage() {
    }

    /** 当前客户端的语言码，如 {@code zh_cn} / {@code en_us}。 */
    public static String currentCode() {
        var minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getLanguageManager() == null) {
            return "en_us";
        }
        return minecraft.getLanguageManager().getSelected();
    }

    private static void report() {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        String code = currentCode();
        if (code.equals(sent)) {
            return;
        }
        sent = code;
        com.mcstudio.weaponspirit.net.LifeNetwork.sendLanguage(code);
    }

    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        sent = null;          // 新连接：强制重报一次
        report();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (++ticks % CHECK_INTERVAL != 0) {
            return;
        }
        report();
    }
}
