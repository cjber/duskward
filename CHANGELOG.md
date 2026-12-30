# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form.

## [Unreleased]

## [1.3.0] - 2026-12-30

- Use Fabric or Forge for Minecraft 1.20.1, and Fabric or NeoForge for 1.21.1, 1.21.11, 26.3 and 26.4.1. Minecraft 26.4 requires Fabric.
- Upgrading an existing world to Minecraft 26.x keeps your Duskward streaks, return points and arrival platform.
- On Forge and NeoForge, kills still shorten the night when another mod cancels loot. Cancelled drops no longer leave a bonus shard.

## [1.2.0] - 2026-12-29

### Added

- Using a Night Ember on a Duskslate frame that will not light shows what the frame needs in the action bar, without spending durability.

## [1.1.0] - 2026-12-25

### Changed

- Portals form one thin pane. Rising chimes and gathering sparks signal the transfer.
- New Gloam terrain has amethyst spires and Duskslate beneath the turf and along cave surfaces.
- Each hostile you kill takes ten seconds off the Duskward night. Waves start at two enemies instead of one, and the default first-night cap rises from eight to twelve. An existing `config/duskward.json` keeps its saved cap, so set `baseSpawnCap` to 12 there to get the higher one.
- Duskwraiths glide straight through blocks to reach you, so a sealed shelter no longer hides you or keeps them out. They cannot hit you from the other side of a wall.
- Go 45 seconds of any night without a kill and a Duskwraith comes for you, then two, then three, one more every 45 seconds, and later nights send bigger groups, up to the night's mob cap. Killing them neither shortens the night nor calls them off: only hunting something else does. Set `idleWraithTicks` to change the wait, or to 0 to turn it off.
- Each night adds 5% to mob health instead of 15%, and 0.25 attack damage instead of 0.5, so late nights bring more kills. An existing `config/duskward.json` keeps its saved values: set `healthPerNight` to 0.05 and `damagePerNight` to 0.25 there to get the change.
- Waves keep at most three ranged mobs and three Duskwraiths near a player at a time and send other mobs for the rest. Change the limits with `maxNearbyRanged` and `maxNearbyWraiths`.
- Enemies hunt at your elevation in caves. Duskblooms now need Gloam Turf to grow.

### Added

- `/duskward` also shows your streak and best streak, matching `/duskward status`.
- A Dawn Lantern item's tooltip shows its charge, including zero on plain lanterns.
- Amethyst shards unlock the portal recipes, Duskslate unlocks its building variants and Dusk Essence unlocks the Dawn Lantern.
- The action bar shows time saved by hostile kills, including the total for a sweeping hit.
- Dying in the Duskward tells you that your streak ended.

### Fixed

- New worlds build the arrival platform on land near the centre of the Duskward, inside the world border, instead of always at the centre, which could be open sea. Platforms in existing worlds stay where they are.
- A bed in the Duskward sets your respawn point but cannot skip the night, and trying to sleep there now says so.
- The README and store page now say to keep Fabric API installed when you remove Duskward, because Minecraft cannot open the world with both removed until you install Fabric API again.
- Mining a side, top or bottom block of a portal frame now puts out the portal instead of leaving portal blocks you cannot remove. This includes the return portal in the Duskward. Repair the frame and use a Night Ember to light it again.
- Entering the Duskward rebuilds a broken return portal in full and drops any blocks you left in its way instead of deleting them.
- New Waystones have a solid floor on slopes. Their Dawn Lanterns now use charge at night.
- Dying as dawn breaks no longer counts as surviving that night.
- A mined Dawn Lantern keeps its charge when you place it again. Lanterns burn their charges on a shared clock, so moving one does not put off its next burn.
- Duskslate walls connect to each other and to vanilla walls.
- Data packs can match Duskslate slabs, stairs and walls through the standard block and item tags.
- Charged Dawn Lanterns stop new Duskwraith hits from blinding you inside their light.
- Spectators do not trigger waves, and spending even one game tick in Spectator forfeits credit for that night while keeping previously completed nights.
- If you disconnect while the server keeps running, you keep your streak but earn no credit for that night, even if you reconnect before dawn.
- Portals space out simultaneous arrivals and return you to solid ground, leaving you where you are when no safe spot exists.
- `/duskward status` shows the current night instead of the next night while a Duskward night is under way.
- Blocked portals prompt you to check the floor and headroom on the other side.
- Leaving the Duskward after a single night says your streak of one night is over.
- The Duskward entry message fits one line and no longer overlaps the action bar during early dawn.
- Loading a Duskward chunk with enemies during the day no longer crashes the server.
- Peaceful difficulty stops Duskward waves from spawning enemies.
- Corrected the guide to show how far a Dawn Lantern protects the floors above and below it.

