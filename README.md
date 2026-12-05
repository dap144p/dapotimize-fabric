# Dapotimize

Dapotimize is a client-side Minecraft performance mod for Fabric. The current supported target is Minecraft 1.21.8 with Java 21.

The project focuses on independent client optimizations, compatibility, and performance diagnostics. It does not apply device presets or overwrite player-selected Minecraft settings.

**Dapotimize does not change options.txt or Minecraft video/game options.** Render distance, simulation distance, graphics, clouds, shadows, biome blending, entity distance, and vanilla particle mode stay under the player's control. Low End and Stress Test presets should be maintained externally, for example as separate MJ Launcher options.txt files.

## Alpha 0.1.0-alpha.14

### Alpha.14 Dynamic Transforms UBO update

- Increased Minecraft 1.21.8 `DynamicUniforms` initial transform-buffer capacity from 2 to 256 entries, matching the highest capacity reached in the submitted runtime log.
- This avoids the observed sequence of repeated buffer growth during the same workload. Vanilla can still grow the buffer if a frame needs more than 256 entries.
- This reduces buffer-resize churn only; it does not reduce the number of entities, model draws, or GPU work.

### Alpha.13 render-stability update

- The same-frame Frustum cache now stores only positive (`visible`) Box-based results. Negative results always run through Minecraft's vanilla Frustum test.
- The cache now disables itself after two qualifying frames with at least 128 checks per frame and less than a 5% hit rate, reducing overhead when a workload has little cache reuse.
- Diagnostics and documentation now describe this accurately as a bounding-box visibility cache; it does not replace chunk-section culling or the vanilla renderer.

### Alpha.12 hotfix

- Fixed the Frustum coverage mixin callback descriptor to match the non-void `coverBoxAroundSetPosition` return type. This resolves the startup/render-thread mixin application crash reported with Alpha.11.

### Active optimization modules

| Module | Current behavior |
| --- | --- |
| Rendering Optimizer | Configurable block-entity visual culling (enabled by default, 40-block default distance) and a 256-entry initial Dynamic Transforms UBO capacity. Block entities continue to exist, update, and synchronize normally. |
| World Optimizer | Uses a bounded same-frame cache only for repeated positive Box-based vanilla frustum results, plus exact-input reuse for repeated sky-color queries in the same render frame. |
| Entity Optimizer | Optional, conservative occlusion culling for non-player living entities fully hidden behind opaque full-cube blocks. It is off by default and uses a bounded per-tick query budget. |
| Memory Optimizer | Uses fixed-size timing buffers and primitive-coordinate visibility-cache entries; reports JVM heap use without forced garbage collection. |
| Particle Optimizer | Enforces a bounded client particle-spawn budget per tick without changing the vanilla particle-mode option. |
| Compatibility Layer | Detects known rendering/performance mods and bypasses the frustum cache when a known renderer/culling conflict is present. |

Tick and Loading modules remain reserved for future internal optimizations. Entity culling only skips rendering for selected non-player living entities; it does not change entity ticking, AI, movement, collision, or server behavior. Dapotimize does not modify entity-distance scaling, simulation distance, render distance, or game tick behavior.

### Coverage of the 12 target areas

