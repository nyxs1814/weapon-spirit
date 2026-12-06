package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.net.LifeNetwork;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 客户端每 tick 检查大招按键，按下就把请求发给服务端结算。 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientTicks {

    private LifeClientTicks() {
    }

    static {
        // 服务端只发数据，客户端自己决定怎么画（服务端不会加载 Screen）
        LifeNetwork.panelOpener = data -> {
            // 面板里关掉屏幕特效后，客户端立刻按这个标记跳过渲染
            com.mcstudio.weaponspirit.client.LifeClientScreenFx.setAllowed(data.screenFxOn());
            net.minecraft.client.Minecraft.getInstance().setScreen(
                new LifePanelScreen(data.kills(), data.stage(), data.stageName(), data.level(),
                        data.points(), data.tokens(), data.personaOrdinal(),
                        data.terrainOn(), data.chatMult(), data.screenFxOn(), data.bloodFxOn(),
                        data.perks().stream().map(r -> new LifePanelScreen.PerkRow(
                                r.id(), r.name(), r.value(), r.stacks(), r.enabled(), r.rarity())).toList(),
                        data.offers().stream().map(o -> new LifePanelScreen.OfferRow(
                                o.name(), o.detail(), o.rarity())).toList()));
        };
    }

    /**
     * 左键点空（没打到实体）：原版这条事件**只在客户端触发**，所以要把“我挥了一下”发给服务端，
     * 由服务端判断词条「剑气」是否生效。命中实体的挥砍仍然走 AttackEntityEvent，不会重复。
     */
    @SubscribeEvent
    public static void onLeftClickEmpty(net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty event) {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (com.mcstudio.weaponspirit.util.LifeHelper.isLifeWeapon(player.getMainHandItem())) {
            LifeNetwork.sendSwing();
        }
    }

    private static boolean lastAttackHeld;
    private static int holdHeartbeat;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (LifeKeybinds.ULTIMATE.consumeClick()) {
            LifeNetwork.sendUltimateRequest();
            LifeClientWorldFx.beginCharge();
        }
        while (LifeKeybinds.RAPID_FIRE.consumeClick()) {
            LifeNetwork.sendToggle("rapid");
        }
        while (LifeKeybinds.PANEL.consumeClick()) {
            LifeNetwork.sendPanelRequest();
        }
        // 左键按住状态：变化时立刻发，按住期间每 10 tick 续一次心跳（服务端据此判断“长按中”）
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        boolean held = minecraft.options.keyAttack.isDown();
        if (held != lastAttackHeld) {
            lastAttackHeld = held;
            holdHeartbeat = 0;
            LifeNetwork.sendHold(held);
        } else if (held && ++holdHeartbeat >= 10) {
            holdHeartbeat = 0;
            LifeNetwork.sendHold(true);
        }
    }
}
