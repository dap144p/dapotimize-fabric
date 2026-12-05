package dev.dapdep.dapotimize.core;

import java.util.Arrays;

public final class PerformanceMonitor {
    private static final int CAPACITY = 120;
    private static final double[] TICK_SAMPLES = new double[CAPACITY];
    private static final double[] WORLD_RENDER_SAMPLES = new double[CAPACITY];
    private static final double[] FRAME_SAMPLES = new double[CAPACITY];
    private static final double[] GAME_RENDERER_SAMPLES = new double[CAPACITY];
    private static final double[] WINDOW_SWAP_SAMPLES = new double[CAPACITY];
    private static final double[] REMAINING_FRAME_SAMPLES = new double[CAPACITY];
    private static final double[] ENTITY_RENDER_SAMPLES = new double[CAPACITY];
    private static final double[] BLOCK_ENTITY_RENDER_SAMPLES = new double[CAPACITY];
    private static final double[] PARTICLE_RENDER_SAMPLES = new double[CAPACITY];
    private static final double[] HUD_RENDER_SAMPLES = new double[CAPACITY];
    private static final double[] SCREEN_RENDER_SAMPLES = new double[CAPACITY];
    private static final double[] SORT_BUFFER = new double[CAPACITY];

    private static long tickStartNanos;
    private static long worldRenderStartNanos;
    private static long frameStartNanos;
    private static long gameRendererNanos;
    private static long windowSwapNanos;
    private static long entityRenderNanos;
    private static long blockEntityRenderNanos;
    private static long particleRenderNanos;
    private static long hudRenderNanos;
    private static long screenRenderNanos;

    private static int tickIndex;
    private static int tickCount;
    private static int renderIndex;
    private static int renderCount;
    private static int frameIndex;
    private static int frameCount;

    private static int entityRenderCalls;
    private static int blockEntityRenderCalls;
    private static int particleRenderPasses;
    private static int hudRenderCalls;
    private static int screenRenderCalls;

    private static int lastEntityRenderCalls;
    private static int lastBlockEntityRenderCalls;
    private static int lastParticleRenderPasses;
    private static int lastHudRenderCalls;
    private static int lastScreenRenderCalls;

    private static boolean frameActive;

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

    public static void beginFrame() {
        frameStartNanos = System.nanoTime();
        entityRenderNanos = 0L;
        blockEntityRenderNanos = 0L;
        particleRenderNanos = 0L;
        hudRenderNanos = 0L;
        screenRenderNanos = 0L;
        gameRendererNanos = 0L;
        windowSwapNanos = 0L;
        entityRenderCalls = 0;
        blockEntityRenderCalls = 0;
        particleRenderPasses = 0;
        hudRenderCalls = 0;
        screenRenderCalls = 0;
        frameActive = true;
    }

    public static void endFrame() {
        if (!frameActive || frameStartNanos == 0L) {
            return;
        }

        long frameNanos = System.nanoTime() - frameStartNanos;
        FRAME_SAMPLES[frameIndex] = toMillis(frameNanos);
        GAME_RENDERER_SAMPLES[frameIndex] = toMillis(gameRendererNanos);
        WINDOW_SWAP_SAMPLES[frameIndex] = toMillis(windowSwapNanos);
        REMAINING_FRAME_SAMPLES[frameIndex] = toMillis(Math.max(0L,
            frameNanos - gameRendererNanos - windowSwapNanos));
        ENTITY_RENDER_SAMPLES[frameIndex] = toMillis(entityRenderNanos);
        BLOCK_ENTITY_RENDER_SAMPLES[frameIndex] = toMillis(blockEntityRenderNanos);
        PARTICLE_RENDER_SAMPLES[frameIndex] = toMillis(particleRenderNanos);
        HUD_RENDER_SAMPLES[frameIndex] = toMillis(hudRenderNanos);
        SCREEN_RENDER_SAMPLES[frameIndex] = toMillis(screenRenderNanos);

        lastEntityRenderCalls = entityRenderCalls;
        lastBlockEntityRenderCalls = blockEntityRenderCalls;
        lastParticleRenderPasses = particleRenderPasses;
        lastHudRenderCalls = hudRenderCalls;
        lastScreenRenderCalls = screenRenderCalls;

        frameIndex = (frameIndex + 1) % CAPACITY;
        frameCount = Math.min(frameCount + 1, CAPACITY);
        frameStartNanos = 0L;
        frameActive = false;
    }

