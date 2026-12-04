package com.gamblerbetter;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Tracker {
    public static class Tx { public long t; public String player; public double amount; /* +in / -out */ }
    public static class Data {
        public List<Tx> history = new ArrayList<>();
        public Map<String, Double> ledger = new HashMap<>();
        public double allTimeNet = 0;
    }

    final Config cfg;
    Data data = new Data();
    public double sessionIn, sessionOut;
    public int streak; // +wins / -losses in a row (a "win" = you received money)
    public long lastPay = 0;
    Pattern recv, sent;
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public Tracker(Config cfg) { this.cfg = cfg; compile(); load(); }

    public void compile() {
        try { recv = Pattern.compile(cfg.receivedRegex); sent = Pattern.compile(cfg.sentRegex); }
        catch (PatternSyntaxException e) { recv = Pattern.compile("$^"); sent = recv; }
    }

    static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("gambler-better-data.json"); }
    void load() { try { if (Files.exists(file())) data = GSON.fromJson(Files.readString(file()), Data.class); } catch (Exception ignored) {} }
    void save() { try { Files.writeString(file(), GSON.toJson(data)); } catch (Exception ignored) {} }

    public double sessionNet() { return sessionIn - sessionOut; }

    public static double parseAmount(String s) {
        s = s.replace(",", "").trim();
        double mult = 1;
        char c = Character.toLowerCase(s.charAt(s.length() - 1));
        if (c == 'k') mult = 1e3; else if (c == 'm') mult = 1e6; else if (c == 'b') mult = 1e9;
        if (mult != 1) s = s.substring(0, s.length() - 1);
        return Double.parseDouble(s) * mult;
    }

    public static String fmt(double v) {
        double a = Math.abs(v); String sign = v < 0 ? "-" : "";
        if (a >= 1e9) return String.format("%s%.2fB", sign, a / 1e9);
        if (a >= 1e6) return String.format("%s%.2fM", sign, a / 1e6);
        if (a >= 1e3) return String.format("%s%.1fK", sign, a / 1e3);
        return String.format("%s%.0f", sign, a);
    }

    /** Feed every chat line here. */
    public void onChat(String line) {
        try {
            Matcher m = recv.matcher(line);
            if (m.find()) { record(m.group(1), parseAmount(m.group(2))); return; }
            m = sent.matcher(line);
            if (m.find()) record(m.group(1), -parseAmount(m.group(2)));
        } catch (Exception ignored) {}
    }

    void record(String player, double amount) {
        Tx t = new Tx(); t.t = System.currentTimeMillis(); t.player = player; t.amount = amount;
        data.history.add(t);
        data.ledger.merge(player, amount, Double::sum);
        data.allTimeNet += amount;
        if (amount > 0) { sessionIn += amount; streak = streak > 0 ? streak + 1 : 1; }
        else { sessionOut += -amount; streak = streak < 0 ? streak - 1 : -1; }
        save();
    }

    public void resetSession() { sessionIn = sessionOut = 0; streak = 0; }

    public String exportCsv() throws Exception {
        Path out = FabricLoader.getInstance().getConfigDir().resolve("gambler-better-export.csv");
        StringBuilder sb = new StringBuilder("timestamp,player,amount\n");
        for (Tx t : data.history) sb.append(t.t).append(',').append(t.player).append(',').append(t.amount).append('\n');
        Files.writeString(out, sb.toString());
        return out.toString();
    }
}
