# Dapotimize

Dapotimize is a client-side Minecraft performance utility mod for Fabric. Its first target is Minecraft 1.21.8.

The Alpha branch focuses on configurable vanilla performance profiles, a bounded particle spawn budget, and lightweight diagnostics. It deliberately avoids replacing Minecraft's world simulation or forcing garbage collection.

## Alpha 0.1.0-alpha.2

### Implemented

| Subsystem | Alpha functionality |
| --- | --- |
| Rendering Optimizer | Applies graphics mode, cloud mode, and entity-shadow profile settings. |
| World Optimizer | Controls biome-blend radius. |
| Entity Optimizer | Controls vanilla entity-distance scaling. |
| Memory Optimizer | Reports JVM heap use without calling `System.gc()`. |
| Particle Optimizer | Applies vanilla particle mode and enforces a per-client-tick particle spawn budget. |
| Tick Optimizer | Controls simulation distance and records client tick duration. |
| Loading Optimizer | Controls view distance and records startup/world-transition diagnostics. |
| Compatibility Layer | Detects common Fabric performance and rendering mods for compatibility reporting. |

### Profiles

- **Balanced:** moderate reductions to render distance, biome blending, entity distance, particles, and cloud/shadow cost.
- **Low End:** lower view/simulation distance, minimal particles, reduced entity distance, and clouds off.
- **Visual:** restores higher visual settings while retaining a generous particle budget.
- **Off:** restores the video-option snapshot captured before Dapotimize first applied a profile.

The default profile is **Balanced**. The original video settings are saved in `config/dapotimize.json` so they can be restored with the Off profile.

## In-game commands

```
/dapotimize
/dapotimize status
/dapotimize profile balanced
/dapotimize profile low_end
/dapotimize profile visual
/dapotimize profile off
/dapotimize reload
```

The status command reports client tick timings, world-render-phase timings, JVM heap use, and detected compatibility mods. World-render timings are not whole-frame timings and must not be interpreted as FPS.

## Build

Requirements:
- JDK 21
- Gradle 9.0.0

```bash
gradle build
```

The remapped mod JAR uses this filename pattern:

```
dapotimize-fabric-[build-version]-[game-version].jar
```

Example:

```
dapotimize-fabric-0.1.0-alpha.2-1.21.8.jar
```

GitHub Actions builds the mod on pushes and pull requests and uploads the JAR as a workflow artifact.

## Compatibility and limitations

- The current supported baseline is Minecraft 1.21.8, Fabric Loader, and Java 21.
- Profiles modify ordinary Minecraft video options. They do not rewrite entity AI, collision, lighting propagation, block updates, or server tick logic.
- The particle budget limits newly added client particles per client tick; it does not delete existing particles.
- Heap reporting is observational only. Dapotimize does not force garbage collection or attempt to manage the JVM heap.
- The compatibility scan reports known mods. It is not a guarantee of compatibility with every mod combination.
- Additional 1.21.x game versions require separate dependency, mapping, and runtime validation.
- Performance gains must be measured on target hardware. No FPS increase is claimed without repeatable testing.

## Development structure

Subsystem code is organized under `src/main/java/dev/dapdep/dapotimize/modules/`. Shared configuration, profiles, and diagnostics live under `core/`.
