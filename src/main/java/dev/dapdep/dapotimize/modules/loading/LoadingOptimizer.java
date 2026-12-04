package dev.dapdep.dapotimize.modules.loading;

import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.core.OptimizationProfile;
import net.minecraft.client.option.GameOptions;

public final class LoadingOptimizer {
    private static final long INITIALIZED_AT_NANOS = System.nanoTime();
    private static int worldTransitions;

    private LoadingOptimizer() {
    }

    public static void apply(GameOptions options, OptimizationProfile profile) {
        options.getViewDistance().setValue(profile.viewDistance());
    }

    public static void onClientStarted() {
        double elapsedMs = (System.nanoTime() - INITIALIZED_AT_NANOS) / 1_000_000.0;
        Dapotimize.LOGGER.info("Client startup hook reached after {} ms.", String.format(java.util.Locale.ROOT, "%.1f", elapsedMs));
    }

    public static void onWorldChanged() {
        worldTransitions++;
        Dapotimize.LOGGER.debug("Client world transition observed ({} total).", worldTransitions);
    }

    public static int worldTransitions() {
        return worldTransitions;
    }
}
