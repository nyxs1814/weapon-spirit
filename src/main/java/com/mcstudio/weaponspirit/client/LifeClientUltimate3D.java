package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.client.fx.Billboards;
import com.mcstudio.weaponspirit.client.fx.Geometry;
import com.mcstudio.weaponspirit.config.LifeConfig;
import com.mcstudio.weaponspirit.evolution.UltimateNumbers;
import com.mcstudio.weaponspirit.util.LifePersona;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.List;

/**
 * 大招的 3D 实体特效（第 4 期重做 + 贴图接驳）。
 *
 * 渲染分四层，顺序固定：
 * <ol>
 *   <li><b>暗色几何</b>（普通 alpha）：乌云团、裂口里的纯黑；</li>
 *   <li><b>暗色贴图</b>（普通 alpha）：`cloud_soft` 柔边云、`space_tear` 宇宙底；</li>
 *   <li><b>发光几何</b>（加色）：日轮球体、光柱锥台、浮游炮剑身、撕裂面、星场；</li>
 *   <li><b>发光贴图</b>（加色）：日轮表面/日冕/耀斑、光柱纹理/地面魔法阵、雪花、浮游炮光晕与冰核、紫色裂隙、星尘。</li>
 * </ol>
 *
 * 为什么几何和贴图都要：几何保证任何镜头角度都立得住（贴片一转就塌），
 * 贴图补上柔边、内部纹理与星点（纯几何会显得像“塑料块”）。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LifeClientUltimate3D {

    private static LifePersona persona;
    private static boolean bow;
    private static int stage;
    private static int funnelCount;
    private static List<com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan> pillars = List.of();
    private static Vec3 center = Vec3.ZERO;
    private static int casterId = -1;
    private static long startTick;
    private static long untilTick;
    private static long ticks;
    private static boolean broken;
    private static int failures;

    /** 施法瞬间的快照：一次性爆发（傲娇 / 病娇）只认它，不跟玩家走。 */
    private static float axisX;
    private static float axisY;
    private static float axisZ = 1.0F;
    /** >0 表示这是一次性演出：特效沿 axis 推进，lifeTicks 用完立刻消失。 */
    private static int lifeTicks;
    /** true = 锚定世界坐标（爆发）；false = 跟着施法者走（领域型）。 */
    private static boolean anchored;

    private LifeClientUltimate3D() {
    }

    public static void start(int personaOrdinal, boolean bowCasting, int durationTicks,
                             double x, double y, double z, int casterEntityId, int stageValue,
                             List<com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan> plans,
                             int funnels, float dirX, float dirY, float dirZ,
                             int lifeTicksValue, boolean anchoredValue) {
        LifePersona[] values = LifePersona.values();
        if (personaOrdinal < 0 || personaOrdinal >= values.length) {
            return;
        }
        persona = values[personaOrdinal];
        bow = bowCasting;
        stage = Math.max(0, stageValue);
        funnelCount = Math.max(0, funnels);
        pillars = plans == null ? List.of() : List.copyOf(plans);
        center = new Vec3(x, y, z);
        casterId = casterEntityId;
        axisX = dirX;
        axisY = dirY;
        axisZ = dirZ;
        if (Math.abs(axisX) + Math.abs(axisY) + Math.abs(axisZ) < 1.0E-4F) {
            axisX = 0.0F;
            axisY = 0.0F;
            axisZ = 1.0F;
        }
        lifeTicks = Math.max(0, lifeTicksValue);
        anchored = anchoredValue;
        startTick = ticks;
        untilTick = Math.max(untilTick, ticks + (anchored && lifeTicks > 0 ? lifeTicks : durationTicks));
        failures = 0;
        // 自动截图跟着“这次大招”排期（按固定 tick 拍会错位，见 DevCapture 注释）
        com.mcstudio.weaponspirit.dev.DevCapture.markCast();
    }

    /** 客户端 tick 计数（= startTick 用的同一套计时，别拿 gameTime 混用）。 */
    public static long ticksNow() {
        return ticks;
    }

    public static boolean active() {
        return persona != null && ticks < untilTick;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        ticks++;
        if (persona != null && ticks >= untilTick) {
            persona = null;
            pillars = List.of();
            funnelCount = 0;
        }
    }

    private static Vec3 origin() {
        if (anchored) {
            return center; // 一次性演出：钉在施法瞬间的位置，不跟玩家走
        }
        var minecraft = Minecraft.getInstance();
        if (casterId > 0 && minecraft.level != null) {
            var entity = minecraft.level.getEntity(casterId);
            if (entity != null) {
                return entity.position();
            }
        }
        return center;
    }

    /** 施法瞬间的朝向（单位向量）。一次性演出沿它推进，领域型用实时视角。 */
    private static float[] axis() {
        if (anchored) {
            return normalize(axisX, axisY, axisZ);
        }
        return lookXZ();
    }

    private static float[] normalize(float x, float y, float z) {
        float len = (float) Math.sqrt(x * x + y * y + z * z);
        if (len < 1.0E-4F) {
            return new float[]{0.0F, 0.0F, 1.0F};
        }
        return new float[]{x / len, y / len, z / len};
    }

    /** 一次性演出的推进进度 0→1；领域型恒为 0。 */
    private static float burstProgress(float frame) {
        if (!anchored || lifeTicks <= 0) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, (frame - startTick) / lifeTicks));
    }

    /** 一次性演出此刻的“刀锋位置”：从身边 1.5 格快速推出去，到 12 格处消失。 */
    private static float burstAdvance(float frame, float min, float max) {
        float p = burstProgress(frame);
        // 前 40% 时间内冲出去（快），后面基本停住并淡出
        float eased = 1.0F - (1.0F - Math.min(1.0F, p / 0.4F)) * (1.0F - Math.min(1.0F, p / 0.4F));
        return min + (max - min) * eased;
    }

    /** 一次性演出的透明度：**第一帧就可看见**（之前从 0 开始，配合 18 tick 寿命很容易整个被错过）。 */
    private static float burstAlpha(float frame) {
        float p = burstProgress(frame);
        float in = 0.75F + 0.25F * Math.min(1.0F, p / 0.12F);
        float out = Math.max(0.0F, 1.0F - Math.max(0.0F, (p - 0.45F) / 0.55F));
        return in * out;
    }

    private static float smoothstep(float t) {
        float x = Math.max(0.0F, Math.min(1.0F, t));
        return x * x * (3.0F - 2.0F * x);
    }

    /** 日轮位置（前上方 12 格）与半径；几何层与贴图层共用同一份，避免错位。 */
    private static float[] sunFrame(float frame) {
        float[] look = lookXZ();
        float pulse = 0.92F + 0.08F * (float) Math.sin(frame * 0.09F);
        float radius = (2.2F + 0.12F * stage) * pulse;
        return new float[]{look[0] * 12.0F, 6.5F, look[2] * 12.0F, radius};
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (broken || persona == null || ticks >= untilTick) {
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        if (!LifeClientScreenFx.allowed()) {
            return;
        }
        int intensity = LifeConfig.fxIntensity();
        if (intensity <= 0) {
            return;
        }
        try {
            LifeClientTextures.ensureRegistered();
            float frame = ticks + event.getPartialTick();
            float fade;
            if (anchored && lifeTicks > 0) {
                // 一次性演出：寿命用完直接收工，不留在世界里
                if (frame - startTick > lifeTicks) {
                    return;
                }
                fade = burstAlpha(frame);
            } else {
                float fadeIn = smoothstep((frame - startTick) / 8.0F);
                float fadeOut = smoothstep((untilTick - frame) / 25.0F);
                fade = fadeIn * fadeOut;
            }
            Vec3 cam = event.getCamera().getPosition();
            Quaternionf cameraRotation = event.getCamera().rotation();
            Vec3 local = origin().subtract(cam);
            PoseStack pose = event.getPoseStack();

            pose.pushPose();
            pose.translate(local.x, local.y, local.z);
            Matrix4f matrix = pose.last().pose();

            RenderSystem.depthMask(false);
            // 一次性爆发（傲娇 / 病娇的刀锋）**关掉深度测试**：
            // 它是“贴着你砍出去的一道裂口”，如果保留深度测试，低头砍怪时整段会被地形挡掉，
            // 表现就是“近战大招特效不见了”（用户报的）。领域型仍要深度测试，否则光柱会穿山。
            if (anchored && lifeTicks > 0) {
                RenderSystem.disableDepthTest();
            } else {
                RenderSystem.enableDepthTest();
            }
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            // ---- 1/2：暗色层（普通 alpha —— 加色混合画不出黑） ----
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            // 关键：每个批次都用 try/finally 保证收尾。
            // 之前某个绘制抛异常 → flush() 被跳过 → Tesselator 的 BufferBuilder 一直停在“building”，
            // 之后连 HUD 的 blit 都会抛 Already building 直接崩游戏。
            try {
                Geometry.begin();
                darkGeometry(matrix, frame, fade, intensity);
            } finally {
                Geometry.flush();
            }
            try {
                darkTextures(matrix, cameraRotation, frame, fade, intensity);
            } finally {
                Billboards.end();
            }

            // ---- 3/4：发光层（加色） ----
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            try {
                Geometry.begin();
                glowGeometry(matrix, frame, fade, intensity);
            } finally {
                Geometry.flush();
            }
            try {
                glowTextures(matrix, cameraRotation, frame, fade, intensity);
            } finally {
                Billboards.end();
            }

            pose.popPose();

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
        } catch (Throwable throwable) {
            // 一次渲染异常不要把整层特效永久关掉：记 3 次再停，方便排查又不至于整局没有特效
            if (++failures >= 3) {
                broken = true;
                LifeEnchant.LOGGER.error("[weapon_spirit] 3D 大招特效连续 3 次渲染失败，已关闭", throwable);
            } else {
                LifeEnchant.LOGGER.error("[weapon_spirit] 3D 大招特效渲染异常（第 {} 次）", failures, throwable);
            }
        }
    }

    // ================================================================== 暗色层

    private static void darkGeometry(Matrix4f m, float frame, float fade, int intensity) {
        switch (persona) {
            case COLD -> snowClouds(m, frame, fade, intensity);
            case TAUNT -> tauntRiftInterior(m, frame, fade);
            case YANDERE -> yandereSpace(m, frame, fade);
            default -> {
            }
        }
    }

    private static void darkTextures(Matrix4f m, Quaternionf cam, float frame, float fade, int intensity) {
        switch (persona) {
            case COLD -> cloudTextures(m, cam, frame, fade, intensity);
            case YANDERE -> {
                // 第 32 期：旧的 space_tear / void_grit 层已删（边缘太硬，用户要求去掉），
                // 现在刀锋只用 V4 的三张贴图（见 yandereTextures）。
            }
            case SUNNY -> sunnyPlate(sunnyAnchor(m), frame, fade);
            default -> {
            }
        }
    }

    /**
     * 阳光远程：地面上那块**放大的魔法阵**。
     *
     * 第 17 期：原来这里是 Blockbench 的符文石板模型（方盘 + 不透明度 0.85），
     * 又大又方、还跟着玩家平移，非常挡视野。现在换成三层圆形魔法阵，
     * 不透明度压到 0.10–0.22，只当“地面的阵纹光”，不再遮视线。
     */
    private static void sunnyPlate(Matrix4f m, float frame, float fade) {
        if (!bow || pillars.isEmpty()) {
            return;
        }
        float cx = 0.0F;
        float cz = 0.0F;
        float cy = 0.0F;
        for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
            cx += (float) plan.dx();
            cy += (float) plan.dy();
            cz += (float) plan.dz();
        }
        cx /= pillars.size();
        cy /= pillars.size();
        cz /= pillars.size();
        float ring = 0.0F;
        for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
            ring = Math.max(ring, (float) Math.hypot(plan.dx() - cx, plan.dz() - cz));
        }
        float size = Math.max(14.0F, ring * 2.8F);
        int magicFrame = (int) ((frame / 5.0F) % LifeClientTextures.MAGIC_FRAMES);
        float v0 = magicFrame / (float) LifeClientTextures.MAGIC_FRAMES;
        float v1 = v0 + 1.0F / LifeClientTextures.MAGIC_FRAMES;

        Billboards.begin(LifeClientTextures.MAGIC_CIRCLE_STATIC);
        Billboards.flat(m, cx, cy + 0.06F, cz, size, size, -frame * 0.8F,
                1.0F, 0.95F, 0.70F, 0.22F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        Billboards.begin(LifeClientTextures.MAGIC_CIRCLE_ANIM);
        Billboards.flat(m, cx, cy + 0.04F, cz, size * 0.78F, size * 0.78F, frame * 1.1F,
                1.0F, 0.90F, 0.62F, 0.16F * fade, 0.0F, v0, 1.0F, v1);
        Billboards.end();

        Billboards.begin(LifeClientTextures.RING_V2);
        Billboards.flat(m, cx, cy + 0.03F, cz, size * 1.02F, size * 1.02F, frame * 0.6F,
                1.0F, 0.92F, 0.66F, 0.10F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();
    }
    /** 高冷：压得很低的乌云垛（几团压扁的球），确实会遮住头顶的光。 */
    private static void snowClouds(Matrix4f m, float frame, float fade, int intensity) {
        int blobs = intensity >= 2 ? 12 : 9;
        for (int i = 0; i < blobs; i++) {
            double angle = Math.toRadians(i * (360.0D / blobs) + frame * 0.25D);
            double spread = 3.2D + (i % 4) * 1.7D;
            float x = (float) Math.cos(angle) * (float) spread;
            float z = (float) Math.sin(angle) * (float) spread;
            float y = 11.0F + (i % 3) * 0.8F + (float) Math.sin(frame * 0.03F + i) * 0.22F;
            Geometry.orb(m, x, y, z, 4.2F, 0.85F, 4.2F, 14, 8,
                    0.20F, 0.24F, 0.34F, 0.30F * fade);
            Geometry.orb(m, x, y - 0.35F, z, 3.0F, 0.60F, 3.0F, 12, 7,
                    0.12F, 0.15F, 0.24F, 0.26F * fade);
        }
    }

    /** 高冷：在云团外面再叠一层 `cloud_soft` 柔边贴图，把球面棱角吃掉。 */
    private static void cloudTextures(Matrix4f m, Quaternionf cam, float frame, float fade, int intensity) {
        Billboards.begin(LifeClientTextures.CLOUD_SOFT);
        int puffs = intensity >= 2 ? 10 : 7;
        for (int i = 0; i < puffs; i++) {
            double angle = Math.toRadians(i * (360.0D / puffs) + frame * 0.22D + 12.0D);
            double spread = 3.6D + (i % 3) * 1.8D;
            float x = (float) Math.cos(angle) * (float) spread;
            float z = (float) Math.sin(angle) * (float) spread;
            float y = 11.4F + (i % 2) * 0.7F + (float) Math.sin(frame * 0.025F + i * 1.3F) * 0.25F;
            float size = 6.5F + (i % 3) * 1.4F;
            // cloud_soft 本身是深灰柔边，这里只压一点冷色、靠 alpha 叠厚度
            Billboards.billboard(m, cam, x, y, z, size, size * 0.55F,
                    (float) (i * 23.0D + frame * 0.3D),
                    0.30F, 0.34F, 0.44F, 0.55F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();

        // 云缘：只有边缘有密度的柔边层，把云团接缝糊掉
        Billboards.begin(LifeClientTextures.CLOUD_EDGE);
        for (int i = 0; i < puffs; i++) {
            double angle = Math.toRadians(i * (360.0D / puffs) + frame * 0.18D + 24.0D);
            double spread = 3.0D + (i % 3) * 2.1D;
            float x = (float) Math.cos(angle) * (float) spread;
            float z = (float) Math.sin(angle) * (float) spread;
            float y = 11.8F + (i % 2) * 0.8F;
            float size = 8.0F + (i % 3) * 1.6F;
            Billboards.billboard(m, cam, x, y, z, size, size * 0.6F,
                    (float) (i * 41.0D - frame * 0.25D),
                    0.26F, 0.30F, 0.40F, 0.42F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();
    }

    /**
     * 傲娇近战：身前扇形撕裂的“底色”。
     *
     * 这里**不能画成近黑**——上一版给的是 0.05/0.01/0.07 的纯黑口，
     * 结果傲娇看起来跟病娇的“切开空间”一模一样（用户报的“傲娇错用了病娇特效”就是这个）。
     * 傲娇的撕裂内部应该是**亮紫色雾**，黑口只属于病娇。
     */
    private static void tauntRiftInterior(Matrix4f m, float frame, float fade) {
        float[] look = axis();
        float rightX = -look[2];
        float rightZ = look[0];
        float advance = burstAdvance(frame, 2.4F, 7.5F);
        if (bow) {
            return; // 弓箭形态是一道光束，不需要裂口
        }
        for (int i = 0; i < 5; i++) {
            double offset = Math.toRadians(-44.0D + i * 22.0D);
            float dx = (float) (look[0] * Math.cos(offset) - look[2] * Math.sin(offset));
            float dz = (float) (look[0] * Math.sin(offset) + look[2] * Math.cos(offset));
            float distance = advance * (0.75F + (i % 3) * 0.12F);
            Geometry.tear(m, dx * distance, 1.2F, dz * distance, -dz, dx,
                    0.8F, 1.4F + (i % 2) * 0.4F, 9, startTick * 977L + i * 31L, 1.0F,
                    0.55F, 0.08F, 0.85F, 0.55F * fade);
        }
    }

    /** 病娇近战：切开空间 —— 裂口沿刀锋快速推出去，内部纯黑 + 星点，随后立刻消失。 */
    private static void yandereSpace(Matrix4f m, float frame, float fade) {
        if (bow) {
            return; // 弓箭形态由黑洞 + 光束负责
        }
        float[] look = axis();
        float rightX = -look[2];
        float rightZ = look[0];
        float advance = burstAdvance(frame, 2.0F, 11.0F);
        Geometry.tear(m, look[0] * advance, 1.5F, look[2] * advance, rightX, rightZ,
                2.4F, 1.9F, 14, startTick * 613L, 0.65F, 0.01F, 0.01F, 0.02F, 0.92F * fade);
        Geometry.stars(m, look[0] * advance, 1.5F, look[2] * advance, 3.6F, 2.6F, 0.8F,
                42, startTick * 37L, 0.075F, 0.85F, 0.90F, 1.0F, 0.80F * fade);
    }
    // ================================================================== 发光层

    private static void glowGeometry(Matrix4f m, float frame, float fade, int intensity) {
        switch (persona) {
            case SUNNY -> sunnyGeometry(sunnyAnchor(m), frame, fade, intensity);
            case COLD -> coldGeometry(m, frame, fade, intensity);
            case TAUNT -> tauntRift(m, frame, fade);
            case YANDERE -> yandereSlash(m, frame, fade);
            default -> {
            }
        }
    }

    private static void glowTextures(Matrix4f m, Quaternionf cam, float frame, float fade, int intensity) {
        switch (persona) {
            case SUNNY -> sunnyTextures(sunnyAnchor(m), cam, frame, fade, intensity);
            case COLD -> coldTextures(m, cam, frame, fade, intensity);
            case TAUNT -> tauntTextures(m, cam, frame, fade);
            case YANDERE -> yandereTextures(m, cam, frame, fade);
            default -> {
            }
        }
    }

    /**
     * 阳光演出钉在**施法地点**。
     *
     * 领域型的 `origin()` 每帧都会取施法者的实时位置（为了让浮游炮跟着人走），
     * 但阳光的光柱/魔法阵是「落在施法瞬间的地面上」的，直接用 origin() 就会整片特效跟着玩家平移
     * —— 用户报的“特效偏移还是跟着玩家”就是这个。这里补上「施法点 − 当前施法者」的偏移。
     */
    /** 阳光近战领域（跟随型）：整个 FX 贴在施法者身上，不再偏移回施法点。 */
    private static boolean sunnyMeleeDomain() {
        return persona == LifePersona.SUNNY && !bow && lifeTicks > 0 && !anchored;
    }

    private static Matrix4f sunnyAnchor(Matrix4f m) {
        if (sunnyMeleeDomain()) {
            return m; // origin() 已经是实时玩家位置 → 直接就地画 = 跟随
        }
        if (anchored) {
            return m;
        }
        Vec3 live = origin();
        float sx = (float) (center.x - live.x);
        float sy = (float) (center.y - live.y);
        float sz = (float) (center.z - live.z);
        if (Math.abs(sx) + Math.abs(sy) + Math.abs(sz) < 1.0E-4F) {
            return m;
        }
        Matrix4f shifted = new Matrix4f(m);
        shifted.translate(sx, sy, sz);
        return shifted;
    }

    // ------------------------------------------------------------------ 阳光

    /** 阳光：日轮球体 + 日冕光刺 + 落地光柱（几何）。 */
    private static void sunnyGeometry(Matrix4f m, float frame, float fade, int intensity) {
        float[] sun = sunFrame(frame);
        float sunX = sun[0];
        float sunY = sun[1];
        float sunZ = sun[2];
        float sunR = sun[3];

        Geometry.orb(m, sunX, sunY, sunZ, sunR, sunR, sunR, 20, 12,
                1.0F, 0.80F, 0.42F, 0.20F * fade);
        Geometry.orb(m, sunX, sunY, sunZ, sunR * 1.7F, sunR * 1.7F, sunR * 1.7F, 14, 9,
                1.0F, 0.72F, 0.30F, 0.05F * fade);

        int spikes = intensity >= 2 ? 12 : 8;
        for (int i = 0; i < spikes; i++) {
            double angle = Math.toRadians(i * (360.0D / spikes) + frame * 1.6D);
            float dx = (float) Math.cos(angle);
            float dz = (float) Math.sin(angle);
            Geometry.rift(m, sunX, sunY, sunZ, dx, 0.06F, dz, sunR * 2.9F, 0.02F,
                    sunR * 0.28F, 2, startTick * 71L + i, 0.2F,
                    1.0F, 0.88F, 0.50F, 0.10F * fade);
        }

        // 弓箭形态：开头一道朝天箭束
        if (bow && frame - startTick < 26.0F) {
            float t = Math.max(0.0F, 1.0F - (frame - startTick) / 26.0F);
            Geometry.beam(m, 0.0F, 1.4F, 0.0F, 0.0F, 30.0F, 0.0F, 0.16F,
                    1.0F, 0.96F, 0.72F, 0.45F * t * fade);
        }

        int seg = intensity >= 2 ? 14 : 10;
        for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
            float dx = (float) plan.dx();
            float dy = (float) plan.dy();
            float dz = (float) plan.dz();
            float radius = (float) plan.radius();
            float elapsed = frame - startTick;
            float delay = plan.delayTicks();
            if (bow) {
                // 远程「日轮箭雨」：光柱**从地面魔法阵里升起来**（新需求），不再从天而降
                if (elapsed < delay) {
                    continue;
                }
                float grow = Math.min(1.0F, (elapsed - delay) / 12.0F);
                float height = 16.0F * grow;
                float breathe = 0.85F + 0.15F * (float) Math.sin(frame * 0.12F + plan.dx());
                Geometry.tube(m, dx, dy, dz, radius * 0.40F * grow, radius * 0.18F * grow, height, seg,
                        1.0F, 0.93F, 0.62F, 0.10F * fade * breathe);
                Geometry.tube(m, dx, dy, dz, radius * 0.09F * grow, radius * 0.05F * grow, height, seg,
                        1.0F, 0.97F, 0.80F, 0.20F * fade * breathe);
                continue;
            }
            if (elapsed < delay) {
                float progress = Math.min(1.0F, elapsed / Math.max(1.0F, delay));
                float bottom = 26.0F * (1.0F - progress);
                Geometry.tube(m, dx, dy + bottom, dz, radius * 0.16F, radius * 0.26F, 32.0F, seg,
                        1.0F, 0.92F, 0.62F, (0.14F + progress * 0.16F) * fade);
                continue;
            }
            float breathe = 0.85F + 0.15F * (float) Math.sin(frame * 0.12F + plan.dx());
            if (!bow) {
                // 近战：一根**更粗、更透明**的圆柱形光柱（避免糊住视野）；顶部收一点，像天光
                float big = radius * 1.65F;
                Geometry.tube(m, dx, dy, dz, big * 0.55F, big * 0.72F, 15.0F, seg + 4,
                        1.0F, 0.90F, 0.55F, 0.035F * fade * breathe);
                Geometry.tube(m, dx, dy, dz, big * 0.30F, big * 0.38F, 15.0F, seg + 4,
                        1.0F, 0.95F, 0.72F, 0.055F * fade * breathe);
                Geometry.tube(m, dx, dy, dz, big * 0.09F, big * 0.12F, 18.0F, seg + 4,
                        1.0F, 0.98F, 0.88F, 0.10F * fade * breathe);
            } else {
                Geometry.tube(m, dx, dy, dz, radius * 0.40F, radius * 0.18F, 16.0F, seg,
                        1.0F, 0.93F, 0.62F, 0.09F * fade * breathe);
                Geometry.tube(m, dx, dy, dz, radius * 0.09F, radius * 0.05F, 16.0F, seg,
                        1.0F, 0.97F, 0.80F, 0.18F * fade * breathe);
            }
            for (int k = 0; k < 4; k++) {
                double a = Math.toRadians(k * 90.0D + frame * 3.0D);
                float rr = radius * 0.55F;
                float lift = ((frame * 0.06F + k * 0.7F) % 3.0F);
                float x = dx + (float) Math.cos(a) * rr;
                float z = dz + (float) Math.sin(a) * rr;
                Geometry.box(m, x, dy + 0.4F + lift, z, 0.10F, 0.10F, 0.10F,
                        1.0F, 0.96F, 0.78F, (bow ? 0.26F : 0.16F) * fade);
            }
        }
    }

    /** 阳光：日轮表面/日冕/耀斑 + 光柱纹理 + 地面魔法阵 + 火点。 */
    private static void sunnyTextures(Matrix4f m, Quaternionf cam, float frame, float fade, int intensity) {
        float[] sun = sunFrame(frame);
        float sunX = sun[0];
        float sunY = sun[1];
        float sunZ = sun[2];
        float sunR = sun[3];

        // 日冕：两层反向慢转的环形贴图
        Billboards.begin(LifeClientTextures.SUN_CORONA);
        Billboards.billboard(m, cam, sunX, sunY, sunZ, sunR * 4.2F, sunR * 4.2F,
                frame * 0.35F, 1.0F, 0.88F, 0.62F, 0.26F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.billboard(m, cam, sunX, sunY, sunZ, sunR * 5.6F, sunR * 5.6F,
                -frame * 0.22F, 1.0F, 0.80F, 0.45F, 0.12F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        // 最外层的大范围淡光晕：把日轮和天空之间的过渡拉软
        Billboards.begin(LifeClientTextures.SUN_HALO_OUTER);
        Billboards.billboard(m, cam, sunX, sunY, sunZ, sunR * 14.0F, sunR * 14.0F,
                frame * 0.1F, 1.0F, 0.92F, 0.72F, 0.16F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        // 日轮表面（叠在球体正面上，给球一点“有纹理”的实感）
        Billboards.begin(LifeClientTextures.SUN_CORE);
        Billboards.billboard(m, cam, sunX, sunY, sunZ, sunR * 2.05F, sunR * 2.05F,
                frame * 0.5F, 1.0F, 0.92F, 0.70F, 0.38F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        // 光刺：用竖直长条贴图绕屏幕平面旋转，形成放射光
        Billboards.begin(LifeClientTextures.SUN);
        int rays = intensity >= 2 ? 10 : 6;
        for (int i = 0; i < rays; i++) {
            float rot = i * (180.0F / rays) + frame * 0.8F;
            Billboards.billboard(m, cam, sunX, sunY, sunZ, sunR * 0.75F, sunR * 8.0F, rot,
                    1.0F, 0.90F, 0.62F, 0.09F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();

        // 最亮的一点
        Billboards.begin(LifeClientTextures.SUN_FLARE);
        Billboards.billboard(m, cam, sunX, sunY, sunZ, sunR * 2.2F, sunR * 2.2F,
                frame * 0.15F, 1.0F, 1.0F, 0.92F, 0.20F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        // 远程「日轮箭雨」第 14 期改版：**每道光柱下面各有一个魔法阵**，
        // 阵在光柱落下前 14 tick 出现，并且从大缩到小（缩到光柱半径附近）——
        // 不再画一个跟着施法者/质心走的大阵。
        float elapsed = frame - startTick;
        if (!bow && !pillars.isEmpty()) {
            // 近战：脚下一个大魔法阵（两层反向旋转），随施法者一起走
            var plan = pillars.get(0);
            int magicFrame = (int) ((frame / 3.0F) % LifeClientTextures.MAGIC_FRAMES);
            float mv0 = magicFrame / (float) LifeClientTextures.MAGIC_FRAMES;
            float mv1 = mv0 + 1.0F / LifeClientTextures.MAGIC_FRAMES;
            float size = (float) plan.radius() * 2.0F;
            Billboards.begin(LifeClientTextures.MAGIC_CIRCLE_ANIM);
            Billboards.flat(m, (float) plan.dx(), (float) plan.dy() + 0.06F, (float) plan.dz(),
                    size, size, frame * 0.5F, 1.0F, 0.94F, 0.70F, 0.26F * fade,
                    0.0F, mv0, 1.0F, mv1);
            Billboards.flat(m, (float) plan.dx(), (float) plan.dy() + 0.05F, (float) plan.dz(),
                    size * 0.72F, size * 0.72F, -frame * 0.35F, 1.0F, 0.90F, 0.58F, 0.14F * fade,
                    0.0F, mv0, 1.0F, mv1);
            Billboards.end();
        }
        if (bow && !pillars.isEmpty()) {
            int magicFrame = (int) ((frame / 3.0F) % LifeClientTextures.MAGIC_FRAMES);
            float mv0 = magicFrame / (float) LifeClientTextures.MAGIC_FRAMES;
            float mv1 = mv0 + 1.0F / LifeClientTextures.MAGIC_FRAMES;
            Billboards.begin(LifeClientTextures.MAGIC_CIRCLE_ANIM);
            for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
                float t = (elapsed - (plan.delayTicks() - 14.0F)) / 18.0F;
                if (t < 0.0F) {
                    continue; // 还没到它
                }
                float shrink = 1.55F - 0.60F * Math.min(1.0F, t);   // 1.55 → 0.95
                float size = Math.max(2.0F, (float) plan.radius() * 2.2F * shrink);
                Billboards.flat(m, (float) plan.dx(), (float) plan.dy() + 0.16F, (float) plan.dz(),
                        size, size, frame * 2.0F + plan.delayTicks() * 11.0F,
                        1.0F, 0.90F, 0.58F, 0.80F * fade, 0.0F, mv0, 1.0F, mv1);
            }
            Billboards.end();
            Billboards.begin(LifeClientTextures.MAGIC_CIRCLE_STATIC);
            for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
                float t = (elapsed - (plan.delayTicks() - 14.0F)) / 18.0F;
                if (t < 0.0F) {
                    continue;
                }
                float shrink = 1.55F - 0.60F * Math.min(1.0F, t);
                float size = Math.max(1.6F, (float) plan.radius() * 1.7F * shrink);
                Billboards.flat(m, (float) plan.dx(), (float) plan.dy() + 0.14F, (float) plan.dz(),
                        size, size, -frame * 7.0F - plan.delayTicks() * 9.0F,
                        1.0F, 0.96F, 0.75F, 0.45F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
            }
            Billboards.end();
            Billboards.begin(LifeClientTextures.RING_V2);
            for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
                float t = (elapsed - (plan.delayTicks() - 14.0F)) / 18.0F;
                if (t < 0.0F) {
                    continue;
                }
                float shrink = 1.55F - 0.60F * Math.min(1.0F, t);
                float size = Math.max(2.4F, (float) plan.radius() * 2.5F * shrink);
                Billboards.flat(m, (float) plan.dx(), (float) plan.dy() + 0.12F, (float) plan.dz(),
                        size, size, frame * 3.0F,
                        1.0F, 0.92F, 0.62F, 0.35F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
            }
            Billboards.end();
        }

        Billboards.begin(bow ? LifeClientTextures.PILLAR_RISE : LifeClientTextures.PILLAR_BEAM);
        for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
            float dx = (float) plan.dx();
            float dy = (float) plan.dy();
            float dz = (float) plan.dz();
            float radius = (float) plan.radius();
            boolean started = elapsed >= plan.delayTicks();
            if (!started) {
                continue;
            }
            if (bow) {
                // 从魔法阵里升起：高度随生长进度增加
                float grow = Math.min(1.0F, (elapsed - plan.delayTicks()) / 12.0F);
                float height = 16.0F * grow;
                Billboards.billboard(m, cam, dx, dy + height * 0.5F, dz, radius * 1.3F, height,
                        frame * 4.0F, 1.0F, 0.94F, 0.72F, 0.24F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
            } else {
                float height = 16.0F;
                Billboards.billboard(m, cam, dx, dy + height * 0.5F, dz, radius * 1.3F, height,
                        frame * 4.0F, 1.0F, 0.94F, 0.72F, 0.22F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
            }
        }
        Billboards.end();

        Billboards.begin(LifeClientTextures.PILLAR_GROUND);
        for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
            if (elapsed < plan.delayTicks()) {
                continue;
            }
            float radius = (float) plan.radius();
            Billboards.flat(m, (float) plan.dx(), (float) plan.dy() + 0.08F, (float) plan.dz(),
                    radius * 2.1F, radius * 2.1F, frame * 6.0F, 1.0F, 0.90F, 0.60F,
                    0.34F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();

        Billboards.begin(LifeClientTextures.SPARK_SOFT);
        for (com.mcstudio.weaponspirit.evolution.UltimateField.PillarPlan plan : pillars) {
            if (elapsed < plan.delayTicks()) {
                continue;
            }
            float radius = (float) plan.radius();
            for (int k = 0; k < 3; k++) {
                double a = Math.toRadians(k * 120.0D + frame * 2.2D + plan.dx() * 13.0D);
                float lift = ((frame * 0.08F + k * 1.1F) % 4.0F);
                Billboards.billboard(m, cam,
                        (float) plan.dx() + (float) Math.cos(a) * radius * 0.6F,
                        (float) plan.dy() + 0.5F + lift,
                        (float) plan.dz() + (float) Math.sin(a) * radius * 0.6F,
                        0.35F, 0.35F, 0.0F, 0.55F, 0.85F, 1.0F, 0.45F * fade,
                        0.0F, 0.0F, 1.0F, 1.0F);
            }
        }
        Billboards.end();
    }

    // ------------------------------------------------------------------ 高冷

    /** 高冷：浮游炮剑身 + 冰束（几何）。近战形态是「霜狱领域」，**没有浮游炮**。 */
    private static void coldGeometry(Matrix4f m, float frame, float fade, int intensity) {
        if (!bow) {
            // 近战：只画脚下霜环（浮游炮的剑身/冰束全部不画，用户报“近战大招还在放浮游炮”）
            Geometry.ring(m, 0.0F, 0.08F, 0.0F, 5.2F, 5.6F, 48,
                    0.66F, 0.92F, 1.0F, 0.34F * fade);
            return;
        }
        int count = Math.max(1, funnelCount > 0 ? funnelCount : UltimateNumbers.funnelCount(stage));
        boolean ranged = bow;
        float orbit = (float) UltimateNumbers.funnelOrbitRadius(ranged);

        for (int i = 0; i < count; i++) {
            double angle = Math.toRadians(i * (360.0D / count) + frame * 3.6D);
            float x = (float) Math.cos(angle) * orbit;
            float z = (float) Math.sin(angle) * orbit;
            float y = 1.5F + 0.35F * i + (float) Math.sin(frame * 0.15F + i) * 0.12F;

            Geometry.blade(m, x, y, z, 0.95F, (float) Math.toDegrees(angle) + 90.0F,
                    -30.0F + (float) Math.sin(frame * 0.1F + i) * 8.0F,
                    0.62F, 0.86F, 1.0F, 0.16F * fade);
            Geometry.blade(m, x, y, z, 0.55F, (float) Math.toDegrees(angle) + 90.0F,
                    -30.0F + (float) Math.sin(frame * 0.1F + i) * 8.0F,
                    0.88F, 0.97F, 1.0F, 0.26F * fade);

            float phase = ((frame - startTick) % 20.0F + 20.0F) % 20.0F;
            if (phase < 6.0F) {
                Vec3 from = origin().add(x, y, z);
                Vec3 target = nearestEnemy(from, UltimateNumbers.funnelRange(ranged));
                float strength = 1.0F - phase / 6.0F;
                if (target != null) {
                    Vec3 rel = target.subtract(origin());
                    Geometry.beam(m, x, y, z, (float) rel.x, (float) rel.y, (float) rel.z, 0.09F,
                            0.62F, 0.90F, 1.0F, 0.42F * strength * fade);
                    Geometry.orb(m, (float) rel.x, (float) rel.y, (float) rel.z, 0.35F, 0.35F, 0.35F,
                            8, 5, 0.75F, 0.95F, 1.0F, 0.34F * strength * fade);
                } else {
                    Geometry.beam(m, x, y, z, x * 1.25F, y + 0.2F, z * 1.25F, 0.08F,
                            0.62F, 0.90F, 1.0F, 0.24F * strength * fade);
                }
            }
        }
    }

    /** 高冷：浮游炮光晕/冰核、雪花、霜环、冰棱。近战形态只有霜环 + 落雪，没有炮体。 */
    private static void coldTextures(Matrix4f m, Quaternionf cam, float frame, float fade, int intensity) {
        // 近战（霜狱领域）：直接跳过炮体/发光/冰核/冰棱，只保留下面共用的落雪、雪幕、霜环
        boolean funnels = bow;
        int count = funnels
                ? Math.max(1, funnelCount > 0 ? funnelCount : UltimateNumbers.funnelCount(stage))
                : 0;
        boolean ranged = bow;
        float orbit = (float) UltimateNumbers.funnelOrbitRadius(ranged);

        // 机体：给过来的 Blockbench 模型（炮管 / 装填舱 / 稳定翼 / 尾部冰晶）。
        // 注意必须画在 Geometry 批次之外：ModelBoxes 自己开一个 BufferBuilder，
        // 嵌在别人的批次里会抛 Already building（真实崩溃过一次）。
        if (funnels) {
            for (int i = 0; i < count; i++) {
            double angle = Math.toRadians(i * (360.0D / count) + frame * 3.6D);
            float x = (float) Math.cos(angle) * orbit;
            float z = (float) Math.sin(angle) * orbit;
            float y = 1.5F + 0.35F * i + (float) Math.sin(frame * 0.15F + i) * 0.12F;
            com.mcstudio.weaponspirit.client.fx.ModelBoxes.draw(m, LifeClientTextures.FUNNEL_BODY_TEX,
                    com.mcstudio.weaponspirit.client.fx.FunnelModel.BOXES,
                    x, y - 0.22F, z, 0.95F, (float) Math.toDegrees(angle) + 90.0F,
                    -14.0F + (float) Math.sin(frame * 0.1F + i) * 6.0F,
                    0.86F, 0.95F, 1.0F, 0.88F * fade);
            }
        }

        // 浮游炮外发光（尺寸别给太大：2.6 会变成两把“白光大剑”糊住视野）
        if (funnels) {
            Billboards.begin(LifeClientTextures.FUNNEL_GLOW);
            for (int i = 0; i < count; i++) {
                double angle = Math.toRadians(i * (360.0D / count) + frame * 3.6D);
                float x = (float) Math.cos(angle) * orbit;
                float z = (float) Math.sin(angle) * orbit;
                float y = 1.5F + 0.35F * i + (float) Math.sin(frame * 0.15F + i) * 0.12F;
                Billboards.billboard(m, cam, x, y, z, 1.7F, 1.9F,
                        (float) Math.toDegrees(angle) + 90.0F, 0.70F, 0.92F, 1.0F,
                        0.30F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
            }
            Billboards.end();

            // 冰核
            Billboards.begin(LifeClientTextures.FUNNEL_CORE);
            for (int i = 0; i < count; i++) {
                double angle = Math.toRadians(i * (360.0D / count) + frame * 3.6D);
                float x = (float) Math.cos(angle) * orbit;
                float z = (float) Math.sin(angle) * orbit;
                float y = 1.5F + 0.35F * i + (float) Math.sin(frame * 0.15F + i) * 0.12F;
                Billboards.billboard(m, cam, x, y, z, 0.8F, 0.8F, frame * 12.0F,
                        0.85F, 0.97F, 1.0F, 0.70F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
            }
            Billboards.end();
        }

        // 落雪
        Billboards.begin(LifeClientTextures.SNOWFLAKE_SOFT);
        int flakes = intensity >= 2 ? 70 : 42;
        for (int i = 0; i < flakes; i++) {
            float seedX = ((i * 73) % 100) / 100.0F - 0.5F;
            float seedZ = ((i * 37) % 100) / 100.0F - 0.5F;
            float speed = 0.10F + ((i * 13) % 10) * 0.012F;
            float t = (frame * speed + i * 0.137F) % 1.0F;
            float x = seedX * 11.0F + (float) Math.sin((frame * 0.4F + i) * 0.6F) * 0.4F;
            float y = 11.0F * (1.0F - t);
            float z = seedZ * 11.0F + (float) Math.cos((frame * 0.3F + i) * 0.5F) * 0.4F;
            Billboards.billboard(m, cam, x, y, z, 0.22F, 0.22F, frame * (2.0F + i % 5),
                    0.92F, 0.98F, 1.0F, 0.55F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();

        // 雪幕：三张大面可平铺的雪，往下缓慢滚 UV，给远景补密度
        Billboards.begin(LifeClientTextures.SNOW_DRIFT);
        for (int i = 0; i < 3; i++) {
            float drift = (frame * 0.004F + i * 0.33F) % 1.0F;
            double a = Math.toRadians(i * 120.0D + frame * 0.15D);
            Billboards.billboard(m, cam,
                    (float) Math.cos(a) * (2.0F + i), 6.0F - drift * 2.0F, (float) Math.sin(a) * (2.0F + i),
                    16.0F, 16.0F, frame * 0.2F, 0.85F, 0.95F, 1.0F, 0.20F * fade,
                    0.0F, drift * 2.0F, 2.0F, drift * 2.0F + 2.0F);
        }
        Billboards.end();

        // 脚下霜环
        Billboards.begin(LifeClientTextures.FROST_RING);
        Billboards.flat(m, 0.0F, 0.06F, 0.0F, orbit * 2.6F, orbit * 2.6F, -frame * 8.0F,
                0.72F, 0.92F, 1.0F, 0.50F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        // 冰棱：在炮位附近飘几片（近战没有炮位，所以不画）
        if (funnels) {
            Billboards.begin(LifeClientTextures.ICE_SHARD_V2);
            for (int i = 0; i < count * 2; i++) {
                double angle = Math.toRadians(i * 40.0D + frame * 1.2D);
                float radius = orbit + 0.9F;
                float x = (float) Math.cos(angle) * radius;
                float z = (float) Math.sin(angle) * radius;
                float y = 0.8F + ((frame * 0.03F + i * 0.3F) % 2.4F);
                Billboards.billboard(m, cam, x, y, z, 0.35F, 0.9F,
                        (float) (angle * 57.2958D) + 25.0F, 0.75F, 0.93F, 1.0F,
                        0.45F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
            }
            Billboards.end();
        }
    }

    // ------------------------------------------------------------------ 傲娇

    /** 傲娇：紫色撕裂（几何，保证有厚度与黑口）。 */
    private static void tauntRift(Matrix4f m, float frame, float fade) {
        if (bow) {
            // 穿心之矢：光束本体（几何层，批次已经由调用方开好）
            float[] look = axis();
            float p = burstProgress(frame);
            float length = 3.0F + 88.0F * Math.min(1.0F, p / 0.35F); // 与服务端射程一致（80+4×阶段）
            float halfWidth = 0.55F + 0.35F * (float) Math.sin(p * Math.PI);
            float startX = look[0] * 1.2F;
            float startZ = look[2] * 1.2F;
            float endX = look[0] * length;
            float endZ = look[2] * length;
            float startY = 1.45F;
            float endY = 1.45F + look[1] * length;
            Geometry.beam(m, startX, startY, startZ, endX, endY, endZ, halfWidth,
                    1.0F, 0.55F, 1.0F, 0.55F * fade);
            Geometry.beam(m, startX, startY, startZ, endX, endY, endZ, halfWidth * 0.35F,
                    1.0F, 0.95F, 1.0F, 0.85F * fade);
            Geometry.orb(m, startX, startY, startZ, 0.5F, 0.5F, 0.5F, 10, 6,
                    1.0F, 0.75F, 1.0F, 0.65F * fade);
            return;
        }
        float[] look = axis();
        float advance = burstAdvance(frame, 2.4F, 8.5F);
        float[] right = {-look[2], 0.0F, look[0]};
        // 五道紫色撕裂：从刀锋两侧张开，越远越散
        for (int i = 0; i < 5; i++) {
            double offset = Math.toRadians(-44.0D + i * 22.0D);
            float dx = (float) (look[0] * Math.cos(offset) - look[2] * Math.sin(offset));
            float dz = (float) (look[0] * Math.sin(offset) + look[2] * Math.cos(offset));
            float distance = advance * (0.8F + (i % 3) * 0.1F);
            Geometry.tear(m, dx * distance, 1.25F, dz * distance, -dz, dx,
                    0.95F, 1.6F + (i % 2) * 0.5F, 9, startTick * 977L + i * 31L, 1.1F,
                    0.85F, 0.30F, 1.0F, 0.42F * fade);
        }
        // 裂缝：沿刀锋在地面撕开的两道裂纹（新需求：傲娇近战要有裂缝）
        for (int side = -1; side <= 1; side += 2) {
            float ox = right[0] * 0.9F * side;
            float oz = right[2] * 0.9F * side;
            Geometry.rift(m, look[0] * 1.5F + ox, 0.06F, look[2] * 1.5F + oz, look[0], 0.0F, look[2],
                    Math.min(18.0F, advance * 1.6F), 0.0F, 0.22F, 12, startTick * 313L + side, 0.9F,
                    0.75F, 0.20F, 0.95F, 0.40F * fade);
        }
    }

    /** 傲娇：近战紫色裂隙 + 崩落碎片 + 剑气弧 + 爱心；远程是**长距离贯穿光束**。 */
    private static void tauntTextures(Matrix4f m, Quaternionf cam, float frame, float fade) {
        float[] look = axis();
        float yaw = (float) Math.toDegrees(Math.atan2(look[0], look[2]));
        float advance = burstAdvance(frame, 2.4F, 8.5F);

        if (bow) {
            tauntBeam(m, cam, frame, fade, look, yaw);
            return;
        }

        Billboards.begin(LifeClientTextures.RIFT_PURPLE);
        for (int i = 0; i < 5; i++) {
            double offset = Math.toRadians(-44.0D + i * 22.0D);
            float dx = (float) (look[0] * Math.cos(offset) - look[2] * Math.sin(offset));
            float dz = (float) (look[0] * Math.sin(offset) + look[2] * Math.cos(offset));
            float distance = advance * (0.8F + (i % 3) * 0.1F);
            Billboards.billboard(m, cam, dx * distance, 1.35F, dz * distance,
                    2.0F, 3.6F + (i % 2) * 0.9F,
                    (float) Math.toDegrees(Math.atan2(dx, dz)) + 90.0F + (i % 2 == 0 ? 10.0F : -10.0F),
                    1.0F, 0.55F, 1.0F, 0.75F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();

        // 崩落碎片：跟着刀锋往前飞
        Billboards.begin(LifeClientTextures.RIFT_SHARD);
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(i * 45.0D + frame * 2.0D);
            float r = 1.4F + (i % 4) * 0.7F;
            float x = look[0] * advance + (float) Math.cos(a) * r;
            float z = look[2] * advance + (float) Math.sin(a) * r;
            float y = 1.2F + ((frame * 0.08F + i * 0.4F) % 2.2F);
            Billboards.billboard(m, cam, x, y, z, 0.5F, 0.5F, i * 37.0F + frame * 3.0F,
                    0.95F, 0.55F, 1.0F, 0.65F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();

        // 剑气弧：紫色弧光跟着刀锋推出去
        Billboards.begin(LifeClientTextures.SLASH_ARC_PURPLE);
        Billboards.billboard(m, cam, look[0] * advance, 1.5F, look[2] * advance,
                6.4F, 3.0F, yaw + 90.0F, 1.0F, 1.0F, 1.0F, 0.85F * fade,
                0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        // 贴地裂缝：刀锋扫过的地面留下一条紫色裂纹
        Billboards.begin(LifeClientTextures.RIFT_GROUND);
        Billboards.flat(m, look[0] * (advance * 0.6F), 0.07F, look[2] * (advance * 0.6F),
                3.2F, Math.max(3.0F, advance * 1.4F), yaw, 1.0F, 1.0F, 1.0F,
                0.55F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        Billboards.end();

        // 傲娇的身份符号：飘起来的爱心
        Billboards.begin(LifeClientTextures.HEART_SOFT);
        for (int i = 0; i < 5; i++) {
            double a = Math.toRadians(i * 72.0D + frame * 1.4D);
            float r = 2.2F + (i % 3) * 0.8F;
            float y = 0.8F + ((frame * 0.04F + i * 0.5F) % 3.0F);
            Billboards.billboard(m, cam,
                    (float) Math.cos(a) * r, y, (float) Math.sin(a) * r,
                    0.5F, 0.5F, (float) (i * 29.0D + frame * 1.5D),
                    1.0F, 0.55F, 0.70F, 0.40F * fade, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();
    }

    // ------------------------------------------------------------------ 病娇

    /** 病娇近战：紫黑剑气外缘（沿刀锋推进）；弓箭形态是短促的紫色贯穿束。 */
    /**
     * 病娇近战刀锋的屏幕空间扭曲参数（给 {@code YandereSlashWarp} 用）。
     *
     * @param originX/Y/Z 施法瞬间的位置（世界坐标）
     * @param dirX/dirZ   水平朝向（单位向量）
     * @param advance     刀锋已经推进多远（格）
     * @param fade        当前透明度
     */

    public record SlashWarp(float originX, float originY, float originZ,
                            float dirX, float dirZ, float advance, float fade) {
    }

    /** 当前是否有病娇近战刀锋在播（没有就返回 null，避免多余后处理）。 */
    public static SlashWarp activeSlashWarp(float ticks, float partialTick) {
        if (persona != com.mcstudio.weaponspirit.util.LifePersona.YANDERE || bow) {
            return null;
        }
        float frame = ticks + partialTick;
        float elapsed = frame - startTick;
        if (elapsed < 0.0F || elapsed > lifeTicks) {
            return null;
        }
        Vec3 o = origin();
        float[] look = lookXZ();
        return new SlashWarp((float) o.x, (float) o.y, (float) o.z,
                look[0], look[2], burstAdvance(frame, 2.0F, 11.0F), burstAlpha(frame));
    }

    private static void yandereSlash(Matrix4f m, float frame, float fade) {
        float[] look = axis();
        if (bow) {
            float p = burstProgress(frame);
            float length = 4.0F + 40.0F * Math.min(1.0F, p / 0.3F);
            Geometry.beam(m, look[0] * 1.2F, 1.45F, look[2] * 1.2F,
                    look[0] * length, 1.45F + look[1] * length, look[2] * length, 0.35F,
                    0.45F, 0.10F, 0.60F, 0.55F * fade);
            return;
        }
        // 第 32 期：旧的几何 tear / rift 全部删除（边缘突变，正是用户说的“突兀”）。
        // 近战刀锋现在完全由 V4 贴图层表现，这里不再画任何几何体。
    }

    /** 病娇刀锋（第 32 期重做）：只用 V4 三张贴图，并按**屏幕方向**旋转。 */
    private static void yandereTextures(Matrix4f m, Quaternionf cam, float frame, float fade) {
        float[] look = axis();

        if (bow) {
            float yaw = (float) Math.toDegrees(Math.atan2(look[0], look[2]));
            Billboards.begin(LifeClientTextures.BEAM_FLOW);
            Billboards.billboard(m, cam, look[0] * 6.0F, 1.45F, look[2] * 6.0F,
                    14.0F, 1.6F, yaw + 90.0F, 0.62F, 0.22F, 0.85F, 0.45F * fade,
                    (frame * 0.05F) % 1.0F, 0.0F, (frame * 0.05F) % 1.0F + 1.0F, 1.0F);
            Billboards.end();
            return;
        }

        float advance = burstAdvance(frame, 2.0F, 11.0F);

        // 刀锋在**屏幕上**的方向角（世界 yaw 是错的：相机一转就歪）
        float screenDeg = slashScreenDegrees(cam, look);

        // V4.1 的图是**水平主轴**（实测 0°），旋转直接等于屏幕角，不再需要补偿
        final float arcAxis = 0.0F;
        final float trailAxis = 0.0F;

        // --- 1) 刀锋弧线 ---
        int arcFrame = (int) ((frame / 1.6F) % LifeClientTextures.SLASH_ARC_FRAMES);
        float av0 = arcFrame / (float) LifeClientTextures.SLASH_ARC_FRAMES;
        float av1 = av0 + 1.0F / LifeClientTextures.SLASH_ARC_FRAMES;
        // 新图是 1024×256（4:1），billboard 也按 4:1 拉，避免把弧压扁
        float arcLong = 3.6F + advance * 0.66F;
        float arcThin = arcLong * 0.27F;
        Billboards.begin(LifeClientTextures.YANDERE_SLASH_ARC);
        Billboards.billboard(m, cam,
                look[0] * advance * 0.62F, 1.45F, look[2] * advance * 0.62F,
                arcLong, arcThin, screenDeg - arcAxis,
                1.0F, 1.0F, 1.0F, 0.96F * fade, 0.0F, av0, 1.0F, av1);
        Billboards.end();

        // --- 2) 剑气拖尾：沿刀路 7 段，越远越小越淡 ---
        int trailFrame = (int) ((frame / 2.0F) % LifeClientTextures.SLASH_TRAIL_FRAMES);
        float tv0 = trailFrame / (float) LifeClientTextures.SLASH_TRAIL_FRAMES;
        float tv1 = tv0 + 1.0F / LifeClientTextures.SLASH_TRAIL_FRAMES;
        int segments = 7;
        Billboards.begin(LifeClientTextures.YANDERE_SLASH_TRAIL);
        for (int i = 0; i < segments; i++) {
            float t = 1.0F - i / (float) segments;
            float dist = Math.max(0.25F, advance * 0.62F - i * 0.95F);
            // 拖尾图 512×128（4:1），同样保持比例
            float width = 6.0F * t + 0.9F;
            float height = width * 0.26F;
            float rot = screenDeg - trailAxis + i * 2.5F;
            Billboards.billboard(m, cam, look[0] * dist, 1.45F - i * 0.03F, look[2] * dist,
                    width, height, rot,
                    0.80F, 0.42F, 1.0F, Math.max(0.02F, 0.40F * t * t) * fade,
                    0.0F, tv0, 1.0F, tv1);
        }
        Billboards.end();

        // --- 3) 刀风碎屑 ---
        int dustFrame = (int) ((frame / 1.8F) % LifeClientTextures.SLASH_DUST_FRAMES);
        float dv0 = dustFrame / (float) LifeClientTextures.SLASH_DUST_FRAMES;
        float dv1 = dv0 + 1.0F / LifeClientTextures.SLASH_DUST_FRAMES;
        Billboards.begin(LifeClientTextures.YANDERE_SLASH_DUST);
        Billboards.billboard(m, cam,
                look[0] * advance * 0.62F, 1.45F, look[2] * advance * 0.62F,
                arcLong * 1.25F, arcLong * 0.65F, screenDeg - arcAxis, 0.90F, 0.80F, 1.0F, 0.42F * fade,
                0.0F, dv0, 1.0F, dv1);
        Billboards.end();
    }

    /**
     * 刀锋方向在**屏幕**上的角度（度，0 = 屏幕向右，逆时针为正）。
     * 世界 yaw 只在相机正对 +Z 时才对，所以必须投影到相机的 right/up 上。
     */
    private static float slashScreenDegrees(Quaternionf cam, float[] look) {
        org.joml.Vector3f right = cam.transform(new org.joml.Vector3f(1.0F, 0.0F, 0.0F));
        org.joml.Vector3f up = cam.transform(new org.joml.Vector3f(0.0F, 1.0F, 0.0F));
        float sx = look[0] * right.x + look[2] * right.z;
        float sy = look[0] * up.x + look[2] * up.z;
        if (Math.abs(sx) + Math.abs(sy) < 1.0E-4F) {
            return 0.0F;
        }
        return (float) Math.toDegrees(Math.atan2(sy, sx));
    }

    /**
     * 傲娇远程「穿心之矢」：一道**长距离贯穿光束**，从弓口沿施法方向射出去并迅速消失。
     *
     * 之前这里画的是裂隙贴图，和文案（穿心箭 / 贯穿）完全对不上 —— 这是用户报的第 4 个 bug。
     */
    private static void tauntBeam(Matrix4f m, Quaternionf cam, float frame, float fade,
                                  float[] look, float yaw) {
        float p = burstProgress(frame);
        float length = 3.0F + 88.0F * Math.min(1.0F, p / 0.35F); // 与服务端射程一致（80+4×阶段）

        // 沿光束流动的高光，强调“贯穿”
        Billboards.begin(LifeClientTextures.BEAM_FLOW);
        for (int i = 0; i < 6; i++) {
            float t = ((frame * 0.16F + i / 6.0F) % 1.0F);
            float d = length * t;
            float u = (frame * 0.06F) % 1.0F;
            Billboards.billboard(m, cam, look[0] * d, 1.45F + look[1] * d, look[2] * d,
                    3.4F, 1.6F, yaw + 90.0F, 1.0F, 0.80F, 1.0F, 0.55F * fade * (1.0F - t * 0.5F),
                    u, 0.0F, u + 1.0F, 1.0F);
        }
        Billboards.end();

        // 光束芯（贴图层）：两块贴在枪口前方，把纯色几何的“塑料感”压掉
        Billboards.begin(LifeClientTextures.BEAM_CORE);
        for (int i = 0; i < 2; i++) {
            float d = length * (0.35F + i * 0.35F);
            Billboards.billboard(m, cam, look[0] * d, 1.45F + look[1] * d, look[2] * d,
                    1.4F, 6.0F, yaw + 90.0F, 1.0F, 0.92F, 1.0F, 0.45F * fade,
                    0.0F, 0.0F, 1.0F, 1.0F);
        }
        Billboards.end();
    }

    // ------------------------------------------------------------------ 工具

    /** 施法者（或镜头）朝向在水平面上的单位向量。 */
    private static float[] lookXZ() {
        var minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            float yaw = (float) Math.toRadians(minecraft.player.getYRot());
            return new float[]{-((float) Math.sin(yaw)), 0.0F, (float) Math.cos(yaw)};
        }
        return new float[]{0.0F, 0.0F, 1.0F};
    }

    /** 客户端自己找最近的非友方生物，只用于“炮口朝哪”的视觉。 */
    private static Vec3 nearestEnemy(Vec3 from, double range) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return null;
        }
        var player = minecraft.player;
        LivingEntity best = null;
        double bestDistance = range * range;
        for (LivingEntity candidate : minecraft.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range))) {
            if (candidate == player || !candidate.isAlive() || candidate.isSpectator()
                    || player.isAlliedTo(candidate) || candidate.getPersistentData().getBoolean("life_friendly")) {
                continue;
            }
            double distance = candidate.distanceToSqr(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best == null ? null : best.getEyePosition();
    }
}
