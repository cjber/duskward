# AGENTS.md

Duskward is a Fabric mod for Minecraft 1.20.1 that adds a dimension which is peaceful by day and grows
more dangerous with every consecutive night a player stays there. It answers
https://peon.gg/requests/25.

## Commands

```sh
./gradlew spotlessApply                    # format (google-java-format)
./gradlew spotlessCheck build              # format, compile with -Xlint:all -Werror, unit tests, jar in build/libs
./gradlew runGametest                      # headless server game tests (alias of runGameTest)
scripts/capture.sh                         # rebuild docs/screenshots by playing scripts/gallery.scene on Xvfb
uv run tools/make_art.py                   # redraw the icon and the animated portal texture
uv run tools/make_gloam_art.py              # redraw the Gloam blocks, Gloamhound and Dusk Mote textures
./gradlew runClient                        # the game with the mod loaded
```

The gate is `./gradlew --no-daemon build runGametest`. Run one Gradle build at a time.

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]`
heading in CHANGELOG.md, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`.
`release.yml` checks the tag against `gradle.properties` and the `fabric.mod.json` version placeholder,
builds the jar, publishes the GitHub release with the changelog notes and the jar attached, and uploads
to CurseForge project 1879285 when the `CURSEFORGE_TOKEN` secret is set. The store description is
`docs/store.md`; `docs/store.json` holds the store name, summary, Modrinth categories, loaders, game versions,
licence, sides and the gallery list (file and title). `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue. The Modrinth project id is `modrinth_project_id` in `docs/store.json` and the `MODRINTH_PROJECT_ID` repository variable; `release.yml` publishes each release there only while the project is approved, unlisted, private or archived.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- `src/capture` is a separate development mod that takes the screenshots; the published jar never
  includes it.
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
