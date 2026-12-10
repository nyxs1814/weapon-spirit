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
                        float length, long startTick, int life, boolean cross) {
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
                           boolean fromRight, int personaOrdinal, float length, boolean cross) {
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
                Math.max(1.5F, Math.min(160.0F, length)), ticks, LIFE_TICKS, cross));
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
        var location = LifeClientTextures.GLOW_V2;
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
                (ticks / 6) % 2 == 1, LifePersona.COLD.ordinal(), 4.5F, false);
        if (ticks % 12 == 0) {
            // 横向飞：相机正好在它的侧面，看到的是“半月弧”
            Vec3 right = new Vec3(-look.z, 0.0D, look.x);
            if (right.lengthSqr() > 1.0E-6D) {
                right = right.normalize();
                add(eye.x, eye.y, eye.z, (float) right.x, 0.0F, (float) right.z,
                        false, LifePersona.SUNNY.ordinal(), 4.5F, false);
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
            Billboards.begin(LifeClientTextures.GLOW_V2);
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
        if (wave.cross()) {
            drawChargedCross(pose, cam, wave, t);
            return;
        }
        float ease = 1.0F - (1.0F - t) * (1.0F - t);
        Vec3 dir = wave.dir();
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 normal = dir.cross(up);
        if (normal.lengthSqr() < 1.0E-6D) {
            normal = new Vec3(1.0D, 0.0D, 0.0D);
        }
        normal = normal.normalize();

        double travel = 1.1D + wave.length() * 0.28D * ease;
        double lateral = (wave.fromRight() ? 1.0D : -1.0D) * 0.30D * (1.0D - ease);
        Vec3 center = wave.origin()
                .add(dir.scale(travel))
                .add(normal.scale(lateral))
                .subtract(cam);

        /*
         * 弧带是**真几何**：在一张由「飞行方向 × 世界上方」张成的竖直平面里，
         * 以 center 后面一点为圆心画一段圆弧，弧带中间厚、两端收尖。
         *
         *  - 施法者站在正后方，视线平行于这个平面 → 只看到薄薄一条斜线；
         *  - 旁观者视线垂直于平面 → 看到完整的半月弧。
         *
         * 弧面靠顶点生成，不依赖任何新贴图（贴图只用工程里既有的柔光图做边缘衰减），
         * 所以不会再出现“紫黑块”。
         */
        // 尺寸跟着长度走：词条剑气射程翻倍（4.5→9），怠惰半档 5 倍、满档 10 倍
        float sizeFactor = (float) Math.max(0.6D, Math.min(30.0D, wave.length() / 4.5D));
        float radius = (1.05F + 0.55F * t) * scale * sizeFactor;
        float halfWidth = radius * 0.16F;              // 弧带半厚（平面内）
        float arcSpan = (float) Math.toRadians(62.0D); // 弧张角一半
        float alpha = smoothstep(Math.min(1.0F, t / 0.12F)) * (float) Math.pow(1.0F - t, 1.5D);

        float[] rgb = tint(wave.persona());
        float lean = wave.fromRight() ? 1.0F : -1.0F;   // 左右交替时整条弧的倾斜反向

        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        var matrix = pose.last().pose();

        for (int layer = -1; layer <= 1; layer++) {
            Vec3 shift = normal.scale(layer * 0.055D);
            float layerAlpha = layer == 0 ? alpha * 1.0F : alpha * 0.70F;
            emitArc(matrix, shift, dir, up, radius, halfWidth, arcSpan, lean,
                    rgb[0], rgb[1], rgb[2], layerAlpha);
            if (wave.cross()) {
                // 十字剑气：两条弧反向大幅倾斜（±52°），从玩家视角看就是一个明显的大 X
                emitArc(matrix, shift, dir, up, radius, halfWidth * 1.35F, arcSpan * 1.15F, -lean,
                        rgb[0], rgb[1], rgb[2], layerAlpha);
            }
        }
        pose.popPose();
    }

    /**
     * 写一段沿圆弧的四边形带。
     *
     * @param center   弧心（局部坐标，相对 pose 原点）
     * @param dir      飞行方向（平面内）
     * @param up       世界上方（平面内）
     * @param radius   弧半径
     * @param halfWidth 弧带半厚
     * @param span     半张角（弧度）
     * @param lean     左右倾斜：把整段弧绕平面法线掰一点，左右交替时明显不同
     */
    private static void emitArc(org.joml.Matrix4f m, Vec3 center, Vec3 dir, Vec3 up,
                                float radius, float halfWidth, float span, float lean,
                                float r, float g, float b, float alpha) {
        final int steps = 9;
        var buffer = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
        float leanRad = (float) Math.toRadians(lean * 52.0D);
        float cosLean = (float) Math.cos(leanRad);
        float sinLean = (float) Math.sin(leanRad);

        // 平面内的两根轴：沿飞行方向(前) 与 世界上方
        // 弧心放在 center 后方，弧朝前鼓出
        Vec3 origin = center.add(dir.scale(-radius * 0.35D));

        float[][] inner = new float[steps + 1][3];
        float[][] outer = new float[steps + 1][3];
        float[] bandV = new float[steps + 1];

        for (int i = 0; i <= steps; i++) {
            float u = i / (float) steps;                 // 0..1
            float angle = (u * 2.0F - 1.0F) * span;      // -span..+span
            // 中间厚、两端收尖
            float taper = (float) Math.pow(Math.cos((u * 2.0F - 1.0F) * Math.PI * 0.5D), 0.7D);
            float w = halfWidth * Math.max(0.05F, taper);

            // 弧上的点：forward = cos(angle)，up = sin(angle)
            float f = (float) Math.cos(angle) * radius;
            float h = (float) Math.sin(angle) * radius;
            // 平面内再按 lean 转一下
            float ff = f * cosLean - h * sinLean;
            float hh = f * sinLean + h * cosLean;

            // 径向单位向量（用于弧带厚度）
            float rf = (float) Math.cos(angle) * cosLean - (float) Math.sin(angle) * sinLean;
            float rh = (float) Math.cos(angle) * sinLean + (float) Math.sin(angle) * cosLean;

            float baseX = (float) (origin.x + dir.x * ff + up.x * hh);
            float baseY = (float) (origin.y + dir.y * ff + up.y * hh);
            float baseZ = (float) (origin.z + dir.z * ff + up.z * hh);

            float nx = (float) (dir.x * rf + up.x * rh);
            float ny = (float) (dir.y * rf + up.y * rh);
            float nz = (float) (dir.z * rf + up.z * rh);

            inner[i][0] = baseX - nx * w;
            inner[i][1] = baseY - ny * w;
            inner[i][2] = baseZ - nz * w;
            outer[i][0] = baseX + nx * w;
            outer[i][1] = baseY + ny * w;
            outer[i][2] = baseZ + nz * w;
            bandV[i] = taper;
        }

        for (int i = 0; i < steps; i++) {
            float a0 = alpha * bandV[i];
            float a1 = alpha * bandV[i + 1];
            /*
             * 只取柔光贴图中心的一竖条（u 固定 0.5，v 从 0.30 到 0.70）：
             * 弧带横截面的柔边来自贴图，长度方向的收尖交给顶点 alpha。
             * 早先把圆弧参数映射到 u 上，正好撞进贴图的边缘透明区，整条弧被吃没了。
             */
            vertex(buffer, m, inner[i], 0.5F, 0.34F, r, g, b, a0);
            vertex(buffer, m, outer[i], 0.5F, 0.66F, r, g, b, a0);
            vertex(buffer, m, outer[i + 1], 0.5F, 0.66F, r, g, b, a1);
            vertex(buffer, m, inner[i + 1], 0.5F, 0.34F, r, g, b, a1);
        }
    }

    /** A cross in the plane perpendicular to travel, never an edge-on pair of arcs. */
    private static void drawChargedCross(PoseStack pose, Vec3 camera, Wave wave, float t) {
        Vec3 forward = wave.dir().normalize();
        Vec3 right = forward.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 1.0E-6D) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = right.cross(forward).normalize();
        // Same half-width / length ratio as the server sweep; visual traverses the full reach.
        double extent = wave.length() * (2.2D / 9.0D);
        double travel = Math.max(0.75D, wave.length() * t);
        Vec3 center = wave.origin().add(forward.scale(travel)).subtract(camera);
        float[] color = tint(wave.persona());
        float alpha = Math.min(1.0F, t / 0.06F) * Math.min(1.0F, (1.0F - t) / 0.18F);
        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        var matrix = pose.last().pose();
        for (int sign : new int[]{-1, 1}) {
            Vec3 axis = right.add(up.scale(sign)).normalize();
            Vec3 across = right.subtract(up.scale(sign)).normalize();
            // Soft outer glow and a narrow, bright core use the existing bundled glow texture.
            for (int layer = 0; layer < 2; layer++) {
                double width = Math.max(0.08D, extent * (layer == 0 ? 0.075D : 0.025D));
                float opacity = alpha * (layer == 0 ? 0.48F : 1.0F);
                float r = layer == 0 ? color[0] : 1.0F;
                float g = layer == 0 ? color[1] : 0.96F;
                float b = layer == 0 ? color[2] : 0.90F;
                var buffer = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
                final int segments = 16;
                for (int i = 0; i < segments; i++) {
                    double a = -1.0D + 2.0D * i / segments;
                    double z = -1.0D + 2.0D * (i + 1) / segments;
                    Vec3 first = axis.scale(extent * a);
                    Vec3 last = axis.scale(extent * z);
                    Vec3 w0 = across.scale(width * (0.15D + 0.85D * (1.0D - Math.abs(a))));
                    Vec3 w1 = across.scale(width * (0.15D + 0.85D * (1.0D - Math.abs(z))));
                    vertex(buffer, matrix, coords(first.subtract(w0)), .5F, .34F, r,g,b,opacity);
                    vertex(buffer, matrix, coords(first.add(w0)), .5F, .66F, r,g,b,opacity);
                    vertex(buffer, matrix, coords(last.add(w1)), .5F, .66F, r,g,b,opacity);
                    vertex(buffer, matrix, coords(last.subtract(w1)), .5F, .34F, r,g,b,opacity);
                }
            }
        }
        pose.popPose();
    }

    private static float[] coords(Vec3 point) {
        return new float[]{(float) point.x, (float) point.y, (float) point.z};
    }

    private static void vertex(com.mojang.blaze3d.vertex.BufferBuilder buffer, org.joml.Matrix4f m,
                               float[] p, float u, float v, float r, float g, float b, float a) {
        buffer.vertex(m, p[0], p[1], p[2]).uv(u, v)
                .color(r, g, b, Math.max(0.0F, Math.min(1.0F, a))).endVertex();
    }
}
