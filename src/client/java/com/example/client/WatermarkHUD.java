package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;

public class WatermarkHUD extends Module {

    private int x = 6;
    private int y = 6;
    private int lastWidth = 260;
    private int lastHeight = 22;

    private static final int CAPSULE_BG     = 0xCC16181D;
    private static final int CAPSULE_BORDER = 0x22FFFFFF;
    private static final int BADGE_BLUE     = 0xFF1E88E5;
    private static final int TEXT_WHITE     = 0xFFFFFFFF;
    private static final int TEXT_MUTED     = 0xFF9AA0B4;
    private static final int ICON_CYAN      = 0xFF38BDF8;
    private static final int ICON_YELLOW    = 0xFFFFC857;
    private static final int SEP_COLOR      = 0x22FFFFFF;

    public WatermarkHUD() {
        super("WatermarkHUD");
        setEnabled(true);
    }

    @Override
    public void onRenderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;

        String nick = mc.getUser().getName();
        String fps = mc.getFps() + " fps";
        String mode = mc.hasSingleplayerServer() ? "Local" : getPingText(mc);
        String server = getServerLabel(mc);
        String tps = "20 tick/s";

        // Расчёт ширины первой капсулы
        int w1 = 28; // badge + padding
        w1 += mc.font.width(nick) + 8;
        w1 += 12 + mc.font.width(fps) + 8; // lightning + fps
        w1 += 1 + 8; // sep
        w1 += 8 + mc.font.width(mode) + 10;

        // Вторая капсула
        int w2 = 10 + 8 + mc.font.width(server) + 8 + 10 + mc.font.width(tps) + 10;
        int h = 22;
        int gap = 8;

        this.lastWidth = w1 + gap + w2;
        this.lastHeight = h;

        // Первая капсула
        drawBorderedRoundedRect(g, x, y, w1, h, 6, CAPSULE_BG, CAPSULE_BORDER);

        int curX = x + 4;
        // Синий бейдж P
        fillRoundedRect(g, curX, y + 3, 16, 16, 4, BADGE_BLUE);
        g.text(mc.font, "P", curX + 6, y + 7, TEXT_WHITE, false);
        curX += 20;

        // Ник
        g.text(mc.font, nick, curX, y + 7, TEXT_WHITE, false);
        curX += mc.font.width(nick) + 8;

        // Иконка молнии (жёлтая) + FPS
        drawLightningIcon(g, curX, y + 6, ICON_YELLOW);
        curX += 9;
        g.text(mc.font, fps, curX, y + 7, TEXT_WHITE, false);
        curX += mc.font.width(fps) + 8;

        // Разделитель
        g.fill(curX, y + 5, curX + 1, y + h - 5, SEP_COLOR);
        curX += 7;

        // Иконка сигнала + Local / ms
        drawSignalIcon(g, curX, y + 6, ICON_CYAN);
        curX += 9;
        g.text(mc.font, mode, curX, y + 7, TEXT_MUTED, false);

        // Вторая капсула
        int x2 = x + w1 + gap;
        drawBorderedRoundedRect(g, x2, y, w2, h, 6, CAPSULE_BG, CAPSULE_BORDER);

        int c2 = x2 + 8;
        drawGlobeIcon(g, c2, y + 6, ICON_CYAN);
        c2 += 10;
        g.text(mc.font, server, c2, y + 7, TEXT_WHITE, false);
        c2 += mc.font.width(server) + 10;

        drawClockIcon(g, c2, y + 6, ICON_CYAN);
        c2 += 10;
        g.text(mc.font, tps, c2, y + 7, TEXT_MUTED, false);
    }

    private String getPingText(Minecraft mc) {
        try {
            ClientPacketListener conn = mc.getConnection();
            if (conn != null && mc.player != null) {
                PlayerInfo info = conn.getPlayerInfo(mc.player.getUUID());
                if (info != null) {
                    return info.getLatency() + " ms";
                }
            }
        } catch (Exception ignored) {
        }
        return "Online";
    }

    private String getServerLabel(Minecraft mc) {
        if (mc.hasSingleplayerServer()) {
            return "Singleplayer";
        }
        ServerData data = mc.getCurrentServer();
        if (data != null && data.ip != null && !data.ip.isEmpty()) {
            return data.ip;
        }
        return "Multiplayer";
    }

    private void drawLightningIcon(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 4, y, x + 7, y + 4, color);
        g.fill(x + 2, y + 4, x + 6, y + 6, color);
        g.fill(x + 1, y + 6, x + 4, y + 9, color);
        g.fill(x + 3, y + 9, x + 6, y + 10, color);
        g.fill(x + 0, y + 6, x + 2, y + 8, color);
        g.fill(x + 5, y + 2, x + 8, y + 5, color);
    }

    private void drawSignalIcon(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x, y + 6, x + 2, y + 9, color);
        g.fill(x + 3, y + 4, x + 5, y + 9, color);
        g.fill(x + 6, y + 2, x + 8, y + 9, color);
        g.fill(x + 9, y, x + 11, y + 9, color);
    }

    private void drawGlobeIcon(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 2, y, x + 7, y + 2, color);
        g.fill(x + 2, y + 7, x + 7, y + 9, color);
        g.fill(x, y + 2, x + 2, y + 7, color);
        g.fill(x + 7, y + 2, x + 9, y + 7, color);
        g.fill(x + 3, y + 3, x + 6, y + 6, color);
    }

    private void drawClockIcon(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 2, y, x + 7, y + 2, color);
        g.fill(x + 2, y + 7, x + 7, y + 9, color);
        g.fill(x, y + 2, x + 2, y + 7, color);
        g.fill(x + 7, y + 2, x + 9, y + 7, color);
        g.fill(x + 4, y + 2, x + 5, y + 5, color);
        g.fill(x + 4, y + 4, x + 7, y + 5, color);
    }

    @Override
    public int getX() { return x; }

    @Override
    public int getY() { return y; }

    @Override
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public int getWidth() { return lastWidth; }

    @Override
    public int getHeight() { return lastHeight; }
}
