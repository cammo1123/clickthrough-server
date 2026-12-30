# Changelog

## [Unreleased]

## [0.2.0] - 2026-12-31

### Added

- Support for Minecraft 26.1 to 26.1.2.
- Support for Minecraft 1.21.11 and 1.21.1 on Fabric and NeoForge.

## [0.1.0] - 2026-12-31

### Added

- Support for Minecraft 26.4.1.
- New builds for Minecraft 26.2 and 26.3, including Quilt.
- Ender chests can be opened through signs, item frames and paintings.

### Changed

- Opening a container this way now counts in statistics and angers piglins, like a normal click.

### Fixed

- Containers inside protected areas can no longer be opened through a sign, item frame or painting outside them. Other mods, such as claim mods, can now block it too.
- A `config.json` or `players.json` that can't be read is kept as a `.bak` file instead of being overwritten with the defaults.
- Paintings no longer open the container twice.

## [0.0.4-alpha] - 2026-12-09

### Added

- Support for Minecraft 26.4 on Fabric, NeoForge and Quilt.

### Removed

- Quilt builds for Minecraft 26.2 and 26.3.

## [0.0.3-alpha] - 2026-08-17

### Added

- Support for Minecraft 26.3.
- NeoForge and Quilt versions of the mod.

[Unreleased]: https://github.com/cammo1123/clickthrough-server/compare/v0.2.0...HEAD
[0.2.0]: https://github.com/cammo1123/clickthrough-server/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/cammo1123/clickthrough-server/compare/v0.0.4-alpha...v0.1.0
[0.0.4-alpha]: https://github.com/cammo1123/clickthrough-server/compare/v0.0.3-alpha...v0.0.4-alpha
[0.0.3-alpha]: https://github.com/cammo1123/clickthrough-server/commits/v0.0.3-alpha
