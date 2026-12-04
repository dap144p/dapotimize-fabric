package dev.dapdep.dapotimize.modules.tick;

import dev.dapdep.dapotimize.core.OptimizationProfile;
import net.minecraft.client.option.GameOptions;

public final class TickOptimizer {
    private TickOptimizer() {
    }

    public static void apply(GameOptions options, OptimizationProfile profile) {
        options.getSimulationDistance().setValue(profile.simulationDistance());
    }
}
