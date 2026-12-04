package dev.dapdep.dapotimize.modules.world;

import dev.dapdep.dapotimize.core.OptimizationProfile;
import net.minecraft.client.option.GameOptions;

public final class WorldOptimizer {
    private WorldOptimizer() {
    }

    public static void apply(GameOptions options, OptimizationProfile profile) {
        options.getBiomeBlendRadius().setValue(profile.biomeBlendRadius());
    }
}
