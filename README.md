# ![CMH Tweaks](docs/images/title.png)

Small client-side fixes for mods of the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack (Fabric, Minecraft 1.20.1):

- performance patches, such as skipping a second full resource reload at startup;
- Stellarity leather armour textures without CIT Resewn;
- model rotations at any angle, for resource packs made for newer Minecraft versions;
- icon packs made for Xaero's Minimap, shown on Ember's Atlas;
- Create stations as Ember's Atlas markers;
- a fade from the loading screen into the world when joining;
- less work right after joining a world, with Weather Glass and TCLayer;
- loading-screen tips at the top left;
- a second key to open the command line, on "/" by default;
- Keybind Atlas categories named in the game language, and a French or Belgian AZERTY keyboard recognised on the first launch;
- CraftPresence translations read in full by UniLib;
- Biome Particle Weather lightning particles created on the client only.

Each patch keeps the original mod's behaviour, and is skipped when that mod is absent.

## Supported mods

- **The Aether**, with **Tips**: avoids an unnecessary resource reload when the active pack list has not changed.
- **Gliders**: avoids searching accessory slots when the entity is on the ground or in water, and for updraft particles of blocks that make no updraft.
- **TCLayer** 3.8.1-beta.14: compiles once the pattern it uses to read Trinkets slot group names, instead of on every call, with the same result. It runs for every check of an accessory tag, so millions of times while EMI loads: in the modpack, about 2.8 GB fewer short-lived allocations each time EMI reloads. Other versions are left alone.
- **Tips** 12.1: shows the tips of loading screens at the top left instead of the bottom left, with the same width and text. Tips places them from the screen height, so CMH Tweaks hands it the height that puts the tip 10 pixels from the top. Other versions are left alone; `tipsTopLeft=false` turns this off.
- **Weather Glass**: remembers for the whole session which blocks are full cubes. Weather Glass checks every modded block while the resources load, then again 2 seconds after each join. After a join, each check made ModernFix rebuild the block's shape cache, where MoreCulling asks for its model, which froze the game for about 30 seconds; in the modpack, that check now takes about 60 ms. The answer comes from the block's collision shape, which resource packs do not change, so the answers found while the resources load serve every later check. A mod that changes its collision shapes without a restart keeps its old answer until the game restarts; `weatherGlassShapeCache=false` turns this off.
- **Immersive Panoramas**: keeps the vanilla background behind screens opened in a world, instead of a blur that flashes with Iris shaders. The title screen panorama is unchanged.
- **Create**, with **Ember's Atlas**: each named Create station becomes a marker in the "Create stations" group (Ember's Atlas client API), checked every 5 seconds and refreshed when stations are added, renamed or removed, and on joining a world. Tracks and trains are not drawn: Ember's Atlas has no API for that. The markers are the player's own, so they stay if CMH Tweaks is removed; delete the group in Ember's Atlas to remove them.
- **Ember's Atlas**: reads the mob icons of resource packs made for Xaero's Minimap (`assets/xaerominimap/entity/icon/`), and serves each one where Ember's Atlas looks for a custom icon (`assets/<namespace>/textures/radar/<mob>.png`). Nothing is written to disk: the icons follow the resource pack list and its order. A mob keeps its automatic face when its Xaero icon is drawn from the 3D model or changes with the variant (Ember's Atlas has no per-variant icon).
- **Stellarity**: displays its leather armour textures without CIT Resewn, including with Iris shaders.
- **Keybind Atlas** 3.0.0: a category named with a CMH Tweaks language key (`cmh.kc.*`, listed in [the language files](src/main/resources/assets/cmh_tweaks/lang/)) shows the name in the game language, and Keybind Atlas still saves the key. On the first launch, the keyboard it draws follows the player's: French AZERTY when the keys at the Q, W and / places of QWERTY type "a", "z" and "!", Belgian AZERTY with "=" in place of "!"; any other keyboard keeps US QWERTY. This runs once (`config/cmh_tweaks/keybindatlas-layout.txt` records the result) and keeps a layout already set in `keybindatlas-client.toml`.
- **UniLib** 1.2.1, with **CraftPresence**: UniLib reads language files line by line and expects a space after the colon. CMH Tweaks also reads a value written in compact JSON (`"key":"value"`), including an empty one, which used to stop the reading. A value it cannot cut (a list, a number, a value on the next line) is read as empty, so one odd file never stops the reading. `latest.log` shows « UniLib translation fix active » once the fix runs. CraftPresence then finds the translations of its Discord status instead of showing their keys.
- **Biome Particle Weather** 5.2.4: it creates lightning particles at the end of each lightning tick, on the server thread too in single player, where client particles cannot be made. Neruina then suspended the lightning bolt. CMH Tweaks skips only the server-side call, so the client still shows the particles.

