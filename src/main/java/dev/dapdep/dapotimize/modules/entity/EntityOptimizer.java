package dev.dapdep.dapotimize.modules.entity;

import dev.dapdep.dapotimize.core.OptimizationProfile;
import net.minecraft.client.option.GameOptions;

public final class EntityOptimizer {
    private EntityOptimizer() {
    }

    public static void apply(GameOptions options, OptimizationProfile profile) {
        options.getEntityDistanceScaling().setValue(profile.entityDistanceScaling());
    }
}
