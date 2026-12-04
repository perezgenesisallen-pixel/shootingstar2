package com.example.shootingstar;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Saved to config/shootingstar.json. Restart the game after editing. */
public class StarConfig {
    public int checkEveryTicks = 200;   // 200 ticks = 10 seconds
    public double nightChance = 0.08;   // about 4 per night
    public double dayChance = 0.004;    // rare
    public boolean craters = true;      // false = no terrain damage, no rock

    public static StarConfig load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path path = FabricLoader.getInstance().getConfigDir().resolve("shootingstar.json");
        try {
            if (Files.exists(path)) {
                StarConfig loaded = gson.fromJson(Files.readString(path), StarConfig.class);
                if (loaded != null) return loaded;
            } else {
                Files.writeString(path, gson.toJson(new StarConfig()));
            }
        } catch (Exception e) {
            System.err.println("[shootingstar] Could not read config, using defaults: " + e.getMessage());
        }
        return new StarConfig();
    }
}
