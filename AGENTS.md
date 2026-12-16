# AGENTS.md

Nightward is a Fabric mod for Minecraft 1.20.1 that adds a dimension which is peaceful by day and grows
more dangerous with every consecutive night a player stays there. It answers
https://peon.gg/requests/25.

## Commands

```sh
./gradlew spotlessApply   # format (google-java-format)
./gradlew spotlessCheck build   # the gate: format, compile with -Xlint:all -Werror, unit tests, jar in build/libs
./gradlew runGameTest     # server game tests in the game
./gradlew runClient       # the game with the mod loaded
```

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]` heading
in CHANGELOG.md, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`.
`release.yml` builds the jar, publishes the GitHub release and uploads to CurseForge project
TODO (fill the numeric project ID before tagging; secret `CURSEFORGE_TOKEN`). The CurseForge description is `docs/curseforge.md`, pasted
by hand in Markdown mode after it changes.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Escalation rules live in pure Java under `logic/`, with defaults in the config, so JUnit covers them
  without a game.
- Every tunable value lives in the config with a default; the mod works with no config file present.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets; its `audit.py` checks this repo.
