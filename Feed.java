package com.donutgambler;

import java.util.ArrayDeque;
import java.util.regex.Pattern;

/** Keeps the recent chat lines and auction lines that the HUD draws on screen. */
public final class Feed {
    public record Line(String text, long time) {}

    public static final ArrayDeque<Line> CHAT = new ArrayDeque<>();
    public static final ArrayDeque<Line> AUCTION = new ArrayDeque<>();

    private static Pattern auction;
    private static String last = "";
    private static long lastTime;

    public static void recompile() {
        try {
            auction = Pattern.compile(Cfg.INSTANCE.auctionRegex);
        } catch (Exception e) {
            auction = null;
        }
    }

    public static void onMessage(String text, boolean player) {
        if (text == null || text.isBlank()) return;
        long now = System.currentTimeMillis();
        if (text.equals(last) && now - lastTime < 500) return;
        last = text;
        lastTime = now;

        push(CHAT, text, now, 40);
        if (auction != null && auction.matcher(text).find()) {
            push(AUCTION, text, now, 20);
        }
    }

    private static void push(ArrayDeque<Line> q, String text, long now, int cap) {
        q.addLast(new Line(text, now));
        while (q.size() > cap) q.removeFirst();
    }

    public static void clear() {
        CHAT.clear();
        AUCTION.clear();
    }

    private Feed() {}
}
