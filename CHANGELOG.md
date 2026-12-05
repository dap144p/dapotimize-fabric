# Changelog

## 0.1.0-alpha.17 — Minecraft 1.21.8

### Added
- Added separate CPU-side timing for `GameRenderer.render()` and `Window.swapBuffers()`.
- Added a remaining-frame-work estimate derived from total client render time minus the two measured intervals.
- Expanded `/dapotimize status` to show the split timings alongside existing world and component measurements.

### Compatibility
- This is a diagnostic-only update. It does not change rendering decisions, culling behavior, gameplay ticks, buffer allocation, or player settings.
- All measurements are CPU-side wall-clock durations. Window-swap time can include platform/driver synchronization; remaining frame work is a residual, not a direct GPU measurement or FPS reading.
- No performance increase is claimed; the split is intended to identify the next bottleneck before changing rendering behavior.

## 0.1.0-alpha.16 — Minecraft 1.21.8

### Removed
- Removed the same-frame Frustum visibility cache and sky-color micro-cache after Alpha.15 MJ/LTW measurements reported zero cache hits for both.
- Removed their mixins, configuration toggles, cache classes, and compatibility bypass checks. Existing config JSON remains backward-readable; obsolete keys are ignored and omitted on save.

### Added
- Added fixed-size rolling 120-frame timing samples around the main Minecraft client render loop.
- Added CPU-side timing and last-frame invocation counts for entity, block-entity, particle, in-game HUD, and active-screen rendering.
- Added accepted/rejected particle-spawn counters for the current client tick.
- Expanded `/dapotimize status` with render-loop, world-render, component-render, client-tick, and particle-budget measurements.

### Changed
- Updated the Mod Menu screen to remove the two cache toggles that no longer control active features.
- Kept Minecraft's vanilla Frustum and chunk-section visibility behavior authoritative; no custom section-culling graph or replacement renderer was added.
- Updated the mod and in-game status version to 0.1.0-alpha.16.

### Compatibility
- Component timers are nested measurements inside the wider render loop; do not sum them. They measure CPU-side elapsed time and are not GPU timer queries.
- Renderer, model transforms, chunk-section visibility, gameplay behavior, networking, and player-selected Minecraft settings remain under vanilla/mod ownership.
- No FPS gain is claimed from this diagnostic release; runtime comparison in MJ Launcher + LTW is required before selecting the next performance patch.


## 0.1.0-alpha.15 — Minecraft 1.21.8

### Removed
- Reverted the Alpha.14 Dynamic Transforms UBO preallocation experiment and removed its constructor constant mixin.
- Restored Minecraft's vanilla initial allocation and buffer growth behavior. The latest MJ Launcher log showed the preallocated 256-entry capacity still grew to 512 in OneBlock.

### Changed
- Updated the mod and in-game status version to 0.1.0-alpha.15.

### Compatibility
- Entity rendering, model transforms, chunk visibility, gameplay behavior, and player-selected Minecraft settings remain under vanilla control.
- This rollback removes the larger forced initial allocation; it does not claim to resolve the separate sustained FPS issue without a new runtime test.

## 0.1.0-alpha.14 — Minecraft 1.21.8

### Changed
- Increased the initial Minecraft `DynamicUniforms` transform-buffer capacity from 2 to 256 entries to avoid repeated growth observed when entering a busy server area.
- Preserved vanilla buffer growth for frames requiring more than 256 entries; entity rendering and draw calls are not skipped.
- Updated the mod and in-game status version to 0.1.0-alpha.14.

### Compatibility
- The change affects only the initial allocation passed to Minecraft's `DynamicUniformStorage` for dynamic transforms.
- It does not reduce steady-state rendering work or claim a sustained FPS improvement without MJ Launcher + LTW testing.

## 0.1.0-alpha.13 — Minecraft 1.21.8

