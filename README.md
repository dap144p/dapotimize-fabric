# Dapotimize

Dapotimize is a client-side Minecraft performance mod for Fabric. The current supported target is Minecraft 1.21.8 with Java 21.

The project prioritizes stable frame pacing, lower client-side workload, and compatibility with normal gameplay. It does not skip authoritative game ticks, discard gameplay packets, or force garbage collection to create artificial performance gains.

## Alpha 0.1.0-alpha.4

### Optimization modules

| Module | Implemented behavior |
| --- | --- |
| Rendering Optimizer | Applies graphics mode, cloud mode, and entity-shadow settings from the active profile. |
| World Optimizer | Controls biome blending; chunk loading distance is configured by Loading Optimizer. |
| Entity Optimizer | Applies vanilla entity render-distance scaling. |
| Memory Optimizer | Reports JVM heap use and uses fixed-size timing buffers without allocating a new sort array for each status query. |
| Particle Optimizer | Applies vanilla particle settings and enforces a bounded client particle-spawn budget per tick. |
| Tick Optimizer | Applies the selected simulation-distance setting and records client tick duration. It does not skip entity or block ticks. |
| Loading Optimizer | Applies view distance and adaptively adjusts Low End view distance using recent client tick and world-render timing samples. |
| Compatibility Layer | Detects known rendering/performance mods and reports them; it does not patch or disable other mods. |

### Coverage of the 12 target areas

| Target area | Current Alpha coverage | Boundary |
| --- | --- | --- |
| 1. Rendering | Graphics, clouds, shadows, and entity-distance profile settings. | No replacement renderer or GPU backend. |
| 2. Chunk Rendering | Fixed profile view distance plus bounded adaptive view distance in Low End. | Vanilla chunk meshing and upload scheduling are retained. |
| 3. Chunk Culling | Uses Minecraft's existing frustum and section-visibility culling. | No custom occlusion algorithm is injected. |
| 4. Entity Rendering | Entity-distance scaling plus vanilla frustum checks. | Entity models and renderers remain compatible with vanilla/modded renderers. |
| 5. Entity Ticking | Simulation-distance setting is profile-controlled. | Actual AI, collision, and authoritative entity ticking remain server-controlled. |
| 6. Block Entity | Low End profile skips distant block-entity visuals beyond 40 blocks. | Block entities still exist, update, and synchronize normally; only their client rendering is distance-limited. |
| 7. Lighting Engine | Vanilla lighting propagation is preserved. | The lighting engine is not replaced or throttled because doing so can create stale light and visual inconsistencies. |
| 8. Particle Rendering | Particle mode plus a per-client-tick spawn budget. | Existing particles are not forcibly deleted. |
| 9. Memory Management | Fixed-size performance samples and observational heap reporting. | No forced GC, unsafe object pooling, or claim of lower total heap use. |
| 10. Game Logic | Client tick timing and profile-based simulation-distance setting. | Block updates, collision, and server game logic are not skipped or rewritten. |
| 11. UI Rendering | UI remains vanilla and is included in the overall client render workload. | No HUD elements or chat updates are suppressed. |
| 12. Networking | View/simulation settings can reduce requested world workload where the server honors them. | Packets are not dropped, delayed, or rewritten; server networking remains authoritative. |

The table distinguishes active Dapotimize behavior from the vanilla systems intentionally retained for correctness. It is not a claim that all 12 areas have custom replacement engines.

### Profiles

- **Balanced:** moderate reductions to render distance, biome blending, entity distance, particles, and cloud/shadow cost.
- **Low End:** lower view/simulation distance, minimal particles, reduced entity distance, clouds off, and a 40-block block-entity visual distance cap. Its view distance adapts between 4 and 6 chunks based on recent client tick and world-render p95 timings.
- **Visual:** higher visual settings with a larger particle budget.
- **Off:** restores the video-option snapshot captured before Dapotimize first applied a profile.

The Low End adaptive controller evaluates every 100 client ticks after at least 60 timing samples are available. It reduces view distance by one chunk when client tick p95 reaches 50 ms or world-render p95 reaches 35 ms. It restores one chunk only after three consecutive healthy evaluation windows (tick p95 at or below 30 ms and world-render p95 at or below 20 ms). It never goes below 4 or above the Low End profile's base 6 chunks. World-render timing is a render phase measurement, not total frame time or FPS.

The default profile is **Balanced**. Original supported video settings are stored in `config/dapotimize.json` and restored by the Off profile.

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

The status command reports client tick timings, world-render-phase timings, adaptive view-distance status, low-end block entities culled, JVM heap use, and detected compatibility mods. World-render timings are not whole-frame timings and must not be interpreted as FPS. The block-entity counter is cumulative for the current client session.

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
dapotimize-fabric-0.1.0-alpha.4-1.21.8.jar
```

GitHub Actions builds the mod on pushes to `main` and pull requests, then uploads the remapped JAR as a workflow artifact.

## Compatibility and limitations

- Supported baseline: Minecraft 1.21.8, Fabric Loader 0.20.1, Fabric API, and Java 21.
- Dapotimize is currently client-only. Server-authoritative AI, collision, block updates, lighting propagation, and networking are not modified by this client mod.
- The adaptive view-distance controller only runs with the Low End profile while in a world. It is bounded and uses client timing samples; it does not control server simulation distance beyond the ordinary profile option.
- The particle budget limits newly added client particles per client tick; it does not delete existing particles.
- Low End block-entity culling affects visuals only and does not remove block entities or their updates.
- Heap reporting is observational. Dapotimize does not force garbage collection or claim to reduce the configured JVM heap.
- The compatibility scan reports known mods. It is not a guarantee of compatibility with every mod combination.
- Additional Minecraft versions require separate dependency, mapping, and runtime validation.
- Performance gains must be measured on target hardware. No FPS increase is claimed without repeatable tests.

## Development structure

Subsystem code is organized under `src/main/java/dev/dapdep/dapotimize/modules/`. Mixins are under `mixin/client/`; shared configuration, profiles, and diagnostics live under `core/`.
