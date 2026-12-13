package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClickGuiScreen extends Screen {

    private static final int PANEL_WIDTH = 420;
    private static final int ROW_HEIGHT = 36;
    private static final int COLUMN_WIDTH = 190;
    private static final int PADDING = 10;

    private static final int BG_COLOR        = 0xEE111111;
    private static final int ROW_HOVER       = 0x18FFFFFF;
    private static final int TEXT_ENABLED    = 0xFFFFFFFF;
    private static final int TEXT_DISABLED   = 0xFF666666;
    private static final int TOGGLE_ON       = 0xFF8A2BE2;
    private static final int TOGGLE_OFF      = 0xFF222222;
    private static final int SEPARATOR       = 0x15FFFFFF;

    public ClickGuiScreen() {
        super(Component.literal("PopaVisuals"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // Высота под 1 ряд (так как у нас всего 2 модуля в 2 колонки)
        int panelHeight = 1 * ROW_HEIGHT + 50; 

        graphics.fill(0, 0, this.width, this.height, 0x88000000);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top  = (this.height - panelHeight) / 2;

        drawPanelBackground(graphics, left, top, PANEL_WIDTH, panelHeight);

        graphics.text(this.font, "PopaVisuals", left + 16, top + 14, 0xFFFFFFFF, true);
        graphics.fill(left + 16, top + 30, left + PANEL_WIDTH - 16, top + 31, SEPARATOR);

        int startY = top + 40;

        // Левая колонка - JumpCircles
        drawModuleRow(graphics, left + PADDING, startY, "JumpCircles", 
                ExampleModClient.jumpCircles.isEnabled(), mouseX, mouseY);

        // Правая колонка - WatermarkHUD
        drawModuleRow(graphics, left + PADDING + COLUMN_WIDTH + PADDING, startY, "WatermarkHUD", 
                ExampleModClient.watermarkHUD.isEnabled(), mouseX, mouseY);

        graphics.text(this.font, "Right Shift / ESC to close", left + 16, top + panelHeight - 16, 0xFF555555, false);
    }

    private void drawModuleRow(GuiGraphicsExtractor g, int x, int y, String name, boolean enabled, int mouseX, int mouseY) {
        int width = COLUMN_WIDTH;
        int height = ROW_HEIGHT - 4;

        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        if (hovered) g.fill(x, y, x + width, y + height, ROW_HOVER);

        int textColor = enabled ? TEXT_ENABLED : TEXT_DISABLED;
        g.text(this.font, name, x + 10, y + (height - 8) / 2, textColor, false);
        g.text(this.font, "...", x + width - 60, y + (height - 8) / 2, 0xFF888888, false);

        // Тумблер
        int toggleX = x + width - 35;
        int toggleY = y + (height - 12) / 2;
        int tW = 24, tH = 12;
        
        g.fill(toggleX, toggleY, toggleX + tW, toggleY + tH, enabled ? TOGGLE_ON : TOGGLE_OFF);
        int cSize = tH - 4;
        int cX = enabled ? toggleX + tW - cSize - 2 : toggleX + 2;
        g.fill(cX, toggleY + 2, cX + cSize, toggleY + 2 + cSize, 0xFFFFFFFF);

        g.fill(x, y + height, x + width, y + height + 1, SEPARATOR);
    }

    private void drawPanelBackground(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, BG_COLOR);
        g.fill(x, y, x + w, y + 1, 0x22FFFFFF);
        g.fill(x, y + h - 1, x + w, y + h, 0x22FFFFFF);
        g.fill(x, y, x + 1, y + h, 0x22FFFFFF);
        g.fill(x + w - 1, y, x + w, y + h, 0x22FFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            int panelHeight = 1 * ROW_HEIGHT + 50;
            int left = (this.width - PANEL_WIDTH) / 2;
            int top  = (this.height - panelHeight) / 2;
            int startY = top + 40;

            // Зона клика JumpCircles
            if (event.x() >= left + PADDING && event.x() <= left + PADDING + COLUMN_WIDTH
                    && event.y() >= startY && event.y() <= startY + ROW_HEIGHT - 4) {
                ExampleModClient.jumpCircles.toggle();
                return true;
            }
            // Зона клика WatermarkHUD
            int col2X = left + PADDING + COLUMN_WIDTH + PADDING;
            if (event.x() >= col2X && event.x() <= col2X + COLUMN_WIDTH
                    && event.y() >= startY && event.y() <= startY + ROW_HEIGHT - 4) {
                ExampleModClient.watermarkHUD.toggle();
                return true;
            }
        }
        return false; 
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
