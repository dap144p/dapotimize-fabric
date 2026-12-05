package dev.dapdep.dapotimize.modules.world;

import dev.dapdep.dapotimize.core.ConfigManager;
import dev.dapdep.dapotimize.modules.compatibility.CompatibilityLayer;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;

import java.util.Arrays;
import java.util.Locale;

public final class FrustumVisibilityCache {
    private static final int TABLE_SIZE = 1024;
    private static final int TABLE_MASK = TABLE_SIZE - 1;
    private static final int MAX_PROBES = 8;
    private static final int MINIMUM_FRAME_QUERIES = 128;
    private static final int LOW_HIT_RATE_PERCENT = 5;
    private static final int LOW_HIT_RATE_FRAMES_TO_DISABLE = 2;

    private static final double[] MIN_X = new double[TABLE_SIZE];
    private static final double[] MIN_Y = new double[TABLE_SIZE];
    private static final double[] MIN_Z = new double[TABLE_SIZE];
    private static final double[] MAX_X = new double[TABLE_SIZE];
    private static final double[] MAX_Y = new double[TABLE_SIZE];
    private static final double[] MAX_Z = new double[TABLE_SIZE];
    private static final boolean[] VISIBILITY_RESULTS = new boolean[TABLE_SIZE];
    private static final int[] SLOT_GENERATIONS = new int[TABLE_SIZE];

    private static int generation;
    private static int lowHitRateFrames;
    private static int frameQueries;
    private static int frameHits;
    private static long totalQueries;
    private static long totalHits;
    private static boolean frameActive;
    private static boolean disabledForLowHitRate;
    private static boolean lastConfiguredEnabled = true;
    private static Thread renderThread;
    private static Frustum currentFrustum;

    private FrustumVisibilityCache() {
    }

    public static void beginFrame() {
        boolean configuredEnabled = ConfigManager.get().frustumCacheEnabled;
        if (configuredEnabled != lastConfiguredEnabled) {
            lastConfiguredEnabled = configuredEnabled;
            disabledForLowHitRate = false;
            lowHitRateFrames = 0;
            clearEntries();
        }

        advanceGeneration();
        currentFrustum = null;
        frameQueries = 0;
        frameHits = 0;
        frameActive = isEligible() && !disabledForLowHitRate;
        renderThread = frameActive ? Thread.currentThread() : null;
    }

    public static void endFrame() {
        if (renderThread == null || Thread.currentThread() != renderThread) {
            return;
        }
        if (!frameActive) {
            renderThread = null;
            currentFrustum = null;
            return;
        }

        if (frameQueries >= MINIMUM_FRAME_QUERIES) {
            if (frameHits * 100L < frameQueries * LOW_HIT_RATE_PERCENT) {
                lowHitRateFrames++;
                if (lowHitRateFrames >= LOW_HIT_RATE_FRAMES_TO_DISABLE) {
                    disabledForLowHitRate = true;
                    clearEntries();
                }
            } else {
                lowHitRateFrames = 0;
            }
        } else {
            lowHitRateFrames = 0;
        }

        frameActive = false;
        renderThread = null;
        currentFrustum = null;
    }

    public static int lookup(Frustum frustum, Box box) {
        if (!frameActive || Thread.currentThread() != renderThread) {
            return -1;
        }

        frameQueries++;
        totalQueries++;

        selectFrustum(frustum);

        int slot = firstSlot(box);
        for (int probe = 0; probe < MAX_PROBES; probe++) {
            int index = (slot + probe) & TABLE_MASK;
            if (SLOT_GENERATIONS[index] != generation) {
                return -1;
            }
            if (sameBounds(index, box)) {
                frameHits++;
                totalHits++;
                return VISIBILITY_RESULTS[index] ? 1 : 0;
            }
        }

        return -1;
    }

