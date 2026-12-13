package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class WatermarkHUD {

    private boolean enabled = true;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean e) { this.enabled = e; }
    public void toggle() { this.enabled = !this.enabled; }

    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.player == null || mc.gui.hud.isHidden()) return;

        String text = "PopaVisuals | FPS: " + mc.getFps();
        int x = 6;
        int y = 6;
        int textWidth = mc.font.width(text);

        // Тёмная полупрозрачная плашка (0x88000000 - черный цвет с прозрачностью)
        graphics.fill(x - 4, y - 3, x + textWidth + 4, y + 10, 0x88000000);

        // Белый текст с тенью
        graphics.text(mc.font, text, x, y, 0xFFFFFFFF, true);
    }
}
