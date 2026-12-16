<p align="center"><img src="docs/icon.png" width="96" height="96" alt=""></p>

# Duskward

A Fabric mod for Minecraft 1.20.1 that adds a separate dimension which is peaceful by day and grows more
dangerous with every consecutive night you stay there. Build a Duskslate frame, light it with a Night Ember
and see how many nights you can last.

[![CI](https://github.com/cjber/nightward/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/nightward/actions/workflows/ci.yml)

**[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/nightward)**

![The Duskward portal beside a duskslate frame at night](docs/screenshots/duskward-portal.png)

## How it works

| | |
|---|---|
| **The Duskward** | A separate plains dimension. Nothing hostile spawns during the day, and dawn clears the night's mobs. |
| **Escalating nights** | The first night brings zombies, skeletons and spiders. Every night you survive raises your streak, so the next night spawns more mobs, faster, with more health and damage, better gear and new mobs: creepers, husks, witches, endermen, blazes and wither skeletons. |
| **Streak** | Survive from dusk to dawn in the Duskward to raise your streak by one. Leaving the dimension or dying resets it to zero. |
| **Portal** | Craft Duskslate from obsidian and amethyst shards, build a rectangular frame of Duskslate (2 to 4 blocks wide, 3 to 5 blocks high inside), then right-click the frame with a Night Ember. Stand in the portal to travel. The arrival platform has a return portal. |

![The Duskward portal at night with the chat showing nightfall and /duskward status](docs/screenshots/duskward-night.png)

Tune spawn timings, caps and scaling in `config/duskward.json`. Run `/duskward status` in game to see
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
