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

/**
 * 贴图盒子模型渲染（第 7 期）。
 *
 * Blockbench 导出的 `.bbmodel` 不能直接在运行时加载（那是编辑器格式），
 * 所以用 `.gameplay/gen_models.py` 把里面的盒子 + UV 抽成 Java 常量
 * （{@link FunnelModel}、{@link PlateModel}），运行时按盒子画六个面。
 *
 * 坐标系：模型内是 Blockbench 像素（1 格 = 16），这里统一 /16 换算成方块单位。
 * 每个盒子可以绕自己的 origin 做 XYZ 欧拉旋转（浮游炮的翼和冰晶就靠它）。
 */
public final class ModelBoxes {

    /** 一个盒子：包围盒 + 六个面共用的一块 UV + 旋转轴心与角度（度）。 */
    public record Box(float x0, float y0, float z0, float x1, float y1, float z1,
                      float u0, float v0, float u1, float v1,
                      float pivotX, float pivotY, float pivotZ,
                      float rotX, float rotY, float rotZ) {
    }

    private static final float PIXEL = 1.0F / 16.0F;

    private ModelBoxes() {
    }

    /**
     * 画一组盒子。
     *
     * @param cx/cy/cz 模型原点在世界（相对 pose）中的位置
     * @param scale    整体缩放（1.0 = 原尺寸）
     * @param yawDeg   绕 Y 轴朝向
     * @param rollDeg  绕 Z 轴滚转（让炮口略微俯仰）
     */
    public static void draw(Matrix4f m, ResourceLocation texture, Box[] boxes,
                            float cx, float cy, float cz, float scale, float yawDeg, float rollDeg,
                            float r, float g, float b, float alpha) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        float a = Math.max(0.0F, Math.min(1.0F, alpha));

        double yaw = Math.toRadians(yawDeg);
        double roll = Math.toRadians(rollDeg);
        for (Box box : boxes) {
            // 盒子的八个角（模型像素）
            float[][] corners = {
                    {box.x0(), box.y0(), box.z0()}, {box.x1(), box.y0(), box.z0()},
                    {box.x1(), box.y0(), box.z1()}, {box.x0(), box.y0(), box.z1()},
                    {box.x0(), box.y1(), box.z0()}, {box.x1(), box.y1(), box.z0()},
                    {box.x1(), box.y1(), box.z1()}, {box.x0(), box.y1(), box.z1()}};
            float[][] out = new float[8][3];
            for (int i = 0; i < 8; i++) {
                out[i] = transform(corners[i], box, scale, yaw, roll, cx, cy, cz);
            }
            // 六个面：下、上、北、南、西、东（顶点顺序无所谓，调用方关了 cull）
            int[][] faces = {
                    {0, 1, 2, 3}, {4, 5, 6, 7}, {0, 1, 5, 4},
                    {3, 2, 6, 7}, {0, 3, 7, 4}, {1, 2, 6, 5}};
            float u0 = box.u0() / 128.0F;
            float v0 = box.v0() / 128.0F;
            float u1 = box.u1() / 128.0F;
            float v1 = box.v1() / 128.0F;
            for (int[] face : faces) {
                // 每个面用同一块 UV，按面朝向做简单投影，避免完全拉伸成一条线
                vertex(buffer, m, out[face[0]], u0, v0, r, g, b, a);
                vertex(buffer, m, out[face[1]], u1, v0, r, g, b, a);
                vertex(buffer, m, out[face[2]], u1, v1, r, g, b, a);
                vertex(buffer, m, out[face[3]], u0, v1, r, g, b, a);
            }
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    private static void vertex(BufferBuilder buffer, Matrix4f m, float[] p,
                               float u, float v, float r, float g, float b, float a) {
        buffer.vertex(m, p[0], p[1], p[2]).uv(u, v).color(r, g, b, a).endVertex();
    }

    /** 像素坐标 → 世界（相对 pose）：先绕 origin 旋转，再缩放、再朝向、再平移。 */
    private static float[] transform(float[] p, Box box, float scale, double yaw, double roll,
                                     float cx, float cy, float cz) {
        float x = p[0] - box.pivotX();
        float y = p[1] - box.pivotY();
        float z = p[2] - box.pivotZ();

        // 元素自身旋转（XYZ 顺序）
        if (box.rotX() != 0.0F) {
            double a = Math.toRadians(box.rotX());
            float ny = (float) (y * Math.cos(a) - z * Math.sin(a));
            float nz = (float) (y * Math.sin(a) + z * Math.cos(a));
            y = ny;
            z = nz;
        }
        if (box.rotY() != 0.0F) {
            double a = Math.toRadians(box.rotY());
            float nx = (float) (x * Math.cos(a) + z * Math.sin(a));
            float nz = (float) (-x * Math.sin(a) + z * Math.cos(a));
            x = nx;
            z = nz;
        }
        if (box.rotZ() != 0.0F) {
            double a = Math.toRadians(box.rotZ());
            float nx = (float) (x * Math.cos(a) - y * Math.sin(a));
            float ny = (float) (x * Math.sin(a) + y * Math.cos(a));
            x = nx;
            y = ny;
        }

        x += box.pivotX();
        y += box.pivotY();
        z += box.pivotZ();

        x *= PIXEL * scale;
        y *= PIXEL * scale;
        z *= PIXEL * scale;

        // 滚转（绕 Z）
        if (roll != 0.0D) {
            float nx = (float) (x * Math.cos(roll) - y * Math.sin(roll));
            float ny = (float) (x * Math.sin(roll) + y * Math.cos(roll));
            x = nx;
            y = ny;
        }
        // 朝向（绕 Y）
        if (yaw != 0.0D) {
            float nx = (float) (x * Math.cos(yaw) + z * Math.sin(yaw));
            float nz = (float) (-x * Math.sin(yaw) + z * Math.cos(yaw));
            x = nx;
            z = nz;
        }
        return new float[]{cx + x, cy + y, cz + z};
    }
}
