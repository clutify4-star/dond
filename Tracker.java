package com.donutgambler;

import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads server (system) messages and turns blackjack results into stats.
 * Only GAME messages count, not player chat, so another player can't fake a "you won" line.
 */
public final class Tracker {
    private static Pattern win, loss, push;
    private static String lastText = "";
    private static long lastTime;

    /** Last few messages seen, for /gl last (helps you copy the real win/loss wording). */
    public static final Deque<String> RECENT = new ArrayDeque<>();

    public static void recompile() {
        Cfg c = Cfg.INSTANCE;
        win = safe(c.winRegex);
        loss = safe(c.lossRegex);
        push = safe(c.pushRegex);
    }

    private static Pattern safe(String r) {
        try { return Pattern.compile(r); } catch (Exception e) { return null; }
    }

    public static void onGameMessage(Component message, boolean overlay) {
        if (overlay) return; // action bar spam
        String text = message.getString();

        long now = System.currentTimeMillis();
        if (text.equals(lastText) && now - lastTime < 750) return; // duplicate line
        lastText = text;
        lastTime = now;

        RECENT.addLast(text);
        while (RECENT.size() > 10) RECENT.removeFirst();

        Matcher m;
        if (win != null && (m = win.matcher(text)).find() && m.groupCount() >= 1) {
            record("WIN", parse(m.group(1)));
        } else if (loss != null && (m = loss.matcher(text)).find() && m.groupCount() >= 1) {
            record("LOSS", parse(m.group(1)));
        } else if (push != null && push.matcher(text).find()) {
            record("PUSH", 0);
        }
    }

    /** "1.5k" -> 1500, "250,000" -> 250000, "2M" -> 2000000. */
    static long parse(String s) {
        s = s.replace(",", "").replace("$", "").trim().toLowerCase();
        double mult = 1;
        if (s.endsWith("k")) { mult = 1e3; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("m")) { mult = 1e6; s = s.substring(0, s.length() - 1); }
        else if (s.endsWith("b")) { mult = 1e9; s = s.substring(0, s.length() - 1); }
        try { return Math.round(Double.parseDouble(s) * mult); } catch (Exception e) { return 0; }
    }

    private static void record(String result, long amount) {
        Cfg c = Cfg.INSTANCE;
        switch (result) {
            case "WIN" -> {
                c.wins++;
                c.totalNet += amount;
                c.sessionNet += amount;
                c.biggestWin = Math.max(c.biggestWin, amount);
                c.streak = c.streak > 0 ? c.streak + 1 : 1;
                c.bestWinStreak = Math.max(c.bestWinStreak, c.streak);
                Aura.burst = 30;
            }
            case "LOSS" -> {
                c.losses++;
                c.totalNet -= amount;
                c.sessionNet -= amount;
                c.biggestLoss = Math.max(c.biggestLoss, amount);
                c.streak = c.streak < 0 ? c.streak - 1 : -1;
            }
            default -> c.pushes++;
        }
        Cfg.Entry e = new Cfg.Entry();
        e.result = result;
        e.amount = amount;
        e.time = System.currentTimeMillis();
        c.history.add(e);
        while (c.history.size() > 500) c.history.remove(0);
        c.save();
    }

    /** 1500 -> "1.5K", no sign. */
    public static String money(long v) {
        long a = Math.abs(v);
        if (a >= 1_000_000_000L) return String.format("%.2fB", a / 1e9);
        if (a >= 1_000_000L) return String.format("%.2fM", a / 1e6);
        if (a >= 1_000L) return String.format("%.1fK", a / 1e3);
        return Long.toString(a);
    }

    /** With sign: +1.5K / -300. */
    public static String fmt(long v) {
        return (v < 0 ? "-" : "+") + money(v);
    }
}
