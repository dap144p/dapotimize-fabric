# Dapotimize

Dapotimize is a client-side Minecraft performance mod for Fabric. The current supported target is Minecraft 1.21.8 with Java 21.

The project prioritizes stable frame pacing, lower client-side workload, and compatibility with normal gameplay. It does not skip authoritative game ticks, discard gameplay packets, or force garbage collection to create artificial performance gains.

## Alpha 0.1.0-alpha.7

### Optimization modules

| Module | Implemented behavior |
| --- | --- |
| Rendering Optimizer | Applies graphics mode, cloud mode, and entity-shadow settings from the active profile. |
| World Optimizer | Controls biome blending and adds a bounded cache for repeated vanilla frustum checks in the Low End and Device Stress Test profiles. |
| Entity Optimizer | Applies vanilla entity render-distance scaling. |
| Memory Optimizer | Reports JVM heap use and uses fixed-size timing buffers without allocating a new sort array for each status query. |
| Particle Optimizer | Applies vanilla particle settings and enforces a bounded client particle-spawn budget per tick. |
| Tick Optimizer | Applies the selected simulation-distance setting and records client tick duration. It does not skip entity or block ticks. |
| Loading Optimizer | Applies view distance and adaptively adjusts Low End view distance using recent client tick and world-render timing samples. |
| Compatibility Layer | Detects known rendering/performance mods and bypasses the frustum cache when a known renderer/culling conflict is present. |

### Coverage of the 12 target areas

| Target area | Current Alpha coverage | Boundary |
| --- | --- | --- |
| 1. Rendering | Graphics, clouds, shadows, and entity-distance profile settings. | No replacement renderer or GPU backend. |
| 2. Chunk Rendering | Fixed profile view distance plus bounded adaptive view distance in Low End. | Vanilla chunk meshing and upload scheduling are retained. |
| 3. Chunk Culling | Vanilla frustum and section-occlusion visibility are retained. Low End and Device Stress Test can reuse a result when an immutable bounding box with identical coordinates is checked again with the same Frustum in the same frame. | No custom occlusion graph or altered visibility result. The cache bypasses known renderer/culling mods and self-disables when reuse is too low. |
| 4. Entity Rendering | Entity-distance scaling plus vanilla frustum checks. | Entity models and renderers remain compatible with vanilla/modded renderers. |
| 5. Entity Ticking | Simulation-distance setting is profile-controlled. | Actual AI, collision, and authoritative entity ticking remain server-controlled. |
| 6. Block Entity | Low End profile skips distant block-entity visuals beyond 40 blocks. | Block entities still exist, update, and synchronize normally; only their client rendering is distance-limited. |
| 7. Lighting Engine | Vanilla lighting propagation is preserved. | The lighting engine is not replaced or throttled because doing so can create stale light and visual inconsistencies. |
| 8. Particle Rendering | Particle mode plus a per-client-tick spawn budget. | Existing particles are not forcibly deleted. |
| 9. Memory Management | Fixed-size performance samples and observational heap reporting. | No forced GC, unsafe object pooling, or claim of lower total heap use. |
| 10. Game Logic | Client tick timing and profile-based simulation-distance setting. | Block updates, collision, and server game logic are not skipped or rewritten. |
| 11. UI Rendering | UI remains vanilla and is included in the overall client render workload. | No HUD elements or chat updates are suppressed. |
| 12. Networking | View/simulation settings can reduce requested world workload where the server honors them. | Packets are not dropped, delayed, or rewritten; server networking remains authoritative. |

The visibility cache keys immutable Box values by their exact coordinates, so distinct Box instances with identical bounds can reuse a result. It is frame-scoped, limited to a fixed 1024-entry table with at most eight probes per lookup/insert, and invalidated when the Frustum changes position, coverage offset, or projection matrices. It runs only on the render thread with the Low End or Device Stress Test profile. It automatically disables after five consecutive frames with at least 256 checks per frame and less than a 1% cache-hit rate.

The cache is bypassed when Sodium, Iris, ImmediatelyFast, EntityCulling, MoreCulling, Canvas, VulkanMod, or OptiFabric is detected. The ordinary Minecraft frustum test remains authoritative on cache misses and whenever the cache is bypassed. This optimization only avoids repeated checks of exactly equal Box bounds; it does not change section visibility, occlusion data, or guarantee a measurable FPS gain.

### Profiles

- **Balanced:** moderate reductions to render distance, biome blending, entity distance, particles, and cloud/shadow cost.
- **Low End:** lower view/simulation distance, minimal particles, reduced entity distance, clouds off, a 40-block block-entity visual distance cap, adaptive view distance, and the optional visibility-result cache.
- **Visual:** higher visual settings with a larger particle budget.
- **Device Stress Test (Redmi 9C / MJ Launcher):** optimization-only mode. It preserves the current `options.txt` and every in-game video option exactly as configured, including custom/LOD/high render settings, simulation distance, entity distance, biome blending, graphics, clouds, particles, and shadows. It enables the bounded vanilla Frustum visibility cache when no known renderer/culling conflict is present and raises Dapotimize's internal particle-spawn ceiling to 5,000 per client tick. Set your own device stress settings in Minecraft first, then enable this profile; Dapotimize does not replace them with a preset.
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
/dapotimize profile stress_test
/dapotimize profile off
/dapotimize reload
```

The status command reports client tick timings, world-render-phase timings, adaptive view-distance status, chunk visibility-cache state and hit rate, low-end block entities culled, JVM heap use, and detected compatibility mods. World-render timings are not whole-frame timings and must not be interpreted as FPS. The block-entity counter is cumulative for the current client session.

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
dapotimize-fabric-0.1.0-alpha.7-1.21.8.jar
```

GitHub Actions builds the mod on pushes to `main` and pull requests, then uploads the remapped JAR as a workflow artifact.

## Compatibility and limitations

- Supported baseline: Minecraft 1.21.8, Fabric Loader 0.20.1, Fabric API, and Java 21.
- Dapotimize is currently client-only. Server-authoritative AI, collision, block updates, lighting propagation, and networking are not modified by this client mod.
- The frustum cache is deliberately narrow: exact Box coordinate equality, same Frustum, same frame, Low End or Device Stress Test profile, render thread only. It does not replace Minecraft's section visibility graph or frustum calculation.
- The cache is bypassed for the listed renderer/culling mods. Unknown renderer replacements may need separate compatibility validation.
- The adaptive view-distance controller only runs with the Low End profile while in a world. It is bounded and uses client timing samples; it does not control server simulation distance beyond the ordinary profile option.
- The particle budget limits newly added client particles per client tick; it does not delete existing particles.
- Low End block-entity culling affects visuals only and does not remove block entities or their updates.
- Heap reporting is observational. Dapotimize does not force garbage collection or claim to reduce the configured JVM heap.
- The compatibility scan reports known mods. It is not a guarantee of compatibility with every mod combination.
- Additional Minecraft versions require separate dependency, mapping, and runtime validation.
- Performance gains must be measured on target hardware. No FPS increase is claimed without repeatable tests.

## Development structure

Subsystem code is organized under `src/main/java/dev/dapdep/dapotimize/modules/`. Mixins are under `mixin/client/`; shared configuration, profiles, and diagnostics live under `core/`.