### Fixed
- Frustum visibility reuse no longer stores or reuses negative (`not visible`) results. Negative checks always fall through to Minecraft's vanilla Frustum calculation.

### Changed
- Tightened low-reuse auto-disable to two consecutive frames with at least 128 checks per frame and a cache-hit rate below 5%.
- Corrected diagnostics and documentation: the cache targets Box-based bounding-box visibility checks, not chunk-section culling.
- Updated the build and in-game status version to 0.1.0-alpha.13.

### Compatibility
- The vanilla renderer, chunk-section visibility graph, chunk-section intersection checks, entity ticking, gameplay behavior, and player settings remain unchanged.
- This conservative change addresses cached negative-visibility risk; runtime flicker and FPS still require verification in MJ Launcher + LTW on the target device.

## 0.1.0-alpha.12 — Minecraft 1.21.8

### Fixed
- Fixed `FrustumVisibilityMixin` callback signature for `Frustum.coverBoxAroundSetPosition(int)`, which returns a `Frustum` instance.
- Resolved the `InvalidInjectionException` that prevented the client from finishing render initialization with Alpha.11.

### Changed
- Updated the mod version to 0.1.0-alpha.12. No optimization behavior or configuration defaults were changed.

### Compatibility
- Preserved the existing frustum cache logic and vanilla fallback behavior. This fix only corrects the Mixin callback descriptor.
- Build success does not replace a runtime launch test in MJ Launcher / LTW.

## 0.1.0-alpha.11 — Minecraft 1.21.8

### Added
- Added primitive-coordinate storage for the bounded frustum visibility cache so cached entries do not retain Box objects.

### Changed
- The frustum cache continues to compare the exact six bounding-box coordinates and preserves its fixed 1024-entry capacity, eight-probe bound, frame lifetime, and vanilla fallback behavior.
- Configuration loading now validates the JSON root before reading settings.
- Configuration saves now write to a temporary file and replace the active file atomically when the filesystem supports it, with a normal replace fallback.
- Updated the build and in-game status version to 0.1.0-alpha.11.

### Removed
- No vanilla visibility decisions, entity/game ticks, collision behavior, networking, UI rendering, or player settings were removed or changed.

### Compatibility
- Vanilla Frustum.isVisible remains authoritative on cache misses and all bypass paths.
- The cache remains render-thread-only and bypasses known renderer/culling conflicts.
- Atomic file replacement falls back to a standard file replacement on filesystems that do not support atomic moves.
- No FPS or runtime stability improvement is claimed without testing in the target launcher and hardware.

## 0.1.0-alpha.10 — Minecraft 1.21.8

### Added
- Added opt-in entity occlusion culling for non-player living entities.
- Added a fixed 512-slot entity visibility cache with world identity, camera position, and entity bounds validation.
- Added a bounded per-client-tick raycast budget and entity culling diagnostics.
- Added Mod Menu controls for entity culling, maximum check distance, and per-tick check budget.

### Changed
- Entity occlusion checks sample seven points on the entity bounds and skip rendering only when every ray is blocked by an opaque full-cube block.
- Uncertain visibility, exhausted query budget, nearby entities, and entities outside the configured range fail open and render normally.
- Entity occlusion culling defaults to OFF; the default budget is two new checks per client tick and the default maximum distance is 48 blocks.
- Entity culling bypasses when the separate Entity Culling mod is detected.
- Updated the build and in-game status version to 0.1.0-alpha.10.

### Removed
- No entity ticking, player rendering, vanilla entity-distance options, gameplay behavior, or networking were removed.

### Compatibility
- Only non-player living-entity render calls can be skipped; entity AI, movement, collision, updates, and server state continue normally.
- Glass and other non-opaque blocks do not qualify as occluders.
- The query budget is deliberately small for low-end devices. No FPS improvement is claimed without runtime measurements on target hardware.

## 0.1.0-alpha.9 — Minecraft 1.21.8

