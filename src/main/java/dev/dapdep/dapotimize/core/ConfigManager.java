package dev.dapdep.dapotimize.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.dapdep.dapotimize.Dapotimize;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
        FabricLoader.getInstance().getConfigDir().resolve("dapotimize.json");

    private static DapotimizeConfig config = new DapotimizeConfig();

    private ConfigManager() {
    }

    public static DapotimizeConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                JsonObject stored = JsonParser.parseReader(reader).getAsJsonObject();
                boolean legacyProfileConfig = stored.has("activeProfile") || stored.has("originalOptions");
                DapotimizeConfig loaded = GSON.fromJson(stored, DapotimizeConfig.class);
                config = loaded == null ? new DapotimizeConfig() : loaded;
                if (legacyProfileConfig) {
                    config.particleBudgetPerTick = DapotimizeConfig.DEFAULT_PARTICLE_BUDGET_PER_TICK;
                }
            } catch (IOException | JsonParseException | IllegalStateException exception) {
                Dapotimize.LOGGER.error("Could not read Dapotimize configuration; using defaults.", exception);
                config = new DapotimizeConfig();
            }
        } else {
            config = new DapotimizeConfig();
        }

        normalize();
        save();
        return config;
    }

    public static DapotimizeConfig reload() {
        return load();
    }

    public static DapotimizeConfig get() {
        return config;
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException exception) {
            Dapotimize.LOGGER.error("Could not save Dapotimize configuration.", exception);
        }
    }

    private static void normalize() {
        config.particleBudgetPerTick = Math.max(0, Math.min(config.particleBudgetPerTick, 5000));
    }
}
