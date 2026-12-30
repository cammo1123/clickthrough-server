# ClickThrough Server

A server-side multi-loader implementation of the `ClickThrough` mod for
Minecraft. Right-clicking a wall sign, item frame, glow item frame, or painting
opens the container mounted directly behind it, completely compatible with
vanilla clients.

It also allows for individual players to disable it, with the command
`/clickthrough [enable|disable]`

This data is stored in `config/clickthrough-server/players.json`

## Supported versions

| Minecraft     | Fabric | NeoForge | Quilt |
| ------------- | ------ | -------- | ----- |
| 26.4 - 26.4.1 | Yes    | Yes      | Yes   |
| 26.3          | Yes    | Yes      | Yes   |
| 26.2          | Yes    | Yes      | Yes   |

Fabric also requires Fabric API.

## Behaviour

This is configurable per object type in `config/clickthrough-server/config.json`

```json
{
  "version": 2,
  "modes": {
    "SIGNS": "NORMAL_WHEN_SNEAKING",
    "ITEM_FRAMES": "NORMAL_WHEN_SNEAKING",
    "GLOW_ITEM_FRAMES": "NORMAL_WHEN_SNEAKING",
    "PAINTINGS": "NORMAL_WHEN_SNEAKING"
  }
}
```

If this file or `players.json` cannot be read, it is kept as `<name>.bak` and
replaced with the defaults.

Each mode accepts one of:

- `NORMAL`                      - click-through disabled, vanilla behaviour.
- `NORMAL_WHEN_SNEAKING`        - click-through by default, normal while sneaking.
- `CLICKTHROUGH_WHEN_SNEAKING`  - normal by default, click-through while sneaking.

Only containers are opened, and only where the player could open them directly:
spawn protection and other mods can still deny it.

## Building

```
./gradlew build
```

This builds every Minecraft version and loader at once and collects the mod jars
in `build/libs/<mod version>/`, named
`clickthrough_server-<loader>-<mod version>-<minecraft>.jar`. Drop the one
matching your server into its `mods/` folder.

To build a single target, use its project path:

```
./gradlew :fabric:26.4:build
```

The build needs Java 25, which `mise install` provides. Gradle downloads it if it
is missing.

## Testing

`./gradlew build` also runs the unit tests and starts a test server for every
Minecraft version and loader, where simulated players click on signs, frames and
paintings. To run the game tests of a single target:

```
./gradlew :fabric:26.4:runGametest
```

The game tests live in `common/src/gametest`. A new one needs an entry in
`ClickThroughGameTests` and a file in
`resources/data/clickthrough_test/test_instance`.

## Multiple Minecraft versions

All versions are built from one source tree with
[Stonecutter](https://stonecutter.kikugie.dev/). Each module (`common`, `fabric`,
`neoforge`, `quilt`) is a branch with one subproject per Minecraft version.

- `settings.gradle.kts` lists the versions each module is built for.
- `stonecutter.properties.toml` holds the loader versions and published game versions.
  Dependency ranges are derived from them.
- `gradle/libs.versions.toml` holds the Gradle plugin versions.

Code that differs between versions uses Stonecutter comments:

```java
//? if >=26.4 {
newApi();
//?} else {
/*oldApi();
*///?}
```

The sources are checked in for 26.4. Run `./gradlew "Set active project to 26.3"`
to work on another version, and `./gradlew "Reset active project"` before
committing.

### Adding a version

- **Hotfix** (such as 26.4.2): raise the version the line compiles against in
  `settings.gradle.kts`, then update its dependencies and `minecraft.releases` in
  `stonecutter.properties.toml`.
- **New release line** (such as 26.5): add it to `settings.gradle.kts` and add its
  table to `stonecutter.properties.toml`.

## Releasing

The release notes come from [`CHANGELOG.md`](CHANGELOG.md), which follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

### With every change

If players or server owners would notice the change, add a line under
`## [Unreleased]` in the same pull request. Describe what they will notice, not how
the code changed, under one of these headings:

- `### Added` for new features and newly supported Minecraft versions
- `### Changed` for different behaviour
- `### Fixed` for bugs
- `### Removed` for dropped features and versions

Keep each entry on one line, because GitHub release pages show every line break.
Leave out refactoring, tests and build changes.

### Publishing a release

1. Set `version` in `gradle.properties` to the new version, such as `0.2.0`.
2. Run `./gradlew patchChangelog`. It moves the unreleased entries into a section
   for that version, with today's date.
3. Merge both changes into `master`.
4. On GitHub, open **Actions > Publish > Run workflow**, or run
   `gh workflow run publish.yml`.

The workflow uses that version's section as the notes and publishes every jar to
Modrinth and to one GitHub release. Versions containing `alpha` or `beta` are
marked as pre-releases.

It stops before publishing anything if the version is already released or has no
section in `CHANGELOG.md`.
