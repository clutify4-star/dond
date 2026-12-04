package com.donutgambler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saved to .minecraft/config/donutgambler.json. Everything here can also be changed in /gl menu. */
public class Cfg {
    public static class Entry {
        public String result; // WIN / LOSS / PUSH
        public long amount;
        public long time;
    }

    // Group 1 must capture the amount, e.g. "1.5k", "250,000", "2M". Tune with /gl last.
    public String winRegex = "(?i)you won \\$?([\\d.,]+[kmb]?)";
    public String lossRegex = "(?i)you lost \\$?([\\d.,]+[kmb]?)";
    public String pushRegex = "(?i)\\bpush\\b|\\btie\\b|\\bdraw\\b";
    // Lines matching this go into the auction feed.
    public String auctionRegex = "(?i)(auction|/ah\\b|\\blisted\\b|\\bsold\\b|\\bpurchased\\b|\\bbought\\b)";

    // Panels
    public boolean hud = true;
    public boolean graph = true;
    public boolean chatFeed = true;
    public boolean auctionFeed = true;
    public int corner = 0;      // 0 top-left, 1 top-right, 2 bottom-left, 3 bottom-right
    public int chatLines = 6;

    // Aura
    public boolean aura = true;
    public boolean auraReactive = true; // turns blue soul fire when you are down on the session
    public int auraShape = 0;
    public int auraParticle = 0;
    public int auraSize = 1;            // 0..2

    // Sky
    public int skyStyle = 2;            // see Opt.SKY
    public int skyColor = 0;            // see Opt.COLORS
    public int skySpeed = 1;            // 0..2
    public int skyIntensity = 1;        // 0..2

    // Stats
    public long totalNet, sessionNet, biggestWin, biggestLoss;
    public int wins, losses, pushes;
    public int streak;                  // +N = N wins in a row, -N = N losses in a row
    public int bestWinStreak;
    public List<Entry> history = new ArrayList<>();

    public transient long sessionStart = System.currentTimeMillis();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("donutgambler.json");
    }

    public static Cfg INSTANCE = load();

    public static Cfg load() {
        try {
            if (Files.exists(path())) {
                Cfg c = GSON.fromJson(Files.readString(path()), Cfg.class);
                if (c != null) {
                    c.sessionNet = 0;
                    if (c.history == null) c.history = new ArrayList<>();
                    return c;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Cfg();
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
