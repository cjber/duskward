<p align="center"><img src="media/icon-400.png" width="96" height="96" alt=""></p>

# Duskward

Duskward adds a dimension which is peaceful by day and grows more dangerous with every consecutive night you stay there. Light a Duskslate portal with a Night Ember, kill Duskwraiths for Dusk Essence and charge Dawn Lanterns to see how many nights you can last.

[![CI](https://github.com/cjber/duskward/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/duskward/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/duskward)](https://github.com/cjber/duskward/releases)

**Download on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/duskward)**

![A lit Duskward portal in a Duskslate frame at dusk, with lanterns beside a Duskslate path, a cherry tree behind and snowy mountains beyond](docs/screenshots/duskward-portal.png)

A lit Duskward portal in a Duskslate frame at dusk in the Overworld, with a Night Ember on show beside it.

## Step into the Gloam

The Duskward is not the Overworld. Its land is Gloam Turf, a cold blue-grey ground under a violet sky, with dark water and Dusk Motes drifting through the air. Duskblooms glow on the turf and only grow there, amethyst crowns the Duskslate Spires, and a Waystone, a ruined Duskslate platform holding a lit Dawn Lantern, marks a place to hold a night.

![A Waystone with a lit Dawn Lantern among glowing Duskblooms on Gloam Turf, with Duskslate Spires and a violet sky behind](docs/screenshots/duskward-waystone.png)

A Waystone on the Gloam at dusk, with Duskblooms underfoot and Spires on the horizon.

## Light a portal

Craft a Night Ember from an amethyst shard, flint and glowstone dust. Craft Duskslate from three obsidian and an amethyst shard, which makes four blocks. Build a rectangular Duskslate frame, 2 to 4 blocks wide and 3 to 5 blocks high inside, then right-click any frame block with the Night Ember and stand in the portal for about 3 seconds. The arrival platform is built on land near the centre of the dimension and has a return portal that takes you back where you came from. The Night Ember loses one durability each time you light a frame. A frame that will not light tells you in the action bar what it needs. Mining a side, top or bottom block of the frame puts the portal out, including the return portal, so keep a Night Ember with you to light it again.

![Night Ember frame hint above the hotbar with cobblestone in the opening](docs/screenshots/duskward-hint.png)

The Night Ember shows the frame dimensions when a block obstructs the opening.

## Build with Duskslate

Duskslate comes as blocks, stairs, slabs and walls, with crafting and stonecutter recipes. Mining it needs a diamond pickaxe.

![A Duskslate gatehouse in the Duskward at sunset, with a winding Duskslate path between lantern posts across Gloam Turf and glowing Duskblooms](docs/screenshots/duskward-duskslate.png)

A gatehouse of Duskslate blocks, stairs, slabs and walls on the Gloam at sunset, before night falls.

## Every night is worse

Each hostile you kill in survival or adventure takes ten seconds off the night for everyone in the Duskward, and the killer sees the time saved in the action bar. Hiding does not work: go 45 seconds of any night without a kill and a Duskwraith comes for you through the walls, then two, then three, one more every 45 seconds, and later nights send bigger groups, up to the night's mob cap. Killing them neither shortens the night nor calls them off: only hunting something else does. The sky keeps its usual schedule. Duskslate lines the caves beneath the turf. Underground, enemies can appear on nearby cave floors.

Nothing hostile spawns during the day, and dawn clears every mob left from the night. Each night you survive from dusk to dawn adds one to your streak, and a higher streak makes the next night worse: mobs spawn faster and in larger numbers, with more health and damage and better gear. Players who arrive after nightfall are not credited. If you disconnect while the server keeps running, you keep your streak but earn no credit for that night, even if you reconnect before dawn. Spectators do not trigger waves, and spending even one game tick in Spectator forfeits credit for that night while keeping previously completed nights. Leaving the dimension or dying resets the streak. Use `/duskward` or `/duskward status` to check your streak and personal best. Both commands show the current night during a Duskward encounter and the next night otherwise.

Duskward's own mobs carry the nights: Gloamhounds from night 2 and Duskwraiths from night 4 make up most of what spawns in waves. The usual mobs join as the streak grows: creepers on night 2, husks on night 3, witches on night 4, endermen on night 5, phantoms on night 6, blazes on night 7, pillagers on night 8, wither skeletons on night 9 and evokers on night 11. Waves keep at most three ranged mobs and three Duskwraiths near you at a time and send other mobs for the rest. A night bar shows the night number and how much of it is left; turn it off with `showBossBar`. Mobs sometimes drop an amethyst shard, more often on later nights. Waves need solid ground near you, so far out at sea only the Duskwraiths that hunt a hiding player come.

![Night 5 in the Duskward, with a Duskwraith and Gloamhounds in the lantern-lit yard of a Duskslate gatehouse](docs/screenshots/duskward-night.png)

Night 5 in the Duskward: a Duskwraith and Gloamhounds in the yard.

![A fight on night 5 with the night bar at the top, the time a kill saved in the action bar and the /duskward status reply in chat](docs/screenshots/duskward-hud.png)

The night bar, the time a kill takes off the night and the reply to `/duskward status`.

![Night 11 in the Duskward, with Duskwraiths and Gloamhounds around the return portal](docs/screenshots/duskward-escalation.png)

Night 11 at the return portal, where a longer streak brings Duskwraiths and Gloamhounds in numbers.

## Meet the Gloamhound and the Duskwraith

A Duskwraith is a hooded spectre that glides straight through blocks and walls to reach its target. Waves include them from night 4, and on any night they come for a player who stops hunting, in growing numbers. It is quick, scales with your streak like every other mob, and each hit it lands blinds you with Darkness for five seconds unless you stand in the ward of a charged Dawn Lantern. It drops up to two Dusk Essence, more with Looting.

From night 2 the Gloamhound hunts in the open. It is faster than you on foot and every bite slows you, so running from a pack does not work for long. It drops Dusk Essence too.

![A Duskwraith, a hooded spectre with glowing eyes, on a Duskslate path with another Duskwraith and Gloamhounds behind it](docs/screenshots/duskward-wraith.png)

A Duskwraith on night 6 with Gloamhounds close by.

## Hold the line with the Dawn Lantern

Craft a Dawn Lantern from a lantern, a block of Duskslate and two Dusk Essence. Right-click it with essence to charge it, up to 15 charges. A full lantern lasts about one night, burning one charge every 32 seconds of night. Right-click with an empty hand to read its charge. A lantern you mine keeps its charge.

A charged lantern glows and protects a 25 by 25 square centered on it by default. The ward reaches six blocks above and below the lantern. In a tall base, place lanterns on multiple floors. Duskward waves cannot spawn mobs inside the ward, but enemies can walk in and attack, and the ward does not hide you from a Duskwraith. Duskwraith hits cannot inflict Darkness while you stand inside.

![A charged Dawn Lantern on a Duskslate pillar in the Duskward night, with a Dusk Essence in a frame beside it and a Duskwraith standing nearby](docs/screenshots/duskward-lantern.png)

A charged Dawn Lantern on night 6, with Dusk Essence in a frame beside it and a Duskwraith standing nearby.

## Survive to dawn

Advancements cover entering the Duskward, lighting a portal, getting Duskslate, holding a Dawn Lantern and surviving 1, 7 and 14 nights.

![Sunrise over the return portal with the message confirming survival of night 1](docs/screenshots/duskward-dawn.png)

Dawn breaks over the return portal after the first night.

## Configuration

The mod writes `config/duskward.json` with defaults on first start and works without editing it. Edit the file and restart the game or server for changes to apply.

| Field | Default | Meaning |
|---|---|---|
| `portalWaitTicks` | 60 | Ticks standing in a portal before travelling. |
| `portalCooldownTicks` | 100 | Ticks before the same entity can use a portal again. |
| `killProgressTicks` | 200 | Night ticks saved per hostile kill, except the Duskwraiths sent for a player who hides. Set to 0 to disable. |
| `idleWraithTicks` | 900 | Night ticks a survival or adventure player can go without a kill before a Duskwraith comes for them, and between visits after that. Each visit brings one more than the last, up to the night's mob cap and always at least one. Set to 0 to disable. |
| `extraSpawnsPerCycle` | 1 | Extra spawn attempts per cycle, up to the configured limit. |
| `baseSpawnCap` | 12 | Nearby mob cap for waves on night 1. |
| `spawnCapPerNight` | 6 | Increase in the cap for each night survived. |
| `maxSpawnCap` | 80 | Highest cap a wave can use. |
| `maxNearbyRanged` | 3 | Skeletons, witches, blazes, pillagers and evokers near a player before waves stop sending more. Set to 0 to keep them out of waves. |
| `maxNearbyWraiths` | 3 | Duskwraiths near a player before waves stop sending more. Set to 0 to keep them out of waves; they still come for a player who hides. |
| `spawnCapRadius` | 48 | Blocks added to each side of the player's bounding box when counting mobs, including above and below. Also limits the vertical distance to a spawn site on the surface or underground. |
| `baseSpawnIntervalTicks` | 140 | Ticks between spawn cycles on night 1. |
| `spawnIntervalStepTicks` | 15 | Fewer ticks between cycles per night survived. |
| `minSpawnIntervalTicks` | 20 | Shortest spawn interval. |
| `maxSpawnsPerCycle` | 4 | Maximum spawn attempts per player in one wave. |
| `healthPerNight` | 0.05 | Added health multiplier per night. |
| `maxHealthMultiplier` | 4.0 | Health multiplier cap. |
| `damagePerNight` | 0.25 | Added attack damage per night. |
| `maxDamageBonus` | 6.0 | Attack damage bonus cap. |
| `speedPerNight` | 0.012 | Added movement speed per night. |
| `maxSpeedBonus` | 0.10 | Movement speed bonus cap. |
| `spawnMinRadius` | 12 | Closest spawn distance from the player. |
| `spawnMaxRadius` | 32 | Farthest spawn distance from the player. |
| `showBossBar` | true | Show the night boss bar. |
| `bonusDropBaseChance` | 0.08 | Chance of a bonus amethyst shard on night 1. |
| `bonusDropChancePerNight` | 0.04 | Added drop chance per night. |
| `bonusDropMaxChance` | 0.50 | Drop chance cap. |
| `lanternRadius` | 12 | Blocks the ward extends north, south, east and west from the lantern, including the corners. Its vertical reach stays at six blocks above and below. |
| `lanternTicksPerCharge` | 640 | Ticks between charge steps. A lantern only burns charge at night. |
| `essenceCharge` | 8 | Charge one Dusk Essence adds, out of 15. |
| `lanternWardsDarkness` | true | Prevents new Duskwraith hits from applying Darkness to players inside the ward. |

Before each wave, Duskward counts nearby Duskward mobs for each player, leaving out Duskwraiths sent for a player who hides. With 78 mobs and a cap of 80, the wave makes at most two spawn attempts for that player. Riders, summoned enemies and mobs moving into range can push the count above 80. The next wave skips that player if the count is still at or above the cap.

## Install

Put the Duskward jar that matches your exact Minecraft version and loader in the `mods` folder. For Fabric, install [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer and the matching [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api).

| Minecraft Java Edition | Loaders | Java |
| --- | --- | --- |
| 1.20.1 | Fabric or Forge | 17 |
| 1.21.1 | Fabric or NeoForge | 21 |
| 1.21.11 | Fabric or NeoForge | 21 |
| 26.3 | Fabric or NeoForge | 25 |
| 26.4 | Fabric | 25 |
| 26.4.1 | Fabric or NeoForge | 25 |

## Compatibility

- Works in singleplayer and on multiplayer servers. Install the mod on the server and on every client that joins it, because the block, item and dimension registry entries must match on both sides.
- Streaks and return points are saved per player and survive a save and reload.
- On Fabric 1.20.1, keep Fabric API installed if you remove Duskward. The world then loads without the mod's blocks and portals. With both removed, Minecraft cannot open the world until you install Fabric API again.
- The Duskward shares the Overworld day and night clock. Sleeping or running `/time` in the Overworld also changes the time in the Duskward. A bed in the Duskward sets your respawn point but cannot skip the night.
- Vanilla hostile spawning is disabled in the Duskward and replaced by the mod's spawner. Other mods that change monster spawning may conflict.

## Development

Run Gradle with Java 25. Install the Java version in the table for the game tests. Use the Minecraft version for shared unit tests and the loader plus version for a jar or a headless server. For example, to work on Forge 1.20.1, run

```sh
./gradlew --no-daemon :1.20.1:test
./gradlew --no-daemon :forge:1.20.1:build :forge:1.20.1:runGameTest
```

The mod jar is in `forge/versions/1.20.1/build/libs`. The shared source is in `src`. Loader entry points and metadata are in `fabric`, `forge` and `neoforge`. The gallery uses `scripts/capture.sh` on Fabric 1.20.1.

[Contributing](https://github.com/cjber/.github/blob/main/CONTRIBUTING.md) ·
[Security](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/duskward/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)
