package dev.dapdep.dapotimize.core;

public enum OptimizationSubsystem {
    RENDERING("rendering", "Rendering Optimizer", "Graphics mode, clouds, shadows, entity rendering distance, and low-end block-entity culling."),
    WORLD("world", "World Optimizer", "Biome blending and vanilla chunk visibility/view-distance controls."),
    ENTITY("entity", "Entity Optimizer", "Vanilla entity render-distance scaling; entity simulation remains server-authoritative."),
    MEMORY("memory", "Memory Optimizer", "Fixed-size performance samples and observational heap diagnostics; no forced garbage collection."),
    PARTICLE("particle", "Particle Optimizer", "Vanilla particle mode and a bounded per-client-tick particle spawn budget."),
    TICK("tick", "Tick Optimizer", "Simulation-distance profile and client tick-time diagnostics without skipping gameplay ticks."),
    LOADING("loading", "Loading Optimizer", "Profile view distance and bounded adaptive view-distance control for Low End."),
    COMPATIBILITY("compatibility", "Compatibility Layer", "Detection/reporting of common rendering and optimization mods; no invasive compatibility patches.");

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
