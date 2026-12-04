package dev.dapdep.dapotimize.core;

public enum OptimizationSubsystem {
    RENDERING("rendering", "Rendering Optimizer", "Graphics mode, clouds, shadows, and render-related settings."),
    WORLD("world", "World Optimizer", "Biome blending and world view-distance settings."),
    ENTITY("entity", "Entity Optimizer", "Vanilla entity render-distance scaling."),
    MEMORY("memory", "Memory Optimizer", "Low-overhead heap usage diagnostics; no forced garbage collection."),
    PARTICLE("particle", "Particle Optimizer", "Vanilla particle mode and a per-tick particle spawn budget."),
    TICK("tick", "Tick Optimizer", "Simulation-distance profile and client tick-time diagnostics."),
    LOADING("loading", "Loading Optimizer", "View-distance profile and startup/world transition diagnostics."),
    COMPATIBILITY("compatibility", "Compatibility Layer", "Detection of common rendering and optimization mods.");

    private final String id;
    private final String displayName;
    private final String scope;

    OptimizationSubsystem(String id, String displayName, String scope) {
        this.id = id;
        this.displayName = displayName;
        this.scope = scope;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String scope() {
        return scope;
    }
}
