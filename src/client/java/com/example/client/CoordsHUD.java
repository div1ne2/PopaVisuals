package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Items;

public class CoordsHUD extends Module {

    private int x = 6;
    private int y = -1;
    private boolean customPos = false;

    private static final int WIDTH = 112;
    private static final int HEIGHT = 36;

    private static final int CARD_BG     = 0xCC16181D;
    private static final int CARD_BORDER = 0x22FFFFFF;
    private static final int TEXT_WHITE  = 0xFFFFFFFF;
    private static final int TEXT_MUTED  = 0xFF8E93A6;

    public CoordsHUD() {
        super("CoordsHUD");
        setEnabled(true);
    }

    @Override
    public void onRenderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;

        if (!customPos) {
            this.x = 6;
            this.y = mc.getWindow().getGuiScaledHeight() - HEIGHT - 12;
        }

        drawBorderedRoundedRect(g, x, y, WIDTH, HEIGHT, 7, CARD_BG, CARD_BORDER);

        // Иконка компаса
        drawItemIcon(g, Items.COMPASS, x + 6, y + 4);
        FontHelper.drawText(g, mc.font, "Position", x + 21, y + 7, TEXT_MUTED, false);

        String coords = mc.player.getBlockX() + " / " + mc.player.getBlockY() + " / " + mc.player.getBlockZ();
        FontHelper.drawText(g, mc.font, coords, x + 10, y + 21, TEXT_WHITE, false);
    }

    @Override public int getX() { return x; }

    @Override
    public int getY() {
        if (!customPos) {
            return Minecraft.getInstance().getWindow().getGuiScaledHeight() - HEIGHT - 12;
        }
        return y;
    }

    @Override
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.customPos = true;
    }

    @Override public int getWidth() { return WIDTH; }
    @Override public int getHeight() { return HEIGHT; }
}
