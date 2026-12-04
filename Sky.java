package com.donutgambler;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Random;

/** Animated screen overlays that act as the "sky". Drawn behind chat and the panels. */
public final class Sky {
    private static final int STARS = 90;
    private static final float[] SX = new float[STARS];
    private static final float[] SY = new float[STARS];
    private static final float[] SP = new float[STARS];

    static {
        Random r = new Random(42);
        for (int i = 0; i < STARS; i++) {
            SX[i] = r.nextFloat();
            SY[i] = r.nextFloat() * 0.65f;
            SP[i] = r.nextFloat() * 6.2831f;
        }
    }

    public static void render(GuiGraphicsExtractor g, int w, int h) {
        Cfg c = Cfg.INSTANCE;
        if (c.skyStyle <= 0) return;

        double spd = new double[]{0.5, 1.0, 2.0}[Opt.clamp(c.skySpeed, 3)];
        double k = new double[]{0.55, 1.0, 1.6}[Opt.clamp(c.skyIntensity, 3)];
        double t = (System.currentTimeMillis() % 3_600_000L) / 1000.0 * spd;
        int rgb = Opt.COLORS[Opt.clamp(c.skyColor, Opt.COLORS.length)];

        switch (c.skyStyle) {
            case 1 -> glow(g, w, h, rgb, k);
            case 2 -> aurora(g, w, h, t, k);
            case 3 -> rainbow(g, w, h, t, k);
            case 4 -> pulse(g, w, h, t, k, rgb);
            case 5 -> stars(g, w, h, t, k, rgb);
            case 6 -> sunset(g, w, h, t, k);
            case 7 -> swing(g, w, h, t, k, rgb);
            default -> { }
        }
    }

    private static void glow(GuiGraphicsExtractor g, int w, int h, int rgb, double k) {
        g.fillGradient(0, 0, w, (int) (h * 0.45), argb(0x66 * k, rgb), argb(0, rgb));
        g.fill(0, 0, w, h, argb(0x10 * k, rgb));
    }

    /** Green-to-purple curtains that wave across the top. */
    private static void aurora(GuiGraphicsExtractor g, int w, int h, double t, double k) {
        int n = 36;
        int sw = w / n + 1;
        for (int i = 0; i < n; i++) {
            double ph = t * 0.9 + i * 0.33;
            double hh = h * (0.20 + 0.10 * Math.sin(ph) + 0.05 * Math.sin(ph * 2.3));
            double hue = 0.33 + 0.45 * (0.5 + 0.5 * Math.sin(t * 0.25 + i * 0.17));
            int col = hsv(hue, 0.85, 1.0);
            double a = 0x70 * k * (0.6 + 0.4 * Math.sin(ph * 1.3 + 1));
            g.fillGradient(i * sw, 0, (i + 1) * sw, (int) hh, argb(a, col), argb(0, col));
        }
    }

    private static void rainbow(GuiGraphicsExtractor g, int w, int h, double t, double k) {
        int n = 48;
        int sw = w / n + 1;
        for (int i = 0; i < n; i++) {
            double hue = ((t * 0.08 + i / (double) n) % 1.0 + 1.0) % 1.0;
            int col = hsv(hue, 0.8, 1.0);
            g.fillGradient(i * sw, 0, (i + 1) * sw, (int) (h * 0.28), argb(0x60 * k, col), argb(0, col));
        }
    }

    private static void pulse(GuiGraphicsExtractor g, int w, int h, double t, double k, int rgb) {
        double f = 0.5 + 0.5 * Math.sin(t * 2.2);
        g.fillGradient(0, 0, w, (int) (h * 0.4), argb((0x30 + 0x55 * f) * k, rgb), argb(0, rgb));
        g.fillGradient(0, h - (int) (h * 0.3), w, h, argb(0, rgb), argb(0x44 * k * f, rgb));
    }

    private static void stars(GuiGraphicsExtractor g, int w, int h, double t, double k, int rgb) {
        g.fillGradient(0, 0, w, (int) (h * 0.5), argb(0x40 * k, 0x0A0A3C), argb(0, 0x0A0A3C));
        for (int i = 0; i < STARS; i++) {
            double tw = 0.5 + 0.5 * Math.sin(t * 2.0 + SP[i]);
            double a = (0.25 + 0.75 * tw) * 255 * Math.min(1.0, k);
            int x = (int) (SX[i] * w);
            int y = (int) (SY[i] * h);
            int s = (i % 7 == 0) ? 2 : 1;
            g.fill(x, y, x + s, y + s, argb(a, i % 5 == 0 ? rgb : 0xFFFFFF));
        }
    }

    private static void sunset(GuiGraphicsExtractor g, int w, int h, double t, double k) {
        int mid = (int) (h * (0.22 + 0.03 * Math.sin(t * 0.7)));
        g.fillGradient(0, 0, w, mid, argb(0x70 * k, 0xFF7A18), argb(0x60 * k, 0xB02CFF));
        g.fillGradient(0, mid, w, (int) (h * 0.5), argb(0x60 * k, 0xB02CFF), argb(0, 0x7B2CFF));
    }

    /** A beam of light that swings left and right across the top. */
    private static void swing(GuiGraphicsExtractor g, int w, int h, double t, double k, int rgb) {
        int n = 48;
        int sw = w / n + 1;
        double cx = w / 2.0 + Math.sin(t * 0.9) * w * 0.35;
        for (int i = 0; i < n; i++) {
            double x = i * sw + sw / 2.0;
            double d = Math.abs(x - cx) / (w * 0.28);
            if (d >= 1) continue;
            double a = (1 - d) * (1 - d) * 0x90 * k;
            double hh = h * (0.18 + 0.22 * (1 - d));
            g.fillGradient(i * sw, 0, (i + 1) * sw, (int) hh, argb(a, rgb), argb(0, rgb));
        }
    }

    static int argb(double alpha, int rgb) {
        int a = (int) Math.max(0, Math.min(255, alpha));
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    static int hsv(double h, double s, double v) {
        h = ((h % 1.0) + 1.0) % 1.0;
        int i = (int) Math.floor(h * 6);
        double f = h * 6 - i;
        double p = v * (1 - s);
        double q = v * (1 - f * s);
        double u = v * (1 - (1 - f) * s);
        double r, gr, b;
        switch (i % 6) {
            case 0 -> { r = v; gr = u; b = p; }
            case 1 -> { r = q; gr = v; b = p; }
            case 2 -> { r = p; gr = v; b = u; }
            case 3 -> { r = p; gr = q; b = v; }
            case 4 -> { r = u; gr = p; b = v; }
            default -> { r = v; gr = p; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (gr * 255) << 8) | (int) (b * 255);
    }

    private Sky() {}
}
