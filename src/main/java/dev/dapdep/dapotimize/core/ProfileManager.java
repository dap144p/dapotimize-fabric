package dev.dapdep.dapotimize.core;

import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.modules.entity.EntityOptimizer;
import dev.dapdep.dapotimize.modules.loading.LoadingOptimizer;
import dev.dapdep.dapotimize.modules.particle.ParticleOptimizer;
import dev.dapdep.dapotimize.modules.rendering.RenderingOptimizer;
import dev.dapdep.dapotimize.modules.tick.TickOptimizer;
import dev.dapdep.dapotimize.modules.world.FrustumVisibilityCache;
import dev.dapdep.dapotimize.modules.world.WorldOptimizer;
import net.minecraft.client.MinecraftClient;

public final class ProfileManager {
    private ProfileManager() {
    }

    public static boolean apply(MinecraftClient client, String profileName) {
        if ("off".equalsIgnoreCase(profileName)) {
            restoreOriginal(client);
            return true;
        }

        OptimizationProfile profile = OptimizationProfile.find(profileName).orElse(null);
        if (profile == null) {
            return false;
        }

        DapotimizeConfig config = ConfigManager.get();
        if (!profile.appliesVideoOptions()) {
            config.activeProfile = profile.id();
            config.particleBudgetPerTick = profile.particleBudgetPerTick();
            LoadingOptimizer.resetAdaptiveController();
            FrustumVisibilityCache.reset();
            ConfigManager.save();
            Dapotimize.LOGGER.info(
                "Enabled optimization-only profile '{}'; preserving all Minecraft video options.",
                profile.id()
            );
            return true;
        }

        RenderingOptimizer.apply(client.options, profile);
        WorldOptimizer.apply(client.options, profile);
        EntityOptimizer.apply(client.options, profile);
        ParticleOptimizer.apply(client.options, profile);
        TickOptimizer.apply(client.options, profile);
        LoadingOptimizer.apply(client.options, profile);

        config.activeProfile = profile.id();
        config.particleBudgetPerTick = profile.particleBudgetPerTick();
        FrustumVisibilityCache.reset();
        client.options.write();
        ConfigManager.save();

        Dapotimize.LOGGER.info("Applied Dapotimize profile '{}'.", profile.id());
        return true;
    }

    public static void applyStartupProfile(MinecraftClient client) {
        String profile = ConfigManager.get().activeProfile;
        if (!"off".equalsIgnoreCase(profile)) {
            apply(client, profile);
        }
    }

    public static void restoreOriginal(MinecraftClient client) {
        DapotimizeConfig config = ConfigManager.get();
        LoadingOptimizer.resetAdaptiveController();
        FrustumVisibilityCache.reset();
        if (config.originalOptions != null) {
            config.originalOptions.restore(client.options);
            client.options.write();
        }
        config.activeProfile = "off";
        ConfigManager.save();
        Dapotimize.LOGGER.info("Restored Minecraft video options captured before Dapotimize was enabled.");
    }
}
