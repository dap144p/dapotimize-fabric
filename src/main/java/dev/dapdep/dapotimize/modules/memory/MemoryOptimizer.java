package dev.dapdep.dapotimize.modules.memory;

public final class MemoryOptimizer {
    private static final long BYTES_PER_MIB = 1024L * 1024L;

    private MemoryOptimizer() {
    }

    public static long usedHeapMiB() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / BYTES_PER_MIB;
    }

    public static long maxHeapMiB() {
        return Runtime.getRuntime().maxMemory() / BYTES_PER_MIB;
    }

    public static String heapSummary() {
        long used = usedHeapMiB();
        long max = maxHeapMiB();
        double percent = max == 0 ? 0.0 : (used * 100.0) / max;
        return String.format(java.util.Locale.ROOT, "%d / %d MiB (%.1f%%)", used, max, percent);
    }
}