### Added
- Added an optional Mod Menu configuration entrypoint and a lightweight vanilla configuration screen.
- Added controls for block-entity visual culling and range, frustum cache, sky-color cache, and particle limiting.
- Added immediate persistence of settings to config/dapotimize.json.

### Changed
- Block-entity culling now uses an adjustable range (16–128 blocks, default 40) and can be disabled.
- Frustum and sky-color caches can be independently disabled through Dapotimize settings.
- The particle limiter can be disabled without changing Minecraft's vanilla particle setting.
- Added backward-compatible defaults when loading Alpha.8 config files.
- Updated the build version to 0.1.0-alpha.9.

### Removed
- No existing optimization behavior or Minecraft video options were removed.

### Compatibility
- Mod Menu 15.0.0 is compile-only and optional at runtime; Dapotimize still runs without Mod Menu.
- The settings screen controls only optimizations already implemented in this version.
- This configuration/UI update does not itself claim an FPS increase.
- Minecraft options.txt, render distance, simulation distance, lighting propagation, game ticks, packets, and server state remain unchanged.

## 0.1.0-alpha.8 — Minecraft 1.21.8

### Added
- Added a fixed-size, exact-input cache for repeated ClientWorld.getSkyColor calls within the same world-render frame.
- Added sky-color cache hit/query diagnostics to /dapotimize status.
- Added a compatibility bypass when Polytone is detected.

### Changed
- Sky-color cache entries are cleared at each render-frame boundary and are only reused for the same ClientWorld, exact camera coordinates, and exact tick progress.
- Updated the build and in-game status version to 0.1.0-alpha.8.

### Removed
- No existing gameplay features or player settings were removed.

### Compatibility
- The cache reuses only an already-computed vanilla color result; it does not replace biome sampling or modify sky-color values.
- The cache is render-thread-only, allocates no per-query key objects, and is bypassed for the known Polytone compatibility case.
- Lightmap calculation, Minecraft options, gameplay ticks, packets, and server state are unchanged.

## 0.1.0-alpha.7 — Minecraft 1.21.8

### Removed
- Removed Balanced, Low End, Visual, and Off profiles and the /dapotimize profile command.
- Removed automatic writes to Minecraft video/game options, including render distance, simulation distance, graphics, clouds, shadows, biome blending, entity distance, and vanilla particle mode.
- Removed option snapshot/restore behavior and automatic adaptive view-distance changes.

### Changed
- The bounded Frustum visibility cache now activates automatically when no known renderer/culling conflict is detected; it is no longer tied to a Low End profile.
- Block-entity visual distance culling now runs independently of a profile, using the existing 40-block radius.
- Particle spawn budgeting remains an internal Dapotimize optimization and no longer changes the vanilla particle-mode option.
- Legacy profile fields are discarded when the configuration is next saved. A legacy profile-derived particle budget is reset to the default budget.
- Updated the build and in-game status version to 0.1.0-alpha.7.

### Compatibility
- Dapotimize no longer edits Minecraft video settings or options.txt. Player-selected graphics, chunk distances, entity distance, biome blend, and particle mode remain under the player's control.
- Vanilla Frustum.isVisible remains authoritative on cache misses and bypass paths.
- No gameplay ticks, block/entity data, packets, or server state are modified.

## 0.1.0-alpha.6 — Minecraft 1.21.8

### Added
- Value-based Frustum visibility cache keys for immutable Box instances with identical coordinates.
- Frustum cache invalidation when coverBoxAroundSetPosition changes the frustum coverage position.

### Changed
- Replaced identity-only Box lookup with the Box value hash/equality contract, allowing separately created boxes with exactly equal bounds to reuse a same-frame result.
- Preserved the fixed 1024-entry table, eight-probe bound, Low End-only activation, render-thread restriction, and low-hit-rate auto-disable.
- Updated the build and in-game status version to 0.1.0-alpha.6.

