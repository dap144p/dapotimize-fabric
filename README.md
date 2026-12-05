# Dapotimize

Dapotimize is a client-side Minecraft performance mod for Fabric. The current supported target is Minecraft 1.21.8 with Java 21.

The project focuses on independent client optimizations, compatibility, and performance diagnostics. It does not apply device presets or overwrite player-selected Minecraft settings.

**Dapotimize does not change options.txt or Minecraft video/game options.** Render distance, simulation distance, graphics, clouds, shadows, biome blending, entity distance, and vanilla particle mode stay under the player's control. Low End and Stress Test presets should be maintained externally, for example as separate MJ Launcher options.txt files.

## Alpha 0.1.0-alpha.17

### Split frame diagnostics

- Removed the same-frame Frustum visibility cache and sky-color micro-cache after Alpha.15 MJ/LTW measurements reported zero cache hits for both paths.
- Removed their mixins and configuration toggles. Existing Alpha.15 config files remain readable; obsolete cache keys are ignored and omitted on the next save.
- Added rolling 120-frame CPU-side timing samples for the main Minecraft client render loop, GameRenderer, Window.swapBuffers, world-render phase, entity renderer, block-entity renderer, particle renderer, in-game HUD, and active screen.
- Added a remaining-frame-work estimate after subtracting GameRenderer and Window.swapBuffers from the main render-loop duration.
- Added last-frame renderer invocation counts and current-tick accepted/rejected particle-spawn counters.
- Per-component timers are nested inside the wider render loop. Do not add their timings together; they are not GPU timer-query measurements or direct FPS readings.
- Vanilla/Indigo rendering, chunk-section visibility, gameplay logic, and player-selected Minecraft settings remain unchanged.

## Alpha 0.1.0-alpha.15

### Alpha.15 rollback

- Removed the Alpha.14 Dynamic Transforms UBO preallocation experiment. Minecraft now uses its vanilla initial capacity and manages further growth itself.
- The latest test log showed that 256 entries were still insufficient in OneBlock and the buffer grew to 512. The larger initial allocation did not remove the rendering workload and is no longer forced.

### Alpha.13 render-stability update

- The same-frame Frustum cache now stores only positive (`visible`) Box-based results. Negative results always run through Minecraft's vanilla Frustum test.
- The cache now disables itself after two qualifying frames with at least 128 checks per frame and less than a 5% hit rate, reducing overhead when a workload has little cache reuse.
- Diagnostics and documentation now describe this accurately as a bounding-box visibility cache; it does not replace chunk-section culling or the vanilla renderer.

### Alpha.12 hotfix

- Fixed the Frustum coverage mixin callback descriptor to match the non-void `coverBoxAroundSetPosition` return type. This resolves the startup/render-thread mixin application crash reported with Alpha.11.

### Active optimization modules

| Module | Current behavior |
| --- | --- |
| Rendering Optimizer | Configurable block-entity visual culling (enabled by default, 40-block default distance) with per-component render timing diagnostics. Block entities continue to exist, update, and synchronize normally. |
| World Optimizer | Keeps Minecraft's vanilla Frustum and chunk-section visibility pipeline authoritative; records world-render timing without low-reuse visibility or sky-color caches. |
| Entity Optimizer | Optional, conservative occlusion culling for non-player living entities fully hidden behind opaque full-cube blocks. It is off by default and uses a bounded per-tick query budget. |
| Memory Optimizer | Uses fixed-size rolling performance samples and reports JVM heap use without forced garbage collection. |
| Particle Optimizer | Enforces a bounded per-client-tick particle spawn budget without changing the vanilla particle-mode option; reports accepted and rejected spawns. |
| Compatibility Layer | Detects known rendering/performance mods and bypasses entity occlusion checks when Entity Culling is installed. |

Tick and Loading modules remain reserved for future internal optimizations. Entity culling only skips rendering for selected non-player living entities; it does not change entity ticking, AI, movement, collision, or server behavior. Dapotimize does not modify entity-distance scaling, simulation distance, render distance, or game tick behavior.

### Coverage of the 12 target areas

