<p align="center"><img src="media/icon-400.png" width="96" height="96" alt=""></p>

# Duskward

Duskward is a Fabric mod for Minecraft 1.20.1 that adds a separate dimension which is peaceful by day and grows more dangerous with every consecutive night you stay there. Build a Duskslate frame, light it with a Night Ember and see how many nights you can last.

[![CI](https://github.com/cjber/duskward/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/duskward/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/duskward)](https://github.com/cjber/duskward/releases)

**Download on [Modrinth](https://modrinth.com/mod/duskward) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/nightward)**

![A lit Duskward portal in a Duskslate frame at dusk, with lanterns beside a Duskslate path, a cherry tree behind and snowy mountains beyond](docs/screenshots/duskward-portal.png)

A lit Duskward portal in a Duskslate frame at dusk in the Overworld, with a Night Ember on show beside it.

## How it works

The Duskward is a plains dimension under an Overworld sky. Nothing hostile spawns during the day, and dawn clears every mob left from the night.

Each night you survive from dusk to dawn adds one to your streak. A higher streak makes the next night worse: mobs spawn faster and in larger numbers, with more health and damage and better gear. Players who arrive after nightfall are not credited, and leaving the dimension or dying resets the streak to zero. Your best streak is kept and shown by `/duskward status`.

New mobs join as the streak grows:

- Night 1: zombies, skeletons and spiders
- Night 2: creepers
- Night 3: husks
- Night 4: witches
- Night 5: endermen
- Night 6: phantoms
- Night 7: blazes
- Night 8: pillagers
- Night 9: wither skeletons
- Night 11: evokers

Other things you will meet:

- A boss bar shows the current night number and how much of the night is left. Set `showBossBar` to `false` to hide it.
- Duskward mobs sometimes drop an amethyst shard, more often on later nights up to a cap.
- Duskslate comes as blocks, stairs, slabs and walls, with crafting and stonecutter recipes.
- Advancements cover entering the dimension, lighting a portal, getting Duskslate and surviving 1, 7 and 14 nights.

## Screenshots

![A Duskslate gatehouse in the Duskward at sunset, with a winding Duskslate path between lantern posts across a grassy meadow](docs/screenshots/duskward-duskslate.png)

A gatehouse of Duskslate blocks, stairs, slabs and walls in the Duskward at sunset, before night falls and hostile mobs start to spawn.

![Night 5 in the Duskward, with zombies, a skeleton, a spider and a creeper in the lantern-lit yard of a Duskslate gatehouse under the night bar](docs/screenshots/duskward-night.png)

Night 5 in the Duskward with its night bar, and zombies, a skeleton, a spider and a creeper placed for the shot.

![Night 11 in the Duskward with an evoker, blazes, wither skeletons, a pillager and a phantom around the return portal](docs/screenshots/duskward-escalation.png)

Night 11 at the return portal, with the evoker, blazes, wither skeletons, pillager and phantom that a longer streak brings.

![Sunrise over the return portal in the Duskward with the First Dawn advancement](docs/screenshots/duskward-dawn.png)

Dawn after the first night survived, with the First Dawn advancement.

## Quick start

1. Craft a Night Ember from an amethyst shard, flint and glowstone dust.
2. Craft Duskslate from three obsidian and an amethyst shard, which makes four blocks. Stairs, slabs and walls use the normal stone recipes or a stonecutter.
3. Build a rectangular Duskslate frame with 2 to 4 blocks wide and 3 to 5 blocks high inside, then right-click any frame block with a Night Ember.
4. Step into the portal. The arrival platform in the Duskward has a return portal that takes you back where you came from.
5. Run `/duskward status` in game to see your current streak, your best streak and the next night number.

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

- Minecraft 1.20.1 only, with Java 17 or newer and Fabric API.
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
