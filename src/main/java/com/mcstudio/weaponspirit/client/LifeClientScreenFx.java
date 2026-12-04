package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 特效第 2 期：屏幕层光效。
 *
 * 每个性格一套图形：
 *  - 阳光：旋转的日轮光芒 + 暖色光晕；
 *  - 傲娇：从边缘蔓延的血色裂纹；
 *  - 高冷：斜向冰晶网格 + 冷色暗角；
 *  - 病娇：黑雾侵蚀 + 强烈暗角。
 * 另外统一加：上下色带、暗角、轻微镜头震动（ViewportEvent.ComputeCameraAngles）。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientScreenFx {

    private static final ResourceLocation WHITE = new ResourceLocation("textures/misc/white.png");

    private static LifePersona persona;
    private static long startTick;
    private static long untilTick;
    private static long ticks;
    private static boolean broken;
    private static boolean allowed = true;

    private LifeClientScreenFx() {
    }

    /** 面板里的「屏幕特效」开关会调这里。 */
    public static void setAllowed(boolean value) {
        allowed = value;
    }

    public static boolean allowed() {
        return allowed;
    }

    public static void start(int personaOrdinal, int durationTicks) {
        if (!allowed) {
            return;
        }
        LifePersona[] values = LifePersona.values();
        if (personaOrdinal < 0 || personaOrdinal >= values.length) {
            return;
        }
        persona = values[personaOrdinal];
        startTick = ticks;
        untilTick = Math.max(untilTick, ticks + durationTicks);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            ticks++;
            if (persona != null && ticks >= untilTick) {
                persona = null;
            }
        }
    }

    private static float fade() {
        return Math.min(1.0F, (untilTick - ticks) / 25.0F) * Math.min(1.0F, (ticks - startTick + 1) / 8.0F);
    }

    /** 镜头震动：按性格给一点角度抖动。 */
    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (persona == null || ticks >= untilTick || broken) {
            return;
        }
        if (com.mcstudio.weaponspirit.config.LifeConfig.fxIntensity() <= 0) {
            return;
        }
        float amp = com.mcstudio.weaponspirit.config.LifeConfig.fxIntensity() >= 2 ? 0.40F : 0.22F;
        // 用帧时间插值，避免 20Hz 的抖动
        float frame = ticks + net.minecraft.client.Minecraft.getInstance().getFrameTime();
        float t = frame * 1.7F;
        event.setYaw(event.getYaw() + (float) Math.sin(t) * amp * fade());
        event.setPitch(event.getPitch() + (float) Math.cos(t * 1.3F) * amp * 0.6F * fade());
        event.setRoll(event.getRoll() + (float) Math.sin(t * 0.7F) * amp * 0.4F * fade());
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (persona == null || ticks >= untilTick || broken) {
            return;
        }
        if (!allowed || com.mcstudio.weaponspirit.config.LifeConfig.fxIntensity() <= 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        try {
            GuiGraphics graphics = event.getGuiGraphics();
            int width = graphics.guiWidth();
            int height = graphics.guiHeight();
            float fade = fade();
            float[] rgb = tint(persona);

            // 暗角
            vignette(graphics, width, height, fade * 0.32F);
            // 上下色带（压薄：之前 6% 高的实色条在亮场景里非常刺眼）
            int band = (int) (height * 0.035F);
            int bandColor = argb(fade * 0.16F, rgb);
            graphics.fill(0, 0, width, band, bandColor);
            graphics.fill(0, height - band, width, height, bandColor);

            switch (persona) {
                case SUNNY -> sunGrade(graphics, width, height, fade);
                case TAUNT -> bloodCracks(graphics, width, height, fade);
                case COLD -> iceGrid(graphics, width, height, fade);
                case YANDERE -> blackFog(graphics, width, height, fade);
            }
        } catch (Throwable throwable) {
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit] 屏幕层大招特效渲染失败，已关闭", throwable);
        }
    }

    // ------------------------------------------------------------------ 各性格图形

    /**
     * 阳光：**只做边缘暖色分级**。
     *
     * 之前这里是「从屏幕中心旋转射出的光芒 + 中心光核」，等于把日轮画在屏幕上：
     * 一是晃眼（大面积半透明白粉填充），二是没有立体感。
     * 现在日轮是世界里真实的发光模型（见 LifeClientUltimate3D），屏幕层只负责把画面往暖色推一点。
     */
    private static void sunGrade(GuiGraphics graphics, int width, int height, float fade) {
        int edge = (int) (height * 0.20F);
        for (int i = 0; i < 3; i++) {
            int alpha = argb(fade * (0.055F - i * 0.014F), new float[]{1.0F, 0.88F, 0.60F});
            int band = edge * (i + 1) / 3;
            graphics.fill(0, 0, width, band, alpha);
            graphics.fill(0, height - band, width, height, alpha);
        }
    }

    /** 傲娇：从四边向内蔓延的裂纹。 */
    private static void bloodCracks(GuiGraphics graphics, int width, int height, float fade) {
        int color = argb(fade * 0.30F, new float[]{0.85F, 0.10F, 0.12F});
        int seeds = 9;
        long seed = (startTick / 100L) * 7919L;
        for (int i = 0; i < seeds; i++) {
            java.util.Random random = new java.util.Random(seed + i * 131L);
            boolean horizontal = i % 2 == 0;
            int x = horizontal ? random.nextInt(width) : (random.nextBoolean() ? 0 : width - 1);
            int y = horizontal ? (random.nextBoolean() ? 0 : height - 1) : random.nextInt(height);
            int dx = horizontal ? random.nextInt(7) - 3 : (x == 0 ? 1 : -1);
            int dy = horizontal ? (y == 0 ? 1 : -1) : random.nextInt(7) - 3;
            int steps = 40 + random.nextInt(40);
            for (int s = 0; s < steps; s++) {
                graphics.fill(x, y, x + 2, y + 2, color);
                x += dx;
                y += dy;
                if (random.nextInt(5) == 0) {
                    dx += random.nextInt(3) - 1;
                }
                if (random.nextInt(5) == 0) {
                    dy += random.nextInt(3) - 1;
                }
                dx = Math.max(-3, Math.min(3, dx));
                dy = Math.max(-3, Math.min(3, dy));
                if (x < -8 || x > width + 8 || y < -8 || y > height + 8) {
                    break;
                }
            }
        }
    }

    /** 高冷：斜向冰晶网格（压到几乎只是一层“霜”，乌云与落雪在世界层）。 */
    private static void iceGrid(GuiGraphics graphics, int width, int height, float fade) {
        int color = argb(fade * 0.075F, new float[]{0.65F, 0.88F, 1.0F});
        int spacing = com.mcstudio.weaponspirit.config.LifeConfig.fxIntensity() >= 2 ? 64 : 96;
        for (int x = -height; x < width; x += spacing) {
            for (int y = 0; y < height; y += 6) {
                graphics.fill(x + y, y, x + y + 1, y + 5, color);
            }
        }
        for (int x = 0; x < width + height; x += spacing) {
            for (int y = 0; y < height; y += 6) {
                graphics.fill(x - y, y, x - y + 1, y + 5, color);
            }
        }
    }

    /** 病娇：黑雾侵蚀（多层低透明度大块）。 */
    private static void blackFog(GuiGraphics graphics, int width, int height, float fade) {
        java.util.Random random = new java.util.Random(startTick / 30L);
        int blobs = com.mcstudio.weaponspirit.config.LifeConfig.fxIntensity() >= 2 ? 14 : 8;
        for (int i = 0; i < blobs; i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int r = 40 + random.nextInt(90);
            int alpha = (int) (fade * (0.05F + random.nextFloat() * 0.07F) * 255.0F);
            int color = (alpha << 24);
            // 用几层矩形近似一个软边圆
            for (int layer = r; layer > 0; layer -= Math.max(4, r / 6)) {
                graphics.fill(x - layer, y - layer / 2, x + layer, y + layer / 2, color);
            }
        }
        // 强烈暗角（压一档，避免整屏发闷）
        vignette(graphics, width, height, fade * 0.22F);
    }

    // ------------------------------------------------------------------ 工具

    private static void vignette(GuiGraphics graphics, int width, int height, float strength) {
        int edge = (int) (Math.min(1.0F, strength) * 255.0F) << 24;
        int clear = 0x00000000;
        int bandW = width / 6;
        int bandH = height / 6;
        for (int i = 0; i < 3; i++) {
            int alpha = (edge >>> 24) * (3 - i) / 6;
            int color = (alpha << 24);
            graphics.fill(0, 0, width, bandH * (i + 1) / 3, color);
            graphics.fill(0, height - bandH * (i + 1) / 3, width, height, color);
            graphics.fill(0, 0, bandW * (i + 1) / 3, height, color);
            graphics.fill(width - bandW * (i + 1) / 3, 0, width, height, color);
        }
        if (clear == 0) {
            // 中间留空，避免整屏变暗
            graphics.fill(bandW, bandH, width - bandW, height - bandH, 0x00000000);
        }
    }

    private static int argb(float alpha, float[] rgb) {
        int a = (int) (Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
        return (a << 24)
                | ((int) (rgb[0] * 255.0F) << 16)
                | ((int) (rgb[1] * 255.0F) << 8)
                | (int) (rgb[2] * 255.0F);
    }

    private static float[] tint(LifePersona value) {
        return switch (value) {
            case SUNNY -> new float[]{1.00F, 0.86F, 0.55F};
            case TAUNT -> new float[]{0.85F, 0.16F, 0.20F};
            case COLD -> new float[]{0.62F, 0.84F, 1.0F};
            case YANDERE -> new float[]{0.30F, 0.05F, 0.36F};
        };
    }

    /** 供别处查询当前是否在演出中。 */
    public static boolean active() {
        return persona != null && ticks < untilTick;
    }
}
