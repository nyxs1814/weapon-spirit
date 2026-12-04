package com.mcstudio.weaponspirit.client.fx;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.client.LifeClientBlackHole;
import com.mcstudio.weaponspirit.client.LifeClientScreenFx;
import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 黑洞的**引力透镜后处理**（史瓦西光线步进）。
 *
 * <p>三个要点：
 * <ul>
 *   <li><b>视图矩阵的时机</b>——`AFTER_LEVEL` 的 PoseStack 里放的是**投影矩阵**，
 *       真正的视图矩阵要在 `AFTER_WEATHER` 抓（早先“投影算出 NaN / 全落屏外”就是踩在这个坑上）；</li>
 *   <li><b>双缓冲</b>——写 scratch {@link TextureTarget} 再 blit 回主 FBO，避免同一个 FBO 既读又写；</li>
 *   <li><b>着色器</b>——曲率积分 + 盘面交点 + 多普勒增亮，见 {@code blackhole_lens.fsh}。</li>
 * </ul>
 *
 * 失败自禁：任何一步异常都只关闭这一层并记一条错误，绝不影响其它渲染。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WarpPost {

    /** 与着色器里的 INFLUENCE 保持一致（单位：事件视界半径）。 */
    private static final double INFLUENCE = 12.0D;
    /** 事件视界半径（方块）：比首版更小，几何层也不再拖大，避免两套视觉互相撑着。 */
    private static final float HORIZON = 0.82F;
    private static final float STRENGTH = 1.0F;
    private static final float TILT_DEGREES = 22.0F;
    private static final float DISK_INTENSITY = 0.55F;
    private static final int MAX_VISIBLE = 2;

    private static ShaderInstance shader;
    private static RenderTarget scratch;
    private static Matrix4f viewMatrix;
    private static boolean broken;
    private static boolean LOGGED;

    private WarpPost() {
    }

    /** 着色器注册（MOD 总线）。 */
    @Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT,
            bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Shaders {
        private Shaders() {
        }

        @SubscribeEvent
        public static void onRegisterShaders(RegisterShadersEvent event) {
            try {
                event.registerShader(new ShaderInstance(event.getResourceProvider(),
                        new ResourceLocation(LifeEnchant.MOD_ID, "blackhole_lens"),
                        DefaultVertexFormat.POSITION), instance -> shader = instance);
                // 刀锋扭曲也在这里注册：本类已确认能收到 RegisterShadersEvent，
                // 单独再挂一个订阅者反而收不到（实测 shader 一直是 null）。
                event.registerShader(new ShaderInstance(event.getResourceProvider(),
                        new ResourceLocation(LifeEnchant.MOD_ID, "yandere_slash_warp"),
                        DefaultVertexFormat.POSITION), YandereSlashWarp::setShader);
            } catch (Throwable throwable) {
                broken = true;
                LifeEnchant.LOGGER.error("[weapon_spirit] 黑洞透镜着色器注册失败，将不做屏幕扭曲", throwable);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (broken || shader == null || !LifeConfig.enableWarpPost()) {
            return;
        }
        // 关键：AFTER_LEVEL 的 PoseStack 是投影矩阵，视图矩阵必须在关卡内部的阶段抓。
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            viewMatrix = new Matrix4f(event.getPoseStack().last().pose());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || viewMatrix == null) {
            return;
        }
        if (!LifeClientScreenFx.allowed() || LifeConfig.fxIntensity() <= 0) {
            return;
        }
        List<Vec3> holes = LifeClientBlackHole.activeHoleCenters();
        if (holes.isEmpty()) {
            return;
        }
        try {
            pass(event, holes);
        } catch (Throwable throwable) {
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit] 黑洞透镜渲染失败，已关闭该层", throwable);
        }
    }

    private static void pass(RenderLevelStageEvent event, List<Vec3> holes) {
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.getMainRenderTarget();
        if (main.width <= 0 || main.height <= 0) {
            return;
        }
        if (scratch == null) {
            scratch = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        } else if (scratch.width != main.width || scratch.height != main.height) {
            scratch.resize(main.width, main.height, Minecraft.ON_OSX);
        }

        Vec3 cam = event.getCamera().getPosition();
        List<Vec3> visible = new ArrayList<>();
        for (Vec3 hole : holes) {
            // 洞可能落在 20 格外（箭矢命中点），这里只做个粗略剔除，真正的裁剪交给着色器的影响球
            if (cam.distanceTo(hole) < 96.0D) {
                visible.add(hole);
            }
        }
        if (visible.isEmpty()) {
            return;
        }
        visible.sort(Comparator.comparingDouble(h -> h.distanceToSqr(cam)));
        if (visible.size() > MAX_VISIBLE) {
            visible = new ArrayList<>(visible.subList(0, MAX_VISIBLE));
        }
        java.util.Collections.reverse(visible); // 远 → 近

        // 投影里已经含视角摆动，重建才准确
        Matrix4f viewProj = new Matrix4f(event.getProjectionMatrix()).mul(viewMatrix);
        Matrix4f inverse = new Matrix4f(viewProj).invert();
        float partial = event.getPartialTick();
        float seconds = (minecraft.level == null ? 0.0F
                : (minecraft.level.getGameTime() % 72_000L + partial) / 20.0F);

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        int oldFilter = main.filterMode;
        main.setFilterMode(GL11.GL_LINEAR);

        for (Vec3 hole : visible) {
            Vec3 rel = hole.subtract(cam);
            shader.setSampler("SceneColor", main.getColorTextureId());
            shader.setSampler("SceneDepth", main.getDepthTextureId());
            shader.safeGetUniform("ViewProj").set(viewProj);
            shader.safeGetUniform("InvViewProj").set(inverse);
            shader.safeGetUniform("Center").set((float) rel.x, (float) rel.y, (float) rel.z);
            shader.safeGetUniform("Radius").set(HORIZON);
            shader.safeGetUniform("Strength").set(STRENGTH);
            shader.safeGetUniform("Tilt").set((float) Math.toRadians(TILT_DEGREES));
            shader.safeGetUniform("Time").set(seconds);
            shader.safeGetUniform("DiskIntensity").set(DISK_INTENSITY);

            scratch.bindWrite(true);
            RenderSystem.setShader(() -> shader);
            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            buffer.vertex(-1, -1, 0).endVertex();
            buffer.vertex(1, -1, 0).endVertex();
            buffer.vertex(1, 1, 0).endVertex();
            buffer.vertex(-1, 1, 0).endVertex();
            BufferUploader.drawWithShader(buffer.end());

            // 只拷颜色，世界的深度缓冲保持原样
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, scratch.frameBufferId);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
            GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height,
                    GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        }

        main.setFilterMode(oldFilter);
        main.bindWrite(true);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();

        if (!LOGGED) {
            LOGGED = true;
            LifeEnchant.LOGGER.info("[weapon_spirit] 黑洞引力透镜已生效：holes={} horizon={}",
                    visible.size(), HORIZON);
        }
    }
}
