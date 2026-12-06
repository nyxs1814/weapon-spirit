package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.block.SpiritTransferTableEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 灵体转移台的台面表现（不是方块模型的一部分）：
 *
 * <ol>
 *   <li>左右两把武器以物品形式悬浮在台面上方，缓慢自转；槽空则消失；</li>
 *   <li>符文发光层贴在台面上，透明度取 {@link SpiritTransferTableEntity#glowAlpha(float)}
 *       —— 转移成功瞬间为 1，2 秒内线性降到 0。</li>
 * </ol>
 */
public class SpiritTransferRenderer implements BlockEntityRenderer<SpiritTransferTableEntity> {

    private static final ResourceLocation RUNES =
            new ResourceLocation(LifeEnchant.MOD_ID, "textures/block/spirit_transfer_table_runes.png");

    /** 台面高度：方块本体 12/16 = 0.75，符文贴面稍微抬高一点避免 z-fighting。 */
    private static final float TOP = 0.752F;

    public SpiritTransferRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SpiritTransferTableEntity entity, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (entity.getLevel() == null) {
            return;
        }
        float time = entity.getLevel().getGameTime() + partialTick;
        renderRunes(entity, partialTick, pose, buffers);
        renderFloatingItem(entity, SpiritTransferTableEntity.SLOT_SOURCE, -0.285F, time, pose, buffers);
        renderFloatingItem(entity, SpiritTransferTableEntity.SLOT_TARGET, 0.285F, time + 90.0F, pose, buffers);
    }

    /** 符文叠加层：整片盖在台面上，用加色感的半透明批次，亮度拉满。 */
    private void renderRunes(SpiritTransferTableEntity entity, float partialTick, PoseStack pose,
                             MultiBufferSource buffers) {
        float alpha = entity.glowAlpha(partialTick);
        if (alpha <= 0.01F) {
            return;
        }
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(RUNES, false));
        PoseStack.Pose entry = pose.last();
        float r = 0.92F;
        float g = 0.84F;
        float b = 1.0F;
        // 台面四角（相对方块原点），略微外侧留 0.001 防闪烁
        float x0 = 0.001F;
        float x1 = 0.999F;
        float z0 = 0.001F;
        float z1 = 0.999F;
        vertex(vc, entry, x0, TOP, z0, 0.0F, 0.0F, r, g, b, alpha);
        vertex(vc, entry, x0, TOP, z1, 0.0F, 1.0F, r, g, b, alpha);
        vertex(vc, entry, x1, TOP, z1, 1.0F, 1.0F, r, g, b, alpha);
        vertex(vc, entry, x1, TOP, z0, 1.0F, 0.0F, r, g, b, alpha);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose entry, float x, float y, float z,
                              float u, float v, float r, float g, float b, float a) {
        vc.vertex(entry.pose(), x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(entry.normal(), 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    /** 悬浮的一把武器：上下轻微浮动 + 缓慢自转。 */
    private void renderFloatingItem(SpiritTransferTableEntity entity, int slot, float offsetX, float time,
                                    PoseStack pose, MultiBufferSource buffers) {
        ItemStack stack = entity.getItem(slot);
        if (stack.isEmpty()) {
            return;
        }
        float bob = (float) Math.sin((time + offsetX * 120.0F) * 0.08D) * 0.035F;
        pose.pushPose();
        pose.translate(0.5F + offsetX, 0.95F + bob, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(time * 1.6F + offsetX * 220.0F));
        pose.scale(0.55F, 0.55F, 0.55F);
        Minecraft mc = Minecraft.getInstance();
        var model = mc.getItemRenderer().getModel(stack, entity.getLevel(), null, slot);
        mc.getItemRenderer().render(stack, ItemDisplayContext.GROUND, false, pose, buffers,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, model);
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return 48;
    }
}
