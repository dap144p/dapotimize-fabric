package dev.dapdep.dapotimize.modules.particle;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.DapotimizeConfig;

public final class ParticleOptimizer {
    private static int spawnedThisTick;

    private ParticleOptimizer() {
    }

    public static void beginClientTick() {
        spawnedThisTick = 0;
    }

    public static boolean allowSpawn() {
        DapotimizeConfig config = ConfigManager.get();
        if (!config.particleBudgetEnabled) {
            return true;
        }

        int budget = config.particleBudgetPerTick;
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
