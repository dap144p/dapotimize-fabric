package dev.dapdep.dapotimize.core;

public enum OptimizationSubsystem {
    RENDERING(
        "rendering",
        "Rendering Optimizer",
        "World, chunk, entity, block, and UI rendering."
    ),
    WORLD(
        "world",
        "World Optimizer",
        "Chunk processing, visibility, lighting, and block updates."
    ),
    ENTITY(
        "entity",
        "Entity Optimizer",
        "Entity processing, AI, collision, and ticking."
    ),
    MEMORY(
        "memory",
        "Memory Optimizer",
        "Memory allocation, cache lifecycle, and garbage-collection pressure."
    ),
    PARTICLE(
        "particle",
        "Particle Optimizer",
        "Particle and visual-effect processing."
    ),
    TICK(
        "tick",
        "Tick Optimizer",
        "Client-side game-tick work and scheduling."
    ),
    LOADING(
        "loading",
        "Loading Optimizer",
        "Startup, resource loading, and chunk loading."
    ),
    COMPATIBILITY(
        "compatibility",
        "Compatibility Layer",
        "Safe integration with other Fabric mods."
    );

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
