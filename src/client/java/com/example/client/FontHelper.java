package com.example.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;

public final class FontHelper {

    public static final float SCALE = 0.85f;

    private static final Style SMOOTH_STYLE = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("minecraft", "uniform"))
    );

    private FontHelper() {}

    public static void drawText(GuiGraphicsExtractor g, Font font, String text, float x, float y, int color, boolean shadow) {
        drawText(g, font, text, x, y, color, shadow, SCALE);
    }

    public static void drawText(GuiGraphicsExtractor g, Font font, String text, float x, float y, int color, boolean shadow, float scale) {
        if (text == null || text.isEmpty()) return;

        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);

        Component comp = Component.literal(text).withStyle(SMOOTH_STYLE);
        g.text(font, comp, 0, 0, color, shadow);

        pose.popMatrix();
    }

    public static void drawCentered(GuiGraphicsExtractor g, Font font, String text, float centerX, float y, int color, boolean shadow) {
        float w = textWidth(font, text);
        drawText(g, font, text, centerX - w / 2.0f, y, color, shadow);
    }

    public static int textWidth(Font font, String text) {
        if (text == null || text.isEmpty()) return 0;
        Component comp = Component.literal(text).withStyle(SMOOTH_STYLE);
        return Math.round(font.width(comp) * SCALE);
    }
}
