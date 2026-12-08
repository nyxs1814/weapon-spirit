package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.net.LifeNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 替死动画：把原版“不死图腾”的中央大图标换成真正挡刀的那把武器。
 * 服务端只发一个包，这里画 2 秒（放大-回落的弧线），跟图腾的手感对齐。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientOverlay {

    private static final int DURATION = 40;

    private static ItemStack weapon = ItemStack.EMPTY;
    private static boolean sacrificed;
    private static int ticks;

    private LifeClientOverlay() {
    }

    public static void onGuard(LifeNetwork.GuardPacket packet) {
        weapon = packet.weapon();
        sacrificed = packet.destroyed();
        ticks = DURATION;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ticks > 0) {
            ticks--;
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (ticks <= 0 || weapon.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        GuiGraphics graphics = event.getGuiGraphics();
        PoseStack pose = graphics.pose();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();

        float elapsed = DURATION - ticks + event.getPartialTick();
        float progress = Mth.clamp(elapsed / DURATION, 0.0F, 1.0F);
        float pulse = (float) Math.sin(Math.PI * progress);
        float scale = 1.0F + 3.2F * pulse;

        pose.pushPose();
        pose.translate(width / 2.0D, height / 2.0D, 120.0D);
        pose.scale(scale, scale, 1.0F);
        pose.translate(-8.0D, -8.0D, 0.0D);
        graphics.renderItem(weapon, 0, 0);
        pose.popPose();

        if (sacrificed) {
            String text = com.mcstudio.weaponspirit.util.WsText.get("ui.LifeClientOverlay.69.0");
            int alpha = (int) ((1.0F - 0.6F * progress) * 255.0F);
            graphics.drawString(minecraft.font, text, (width - minecraft.font.width(text)) / 2,
                    height / 2 + 44, (alpha << 24) | 0xFF5555, true);
        }
    }
}
