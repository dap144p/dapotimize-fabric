# Dapotimize

Dapotimize is a client-side Minecraft performance mod for Fabric. The current supported target is Minecraft 1.21.8 with Java 21.

The project focuses on independent client optimizations, compatibility, and performance diagnostics. It does not apply device presets or overwrite player-selected Minecraft settings.

**Dapotimize does not change options.txt or Minecraft video/game options.** Render distance, simulation distance, graphics, clouds, shadows, biome blending, entity distance, and vanilla particle mode stay under the player's control. Low End and Stress Test presets should be maintained externally, for example as separate MJ Launcher options.txt files.

## Alpha 0.1.0-alpha.9

### Active optimization modules

| Module | Current behavior |
| --- | --- |
| Rendering Optimizer | Configurable block-entity visual culling (enabled by default, 40-block default distance). Block entities continue to exist, update, and synchronize normally. |
| World Optimizer | Uses a bounded same-frame cache for repeated vanilla frustum checks with exactly equal bounding-box coordinates, plus exact-input reuse for repeated sky-color queries in the same render frame. |
| Memory Optimizer | Reports JVM heap use and uses fixed-size timing buffers without allocating a new sort array for each status query. |
| Particle Optimizer | Enforces a bounded client particle-spawn budget per tick without changing the vanilla particle-mode option. |
| Compatibility Layer | Detects known rendering/performance mods and bypasses the frustum cache when a known renderer/culling conflict is present. |

Entity, Tick, and Loading modules remain reserved for future internal optimizations. Dapotimize does not currently modify entity-distance scaling, simulation distance, render distance, or game tick behavior.

### Coverage of the 12 target areas

| Target area | Current Alpha coverage | Boundary |
| --- | --- | --- |
| 1. Rendering | Distant block-entity visual culling, cached vanilla frustum checks, and exact-input sky-color result reuse within a render frame. | No replacement renderer or GPU backend. |
| 2. Chunk Rendering | Player-selected render distance and vanilla chunk meshing/upload scheduling are retained. | Dapotimize does not change chunk-distance options. |
| 3. Chunk Culling | Bounded same-frame cache for repeated vanilla frustum checks. | Vanilla section-occlusion graph and Frustum.isVisible remain authoritative on cache misses and bypass paths. |
| 4. Entity Rendering | Vanilla entity render distance and entity renderers are retained. | No entity-distance scaling is imposed. |
| 5. Entity Ticking | No custom entity-tick changes. | AI, collision, and authoritative entity ticking remain vanilla/server controlled. |
| 6. Block Entity | Client visuals beyond the configured distance (40 blocks by default) are culled when the option is enabled. | Block entities still exist, update, and synchronize normally. |
| 7. Lighting Engine | Vanilla lighting propagation is preserved. | The lighting engine is not replaced or throttled. |
| 8. Particle Rendering | New client particle spawns are limited by a configurable per-tick budget. | Existing particles are not forcibly deleted, and the vanilla particle-mode option is untouched. |
| 9. Memory Management | Fixed-size performance samples and observational heap reporting. | No forced GC, unsafe object pooling, or claim of lower total heap use. |
| 10. Game Logic | Client tick timing diagnostics only. | Block updates, collision, simulation distance, and server game logic are not skipped or rewritten. |
| 11. UI Rendering | UI remains vanilla and is included in the overall client render workload. | No HUD elements or chat updates are suppressed. |
| 12. Networking | No custom packet behavior. | Packets are not dropped, delayed, or rewritten; server networking remains authoritative. |

### Chunk visibility cache

The visibility cache keys bounding boxes by their exact six coordinates, so distinct Box instances with identical bounds can reuse a result. It is frame-scoped, limited to a fixed 1024-entry table with at most eight probes per lookup/insert, and invalidated when the Frustum changes position, coverage offset, or projection matrices. It runs only on the render thread and activates automatically when no known incompatible renderer/culling mod is detected. It automatically disables after five consecutive frames with at least 256 checks per frame and less than a 1% cache-hit rate.

