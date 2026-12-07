package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.client.fx.Billboards;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 剑气的表现层：**左右交替的半月光刃**。
 *
 * <p>服务端只在真正出刀时发一个 {@code SwordWaveFx}（起点 / 朝向 / 左还是右 / 性格 / 长度），
 * 这里把它记成一条存活 9 tick 的“光刃”，每帧画一片贴图四边形：
 * 从身前推出、一边推进一边放大、末端淡出。</p>
 *
 * <p>为什么放客户端：剑气是纯表现，不该占用实体或粒子名额；同一道波所有玩家看到的方向一致，
 * 因为左/右是服务端轮完再写进包里的。</p>
 *
 * <p>贴图 {@code sword_wave_crescent.png} 是白色的，靠顶点色染成性格色——
 * 想换美术只要同名替换 PNG 即可，不用改代码。</p>
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientSwordWave {

    /** 一道光刃存活多久（tick）。9 tick ≈ 0.45 秒，够看清又不拖沓。 */
    private static final int LIFE_TICKS = 9;
    /** 同时最多画几道：连点时的上限，防止刷屏。 */
    private static final int MAX_ACTIVE = 24;

    private record Wave(Vec3 origin, Vec3 dir, boolean fromRight, LifePersona persona,
                        float length, long startTick, int life) {
    }

    private static final List<Wave> ACTIVE = new ArrayList<>();
    private static long ticks;
    private static boolean broken;

    private LifeClientSwordWave() {
    }

    /**
     * 收一道剑气（由网络包在客户端主线程调用）。
     *
     * @param fromRight 是否从右侧挥出（决定镜像与倾斜方向）
     */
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

    /** 供调试 / 测试观察：当前有几道还在画。 */
    public static int activeCount() {
        return ACTIVE.size();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        ticks++;
        if (ACTIVE.isEmpty()) {
            return;
        }
        ACTIVE.removeIf(wave -> ticks - wave.startTick() >= wave.life());
    }

    /** 性格色：光刃本体用这个染，内芯留白提亮。 */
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
        try {
            float frame = ticks + event.getPartialTick();
            Vec3 cam = event.getCamera().getPosition();
            Matrix4f matrix = event.getPoseStack().last().pose();
            org.joml.Quaternionf camRot = event.getCamera().rotation();
            float scale = intensity >= 2 ? 1.25F : 1.0F;

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            Billboards.begin(LifeClientTextures.SWORD_WAVE_CRESCENT);
            for (Wave wave : ACTIVE) {
                draw(matrix, camRot, cam, wave, frame, scale);
            }
            Billboards.end();
        } catch (RuntimeException exception) {
            // 特效层出错不该把整局游戏带走；关掉自己并记一次日志
            broken = true;
            LifeEnchant.LOGGER.error("[weapon_spirit] 剑气特效渲染失败，已关闭：{}", exception.toString());
        }
    }

    private static void draw(Matrix4f matrix, org.joml.Quaternionf camRot, Vec3 cam, Wave wave,
                             float frame, float scale) {
        float t = (frame - wave.startTick()) / wave.life();
        if (t < 0.0F || t >= 1.0F) {
            return;
        }
        // 推出去的速度：前段快、后段收
        float ease = 1.0F - (1.0F - t) * (1.0F - t);
        Vec3 dir = wave.dir();
        // 水平右向量：用来把起手位置偏到左/右一侧
        Vec3 side = new Vec3(-dir.z, 0.0D, dir.x);
        if (side.lengthSqr() < 1.0E-6D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        }
        side = side.normalize();

        double travel = 0.9D + wave.length() * 0.85D * ease;
        // 起手时偏向出刀一侧，随推进回到中线——看起来像从侧后方扫过来
        double lateral = (wave.fromRight() ? 1.0D : -1.0D) * 0.85D * (1.0D - ease);
        Vec3 center = wave.origin()
                .add(dir.scale(travel))
                .add(side.scale(lateral))
                .add(0.0D, 0.35D + 0.25D * t, 0.0D)
                .subtract(cam);

        float yaw = (float) Math.toDegrees(Math.atan2(dir.x, dir.z));
        // 倾斜方向跟着出刀侧翻，左右交替时肉眼一眼能看出区别
        float tilt = wave.fromRight() ? -16.0F : 16.0F;
        float rot = yaw + 90.0F + tilt;

        float width = (wave.length() * 1.45F + 1.2F * t) * scale;
        float height = width * 0.5F;
        float alpha = smoothstep(Math.min(1.0F, t / 0.12F)) * (float) Math.pow(1.0F - t, 1.6D);

        float[] rgb = tint(wave.persona());
        float u0 = wave.fromRight() ? 1.0F : 0.0F;
        float u1 = wave.fromRight() ? 0.0F : 1.0F;

        // 外圈：性格色的光刃
        Billboards.billboard(matrix, camRot,
                (float) center.x, (float) center.y, (float) center.z,
                width, height, rot,
                rgb[0], rgb[1], rgb[2], alpha * 0.9F,
                u0, 0.0F, u1, 1.0F);
        // 内芯：更小更白，给刃口一点锐利感
        Billboards.billboard(matrix, camRot,
                (float) center.x, (float) center.y, (float) center.z,
                width * 0.68F, height * 0.68F, rot,
                1.0F, 1.0F, 1.0F, alpha * 0.85F,
                u0, 0.06F, u1, 0.94F);
    }
}