| Target area | Current Alpha coverage | Boundary |
| --- | --- | --- |
| 1. Rendering | Distant block-entity visual culling plus per-component render diagnostics. | No replacement renderer or GPU backend. |
| 2. Chunk Rendering | Player-selected render distance and vanilla chunk meshing/upload scheduling are retained. | Dapotimize does not change chunk-distance options. |
| 3. Chunk Culling | Vanilla Frustum checks and chunk-section visibility remain authoritative. | No custom section-occlusion graph, chunk visibility rewrite, or chunk-section culling mixin. |
| 4. Entity Rendering | Optional conservative occlusion culling for non-player living entities completely hidden behind opaque full cubes. | No entity distance scaling, tick suppression, or player culling. |
| 5. Entity Ticking | No custom entity-tick changes. | AI, collision, and authoritative entity ticking remain vanilla/server controlled. |
| 6. Block Entity | Client visuals beyond the configured distance (40 blocks by default) are culled when the option is enabled. | Block entities still exist, update, and synchronize normally. |
| 7. Lighting Engine | Vanilla lighting propagation is preserved. | The lighting engine is not replaced or throttled. |
| 8. Particle Rendering | New client particle spawns are limited by a configurable per-tick budget. | Existing particles are not forcibly deleted, and the vanilla particle-mode option is untouched. |
| 9. Memory Management | Fixed-size rolling timing samples and observational heap reporting. | No forced GC, unsafe object pooling, or claim of lower total heap use. |
| 10. Game Logic | Client tick timing diagnostics only. | Block updates, collision, simulation distance, and server game logic are not skipped or rewritten. |
| 11. UI Rendering | UI remains vanilla and is included in the overall client render workload. | No HUD elements or chat updates are suppressed. |
| 12. Networking | No custom packet behavior. | Packets are not dropped, delayed, or rewritten; server networking remains authoritative. |

### Dynamic Transforms UBO

Alpha.15 does not override the Dynamic Transforms UBO capacity. Minecraft uses its vanilla allocation and growth policy; Dapotimize does not preallocate a larger buffer, cap the number of transforms, or skip rendering work.

### Render diagnostics

The main timer wraps `MinecraftClient.render(boolean)`. Separate CPU-side timers wrap `GameRenderer.render()`, `Window.swapBuffers()`, entity, block-entity, particle, in-game HUD, and active-screen render methods. Fabric world-render events continue to measure the world-render phase. Remaining frame work is calculated per frame as the main render-loop duration minus the GameRenderer and Window.swapBuffers durations; it includes everything else in that method and is not a pure CPU-work or GPU measurement.

Samples use fixed-size rolling arrays with a 120-frame window. The status command calculates average and p95 from a reusable fixed-size sorting buffer. Component timings are nested inside the broader frame/world-render work; do not sum them. The main render-loop timer is wall-clock time and may include driver or frame-pacing waits. It is not a GPU timer query or a substitute for an FPS counter. Per-call timing adds some diagnostic overhead, particularly in scenes with many entity render calls.

### Dapotimize configuration

The config file is `config/dapotimize.json`. When Mod Menu is installed, open Mods → Dapotimize → Configure to adjust the active optimizations. Mod Menu is an optional integration; it is not a required runtime dependency.

The screen currently exposes:
- `blockEntityCullingEnabled`: enable or disable distant block-entity visual culling (default enabled).
- `blockEntityRenderDistance`: visual render cutoff in blocks (default 40; configurable from 16 to 128).
- `entityOcclusionCullingEnabled`: enable or disable conservative living-entity occlusion culling (default off; it never suppresses player entities or entity ticking).
- `entityOcclusionMaxDistance`: maximum occlusion-check distance (default 48 blocks; configurable from 16 to 64).
- `entityOcclusionChecksPerTick`: maximum new entity visibility checks per client tick (default 2; configurable from 1 to 8). Each check samples seven points and only hides the entity when every ray hits an opaque full-cube block.
- `particleBudgetEnabled`: enable or disable Dapotimize's per-tick particle limiter (default enabled).
- `particleBudgetPerTick`: maximum number of new client particles per client tick (default 450, configurable from 100 to 5000). A value of 0 blocks new particles while the limiter is enabled.

Settings are saved immediately. Disabling Dapotimize's particle limiter allows vanilla particle spawning and does not change Minecraft's `options.txt` particle-mode setting.

Older profile keys and saved video-option snapshots are discarded on the next config load/save. If a legacy profile was present, the profile-derived particle budget is reset to the default value.

## In-game commands

    /dapotimize
    /dapotimize status
    /dapotimize reload

The status command reports main render-loop, GameRenderer, Window.swapBuffers, and remaining-frame-work timings, followed by world-render timings, per-component entity/block-entity/particle/HUD/screen timings, last-frame invocation counts, client tick timings, entity-occlusion checks, block entities culled, particle budget activity, JVM heap use, and detected compatibility mods. Render-loop values are CPU-side wall time, not GPU timer-query results or direct FPS.

## Build

Requirements:
- JDK 21
- Gradle 9.0.0

    gradle build

The remapped mod JAR uses this filename pattern:

    dapotimize-fabric-[build-version]-[game-version].jar

Example:

    dapotimize-fabric-0.1.0-alpha.17-1.21.8.jar

GitHub Actions builds the mod on pushes to main and pull requests, then uploads the remapped JAR as a workflow artifact.

## Compatibility and limitations

- Supported baseline: Minecraft 1.21.8, Fabric Loader 0.20.1, Fabric API, and Java 21.
- Dapotimize is client-only. Server-authoritative AI, collision, block updates, lighting propagation, and networking are not modified.
- Dapotimize leaves Minecraft settings and options.txt untouched.
- Mod Menu configuration is optional; without Mod Menu, Dapotimize uses the saved JSON config and default values.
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
