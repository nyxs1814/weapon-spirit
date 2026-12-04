package com.mcstudio.weaponspirit.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 贴图四边形批渲染（第 4 期贴图接驳层）。
 *
 * 分工：{@link Geometry} 负责**体积**（球、锥台、撕裂面、星场），这里负责**细节**（光晕、纹理、星尘）。
 * 两张一起用：几何保证镜头怎么转都立得住，贴图补上柔和边缘与内部纹理。
 *
 * 一次 {@code begin(tex) … end()} 就是一次 draw call，所以按贴图分批，不要一张一张地刷。
 * 顶点格式 `POSITION_TEX_COLOR` **必须**配 `PositionTexColorShader`（本工程踩过顶点色被丢的坑）。
 */
public final class Billboards {

    private static final Tesselator TESSELATOR = Tesselator.getInstance();
    private static boolean open;
    private static ResourceLocation lastTexture;
    private static boolean warned;

    private Billboards() {
    }

    public static void begin(ResourceLocation texture) {
        if (open) {
            end();
        }
        lastTexture = texture;
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture);
        BufferBuilder buffer = TESSELATOR.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        open = true;
    }

    public static void end() {
        if (!open) {
            return;
        }
        open = false;
        try {
            BufferUploader.drawWithShader(TESSELATOR.getBuilder().end());
        } catch (RuntimeException ignored) {
            // 顶点没配平不该炸掉整个特效层
        }
    }

    /**
     * 面向镜头的四边形。
     *
     * @param cam     相机朝向四元数（`event.getCamera().rotation()`），用它的 XY 轴当屏幕平面
     * @param width   世界单位宽度
     * @param height  世界单位高度
     * @param rotDeg  在屏幕平面内再旋转的角度（光刺、裂隙方向用）
     */
    public static void billboard(Matrix4f m, Quaternionf cam,
                                 float cx, float cy, float cz, float width, float height,
                                 float rotDeg, float r, float g, float b, float alpha,
                                 float u0, float v0, float u1, float v1) {
        Vector3f right = cam.transform(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f up = cam.transform(new Vector3f(0.0F, 1.0F, 0.0F));
        double rad = Math.toRadians(rotDeg);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        // 旋转后的屏幕基向量
        float rx = right.x * cos + up.x * sin;
        float ry = right.y * cos + up.y * sin;
        float rz = right.z * cos + up.z * sin;
        float ux = up.x * cos - right.x * sin;
        float uy = up.y * cos - right.y * sin;
        float uz = up.z * cos - right.z * sin;

        float hw = width * 0.5F;
        float hh = height * 0.5F;
        quad(m, cx, cy, cz, rx, ry, rz, ux, uy, uz, hw, hh, r, g, b, alpha, u0, v0, u1, v1);
    }

    /** 贴在水平面（地面）上的四边形，用于魔法阵、霜环、地面光环。 */
    public static void flat(Matrix4f m, float cx, float cy, float cz, float width, float depth,
                            float rotDeg, float r, float g, float b, float alpha,
                            float u0, float v0, float u1, float v1) {
        double rad = Math.toRadians(rotDeg);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        // XZ 平面内的基向量
        quad(m, cx, cy, cz, cos, 0.0F, sin, -sin, 0.0F, cos,
                width * 0.5F, depth * 0.5F, r, g, b, alpha, u0, v0, u1, v1);
    }

    /** 已知屏幕基向量的底层四边形（内部用；也方便特殊朝向）。 */
    private static void quad(Matrix4f m, float cx, float cy, float cz,
                             float rx, float ry, float rz,
                             float ux, float uy, float uz,
                             float hw, float hh,
                             float r, float g, float b, float alpha,
                             float u0, float v0, float u1, float v1) {
        // 兜底：调用点忘了 begin()，就往已结束的 BufferBuilder 写顶点会抛异常，
        // 一个笔误就能让整层特效在整局游戏里被关掉（第一轮接贴图时真踩了）。
        // 这里自动补一个批次并只警告一次，宁可这一帧用错贴图，也不要把特效层打死。
        if (!open) {
            if (!warned) {
                warned = true;
                com.mcstudio.weaponspirit.LifeEnchant.LOGGER.warn(
                        "[weapon_spirit] Billboards 调用前漏了 begin()，已自动补批（贴图={}）", lastTexture);
            }
            begin(lastTexture == null ? com.mcstudio.weaponspirit.client.LifeClientTextures.GLOW_V2 : lastTexture);
        }
        BufferBuilder buffer = TESSELATOR.getBuilder();
        float a = Math.max(0.0F, Math.min(1.0F, alpha));
        // 左上 → 左下 → 右下 → 右上（UV 与顶点一一对应）
        buffer.vertex(m, cx - rx * hw + ux * hh, cy - ry * hw + uy * hh, cz - rz * hw + uz * hh)
                .uv(u0, v0).color(r, g, b, a).endVertex();
        buffer.vertex(m, cx - rx * hw - ux * hh, cy - ry * hw - uy * hh, cz - rz * hw - uz * hh)
                .uv(u0, v1).color(r, g, b, a).endVertex();
        buffer.vertex(m, cx + rx * hw - ux * hh, cy + ry * hw - uy * hh, cz + rz * hw - uz * hh)
                .uv(u1, v1).color(r, g, b, a).endVertex();
        buffer.vertex(m, cx + rx * hw + ux * hh, cy + ry * hw + uy * hh, cz + rz * hw + uz * hh)
                .uv(u1, v0).color(r, g, b, a).endVertex();
    }
}
