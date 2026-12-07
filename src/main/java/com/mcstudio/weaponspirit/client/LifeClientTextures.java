package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 把工程里的「独立贴图」显式注册进 TextureManager。
 *
 * 关键点：`RenderSystem.setShaderTexture(loc)` 只做查表，**不会自动加载**
 * `assets/<ns>/textures/<path>.png`；没注册的贴图会直接绑到紫黑格子（missing texture），
 * 表现就是画面上出现一堆紫红色半透明方片。
 * 图集（items/blocks）里的贴图由 Minecraft 自己注册，所以物品一直正常；
 * 我们这些给 billboard / GUI 用的贴图必须在这里手动 register。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LifeClientTextures {

    /** 粒子/光效用的独立贴图。 */
    public static final ResourceLocation RING = tex("particle/ring_soft");
    public static final ResourceLocation SUN = tex("particle/sun_ray");
    public static final ResourceLocation CHARGE = tex("particle/charge_ring");
    public static final ResourceLocation STREAK = tex("particle/streak");
    public static final ResourceLocation CRACK = tex("particle/crack");
    public static final ResourceLocation ICE = tex("particle/ice_shard");
    public static final ResourceLocation VOID = tex("particle/void_wisp");
    public static final ResourceLocation GLOW = tex("particle/glow_soft");
    public static final ResourceLocation HOLE_CORE = tex("particle/blackhole_core");
    public static final ResourceLocation HOLE_LENS = tex("particle/blackhole_lens");
    public static final ResourceLocation HOLE_DISK = tex("particle/blackhole_disk");
    public static final ResourceLocation GLOW_BIG = tex("particle/glow_soft_big");
    public static final ResourceLocation STREAK_WIDE = tex("particle/streak_wide");
    public static final ResourceLocation SPARK = tex("particle/spark");
    public static final ResourceLocation TENDRIL = tex("particle/void_tendril");
    public static final ResourceLocation HEART = tex("particle/heart_glow");
    public static final ResourceLocation HEART_RING = tex("particle/heart_ring");
    public static final ResourceLocation HEART_STREAK = tex("particle/streak_heart");
    /** GUI 贴图（blit 内部同样走 setShaderTexture）。 */
    public static final ResourceLocation PANEL_FRAME = tex("gui/panel_frame");
    public static final ResourceLocation PANEL_SLOT = tex("gui/panel_slot");

    // ------------------------------------------------------------------ 第 4 期特效贴图（V2 一套，26 张）
    // 这些图是叠在 3D 几何上的“细节层”：几何负责形状与体积，贴图负责光晕、纹理与星点。
    // 加色混合为主，所以除 cloud_soft / space_tear / blackhole_core 外都必须是白灰阶。

    /** 日轮表面（叠在球体正面）。 */
    public static final ResourceLocation SUN_CORE = tex("particle/sun_core");
    /** 日冕环（中心空的环形）。 */
    public static final ResourceLocation SUN_CORONA = tex("particle/sun_corona");
    /** 十字耀斑（最亮的一点）。 */
    public static final ResourceLocation SUN_FLARE = tex("particle/sun_flare");
    /** 光柱纵向纹理（上下渐变消失）。 */
    public static final ResourceLocation PILLAR_BEAM = tex("particle/pillar_beam");
    /** 光柱落地的魔法阵光环（贴地）。 */
    public static final ResourceLocation PILLAR_GROUND = tex("particle/pillar_ground");
    /** 乌云团（深灰，普通 alpha 混合）。 */
    public static final ResourceLocation CLOUD_SOFT = tex("particle/cloud_soft");
    /** 单颗雪花。 */
    public static final ResourceLocation SNOWFLAKE_SOFT = tex("particle/snowflake_soft");
    /** 浮游炮剑形外发光。 */
    public static final ResourceLocation FUNNEL_GLOW = tex("particle/funnel_glow");
    /** 浮游炮冰核。 */
    public static final ResourceLocation FUNNEL_CORE = tex("particle/funnel_core");
    /** 脚下霜环（贴地）。 */
    public static final ResourceLocation FROST_RING = tex("particle/frost_ring");
    /** 单片冰棱。 */
    public static final ResourceLocation ICE_SHARD_V2 = tex("particle/ice_shard_v2");
    /** 紫色空间裂隙（横向）。 */
    public static final ResourceLocation RIFT_PURPLE = tex("particle/rift_purple");
    /** 裂隙崩落的小碎片。 */
    public static final ResourceLocation RIFT_SHARD = tex("particle/rift_purple_shard");
    /** 通用白色剑气弧。 */
    public static final ResourceLocation SLASH_WHITE = tex("particle/slash_white");
    /** 半月光刃（剑气的正面表现）：白色 + alpha，靠顶点色染成性格色。 */
    public static final ResourceLocation SWORD_WAVE_CRESCENT = tex("particle/sword_wave_crescent");
    /** 柔光爱心。 */
    public static final ResourceLocation HEART_SOFT = tex("particle/heart_soft");
    /** 切开的空间：内部纯黑 + 星点。 */
    public static final ResourceLocation SPACE_TEAR = tex("particle/space_tear");
    /** 可平铺星尘。 */
    public static final ResourceLocation STAR_DUST = tex("particle/star_dust");
    /** 柔光球 V2。 */
    public static final ResourceLocation GLOW_V2 = tex("particle/glow_soft_v2");
    /** 地面细光环 V2。 */
    public static final ResourceLocation RING_V2 = tex("particle/ring_soft_v2");
    /** 柔光火点 V2。 */
    public static final ResourceLocation SPARK_SOFT = tex("particle/spark_soft");
    /** 蓄力环 V2。 */
    public static final ResourceLocation CHARGE_V2 = tex("particle/charge_ring_v2");
    /** 吸积盘 8 帧竖向排布（512×4096，代码手动切 UV）。 */
    public static final ResourceLocation HOLE_ACCRETION = tex("particle/blackhole_accretion");
    /** 吸积盘外侧宽拖尾。 */
    public static final ResourceLocation HOLE_STREAK = tex("particle/blackhole_disk_streak");
    /** 吸积盘帧数：竖向 8 帧。 */
    public static final int ACCRETION_FRAMES = 8;

    // ------------------------------------------------------------------ 第 7 期（V3 一批）
    /** 光束芯：中心纯白、两侧快速衰减。 */
    public static final ResourceLocation BEAM_CORE = tex("particle/beam_core");
    /** 横向可平铺的流动光纹（沿光束 UV 平移）。 */
    public static final ResourceLocation BEAM_FLOW = tex("particle/beam_flow");
    /** 光子环：极细极亮的一圈。 */
    public static final ResourceLocation HOLE_PHOTON_RING = tex("particle/blackhole_photon_ring");
    /** 被拉弯的光弧（静态）。 */
    public static final ResourceLocation HOLE_WARP_ARCS = tex("particle/blackhole_warp_arcs");
    /** 被拉弯的光弧（8 帧竖排动画）。 */
    public static final ResourceLocation HOLE_WARP_ANIM = tex("particle/blackhole_warp_anim");
    /** 云缘：只有边缘有密度。 */
    public static final ResourceLocation CLOUD_EDGE = tex("particle/cloud_edge_soft");
    /** 白色放射裂纹。 */
    public static final ResourceLocation CRACK_WHITE = tex("particle/crack_white");
    /** 浮游炮机体贴图（配合 docs/models/funnel_body.bbmodel）。 */
    public static final ResourceLocation FUNNEL_BODY_TEX = tex("particle/funnel_body_tex");
    /** 魔法阵（8 帧竖排动画）。 */
    public static final ResourceLocation MAGIC_CIRCLE_ANIM = tex("particle/magic_circle_anim");
    /** 魔法阵（静态单帧）。 */
    public static final ResourceLocation MAGIC_CIRCLE_STATIC = tex("particle/magic_circle_static");
    /** 从地面升起的光柱纹理。 */
    public static final ResourceLocation PILLAR_RISE = tex("particle/pillar_rise");
    /** 贴地紫色裂缝。 */
    public static final ResourceLocation RIFT_GROUND = tex("particle/rift_purple_ground");
    /** 符文石板贴图（配合 docs/models/runestone_plate.bbmodel）。 */
    public static final ResourceLocation RUNESTONE_TEX = tex("particle/runestone_plate_tex");
    /** 紫色弧光。 */
    public static final ResourceLocation SLASH_ARC_PURPLE = tex("particle/slash_arc_purple");
    /** 雪幕（可平铺）。 */
    public static final ResourceLocation SNOW_DRIFT = tex("particle/snow_drift");
    /** 大范围淡光晕。 */
    public static final ResourceLocation SUN_HALO_OUTER = tex("particle/sun_halo_outer");
    /** 黑色碎屑 / 虚空颗粒。 */
    public static final ResourceLocation VOID_GRIT = tex("particle/void_grit");
    /** 魔法阵 / 光弧动画的帧数。 */
    public static final int MAGIC_FRAMES = 8;
    public static final int WARP_FRAMES = 8;

    // ------------------------------------------------------------------ 第 31 期：病娇刀锋 V4
    /** 刀锋弧线：512×4096 = 8 帧竖排，内部黑色宇宙 + 柔化紫边（见 docs/ASSET_SPEC_V4_YANDERE_SLASH.md）。 */
    public static final ResourceLocation YANDERE_SLASH_ARC = tex("particle/yandere_slash_arc_v2");
    /** 剑气拖尾：512×4096 = 8 帧竖排，加色混合、可横向平铺。 */
    public static final ResourceLocation YANDERE_SLASH_TRAIL = tex("particle/yandere_slash_trail_v2");
    /** 刀风星尘：256×2048 = 8 帧竖排。 */
    public static final ResourceLocation YANDERE_SLASH_DUST = tex("particle/yandere_slash_dust");
    /** 扭曲遮罩：512×512 单帧灰度（白 = 位移最大），供屏幕空间扰动使用。 */
    public static final ResourceLocation YANDERE_SLASH_DISTORT = tex("particle/yandere_slash_distort");
    /** 三张动画贴图的帧数。 */
    public static final int SLASH_ARC_FRAMES = 8;
    public static final int SLASH_TRAIL_FRAMES = 8;
    public static final int SLASH_DUST_FRAMES = 8;

    private static final List<ResourceLocation> ALL = List.of(
            RING, SUN, CHARGE, STREAK, CRACK, ICE, VOID, GLOW,
            HOLE_CORE, HOLE_LENS, HOLE_DISK, PANEL_FRAME, PANEL_SLOT,
            GLOW_BIG, STREAK_WIDE, SPARK, TENDRIL, HEART, HEART_RING, HEART_STREAK,
            SUN_CORE, SUN_CORONA, SUN_FLARE, PILLAR_BEAM, PILLAR_GROUND, CLOUD_SOFT,
            SNOWFLAKE_SOFT, FUNNEL_GLOW, FUNNEL_CORE, FROST_RING, ICE_SHARD_V2,
            RIFT_PURPLE, RIFT_SHARD, SLASH_WHITE, HEART_SOFT, SPACE_TEAR, STAR_DUST,
            GLOW_V2, RING_V2, SPARK_SOFT, CHARGE_V2, HOLE_ACCRETION, HOLE_STREAK,
            BEAM_CORE, BEAM_FLOW, HOLE_PHOTON_RING, HOLE_WARP_ARCS, HOLE_WARP_ANIM,
            CLOUD_EDGE, CRACK_WHITE, FUNNEL_BODY_TEX, MAGIC_CIRCLE_ANIM, MAGIC_CIRCLE_STATIC,
            PILLAR_RISE, RIFT_GROUND, RUNESTONE_TEX, SLASH_ARC_PURPLE, SNOW_DRIFT,
            SUN_HALO_OUTER, VOID_GRIT,
            YANDERE_SLASH_ARC, YANDERE_SLASH_TRAIL, YANDERE_SLASH_DUST, YANDERE_SLASH_DISTORT,
            SWORD_WAVE_CRESCENT);

    private LifeClientTextures() {
    }

    /**
     * 注意：TextureManager / SimpleTexture 用的是**完整资源路径**，
     * 形如 `weapon_spirit:textures/particle/ring_soft.png`；
     * 传 `particle/ring_soft` 会 FileNotFoundException，进而绑成紫黑格子。
     */
    private static ResourceLocation tex(String path) {
        return new ResourceLocation(LifeEnchant.MOD_ID, "textures/" + path + ".png");
    }

    /** 注册要等资源管理器就绪；过早注册会拿到空资源管理器 → Failed to load texture。 */
    private static void registerAll(String when) {
        var manager = Minecraft.getInstance().getTextureManager();
        List<String> newly = new ArrayList<>();
        int existing = 0;
        for (ResourceLocation location : ALL) {
            try {
                if (manager.getTexture(location) != null) {
                    existing++;
                    continue;
                }
                manager.register(location, new SimpleTexture(location));
                newly.add(location.toString());
            } catch (RuntimeException exception) {
                LifeEnchant.LOGGER.error("[weapon_spirit] 贴图注册失败 {}: {}", location, exception.toString());
            }
        }
        LifeEnchant.LOGGER.info("[weapon_spirit] 贴图注册({})：新增 {} 张，已存在 {} 张", when, newly.size(), existing);
    }

    /** 资源重载之后（此时资源管理器可用）注册一次。 */
    @SubscribeEvent
    public static void onTextureStitchPost(net.minecraftforge.client.event.TextureStitchEvent.Post event) {
        registerAll("stitch-post");
    }

    /** 兜底：渲染前若还没注册就补一次。 */
    public static void ensureRegistered() {
        var manager = Minecraft.getInstance().getTextureManager();
        if (manager.getTexture(RING) != null) {
            return;
        }
        registerAll("lazy");
    }
}
