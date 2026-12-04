package com.mcstudio.weaponspirit.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

/**
 * 3D 特效几何工具箱（第 4 期）。
 *
 * 为什么要有它：之前所有特效都是「贴图四边形」——球不像球、光柱是一条片、裂隙是一张图，
 * 一旦镜头一动就露馅（用户说的“太简陋”“三维感”就是这个）。
 * 这里改成**真几何**：球体、锥台、圆盘、环、锯齿带、星场、飘雪，全部用顶点色画，
 * 不依赖任何贴图，所以贴图还没做出来的时候形状就已经是 3D 的；等贴图到了再叠一层光晕即可。
 *
 * 用法（一次调用 = 一次 draw call）：
 * <pre>
 *   Geometry.begin();
 *   Geometry.orb(matrix, x, y, z, 1.5F, 1.5F, 1.5F, 16, 10, 1F, .9F, .6F, .5F);
 *   Geometry.flush();
 * </pre>
 * 顶点格式固定 `POSITION_COLOR`，shader 固定 `PositionColorShader`（两者必须配对，
 * 配错就会被丢掉顶点色 —— 本工程踩过这个坑，见 HANDOVER 第 6 节）。
 */
public final class Geometry {

    private static final Tesselator TESSELATOR = Tesselator.getInstance();
    private static boolean open;

    private Geometry() {
    }

    public static void begin() {
        if (open) {
            flush();
        }
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buffer = TESSELATOR.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        open = true;
    }

    public static void flush() {
        if (!open) {
            return;
        }
        open = false;
        try {
            BufferUploader.drawWithShader(TESSELATOR.getBuilder().end());
        } catch (RuntimeException ignored) {
            // 顶点没配平之类的异常不该让整个特效层炸掉
        }
    }

    // ------------------------------------------------------------------ 基础图元

    /** 一个四边形（四角已按顺序给好）。 */
    public static void quad(Matrix4f m, float[] a, float[] b, float[] c, float[] d,
                            float r, float g, float bl, float alpha) {
        BufferBuilder buffer = TESSELATOR.getBuilder();
        buffer.vertex(m, a[0], a[1], a[2]).color(r, g, bl, alpha).endVertex();
        buffer.vertex(m, b[0], b[1], b[2]).color(r, g, bl, alpha).endVertex();
        buffer.vertex(m, c[0], c[1], c[2]).color(r, g, bl, alpha).endVertex();
        buffer.vertex(m, d[0], d[1], d[2]).color(r, g, bl, alpha).endVertex();
    }

    /** 轴对齐的方块（剑身、护手、剑柄这种小零件）。 */
    public static void box(Matrix4f m, float cx, float cy, float cz,
                           float sx, float sy, float sz, float r, float g, float bl, float alpha) {
        float x0 = cx - sx * 0.5F;
        float x1 = cx + sx * 0.5F;
        float y0 = cy - sy * 0.5F;
        float y1 = cy + sy * 0.5F;
        float z0 = cz - sz * 0.5F;
        float z1 = cz + sz * 0.5F;
        quad(m, new float[]{x0, y0, z1}, new float[]{x1, y0, z1}, new float[]{x1, y1, z1}, new float[]{x0, y1, z1}, r, g, bl, alpha);
        quad(m, new float[]{x1, y0, z0}, new float[]{x0, y0, z0}, new float[]{x0, y1, z0}, new float[]{x1, y1, z0}, r, g, bl, alpha);
        quad(m, new float[]{x0, y0, z0}, new float[]{x0, y0, z1}, new float[]{x0, y1, z1}, new float[]{x0, y1, z0}, r, g, bl, alpha);
        quad(m, new float[]{x1, y0, z1}, new float[]{x1, y0, z0}, new float[]{x1, y1, z0}, new float[]{x1, y1, z1}, r, g, bl, alpha);
        quad(m, new float[]{x0, y1, z1}, new float[]{x1, y1, z1}, new float[]{x1, y1, z0}, new float[]{x0, y1, z0}, r, g, bl, alpha);
        quad(m, new float[]{x0, y0, z0}, new float[]{x1, y0, z0}, new float[]{x1, y0, z1}, new float[]{x0, y0, z1}, r, g, bl, alpha);
    }