## [1.0.0] - 2026-12-19

### Added

- Added the Duskwraith, a hooded spectre from night 4 whose hits blind you with Darkness. It drops Dusk Essence.
- Added Dusk Essence and the Dawn Lantern. Charge a lantern with essence and no Duskward mob spawns within 12 blocks while it burns through the night.
- Added the Keep the Dark Out advancement and the `lanternRadius`, `lanternTicksPerCharge` and `essenceCharge` settings.
- Redrew the icon from the Dawn Lantern.
- Gave the Duskward dimension its own look: the Gloam biome with a violet sky, grey-violet fog, dark water and drifting Dusk Motes, and Gloam Turf in place of grass.
- Added Duskbloom, a glowing flower that grows only on Gloam Turf.
- Added Waystones, ruined duskslate platforms holding a lit Dawn Lantern, and duskslate Spires that rise from the Gloam.
- A charged Dawn Lantern now gives off Dusk Motes instead of End Rod sparks.
- Added the Gloamhound, a fast hound from night 2 whose bite slows you. It drops Dusk Essence.

### Changed

- The mod icon is drawn larger, so it is easier to make out in mod lists.
- Duskward mobs, the Duskwraith and Gloamhound, now make up most of each night's spawns.

### Removed

- The mod jar no longer contains the screenshot tool used to make the store images.

## [0.3.0] - 2026-12-17

### Added

- `/duskward status` now also shows your best streak. It is kept when a streak resets and is saved with the world.

### Changed

- The Duskward portal has a new animated pixel-art texture.
- The mod has a new pixel-art icon.

## [0.2.0] - 2026-12-17

### Added

- Duskslate stairs, slabs and walls, with crafting, stonecutting and loot tables.
- Phantoms from night 6, pillagers from night 8 and evokers from night 11 join the escalating nights.
- A night boss bar showing the current night and how much of the night remains, with a `showBossBar` config option.
- Advancements for entering the Duskward, lighting a portal, getting Duskslate and surviving 1, 7 and 14 nights.
- Duskward mobs can drop amethyst shards, with config options for the base chance, chance per night and cap.
- Scripted capture mode and `scripts/capture.sh` to rebuild the screenshot gallery from a fixed seed world on Xvfb.

### Changed

- Renamed the mod from Nightward to Duskward to avoid a name clash with another published project. The mod id, block, item and dimension ids, and the command are now `duskward`, so worlds from 0.1.0 lose the Nightward blocks and dimension. `config/nightward.json` is moved to `config/duskward.json` on first launch.

## [0.1.0] - 2026-12-15

### Added

- The Nightward dimension: plains terrain under an overworld sky, with peaceful days and no hostile spawns while the sun is up.
- Night escalation: each night survived in the Nightward raises your streak and makes the next night deadlier with faster spawns, more mobs, tougher stats, better gear and new mob types.
- The streak resets when you leave the Nightward or die.
- Duskslate frame blocks, lit with a Night Ember into a Nightward portal, and a return portal on the arrival platform.
- `/nightward status` shows your streak and the next night number.
- `config/nightward.json` for timings, spawn caps and escalation strength.
