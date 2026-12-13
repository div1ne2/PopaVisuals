package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClickGuiScreen extends Screen {

    private static final int PANEL_WIDTH  = 260;
    private static final int PANEL_HEIGHT = 300;
    private static final int CORNER_RADIUS = 14;
    private static final int ROW_HEIGHT    = 26;

    private static final int GLASS_BASE    = 0xCC1A1A1A;
    private static final int GLASS_LIGHT   = 0x33FFFFFF;
    private static final int GLASS_BORDER  = 0x44FFFFFF;
    private static final int TEXT_COLOR    = 0xFFE0E0E0;
    private static final int TITLE_COLOR   = 0xFFFFFFFF;
    private static final int TOGGLE_ON     = 0xFF4CAF50;
    private static final int TOGGLE_OFF    = 0xFF555555;

    public ClickGuiScreen() {
        super(Component.literal("PopaVisuals"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top  = (this.height - PANEL_HEIGHT) / 2;

        drawGlassPanel(graphics, left, top, PANEL_WIDTH, PANEL_HEIGHT);

        graphics.text(this.font, "PopaVisuals", left + 16, top + 14, TITLE_COLOR, true);

        int y = top + 48;
        drawModuleRow(graphics, left, y, "JumpCircles", ExampleModClient.jumpCircles.isEnabled(), mouseX, mouseY);
        y += ROW_HEIGHT;
        drawModuleRow(graphics, left, y, "WatermarkHUD", ExampleModClient.watermarkHUD.isEnabled(), mouseX, mouseY);

        graphics.text(this.font, "Right Shift / ESC — close",
                left + 16, top + PANEL_HEIGHT - 20, 0xFF888888, false);
    }

    private void drawModuleRow(GuiGraphicsExtractor g, int panelLeft, int y,
                               String name, boolean enabled, int mouseX, int mouseY) {
        int rowX1 = panelLeft + 12;
        int rowX2 = panelLeft + PANEL_WIDTH - 12;

        boolean hovered = mouseX >= rowX1 && mouseX <= rowX2 && mouseY >= y && mouseY <= y + ROW_HEIGHT - 4;
        if (hovered) {
            g.fill(rowX1, y, rowX2, y + ROW_HEIGHT - 4, 0x22FFFFFF);
        }

        g.text(this.font, name, rowX1 + 8, y + 6, TEXT_COLOR, false);

        int toggleW = 28;
        int toggleH = 14;
        int toggleX = rowX2 - toggleW - 4;
        int toggleY = y + (ROW_HEIGHT - toggleH) / 2 - 2;

        g.fill(toggleX, toggleY, toggleX + toggleW, toggleY + toggleH,
                enabled ? TOGGLE_ON : TOGGLE_OFF);
        int circleR = toggleH - 4;
        int circleX = enabled ? toggleX + toggleW - circleR - 2 : toggleX + 2;
        g.fill(circleX, toggleY + 2, circleX + circleR, toggleY + 2 + circleR, 0xFFFFFFFF);
    }

    private void drawGlassPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        int r = CORNER_RADIUS;

        g.fill(x + r, y, x + w - r, y + h, GLASS_BASE);
        g.fill(x, y + r, x + r, y + h - r, GLASS_BASE);
        g.fill(x + w - r, y + r, x + w, y + h - r, GLASS_BASE);
        g.fill(x, y, x + r, y + r, GLASS_BASE);
        g.fill(x + w - r, y, x + w, y + r, GLASS_BASE);
        g.fill(x, y + h - r, x + r, y + h, GLASS_BASE);
        g.fill(x + w - r, y + h - r, x + w, y + h, GLASS_BASE);

        g.fillGradient(x + r, y + 1, x + w - r, y + 20, GLASS_LIGHT, 0x00FFFFFF);

        g.fill(x + r, y, x + w - r, y + 1, GLASS_BORDER);
        g.fill(x + r, y + h - 1, x + w - r, y + h, GLASS_BORDER);
        g.fill(x, y + r, x + 1, y + h - r, GLASS_BORDER);
        g.fill(x + w - 1, y + r, x + w, y + h - r, GLASS_BORDER);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            int left = (this.width - PANEL_WIDTH) / 2;
            int top  = (this.height - PANEL_HEIGHT) / 2;

            int y = top + 48;
            if (isRowClicked(left, y, event.x(), event.y())) {
                ExampleModClient.jumpCircles.toggle();
                return true;
            }
            y += ROW_HEIGHT;
            if (isRowClicked(left, y, event.x(), event.y())) {
                ExampleModClient.watermarkHUD.toggle();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean isRowClicked(int panelLeft, int rowY, double mx, double my) {
        int x1 = panelLeft + 12;
        int x2 = panelLeft + PANEL_WIDTH - 12;
        return mx >= x1 && mx <= x2 && my >= rowY && my <= rowY + ROW_HEIGHT - 4;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
