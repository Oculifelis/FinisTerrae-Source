package dev.finisterrae.port;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/** The few packed-colour helpers the newer versions name ARGB. */
public final class ARGB {
    private ARGB() {
    }

    public static int color(int a, int r, int g, int b) {
        return FastColor.ARGB32.color(a, r, g, b);
    }

    public static int white(float alpha) {
        return color(Mth.floor(alpha * 255.0F), 255, 255, 255);
    }

    public static int colorFromFloat(float a, float r, float g, float b) {
        return color(Mth.floor(a * 255.0F), Mth.floor(r * 255.0F), Mth.floor(g * 255.0F), Mth.floor(b * 255.0F));
    }

    public static int multiply(int a, int b) {
        return FastColor.ARGB32.multiply(a, b);
    }

    public static int alpha(int c) {
        return c >>> 24;
    }

    public static int red(int c) {
        return c >> 16 & 0xFF;
    }

    public static int green(int c) {
        return c >> 8 & 0xFF;
    }

    public static int blue(int c) {
        return c & 0xFF;
    }
}