    public static long beginGameRenderer() {
        return frameActive ? System.nanoTime() : 0L;
    }

    public static void endGameRenderer(long startedAt) {
        if (frameActive && startedAt > 0L) gameRendererNanos += System.nanoTime() - startedAt;
    }

    public static long beginWindowSwap() {
        return frameActive ? System.nanoTime() : 0L;
    }

    public static void endWindowSwap(long startedAt) {
        if (frameActive && startedAt > 0L) windowSwapNanos += System.nanoTime() - startedAt;
    }

    public static long beginEntityRender() {
        if (!frameActive) return 0L;
        entityRenderCalls++;
        return System.nanoTime();
    }

    public static void endEntityRender(long startedAt) {
        if (frameActive && startedAt > 0L) entityRenderNanos += System.nanoTime() - startedAt;
    }

    public static long beginBlockEntityRender() {
        if (!frameActive) return 0L;
        blockEntityRenderCalls++;
        return System.nanoTime();
    }

    public static void endBlockEntityRender(long startedAt) {
        if (frameActive && startedAt > 0L) blockEntityRenderNanos += System.nanoTime() - startedAt;
    }

    public static long beginParticleRender() {
        if (!frameActive) return 0L;
        particleRenderPasses++;
        return System.nanoTime();
    }

    public static void endParticleRender(long startedAt) {
        if (frameActive && startedAt > 0L) particleRenderNanos += System.nanoTime() - startedAt;
    }

    public static long beginHudRender() {
        if (!frameActive) return 0L;
        hudRenderCalls++;
        return System.nanoTime();
    }

    public static void endHudRender(long startedAt) {
        if (frameActive && startedAt > 0L) hudRenderNanos += System.nanoTime() - startedAt;
    }

    public static long beginScreenRender() {
        if (!frameActive) return 0L;
        screenRenderCalls++;
        return System.nanoTime();
    }

    public static void endScreenRender(long startedAt) {
        if (frameActive && startedAt > 0L) screenRenderNanos += System.nanoTime() - startedAt;
    }

    public static String tickSummary() { return summary(TICK_SAMPLES, tickCount); }
    public static String worldRenderSummary() { return summary(WORLD_RENDER_SAMPLES, renderCount); }
    public static String frameSummary() { return summary(FRAME_SAMPLES, frameCount); }
    public static String gameRendererSummary() { return summary(GAME_RENDERER_SAMPLES, frameCount); }
    public static String windowSwapSummary() { return summary(WINDOW_SWAP_SAMPLES, frameCount); }
    public static String remainingFrameSummary() { return summary(REMAINING_FRAME_SAMPLES, frameCount); }
    public static String entityRenderSummary() { return summary(ENTITY_RENDER_SAMPLES, frameCount); }
    public static String blockEntityRenderSummary() { return summary(BLOCK_ENTITY_RENDER_SAMPLES, frameCount); }
    public static String particleRenderSummary() { return summary(PARTICLE_RENDER_SAMPLES, frameCount); }
    public static String hudRenderSummary() { return summary(HUD_RENDER_SAMPLES, frameCount); }
    public static String screenRenderSummary() { return summary(SCREEN_RENDER_SAMPLES, frameCount); }

    public static int lastEntityRenderCalls() { return lastEntityRenderCalls; }
    public static int lastBlockEntityRenderCalls() { return lastBlockEntityRenderCalls; }
    public static int lastParticleRenderPasses() { return lastParticleRenderPasses; }
    public static int lastHudRenderCalls() { return lastHudRenderCalls; }
    public static int lastScreenRenderCalls() { return lastScreenRenderCalls; }

    private static double toMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    private static void record(double[] target, long nanos, boolean tick) {
        double millis = toMillis(nanos);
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
        if (count == 0) return "collecting samples";
        double total = 0.0;
        for (int i = 0; i < count; i++) total += values[i];
        double p95 = percentile95(values, count);
        return String.format(java.util.Locale.ROOT, "avg %.2f ms / p95 %.2f ms (%d samples)",
            total / count, p95, count);
    }

    private static double percentile95(double[] values, int count) {
        if (count == 0) return -1.0;
        System.arraycopy(values, 0, SORT_BUFFER, 0, count);
        Arrays.sort(SORT_BUFFER, 0, count);
        int p95Index = Math.min(count - 1, (int) Math.ceil(count * 0.95) - 1);
        return SORT_BUFFER[Math.max(0, p95Index)];
    }
}