### Compatibility
- Vanilla Frustum.isVisible remains authoritative on cache misses and bypass paths.
- No section visibility graph, chunk data, block entities, gameplay ticks, packets, or server state are modified.

## 0.1.0-alpha.5 — Minecraft 1.21.8

### Added
- Bounded same-frame cache for repeated vanilla Frustum.isVisible(Box) checks using exact bounding-box object identity.
- Cache invalidation when the active Frustum changes instance, position, or projection matrices.
- Fixed-size 1024-entry cache table with bounded probing and render-thread-only access.
- Automatic cache disable after five qualifying frames with a cache-hit rate below 1%.
- Chunk visibility cache status and hit-rate reporting in /dapotimize status.

### Changed
- The visibility cache is restricted to the Low End profile.
- The cache is bypassed when Sodium, Iris, ImmediatelyFast, EntityCulling, MoreCulling, Canvas, VulkanMod, or OptiFabric is detected.
- Preserved vanilla frustum evaluation on cache misses and all bypass paths.
- Reset cache state when changing or restoring optimization profiles.
- Expanded compatibility detection and updated the World Optimizer subsystem description.
- Updated the build version to 0.1.0-alpha.5.

### Removed
- No vanilla visibility results, chunk sections, block entities, gameplay ticks, packets, or player settings are removed.

## 0.1.0-alpha.4 — Minecraft 1.21.8

### Added
- Adaptive Low End view distance controller bounded between 4 and 6 chunks.
- p95 accessors and sample counts for client tick and world-render timing data.
- Adaptive controller status and timing output in /dapotimize status.

### Changed
- Low End view distance is reduced one chunk when recent client tick p95 reaches 50 ms or world-render p95 reaches 35 ms.
- View distance recovers one chunk only after three consecutive healthy evaluation windows.
- Adaptive evaluation waits for sufficient timing samples and only runs while a world is loaded with the Low End profile.
- The adaptive controller resets on profile changes, world transitions, and restoring the Off profile.
- Updated the Loading Optimizer description and README coverage for Chunk Rendering.
- Updated the build version to 0.1.0-alpha.4.

### Removed
- No existing gameplay features, block/entity data, packets, or player settings are removed.

## 0.1.0-alpha.3 — Minecraft 1.21.8

### Added
- Low End block-entity render-distance culling at 40 blocks.
- Session counter for block-entity visuals skipped by the Low End profile.
- Explicit 12-area implementation and limitation matrix in the README.

### Changed
- Reused a fixed-size sorting buffer for performance summaries to avoid creating a temporary array on each status query.
- Expanded subsystem descriptions to distinguish active optimizations from vanilla-managed behavior.
- Updated the in-game status version to 0.1.0-alpha.3.
- Updated the build version to 0.1.0-alpha.3.

### Removed
- No gameplay data, block entities, packets, or existing user settings were removed.

## 0.1.0-alpha.2 — Minecraft 1.21.8

### Added
- Balanced, Low End, Visual, and Off performance profiles.
- Persistent configuration in config/dapotimize.json.
- Original video-option snapshot and restore behavior for the Off profile.
- Client particle spawn budget enforced at the particle manager insertion point.
- In-game /dapotimize commands for status, profile selection, and config reload.
- Fixed-size client tick and world-render timing samples.
- JVM heap-use reporting without forced garbage collection.
- Detection/reporting for common Fabric rendering and optimization mods.
- Startup and client-world transition diagnostics.

### Changed
- Corrected the Yarn 1.21.8 package import for ParticlesMode to net.minecraft.particle.
- Switched the project to Yarn 1.21.8+build.1 mappings for readable mixin and client API integration.
- Added the Mixin annotation processor and particle manager mixin configuration.
- Connected the eight optimization subsystem classes to the profile manager.
- Updated the README with Alpha functionality, commands, compatibility notes, and measured-performance requirements.
- Updated the build version to 0.1.0-alpha.2.

### Removed
- No existing gameplay features or player data removed.
