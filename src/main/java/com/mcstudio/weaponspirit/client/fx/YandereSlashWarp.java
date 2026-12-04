package com.mcstudio.weaponspirit.client.fx;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.client.LifeClientTextures;
import com.mcstudio.weaponspirit.client.LifeClientUltimate3D;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * 病娇近战刀锋的**屏幕空间扭曲**（用 V4 的 `yandere_slash_distort.png` 做位移遮罩）。
 *
 * 流程与黑洞透镜一致：抓视图矩阵 → AFTER_LEVEL 写 scratch → blit 回主 FBO。
 * 区别是这里只沿刀锋那条线扰动，带一点色散，做出“空气被切开”的观感。
 *
 * 任何一步失败都只关掉这一层，不影响别的东西。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class YandereSlashWarp {

    /** 位移强度（屏幕 UV）：刀光要“薄薄的空气抖动”，比黑洞弱一档。 */
    private static final float STRENGTH = 0.009F;
    /** 半月弧的带子厚度（屏幕高度比例）。 */
    private static final float BAND_WIDTH = 0.042F;
    /** 半月拱起量：0 = 直带，0.1 ≈ 明显的浅弧。 */
    private static final float ARC_CURVE = 0.10F;

    private static ShaderInstance shader;
    private static RenderTarget scratch;
    private static Matrix4f viewMatrix;
    private static boolean broken;
    private static boolean LOGGED;

    private YandereSlashWarp() {
    }

    /**
     * 由 {@link WarpPost.Shaders} 在着色器注册回调里调用。
     * （本类自己再挂一个 MOD 总线订阅者实测收不到事件，所以统一交给 WarpPost 那一个回调注册。）
     */
    public static void setShader(ShaderInstance instance) {
        shader = instance;
        LifeEnchant.LOGGER.info("[weapon_spirit] slash-warp: 着色器就绪 name={}",
                instance == null ? "null" : instance.getName());
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (broken || shader == null || !LifeConfig.enableWarpPost()) {
            return;
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            viewMatrix = new Matrix4f(event.getPoseStack().last().pose());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || viewMatrix == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float ticks = LifeClientUltimate3D.ticksNow(); // 与 startTick 同一套客户端 tick
        LifeClientUltimate3D.SlashWarp warp = LifeClientUltimate3D.activeSlashWarp(ticks, event.getPartialTick());
        if (warp == null) {

            return;
        }
        try {
            pass(event, warp, minecraft);
        } catch (Throwable throwable) {
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit] 刀锋扭曲渲染失败，已关闭该层", throwable);
        }
    }

    private static void pass(RenderLevelStageEvent event, LifeClientUltimate3D.SlashWarp warp,
                             Minecraft minecraft) {
        RenderTarget main = minecraft.getMainRenderTarget();
        if (main.width <= 0 || main.height <= 0) {
            return;
        }
        Matrix4f viewProj = new Matrix4f(event.getProjectionMatrix()).mul(viewMatrix);
        var cam = event.getCamera().getPosition();

        // 刀锋起止点：相机相对坐标（着色器里再投影，和黑洞透镜同一套约定）
        double y = warp.originY() + 1.4D;
        float sx = (float) (warp.originX() + warp.dirX() * 0.4D - cam.x);
        float sy = (float) (y - cam.y);
        float sz = (float) (warp.originZ() + warp.dirZ() * 0.4D - cam.z);
        float ex = (float) (warp.originX() + warp.dirX() * warp.advance() - cam.x);
        float ey = sy;
        float ez = (float) (warp.originZ() + warp.dirZ() * warp.advance() - cam.z);

        if (scratch == null) {
            scratch = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        } else if (scratch.width != main.width || scratch.height != main.height) {
            scratch.resize(main.width, main.height, Minecraft.ON_OSX);
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        int oldFilter = main.filterMode;
        main.setFilterMode(GL11.GL_LINEAR);

        shader.setSampler("SceneColor", main.getColorTextureId());
        shader.safeGetUniform("ViewProj").set(viewProj);
        shader.safeGetUniform("Start").set(sx, sy, sz);
        shader.safeGetUniform("End").set(ex, ey, ez);
        shader.safeGetUniform("Aspect").set(main.width / (float) main.height);
        shader.safeGetUniform("Strength").set(STRENGTH * Math.max(0.15F, warp.fade()));
        shader.safeGetUniform("Width").set(BAND_WIDTH);
        shader.safeGetUniform("Curve").set(ARC_CURVE);
        shader.safeGetUniform("Time").set(
                (LifeClientUltimate3D.ticksNow() + event.getPartialTick()) / 20.0F);

        scratch.bindWrite(true);
        RenderSystem.setShader(() -> shader);
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        buffer.vertex(-1, -1, 0).endVertex();
        buffer.vertex(1, -1, 0).endVertex();
        buffer.vertex(1, 1, 0).endVertex();
        buffer.vertex(-1, 1, 0).endVertex();
        BufferUploader.drawWithShader(buffer.end());

        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, scratch.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height,
                GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);

        main.setFilterMode(oldFilter);
        main.bindWrite(true);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();

        if (!LOGGED) {
            LOGGED = true;
            LifeEnchant.LOGGER.info("[weapon_spirit] 刀锋屏幕扰动已生效：start=({}, {}) end=({}, {})",
                    sx, sy, ex, ez);
        }
    }

    private static Vector4f project(Matrix4f viewProj, net.minecraft.world.phys.Vec3 cam,
                                    double x, double y, double z) {
        return new Vector4f((float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z), 1.0F)
                .mul(viewProj);
    }
}
