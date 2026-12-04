package dev.dapdep.dapotimize.core;

public enum OptimizationSubsystem {
    RENDERING("rendering", "Rendering Optimizer", "Graphics mode, clouds, shadows, entity rendering distance, and low-end block-entity culling."),
    WORLD("world", "World Optimizer", "Vanilla frustum and occlusion visibility pipeline with a bounded same-frame visibility-result cache for Low End."),
    ENTITY("entity", "Entity Optimizer", "Vanilla entity render-distance scaling; entity simulation remains server-authoritative."),
    MEMORY("memory", "Memory Optimizer", "Fixed-size performance samples and observational heap diagnostics; no forced garbage collection."),
    PARTICLE("particle", "Particle Optimizer", "Vanilla particle mode and a bounded per-client-tick particle spawn budget."),
    TICK("tick", "Tick Optimizer", "Simulation-distance profile and client tick-time diagnostics without skipping gameplay ticks."),
    LOADING("loading", "Loading Optimizer", "Profile view distance and bounded adaptive view-distance control for Low End."),
    COMPATIBILITY("compatibility", "Compatibility Layer", "Detection/reporting of rendering and culling mods; bypasses the visibility cache when a known renderer conflict is detected.");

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
