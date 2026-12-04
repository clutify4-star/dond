package com.gamblerbetter;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

/** Saved to config/gambler-better.json. Edit the regexes if the server's /pay messages differ. */
public class Config {
    public double lossLimit = 0;          // 0 = off. Blocks /pay once session net <= -lossLimit
    public double confirmAbove = 1_000_000; // /pay above this needs /gb yes
    public long cooldownMs = 1500;        // min gap between /pay commands (0 = off)
    public boolean hud = true;
    public int hudX = 6, hudY = 6;
    // group(1)=player, group(2)=amount. Check these against real chat and adjust!
    public String receivedRegex = "(\\w{3,16}) (?:paid|sent) you \\$?([\\d.,]+[KkMmBb]?)";
    public String sentRegex = "You (?:paid|sent) (\\w{3,16}) \\$?([\\d.,]+[KkMmBb]?)";

    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("gambler-better.json"); }

    public static Config load() {
        try {
            if (Files.exists(path())) return GSON.fromJson(Files.readString(path()), Config.class);
        } catch (Exception ignored) {}
        Config c = new Config(); c.save(); return c;
    }
    public void save() {
        try { Files.writeString(path(), GSON.toJson(this)); } catch (Exception ignored) {}
    }
}
