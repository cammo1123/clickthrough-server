# Contributing

## Building

Requires Java 25 (`mise install`).

```sh
./gradlew build                     # everything, including tests
./gradlew :fabric:26.4:build        # one version and loader
./gradlew :fabric:26.4:runClient
./gradlew :fabric:26.4:runGametest
```

Jars are written to `build/libs/<mod version>/`.

## Minecraft versions

[Stonecutter](https://stonecutter.kikugie.dev/) builds every version from the same
sources. Versions are listed in `settings.gradle.kts` and their dependencies in
`stonecutter.properties.toml`.

Version-specific code goes in comments:

```java
//? if >=26.4 {
newApi();
//?} else {
/*oldApi();
*///?}
```

To edit the sources as another version, run
`./gradlew "Set active project to 26.3"`. Run `./gradlew "Reset active project"`
before committing.

For a hotfix such as 26.4.2, update the existing 26.4 entries instead of adding new
ones.

## Tests

Game tests live in `common/src/gametest`. Each one needs an entry in
`ClickThroughGameTests` and a JSON file in `data/clickthrough_test/test_instance`.

## Releasing

1. List changes under `Unreleased` in `CHANGELOG.md`, one line each.
2. Set `version` in `gradle.properties` and run `./gradlew patchChangelog`.
3. Merge, then run the **Publish** workflow.
