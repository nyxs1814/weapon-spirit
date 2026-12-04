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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 特效第 3 期（贴图版）：地面光环 + 阳光日轮。
 *
 * 全部用工程自带贴图（`ring_soft` / `sun_ray`），加色混合、关闭深度与裁剪，
 * 位置每帧从施法者实体取，所以会跟着人走。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientWorldFx {

    // 必须用 LifeClientTextures 里注册过的常量，否则会绑到 missing texture（紫黑格子）
    private static final ResourceLocation TEX_RING = LifeClientTextures.RING_V2;
    private static final ResourceLocation TEX_SUN = LifeClientTextures.SUN;
    private static final ResourceLocation TEX_CHARGE = LifeClientTextures.CHARGE_V2;
    private static final ResourceLocation TEX_ICE = LifeClientTextures.ICE;
    private static final ResourceLocation TEX_VOID = LifeClientTextures.VOID;
    private static final ResourceLocation TEX_TENDRIL = LifeClientTextures.TENDRIL;
    private static final ResourceLocation TEX_STREAK = LifeClientTextures.STREAK;
    private static final ResourceLocation TEX_HEART_STREAK = LifeClientTextures.HEART_STREAK;
    private static final ResourceLocation TEX_SPARK = LifeClientTextures.SPARK;
    private static final ResourceLocation TEX_HEART = LifeClientTextures.HEART;

    private static LifePersona persona;
    private static Vec3 center = Vec3.ZERO;
    private static long startTick;
    private static long untilTick;
    private static boolean broken;
    private static long ticks;
    private static int casterId = -1;

    /** 客户端自卫的蓄力计时：按 R 时开始，8 tick 内渐缩（服务端真蓄力好了会直接开领域）。 */
    private static long chargeStartTick = -1L;
    private static final int CHARGE_TICKS = 8;

    public static void beginCharge() {
        chargeStartTick = ticks;
    }

    private LifeClientWorldFx() {
    }

    public static void start(int personaOrdinal, double x, double y, double z, int durationTicks,
                             int casterEntityId) {
        LifePersona[] values = LifePersona.values();
        if (personaOrdinal < 0 || personaOrdinal >= values.length) {
            return;
        }
        persona = values[personaOrdinal];
        center = new Vec3(x, y, z);
        casterId = casterEntityId;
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

    private static Vec3 liveCenter() {
        var minecraft = Minecraft.getInstance();
        if (casterId > 0 && minecraft.level != null) {
            var entity = minecraft.level.getEntity(casterId);
            if (entity != null) {
                return entity.position();
            }
        }
        return center;
    }

    private static float smoothstep(float t) {
        float x = Math.max(0.0F, Math.min(1.0F, t));
        return x * x * (3.0F - 2.0F * x);
    }

    private static float[] tint(LifePersona value) {
        return switch (value) {
            case SUNNY -> new float[]{1.00F, 0.82F, 0.40F};
            case TAUNT -> new float[]{0.90F, 0.18F, 0.20F};
            case COLD -> new float[]{0.55F, 0.85F, 1.00F};
            case YANDERE -> new float[]{0.42F, 0.10F, 0.55F};
        };
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (broken || persona == null || ticks >= untilTick) {
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        LifeClientTextures.ensureRegistered();
        if (!LifeClientScreenFx.allowed()) {
            return;
        }
        int intensity = com.mcstudio.weaponspirit.config.LifeConfig.fxIntensity();
        if (intensity <= 0) {
            return;
        }
        try {
            float frame = ticks + event.getPartialTick();
            float fadeIn = smoothstep(Math.min(1.0F, Math.max(0.0F, (frame - startTick) / 10.0F)));
            float fadeOut = smoothstep(Math.min(1.0F, Math.max(0.0F, (untilTick - frame) / 25.0F)));
            float fade = fadeIn * fadeOut;
            float scale = intensity >= 2 ? 1.35F : 1.0F;

            Vec3 cam = event.getCamera().getPosition();
            Vec3 local = liveCenter().subtract(cam);
            PoseStack pose = event.getPoseStack();
            float[] rgb = tint(persona);

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            pose.pushPose();
            pose.translate(local.x, local.y, local.z);

            // 地面光环：整圈挪到离人 5~9 格，透明度压到 0.10~0.20，不再糊脸
            ResourceLocation ringTexture = persona == LifePersona.TAUNT
                    ? LifeClientTextures.HEART_RING : TEX_RING;
            for (int layer = 0; layer < 3; layer++) {
                double phase = (frame * 0.04D + layer * 0.2D) * Math.PI * 2.0D;
                float radius = (5.0F + layer * 2.0F + (float) Math.sin(phase) * 0.35F) * scale;
                float alpha = fade * (0.20F - layer * 0.05F);
                float rotation = (float) (frame * (0.35D + layer * 0.2D));
                texturedFlat(pose, ringTexture, radius, 0.02F + layer * 0.01F, rotation, rgb, alpha);
            }

            // 领域中心：柔光压低到地面、透明度 0.12，避免糊住视线
            texturedFlat(pose, LifeClientTextures.GLOW_V2, 3.4F * scale, 0.25F, 0.0F,
                    rgb, fade * 0.12F);

            // 四性格的立体装饰（日轮 / 冰晶 / 爱心 / 虚空触须 / 火点）已经从贴图 billboard 升级成真几何，
            // 统一由 LifeClientUltimate3D 画；这里只保留贴地的光环层，避免“一层层光片叠在脸上”。

            // 蓄力环：0.4 秒内从 5 格收到 1.2 格
            if (chargeStartTick >= 0L && ticks - chargeStartTick <= CHARGE_TICKS) {
                float progress = Math.min(1.0F, (ticks - chargeStartTick + event.getPartialTick()) / (float) CHARGE_TICKS);
                float radius = (5.0F - 3.8F * progress) * scale;
                texturedFlat(pose, TEX_CHARGE, radius, 0.06F, frame * 6.0F, rgb, 0.55F * (1.0F - progress * 0.4F));
            }
            pose.popPose();

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        } catch (Throwable throwable) {
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit] 世界层大招特效渲染失败，已关闭", throwable);
        }
    }

    /** 在世界坐标偏移处画一小片水平贴图（光环上的冰晶 / 火点 / 虚空光点）。 */
    private static void texturedAt(PoseStack pose, ResourceLocation texture, float ox, float y, float oz,
                                   float size, float rotationDegrees, float[] rgb, float alpha) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        double rad = Math.toRadians(rotationDegrees);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        float a = Math.max(0.0F, Math.min(1.0F, alpha));
        float[][] corners = {{-1, -1, 0, 0}, {1, -1, 1, 0}, {1, 1, 1, 1}, {-1, 1, 0, 1}};
        for (float[] c : corners) {
            float x = c[0] * size;
            float z = c[1] * size;
            float rx = x * cos - z * sin + ox;
            float rz = x * sin + z * cos + oz;
            buffer.vertex(pose.last().pose(), rx, y, rz).uv(c[2], c[3])
                    .color(rgb[0], rgb[1], rgb[2], a).endVertex();
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    /** 平铺在地面的贴图环（XZ 平面）。 */
    private static void texturedFlat(PoseStack pose, ResourceLocation texture, float radius, float y,
                                     float rotationDegrees, float[] rgb, float alpha) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        double rad = Math.toRadians(rotationDegrees);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        float a = Math.max(0.0F, Math.min(1.0F, alpha));
        float[][] corners = {{-1, -1, 0, 0}, {1, -1, 1, 0}, {1, 1, 1, 1}, {-1, 1, 0, 1}};
        for (float[] c : corners) {
            float x = c[0] * radius;
            float z = c[1] * radius;
            float rx = x * cos - z * sin;
            float rz = x * sin + z * cos;
            buffer.vertex(pose.last().pose(), rx, y, rz).uv(c[2], c[3])
                    .color(rgb[0], rgb[1], rgb[2], a).endVertex();
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    /** 蓄力环：由 UltimateFx 的服务端粒子表现，这里留接口给以后扩展。 */
    static ResourceLocation chargeTexture() {
        return TEX_CHARGE;
    }
}
