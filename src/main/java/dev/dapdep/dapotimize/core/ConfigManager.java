package dev.dapdep.dapotimize.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.dapdep.dapotimize.Dapotimize;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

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

    public static DapotimizeConfig load(MinecraftClient client) {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                DapotimizeConfig loaded = GSON.fromJson(reader, DapotimizeConfig.class);
                config = loaded == null ? new DapotimizeConfig() : loaded;
            } catch (IOException | JsonParseException exception) {
                Dapotimize.LOGGER.error("Could not read Dapotimize configuration; using defaults.", exception);
                config = new DapotimizeConfig();
            }
        } else {
            config = new DapotimizeConfig();
        }

        normalize(client);
        save();
        return config;
    }

    public static DapotimizeConfig reload(MinecraftClient client) {
        return load(client);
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

    private static void normalize(MinecraftClient client) {
        if (config.activeProfile == null || config.activeProfile.isBlank()) {
            config.activeProfile = "balanced";
        }
        config.particleBudgetPerTick = Math.max(0, Math.min(config.particleBudgetPerTick, 5000));
        if (config.originalOptions == null) {
            config.originalOptions = DapotimizeConfig.OptionsSnapshot.capture(client.options);
        }
    }
}