| Target area | Current Alpha coverage | Boundary |
| --- | --- | --- |
| 1. Rendering | Distant block-entity visual culling, positive-only Box frustum-result reuse, and exact-input sky-color result reuse within a render frame. | No replacement renderer or GPU backend. |
| 2. Chunk Rendering | Player-selected render distance and vanilla chunk meshing/upload scheduling are retained. | Dapotimize does not change chunk-distance options. |
| 3. Chunk Culling | Chunk-section culling remains vanilla; the optional cache applies only to repeated positive Box-based frustum checks. | No custom section-occlusion graph, chunk visibility rewrite, or chunk-section culling mixin. |
| 4. Entity Rendering | Optional conservative occlusion culling for non-player living entities completely hidden behind opaque full cubes. | No entity distance scaling, tick suppression, or player culling. |
| 5. Entity Ticking | No custom entity-tick changes. | AI, collision, and authoritative entity ticking remain vanilla/server controlled. |
| 6. Block Entity | Client visuals beyond the configured distance (40 blocks by default) are culled when the option is enabled. | Block entities still exist, update, and synchronize normally. |
| 7. Lighting Engine | Vanilla lighting propagation is preserved. | The lighting engine is not replaced or throttled. |
| 8. Particle Rendering | New client particle spawns are limited by a configurable per-tick budget. | Existing particles are not forcibly deleted, and the vanilla particle-mode option is untouched. |
| 9. Memory Management | Fixed-size performance samples, primitive-coordinate cache entries that do not retain Box objects, and observational heap reporting. | No forced GC, unsafe object pooling, or claim of lower total heap use. |
| 10. Game Logic | Client tick timing diagnostics only. | Block updates, collision, simulation distance, and server game logic are not skipped or rewritten. |
| 11. UI Rendering | UI remains vanilla and is included in the overall client render workload. | No HUD elements or chat updates are suppressed. |
| 12. Networking | No custom packet behavior. | Packets are not dropped, delayed, or rewritten; server networking remains authoritative. |

### Dynamic Transforms UBO preallocation

Minecraft 1.21.8 initializes the Dynamic Transforms UBO with a capacity of two entries. On the submitted MJ Launcher log, the buffer grew repeatedly through 4, 8, 16, 32, 64, 128, and 256 while entering a busy server area. Alpha.14 changes only the initial capacity to 256 through a constructor constant modifier. This aims to avoid those repeated allocations for workloads up to that observed capacity. The vanilla storage can still grow if a frame needs more than 256 entries. The change does not cap, skip, or replace entity rendering and does not guarantee a higher sustained FPS.

### Bounding-box Frustum cache

The optional cache applies to `Frustum.isVisible(Box)` calls used by bounding-box visibility checks. It is not a chunk-section culling implementation: Minecraft's section-occlusion graph and chunk-section intersection checks remain untouched. Keys use the exact six Box coordinates, are scoped to one render frame and one Frustum instance, and are stored as primitive values in a fixed 1024-entry table with at most eight probes.

For rendering safety, the cache stores only `visible` results. A negative result is never reused and always falls through to Minecraft's vanilla frustum calculation. The cache is render-thread-only, invalidated when the active Frustum changes, and bypassed when Sodium, Iris, ImmediatelyFast, EntityCulling, MoreCulling, Canvas, VulkanMod, or OptiFabric is detected. It automatically disables after two consecutive frames with at least 128 checks per frame and less than a 5% hit rate. This cache is deliberately conservative; it does not guarantee a measurable FPS gain.

### Sky-color micro-cache

Dapotimize can reuse a previously computed ClientWorld.getSkyColor result when the same world, exact camera coordinates, and exact tick-progress value are queried again in the same world-render frame. It uses one fixed cache entry, performs no per-query key allocation, and clears the entry at the frame boundary. The cache is bypassed when Polytone is detected.

This does not replace Minecraft's biome color sampling, change the sky color, or keep a result across frames. It only saves work when the exact same query is repeated. The status command reports its hit rate; a low or zero hit rate means this optimization is not helping that workload.

### Dapotimize configuration

The config file is `config/dapotimize.json`. When Mod Menu is installed, open Mods → Dapotimize → Configure to adjust the active optimizations. Mod Menu is an optional integration; it is not a required runtime dependency.

