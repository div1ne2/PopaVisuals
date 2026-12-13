package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ClickGuiScreen extends Screen {

    // Размеры и отступы
    private static final int PANEL_WIDTH = 420; // Шире, чтобы влезло 2 колонки
    private static final int ROW_HEIGHT = 36;
    private static final int COLUMN_WIDTH = 190;
    private static final int PADDING = 10;

    // Цвета (Палитра как на скрине)
    private static final int BG_COLOR        = 0xEE111111; // Темный фон с легкой прозрачностью
    private static final int ROW_HOVER       = 0x18FFFFFF; // Подсветка строки при наведении
    private static final int TEXT_ENABLED    = 0xFFFFFFFF; // Белый текст для вкл
    private static final int TEXT_DISABLED   = 0xFF666666; // Серый текст для выкл
    private static final int TOGGLE_ON       = 0xFF8A2BE2; // Фиолетовый (BlueViolet)
    private static final int TOGGLE_OFF      = 0xFF222222; // Темно-серый
    private static final int SEPARATOR       = 0x15FFFFFF; // Тонкая линия-разделитель

    private Module draggingModule = null;

    public ClickGuiScreen() {
        super(Component.literal("PopaVisuals"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        List<Module> modules = ModuleManager.getModules();
        
        // Высчитываем высоту панели (2 колонки)
        int rows = (int) Math.ceil(modules.size() / 2.0);
        int panelHeight = rows * ROW_HEIGHT + 50; // +50 на заголовок и отступы

        // Затемнение фона
        graphics.fill(0, 0, this.width, this.height, 0x88000000);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top  = (this.height - panelHeight) / 2;

        // Рисуем фон панели
        drawPanelBackground(graphics, left, top, PANEL_WIDTH, panelHeight);

        // Заголовок
        graphics.text(this.font, "PopaVisuals", left + 16, top + 14, 0xFFFFFFFF, true);
        graphics.fill(left + 16, top + 30, left + PANEL_WIDTH - 16, top + 31, SEPARATOR); // Линия под заголовком

        int startY = top + 40;

        // Рендерим модули в 2 колонки
        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            
            int col = i % 2;
            int row = i / 2;
            
            int rowX = left + PADDING + (col * (COLUMN_WIDTH + PADDING));
            int rowY = startY + (row * ROW_HEIGHT);

            drawModuleRow(graphics, rowX, rowY, m, mouseX, mouseY);
        }

        // Инструкция внизу
        graphics.text(this.font, "Right Shift / ESC to close", left + 16, top + panelHeight - 16, 0xFF555555, false);
    }

    private void drawModuleRow(GuiGraphicsExtractor g, int x, int y, Module m, int mouseX, int mouseY) {
        int width = COLUMN_WIDTH;
        int height = ROW_HEIGHT - 4; // Небольшой отступ между строками

        // Проверка на наведение
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        if (hovered) {
            g.fill(x, y, x + width, y + height, ROW_HOVER);
        }

        // Текст модуля (белый если вкл, серый если выкл)
        int textColor = m.isEnabled() ? TEXT_ENABLED : TEXT_DISABLED;
        g.text(this.font, m.getName(), x + 10, y + (height - 8) / 2, textColor, false);

        // Иконка "..." (настройки)
        g.text(this.font, "...", x + width - 60, y + (height - 8) / 2, 0xFF888888, false);

        // Тумблер (Toggle)
        drawToggle(g, x + width - 35, y + (height - 12) / 2, m.isEnabled());

        // Линия разделитель снизу
        g.fill(x, y + height, x + width, y + height + 1, SEPARATOR);
    }

    // Отрисовка красивого тумблера
    private void drawToggle(GuiGraphicsExtractor g, int x, int y, boolean enabled) {
        int w = 24;
        int h = 12;

        // Фон тумблера
        int bgColor = enabled ? TOGGLE_ON : TOGGLE_OFF;
        g.fill(x, y, x + w, y + h, bgColor);

        // Кружок внутри (имитация круга из-за отсутствия drawCircle)
        int circleSize = h - 4; // 8 пикселей
        int circleX = enabled ? x + w - circleSize - 2 : x + 2;
        int circleY = y + 2;
        
        // Рисуем кружок
        g.fill(circleX, circleY, circleX + circleSize, circleY + circleSize, 0xFFFFFFFF);
    }

    private void drawPanelBackground(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        // Основной фон
        g.fill(x, y, x + w, y + h, BG_COLOR);
        
        // Тонкая рамка
        g.fill(x, y, x + w, y + 1, 0x22FFFFFF);
        g.fill(x, y + h - 1, x + w, y + h, 0x22FFFFFF);
        g.fill(x, y, x + 1, y + h, 0x22FFFFFF);
        g.fill(x + w - 1, y, x + w, y + h, 0x22FFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            List<Module> modules = ModuleManager.getModules();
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

                // Если кликнули по строке модуля
                if (event.x() >= rowX && event.x() <= rowX + COLUMN_WIDTH
                        && event.y() >= rowY && event.y() <= rowY + ROW_HEIGHT - 4) {
                    
                    // Если кликнули конкретно по зоне тумблера (правый край)
                    if (event.x() >= rowX + COLUMN_WIDTH - 40) {
                        m.toggle();
                    } else {
                        // Если кликнули по названию, тоже переключаем (для удобства)
                        m.toggle(); 
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
