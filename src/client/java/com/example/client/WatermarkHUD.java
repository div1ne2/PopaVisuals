package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class WatermarkHUD extends Module {

    public WatermarkHUD() {
        super("WatermarkHUD");
    }

    @Override
    public void onRenderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;

        String text = "PopaVisuals | FPS: " + mc.getFps();
        int x = 6;
        int y = 6;
        int textWidth = mc.font.width(text);

        graphics.fill(x - 4, y - 3, x + textWidth + 4, y + 10, 0x88000000);
        graphics.text(mc.font, text, x, y, 0xFFFFFFFF, true);
    }
}
