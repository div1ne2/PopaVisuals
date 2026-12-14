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

    private static final int SLIDER_HEIGHT = 14;
    private static final int SLIDER_BG = 0xFF333333;
    private static final int SLIDER_FILL = 0xFF2196F3;

    // Для перетаскивания слайдеров ViewModel
    private ViewModel draggingViewModel = null;
    private int draggingSliderIndex = -1;

    public ClickGuiScreen() {
        super(Component.literal("PopaVisuals"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        List<Module> modules = ModuleManager.MODULES;
        
        // Высчитываем высоту панели с учётом слайдеров
        int totalHeight = 50;
        for (Module m : modules) {
            totalHeight += ROW_HEIGHT;
            if (m instanceof ViewModel && m.isEnabled()) {
                totalHeight += 7 * SLIDER_HEIGHT; // 7 слайдеров
            }
        }

        graphics.fill(0, 0, this.width, this.height, 0x88000000);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top  = (this.height - totalHeight) / 2;

        drawPanelBackground(graphics, left, top, PANEL_WIDTH, totalHeight);

        graphics.text(this.font, "PopaVisuals", left + 16, top + 14, 0xFFFFFFFF, true);
        graphics.fill(left + 16, top + 30, left + PANEL_WIDTH - 16, top + 31, SEPARATOR);

        int currentY = top + 40;
        int col = 0;
        int row = 0;

        for (Module m : modules) {
            int rowX = left + PADDING + (col * (COLUMN_WIDTH + PADDING));
            int rowY = currentY;

            drawModuleRow(graphics, rowX, rowY, m, mouseX, mouseY);

            currentY += ROW_HEIGHT;

            // Если это ViewModel и он включён, рисуем слайдеры
            if (m instanceof ViewModel vm && vm.isEnabled()) {
                drawViewModelSliders(graphics, left + PADDING, currentY, vm, mouseX, mouseY);
                currentY += 7 * SLIDER_HEIGHT;
            }

            col++;
            if (col >= 2) {
                col = 0;
                row++;
            }
        }

        graphics.text(this.font, "Right Shift / ESC to close", left + 16, top + totalHeight - 16, 0xFF555555, false);
    }

    private void drawViewModelSliders(GuiGraphicsExtractor g, int x, int y, ViewModel vm, int mouseX, int mouseY) {
        String[] labels = {"Offset X", "Offset Y", "Offset Z", "Scale", "Rot X", "Rot Y", "Rot Z"};
        float[] values = {vm.offsetX, vm.offsetY, vm.offsetZ, vm.scale, vm.rotX, vm.rotY, vm.rotZ};
        float[] mins = {-2.0f, -2.0f, -2.0f, 0.1f, -180.0f, -180.0f, -180.0f};
        float[] maxs = {2.0f, 2.0f, 2.0f, 3.0f, 180.0f, 180.0f, 180.0f};

        for (int i = 0; i < 7; i++) {
            int sliderY = y + (i * SLIDER_HEIGHT);
            int sliderX = x + 10;
            int sliderW = PANEL_WIDTH - 40;

            // Фон слайдера
            g.fill(sliderX, sliderY + 2, sliderX + sliderW, sliderY + 2 + 4, SLIDER_BG);

            // Заполнение
            float percent = (values[i] - mins[i]) / (maxs[i] - mins[i]);
            int fillW = (int) (sliderW * percent);
            g.fill(sliderX, sliderY + 2, sliderX + fillW, sliderY + 2 + 4, SLIDER_FILL);

            // Ручка
            g.fill(sliderX + fillW - 2, sliderY, sliderX + fillW + 2, sliderY + 8, 0xFFFFFFFF);

            // Текст
            g.text(this.font, labels[i], sliderX, sliderY - 8, 0xFFAAAAAA, false);
            String valStr = String.format("%.2f", values[i]);
            g.text(this.font, valStr, sliderX + sliderW + 4, sliderY - 8, 0xFFAAAAAA, false);
        }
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
            // Проверяем клики по слайдерам ViewModel
            List<Module> modules = ModuleManager.MODULES;
            int totalHeight = 50;
            for (Module m : modules) {
                totalHeight += ROW_HEIGHT;
                if (m instanceof ViewModel && m.isEnabled()) {
                    totalHeight += 7 * SLIDER_HEIGHT;
                }
            }
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - totalHeight) / 2;

            int currentY = top + 40;
            int col = 0;

            for (Module m : modules) {
                if (m instanceof ViewModel vm && vm.isEnabled()) {
                    for (int i = 0; i < 7; i++) {
                        int sliderY = currentY + (i * SLIDER_HEIGHT);
                        int sliderX = left + PADDING + 10;
                        int sliderW = PANEL_WIDTH - 40;
                        if (event.x() >= sliderX && event.x() <= sliderX + sliderW &&
                            event.y() >= sliderY && event.y() <= sliderY + 8) {
                            draggingViewModel = vm;
                            draggingSliderIndex = i;
                            updateSlider(vm, i, event.x(), sliderX, sliderW);
                            return true;
                        }
                    }
                }
                currentY += ROW_HEIGHT;
                if (m instanceof ViewModel && m.isEnabled()) {
                    currentY += 7 * SLIDER_HEIGHT;
                }
                col++;
                if (col >= 2) col = 0;
            }

            // Проверяем клики по модулям
            currentY = top + 40;
            col = 0;
            for (int i = 0; i < modules.size(); i++) {
                Module m = modules.get(i);
                int rowX = left + PADDING + (col * (COLUMN_WIDTH + PADDING));
                int rowY = currentY;

                if (event.x() >= rowX && event.x() <= rowX + COLUMN_WIDTH &&
                    event.y() >= rowY && event.y() <= rowY + ROW_HEIGHT - 4) {
                    m.toggle();
                    return true;
                }

                currentY += ROW_HEIGHT;
                if (m instanceof ViewModel && m.isEnabled()) {
                    currentY += 7 * SLIDER_HEIGHT;
                }
                col++;
                if (col >= 2) {
                    col = 0;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingViewModel != null && draggingSliderIndex != -1) {
            int totalHeight = 50;
            for (Module m : ModuleManager.MODULES) {
                totalHeight += ROW_HEIGHT;
                if (m instanceof ViewModel && m.isEnabled()) {
                    totalHeight += 7 * SLIDER_HEIGHT;
                }
            }
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - totalHeight) / 2;

            int currentY = top + 40;
            for (Module m : ModuleManager.MODULES) {
                if (m == draggingViewModel) {
                    int sliderX = left + PADDING + 10;
                    int sliderW = PANEL_WIDTH - 40;
                    updateSlider(draggingViewModel, draggingSliderIndex, event.x(), sliderX, sliderW);
                    return true;
                }
                currentY += ROW_HEIGHT;
                if (m instanceof ViewModel && m.isEnabled()) {
                    currentY += 7 * SLIDER_HEIGHT;
                }
            }
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    private void updateSlider(ViewModel vm, int index, double mouseX, int sliderX, int sliderW) {
        float percent = (float) (mouseX - sliderX) / sliderW;
        percent = Math.max(0.0f, Math.min(1.0f, percent));

        switch (index) {
            case 0 -> vm.offsetX = -2.0f + percent * 4.0f;
            case 1 -> vm.offsetY = -2.0f + percent * 4.0f;
            case 2 -> vm.offsetZ = -2.0f + percent * 4.0f;
            case 3 -> vm.scale = 0.1f + percent * 2.9f;
            case 4 -> vm.rotX = -180.0f + percent * 360.0f;
            case 5 -> vm.rotY = -180.0f + percent * 360.0f;
            case 6 -> vm.rotZ = -180.0f + percent * 360.0f;
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingViewModel = null;
        draggingSliderIndex = -1;
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
