package com.mcstudio.weaponspirit.client.fx;

/**
 * 由 docs/models/runestone_plate.bbmodel 生成的盒子模型数据（勿手改，改模型请重新生成）。
 *
 * 坐标系：Blockbench 像素（1 格 = 16），y 向上、z 向前；旋转按元素各自的 origin 做 XYZ 欧拉。
 */
public final class PlateModel {

    public static final ModelBoxes.Box[] BOXES = {
            new ModelBoxes.Box(-13F, 0F, -13F, 13F, 1.15F, 13F, 12F, 12F, 116F, 116F, 0F, 0F, 0F, 0F, 0F, 0F), // center_slab
            new ModelBoxes.Box(-16F, 0.2F, -16F, 16F, 1.25F, -13F, 0F, 0F, 128F, 12F, 0F, 1.15F, -13F, -6.5F, 0F, 0F), // rim_north
            new ModelBoxes.Box(-16F, 0.2F, 13F, 16F, 1.25F, 16F, 0F, 116F, 128F, 128F, 0F, 1.15F, 13F, 6.5F, 0F, 0F), // rim_south
            new ModelBoxes.Box(-16F, 0.2F, -13F, -13F, 1.25F, 13F, 0F, 12F, 12F, 116F, -13F, 1.15F, 0F, 0F, 0F, 6.5F), // rim_west
            new ModelBoxes.Box(13F, 0.2F, -13F, 16F, 1.25F, 13F, 116F, 12F, 128F, 116F, 13F, 1.15F, 0F, 0F, 0F, -6.5F), // rim_east
    };

    private PlateModel() {
    }
}