    /** 球（三轴半径可不同，压扁了就是云团 / 日轮核 / 黑洞晕）。 */
    public static void orb(Matrix4f m, float cx, float cy, float cz,
                           float rx, float ry, float rz, int lon, int lat,
                           float r, float g, float bl, float alpha) {
        int lonSeg = Math.max(3, lon);
        int latSeg = Math.max(2, lat);
        for (int i = 0; i < latSeg; i++) {
            double phi0 = Math.PI * i / latSeg;
            double phi1 = Math.PI * (i + 1) / latSeg;
            float y0 = (float) (Math.cos(phi0) * ry) + cy;
            float y1 = (float) (Math.cos(phi1) * ry) + cy;
            float r0 = (float) Math.sin(phi0);
            float r1 = (float) Math.sin(phi1);
            for (int j = 0; j < lonSeg; j++) {
                double th0 = Math.PI * 2.0D * j / lonSeg;
                double th1 = Math.PI * 2.0D * (j + 1) / lonSeg;
                float[] a = {cx + (float) Math.cos(th0) * r0 * rx, y0, cz + (float) Math.sin(th0) * r0 * rz};
                float[] b = {cx + (float) Math.cos(th1) * r0 * rx, y0, cz + (float) Math.sin(th1) * r0 * rz};
                float[] c = {cx + (float) Math.cos(th1) * r1 * rx, y1, cz + (float) Math.sin(th1) * r1 * rz};
                float[] d = {cx + (float) Math.cos(th0) * r1 * rx, y1, cz + (float) Math.sin(th0) * r1 * rz};
                quad(m, a, b, c, d, r, g, bl, alpha);
            }
        }
    }

