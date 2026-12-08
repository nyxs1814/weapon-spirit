package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.net.LifeNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 词条面板：主手拿着器灵武器时按 H 打开。
 *
 *  - 同一个词条的多层数值合并成一行（显示累计值 + 层数），只有一个开关；
 *  - 右侧有缩放滑条，界面显示不全时可以把面板整体缩小；
 *  - 底部是进化选择、聊天开关、屏幕特效开关、开发者无冷却。
 */
public class LifePanelScreen extends Screen {

    /** 发言频率滑条（拖动停下会自动保存，见 ChatSlider#tickAutoSave）。 */
    private ChatSlider chatSlider;

    public record PerkRow(String id, String name, String value, int stacks, boolean enabled, int rarity) {
    }

    public record OfferRow(String name, String detail, int rarity) {
    }

    /** 稀有度颜色（ARGB 整数，给 drawString 用）。 */
    private static int rarityColor(int rarity) {
        return switch (rarity) {
            case 1 -> 0xFF55FFFF;   // 稀有：青
            case 2 -> 0xFFFF55FF;   // 史诗：紫
            case 3 -> 0xFFFFAA00;   // 传说：金
            default -> 0xFFFFFFFF;  // 普通：白
        };
    }

    /** 稀有度颜色：普通白 / 稀有蓝 / 史诗紫 / 传说金（与词条池一致）。 */
    private static net.minecraft.network.chat.Style rarityStyle(int rarity) {
        return switch (rarity) {
            case 1 -> net.minecraft.network.chat.Style.EMPTY.withColor(net.minecraft.ChatFormatting.AQUA);
            case 2 -> net.minecraft.network.chat.Style.EMPTY.withColor(net.minecraft.ChatFormatting.LIGHT_PURPLE);
            case 3 -> net.minecraft.network.chat.Style.EMPTY.withColor(net.minecraft.ChatFormatting.GOLD);
            default -> net.minecraft.network.chat.Style.EMPTY.withColor(net.minecraft.ChatFormatting.WHITE);
        };
    }

    private static final int BASE_WIDTH = 300;
    private static final net.minecraft.resources.ResourceLocation FRAME = LifeClientTextures.PANEL_FRAME;
    private static final net.minecraft.resources.ResourceLocation SLOT = LifeClientTextures.PANEL_SLOT;

    private final int kills;
    private final int stage;
    private final String stageName;
    private final int level;
    private final double points;
    private final int tokens;
    private final int personaOrdinal;
    private final boolean terrainOn;
    private final float chatMult;
    private final boolean screenFxOn;
    private final boolean bloodFxOn;
    private final List<PerkRow> perks;
    private final List<OfferRow> offers;

    /** 缩放跨实例记忆：点按钮会重建界面，但缩放不该被重置。 */
    private static double rememberedScale = 0.9D;

    private double scroll;
    private double scale = rememberedScale;
    private int left;
    private int top;
    private int panelWidth;
    private int rowHeight;
    private int listTop;
    private int listBottom;
    private int listHeight;
    private boolean draggingScale;

