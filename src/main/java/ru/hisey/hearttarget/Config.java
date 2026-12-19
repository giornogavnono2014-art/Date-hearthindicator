package ru.hisey.hearttarget;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("heart-target-indicator.json");

    // Position is stored relative to the center of the screen so it survives resolution changes.
    public int offsetX = 0;
    public int offsetY = 30;
    public float scale = 1.0f;
    public float alpha = 1.0f;
    public float normalRed = 1.0f;
    public float normalGreen = 1.0f;
    public float normalBlue = 1.0f;
    public float absorptionRed = 1.0f;
    public float absorptionGreen = 0.72f;
    public float absorptionBlue = 0.12f;
    public float brightness = 1.0f;

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
                if (loaded != null) {
                    loaded.sanitize();
                    return loaded;
                }
            }
        } catch (Exception exception) {
            System.err.println("[DaeHeart] Could not read config: " + exception.getMessage());
        }
        Config config = new Config();
        config.save();
        return config;
    }

    public void save() {
        sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception exception) {
            System.err.println("[DaeHeart] Could not save config: " + exception.getMessage());
        }
    }

    private void sanitize() {
        scale = clamp(scale, 0.5f, 3.0f);
        alpha = clamp(alpha, 0.10f, 1.0f);
        brightness = clamp(brightness, 0.10f, 1.0f);
        normalRed = clamp(normalRed, 0, 1); normalGreen = clamp(normalGreen, 0, 1); normalBlue = clamp(normalBlue, 0, 1);
        absorptionRed = clamp(absorptionRed, 0, 1); absorptionGreen = clamp(absorptionGreen, 0, 1); absorptionBlue = clamp(absorptionBlue, 0, 1);
    }

    private static float clamp(float value, float min, float max) {
        if (Float.isNaN(value) || Float.isInfinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
