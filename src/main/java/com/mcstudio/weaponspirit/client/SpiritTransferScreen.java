package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.block.SpiritTransferMenu;
import com.mcstudio.weaponspirit.block.SpiritTransferTableEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * 灵体转移台的界面。
 *
 * <p>贴图 `textures/gui/spirit_transfer.png`（176×166）只当背景；
 * 三个槽位的外框与按钮**由代码绘制**，位置就是 {@link SpiritTransferMenu} 里登记的槽位坐标，
 * 这样即使贴图里的装饰槽位有 1~2 像素偏差，也绝不会出现“槽位与贴图错位”的比例问题。</p>
 */
public class SpiritTransferScreen extends AbstractContainerScreen<SpiritTransferMenu> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(LifeEnchant.MOD_ID, "textures/gui/spirit_transfer.png");

    private static final int BUTTON_X = 58;
    private static final int BUTTON_Y = 60;
    private static final int BUTTON_W = 60;
    private static final int BUTTON_H = 20;

    private static final int FRAME_DARK = 0xFF0E0E14;
    private static final int FRAME_LIGHT = 0xFF3A3A4A;
    private static final int WELL_FILL = 0xFF232331;
    private static final int BUTTON_FILL = 0xFF2A2A38;
    private static final int BUTTON_FILL_HOVER = 0xFF3A3A4A;
    private static final int GOLD = 0xFFE8C06A;

    public SpiritTransferScreen(SpiritTransferMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 10;
        this.titleLabelY = 7;
        this.inventoryLabelX = 8;
    }

    // ------------------------------------------------------------------ 绘制

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        /*
         * 关键：必须用带「纹理实际尺寸」的 9 参数 blit。
         * 7 参数版本假定贴图是 256×256，而我们的 GUI 图是 176×166 ——
         * 用错版本会让 UV 按 256/166 缩放，整张背景被放大并偏移（用户看到的“比例失调”）。
         */
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

        // 三个槽位自己画框：坐标 = 菜单里的槽位坐标，保证永远对齐
        for (int i = 0; i < SpiritTransferTableEntity.SIZE; i++) {
            Slot slot = this.menu.getSlot(i);
            int x = this.leftPos + slot.x - 1;
            int y = this.topPos + slot.y - 1;
            graphics.fill(x, y, x + 18, y + 18, FRAME_DARK);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, WELL_FILL);
            graphics.fill(x + 1, y + 1, x + 17, y + 2, FRAME_LIGHT);
            graphics.fill(x + 1, y + 1, x + 2, y + 17, FRAME_LIGHT);
        }

        // 按钮：自绘，不用原版灰色控件（会和面板风格打架）
        int bx = this.leftPos + BUTTON_X;
        int by = this.topPos + BUTTON_Y;
        boolean hover = mouseX >= bx && mouseX < bx + BUTTON_W
                && mouseY >= by && mouseY < by + BUTTON_H;
        graphics.fill(bx, by, bx + BUTTON_W, by + BUTTON_H, FRAME_DARK);
        graphics.fill(bx + 1, by + 1, bx + BUTTON_W - 1, by + BUTTON_H - 1,
                hover ? BUTTON_FILL_HOVER : BUTTON_FILL);
        graphics.fill(bx + 1, by + 1, bx + BUTTON_W - 1, by + 2, FRAME_LIGHT);
        graphics.fill(bx + 1, by + 1, bx + 2, by + BUTTON_H - 1, FRAME_LIGHT);
        Component label = Component.translatable("gui.weapon_spirit.transfer.button");
        graphics.drawCenteredString(this.font, label,
                bx + BUTTON_W / 2, by + (BUTTON_H - 8) / 2, hover ? GOLD : 0xFFD8C8FF);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, GOLD, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX,
                this.inventoryLabelY, 0xFF9A9AAE, false);
    }

    // ------------------------------------------------------------------ 交互

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int bx = this.leftPos + BUTTON_X;
            int by = this.topPos + BUTTON_Y;
            if (mouseX >= bx && mouseX < bx + BUTTON_W && mouseY >= by && mouseY < by + BUTTON_H) {
                pressTransfer();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** 原版按钮通道：服务端在 {@code clickMenuButton(0)} 里执行转移。 */
    private void pressTransfer() {
        if (this.minecraft == null || this.minecraft.gameMode == null) {
            return;
        }
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                SpiritTransferMenu.BUTTON_TRANSFER);
    }
}
