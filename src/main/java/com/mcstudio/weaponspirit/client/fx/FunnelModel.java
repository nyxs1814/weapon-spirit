package com.mcstudio.weaponspirit.client.fx;

/**
 * 由 docs/models/funnel_body.bbmodel 生成的盒子模型数据（勿手改，改模型请重新生成）。
 *
 * 坐标系：Blockbench 像素（1 格 = 16），y 向上、z 向前；旋转按元素各自的 origin 做 XYZ 欧拉。
 */
public final class FunnelModel {

    public static final ModelBoxes.Box[] BOXES = {
            new ModelBoxes.Box(-0.7F, 3.7F, 0.8F, 0.7F, 4.5F, 9.6F, 2F, 2F, 60F, 18F, 0F, 0F, 0F, 0F, 0F, 0F), // barrel_upper
            new ModelBoxes.Box(-0.7F, 2.7F, 0.8F, 0.7F, 3.5F, 9.6F, 2F, 46F, 60F, 61F, 0F, 0F, 0F, 0F, 0F, 0F), // barrel_lower
            new ModelBoxes.Box(-0.55F, 2.9F, 0.5F, 0.55F, 4.3F, 9.2F, 98F, 34F, 125F, 61F, 0F, 0F, 0F, 0F, 0F, 0F), // barrel_core
            new ModelBoxes.Box(-0.95F, 2.55F, 4.5F, 0.95F, 4.65F, 5.8F, 66F, 4F, 124F, 28F, 0F, 0F, 0F, 0F, 0F, 0F), // barrel_collar
            new ModelBoxes.Box(-1.2F, 2.1F, -4F, 1.2F, 5.1F, 1F, 66F, 2F, 124F, 30F, 0F, 0F, 0F, 0F, 0F, 0F), // magazine_core
            new ModelBoxes.Box(-1.5F, 2.4F, -3.6F, -1.1F, 4.8F, 0.8F, 4F, 22F, 60F, 42F, 0F, 0F, 0F, 0F, 0F, 0F), // magazine_armor_l
            new ModelBoxes.Box(1.1F, 2.4F, -3.6F, 1.5F, 4.8F, 0.8F, 4F, 22F, 60F, 42F, 0F, 0F, 0F, 0F, 0F, 0F), // magazine_armor_r
            new ModelBoxes.Box(-3.6F, 3.35F, -3.4F, -1.4F, 3.85F, -0.6F, 2F, 66F, 62F, 126F, -1.5F, 3.6F, -2F, 0F, 12F, -8F), // wing_left
            new ModelBoxes.Box(1.4F, 3.35F, -3.4F, 3.6F, 3.85F, -0.6F, 2F, 66F, 62F, 126F, 1.5F, 3.6F, -2F, 0F, -12F, 8F), // wing_right
            new ModelBoxes.Box(-0.62F, 2.55F, -9.6F, 0.62F, 4.65F, -4.2F, 66F, 66F, 126F, 126F, 0F, 3.6F, -6.9F, 0F, 0F, 0F), // ice_crystal_hex_0
            new ModelBoxes.Box(-0.62F, 2.55F, -9.6F, 0.62F, 4.65F, -4.2F, 66F, 66F, 126F, 126F, 0F, 3.6F, -6.9F, 0F, 0F, 60F), // ice_crystal_hex_60
            new ModelBoxes.Box(-0.62F, 2.55F, -9.6F, 0.62F, 4.65F, -4.2F, 66F, 66F, 126F, 126F, 0F, 3.6F, -6.9F, 0F, 0F, -60F), // ice_crystal_hex_n60
            new ModelBoxes.Box(-0.95F, 2.65F, -4.6F, 0.95F, 4.55F, -3.8F, 66F, 4F, 124F, 28F, 0F, 0F, 0F, 0F, 0F, 0F), // crystal_mount
    };

    private FunnelModel() {
    }
}
