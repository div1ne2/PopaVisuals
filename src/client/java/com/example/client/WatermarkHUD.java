package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.item.Items;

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
        String pingStr = getPingText(mc);
        String server = getServerLabel(mc);
        String tps = "20 tick/s";

        // Расчёт ширины первой капсулы
        int w1 = 26;
        w1 += FontHelper.textWidth(mc.font, nick) + 8;
        w1 += 13 + FontHelper.textWidth(mc.font, fps) + 8;
        w1 += 1 + 7;
        w1 += 9 + FontHelper.textWidth(mc.font, pingStr) + 9;

        // Расчёт ширины второй капсулы
        int w2 = 15 + FontHelper.textWidth(mc.font, server) + 8
                + 15 + FontHelper.textWidth(mc.font, tps) + 8;
        int h = 22;
        int gap = 8;

        this.lastWidth = w1 + gap + w2;
        this.lastHeight = h;

        // Капсула 1
        drawBorderedRoundedRect(g, x, y, w1, h, 6, CAPSULE_BG, CAPSULE_BORDER);

        int curX = x + 4;
        fillRoundedRect(g, curX, y + 3, 16, 16, 4, BADGE_BLUE);
        FontHelper.drawCentered(g, mc.font, "P", curX + 8, y + 7, TEXT_WHITE, false);
        curX += 20;

        FontHelper.drawText(g, mc.font, nick, curX, y + 7, TEXT_WHITE, false);
        curX += FontHelper.textWidth(mc.font, nick) + 8;

        // Иконка FPS — Blaze Powder
        drawItemIcon(g, Items.BLAZE_POWDER, curX, y + 5);
        curX += 13;
        FontHelper.drawText(g, mc.font, fps, curX, y + 7, TEXT_WHITE, false);
        curX += FontHelper.textWidth(mc.font, fps) + 8;

        g.fill(curX, y + 5, curX + 1, y + h - 5, SEP_COLOR);
        curX += 7;

        // Аккуратные ровные полоски сигнала (без лесенок)
        g.fill(curX, y + 11, curX + 2, y + 15, ICON_CYAN);
        g.fill(curX + 3, y + 8, curX + 5, y + 15, ICON_CYAN);
        g.fill(curX + 6, y + 5, curX + 8, y + 15, ICON_CYAN);
        curX += 9;

        // Всегда показываем пинг (... ms)
        FontHelper.drawText(g, mc.font, pingStr, curX, y + 7, TEXT_MUTED, false);

        // Капсула 2
        int x2 = x + w1 + gap;
        drawBorderedRoundedRect(g, x2, y, w2, h, 6, CAPSULE_BG, CAPSULE_BORDER);

        int c2 = x2 + 6;
        // Иконка сервера — Ender Pearl
        drawItemIcon(g, Items.ENDER_PEARL, c2, y + 5);
        c2 += 15;
        FontHelper.drawText(g, mc.font, server, c2, y + 7, TEXT_WHITE, false);
        c2 += FontHelper.textWidth(mc.font, server) + 8;

        // Иконка tick/s — Clock
        drawItemIcon(g, Items.CLOCK, c2, y + 5);
        c2 += 15;
        FontHelper.drawText(g, mc.font, tps, c2, y + 7, TEXT_MUTED, false);
    }

    private String getPingText(Minecraft mc) {
        int ping = 0;
        try {
            ClientPacketListener conn = mc.getConnection();
            if (conn != null && mc.player != null) {
                PlayerInfo info = conn.getPlayerInfo(mc.player.getUUID());
                if (info != null) {
                    ping = info.getLatency();
                }
            }
        } catch (Exception ignored) {}
        return ping + " ms";
    }

    private String getServerLabel(Minecraft mc) {
        if (mc.hasSingleplayerServer()) return "Singleplayer";
        ServerData data = mc.getCurrentServer();
        if (data != null && data.ip != null && !data.ip.isEmpty()) return data.ip;
        return "Multiplayer";
    }

    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public void setPosition(int x, int y) { this.x = x; this.y = y; }
    @Override public int getWidth() { return lastWidth; }
    @Override public int getHeight() { return lastHeight; }
}
