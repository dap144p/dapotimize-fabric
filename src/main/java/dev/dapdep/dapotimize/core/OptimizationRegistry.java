package dev.dapdep.dapotimize.core;

import java.util.List;

public final class OptimizationRegistry {
    private static final List<OptimizationSubsystem> SUBSYSTEMS =
        List.of(OptimizationSubsystem.values());

    private OptimizationRegistry() {
    }

    public static List<OptimizationSubsystem> all() {
        return SUBSYSTEMS;
    }
}
