package dev.dapdep.dapotimize.modules.rendering;

import dev.dapdep.dapotimize.core.OptimizationProfile;
import net.minecraft.client.option.GameOptions;

public final class RenderingOptimizer {
    private RenderingOptimizer() {
    }

    public static void apply(GameOptions options, OptimizationProfile profile) {
        options.getGraphicsMode().setValue(profile.graphicsMode());
        options.getCloudRenderMode().setValue(profile.cloudMode());
        options.getEntityShadows().setValue(profile.entityShadows());
    }
}