The cache is bypassed when Sodium, Iris, ImmediatelyFast, EntityCulling, MoreCulling, Canvas, VulkanMod, or OptiFabric is detected. The ordinary Minecraft frustum test remains authoritative on cache misses and whenever the cache is bypassed. This optimization only avoids repeated checks of exactly equal Box bounds; it does not change section visibility, occlusion data, or guarantee a measurable FPS gain.

### Sky-color micro-cache

Dapotimize can reuse a previously computed ClientWorld.getSkyColor result when the same world, exact camera coordinates, and exact tick-progress value are queried again in the same world-render frame. It uses one fixed cache entry, performs no per-query key allocation, and clears the entry at the frame boundary. The cache is bypassed when Polytone is detected.

This does not replace Minecraft's biome color sampling, change the sky color, or keep a result across frames. It only saves work when the exact same query is repeated. The status command reports its hit rate; a low or zero hit rate means this optimization is not helping that workload.

### Dapotimize configuration

The config file is `config/dapotimize.json`. When Mod Menu is installed, open Mods → Dapotimize → Configure to adjust the active optimizations. Mod Menu is an optional integration; it is not a required runtime dependency.

The screen currently exposes:
- `blockEntityCullingEnabled`: enable or disable distant block-entity visual culling (default enabled).
- `blockEntityRenderDistance`: visual render cutoff in blocks (default 40; configurable from 16 to 128).
- `frustumCacheEnabled`: enable or disable the bounded same-frame vanilla frustum visibility cache (default enabled; known renderer conflicts still bypass it).
- `skyColorCacheEnabled`: enable or disable exact-input sky-color reuse within the current frame (default enabled; Polytone still bypasses it).
- `particleBudgetEnabled`: enable or disable Dapotimize's per-tick particle limiter (default enabled).
- `particleBudgetPerTick`: maximum number of new client particles per client tick (default 450, configurable from 100 to 5000). A value of 0 blocks new particles while the limiter is enabled.

Settings are saved immediately. Disabling Dapotimize's particle limiter allows vanilla particle spawning and does not change Minecraft's `options.txt` particle-mode setting.

Older profile keys and saved video-option snapshots are discarded on the next config load/save. If a legacy profile was present, the profile-derived particle budget is reset to the default value.

## In-game commands

    /dapotimize
    /dapotimize status
    /dapotimize reload

The status command reports client tick timings, world-render-phase timings, chunk visibility-cache state and hit rate, distant block-entity visuals culled, particle budget, JVM heap use, and detected compatibility mods. World-render timings are not whole-frame timings and must not be interpreted as FPS.

## Build

Requirements:
- JDK 21
- Gradle 9.0.0

    gradle build

The remapped mod JAR uses this filename pattern:

    dapotimize-fabric-[build-version]-[game-version].jar

Example:

    dapotimize-fabric-0.1.0-alpha.9-1.21.8.jar

GitHub Actions builds the mod on pushes to main and pull requests, then uploads the remapped JAR as a workflow artifact.

## Compatibility and limitations

- Supported baseline: Minecraft 1.21.8, Fabric Loader 0.20.1, Fabric API, and Java 21.
- Dapotimize is client-only. Server-authoritative AI, collision, block updates, lighting propagation, and networking are not modified.
- Dapotimize leaves Minecraft settings and options.txt untouched.
- Mod Menu configuration is optional; without Mod Menu, Dapotimize uses the saved JSON config and default values.
- The frustum cache is deliberately narrow: exact Box coordinate equality, same Frustum, same frame, render thread only. It does not replace Minecraft's section visibility graph or frustum calculation.
- The cache is bypassed for the listed renderer/culling mods. Unknown renderer replacements may need separate compatibility validation.
- Block-entity culling affects visuals only and does not remove block entities or their updates.
- The particle budget limits newly added client particles per client tick; it does not delete existing particles or change the selected particle mode.
- Heap reporting is observational. Dapotimize does not force garbage collection or claim to reduce the configured JVM heap.
- The compatibility scan reports known mods. It is not a guarantee of compatibility with every mod combination.
- Additional Minecraft versions require separate dependency, mapping, and runtime validation.
- Performance gains must be measured on target hardware. No FPS increase is claimed without repeatable tests.

## Development structure

Subsystem code is organized under src/main/java/dev/dapdep/dapotimize/modules/. Mixins are under mixin/client/; configuration and diagnostics live under core/.
