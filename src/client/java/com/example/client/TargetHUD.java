package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.entity.LivingEntity;

import java.util.Locale;

public class TargetHUD extends Module {

    private int x = 160;
    private int y = 120;

    public static final int WIDTH = 165;
    public static final int HEIGHT = 44;

    private static final int CARD_BG     = 0xCC16181D;
    private static final int CARD_BORDER = 0x22FFFFFF;
    private static final int AVATAR_BG   = 0xFF262B38;
    private static final int TEXT_WHITE  = 0xFFFFFFFF;
    private static final int TEXT_MUTED  = 0xFF9AA0B4;
    private static final int BAR_TRACK   = 0xFF222634;
    private static final int COLOR_START = 0xFF7B4DFF;
    private static final int COLOR_END   = 0xFF38BDF8;

    private LivingEntity target;
    private int lastAttackTick = -1000;
    private float displayHealth = 0.0f;

    public TargetHUD() {
        super("TargetHUD");
        setEnabled(true);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        boolean isPreview = mc.gui.screen() instanceof ClickGuiScreen
                || mc.gui.screen() instanceof ChatScreen;

        if (isPreview) {
            target = mc.player;
            displayHealth = mc.player.getHealth();
            return;
        }

        LivingEntity found = null;

        // Удар по сущности — держим цель 4 секунды (80 тиков)
        if (mc.player.getLastHurtMob() instanceof LivingEntity hurt && hurt != mc.player && hurt.isAlive()) {
            if (mc.player.distanceTo(hurt) <= 12.0f) {
                lastAttackTick = mc.player.tickCount;
                found = hurt;
            }
        }

        // Наведение прицела на цель в радиусе 4.5 блоков
        if (found == null && mc.crosshairPickEntity instanceof LivingEntity looked
                && looked != mc.player && looked.isAlive()
                && mc.player.distanceTo(looked) <= 4.5f) {
            found = looked;
        }

        if (found != null) {
            if (target != found) {
                displayHealth = found.getHealth();
            }
            target = found;
        } else if (target != null) {
            boolean expired = (mc.player.tickCount - lastAttackTick) > 80;
            boolean invalid = !target.isAlive() || target.isRemoved()
                    || mc.player.distanceTo(target) > 15.0f;

            if (expired || invalid) {
                target = null;
            }
        }

        if (target != null) {
            displayHealth += (target.getHealth() - displayHealth) * 0.2f;
        }
    }

    @Override
    public void onRenderHud(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        boolean isPreview = mc.gui.screen() instanceof ClickGuiScreen
                || mc.gui.screen() instanceof ChatScreen;

        LivingEntity renderTarget = isPreview ? mc.player : target;
        if (renderTarget == null) return;

        if (isPreview) {
            displayHealth = renderTarget.getHealth();
        }

        drawBorderedRoundedRect(g, x, y, WIDTH, HEIGHT, 8, CARD_BG, CARD_BORDER);

        int avatarX = x + 8;
        int avatarY = y + 10;
        fillRoundedRect(g, avatarX, avatarY, 24, 24, 6, AVATAR_BG);

        String name = renderTarget.getName().getString();
        String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
        FontHelper.drawCentered(g, mc.font, initial, avatarX + 12, avatarY + 8, 0xFF38BDF8, false);

        int infoX = x + 38;
        FontHelper.drawText(g, mc.font, name, infoX, y + 7, TEXT_WHITE, false);

        float dist = renderTarget == mc.player ? 0.0f : mc.player.distanceTo(renderTarget);
        String distStr = String.format(Locale.ROOT, "%.1f m", dist);
        int distW = FontHelper.textWidth(mc.font, distStr);
        FontHelper.drawText(g, mc.font, distStr, x + WIDTH - 8 - distW, y + 7, TEXT_MUTED, false);

        float hp = renderTarget.getHealth();
        String hpStr = String.format(Locale.ROOT, "%.1f HP", hp);
        int hpW = FontHelper.textWidth(mc.font, hpStr);
        FontHelper.drawText(g, mc.font, hpStr, x + WIDTH - 8 - hpW, y + 17, 0xFFD0D4E2, false);

        int barX = infoX;
        int barY = y + 30;
        int barW = WIDTH - 46;
        int barH = 6;

        fillRoundedRect(g, barX, barY, barW, barH, 3, BAR_TRACK);

        float maxHp = Math.max(1.0f, renderTarget.getMaxHealth());
        float pct = Math.max(0.0f, Math.min(1.0f, displayHealth / maxHp));
        int fillW = Math.max(0, (int) (barW * pct));

        if (fillW > 0) {
            drawGradientRoundedBar(g, barX, barY, fillW, barH, 3, COLOR_START, COLOR_END, barW);
        }
    }

    private void drawGradientRoundedBar(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                        int radius, int colorStart, int colorEnd, int maxW) {
        if (w <= 0) return;
        int fixedW = Math.min(w, maxW);
        int r = Math.min(radius, Math.min(h / 2, fixedW / 2));

        for (int i = 0; i < fixedW; i++) {
            float t = fixedW <= 1 ? 0.0f : (float) i / (fixedW - 1);
            int color = lerpColor(colorStart, colorEnd, t);

            int inset = 0;
            if (i < r) {
                double dy = r - 0.5 - i;
                inset = (int) Math.round(r - Math.sqrt(Math.max(0.0, r * r - dy * dy)));
            } else if (i >= fixedW - r) {
                double dy = r - 0.5 - (fixedW - 1 - i);
                inset = (int) Math.round(r - Math.sqrt(Math.max(0.0, r * r - dy * dy)));
            }
            g.fill(x + i, y + inset, x + i + 1, y + h - inset, color);
        }
    }

    private static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;

        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int gg = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);

        return (a << 24) | (r << 16) | (gg << 8) | b;
    }

    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public void setPosition(int x, int y) { this.x = x; this.y = y; }
    @Override public int getWidth() { return WIDTH; }
    @Override public int getHeight() { return HEIGHT; }
}
