package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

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

    // Настоящая иконка предмета Minecraft в масштабе 0.75f
    public static void drawItemIcon(GuiGraphicsExtractor g, Item item, float x, float y) {
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(0.75f, 0.75f);
        g.renderItem(new ItemStack(item), 0, 0);
        pose.popMatrix();
    }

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
