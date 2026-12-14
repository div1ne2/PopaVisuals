package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ClickGuiScreen extends Screen {

    private static final int PANEL_WIDTH = 420;
    private static final int ROW_HEIGHT = 36;
    private static final int COLUMN_WIDTH = 190;
    private static final int PADDING = 10;

    private static final int BG_COLOR        = 0xEE101010;
    private static final int ROW_HOVER       = 0x18FFFFFF;
    private static final int TEXT_ENABLED    = 0xFFFFFFFF;
    private static final int TEXT_DISABLED   = 0xFF666666;
    private static final int TOGGLE_ON       = 0xFF8A2BE2;
    private static final int TOGGLE_OFF      = 0xFF222222;
    private static final int SEPARATOR       = 0x15FFFFFF;

    private Module draggingModule = null;

    public ClickGuiScreen() {
        super(Component.literal("PopaVisuals"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        List<Module> modules = ModuleManager.MODULES;
        
        int rows = (int) Math.ceil(modules.size() / 2.0);
        int panelHeight = rows * ROW_HEIGHT + 50; 

        graphics.fill(0, 0, this.width, this.height, 0x88000000);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top  = (this.height - panelHeight) / 2;

        drawPanelBackground(graphics, left, top, PANEL_WIDTH, panelHeight);

        graphics.text(this.font, "PopaVisuals", left + 16, top + 14, 0xFFFFFFFF, true);
        graphics.fill(left + 16, top + 30, left + PANEL_WIDTH - 16, top + 31, SEPARATOR);

        int startY = top + 40;

        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int col = i % 2;
            int row = i / 2;
            
            int rowX = left + PADDING + (col * (COLUMN_WIDTH + PADDING));
            int rowY = startY + (row * ROW_HEIGHT);

            drawModuleRow(graphics, rowX, rowY, m, mouseX, mouseY);
        }

        graphics.text(this.font, "Right Shift / ESC to close", left + 16, top + panelHeight - 16, 0xFF555555, false);
    }

    private void drawModuleRow(GuiGraphicsExtractor g, int x, int y, Module m, int mouseX, int mouseY) {
        int width = COLUMN_WIDTH;
        int height = ROW_HEIGHT - 4;

        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        if (hovered) g.fill(x, y, x + width, y + height, ROW_HOVER);

        int textColor = m.isEnabled() ? TEXT_ENABLED : TEXT_DISABLED;
        g.text(this.font, m.getName(), x + 10, y + (height - 8) / 2, textColor, false);
        g.text(this.font, "...", x + width - 60, y + (height - 8) / 2, 0xFF888888, false);

        drawToggle(g, x + width - 35, y + (height - 12) / 2, m.isEnabled());
        g.fill(x, y + height, x + width, y + height + 1, SEPARATOR);
    }

    private void drawToggle(GuiGraphicsExtractor g, int x, int y, boolean enabled) {
        int w = 24;
        int h = 12;
        int bgColor = enabled ? TOGGLE_ON : TOGGLE_OFF;
        g.fill(x, y, x + w, y + h, bgColor);

        int circleSize = h - 4;
        int circleX = enabled ? x + w - circleSize - 2 : x + 2;
        int circleY = y + 2;
        g.fill(circleX, circleY, circleX + circleSize, circleY + circleSize, 0xFFFFFFFF);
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
            
            // 1. Проверяем, не кликнули ли мы по TargetHUD для перетаскивания
            TargetHUD targetHud = (TargetHUD) ModuleManager.MODULES.stream()
                    .filter(m -> m instanceof TargetHUD).findFirst().orElse(null);
            
            if (targetHud != null) {
                if (event.x() >= targetHud.x && event.x() <= targetHud.x + TargetHUD.WIDTH &&
                    event.y() >= targetHud.y && event.y() <= targetHud.y + TargetHUD.HEIGHT) {
                    draggingModule = targetHud;
                    return true;
                }
            }

            // 2. Проверяем клики по модулям в меню
            List<Module> modules = ModuleManager.MODULES;
            int rows = (int) Math.ceil(modules.size() / 2.0);
            int panelHeight = rows * ROW_HEIGHT + 50;
            int left = (this.width - PANEL_WIDTH) / 2;
            int top  = (this.height - panelHeight) / 2;
            int startY = top + 40;

            for (int i = 0; i < modules.size(); i++) {
                Module m = modules.get(i);
                int col = i % 2;
                int row = i / 2;
                
                int rowX = left + PADDING + (col * (COLUMN_WIDTH + PADDING));
                int rowY = startY + (row * ROW_HEIGHT);

                if (event.x() >= rowX && event.x() <= rowX + COLUMN_WIDTH
                        && event.y() >= rowY && event.y() <= rowY + ROW_HEIGHT - 4) {
                    m.toggle();
                    return true;
                }
            }
        }
        return false; 
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingModule instanceof TargetHUD targetHud) {
            // Двигаем карточку за курсором мыши
            targetHud.x = (float) event.x() - TargetHUD.WIDTH / 2f;
            targetHud.y = (float) event.y() - TargetHUD.HEIGHT / 2f;
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingModule = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
