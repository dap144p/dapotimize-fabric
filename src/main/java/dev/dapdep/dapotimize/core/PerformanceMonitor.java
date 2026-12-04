package dev.dapdep.dapotimize.core;

import java.util.Arrays;

public final class PerformanceMonitor {
    private static final int CAPACITY = 120;
    private static final double[] TICK_SAMPLES = new double[CAPACITY];
    private static final double[] WORLD_RENDER_SAMPLES = new double[CAPACITY];
    private static final double[] SORT_BUFFER = new double[CAPACITY];

    private static long tickStartNanos;
    private static long worldRenderStartNanos;
    private static int tickIndex;
    private static int tickCount;
    private static int renderIndex;
    private static int renderCount;

    private PerformanceMonitor() {
    }

    public static void beginTick() {
        tickStartNanos = System.nanoTime();
    }

    public static void endTick() {
        if (tickStartNanos == 0L) {
            return;
        }
        record(TICK_SAMPLES, System.nanoTime() - tickStartNanos, true);
        tickStartNanos = 0L;
    }

    public static void beginWorldRender() {
        worldRenderStartNanos = System.nanoTime();
    }

    public static void endWorldRender() {
        if (worldRenderStartNanos == 0L) {
            return;
        }
        record(WORLD_RENDER_SAMPLES, System.nanoTime() - worldRenderStartNanos, false);
        worldRenderStartNanos = 0L;
    }

    public static String tickSummary() {
        return summary(TICK_SAMPLES, tickCount);
    }

    public static String worldRenderSummary() {
        return summary(WORLD_RENDER_SAMPLES, renderCount);
    }

    public static double tickP95Millis() {
        return percentile95(TICK_SAMPLES, tickCount);
    }

    public static double worldRenderP95Millis() {
        return percentile95(WORLD_RENDER_SAMPLES, renderCount);
    }

    public static int tickSampleCount() {
        return tickCount;
    }

    public static int worldRenderSampleCount() {
        return renderCount;
    }

    private static void record(double[] target, long nanos, boolean tick) {
        double millis = nanos / 1_000_000.0;
        if (tick) {
            target[tickIndex] = millis;
            tickIndex = (tickIndex + 1) % CAPACITY;
            tickCount = Math.min(tickCount + 1, CAPACITY);
        } else {
            target[renderIndex] = millis;
            renderIndex = (renderIndex + 1) % CAPACITY;
            renderCount = Math.min(renderCount + 1, CAPACITY);
        }
    }

    private static String summary(double[] values, int count) {
        if (count == 0) {
            return "collecting samples";
        }

        double total = 0.0;
        for (int i = 0; i < count; i++) {
            total += values[i];
        }
        double p95 = percentile95(values, count);
        return String.format(
            java.util.Locale.ROOT,
            "avg %.2f ms / p95 %.2f ms (%d samples)",
            total / count,
            p95,
            count
        );
    }

    private static double percentile95(double[] values, int count) {
        if (count == 0) {
            return -1.0;
        }

        System.arraycopy(values, 0, SORT_BUFFER, 0, count);
        Arrays.sort(SORT_BUFFER, 0, count);
        int p95Index = Math.min(count - 1, (int) Math.ceil(count * 0.95) - 1);
        return SORT_BUFFER[Math.max(0, p95Index)];
    }
}