    public static void store(Frustum frustum, Box box, boolean visible) {
        // Negative visibility results always fall through to the vanilla Frustum test.
        if (!visible || !frameActive || Thread.currentThread() != renderThread) {
            return;
        }

        selectFrustum(frustum);

        int slot = firstSlot(box);
        for (int probe = 0; probe < MAX_PROBES; probe++) {
            int index = (slot + probe) & TABLE_MASK;
            if (SLOT_GENERATIONS[index] != generation || sameBounds(index, box)) {
                SLOT_GENERATIONS[index] = generation;
                MIN_X[index] = box.minX;
                MIN_Y[index] = box.minY;
                MIN_Z[index] = box.minZ;
                MAX_X[index] = box.maxX;
                MAX_Y[index] = box.maxY;
                MAX_Z[index] = box.maxZ;
                VISIBILITY_RESULTS[index] = visible;
                return;
            }
        }
    }

    public static void invalidate(Frustum frustum) {
        if (frameActive && Thread.currentThread() == renderThread && currentFrustum == frustum) {
            advanceGeneration();
        }
    }

    public static void reset() {
        clearEntries();
        generation = 1;
        currentFrustum = null;
        renderThread = null;
        frameActive = false;
        lowHitRateFrames = 0;
        frameQueries = 0;
        frameHits = 0;
        totalQueries = 0L;
        totalHits = 0L;
        disabledForLowHitRate = false;
        lastConfiguredEnabled = ConfigManager.get().frustumCacheEnabled;
    }

    public static String status() {
        if (!ConfigManager.get().frustumCacheEnabled) {
            return "Entity bounding-box visibility cache: disabled in Dapotimize settings.";
        }
        if (!CompatibilityLayer.canUseVanillaFrustumCache()) {
            return "Entity bounding-box visibility cache: bypassed (third-party renderer/culling mod detected).";
        }
        if (disabledForLowHitRate) {
            return String.format(
                Locale.ROOT,
                "Entity bounding-box visibility cache: auto-disabled (low reuse rate; %d/%d hits).",
                totalHits,
                totalQueries
            );
        }

        double hitRate = totalQueries == 0L ? 0.0 : totalHits * 100.0 / totalQueries;
        return String.format(
            Locale.ROOT,
            "Entity bounding-box visibility cache: %s; %d/%d hits (%.2f%%).",
            frameActive ? "active" : "ready",
            totalHits,
            totalQueries,
            hitRate
        );
    }

    private static boolean isEligible() {
        return ConfigManager.get().frustumCacheEnabled
            && CompatibilityLayer.canUseVanillaFrustumCache();
    }

    private static void selectFrustum(Frustum frustum) {
        if (currentFrustum != frustum) {
            currentFrustum = frustum;
            advanceGeneration();
        }
    }

    private static boolean sameBounds(int slot, Box box) {
        return Double.doubleToLongBits(MIN_X[slot]) == Double.doubleToLongBits(box.minX)
            && Double.doubleToLongBits(MIN_Y[slot]) == Double.doubleToLongBits(box.minY)
            && Double.doubleToLongBits(MIN_Z[slot]) == Double.doubleToLongBits(box.minZ)
            && Double.doubleToLongBits(MAX_X[slot]) == Double.doubleToLongBits(box.maxX)
            && Double.doubleToLongBits(MAX_Y[slot]) == Double.doubleToLongBits(box.maxY)
            && Double.doubleToLongBits(MAX_Z[slot]) == Double.doubleToLongBits(box.maxZ);
    }

    private static int firstSlot(Box box) {
        long hash = Double.doubleToLongBits(box.minX);
        hash = 31L * hash + Double.doubleToLongBits(box.minY);
        hash = 31L * hash + Double.doubleToLongBits(box.minZ);
        hash = 31L * hash + Double.doubleToLongBits(box.maxX);
        hash = 31L * hash + Double.doubleToLongBits(box.maxY);
        hash = 31L * hash + Double.doubleToLongBits(box.maxZ);
        int mixed = (int) (hash ^ (hash >>> 32));
        mixed ^= mixed >>> 16;
        return mixed & TABLE_MASK;
    }

    private static void clearEntries() {
        Arrays.fill(SLOT_GENERATIONS, 0);
    }

    private static void advanceGeneration() {
        if (generation == Integer.MAX_VALUE) {
            Arrays.fill(SLOT_GENERATIONS, 0);
            generation = 1;
        } else {
            generation++;
        }
    }
}
