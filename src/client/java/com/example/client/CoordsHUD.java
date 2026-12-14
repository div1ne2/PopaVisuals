package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class CoordsHUD extends Module {

    private int x = 6;
    private int y = -1; // -1 означает авто-привязку к левому нижнему углу
    private boolean customPos = false;

    private static final int WIDTH = 112;
    private static final int HEIGHT = 38;

    private static final int CARD_BG     = 0xCC16181D;
    private static final int CARD_BORDER = 0x22FFFFFF;
    private static final int TEXT_WHITE  = 0xFFFFFFFF;
    private static final int TEXT_MUTED  = 0xFF8E93A6;
    private static final int ICON_CYAN   = 0xFF38BDF8;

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

        // Первая строка: иконка компаса + Position
        drawCompassIcon(g, x + 8, y + 7, ICON_CYAN);
        g.text(mc.font, "Position", x + 20, y + 8, TEXT_MUTED, false);

        // Вторая строка: координаты X / Y / Z
        int bx = mc.player.getBlockX();
        int by = mc.player.getBlockY();
        int bz = mc.player.getBlockZ();
        String coords = bx + " / " + by + " / " + bz;
        g.text(mc.font, coords, x + 10, y + 22, TEXT_WHITE, false);
    }

    private void drawCompassIcon(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 3, y, x + 6, y + 2, color);
        g.fill(x + 3, y + 8, x + 6, y + 10, color);
        g.fill(x, y + 3, x + 2, y + 6, color);
        g.fill(x + 7, y + 3, x + 9, y + 6, color);
        g.fill(x + 3, y + 3, x + 6, y + 6, color);
    }

    @Override
    public int getX() { return x; }

    @Override
    public int getY() {
        if (!customPos) {
            Minecraft mc = Minecraft.getInstance();
            return mc.getWindow().getGuiScaledHeight() - HEIGHT - 12;
        }
        return y;
    }

    @Override
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.customPos = true;
    }

    @Override
    public int getWidth() { return WIDTH; }

    @Override
    public int getHeight() { return HEIGHT; }
}
