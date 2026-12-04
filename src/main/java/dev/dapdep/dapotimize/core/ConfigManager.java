package dev.dapdep.dapotimize.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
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
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;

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
                JsonElement root = JsonParser.parseReader(reader);
                if (root == null || !root.isJsonObject()) {
                    throw new JsonParseException("Dapotimize configuration root must be a JSON object.");
                }
                JsonObject stored = root.getAsJsonObject();
                boolean legacyProfileConfig = stored.has("activeProfile") || stored.has("originalOptions");
                DapotimizeConfig defaults = new DapotimizeConfig();
                DapotimizeConfig loaded = GSON.fromJson(stored, DapotimizeConfig.class);
                config = loaded == null ? defaults : loaded;

                if (!stored.has("blockEntityCullingEnabled")) {
                    config.blockEntityCullingEnabled = defaults.blockEntityCullingEnabled;
                }
                if (!stored.has("blockEntityRenderDistance")) {
                    config.blockEntityRenderDistance = defaults.blockEntityRenderDistance;
                }
                if (!stored.has("entityOcclusionCullingEnabled")) {
                    config.entityOcclusionCullingEnabled = defaults.entityOcclusionCullingEnabled;
                }
                if (!stored.has("entityOcclusionMaxDistance")) {
                    config.entityOcclusionMaxDistance = defaults.entityOcclusionMaxDistance;
                }
                if (!stored.has("entityOcclusionChecksPerTick")) {
                    config.entityOcclusionChecksPerTick = defaults.entityOcclusionChecksPerTick;
                }
                if (!stored.has("frustumCacheEnabled")) {
                    config.frustumCacheEnabled = defaults.frustumCacheEnabled;
                }
                if (!stored.has("skyColorCacheEnabled")) {
                    config.skyColorCacheEnabled = defaults.skyColorCacheEnabled;
                }
                if (!stored.has("particleBudgetEnabled")) {
                    config.particleBudgetEnabled = defaults.particleBudgetEnabled;
                }
                if (!stored.has("particleBudgetPerTick") || legacyProfileConfig) {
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
        Path temporaryPath = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".tmp");
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(temporaryPath)) {
                GSON.toJson(config, writer);
            }

            try {
                Files.move(
                    temporaryPath,
                    CONFIG_PATH,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporaryPath);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            Dapotimize.LOGGER.error("Could not save Dapotimize configuration.", exception);
        }
    }

    private static void normalize() {
        config.blockEntityRenderDistance = Math.max(16, Math.min(config.blockEntityRenderDistance, 128));
        config.entityOcclusionMaxDistance = Math.max(16, Math.min(config.entityOcclusionMaxDistance, 64));
        config.entityOcclusionChecksPerTick = Math.max(1, Math.min(config.entityOcclusionChecksPerTick, 8));
        config.particleBudgetPerTick = Math.max(0, Math.min(config.particleBudgetPerTick, 5000));
    }
}
