package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mcstudio.weaponspirit.block.SpiritTransferMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 灵体转移台的界面。
 *
 * <p>贴图 `textures/gui/spirit_transfer.png`（176×166），槽位坐标与贴图里画的槽底完全一致：
 * 源 (35,16) / 目标 (125,16) / 媒介 (80,38)，按钮画在 (58,60) 60×20。</p>
 */
public class SpiritTransferScreen extends AbstractContainerScreen<SpiritTransferMenu> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(LifeEnchant.MOD_ID, "textures/gui/spirit_transfer.png");

    private static final int BUTTON_X = 58;
    private static final int BUTTON_Y = 60;
    private static final int BUTTON_W = 60;
    private static final int BUTTON_H = 20;

    public SpiritTransferScreen(SpiritTransferMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.weapon_spirit.transfer.button"),
                        button -> pressTransfer())
                .bounds(this.leftPos + BUTTON_X, this.topPos + BUTTON_Y, BUTTON_W, BUTTON_H)
                .build());
    }

    /** 原版按钮通道：服务端在 {@code clickMenuButton(0)} 里执行转移。 */
    private void pressTransfer() {
        if (this.minecraft == null || this.minecraft.gameMode == null) {
            return;
        }
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                SpiritTransferMenu.BUTTON_TRANSFER);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xE8C06A, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX,
                this.inventoryLabelY, 0x9A9AAE, false);
    }
}
