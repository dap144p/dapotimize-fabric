package dev.dapdep.dapotimize.core;

public enum OptimizationSubsystem {
    RENDERING("rendering", "Rendering Optimizer", "Configurable visual distance culling for block entities; vanilla graphics and entity-distance options are untouched."),
    WORLD("world", "World Optimizer", "Conservative same-frame cache for repeated positive Box-based vanilla Frustum results, plus exact-input sky-color reuse; negative visibility results always use vanilla checks."),
    ENTITY("entity", "Entity Optimizer", "Conservative opaque-block occlusion culling for non-player living entities, using fixed-size caching and a bounded per-tick raycast budget."),
    MEMORY("memory", "Memory Optimizer", "Fixed-size performance samples, primitive-coordinate visibility-cache storage, and observational heap diagnostics; no forced garbage collection."),
    PARTICLE("particle", "Particle Optimizer", "Bounded per-client-tick particle spawn budget without changing the vanilla particle-mode option."),
    TICK("tick", "Tick Optimizer", "Client tick-time diagnostics; game ticks and simulation-distance settings are not modified."),
    LOADING("loading", "Loading Optimizer", "No automatic render-distance changes; chunk-loading optimizations remain under development."),
    COMPATIBILITY("compatibility", "Compatibility Layer", "Detection/reporting of known rendering and culling mods; bypasses optimization paths when known conflicts are present.");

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
