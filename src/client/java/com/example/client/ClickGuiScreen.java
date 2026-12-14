package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClickGuiScreen extends Screen {

    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 360;
    private static final int PADDING = 20;
    private static final int ROW_HEIGHT = 32;

    private static final int TAB_HEIGHT = 24;
    private static final int SLIDER_ROW_HEIGHT = 28;

    // Цвета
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

    private final Set<Module> expandedModules = new HashSet<>();
    private DraggingSlider draggingSlider = null;
    private boolean offHandTab = false;
    private double scrollY = 0;

    public ClickGuiScreen() {
        super(Component.literal("PopaVisuals"));
    }

    private int getModuleSettingsHeight(Module m) {
        if (m instanceof ViewModel) {
            return TAB_HEIGHT + 7 * SLIDER_ROW_HEIGHT + 10;
        }
        return 0;
    }

    private int getTotalContentHeight(List<Module> modules) {
        int h = 0;
        for (Module m : modules) {
            h += ROW_HEIGHT;
            if (expandedModules.contains(m)) {
                h += getModuleSettingsHeight(m);
            }
        }
        return h;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        List<Module> modules = ModuleManager.MODULES;
        int totalContentHeight = getTotalContentHeight(modules);
        
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(0, 0, this.width, this.height, 0x88000000);
        drawPanelBackground(graphics, left, top, PANEL_WIDTH, PANEL_HEIGHT);

        // Заголовок
        graphics.text(this.font, "PopaVisuals", left + 16, top + 14, 0xFFFFFFFF, true);
        graphics.fill(left + 16, top + 30, left + PANEL_WIDTH - 16, top + 31, SEPARATOR);

        // Область контента со скроллом
        int contentTop = top + 40;
        int contentBottom = top + PANEL_HEIGHT - 20;
        
        graphics.enableScissor(left, contentTop, left + PANEL_WIDTH, contentBottom);

        int currentY = contentTop - (int) scrollY;
        int rowX = left + PADDING;

        for (Module m : modules) {
            drawModuleRow(graphics, rowX, currentY, m, mouseX, mouseY);
            currentY += ROW_HEIGHT;

            if (expandedModules.contains(m)) {
                drawModuleSettings(graphics, rowX, currentY, m, mouseX, mouseY);
                currentY += getModuleSettingsHeight(m);
            }
        }

        graphics.disableScissor();

        // Подвал
        graphics.text(this.font, "LMB - Toggle  |  RMB - Settings", left + 16, top + PANEL_HEIGHT - 16, 0xFF555555, false);
    }

    private void drawModuleRow(GuiGraphicsExtractor g, int x, int y, Module m, int mouseX, int mouseY) {
        int width = PANEL_WIDTH - 2 * PADDING;
        int height = ROW_HEIGHT - 4;
        
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        if (hovered) g.fill(x, y, x + width, y + height, ROW_HOVER);

        // Стрелочка раскрытия
        String arrow = expandedModules.contains(m) ? "\u25BC" : "\u25B6"; // ▼ или ▶
        g.text(this.font, arrow, x + 10, y + (height - 8) / 2, 0xFF888888, false);

        // Название модуля
        int textColor = m.isEnabled() ? TEXT_ENABLED : TEXT_DISABLED;
        g.text(this.font, m.getName(), x + 25, y + (height - 8) / 2, textColor, false);

        // Тумблер
        int toggleX = x + width - 35;
        int toggleY = y + (height - 12) / 2;
        g.fill(toggleX, toggleY, toggleX + 24, toggleY + 12, m.isEnabled() ? TOGGLE_ON : TOGGLE_OFF);
        g.fill(m.isEnabled() ? toggleX + 14 : toggleX + 2, toggleY + 2,
               (m.isEnabled() ? toggleX + 14 : toggleX + 2) + 8, toggleY + 10, 0xFFFFFFFF);

        g.fill(x, y + height, x + width, y + height + 1, SEPARATOR);
    }

    private void drawModuleSettings(GuiGraphicsExtractor g, int x, int y, Module m, int mouseX, int mouseY) {
        if (m instanceof ViewModel vm) {
            // Вкладки (Main Hand / Off Hand)
            int tabX = x + 10;
            int tabWidth = PANEL_WIDTH - 2 * PADDING - 20;
            int halfW = tabWidth / 2;
            
            g.fill(tabX, y + 4, tabX + halfW, y + 4 + TAB_HEIGHT - 8, !offHandTab ? TAB_BG_ACTIVE : TAB_BG_IDLE);
            g.text(this.font, "Main Hand", tabX + (halfW - this.font.width("Main Hand")) / 2, y + 8, 0xFFFFFFFF, false);

            g.fill(tabX + halfW, y + 4, tabX + tabWidth, y + 4 + TAB_HEIGHT - 8, offHandTab ? TAB_BG_ACTIVE : TAB_BG_IDLE);
            g.text(this.font, "Off Hand", tabX + halfW + (halfW - this.font.width("Off Hand")) / 2, y + 8, 0xFFFFFFFF, false);

            // Слайдеры
            int sliderStartY = y + TAB_HEIGHT + 4;
            int sliderX = x + 10;
            int sliderWidth = tabWidth;

            // Динамическое изменение названия слайдера Scale
            String scaleLabel = offHandTab ? "Off Scale" : "Main Scale";
            String[] labels = {"Offset X", "Offset Y", "Offset Z", scaleLabel, "Rot X", "Rot Y", "Rot Z"};

            float[] values = offHandTab
                ? new float[]{vm.offX, vm.offY, vm.offZ, vm.offScale, vm.offRotX, vm.offRotY, vm.offRotZ}
                : new float[]{vm.mainX, vm.mainY, vm.mainZ, vm.mainScale, vm.mainRotX, vm.mainRotY, vm.mainRotZ};
            float[] mins = {-2.0f, -2.0f, -2.0f, 0.2f, -180.0f, -180.0f, -180.0f};
            float[] maxs = {2.0f, 2.0f, 2.0f, 2.0f, 180.0f, 180.0f, 180.0f};

            for (int i = 0; i < 7; i++) {
                int rowY = sliderStartY + i * SLIDER_ROW_HEIGHT;
                
                // Название слева, значение справа
                g.text(this.font, labels[i], sliderX, rowY + 2, SLIDER_TEXT, false);
                String valStr = String.format("%.2f", values[i]);
                g.text(this.font, valStr, sliderX + sliderWidth - this.font.width(valStr), rowY + 2, 0xFFFFFFFF, false);

                // Полоска и бегунок ниже текста
                int barY = rowY + 14;
                g.fill(sliderX, barY, sliderX + sliderWidth, barY + 6, SLIDER_BG);

                float percent = (values[i] - mins[i]) / (maxs[i] - mins[i]);
                percent = Math.max(0.0f, Math.min(1.0f, percent));
                int fillW = (int) (sliderWidth * percent);

                g.fill(sliderX, barY, sliderX + fillW, barY + 6, SLIDER_FILL);

                int thumbX = sliderX + fillW - 2;
                g.fill(thumbX, barY - 2, thumbX + 4, barY + 8, SLIDER_THUMB);
            }
        }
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
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int contentTop = top + 40;

        // Игнорируем клики вне панели контента
        if (event.x() < left || event.x() > left + PANEL_WIDTH || event.y() < contentTop || event.y() > top + PANEL_HEIGHT - 20) {
            return super.mouseClicked(event, doubleClick);
        }

        int contentY = 40; 
        int clickY = (int) (event.y() - top + scrollY);
        int clickX = (int) event.x();
        int rowX = left + PADDING;
        int rowWidth = PANEL_WIDTH - 2 * PADDING;

        for (Module m : ModuleManager.MODULES) {
            // Клик по строке модуля
            if (clickX >= rowX && clickX <= rowX + rowWidth && clickY >= contentY && clickY <= contentY + ROW_HEIGHT - 4) {
                if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                    if (!expandedModules.remove(m)) {
                        expandedModules.add(m);
                    }
                    return true;
                } else if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                    m.toggle();
                    return true;
                }
            }
            contentY += ROW_HEIGHT;

            // Клики по настройкам (только если развернуто)
            if (expandedModules.contains(m)) {
                int settingsY = contentY;
                if (m instanceof ViewModel vm) {
                    int tabX = rowX + 10;
                    int tabWidth = rowWidth - 20;
                    int halfW = tabWidth / 2;
                    
                    // Клик по вкладкам
                    if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && clickY >= settingsY + 4 && clickY <= settingsY + TAB_HEIGHT - 4) {
                        if (clickX >= tabX && clickX <= tabX + tabWidth) {
                            offHandTab = clickX >= tabX + halfW;
                            return true;
                        }
                    }

                    // Клик по слайдерам
                    int sliderStartY = settingsY + TAB_HEIGHT + 4;
                    int sliderX = rowX + 10;
                    int sliderWidth = tabWidth;

                    if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                        for (int i = 0; i < 7; i++) {
                            int barY = sliderStartY + i * SLIDER_ROW_HEIGHT + 14;
                            // Область клика чуть больше визуальной полоски для удобства
                            if (clickX >= sliderX && clickX <= sliderX + sliderWidth && clickY >= barY - 4 && clickY <= barY + 10) {
                                draggingSlider = new DraggingSlider(vm, offHandTab, i, sliderX, sliderWidth);
                                updateSlider(draggingSlider, event.x());
                                return true;
                            }
                        }
                    }
                }
                contentY += getModuleSettingsHeight(m);
            }
        }

        return super.mouseClicked(event, doubleClick);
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

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int totalContentHeight = getTotalContentHeight(ModuleManager.MODULES);
        int contentHeight = PANEL_HEIGHT - 60; // 40 сверху, 20 снизу
        int maxScroll = Math.max(0, totalContentHeight - contentHeight);

        this.scrollY -= scrollY * 20;
        this.scrollY = Math.max(0, Math.min(maxScroll, this.scrollY));

        return true;
    }

    private void updateSlider(DraggingSlider slider, double mouseX) {
        float percent = (float) (mouseX - slider.sliderX) / slider.sliderWidth;
        percent = Math.max(0.0f, Math.min(1.0f, percent));

        if (slider.offHand) {
            switch (slider.index) {
                case 0 -> slider.module.offX = -2.0f + percent * 4.0f;
                case 1 -> slider.module.offY = -2.0f + percent * 4.0f;
                case 2 -> slider.module.offZ = -2.0f + percent * 4.0f;
                case 3 -> slider.module.offScale = 0.2f + percent * 1.8f; // 0.2 - 2.0
                case 4 -> slider.module.offRotX = -180.0f + percent * 360.0f;
                case 5 -> slider.module.offRotY = -180.0f + percent * 360.0f;
                case 6 -> slider.module.offRotZ = -180.0f + percent * 360.0f;
            }
        } else {
            switch (slider.index) {
                case 0 -> slider.module.mainX = -2.0f + percent * 4.0f;
                case 1 -> slider.module.mainY = -2.0f + percent * 4.0f;
                case 2 -> slider.module.mainZ = -2.0f + percent * 4.0f;
                case 3 -> slider.module.mainScale = 0.2f + percent * 1.8f; // 0.2 - 2.0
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
