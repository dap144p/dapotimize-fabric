package dev.dapdep.dapotimize.modules.compatibility;

import dev.dapdep.dapotimize.Dapotimize;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

public final class CompatibilityLayer {
    private static final List<String> KNOWN_MODS = List.of(
        "sodium",
        "iris",
        "immediatelyfast",
        "lithium",
        "ferritecore",
        "modernfix",
        "entityculling",
        "moreculling",
        "dynamic_fps",
        "canvas",
        "polytone",
        "vulkanmod",
        "optifabric"
    );

    private static final List<String> FRUSTUM_CACHE_CONFLICT_MODS = List.of(
        "sodium",
        "iris",
        "immediatelyfast",
        "entityculling",
        "moreculling",
        "canvas",
        "vulkanmod",
        "optifabric"
    );

    private static List<String> detectedMods = List.of();

    private CompatibilityLayer() {
    }

    public static void initialize() {
        FabricLoader loader = FabricLoader.getInstance();
        List<String> detected = new ArrayList<>();
        for (String modId : KNOWN_MODS) {
            if (loader.isModLoaded(modId)) {
                detected.add(modId);
            }
        }
        detectedMods = List.copyOf(detected);
        Dapotimize.LOGGER.info("Compatibility scan complete: {}", summary());
    }

    public static String summary() {
        return detectedMods.isEmpty() ? "no known optimization mods detected" : String.join(", ", detectedMods);
    }

    public static boolean canUseVanillaFrustumCache() {
        for (String modId : FRUSTUM_CACHE_CONFLICT_MODS) {
            if (detectedMods.contains(modId)) {
                return false;
            }
        }
        return true;
    }

    public static boolean canUseSkyColorCache() {
        return !detectedMods.contains("polytone");
    }

    public static boolean canUseEntityOcclusionCulling() {
        return !detectedMods.contains("entityculling");
    }

    public static List<String> detectedMods() {
        return detectedMods;
    }
}
