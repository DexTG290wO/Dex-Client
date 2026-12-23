package dev.dex.atb.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.dex.atb.logging.DexLogger;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Loads and saves {@link ModConfig} as JSON in the Fabric config directory
 * (&lt;game&gt;/config/dex_atb.json). Save is atomic (temp file + rename) so a crash
 * mid-write cannot corrupt the settings.
 */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .serializeSpecialFloatingPointValues()
            .create();

    private static final String FILE_NAME = "dex_atb.json";
    private static ModConfig instance;

    private ConfigManager() {
    }

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static Path configFile() {
        return configDir().resolve(FILE_NAME);
    }

    public static synchronized ModConfig get() {
        if (instance == null) {
            instance = new ModConfig();
        }
        return instance;
    }

    /** Load from disk, falling back to defaults; backs up and heals corrupt files. */
    public static synchronized void load() {
        Path file = configFile();
        if (!Files.exists(file)) {
            instance = new ModConfig();
            instance.sanitize();
            save();
            DexLogger.info("No config found - wrote defaults to %s", file);
            return;
        }
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            ModConfig loaded = GSON.fromJson(r, ModConfig.class);
            if (loaded == null) throw new IOException("Empty config");
            instance = loaded;
            if (instance.sanitize()) {
                DexLogger.warn("Config sanitized hard limits; saving corrected values.");
                save();
            }
            DexLogger.info("Config loaded from %s", file);
        } catch (Exception e) {
            // Heal: keep a backup of the broken file, start from defaults.
            try {
                Path backup = configDir().resolve("dex_atb.json.broken." + System.currentTimeMillis());
                Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
                DexLogger.error("Corrupt config backed up to " + backup + "; using defaults.", e);
            } catch (IOException io) {
                DexLogger.error("Could not back up corrupt config.", io);
            }
            instance = new ModConfig();
            instance.sanitize();
            save();
        }
    }

    /** Atomic save. */
    public static synchronized void save() {
        if (instance == null) instance = new ModConfig();
        instance.sanitize();
        Path file = configFile();
        Path tmp = configDir().resolve("dex_atb.json.tmp");
        try {
            Files.createDirectories(configDir());
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, w);
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            DexLogger.info("Config saved to %s", file);
        } catch (IOException e) {
            DexLogger.error("Failed to save config to " + file, e);
        }
    }
}
