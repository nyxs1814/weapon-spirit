package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.client.fx.Billboards;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

/**
 * 剑气的表现层：**左右交替的半月光刃**。
 *
 * <p>服务端只在真正出刀时发一个 {@code SwordWaveFx}（起点 / 朝向 / 左还是右 / 性格 / 长度），
 * 这里把它记成一条存活 9 tick 的“光刃”，每帧画一片贴图四边形。</p>
 *
 * <p><b>尺寸纪律</b>：这条光刃离眼睛只有 1~2.5 格，在加色混合下极易糊满整个屏幕
 * （0.3.2 的第一版就是 6 格多宽，实测把视野全挡住了）。所以宽度压到 2 格上下，
 * 并且整体压到视线下方，不糊准星。</p>
 *
 * <p><b>坐标写法</b>：和大招特效保持一致 —— 先 {@code pose.translate(相对相机的世界坐标)}，
 * 再把四边形画在局部原点。直接往 {@code Billboards} 里塞世界坐标是错的（0.3.2 踩过）。</p>
 *
 * <p><b>GL 状态必须还原</b>：AFTER_PARTICLES 阶段改的是全局状态，不还原会把后面的
 * 天气 / 云 / 其它特效一起拖下水。</p>
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientSwordWave {

    /** 一道光刃存活多久（tick）。9 tick ≈ 0.45 秒。 */
    private static final int LIFE_TICKS = 11;
    /** 同时最多画几道：连点时的上限。 */
    private static final int MAX_ACTIVE = 12;

    private record Wave(Vec3 origin, Vec3 dir, boolean fromRight, LifePersona persona,
                        float length, long startTick, int life) {
    }

    /**
     * 单独看剑气的截图模式：{@code -Pcapture -Dvessel.captureScenario=false}。
     *
     * <p>大招手电筒一样的布景会把画面全部盖住，看不出剑气，所以只有在这个
     * “只留截图器、不跑布景”的模式下才会自动合成剑气并把镜头抬向夜空。
     * 正常游玩和常规截图流程都走不到这里。</p>
     */
    private static final boolean DEMO_ON =
            com.mcstudio.weaponspirit.dev.DevCapture.ENABLED
                    && "false".equalsIgnoreCase(System.getProperty("vessel.captureScenario", "true"));

    private static final List<Wave> ACTIVE = new ArrayList<>();
    private static long ticks;
    private static boolean broken;
    private static boolean textureChecked;
    private static boolean loggedPass;

    private LifeClientSwordWave() {
    }

    /** 收一道剑气（由网络包在客户端主线程调用）。 */
    public static void add(double x, double y, double z, float dirX, float dirY, float dirZ,
                           boolean fromRight, int personaOrdinal, float length) {
        if (broken) {
            return;
        }
        LifePersona[] personas = LifePersona.values();
        if (personaOrdinal < 0 || personaOrdinal >= personas.length) {
            return;
        }
        Vec3 dir = new Vec3(dirX, dirY, dirZ);
        if (dir.lengthSqr() < 1.0E-6D) {
            return;
        }
        if (ACTIVE.size() >= MAX_ACTIVE) {
            ACTIVE.remove(0);
        }
        ACTIVE.add(new Wave(new Vec3(x, y, z), dir.normalize(), fromRight, personas[personaOrdinal],
                Math.max(1.5F, Math.min(16.0F, length)), ticks, LIFE_TICKS));
    }

    /** 供调试观察：当前有几道还在画。 */
    public static int activeCount() {
        return ACTIVE.size();
    }

    /**
     * 一次性确认贴图真的能读到。
     *
     * <p>之前出过“整片紫红糊脸”，那是绑到了 Minecraft 的缺失贴图（品红/黑棋盘，
     * 加色混合后黑格看不见、只剩一片品红）。这条日志用来一眼分清
     * 「资源没打进包」和「渲染参数不对」。</p>
     */
    private static void checkTexture() {
        var location = LifeClientTextures.SWORD_WAVE_CRESCENT;
        try (var stream = Minecraft.getInstance().getResourceManager().getResource(location)
                .orElseThrow(() -> new java.io.FileNotFoundException(location.toString())).open();
             NativeImage image = NativeImage.read(stream)) {
            LifeEnchant.LOGGER.info("[weapon_spirit][SWORDWAVE] texture ready {} ({}x{})",
                    location, image.getWidth(), image.getHeight());
        } catch (Exception exception) {
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit][SWORDWAVE] texture missing, effect disabled: {} {}",
                    location, exception.toString());
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        ticks++;
        if (!textureChecked && ticks > 20) {
            textureChecked = true;
            checkTexture();
        }
        if (DEMO_ON) {
            demoTick();
        }
        if (ACTIVE.isEmpty()) {
            return;
        }
        ACTIVE.removeIf(wave -> ticks - wave.startTick() >= wave.life());
    }

    /** 截图模式下的演示：每 6 tick 合成一道，左右交替，让自动截图一定拍得到。 */
    private static void demoTick() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (ticks == 10) {
            // 截图模式把时间调到深夜：加色特效在白天正午的天空上会被冲成一片白，看不出来
            var clientLevel = Minecraft.getInstance().level;
            if (clientLevel != null) {
                clientLevel.setDayTime(18_000L);
            }
        }
        if (ticks == 400) {
            var late = Minecraft.getInstance().level;
            if (late != null) {
                late.setDayTime(18_000L);
            }
        }
        if (ticks % 6 != 0) {
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 eye = player.getEyePosition();
        // 正前方：施法者视角看到的是“斜线”
        add(eye.x, eye.y, eye.z, (float) look.x, (float) look.y, (float) look.z,
                (ticks / 6) % 2 == 1, LifePersona.COLD.ordinal(), 4.5F);
        if (ticks % 12 == 0) {
            // 横向飞：相机正好在它的侧面，看到的是“半月弧”
            Vec3 right = new Vec3(-look.z, 0.0D, look.x);
            if (right.lengthSqr() > 1.0E-6D) {
                right = right.normalize();
                add(eye.x, eye.y, eye.z, (float) right.x, 0.0F, (float) right.z,
                        false, LifePersona.SUNNY.ordinal(), 4.5F);
            }
        }
        // 截图排期：布景关掉时没有别的东西会触发截图，这里自己排一组
        if (ticks == 90) {
            com.mcstudio.weaponspirit.dev.DevCapture.markCast();
        }
    }

    private static float[] tint(LifePersona persona) {
        return switch (persona) {
            case SUNNY -> new float[]{1.00F, 0.86F, 0.46F};
            case TAUNT -> new float[]{1.00F, 0.34F, 0.30F};
            case COLD -> new float[]{0.62F, 0.90F, 1.00F};
            case YANDERE -> new float[]{0.72F, 0.30F, 1.00F};
        };
    }

    private static float smoothstep(float t) {
        float x = Math.max(0.0F, Math.min(1.0F, t));
        return x * x * (3.0F - 2.0F * x);
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (broken || ACTIVE.isEmpty()) {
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
        if (DEMO_ON && !loggedPass) {
            loggedPass = true;
            LifeEnchant.LOGGER.info("[weapon_spirit][SWORDWAVE] render pass active={} screenFx={} intensity={}",
                    ACTIVE.size(), LifeClientScreenFx.allowed(), intensity);
        }
        try {
            float frame = ticks + event.getPartialTick();
            Vec3 cam = event.getCamera().getPosition();
            Quaternionf camRot = event.getCamera().rotation();
            PoseStack pose = event.getPoseStack();
            float scale = intensity >= 2 ? 1.15F : 1.0F;
            boolean demo = com.mcstudio.weaponspirit.dev.DevCapture.ENABLED;

            // 近战刀锋是“贴着相机砍出去的一道刃”，必须关深度测试：
            // 留着它，稍微低头/挨着地形整条光刃就被裁掉（大招刀锋踩过同一个坑）
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            // 常规 alpha 混合：白天的亮天空下纯加色会冲成白色看不见
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            Billboards.begin(LifeClientTextures.SWORD_WAVE_CRESCENT);
            try {
                for (Wave wave : ACTIVE) {
                    drawWave(pose, camRot, cam, wave, frame, scale);
                }
            } finally {
                Billboards.end();
            }
        } catch (RuntimeException exception) {
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit][SWORDWAVE] render failed, disabled: {}",
                    exception.toString());
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }

    /**
     * 画一道光刃：先按“相对相机的世界坐标”平移 pose，再在局部原点画四边形。
     *
     * @param demo 截图模式标记（现在只影响调用方，绘制本身按真实参数走）
     */
    private static void drawWave(PoseStack pose, Quaternionf camRot, Vec3 cam, Wave wave,
                                 float frame, float scale) {
        float t = (frame - wave.startTick()) / wave.life();
        if (t < 0.0F || t >= 1.0F) {
            return;
        }
        float ease = 1.0F - (1.0F - t) * (1.0F - t);
        Vec3 dir = wave.dir();
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 side = dir.cross(up);
        if (side.lengthSqr() < 1.0E-6D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        }
        side = side.normalize();

        double travel = 1.1D + wave.length() * 0.28D * ease;
        double lateral = (wave.fromRight() ? 1.0D : -1.0D) * 0.30D * (1.0D - ease);
        Vec3 center = wave.origin()
                .add(dir.scale(travel))
                .add(side.scale(lateral))
                .subtract(cam);

        /*
         * 四边形**不面向相机**，而是立在「包含飞行方向的竖直平面」里（由 dir 与世界上方张成）。
         *
         *  - 施法者站在正后方，视线几乎平行于这个平面 → 看到的是接近侧对的一条斜线；
         *  - 旁观的玩家视线垂直于这个平面 → 看到完整的半月弧。
         *
         * 平面内的长轴故意斜着（左右交替翻向），所以自己看是“斜线”而不是竖线。
         */
        double slant = Math.toRadians(wave.fromRight() ? 34.0D : -34.0D);
        Vec3 longAxis = dir.scale(Math.sin(slant)).add(up.scale(Math.cos(slant))).normalize();
        Vec3 shortAxis = dir.scale(-Math.cos(slant)).add(up.scale(Math.sin(slant))).normalize();

        float width = (2.3F + 1.1F * t) * scale;   // 弧长（平面内）
        float band = width * 0.50F;                // 弧带宽（平面内）
        float alpha = smoothstep(Math.min(1.0F, t / 0.12F)) * (float) Math.pow(1.0F - t, 1.5D);

        float[] rgb = tint(wave.persona());
        float u0 = wave.fromRight() ? 1.0F : 0.0F;
        float u1 = wave.fromRight() ? 0.0F : 1.0F;

        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        var matrix = pose.last().pose();

        /*
         * 厚度：沿平面法线叠三层。侧看时三层重合，弧面不变；
         * 自己正对着看时三层并排，才呈现为一条有宽度的斜线。
         */
        for (int layer = -1; layer <= 1; layer++) {
            Vec3 offset = side.scale(layer * 0.075D);
            float a = layer == 0 ? alpha * 0.92F : alpha * 0.50F;
            emitQuad(matrix, offset, longAxis, shortAxis,
                    width * 0.5F, band * 0.5F,
                    rgb[0], rgb[1], rgb[2], a, u0, 0.18F, u1, 0.82F);
        }
        pose.popPose();
    }

    /** 往 Billboards 已开启的批次里写一个平行四边形：中心偏移 + 两个平面内轴向量。 */
    private static void emitQuad(org.joml.Matrix4f m, Vec3 offset, Vec3 longAxis, Vec3 shortAxis,
                                 float halfLong, float halfShort,
                                 float r, float g, float b, float alpha,
                                 float u0, float v0, float u1, float v1) {
        var buffer = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
        float ox = (float) offset.x;
        float oy = (float) offset.y;
        float oz = (float) offset.z;
        float lx = (float) longAxis.x * halfLong;
        float ly = (float) longAxis.y * halfLong;
        float lz = (float) longAxis.z * halfLong;
        float sx = (float) shortAxis.x * halfShort;
        float sy = (float) shortAxis.y * halfShort;
        float sz = (float) shortAxis.z * halfShort;
        float a = Math.max(0.0F, Math.min(1.0F, alpha));

        // 左下 → 右下 → 右上 → 左上
        buffer.vertex(m, ox - lx + sx, oy - ly + sy, oz - lz + sz).uv(u0, v0).color(r, g, b, a).endVertex();
        buffer.vertex(m, ox + lx + sx, oy + ly + sy, oz + lz + sz).uv(u1, v0).color(r, g, b, a).endVertex();
        buffer.vertex(m, ox + lx - sx, oy + ly - sy, oz + lz - sz).uv(u1, v1).color(r, g, b, a).endVertex();
        buffer.vertex(m, ox - lx - sx, oy - ly - sy, oz - lz - sz).uv(u0, v1).color(r, g, b, a).endVertex();
    }
}
