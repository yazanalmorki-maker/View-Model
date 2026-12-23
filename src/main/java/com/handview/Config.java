package com.handview;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class HandSettings {
        public float x, y, z, rotX, rotY, rotZ;
        public float scale = 1f;
        public boolean hidden, noSwing, noEquip;
    }

    public HandSettings main = new HandSettings();
    public HandSettings off = new HandSettings();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("handview.json");
    public static Config INSTANCE = new Config();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null && c.main != null && c.off != null) INSTANCE = c;
            }
        } catch (Exception e) {
            System.err.println("[HandView] Could not load config: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (Exception e) {
            System.err.println("[HandView] Could not save config: " + e.getMessage());
        }
    }
}
