package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public class ActiveModulesHUD extends Module {

    private int x = 130;
    private int y = 40;

    private static final int WIDTH = 140;
    private static final int HEADER_H = 22;
    private static final int ROW_H = 16;

    private static final int CARD_BG      = 0xCC16181D;
    private static final int CARD_BORDER  = 0x22FFFFFF;
    private static final int HEADER_SEP   = 0x18FFFFFF;
    private static final int TEXT_WHITE   = 0xFFFFFFFF;
    private static final int TEXT_HEADER  = 0xFFD0D4E2;
    private static final int ICON_CYAN    = 0xFF38BDF8;
    private static final int BADGE_BG     = 0xFF262B38;
    private static final int BADGE_TEXT   = 0xFFB8C0D8;

    private int lastHeight = HEADER_H;

    public ActiveModulesHUD() {
        super("ActiveModulesHUD");
        setEnabled(true);
    }

    private List<Module> getActiveModules() {
        List<Module> list = new ArrayList<>();
        for (Module m : ModuleManager.MODULES) {
            if (m == this) continue;
            if (m.isEnabled()) {
                list.add(m);
            }
        }
        return list;
    }

    @Override
    public void onRenderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;

        List<Module> active = getActiveModules();
        int rows = Math.max(1, active.size());
        int totalH = HEADER_H + rows * ROW_H + 6;
        this.lastHeight = totalH;

        drawBorderedRoundedRect(g, x, y, WIDTH, totalH, 7, CARD_BG, CARD_BORDER);

        // Шапка
        g.text(mc.font, "Active modules", x + 8, y + 7, TEXT_HEADER, false);
        drawLightningBadge(g, x + WIDTH - 22, y + 4, ICON_CYAN);
        g.fill(x + 6, y + HEADER_H - 1, x + WIDTH - 6, y + HEADER_H, HEADER_SEP);

        // Строки
        int ry = y + HEADER_H + 4;
        if (active.isEmpty()) {
            g.text(mc.font, "None", x + 14, ry, 0xFF6E7488, false);
            return;
        }

        for (Module m : active) {
            // Мини-иконка слева
            drawSmallDiamond(g, x + 8, ry + 3, ICON_CYAN);
            g.text(mc.font, m.getName(), x + 18, ry, TEXT_WHITE, false);

            // Бейдж "On"
            String on = "On";
            int bw = mc.font.width(on) + 8;
            int bx = x + WIDTH - bw - 8;
            fillRoundedRect(g, bx, ry - 2, bw, 12, 3, BADGE_BG);
            g.text(mc.font, on, bx + 4, ry + 1, BADGE_TEXT, false);

            ry += ROW_H;
        }
    }

    private void drawLightningBadge(GuiGraphicsExtractor g, int x, int y, int color) {
        fillRoundedRect(g, x, y, 14, 14, 4, 0xFF1E3A52);
        g.fill(x + 7, y + 2, x + 9, y + 6, color);
        g.fill(x + 5, y + 6, x + 8, y + 8, color);
        g.fill(x + 6, y + 8, x + 8, y + 11, color);
    }

    private void drawSmallDiamond(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 2, y, x + 5, y + 2, color);
        g.fill(x, y + 2, x + 7, y + 5, color);
        g.fill(x + 2, y + 5, x + 5, y + 7, color);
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
    public int getWidth() { return WIDTH; }

    @Override
    public int getHeight() { return lastHeight; }
}
