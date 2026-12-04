# Changelog

## 0.1.0-alpha.1 — Minecraft 1.21.8

### Added
- Initial Fabric mod project for Minecraft 1.21.8.
- Dapotimize mod entrypoint and subsystem registry.
- Definitions for all eight planned optimization subsystems.
- GitHub Actions workflow for automated Gradle builds.
- Project documentation and artifact naming convention.

### Changed
- Pinned Fabric Loom to 1.11.8 and Gradle to 9.0.0 so the build can run with JDK 21.
- Configured the final JAR filename as `dapotimize-fabric-[build-version]-[game-version].jar` while keeping the mod metadata version separate.
- Replaced the starter repository description in the README with the Dapotimize project overview and development plan.

### Removed
- No existing functionality removed.
