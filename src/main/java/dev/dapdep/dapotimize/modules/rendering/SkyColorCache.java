package dev.dapdep.dapotimize.modules.rendering;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

public final class SkyColorCache {
    private static ClientWorld cachedWorld;
    private static long cachedX;
    private static long cachedY;
    private static long cachedZ;
    private static int cachedTickProgress;
    private static int cachedColor;

    private static boolean frameActive;
    private static boolean cacheValid;
    private static Thread renderThread;

    private static long totalQueries;
    private static long totalHits;

    private SkyColorCache() {
    }

    public static void beginFrame() {
        cacheValid = false;
        cachedWorld = null;
        frameActive = ConfigManager.get().skyColorCacheEnabled && CompatibilityLayer.canUseSkyColorCache();
        renderThread = frameActive ? Thread.currentThread() : null;
    }

    public static boolean lookup(ClientWorld world, Vec3d cameraPos, float tickProgress) {
        if (!frameActive || Thread.currentThread() != renderThread) {
            return false;
        }

        totalQueries++;
        if (!cacheValid
            || cachedWorld != world
            || cachedX != Double.doubleToLongBits(cameraPos.x)
            || cachedY != Double.doubleToLongBits(cameraPos.y)
            || cachedZ != Double.doubleToLongBits(cameraPos.z)
            || cachedTickProgress != Float.floatToIntBits(tickProgress)) {
            return false;
        }

        totalHits++;
        return true;
    }

    public static void store(ClientWorld world, Vec3d cameraPos, float tickProgress, int color) {
        if (!frameActive || Thread.currentThread() != renderThread) {
            return;
        }

        cachedWorld = world;
        cachedX = Double.doubleToLongBits(cameraPos.x);
        cachedY = Double.doubleToLongBits(cameraPos.y);
        cachedZ = Double.doubleToLongBits(cameraPos.z);
        cachedTickProgress = Float.floatToIntBits(tickProgress);
        cachedColor = color;
        cacheValid = true;
    }

    public static int cachedColor() {
        return cachedColor;
    }

    public static void endFrame() {
        frameActive = false;
        cacheValid = false;
        cachedWorld = null;
        renderThread = null;
    }

    public static void reset() {
        endFrame();
        totalQueries = 0L;
        totalHits = 0L;
    }

    public static String status() {
        if (!ConfigManager.get().skyColorCacheEnabled) {
            return "Sky color cache: disabled in Dapotimize settings.";
        }
        if (!CompatibilityLayer.canUseSkyColorCache()) {
            return "Sky color cache: bypassed (Polytone compatibility).";
        }

        if (totalQueries == 0L) {
            return "Sky color cache: ready; no eligible queries recorded yet.";
        }

        double hitRate = totalHits * 100.0 / totalQueries;
        return String.format(
            java.util.Locale.ROOT,
            "Sky color cache: %d/%d hits (%.2f%%).",
            totalHits,
            totalQueries,
            hitRate
        );
    }
}