Second command key: *Open Command (second key)*, in the Multiplayer category of the controls, opens the command line like vanilla *Open Command*, on "/" by default. Minecraft 1.20.1 gives each action one key: the modpack moves vanilla *Open Command* to the key that types ":" on French and Belgian AZERTY keyboards ("." on QWERTY), and this second action keeps "/" for QWERTY. Unbind it in the controls to turn it off.

Default shader settings: on the first launch, `config/cmh_tweaks/shaderpacks/*.txt` files are copied to `shaderpacks/` when the player has no settings for that shader pack yet. Settings changed in game are never overwritten.

Switches: `config/cmh_tweaks/tweaks.properties`, written on the first launch, has one `true` or `false` line for each tweak above that can be turned off: `weatherGlassShapeCache`, `tclayerRegexFix` and `tipsTopLeft`. Restart the game after a change. When a new version adds a switch, it is added at the end of the file, on by default, and the other lines are kept.

Entry fade: on the first world of a connection, "Loading terrain" stays until the terrain around the player is built: Sodium has no section left to build and the chunks within 3 of the player have arrived (fewer when the view distance is shorter), for half a second, 15 seconds past vanilla's close at most. That limit is checked on game ticks: when another mod freezes the game right after the join, the screen stays until the game runs again. With Immersive Panoramas, the connection screens keep its panorama. When you rejoin the world you left last, the panorama then turns in 1.2 seconds to where you look, the short way round. Last, the image fades into the world, HUD included, in one second. Portals, respawns and dimension changes keep the vanilla cut. The fade is off when Smooth Loading Screen is installed, which has its own transition.

The model-rotation patch also supports resource packs that use angles outside the vanilla 1.20.1 limits; it is not specific to a mod.

## Works well with

- **Ember's Atlas** ([Modrinth](https://modrinth.com/mod/embers-atlas)): for Create stations as map markers, and the mob icons of resource packs made for Xaero's Minimap.
- **Immersive Panoramas** ([Modrinth](https://modrinth.com/mod/immersive-panoramas), [GitHub](https://github.com/ersidev/ImmersivePanoramas)): for its panorama behind the connection screens, turned to where you look when you rejoin a world.
- **Keybind Atlas** ([Modrinth](https://modrinth.com/mod/keybind-atlas)): for categories named in the game language, and French or Belgian AZERTY keyboards recognised on the first launch.
- **Tips** ([Modrinth](https://modrinth.com/mod/tips), [GitHub](https://github.com/Darkhax-Minecraft/Tips)): for loading-screen tips at the top left.
- **Stellarity** ([Modrinth](https://modrinth.com/mod/stellarity), [GitHub](https://github.com/Prismatic-Shards/Stellarity)): for its leather armour textures without CIT Resewn.

## Building

Requires Java 17.

```
./gradlew build
```

The jar is written to `build/libs/`.

## AI notice

Across Create Me a Home, AI assistants were first used only for automation: the build, release and test scripts, and the checks run before each release. Their role has since grown to speed up development.

This project is written with AI coding assistants, mainly Claude (Anthropic): the Java code, the build, release and test scripts, and the text of this README and of the Modrinth page.

It stays human-curated: Peyrlac decides what is made and how it looks, tests every change in game and validates it before release. The design and the artistic direction are Peyrlac's.

## License

GNU GPL v3, see [LICENSE](LICENSE), with additional terms in [NOTICE](NOTICE): forks must keep the credit and a link to the original, be marked as modified, and never be presented as someone else's work. Made by Peyrlac for the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack.

Weather Glass is by DuffoPuffo, under the PolyForm Shield 1.0.0 licence; CMH Tweaks ships none of its code. Required Notice: Copyright (c) 2026 DuffoPuffo (https://www.curseforge.com/minecraft/mc-mods/weather-glass)

TCLayer (Trinkets Compat Layer for Accessories) is by Blodhgarm (Dragon-Seeker), under the MIT licence; CMH Tweaks ships none of its code.

Keybind Atlas is under the MIT licence; CMH Tweaks ships none of its code.

UniLib is by CDAGaming, under the MIT licence; CMH Tweaks ships none of its code.

Biome Particle Weather is by shadowmaster435, under the MPL-2.0 licence given on its Modrinth page; CMH Tweaks ships none of its code.

Tips is by Darkhax, under the LGPL 2.1; CMH Tweaks ships none of its code.
