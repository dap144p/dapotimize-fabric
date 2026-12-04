package dev.dapdep.dapotimize.modules.particle;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.OptimizationProfile;
import net.minecraft.client.option.GameOptions;

public final class ParticleOptimizer {
    private static int spawnedThisTick;

    private ParticleOptimizer() {
    }

    public static void apply(GameOptions options, OptimizationProfile profile) {
        options.getParticles().setValue(profile.particleMode());
        ConfigManager.get().particleBudgetPerTick = profile.particleBudgetPerTick();
    }

    public static void beginClientTick() {
        spawnedThisTick = 0;
    }

    public static boolean allowSpawn() {
        int budget = ConfigManager.get().particleBudgetPerTick;
        if (budget <= 0 || spawnedThisTick >= budget) {
            return false;
        }
        spawnedThisTick++;
        return true;
    }

    public static int spawnedThisTick() {
        return spawnedThisTick;
    }
}
