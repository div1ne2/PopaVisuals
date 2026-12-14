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

    private static final int TAB_HEIGHT = 22;
    private static final int SLIDER_ROW_HEIGHT = 26;
    private static final int SLIDER_TOP_OFFSET = 14;
    private static final int SLIDER_BAR_HEIGHT = 6;

    private static final int BG_COLOR      = 0xEE101010;
    private static final int ROW_HOVER     = 0x18FFFFFF;
    private static final int TEXT_ENABLED  = 0xFFFFFFFF;
    private static final int TEXT_DISABLED = 0xFF666666;
    private static final int TOGGLE_ON     = 0xFF8A2BE2;
    private static final int TOGGLE_OFF    = 0xFF222222;
    private static final int SEPARATOR     = 0x15FFFFFF;

    private static final int SLIDER_BG     = 0xFF333333;
    private static final int SLIDER_FILL   = 0xFF2196F3;
    private static final int SLIDER_THUMB  = 0xFFFFFFFF;
    private static final int SLIDER_TEXT   = 0xFFCCCCCC;
    private static final int TAB_BG_ACTIVE = 0xFF8A2BE2;
    private static final int TAB_BG_IDLE   = 0xFF222222;

    private static class DraggingSlider {
        final ViewModel module;
        final boolean offHand;
        final int index;
        final int sliderX;
        final int sliderWidth;

        DraggingSlider(ViewModel module, boolean offHand, int index, int sliderX, int sliderWidth) {
            this.module = module;
            this.offHand = offHand;
            this.index = index;
            this.sliderX = sliderX;
            this.sliderWidth = sliderWidth;
        }
    }

    private DraggingSlider draggingSlider = null;
    private boolean offHandTab = false;

    public ClickGuiScreen() {
        super(Component.literal("PopaVisuals"));
    }

    private int calculateTotalHeight(List<Module> modules) {
        int[] colY = {0, 0};
        int col = 0;

        for (Module m : modules) {
            colY[col] += ROW_HEIGHT;
            if (m instanceof ViewModel && m.isEnabled()) {
                colY[col] += TAB_HEIGHT + 7 * SLIDER_ROW_HEIGHT;
            }
            col = (col + 1) % 2;
        }

        return Math.max(colY[0], colY[1]) + 50;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        List<Module> modules = ModuleManager.MODULES;

        int totalHeight = calculateTotalHeight(modules);

        graphics.fill(0, 0, this.width, this.height, 0x88000000);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - totalHeight) / 2;

        drawPanelBackground(graphics, left, top, PANEL_WIDTH, totalHeight);

        graphics.text(this.font, "PopaVisuals", left + 16, top + 14, 0xFFFFFFFF, true);
        graphics.fill(left + 16, top + 30, left + PANEL_WIDTH - 16, top + 31, SEPARATOR);

        int[] colY = {top + 40, top + 40};
        int col = 0;

        for (Module m : modules) {
            int rowX = left + PADDING + (col * (COLUMN_WIDTH + PADDING));
            int rowY = colY[col];

            drawModuleRow(graphics, rowX, rowY, m, mouseX, mouseY);
            colY[col] += ROW_HEIGHT;

            if (m instanceof ViewModel vm && vm.isEnabled()) {
                drawViewModelTab(graphics, rowX, colY[col], mouseX, mouseY);
                colY[col] += TAB_HEIGHT;

                drawViewModelSliders(graphics, rowX, colY[col], vm);
                colY[col] += 7 * SLIDER_ROW_HEIGHT;
            }

            col = (col + 1) % 2;
        }

        graphics.text(this.font, "Right Shift / ESC to close", left + 16, top + totalHeight - 16, 0xFF555555, false);
    }

    private void drawViewModelTab(GuiGraphicsExtractor g, int rowX, int tabY, int mouseX, int mouseY) {
        int tabX = rowX + 10;
        int tabWidth = COLUMN_WIDTH - 20;
        int halfW = tabWidth / 2;
        int tabH = 16;

        // Main Hand tab
        boolean mainActive = !offHandTab;
        g.fill(tabX, tabY + 2, tabX + halfW, tabY + 2 + tabH, mainActive ? TAB_BG_ACTIVE : TAB_BG_IDLE);
        int mainTextW = this.font.width("Main Hand");
        g.text(this.font, "Main Hand", tabX + (halfW - mainTextW) / 2, tabY + 6, 0xFFFFFFFF, false);

        // Off Hand tab
        boolean offActive = offHandTab;
        g.fill(tabX + halfW, tabY + 2, tabX + tabWidth, tabY + 2 + tabH, offActive ? TAB_BG_ACTIVE : TAB_BG_IDLE);
        int offTextW = this.font.width("Off Hand");
        g.text(this.font, "Off Hand", tabX + halfW + (halfW - offTextW) / 2, tabY + 6, 0xFFFFFFFF, false);
    }

    private void drawViewModelSliders(GuiGraphicsExtractor g, int rowX, int startY, ViewModel vm) {
        String[] labels = {"Offset X", "Offset Y", "Offset Z", "Scale", "Rot X", "Rot Y", "Rot Z"};

        float[] values = offHandTab
                ? new float[]{vm.offX, vm.offY, vm.offZ, vm.offScale, vm.offRotX, vm.offRotY, vm.offRotZ}
                : new float[]{vm.mainX, vm.mainY, vm.mainZ, vm.mainScale, vm.mainRotX, vm.mainRotY, vm.mainRotZ};

        float[] mins = {-2.0f, -2.0f, -2.0f, 0.1f, -180.0f, -180.0f, -180.0f};
        float[] maxs = {2.0f, 2.0f, 2.0f, 3.0f, 180.0f, 180.0f, 180.0f};

        int sliderX = rowX + 10;
        int sliderWidth = COLUMN_WIDTH - 20;

        for (int i = 0; i < 7; i++) {
            int rowY = startY + (i * SLIDER_ROW_HEIGHT);

            // Текст сверху: название слева, значение справа
            g.text(this.font, labels[i], sliderX, rowY + 2, SLIDER_TEXT, false);

            String valStr = String.format("%.2f", values[i]);
            int valW = this.font.width(valStr);
            g.text(this.font, valStr, sliderX + sliderWidth - valW, rowY + 2, 0xFFFFFFFF, false);

            // Полоска слайдера снизу: y + 14, высота 6px
            int sliderY = rowY + SLIDER_TOP_OFFSET;
            g.fill(sliderX, sliderY, sliderX + sliderWidth, sliderY + SLIDER_BAR_HEIGHT, SLIDER_BG);

            float percent = (values[i] - mins[i]) / (maxs[i] - mins[i]);
            percent = Math.max(0.0f, Math.min(1.0f, percent));
            int fillW = (int) (sliderWidth * percent);

            g.fill(sliderX, sliderY, sliderX + fillW, sliderY + SLIDER_BAR_HEIGHT, SLIDER_FILL);

            // Бегунок
            int thumbX = sliderX + fillW - 2;
            g.fill(thumbX, sliderY - 2, thumbX + 4, sliderY + SLIDER_BAR_HEIGHT + 2, SLIDER_THUMB);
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

        int toggleX = x + width - 35;
        int toggleY = y + (height - 12) / 2;
        g.fill(toggleX, toggleY, toggleX + 24, toggleY + 12, m.isEnabled() ? TOGGLE_ON : TOGGLE_OFF);
        g.fill(m.isEnabled() ? toggleX + 14 : toggleX + 2, toggleY + 2,
               (m.isEnabled() ? toggleX + 14 : toggleX + 2) + 8, toggleY + 10, 0xFFFFFFFF);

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
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }

        List<Module> modules = ModuleManager.MODULES;
        int totalHeight = calculateTotalHeight(modules);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - totalHeight) / 2;

        int[] colY = {top + 40, top + 40};
        int col = 0;

        for (Module m : modules) {
            int rowX = left + PADDING + (col * (COLUMN_WIDTH + PADDING));
            int rowY = colY[col];

            // Если это ViewModel и включён, проверяем вкладки и слайдеры
            if (m instanceof ViewModel vm && vm.isEnabled()) {
                int tabX = rowX + 10;
                int tabWidth = COLUMN_WIDTH - 20;
                int halfW = tabWidth / 2;
                int tabY = rowY + ROW_HEIGHT;

                // Клик по вкладкам
                if (event.x() >= tabX && event.x() <= tabX + tabWidth
                        && event.y() >= tabY + 2 && event.y() <= tabY + 18) {
                    offHandTab = event.x() >= tabX + halfW;
                    return true;
                }

                // Клик по слайдерам
                int sliderX = rowX + 10;
                int sliderWidth = COLUMN_WIDTH - 20;
                int sliderStartY = rowY + ROW_HEIGHT + TAB_HEIGHT;

                for (int i = 0; i < 7; i++) {
                    int sliderY = sliderStartY + (i * SLIDER_ROW_HEIGHT) + SLIDER_TOP_OFFSET;
                    if (event.x() >= sliderX && event.x() <= sliderX + sliderWidth
                            && event.y() >= sliderY && event.y() <= sliderY + SLIDER_BAR_HEIGHT) {
                        draggingSlider = new DraggingSlider(vm, offHandTab, i, sliderX, sliderWidth);
                        updateSlider(draggingSlider, event.x());
                        return true;
                    }
                }

                colY[col] += ROW_HEIGHT + TAB_HEIGHT + 7 * SLIDER_ROW_HEIGHT;
            } else {
                // Обычный клик по модулю
                if (event.x() >= rowX && event.x() <= rowX + COLUMN_WIDTH
                        && event.y() >= rowY && event.y() <= rowY + ROW_HEIGHT - 4) {
                    m.toggle();
                    return true;
                }
                colY[col] += ROW_HEIGHT;
            }

            col = (col + 1) % 2;
        }

        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingSlider != null) {
            updateSlider(draggingSlider, event.x());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingSlider != null) {
            draggingSlider = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    private void updateSlider(DraggingSlider slider, double mouseX) {
        float percent = (float) (mouseX - slider.sliderX) / slider.sliderWidth;
        percent = Math.max(0.0f, Math.min(1.0f, percent));

        if (slider.offHand) {
            switch (slider.index) {
                case 0 -> slider.module.offX = -2.0f + percent * 4.0f;
                case 1 -> slider.module.offY = -2.0f + percent * 4.0f;
                case 2 -> slider.module.offZ = -2.0f + percent * 4.0f;
                case 3 -> slider.module.offScale = 0.1f + percent * 2.9f;
                case 4 -> slider.module.offRotX = -180.0f + percent * 360.0f;
                case 5 -> slider.module.offRotY = -180.0f + percent * 360.0f;
                case 6 -> slider.module.offRotZ = -180.0f + percent * 360.0f;
            }
        } else {
            switch (slider.index) {
                case 0 -> slider.module.mainX = -2.0f + percent * 4.0f;
                case 1 -> slider.module.mainY = -2.0f + percent * 4.0f;
                case 2 -> slider.module.mainZ = -2.0f + percent * 4.0f;
                case 3 -> slider.module.mainScale = 0.1f + percent * 2.9f;
                case 4 -> slider.module.mainRotX = -180.0f + percent * 360.0f;
                case 5 -> slider.module.mainRotY = -180.0f + percent * 360.0f;
                case 6 -> slider.module.mainRotZ = -180.0f + percent * 360.0f;
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