The screen currently exposes:
- `blockEntityCullingEnabled`: enable or disable distant block-entity visual culling (default enabled).
- `blockEntityRenderDistance`: visual render cutoff in blocks (default 40; configurable from 16 to 128).
- `entityOcclusionCullingEnabled`: enable or disable conservative living-entity occlusion culling (default off; it never suppresses player entities or entity ticking).
- `entityOcclusionMaxDistance`: maximum occlusion-check distance (default 48 blocks; configurable from 16 to 64).
- `entityOcclusionChecksPerTick`: maximum new entity visibility checks per client tick (default 2; configurable from 1 to 8). Each check samples seven points and only hides the entity when every ray hits an opaque full-cube block.
- `frustumCacheEnabled`: enable or disable the bounded same-frame positive-only Box visibility cache (default enabled; negative results always use vanilla checks and known renderer conflicts still bypass it).
- `skyColorCacheEnabled`: enable or disable exact-input sky-color reuse within the current frame (default enabled; Polytone still bypasses it).
- `particleBudgetEnabled`: enable or disable Dapotimize's per-tick particle limiter (default enabled).
- `particleBudgetPerTick`: maximum number of new client particles per client tick (default 450, configurable from 100 to 5000). A value of 0 blocks new particles while the limiter is enabled.

Settings are saved immediately. Disabling Dapotimize's particle limiter allows vanilla particle spawning and does not change Minecraft's `options.txt` particle-mode setting.

Older profile keys and saved video-option snapshots are discarded on the next config load/save. If a legacy profile was present, the profile-derived particle budget is reset to the default value.

## In-game commands

    /dapotimize
    /dapotimize status
    /dapotimize reload

The status command reports client tick timings, world-render-phase timings, bounding-box visibility-cache state and hit rate, entity-occlusion checks and render calls skipped, distant block-entity visuals culled, particle budget, JVM heap use, and detected compatibility mods. World-render timings are not whole-frame timings and must not be interpreted as FPS.

## Build

Requirements:
- JDK 21
- Gradle 9.0.0

    gradle build

The remapped mod JAR uses this filename pattern:

    dapotimize-fabric-[build-version]-[game-version].jar

Example:

    dapotimize-fabric-0.1.0-alpha.14-1.21.8.jar

GitHub Actions builds the mod on pushes to main and pull requests, then uploads the remapped JAR as a workflow artifact.

## Compatibility and limitations

- Supported baseline: Minecraft 1.21.8, Fabric Loader 0.20.1, Fabric API, and Java 21.
- Dapotimize is client-only. Server-authoritative AI, collision, block updates, lighting propagation, and networking are not modified.
- Dapotimize leaves Minecraft settings and options.txt untouched.
- Mod Menu configuration is optional; without Mod Menu, Dapotimize uses the saved JSON config and default values.
- The Frustum cache is deliberately narrow: exact Box coordinate equality, same Frustum, same frame, render thread only, and positive results only. It does not replace Minecraft's section visibility graph, chunk-section intersection checks, or vanilla frustum calculation.
- The cache is bypassed for the listed renderer/culling mods. Unknown renderer replacements may need separate compatibility validation.
- Block-entity culling affects visuals only and does not remove block entities or their updates.
- Entity occlusion culling is opt-in and only targets non-player living entities between 6 blocks and the configured maximum distance. It uses seven sample rays and hides an entity only when all seven hit opaque full-cube blocks; uncertain cases fail open and render normally.
- Entity occlusion checks are capped per client tick, cached in a fixed 512-slot table, and invalidated on world changes or meaningful camera/entity movement. The cache expires after 10 ticks.
- Entity occlusion culling automatically bypasses when the Entity Culling mod is installed to avoid duplicate occlusion work. It does not cull players or suppress entity logic.
- The particle budget limits newly added client particles per client tick; it does not delete existing particles or change the selected particle mode.
- Heap reporting is observational. Dapotimize does not force garbage collection or claim to reduce the configured JVM heap.
- The compatibility scan reports known mods. It is not a guarantee of compatibility with every mod combination.
- Additional Minecraft versions require separate dependency, mapping, and runtime validation.
- Performance gains must be measured on target hardware. No FPS increase is claimed without repeatable tests.

## Development structure

Subsystem code is organized under src/main/java/dev/dapdep/dapotimize/modules/. Mixins are under mixin/client/; configuration and diagnostics live under core/.
