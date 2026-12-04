# Dapotimize

Dapotimize is a client-side performance optimization mod for Minecraft Java Edition, built on Fabric.

The project focuses on improving frame-time stability, reducing avoidable CPU/GPU work, controlling memory overhead, and keeping normal gameplay and visual behavior intact.

## Project status

**Development baseline:** Minecraft 1.21.8  
**Runtime:** Fabric Loader  
**Java:** 21  
**Mod ID:** `dapotimize`

The initial commit establishes the Fabric project, subsystem registry, documentation, and automated build workflow. The optimization systems below are currently registered as development areas; their performance-changing implementations are not enabled yet. Each implementation will be added and validated independently to avoid regressions or unverified performance claims.

## Optimization systems

| Subsystem | Scope | Initial status |
| --- | --- | --- |
| Rendering Optimizer | World, chunk, entity, block, and UI rendering | Planned |
| World Optimizer | Chunk processing, visibility, lighting, and block updates | Planned |
| Entity Optimizer | Entity processing, AI, collision, and ticking | Planned |
| Memory Optimizer | Memory allocation, cache lifecycle, and garbage-collection pressure | Planned |
| Particle Optimizer | Particle and visual-effect processing | Planned |
| Tick Optimizer | Client-side game-tick work and scheduling | Planned |
| Loading Optimizer | Startup, resource loading, and chunk loading | Planned |
| Compatibility Layer | Safe integration with other Fabric mods | Planned |

## Compatibility policy

- Minecraft 1.21.8 is the initial supported game version.
- Additional Minecraft 1.21.x versions will be enabled only after their mappings, APIs, and runtime behavior are checked.
- Prefer public Fabric APIs where they provide the required hooks.
- Use mixins only when necessary, with narrow targets and explicit compatibility checks.
- Preserve normal gameplay and visual features unless an option explicitly says otherwise.
- Measure average FPS, 1% lows, frame-time variance, memory use, and CPU overhead before accepting an optimization.

## Build

Requirements:
- JDK 21
- Gradle 9.0.0

The mod is compiled for Java 21 so it can run on the Java version required by Minecraft 1.21.8.

Build locally:

```bash
gradle build
```

The remapped mod JAR is generated in `build/libs/` using this filename pattern:

```
dapotimize-fabric-[build-version]-[game-version].jar
```

Example:

```
dapotimize-fabric-0.1.0-alpha.1-1.21.8.jar
```

GitHub Actions runs the same Gradle build on pushes and pull requests and uploads the remapped mod JAR as a workflow artifact.

## Development

Subsystem implementations belong under:

```
src/main/java/dev/dapdep/dapotimize/modules/
```

Shared subsystem metadata and registration live under:

```
src/main/java/dev/dapdep/dapotimize/core/
```

Every change should include a changelog entry describing what was added, changed, or removed, along with its build and Minecraft version.
