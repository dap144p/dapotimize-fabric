package dev.dapdep.dapotimize.modules.loading;

import dev.dapdep.dapotimize.Dapotimize;
import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.core.OptimizationProfile;
import dev.dapdep.dapotimize.core.PerformanceMonitor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

import java.util.Locale;

public final class LoadingOptimizer {
    private static final long INITIALIZED_AT_NANOS = System.nanoTime();
    private static final int ADAPTIVE_EVALUATION_INTERVAL_TICKS = 100;
    private static final int MINIMUM_SAMPLES = 60;
    private static final int RECOVERY_WINDOWS_REQUIRED = 3;
    private static final double HIGH_TICK_P95_MS = 50.0;
    private static final double HIGH_WORLD_RENDER_P95_MS = 35.0;
    private static final double HEALTHY_TICK_P95_MS = 30.0;
    private static final double HEALTHY_WORLD_RENDER_P95_MS = 20.0;

    private static int worldTransitions;
    private static int adaptiveEvaluationTicks;
    private static int healthyWindows;

    private LoadingOptimizer() {
    }

    public static void apply(GameOptions options, OptimizationProfile profile) {
        options.getViewDistance().setValue(profile.viewDistance());
        resetAdaptiveController();
    }

    public static void onClientTick(MinecraftClient client) {
        if (client.world == null || !"low_end".equalsIgnoreCase(ConfigManager.get().activeProfile)) {
            resetAdaptiveController();
            return;
        }

        adaptiveEvaluationTicks++;
        if (adaptiveEvaluationTicks < ADAPTIVE_EVALUATION_INTERVAL_TICKS) {
            return;
        }
        adaptiveEvaluationTicks = 0;

        if (PerformanceMonitor.tickSampleCount() < MINIMUM_SAMPLES
            || PerformanceMonitor.worldRenderSampleCount() < MINIMUM_SAMPLES) {
            return;
        }

        double tickP95 = PerformanceMonitor.tickP95Millis();
        double worldRenderP95 = PerformanceMonitor.worldRenderP95Millis();
        int maximumDistance = OptimizationProfile.LOW_END.viewDistance();
        int minimumDistance = Math.max(2, maximumDistance - 2);
        int currentDistance = client.options.getViewDistance().getValue();

        if (tickP95 >= HIGH_TICK_P95_MS || worldRenderP95 >= HIGH_WORLD_RENDER_P95_MS) {
            healthyWindows = 0;
            if (currentDistance > minimumDistance) {
                int nextDistance = currentDistance - 1;
                client.options.getViewDistance().setValue(nextDistance);
                Dapotimize.LOGGER.debug(
                    "Adaptive view distance reduced to {} (tick p95 {} ms, world render p95 {} ms).",
                    nextDistance,
                    formatMillis(tickP95),
                    formatMillis(worldRenderP95)
                );
            }
            return;
        }

        if (tickP95 <= HEALTHY_TICK_P95_MS && worldRenderP95 <= HEALTHY_WORLD_RENDER_P95_MS) {
            healthyWindows++;
            if (healthyWindows >= RECOVERY_WINDOWS_REQUIRED && currentDistance < maximumDistance) {
                int nextDistance = currentDistance + 1;
                client.options.getViewDistance().setValue(nextDistance);
                healthyWindows = 0;
                Dapotimize.LOGGER.debug("Adaptive view distance recovered to {}.", nextDistance);
            }
        } else {
            healthyWindows = 0;
        }
    }

    public static String adaptiveStatus(GameOptions options) {
        if (!"low_end".equalsIgnoreCase(ConfigManager.get().activeProfile)) {
            return "Adaptive view distance: inactive (Low End profile only).";
        }

        int maximumDistance = OptimizationProfile.LOW_END.viewDistance();
        int minimumDistance = Math.max(2, maximumDistance - 2);
        double tickP95 = PerformanceMonitor.tickP95Millis();
        double renderP95 = PerformanceMonitor.worldRenderP95Millis();

        if (tickP95 < 0.0 || renderP95 < 0.0) {
            return String.format(
                Locale.ROOT,
                "Adaptive view distance: warming up (%d-%d chunks; current %d).",
                minimumDistance,
                maximumDistance,
                options.getViewDistance().getValue()
            );
        }

        return String.format(
            Locale.ROOT,
            "Adaptive view distance: %d chunks (range %d-%d); tick p95 %.1f ms; world render p95 %.1f ms.",
            options.getViewDistance().getValue(),
            minimumDistance,
            maximumDistance,
            tickP95,
            renderP95
        );
    }

    public static void resetAdaptiveController() {
        adaptiveEvaluationTicks = 0;
        healthyWindows = 0;
    }

    public static void onClientStarted() {
        double elapsedMs = (System.nanoTime() - INITIALIZED_AT_NANOS) / 1_000_000.0;
        Dapotimize.LOGGER.info("Client startup hook reached after {} ms.", String.format(Locale.ROOT, "%.1f", elapsedMs));
    }

    public static void onWorldChanged() {
        worldTransitions++;
        resetAdaptiveController();
        Dapotimize.LOGGER.debug("Client world transition observed ({} total).", worldTransitions);
    }

    public static int worldTransitions() {
        return worldTransitions;
    }

    private static String formatMillis(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
