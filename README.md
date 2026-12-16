<p align="center"><img src="docs/icon.png" width="96" height="96" alt=""></p>

# Nightward

A Fabric mod for Minecraft 1.20.1 that adds a separate dimension which is peaceful by day and grows more
dangerous with every consecutive night you stay there. Build a Duskslate frame, light it with a Night Ember
and see how many nights you can last.

[![CI](https://github.com/cjber/nightward/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/nightward/actions/workflows/ci.yml)

![The Nightward portal beside a duskslate frame at night](docs/screenshots/nightward-portal.png)

## How it works

| | |
|---|---|
| **The Nightward** | A separate plains dimension. Nothing hostile spawns during the day, and dawn clears the night's mobs. |
| **Escalating nights** | The first night brings zombies, skeletons and spiders. Every night you survive raises your streak, so the next night spawns more mobs, faster, with more health and damage, better gear and new mobs: creepers, husks, witches, endermen, blazes and wither skeletons. |
| **Streak** | Survive from dusk to dawn in the Nightward to raise your streak by one. Leaving the dimension or dying resets it to zero. |
| **Portal** | Craft Duskslate from obsidian and amethyst shards, build a rectangular frame of Duskslate (2 to 4 blocks wide, 3 to 5 blocks high inside), then right-click the frame with a Night Ember. Stand in the portal to travel. The arrival platform has a return portal. |

![The Nightward portal at night with the chat showing nightfall and /nightward status](docs/screenshots/nightward-night.png)

Tune spawn timings, caps and scaling in `config/nightward.json`. Run `/nightward status` in game to see
your current streak and next night number.

## Install

Needs Minecraft 1.20.1 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
Put the jar in your `mods` folder.

## Build from source

```sh
./gradlew build
./gradlew runGameTest
```

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