    /** 竖直锥台 / 光柱（上下半径不同 → 上细下粗，看起来像一束光）。 */
    public static void tube(Matrix4f m, float cx, float cyBottom, float cz,
                            float rBottom, float rTop, float height, int segments,
                            float r, float g, float bl, float alpha) {
        int seg = Math.max(3, segments);
        float y0 = cyBottom;
        float y1 = cyBottom + height;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2.0D * i / seg;
            double a1 = Math.PI * 2.0D * (i + 1) / seg;
            float[] p0 = {cx + (float) Math.cos(a0) * rBottom, y0, cz + (float) Math.sin(a0) * rBottom};
            float[] p1 = {cx + (float) Math.cos(a1) * rBottom, y0, cz + (float) Math.sin(a1) * rBottom};
            float[] p2 = {cx + (float) Math.cos(a1) * rTop, y1, cz + (float) Math.sin(a1) * rTop};
            float[] p3 = {cx + (float) Math.cos(a0) * rTop, y1, cz + (float) Math.sin(a0) * rTop};
            quad(m, p0, p1, p2, p3, r, g, bl, alpha);
        }
    }

    /** 水平圆盘（贴地的光斑、冲击波）。 */
    public static void disc(Matrix4f m, float cx, float cy, float cz, float radius, int segments,
                            float r, float g, float bl, float alpha) {
        int seg = Math.max(3, segments);
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2.0D * i / seg;
            double a1 = Math.PI * 2.0D * (i + 1) / seg;
            float[] center = {cx, cy, cz};
            float[] p0 = {cx + (float) Math.cos(a0) * radius, cy, cz + (float) Math.sin(a0) * radius};
            float[] p1 = {cx + (float) Math.cos(a1) * radius, cy, cz + (float) Math.sin(a1) * radius};
            quad(m, center, p0, p1, center, r, g, bl, alpha);
        }
    }

    /** 水平圆环（内外半径之间的带状）。 */
    public static void ring(Matrix4f m, float cx, float cy, float cz,
                            float inner, float outer, int segments,
                            float r, float g, float bl, float alpha) {
        ringAxis(m, cx, cy, cz, inner, outer, segments, 0, r, g, bl, alpha);
    }

    /**
     * 任意平面的圆环：axis 0 = 水平（XZ），1 = 竖直（XY），2 = 竖直（ZY）。
     * 黑洞的吸积盘与引力透镜弧就靠它拼出立体感。
     */
    public static void ringAxis(Matrix4f m, float cx, float cy, float cz,
                                float inner, float outer, int segments, int axis,
                                float r, float g, float bl, float alpha) {
        int seg = Math.max(3, segments);
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2.0D * i / seg;
            double a1 = Math.PI * 2.0D * (i + 1) / seg;
            float c0 = (float) Math.cos(a0);
            float s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1);
            float s1 = (float) Math.sin(a1);
            float[] p0 = pointOnAxis(cx, cy, cz, axis, c0, s0, inner);
            float[] p1 = pointOnAxis(cx, cy, cz, axis, c1, s1, inner);
            float[] p2 = pointOnAxis(cx, cy, cz, axis, c1, s1, outer);
            float[] p3 = pointOnAxis(cx, cy, cz, axis, c0, s0, outer);
            quad(m, p0, p1, p2, p3, r, g, bl, alpha);
        }
    }

    private static float[] pointOnAxis(float cx, float cy, float cz, int axis,
                                       float cos, float sin, float radius) {
        float x = cx;
        float y = cy;
        float z = cz;
        if (axis == 0) {
            x += cos * radius;
            z += sin * radius;
        } else if (axis == 1) {
            x += cos * radius;
            y += sin * radius;
        } else {
            z += cos * radius;
            y += sin * radius;
        }
        return new float[]{x, y, z};
    }

    /**
     * 面向镜头的“空间撕裂”面：竖直的锯齿带状裂口，沿 right 方向铺开。
     *
     * 为什么不用 {@link #rift}：沿视线延伸的长条会把镜头包在里面，屏幕上就糊成一大片色块
     * （旧版截图里那块“整屏发粉”就是它）。撕裂面是垂直于视线的，镜头永远站在它对面看，
     * 所以既能读出“空间被切开”，又不会糊脸。
     *
     * @param rightX/rightZ 水平方向的单位向量（与视线垂直）
     * @param halfWidth     横向半宽
     * @param halfHeight    纵向半高
     */
    public static void tear(Matrix4f m, float cx, float cy, float cz,
                            float rightX, float rightZ, float halfWidth, float halfHeight,
                            int nodes, long seed, float jagged,
                            float r, float g, float bl, float alpha) {
        int n = Math.max(2, nodes);
        java.util.Random random = new java.util.Random(seed);
        float[] xs = new float[n + 1];
        float[] top = new float[n + 1];
        float[] bottom = new float[n + 1];
        for (int i = 0; i <= n; i++) {
            float t = i / (float) n;
            xs[i] = -halfWidth + 2.0F * halfWidth * t;
            // 两端收窄、中间张口：看起来像被撕开的裂口
            float open = 0.35F + 0.65F * (float) Math.sin(Math.PI * t);
            float wobbleTop = (float) (random.nextGaussian() * jagged * 0.35F);
            float wobbleBottom = (float) (random.nextGaussian() * jagged * 0.35F);
            top[i] = halfHeight * open * (1.0F + wobbleTop);
            bottom[i] = -halfHeight * open * (1.0F + wobbleBottom);
        }
        for (int i = 0; i < n; i++) {
            float[] a = {cx + rightX * xs[i], cy + bottom[i], cz + rightZ * xs[i]};
            float[] b = {cx + rightX * xs[i + 1], cy + bottom[i + 1], cz + rightZ * xs[i + 1]};
            float[] c = {cx + rightX * xs[i + 1], cy + top[i + 1], cz + rightZ * xs[i + 1]};
            float[] d = {cx + rightX * xs[i], cy + top[i], cz + rightZ * xs[i]};
            quad(m, a, b, c, d, r, g, bl, alpha);
        }
    }

    /**
     * 锯齿状的“空间裂隙”带：沿着方向 dir 走长度 length，每个节点横向抖动，
     * 两侧各偏移 width，形成一条不规则裂缝。这是地面裂缝 / 冰棱 / 光刺用的通用件；
     * **正对镜头的大裂口请用 {@link #tear}**，否则会糊屏。
     */
    public static void rift(Matrix4f m, float cx, float cy, float cz,
                            float dirX, float dirY, float dirZ, float length, float height,
                            float width, int nodes, long seed, float jaggedness,
                            float r, float g, float bl, float alpha) {
        int n = Math.max(2, nodes);
        java.util.Random random = new java.util.Random(seed);
        // 先算出每个节点的中心点，再逐段生成四边形
        float[][] centers = new float[n + 1][3];
        for (int i = 0; i <= n; i++) {
            float t = i / (float) n;
            float jitterY = (float) (random.nextGaussian() * jaggedness * height * 0.18F);
            float jitterX = (float) (random.nextGaussian() * jaggedness * width * 0.5F);
            centers[i][0] = cx + dirX * length * t + jitterX;
            centers[i][1] = cy + dirY * length * t + height * (t - 0.5F) + jitterY;
            centers[i][2] = cz + dirZ * length * t;
        }
        // 横向（垂直于延伸方向、水平）
        float sideX = -dirZ;
        float sideZ = dirX;
        float sideLen = (float) Math.sqrt(sideX * sideX + sideZ * sideZ);
        if (sideLen < 1.0E-4F) {
            sideX = 1.0F;
            sideZ = 0.0F;
            sideLen = 1.0F;
        }
        sideX /= sideLen;
        sideZ /= sideLen;
        for (int i = 0; i < n; i++) {
            float w0 = width * (0.25F + random.nextFloat() * 0.75F);
            float w1 = width * (0.25F + random.nextFloat() * 0.75F);
            float[] a = {centers[i][0] - sideX * w0, centers[i][1] - w0 * 0.35F, centers[i][2] - sideZ * w0};
            float[] b = {centers[i + 1][0] - sideX * w1, centers[i + 1][1] - w1 * 0.35F, centers[i + 1][2] - sideZ * w1};
            float[] c = {centers[i + 1][0] + sideX * w1, centers[i + 1][1] + w1 * 0.35F, centers[i + 1][2] + sideZ * w1};
            float[] d = {centers[i][0] + sideX * w0, centers[i][1] + w0 * 0.35F, centers[i][2] + sideZ * w0};
            quad(m, a, b, c, d, r, g, bl, alpha);
        }
    }

    /** 星场：随机分布的小方片（用在“切开空间露出的宇宙”和黑洞周围）。 */
    public static void stars(Matrix4f m, float cx, float cy, float cz,
                             float sizeX, float sizeY, float sizeZ, int count, long seed,
                             float size, float r, float g, float bl, float alpha) {
        java.util.Random random = new java.util.Random(seed);
        for (int i = 0; i < count; i++) {
            float x = cx + (random.nextFloat() - 0.5F) * sizeX;
            float y = cy + (random.nextFloat() - 0.5F) * sizeY;
            float z = cz + (random.nextFloat() - 0.5F) * sizeZ;
            float s = size * (0.4F + random.nextFloat() * 0.8F);
            float a = alpha * (0.35F + random.nextFloat() * 0.65F);
            // 面向相机的十字小亮片，比四边形更像星点
            quad(m, new float[]{x - s, y, z}, new float[]{x, y + s, z},
                    new float[]{x + s, y, z}, new float[]{x, y - s, z}, r, g, bl, a);
        }
    }

    /** 飘雪：从上方云层往下的白色小方片，时间驱动，完全确定性。 */
    public static void snow(Matrix4f m, float cx, float cy, float cz,
                            float spread, float fallHeight, int count, float time,
                            float r, float g, float bl, float alpha) {
        for (int i = 0; i < count; i++) {
            float seedX = ((i * 73) % 100) / 100.0F - 0.5F;
            float seedZ = ((i * 37) % 100) / 100.0F - 0.5F;
            float speed = 0.10F + ((i * 13) % 10) * 0.012F;
            float t = (time * speed + i * 0.137F) % 1.0F;
            float x = cx + seedX * spread + (float) Math.sin((time * 0.4F + i) * 0.6F) * 0.35F;
            float y = cy + fallHeight * (1.0F - t);
            float z = cz + seedZ * spread + (float) Math.cos((time * 0.3F + i) * 0.5F) * 0.35F;
            float s = 0.06F + ((i * 7) % 5) * 0.012F;
            quad(m, new float[]{x - s, y, z}, new float[]{x, y + s, z},
                    new float[]{x + s, y, z}, new float[]{x, y - s, z}, r, g, bl, alpha);
        }
    }

    /** 从 a 到 b 的一段光（冰束 / 指路光），用两片十字四边形保证任何角度都看得见。 */
    public static void beam(Matrix4f m, float ax, float ay, float az,
                            float bx, float by, float bz, float halfWidth,
                            float r, float g, float bl, float alpha) {
        float dx = bx - ax;
        float dy = by - ay;
        float dz = bz - az;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4F) {
            return;
        }
        // 与视线无关的固定两片，斜着交叉
        float px = -dz / len * halfWidth;
        float pz = dx / len * halfWidth;
        quad(m, new float[]{ax - px, ay, az - pz}, new float[]{bx - px, by, bz - pz},
                new float[]{bx + px, by, bz + pz}, new float[]{ax + px, ay, az + pz}, r, g, bl, alpha);
        quad(m, new float[]{ax, ay - halfWidth, az}, new float[]{bx, by - halfWidth, bz},
                new float[]{bx, by + halfWidth, bz}, new float[]{ax, ay + halfWidth, az}, r, g, bl, alpha);
    }

    /** 半透明的“幻化武器”：剑身 + 护手 + 柄，总量 3 个方块，几十个三角形就够。 */
    public static void blade(Matrix4f m, float cx, float cy, float cz, float scale, float yawDegrees,
                             float tiltDegrees, float r, float g, float bl, float alpha) {
        double yaw = Math.toRadians(yawDegrees);
        double tilt = Math.toRadians(tiltDegrees);
        float cosY = (float) Math.cos(yaw);
        float sinY = (float) Math.sin(yaw);
        float cosT = (float) Math.cos(tilt);
        float sinT = (float) Math.sin(tilt);
        // 本地坐标 → 世界：先绕 Y 转 yaw，再绕 X 转 tilt
        float len = 1.5F * scale;

        // 剑身：一个细长的四棱柱（用两片带厚度的四边形近似，看起来有厚度）
        for (int i = 0; i <= 3; i++) {
            float t0 = i / 4.0F;
            float t1 = (i + 1) / 4.0F;
            float w0 = 0.11F * scale * (1.0F - t0 * 0.85F);
            float w1 = 0.11F * scale * (1.0F - t1 * 0.85F);
            float l0 = len * t0;
            float l1 = len * t1;
            float[] a = rotate(0, -w0, l0, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] b = rotate(0, w0, l0, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] c = rotate(0, w1, l1, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] d = rotate(0, -w1, l1, cosT, sinT, cosY, sinY, cx, cy, cz);
            quad(m, a, d, c, b, r, g, bl, alpha);
            float thick = 0.03F * scale;
            float[] a2 = rotate(-thick, -w0, l0, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] b2 = rotate(thick, w0, l0, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] c2 = rotate(thick, w1, l1, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] d2 = rotate(-thick, -w1, l1, cosT, sinT, cosY, sinY, cx, cy, cz);
            quad(m, a, b, c, d, r, g, bl, alpha);
            quad(m, a2, d2, c2, b2, r, g, bl, alpha);
        }
        // 护手
        for (int side = -1; side <= 1; side += 2) {
            float[] a = rotate(0, -0.30F * scale * side, -0.02F, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] b = rotate(0, -0.05F * scale * side, -0.02F, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] c = rotate(0, -0.05F * scale * side, 0.10F, cosT, sinT, cosY, sinY, cx, cy, cz);
            float[] d = rotate(0, -0.30F * scale * side, 0.10F, cosT, sinT, cosY, sinY, cx, cy, cz);
            quad(m, a, d, c, b, r * 0.8F, g * 0.8F, bl * 0.8F, alpha);
        }
        // 剑柄
        float[] h0 = rotate(0, -0.045F, -0.45F * scale, cosT, sinT, cosY, sinY, cx, cy, cz);
        float[] h1 = rotate(0, 0.045F, -0.45F * scale, cosT, sinT, cosY, sinY, cx, cy, cz);
        float[] h2 = rotate(0, 0.045F, -0.05F, cosT, sinT, cosY, sinY, cx, cy, cz);
        float[] h3 = rotate(0, -0.045F, -0.05F, cosT, sinT, cosY, sinY, cx, cy, cz);
        quad(m, h0, h3, h2, h1, r * 0.7F, g * 0.7F, bl * 0.7F, alpha);
    }

    private static float[] rotate(float localX, float localY, float localZ,
                                  float cosT, float sinT, float cosY, float sinY,
                                  float cx, float cy, float cz) {
        // 绕 X 轴 tilt
        float y1 = localY * cosT - localZ * sinT;
        float z1 = localY * sinT + localZ * cosT;
        float x1 = localX;
        // 绕 Y 轴 yaw
        float x2 = x1 * cosY + z1 * sinY;
        float z2 = -x1 * sinY + z1 * cosY;
        return new float[]{cx + x2, cy + y1, cz + z2};
    }
}
