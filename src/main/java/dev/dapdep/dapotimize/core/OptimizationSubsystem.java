package dev.dapdep.dapotimize.core;

public enum OptimizationSubsystem {
    RENDERING("rendering", "Rendering Optimizer", "Distance culling for block-entity visuals; vanilla graphics and entity-distance options are left untouched."),
    WORLD("world", "World Optimizer", "Bounded same-frame cache for exact-equal vanilla Frustum visibility checks, subject to renderer compatibility."),
    ENTITY("entity", "Entity Optimizer", "Reserved for non-invasive entity-processing optimizations; entity-distance settings are not modified."),
    MEMORY("memory", "Memory Optimizer", "Fixed-size performance samples and observational heap diagnostics; no forced garbage collection."),
    PARTICLE("particle", "Particle Optimizer", "Bounded per-client-tick particle spawn budget without changing the vanilla particle-mode option."),
    TICK("tick", "Tick Optimizer", "Client tick-time diagnostics; game ticks and simulation-distance settings are not modified."),
    LOADING("loading", "Loading Optimizer", "No automatic render-distance changes; chunk-loading optimizations remain under development."),
    COMPATIBILITY("compatibility", "Compatibility Layer", "Detection/reporting of known rendering and culling mods; bypasses the visibility cache when a known renderer conflict is detected.");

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
