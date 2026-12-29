# AGENTS.md

Duskward adds a Minecraft dimension that is peaceful by day and grows
more dangerous with every consecutive night a player stays there. It answers
https://peon.gg/requests/25.

## Builds

| Minecraft Java Edition | Loaders | Java |
| --- | --- | --- |
| 1.20.1 | Fabric or Forge | 17 |
| 1.21.1 | Fabric or NeoForge | 21 |
| 1.21.11 | Fabric or NeoForge | 21 |
| 26.4.1 | Fabric or NeoForge | 25 |

Gradle runs on Java 25. The unit tests and game tests use the Java version in the table.
Run one Gradle build at a time. Select a loader and version from the table, for example

```sh
./gradlew --no-daemon :spotlessCheck
./gradlew --no-daemon :1.20.1:test :fabric:1.20.1:build :fabric:1.20.1:runGameTest
./gradlew --no-daemon :1.21.11:test :neoforge:1.21.11:build :neoforge:1.21.11:runGameTest
scripts/capture.sh                 # rebuild docs/screenshots with Fabric 1.20.1 on Xvfb
uv run tools/make_art.py           # redraw the icon and animated portal texture
uv run tools/make_gloam_art.py     # redraw the Gloam blocks, Gloamhound and Dusk Mote
```

CI checks formatting and the capture mod, then runs the shared unit tests, loader build and
headless server game tests for each pair. Find each jar in `<loader>/versions/<minecraft>/build/libs`.

## Release

Set `mod_version` in `gradle.properties`, put the release notes under a dated version heading in
CHANGELOG.md and push a signed tag matching `vx.y.z` after merge. The release workflow checks the tag,
builds the loader jars and attaches them to the GitHub release. Each store file targets one loader and
Minecraft version. CurseForge project 1879285 uses `CURSEFORGE_TOKEN` and `CURSEFORGE_CORE_API_KEY`.
Modrinth uses the `MODRINTH_PROJECT_ID` variable and `MODRINTH_TOKEN` secret.
The store description is in `docs/store.md`. Metadata and gallery titles are in `docs/store.json`.
The store drift workflow compares them with the live pages.

## Conventions

- Stonecutter uses shared sources in `src` with 1.21.1 active. Keep version pins in
  `versions/<minecraft>/gradle.properties`. Edit the source files, never the generated versions.
- Keep loader registration, event wiring and metadata under each loader. Shared rendering belongs in
  the `client` package. Keep client types out of code loaded by the dedicated server.
- `fabric/src/capture` is a development mod for screenshots. Keep it out of published jars.
- Put shared game tests in `src/gametest` and register them on each loader. Preserve the 1.20.1
  Fabric world data key and NBT fields.
- Escalation rules live in pure Java under `logic/`, with defaults in the config, so JUnit covers them
  without a game.
- Every tunable value lives in the config with a default; the mod works with no config file present.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.
- `NightEmberItem` lights frames through `DuskwardPortalHelper`; dimension transfers go through the
  same helper so return points and streak resets stay together.

## Standards

- `repo-standards`: RS-* requirements every cjber repo meets; `audit.py` checks this repo.
- `game-mod`: MOD-* requirements every cjber game mod meets.
- `minecraft-mod`: Fabric commands, gametests, captures, CI and release for Minecraft mods.

## Waivers

None.
