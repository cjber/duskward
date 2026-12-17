<p align="center"><img src="docs/icon.png" width="96" height="96" alt=""></p>

# Duskward

Duskward is a Fabric mod for Minecraft 1.20.1 that adds a separate dimension which is peaceful by day and grows more dangerous with every consecutive night you stay there. Build a Duskslate frame, light it with a Night Ember and see how many nights you can last.

[![CI](https://github.com/cjber/duskward/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/duskward/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/duskward)](https://github.com/cjber/duskward/releases)

**[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/nightward)**

![A lit Duskward portal in a Duskslate frame with stairs, slabs and walls in the Overworld](docs/screenshots/duskward-portal.png)

A lit Duskward portal in the Overworld, framed with Duskslate blocks, walls, stairs, slabs and lanterns.

## How it works

| | |
|---|---|
| **The Duskward** | A separate plains dimension with an Overworld sky. Nothing hostile spawns during the day, and dawn clears the mobs that spawned at night. |
| **Escalating nights** | The first night brings zombies, skeletons and spiders. Every night you survive raises your streak, so the next night spawns more mobs, faster, with more health and damage, better gear and new mobs. Creepers arrive on night 2, husks on night 3, witches on night 4, endermen on night 5, phantoms on night 6, blazes on night 7, pillagers on night 8, wither skeletons on night 9 and evokers on night 11. |
| **Streak** | Survive from dusk to dawn in the Duskward to raise your streak by one. Players who arrive after nightfall are not credited. Leaving the dimension or dying resets your streak to zero. |
| **Night bar** | During the night, a boss bar shows the current night number and how much of the night remains. It disappears at dawn. Set `showBossBar` to `false` in the config to turn it off. |
| **Bonus drops** | Duskward mobs have a chance to drop an amethyst shard when killed. The chance rises with the night number up to a cap. |
| **Portal** | Craft Duskslate from obsidian and amethyst shards, build a rectangular frame of Duskslate (2 to 4 blocks wide, 3 to 5 blocks high inside), then right-click any frame block with a Night Ember. Stand in the portal to travel. The arrival platform has a return portal. |
| **Building set** | Duskslate comes as blocks, stairs, slabs and walls, with crafting and stonecutter recipes. |
| **Advancements** | Follow the Duskward tab: enter the dimension, light a portal, get Duskslate and survive 1, 7 and 14 nights. |

## Screenshots

![Duskslate blocks, walls, stairs and slabs in a small build](docs/screenshots/duskward-duskslate.png)

Duskslate blocks, walls, stairs and slabs in a small build.

![Night 5 in the Duskward with hostile mobs, the night bar and chat showing the streak](docs/screenshots/duskward-night.png)

Night 5 in the Duskward, with hostile mobs, the night bar and `/duskward status` in chat.

![Night 11 in the Duskward with wither skeletons, blazes, pillagers, an evoker and a phantom](docs/screenshots/duskward-escalation.png)

Night 11 in the Duskward, with later mobs unlocked by a longer streak.

![Dawn in the Duskward after a survived night with the First Dawn advancement](docs/screenshots/duskward-dawn.png)

Dawn after surviving a night in the Duskward, with the First Dawn advancement.

## Quick start

1. Craft a Night Ember from an amethyst shard, flint and glowstone dust.
2. Craft Duskslate from three obsidian and an amethyst shard, which makes four blocks. Stairs, slabs and walls use the normal stone recipes or a stonecutter.
3. Build a rectangular Duskslate frame with 2 to 4 blocks wide and 3 to 5 blocks high inside, then right-click any frame block with a Night Ember.
4. Step into the portal. The arrival platform in the Duskward has a return portal that takes you back where you came from.
5. Run `/duskward status` in game to see your current streak and the next night number.

The Night Ember loses one durability each time it lights a portal.

## Configuration

The mod writes `config/duskward.json` with defaults on first start and works without editing it. Edit the file and restart the game or server for changes to apply.

| Field | Default | Meaning |
|---|---|---|
| `portalWaitTicks` | 60 | Ticks standing in a portal before travelling. |
| `portalCooldownTicks` | 100 | Ticks before the same entity can use a portal again. |
| `baseSpawnCap` | 8 | Hostile mob cap around a player on night 1. |
| `spawnCapPerNight` | 6 | Extra cap per night survived. |
| `maxSpawnCap` | 80 | Highest mob cap. |
| `spawnCapRadius` | 48 | Radius used to count nearby Duskward mobs. |
| `baseSpawnIntervalTicks` | 140 | Ticks between spawn cycles on night 1. |
| `spawnIntervalStepTicks` | 15 | Fewer ticks between cycles per night survived. |
| `minSpawnIntervalTicks` | 20 | Shortest spawn interval. |
| `maxSpawnsPerCycle` | 4 | Most mobs a spawn cycle can add. |
| `healthPerNight` | 0.15 | Added health multiplier per night. |
| `maxHealthMultiplier` | 4.0 | Health multiplier cap. |
| `damagePerNight` | 0.5 | Added attack damage per night. |
| `maxDamageBonus` | 6.0 | Attack damage bonus cap. |
| `speedPerNight` | 0.012 | Added movement speed per night. |
| `maxSpeedBonus` | 0.10 | Movement speed bonus cap. |
| `spawnMinRadius` | 12 | Closest spawn distance from the player. |
| `spawnMaxRadius` | 32 | Farthest spawn distance from the player. |
| `showBossBar` | true | Show the night boss bar. |
| `bonusDropBaseChance` | 0.08 | Chance of a bonus amethyst shard on night 1. |
| `bonusDropChancePerNight` | 0.04 | Added drop chance per night. |
| `bonusDropMaxChance` | 0.50 | Drop chance cap. |

## Install

Needs Minecraft 1.20.1 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api). Put the jar in your `mods` folder.

## Compatibility

- Requires Java 17 or newer and Fabric API.
- Works in singleplayer and on multiplayer servers. Install the mod on the server and on every client that joins it, because the block, item and dimension registry entries must match on both sides.
- Streaks and return points are saved per player and survive a save and reload. Removing the mod leaves existing worlds loadable; Duskward blocks and the portal disappear from those worlds.
- The Duskward shares the Overworld day and night clock. Sleeping or running `/time` in the Overworld also changes the time in the Duskward.
- Vanilla hostile spawning is disabled in the Duskward and replaced by the mod's spawner. Other mods that change monster spawning may conflict.

## Development

```sh
./gradlew spotlessApply
./gradlew spotlessCheck build   # format, compile, unit tests, jar in build/libs
./gradlew runGametest           # headless Fabric server game tests
scripts/capture.sh              # rebuild docs/screenshots on Xvfb
```

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
