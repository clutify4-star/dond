package com.donutgambler;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Sky overlay, gambling stats panel (with profit graph), chat feed and auction feed. */
public final class Hud {
    private static final Identifier SKY_ID = Identifier.fromNamespaceAndPath("donutgambler", "sky");
    private static final Identifier PANEL_ID = Identifier.fromNamespaceAndPath("donutgambler", "panel");
    private static final Identifier FEEDS_ID = Identifier.fromNamespaceAndPath("donutgambler", "feeds");

    private static final int GREEN = 0xFF55FF55;
    private static final int RED = 0xFFFF5555;

    public static void init() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, SKY_ID, Hud::sky);
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, PANEL_ID, Hud::panel);
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, FEEDS_ID, Hud::feeds);
    }

    private static void sky(GuiGraphicsExtractor g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        Sky.render(g, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
    }

    // ------------------------------------------------------------------ stats panel

    private static void panel(GuiGraphicsExtractor g, DeltaTracker dt) {
        Cfg c = Cfg.INSTANCE;
        if (!c.hud) return;
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        int games = c.wins + c.losses + c.pushes;
        int rate = (c.wins + c.losses) == 0 ? 0 : Math.round(100f * c.wins / (c.wins + c.losses));
        double hours = Math.max(System.currentTimeMillis() - c.sessionStart, 60_000L) / 3.6e6;
        long perHour = Math.round(c.sessionNet / hours);

        String streak = c.streak > 0 ? "W" + c.streak : c.streak < 0 ? "L" + (-c.streak) : "-";

        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        add(lines, colors, "Donut Gambler", 0xFFFFD54A);
        add(lines, colors, "Session: " + Tracker.fmt(c.sessionNet), c.sessionNet >= 0 ? GREEN : RED);
        add(lines, colors, "All-time: " + Tracker.fmt(c.totalNet), c.totalNet >= 0 ? GREEN : RED);
        if (games > 0) {
            add(lines, colors, "Rate: " + Tracker.fmt(perHour) + "/hr", perHour >= 0 ? GREEN : RED);
        }
        add(lines, colors, "W/L/P: " + c.wins + "/" + c.losses + "/" + c.pushes + "  (" + rate + "%)", 0xFFFFFFFF);
        add(lines, colors, "Streak: " + streak + "  (best W" + c.bestWinStreak + ")", 0xFFFFFFFF);
        add(lines, colors, "Best: +" + Tracker.money(c.biggestWin) + "  Worst: -" + Tracker.money(c.biggestLoss), 0xFFBBBBBB);

        int lh = 10, pad = 5;
        int graphW = 30 * 4;
        boolean graph = c.graph && !c.history.isEmpty();

        int textW = 0;
        for (String s : lines) textW = Math.max(textW, mc.font.width(s));
        int contentW = Math.max(textW, graph ? graphW : 0);
        int contentH = lines.size() * lh + (graph ? 30 : 0);
        int boxW = contentW + pad * 2;
        int boxH = contentH + pad * 2 - 2;

        int bx = (c.corner % 2 == 0) ? 8 : sw - boxW - 8;
        int by = (c.corner < 2) ? 8 : sh - boxH - 8;
        int x = bx + pad, y = by + pad;

        g.fill(bx, by, bx + boxW, by + boxH, 0x90000000);
        int accent = 0xFF000000 | Opt.COLORS[Opt.clamp(c.skyColor, Opt.COLORS.length)];
        g.fill(bx, by, bx + 2, by + boxH, accent);

        for (int i = 0; i < lines.size(); i++) {
            g.text(mc.font, lines.get(i), x, y + i * lh, colors.get(i), true);
        }

        if (graph) {
            int gy = y + lines.size() * lh + 4;
            int base = gy + 13;
            int n = Math.min(30, c.history.size());
            long max = 1;
            for (int i = 0; i < n; i++) {
                max = Math.max(max, c.history.get(c.history.size() - n + i).amount);
            }
            g.fill(x, base, x + graphW, base + 1, 0x60FFFFFF);
            for (int i = 0; i < n; i++) {
                Cfg.Entry e = c.history.get(c.history.size() - n + i);
                int bxp = x + i * 4;
                int hgt = Math.max(1, (int) Math.round(12.0 * e.amount / max));
                if ("WIN".equals(e.result)) {
                    g.fill(bxp, base - hgt, bxp + 3, base, GREEN);
                } else if ("LOSS".equals(e.result)) {
                    g.fill(bxp, base + 1, bxp + 3, base + 1 + hgt, RED);
                } else {
                    g.fill(bxp, base, bxp + 3, base + 1, 0xFFAAAAAA);
                }
            }
        }
    }

    private static void add(List<String> lines, List<Integer> colors, String s, int color) {
        lines.add(s);
        colors.add(color);
    }

    // ------------------------------------------------------------------ chat + auction feeds

    private static void feeds(GuiGraphicsExtractor g, DeltaTracker dt) {
        Cfg c = Cfg.INSTANCE;
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();

        int maxW = Math.min(240, sw / 3);
        // feeds sit on the opposite side from the stats panel
        boolean panelOnRight = (c.corner % 2) == 1;
        int x = panelOnRight ? 8 : sw - maxW - 8;
        int y = 8;
        long now = System.currentTimeMillis();

        if (c.chatFeed) {
            y = drawFeed(g, mc, "Chat", Feed.CHAT, x, y, maxW, now, true, Math.max(1, c.chatLines));
        }
        if (c.auctionFeed) {
            drawFeed(g, mc, "Auction", Feed.AUCTION, x, y, maxW, now, false, 5);
        }
    }

    private static int drawFeed(GuiGraphicsExtractor g, Minecraft mc, String title,
                                java.util.ArrayDeque<Feed.Line> source, int x, int y, int maxW,
                                long now, boolean fade, int maxLines) {
        List<Feed.Line> shown = new ArrayList<>();
        List<Feed.Line> all = new ArrayList<>(source);
        for (int i = all.size() - 1; i >= 0 && shown.size() < maxLines; i--) {
            Feed.Line l = all.get(i);
            if (fade && now - l.time() > 15_000) continue;
            shown.add(0, l);
        }

        if (shown.isEmpty()) {
            if (fade) return y; // nothing to show in chat: draw nothing
            int h = 14;
            g.fill(x - 4, y - 3, x + maxW + 4, y + h - 3, 0x70000000);
            g.text(mc.font, title + ": no listings seen yet", x, y, 0xFF999999, true);
            return y + h + 4;
        }

        int lh = 10;
        int boxH = (shown.size() + 1) * lh + 4;
        g.fill(x - 4, y - 3, x + maxW + 4, y - 3 + boxH, 0x70000000);
        g.text(mc.font, title, x, y, 0xFFFFD54A, true);

        for (int i = 0; i < shown.size(); i++) {
            Feed.Line l = shown.get(i);
            long age = now - l.time();
            int alpha = 255;
            if (fade && age > 12_000) {
                alpha = (int) Math.max(0, 255 * (15_000 - age) / 3_000);
            }
            if (alpha < 16) continue;

            String text = l.text();
            if (!fade) {
                long s = age / 1000;
                String ago = s < 60 ? s + "s" : (s / 60) + "m";
                text = "[" + ago + "] " + text;
            }
            text = mc.font.plainSubstrByWidth(text, maxW);
            g.text(mc.font, text, x, y + (i + 1) * lh, (alpha << 24) | 0xFFFFFF, true);
        }
        return y + boxH + 2;
    }

    private Hud() {}
}
