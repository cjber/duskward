Duskward adds a separate dimension that is peaceful by day and grows more dangerous with every consecutive night you stay there. Build a Duskslate frame, light it with a Night Ember and see how many nights you can last.

The Duskward is a plains dimension under an Overworld sky. Nothing hostile spawns during the day, and dawn clears every mob left from the night. Each night you survive from dusk to dawn adds one to your streak, and a higher streak makes the next night worse: mobs spawn faster and in larger numbers, with more health and damage and better gear. Players who arrive after nightfall are not credited. Leaving the dimension or dying resets the streak, and `/duskward status` shows your streak, your best streak and the next night number.

New mobs join as the streak grows: creepers on night 2, husks on night 3, witches on night 4, endermen on night 5, phantoms on night 6, blazes on night 7, pillagers on night 8, wither skeletons on night 9 and evokers on night 11.

- A night bar shows the current night number and how much of the night is left. Turn it off with `showBossBar` in `config/duskward.json`.
- Duskward mobs sometimes drop an amethyst shard, more often on later nights up to a cap.
- Duskslate comes as blocks, stairs, slabs and walls, with crafting and stonecutter recipes. Mining Duskslate needs a diamond pickaxe.
- Advancements cover entering the Duskward, lighting a portal, getting Duskslate and surviving 1, 7 and 14 nights.

## Getting in

Craft a Night Ember from an amethyst shard, flint and glowstone dust. Craft Duskslate from three obsidian and an amethyst shard, which makes four blocks. Build a rectangular Duskslate frame, 2 to 4 blocks wide and 3 to 5 blocks high inside, then right-click any frame block with the Night Ember and step in. Stand in the portal for about 3 seconds to travel. The arrival platform has a return portal that takes you back where you came from. The Night Ember loses one durability each time you light a frame.

Spawn timings, caps, scaling, the night bar and bonus drops are all in `config/duskward.json`, which the mod writes with defaults on first start.

![A lit Duskward portal in a Duskslate frame with stairs, slabs and walls in the Overworld](https://raw.githubusercontent.com/cjber/duskward/main/docs/screenshots/duskward-portal.png)

A lit Duskward portal in the Overworld, framed with Duskslate blocks, walls, stairs, slabs and lanterns.

![Duskslate blocks, walls, stairs and slabs in a small build](https://raw.githubusercontent.com/cjber/duskward/main/docs/screenshots/duskward-duskslate.png)

Duskslate blocks, walls, stairs and slabs in a small build.

![Night 5 in the Duskward with hostile mobs, the night bar and chat showing the streak](https://raw.githubusercontent.com/cjber/duskward/main/docs/screenshots/duskward-night.png)

Night 5 in the Duskward, with hostile mobs, the night bar and `/duskward status` in chat.

![Night 11 in the Duskward with wither skeletons, blazes, pillagers, an evoker and a phantom](https://raw.githubusercontent.com/cjber/duskward/main/docs/screenshots/duskward-escalation.png)

Night 11 in the Duskward, with later mobs unlocked by a longer streak.

![Dawn in the Duskward after a survived night with the First Dawn advancement](https://raw.githubusercontent.com/cjber/duskward/main/docs/screenshots/duskward-dawn.png)

Dawn after surviving a night in the Duskward, with the First Dawn advancement.

## Compatibility

Needs Minecraft Java 1.20.1, Fabric Loader 0.20.1 or later, Fabric API and Java 17 or newer. Install the mod on the server and on every client that joins it. Works in singleplayer and multiplayer, and per-player streaks survive a save and reload. The Duskward shares the Overworld day and night clock. Vanilla hostile spawning is disabled in the Duskward and replaced by the mod's spawner, so other mods that change monster spawning may conflict.

The source is on [GitHub](https://github.com/cjber/duskward), and the mod was requested on [peon.gg](https://peon.gg/requests/25). It was written with help from AI coding agents and tested in the game.
