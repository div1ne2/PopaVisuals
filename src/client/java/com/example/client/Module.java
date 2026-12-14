package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class Module {

    public enum Category {
        VISUALS("Visuals"),
        HUD("HUD"),
        UTILITIES("Utilities");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private final String name;
    private Category category;
    private boolean enabled;
    private String keyBind;

    public Module(String name) {
        this(name, inferCategory(name));
    }

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    private static Category inferCategory(String name) {
        return switch (name) {
            case "WatermarkHUD", "TargetHUD", "CoordsHUD", "ActiveModulesHUD", "HotkeysHUD" -> Category.HUD;
            case "JumpCircles", "Trails", "TargetESP", "ViewModel" -> Category.VISUALS;
            default -> Category.UTILITIES;
        };
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { this.enabled = !this.enabled; }

    public String getKeyBind() { return keyBind; }
    public void setKeyBind(String keyBind) { this.keyBind = keyBind; }

    public void onTick() {}

    public void onRenderHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {}

    public int getX() { return 0; }
    public int getY() { return 0; }
    public void setPosition(int x, int y) {}

    public int getWidth() { return 0; }
    public int getHeight() { return 0; }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= getX() && mouseX <= getX() + getWidth()
                && mouseY >= getY() && mouseY <= getY() + getHeight();
    }

    // ===== Аккуратные минималистичные иконки (ровные линии, без лесенок) =====

    /** Молния (FPS) */
    public static void drawIconBolt(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 6, y + 1, x + 10, y + 3, color);
        g.fill(x + 5, y + 3, x + 9, y + 5, color);
        g.fill(x + 4, y + 5, x + 8, y + 7, color);
        g.fill(x + 4, y + 7, x + 8, y + 9, color);
        g.fill(x + 3, y + 9, x + 7, y + 11, color);
        g.fill(x + 5, y + 11, x + 8, y + 13, color);
    }

    /** Компас (Position) */
    public static void drawIconCompass(GuiGraphicsExtractor g, int x, int y, int color) {
        // Ровная рамка 11x11
        g.fill(x + 2, y + 1, x + 10, y + 2, color);
        g.fill(x + 2, y + 11, x + 10, y + 12, color);
        g.fill(x + 1, y + 2, x + 2, y + 11, color);
        g.fill(x + 10, y + 2, x + 11, y + 11, color);
        // Стрелка
        g.fill(x + 6, y + 3, x + 7, y + 10, color);
        g.fill(x + 3, y + 6, x + 10, y + 7, color);
        // Центр
        g.fill(x + 5, y + 5, x + 8, y + 8, 0xFFFFFFFF);
    }

    /** Жемчуг / планета (Server) */
    public static void drawIconPearl(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 3, y + 2, x + 9, y + 4, color);
        g.fill(x + 2, y + 4, x + 10, y + 8, color);
        g.fill(x + 3, y + 8, x + 9, y + 10, color);
        g.fill(x + 5, y + 5, x + 7, y + 7, 0xFFFFFFFF);
    }

    /** Часы (tick/s) */
    public static void drawIconClock(GuiGraphicsExtractor g, int x, int y, int color) {
        // Рамка часов
        g.fill(x + 3, y + 1, x + 9, y + 2, color);
        g.fill(x + 3, y + 11, x + 9, y + 12, color);
        g.fill(x + 1, y + 3, x + 2, y + 10, color);
        g.fill(x + 10, y + 3, x + 11, y + 10, color);
        g.fill(x + 2, y + 2, x + 3, y + 3, color);
        g.fill(x + 9, y + 2, x + 10, y + 3, color);
        g.fill(x + 2, y + 10, x + 3, y + 11, color);
        g.fill(x + 9, y + 10, x + 10, y + 11, color);
        // Стрелки
        g.fill(x + 6, y + 3, x + 7, y + 6, color);
        g.fill(x + 6, y + 6, x + 9, y + 7, color);
    }

    /** Бирка / name tag (Hotkeys) */
    public static void drawIconTag(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 2, y + 3, x + 11, y + 10, color);
        g.fill(x + 1, y + 4, x + 2, y + 9, color);
        g.fill(x + 11, y + 4, x + 12, y + 9, color);
        // Отверстие
        g.fill(x + 4, y + 5, x + 6, y + 7, 0xFF16181D);
    }

    /** Кристалл / молния (Active modules) */
    public static void drawIconShard(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 5, y + 1, x + 8, y + 3, color);
        g.fill(x + 4, y + 3, x + 9, y + 5, color);
        g.fill(x + 3, y + 5, x + 10, y + 7, color);
        g.fill(x + 4, y + 7, x + 9, y + 9, color);
        g.fill(x + 5, y + 9, x + 8, y + 11, color);
        g.fill(x + 6, y + 2, x + 7, y + 10, 0xFFFFFFFF);
    }

    // ===== Скруглённые прямоугольники =====

    public static void fillRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w / 2, h / 2));
        if (r <= 0) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        for (int i = 0; i < r; i++) {
            double yDist = r - 0.5 - i;
            double xInset = r - Math.sqrt(Math.max(0.0, r * r - yDist * yDist));
            int inset = (int) Math.round(xInset);
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void drawBorderedRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                               int r, int bgColor, int borderColor) {
        fillRoundedRect(g, x, y, w, h, r, borderColor);
        if (w > 2 && h > 2) {
            fillRoundedRect(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), bgColor);
        }
    }
}