    public LifePanelScreen(int kills, int stage, String stageName, int level, double points, int tokens,
                           int personaOrdinal, boolean terrainOn,
                           float chatMult, boolean screenFxOn, boolean bloodFxOn,
                           List<PerkRow> perks, List<OfferRow> offers) {
        super(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.86.0")));
        this.kills = kills;
        this.stage = stage;
        this.stageName = stageName;
        this.level = level;
        this.points = points;
        this.tokens = tokens;
        this.personaOrdinal = personaOrdinal;
        this.terrainOn = terrainOn;
        this.chatMult = chatMult;
        this.bloodFxOn = bloodFxOn;
        this.screenFxOn = screenFxOn;
        this.perks = perks;
        this.offers = offers;
    }

    // ------------------------------------------------------------------ 布局

    @Override
    protected void init() {
        layout();
        rebuild();
    }

    private void layout() {
        rememberedScale = scale;
        panelWidth = (int) (BASE_WIDTH * scale);
        rowHeight = Math.max(11, (int) (16 * scale));
        top = (int) (this.height * 0.10F);
        left = (this.width - panelWidth) / 2 - 12;
        listTop = top + (int) (60 * scale);
        int footer = offers.isEmpty() ? 68 : 126;
        listBottom = Math.min(this.height - 20 - footer, listTop + 40 + perks.size() * rowHeight);
        listHeight = Math.max(rowHeight, listBottom - listTop);
    }

    private void rebuild() {
        this.clearWidgets();
        int maxScroll = Math.max(0, perks.size() * rowHeight - listHeight);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        int buttonWidth = Math.max(24, (int) (38 * scale));
        int buttonHeight = Math.max(10, (int) (14 * scale));
        for (int i = 0; i < perks.size(); i++) {
            PerkRow row = perks.get(i);
            int y = listTop + i * rowHeight - (int) scroll;
            if (y + rowHeight < listTop || y > listBottom) {
                continue;
            }
            final String id = row.id();
            addRenderableWidget(Button.builder(
                            Component.literal(row.enabled() ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.0") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.1")),
                            b -> LifeNetwork.sendPerkToggle(id))
                    .bounds(left + panelWidth - buttonWidth - 6, y - 1, buttonWidth, buttonHeight).build());
        }

        int offerY = listBottom + 8;
        for (int i = 0; i < offers.size(); i++) {
            final int index = i + 1;
            OfferRow offer = offers.get(i);
            addRenderableWidget(Button.builder(Component.literal("[" + index + "] " + offer.name())
                            .withStyle(rarityStyle(offer.rarity())),
                            b -> LifeNetwork.sendEvoPick(index))
                    .bounds(left + 6 + i * 96, offerY, 92, 18).build());
        }

        int flagY = offerY + (offers.isEmpty() ? 0 : 24);
        // 三行排布：第 1 行 发言频率 + 屏幕特效；第 2 行 血枪粒子 + 地形破坏 + 重掷；
        // 第 3 行 关闭（右对齐）。之前「重掷」和「关闭」挤在同一格，缩放 < 1 时会叠在一起。
        this.chatSlider = new ChatSlider(left + 6, flagY, 116, 16, chatMult / 2.0D);
        addRenderableWidget(this.chatSlider);
        addRenderableWidget(Button.builder(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.157.0") + (screenFxOn ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.0") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.1"))),
                b -> LifeNetwork.sendPanelFlag("fx")).bounds(left + 128, flagY, 96, 16).build());
        addRenderableWidget(Button.builder(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.159.0") + (bloodFxOn ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.0") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.1"))),
                b -> LifeNetwork.sendPanelFlag("bloodfx")).bounds(left + 6, flagY + 20, 110, 16).build());
        addRenderableWidget(Button.builder(
                        Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.162.0") + (terrainOn ? com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.0") : com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.137.1"))),
                        b -> LifeNetwork.sendPanelFlag("terrain"))
                .bounds(left + 122, flagY + 20, 96, 16).build());
        addRenderableWidget(Button.builder(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.165.0")),
                b -> LifeNetwork.sendEvoReroll()).bounds(left + 222, flagY + 20, 44, 16).build());
        addRenderableWidget(Button.builder(Component.literal(com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.167.0")), b -> this.onClose())
                .bounds(left + panelWidth - 50, flagY + 40, 44, 16).build());
    }

    /** 发言频率滑条：0 = 完全不说，1 = 默认，2 = 两倍。拖动停下就自动保存。 */
    private static final class ChatSlider extends net.minecraft.client.gui.components.AbstractSliderButton {
        /** 拖动中置 true；停手 4 tick 后自动发包保存。 */
        private boolean pendingSave;
        private int settleTicks;

        ChatSlider(int x, int y, int width, int height, double normalized) {
            super(x, y, width, height, net.minecraft.network.chat.Component.empty(),
                    Math.max(0.0D, Math.min(1.0D, normalized)));
            updateMessage();
        }

        /**
         * 每 tick 由面板调用：拖完手停下来 4 tick 就自动保存。
         *
         * <p>之前只在 `mouseReleased` 里发包，但滑块在“指针移出组件后才松手”时收不到释放事件，
         * 表现就是“滑完不保存、还要再点一下别的地方才生效”（用户报的 bug）。</p>
         */
        void tickAutoSave() {
            if (!pendingSave) {
                return;
            }
            if (--settleTicks > 0) {
                return;
            }
            pendingSave = false;
            LifeNetwork.sendChatMult((float) multiplier());
        }

        private double multiplier() {
            return this.value * 2.0D;
        }

        @Override
        protected void updateMessage() {
            setMessage(net.minecraft.network.chat.Component.literal(
                    String.format(java.util.Locale.ROOT, com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.207.0"), multiplier())));
        }

        @Override
        protected void applyValue() {
            // 拖动过程中不发包（服务端回包会重建界面，拖动会被打断），只记“等会儿要存”
            pendingSave = true;
            settleTicks = 4;
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            boolean released = super.mouseReleased(mouseX, mouseY, button);
            if (pendingSave) {
                pendingSave = false;
                LifeNetwork.sendChatMult((float) multiplier());
            }
            return released;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (chatSlider != null) {
            chatSlider.tickAutoSave();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int maxScroll = Math.max(0, perks.size() * rowHeight - listHeight);
        if (maxScroll > 0) {
            scroll = Math.max(0, Math.min(maxScroll, scroll - delta * rowHeight));
            rebuild();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    // ------------------------------------------------------------------ 缩放滑条

    private int sliderX() {
        return left + panelWidth + 6;
    }

    private int sliderTop() {
        return top + 20;
    }

    private int sliderBottom() {
        return Math.max(sliderTop() + 40, listBottom);
    }

    private double scaleFromY(double mouseY) {
        double t = (mouseY - sliderTop()) / (double) (sliderBottom() - sliderTop());
        t = Math.max(0.0D, Math.min(1.0D, t));
        return 0.7D + (1.3D - 0.7D) * (1.0D - t);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= sliderX() - 3 && mouseX <= sliderX() + 9
                && mouseY >= sliderTop() - 4 && mouseY <= sliderBottom() + 4) {
            draggingScale = true;
            scale = scaleFromY(mouseY);
            layout();
            rebuild();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScale) {
            scale = scaleFromY(mouseY);
            layout();
            rebuild();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScale = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    // ------------------------------------------------------------------ 渲染

    private int[] theme() {
        return switch (Math.floorMod(personaOrdinal, 4)) {
            case 0 -> new int[]{0xFFD9A24A, 0x30FFC46B, 0xFFFFE9B0};
            case 1 -> new int[]{0xFFC0392B, 0x30E05A4A, 0xFFFFC9C0};
            case 2 -> new int[]{0xFF4A90D9, 0x3058B6E8, 0xFFCBE6FF};
            default -> new int[]{0xFF8E44AD, 0x308E44AD, 0xFFE6C7F5};
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int[] theme = theme();
        int accent = theme[0];
        int glow = theme[1];
        int text = theme[2];
        int panelBottom = Math.max(listBottom + 50, flagTop() + 62);

        // 9-slice 边框（16px 边角，中间拉伸）
        drawFrame(graphics, left - 12, top - 14, panelWidth + 24, panelBottom - top + 28);
        graphics.fill(left - 6, top - 8, left + panelWidth + 6, panelBottom, 0x8C101014);
        graphics.fill(left - 6, top - 8, left + panelWidth + 6, top - 6, accent);
        graphics.fill(left - 6, panelBottom - 2, left + panelWidth + 6, panelBottom, accent);
        graphics.fill(left - 6, top - 6, left - 4, panelBottom - 2, glow);
        graphics.fill(left + panelWidth + 4, top - 6, left + panelWidth + 6, panelBottom - 2, glow);

        graphics.drawString(this.font, com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.86.0"), left, top - 2, accent);
        graphics.drawString(this.font,
                com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.327.0") + kills + com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.327.1") + stage + "「" + stageName + com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.327.3") + level,
                left, top + 12, text);
        graphics.drawString(this.font, String.format(java.util.Locale.ROOT,
                com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.330.0"), points, tokens, scale), left, top + 24, 0xFFBBBBBB);
        graphics.fill(left, top + 36, left + panelWidth, top + 37, glow);

        graphics.enableScissor(left, listTop, left + panelWidth, listBottom);
        if (perks.isEmpty()) {
            graphics.drawString(this.font, com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.335.0"),
                    left, listTop, 0xFF888888);
        }
        for (int i = 0; i < perks.size(); i++) {
            PerkRow row = perks.get(i);
            int y = listTop + i * rowHeight - (int) scroll;
            if (y + rowHeight < listTop || y > listBottom) {
                continue;
            }
            boolean enabled = row.enabled();
            graphics.blit(SLOT, left + 2, y - 1, 0, 0, panelWidth - 4, rowHeight, 16, 16);
            graphics.fill(left, y, left + panelWidth, y + rowHeight - 1, enabled ? 0x12FFFFFF : 0x06FFFFFF);
            int textY = y + Math.max(2, (rowHeight - 8) / 2);
            graphics.drawString(this.font, row.name() + " ×" + row.stacks(), left + 4, textY,
                    enabled ? rarityColor(row.rarity()) : 0xFF666666);
            graphics.drawString(this.font, row.value(), left + 90, textY,
                    enabled ? 0xFFA8D8FF : 0xFF555555);
        }
        graphics.disableScissor();

        int maxScroll = Math.max(0, perks.size() * rowHeight - listHeight);
        if (maxScroll > 0) {
            int barX = left + panelWidth + 2;
            int barHeight = Math.max(12, listHeight * listHeight / Math.max(1, perks.size() * rowHeight));
            int barY = listTop + (int) ((listHeight - barHeight) * (scroll / maxScroll));
            graphics.fill(barX, listTop, barX + 3, listBottom, 0x30FFFFFF);
            graphics.fill(barX, barY, barX + 3, barY + barHeight, accent);
        }

        // 缩放滑条
        int sx = sliderX();
        graphics.fill(sx, sliderTop(), sx + 4, sliderBottom(), 0x40FFFFFF);
        double t = (1.3D - scale) / (1.3D - 0.7D);
        int knobY = sliderTop() + (int) (t * (sliderBottom() - sliderTop()));
        graphics.fill(sx - 2, knobY - 3, sx + 6, knobY + 3, accent);
        graphics.drawString(this.font, com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.370.0"), sx - 6, sliderTop() - 12, text);

        if (offers.isEmpty()) {
            graphics.drawString(this.font, com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.373.0"), left, flagTop() - 10, 0xFF888888);
        } else {
            graphics.drawString(this.font, com.mcstudio.weaponspirit.util.WsText.get("ui.LifePanelScreen.375.0"), left, flagTop() - 10, accent);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    /** 用 panel_frame.png 画一个九宫格边框。 */
    private void drawFrame(GuiGraphics graphics, int x, int y, int width, int height) {
        int slice = 16;
        int tex = 256;
        graphics.blit(FRAME, x, y, 0, 0, slice, slice, tex, tex);
        graphics.blit(FRAME, x + width - slice, y, tex - slice, 0, slice, slice, tex, tex);
        graphics.blit(FRAME, x, y + height - slice, 0, tex - slice, slice, slice, tex, tex);
        graphics.blit(FRAME, x + width - slice, y + height - slice, tex - slice, tex - slice, slice, slice, tex, tex);
        int stretchW = width - slice * 2;
        int stretchH = height - slice * 2;
        if (stretchW > 0) {
            graphics.blit(FRAME, x + slice, y, slice, 0, stretchW, slice, tex, tex);
            graphics.blit(FRAME, x + slice, y + height - slice, slice, tex - slice, stretchW, slice, tex, tex);
        }
        if (stretchH > 0) {
            graphics.blit(FRAME, x, y + slice, 0, slice, slice, stretchH, tex, tex);
            graphics.blit(FRAME, x + width - slice, y + slice, tex - slice, slice, slice, stretchH, tex, tex);
        }
    }

    private int flagTop() {
        return listBottom + 8 + (offers.isEmpty() ? 0 : 24);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
