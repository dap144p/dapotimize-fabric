# Changelog

## 0.1.0-alpha.3 — Minecraft 1.21.8

### Added
- Low End block-entity render-distance culling at 40 blocks.
- Session counter for block-entity visuals skipped by the Low End profile.
- Explicit 12-area implementation and limitation matrix in the README.

### Changed
- Reused a fixed-size sorting buffer for performance summaries to avoid creating a temporary array on each status query.
- Expanded subsystem descriptions to distinguish active optimizations from vanilla-managed behavior.
- Updated the in-game status version to `0.1.0-alpha.3`.
- Updated the build version to `0.1.0-alpha.3`.

### Removed
- No gameplay data, block entities, packets, or existing user settings were removed.

## 0.1.0-alpha.2 — Minecraft 1.21.8

### Added
- Balanced, Low End, Visual, and Off performance profiles.
- Persistent configuration in `config/dapotimize.json`.
- Original video-option snapshot and restore behavior for the Off profile.
- Client particle spawn budget enforced at the particle manager insertion point.
- In-game `/dapotimize` commands for status, profile selection, and config reload.
- Fixed-size client tick and world-render timing samples.
- JVM heap-use reporting without forced garbage collection.
- Detection/reporting for common Fabric rendering and optimization mods.
- Startup and client-world transition diagnostics.

### Changed
- Corrected the Yarn 1.21.8 package import for `ParticlesMode` to `net.minecraft.particle`.
- Switched the project to Yarn 1.21.8+build.1 mappings for readable mixin and client API integration.
- Added the Mixin annotation processor and particle manager mixin configuration.
- Connected the eight optimization subsystem classes to the profile manager.
- Updated the README with Alpha functionality, commands, compatibility notes, and measured-performance requirements.
- Updated the build version to `0.1.0-alpha.2`.

### Removed
- No existing gameplay features or player data removed.
