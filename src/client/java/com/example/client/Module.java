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

    public Module(String name) {
        this(name, inferCategory(name));
    }

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    private static Category inferCategory(String name) {
        return switch (name) {
            case "WatermarkHUD", "TargetHUD" -> Category.HUD;
            case "JumpCircles", "Trails", "TargetESP", "ViewModel" -> Category.VISUALS;
            default -> Category.UTILITIES;
        };
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }

    public void onTick() {
    }

    public void onRenderHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
    }
}
