package dev.dapdep.dapotimize.core;

public enum OptimizationSubsystem {
    RENDERING("rendering", "Rendering Optimizer", "Configurable block-entity visual distance culling and per-component render diagnostics."),
    WORLD("world", "World Optimizer", "Minecraft's vanilla Frustum and chunk-section visibility pipeline remains authoritative; render phase timing is diagnostic."),
    ENTITY("entity", "Entity Optimizer", "Optional conservative opaque-block occlusion culling for non-player living entities, with a fixed-size cache and bounded per-tick raycast budget."),
    MEMORY("memory", "Memory Optimizer", "Fixed-size rolling performance samples and observational heap diagnostics; no forced garbage collection."),
    PARTICLE("particle", "Particle Optimizer", "Bounded per-client-tick particle spawn budget without changing the vanilla particle-mode option."),
    TICK("tick", "Tick Optimizer", "Client tick-time diagnostics; game ticks and simulation-distance settings are not modified."),
    LOADING("loading", "Loading Optimizer", "No automatic render-distance changes; chunk-loading optimizations remain under development."),
    COMPATIBILITY("compatibility", "Compatibility Layer", "Detection/reporting of known rendering and culling mods; bypasses entity occlusion checks when Entity Culling is installed.");

    private final String id;
    private final String displayName;
    private final String scope;

    OptimizationSubsystem(String id, String displayName, String scope) {
        this.id = id;
        this.displayName = displayName;
        this.scope = scope;
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public String scope() { return scope; }
}
