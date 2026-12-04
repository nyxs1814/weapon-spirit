package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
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

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 黑洞渲染：视界 + 引力透镜 + 吸积盘 + 星场。
 *
 * 第 4 期换成 V2 贴图（`blackhole_core` / `blackhole_lens` / `blackhole_accretion` 8 帧竖排 /
 * `blackhole_disk_streak` / `star_dust`），并且**只用 5 种图层**：
 *  0. 背光（`glow_soft_v2` 染成冷色）
 *  1. 引力透镜（两层反向旋转）
 *  2. 吸积盘（8 帧手动切 UV）
 *  3. 外侧宽拖尾（两层）
 *  4. 星尘（UV 平铺，表现被弯折的星空）
 * 最后切回普通 alpha 混合画视界黑球（加色混合画不出黑）。
 *
 * 另外还有一遍“立体层”：水平吸积环 + 两道竖直透镜弧，让黑洞从任何角度看都不是一张贴片。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientBlackHole {

    private static final ResourceLocation TEX_CORE = LifeClientTextures.HOLE_CORE;
    private static final ResourceLocation TEX_LENS = LifeClientTextures.HOLE_LENS;
    private static final ResourceLocation TEX_ACCRETION = LifeClientTextures.HOLE_ACCRETION;
    private static final ResourceLocation TEX_STREAK = LifeClientTextures.HOLE_STREAK;
    private static final ResourceLocation TEX_STAR = LifeClientTextures.STAR_DUST;
    private static final ResourceLocation TEX_GLOW = LifeClientTextures.GLOW_V2;

    private record Hole(Vec3 pos, long endTick) {
    }

    private static final List<Hole> HOLES = new CopyOnWriteArrayList<>();
    private static long ticks;
    private static boolean broken;

    private LifeClientBlackHole() {
    }

    public static void spawn(double x, double y, double z, int durationTicks) {
        HOLES.add(new Hole(new Vec3(x, y, z), ticks + durationTicks));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        ticks++;
        HOLES.removeIf(hole -> ticks >= hole.endTick());
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (broken || HOLES.isEmpty()) {
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        LifeClientTextures.ensureRegistered();
        if (!LifeClientScreenFx.allowed()) {
            return;
        }
        try {
            float frame = ticks + event.getPartialTick();
            Vec3 cam = event.getCamera().getPosition();
            PoseStack pose = event.getPoseStack();
            var camRotation = event.getCamera().rotation();

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);

            for (Hole hole : HOLES) {
                Vec3 local = hole.pos().add(0.0D, 1.0D, 0.0D).subtract(cam);
                float fade = Math.min(1.0F, (hole.endTick() - frame) / 20.0F);
                pose.pushPose();
                pose.translate(local.x, local.y, local.z);
                pose.mulPose(camRotation);

                // 0) 背光：冷色柔光，先把周围压出一圈“光线被吃掉”的感觉
                billboard(pose, TEX_GLOW, 9.5F, 0.0F, 0.45F, 0.60F, 0.95F, fade * 0.10F, 0.0F, 1.0F);

                // 0.5) 空间扭曲：被拉弯的光弧（静态 + 8 帧动画两层）
                billboard(pose, LifeClientTextures.HOLE_WARP_ARCS, 11.0F, frame * 0.35F,
                        0.85F, 0.72F, 1.0F, fade * 0.30F, 0.0F, 1.0F);
                int warpFrame = (int) ((frame / 3.0F) % LifeClientTextures.WARP_FRAMES);
                float wv0 = warpFrame / (float) LifeClientTextures.WARP_FRAMES;
                float wv1 = wv0 + 1.0F / LifeClientTextures.WARP_FRAMES;
                billboard(pose, LifeClientTextures.HOLE_WARP_ANIM, 8.4F, -frame * 0.25F,
                        0.90F, 0.80F, 1.0F, fade * 0.22F, wv0, wv1);

                // 1) 引力透镜：两层反向旋转的亮弧
                billboard(pose, TEX_LENS, 3.4F, frame * 1.1F, 1.0F, 1.0F, 1.0F, fade * 0.60F, 0.0F, 1.0F);
                billboard(pose, TEX_LENS, 2.4F, -frame * 0.75F, 0.80F, 0.60F, 1.0F, fade * 0.45F, 0.0F, 1.0F);

                // 2) 吸积盘：**已删除**（第 26 期）。
                //    现在吸积盘由引力透镜着色器（blackhole_lens.fsh 的 disk()）真实计算，
                //    两层盘叠在一起会交叉、看起来很脏，所以这里不再画贴图盘。

                // 3) 外侧宽拖尾：两层不同半径与转速（保留，属于“被吸进去的光”，不是盘）
                billboard(pose, TEX_STREAK, 6.4F, frame * 1.5F, 1.0F, 0.70F, 0.90F, fade * 0.22F, 0.0F, 1.0F);
                billboard(pose, TEX_STREAK, 7.6F, -frame * 0.9F, 0.75F, 0.45F, 0.95F, fade * 0.15F, 0.0F, 1.0F);

                // 4) 星尘：UV 平铺 2×2，慢转，表现被引力弯折的星空
                billboard(pose, TEX_STAR, 7.0F, frame * 0.18F, 0.85F, 0.88F, 1.0F, fade * 0.55F, 0.0F, 2.0F);

                // 4.5) 光子环：视界外侧那圈极细极亮的环
                billboard(pose, LifeClientTextures.HOLE_PHOTON_RING, 3.6F, frame * 0.6F,
                        1.0F, 0.96F, 1.0F, fade * 0.80F, 0.0F, 1.0F);
                billboard(pose, LifeClientTextures.HOLE_PHOTON_RING, 2.9F, -frame * 0.4F,
                        1.0F, 0.90F, 1.0F, fade * 0.45F, 0.0F, 1.0F);

                // 5) 视界：切回普通 alpha 混合画黑球（加色混合画不出黑）
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                        GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                billboard(pose, TEX_GLOW, 2.4F, 0.0F, 0.02F, 0.01F, 0.03F, fade * 0.98F, 0.0F, 1.0F);
                billboard(pose, TEX_CORE, 2.0F, 0.0F, 0.04F, 0.02F, 0.07F, fade, 0.0F, 1.0F);
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                        GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                pose.popPose();

                // 6) 立体层 + 空间扭曲：吸积环、透镜弧、被拉弯的光、切向涡旋
                pose.pushPose();
                pose.translate(local.x, local.y, local.z);
                org.joml.Matrix4f matrix = pose.last().pose();
                com.mcstudio.weaponspirit.client.fx.Geometry.begin();

                // 6.1 水平的吸积环：**已删除**（第 26 期）。
                //     着色器里的史瓦西盘是真实积分的，再叠两层几何环就会交叉打架。

                // 6.2 空间扭曲：一圈圈半径被“拉弯”的光弧（半径随时间起伏、彼此错相）
                double phase = (frame % 120L) / 120.0D * Math.PI * 2.0D;
                for (int i = 0; i < 7; i++) {
                    float base = 1.75F + i * 0.26F;
                    float wobble = 1.0F + 0.055F * (float) Math.sin(phase * 2.0D + i * 0.9D);
                    float inner = base * wobble;
                    float outer = inner + 0.045F;
                    int axis = i % 3 == 0 ? 1 : (i % 3 == 1 ? 2 : 0);
                    float alpha = fade * (0.16F - i * 0.016F);
                    com.mcstudio.weaponspirit.client.fx.Geometry.ringAxis(matrix, 0.0F, 0.0F, 0.0F,
                            inner, outer, 34, axis, 0.80F, 0.55F, 1.0F, Math.max(0.02F, alpha));
                }

                // 6.3 切向涡旋：24 段贴着事件视界的短光片，表现光线被拖拽着转
                for (int i = 0; i < 24; i++) {
                    double a = i * (Math.PI * 2.0D / 24.0D) + phase * 0.7D;
                    float dx = (float) Math.cos(a);
                    float dz = (float) Math.sin(a);
                    // 切线方向（逆时针）
                    float tx = -dz;
                    float tz = dx;
                    float radius = 2.05F + 0.12F * (float) Math.sin(a * 3.0D + frame * 0.1F);
                    com.mcstudio.weaponspirit.client.fx.Geometry.rift(matrix,
                            dx * radius, 0.0F, dz * radius, tx, 0.0F, tz,
                            0.75F, 0.0F, 0.07F, 3, 1000L + i, 0.4F,
                            0.95F, 0.85F, 1.0F, fade * 0.22F);
                }

                // 6.4 光子环：视界外侧那圈细亮环，是黑洞最标志性的视觉
                com.mcstudio.weaponspirit.client.fx.Geometry.ringAxis(matrix, 0.0F, 0.0F, 0.0F,
                        1.62F, 1.72F, 40, 0, 1.0F, 0.96F, 1.0F, fade * 0.35F);
                com.mcstudio.weaponspirit.client.fx.Geometry.ringAxis(matrix, 0.0F, 0.0F, 0.0F,
                        1.62F, 1.70F, 40, 1, 1.0F, 0.96F, 1.0F, fade * 0.22F);

                com.mcstudio.weaponspirit.client.fx.Geometry.flush();
                pose.popPose();
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        } catch (Throwable throwable) {
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit] 黑洞渲染失败，已关闭", throwable);
        }
    }

    /** 面向相机的一张四边形（可按 UV 切帧）。 */
    private static void billboard(PoseStack pose, ResourceLocation texture, float size, float rotationDegrees,
                                  float r, float g, float b, float alpha, float v0, float v1) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        float half = size / 2.0F;
        float rad = (float) Math.toRadians(rotationDegrees);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        float a = Math.max(0.0F, Math.min(1.0F, alpha));
        // UV 内缩一点：环体贴到四边形边界时会被裁成直线，看着就像方块
        float u0 = 0.02F;
        float u1 = 0.98F;
        float[][] corners = {
                {-half, -half, u0, v0}, {half, -half, u1, v0},
                {half, half, u1, v1}, {-half, half, u0, v1}};
        for (float[] c : corners) {
            float x = c[0] * cos - c[1] * sin;
            float y = c[0] * sin + c[1] * cos;
            buffer.vertex(pose.last().pose(), x, y, 0.0F).uv(c[2], c[3]).color(r, g, b, a).endVertex();
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    /** 供调试：当前渲染的黑洞数量。 */
    public static int active() {
        return HOLES.size();
    }

    /** 供后处理用：当前黑洞的视觉中心（世界坐标，已抬高到盘面中心）。 */
    public static List<Vec3> activeHoleCenters() {
        if (HOLES.isEmpty()) {
            return List.of();
        }
        List<Vec3> centers = new java.util.ArrayList<>(HOLES.size());
        for (Hole hole : HOLES) {
            centers.add(hole.pos().add(0.0D, 1.0D, 0.0D));
        }
        return centers;
    }
}
