# CMH Tweaks

Small client-side fixes for mods of the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack (Fabric, Minecraft 1.20.1):

- performance patches, such as skipping a second full resource reload at startup;
- Stellarity leather armour textures without CIT Resewn;
- model rotations at any angle, for resource packs made for newer Minecraft versions;
- icon packs made for Xaero's Minimap, shown on Ember's Atlas;
- Create stations as Ember's Atlas markers;
- a fade from the loading screen into the world when joining;
- less work right after joining a world, with Weather Glass and Interactive Foliage.

Each patch keeps the original mod's behaviour, and is skipped when that mod is absent.

## Supported mods

- **The Aether**, with **Tips**: avoids an unnecessary resource reload when the active pack list has not changed.
- **Accessories** 1.0.0-beta.49: remembers which slots each item fits, from its tags, until the server sends new tags (join, `/reload`). Accessories asked again for every slot each time an item's tooltip was built, so for every slot of every item EMI indexes when it loads its search. Tooltips and slots stay the same, accessories included. Other versions are left alone.
- **EMI** (off by default): with `holdUntilEmiLoaded=true`, "Loading terrain" also waits for EMI to finish loading, within the same 15-second limit, so its memory clean-ups happen behind the loading screen rather than in the world.
- **Gliders**: avoids searching accessory slots when the entity is on the ground or in water, and for updraft particles of blocks that make no updraft.
- **Interactive Foliage** 2.3 (compatibility and performance): from the join until 30 seconds after the entry fade, its foliage work gets at most 4 ms per frame, its own minimum. Otherwise it takes a quarter of each frame, up to 16 ms when frames are slow, which kept the first seconds in the world slow. Nearby plants may start waving a few seconds later. Other versions are left alone, and nothing of Interactive Foliage is copied or shipped.
- **TCLayer** 3.8.1-beta.14: compiles once the pattern it uses to read Trinkets slot group names, instead of on every call, with the same result. It runs for every check of an accessory tag, so millions of times while EMI loads. Other versions are left alone.
- **Weather Glass**: remembers for the whole session which blocks are full cubes. Weather Glass checks every modded block while the resources load, then again 2 seconds after each join. After a join, each check made ModernFix rebuild the block's shape cache, where MoreCulling asks for its model, which froze the game for up to 30 seconds. The answer comes from the block's collision shape, which resource packs do not change, so the answers found while the resources load serve every later check. A mod that changes its collision shapes without a restart keeps its old answer until the game restarts; `weatherGlassShapeCache=false` turns this off.
- **Immersive Panoramas**: keeps the vanilla background behind screens opened in a world, instead of a blur that flashes with Iris shaders. The title screen panorama is unchanged.
- **Create**, with **Ember's Atlas**: each named Create station becomes a marker in the "Create stations" group (Ember's Atlas client API), checked every 5 seconds and refreshed when stations are added, renamed or removed, and on joining a world. Tracks and trains are not drawn: Ember's Atlas has no API for that. The markers are the player's own, so they stay if CMH Tweaks is removed; delete the group in Ember's Atlas to remove them.
- **Ember's Atlas**: reads the mob icons of resource packs made for Xaero's Minimap (`assets/xaerominimap/entity/icon/`), and serves each one where Ember's Atlas looks for a custom icon (`assets/<namespace>/textures/radar/<mob>.png`). Nothing is written to disk: the icons follow the resource pack list and its order. A mob keeps its automatic face when its Xaero icon is drawn from the 3D model or changes with the variant (Ember's Atlas has no per-variant icon).
- **Stellarity**: displays its leather armour textures without CIT Resewn, including with Iris shaders.

Default shader settings: on the first launch, `config/cmh_tweaks/shaderpacks/*.txt` files are copied to `shaderpacks/` when the player has no settings for that shader pack yet. Settings changed in game are never overwritten.

Switches: `config/cmh_tweaks/tweaks.properties`, written on the first launch, has one `true` or `false` line for each tweak above that can be turned off: `weatherGlassShapeCache`, `foliageJoinBudget`, `holdUntilEmiLoaded`, `tclayerRegexFix` and `accessoriesSlotCache`. Restart the game after a change.

Entry fade: on the first world of a connection, "Loading terrain" stays until the terrain around the player is built: Sodium has no section left to build and the chunks within 3 of the player have arrived (fewer when the view distance is shorter), for half a second, 15 seconds past vanilla's close at most. That limit is checked on game ticks: when another mod freezes the game right after the join, the screen stays until the game runs again. With Immersive Panoramas, the connection screens keep its panorama. When you rejoin the world you left last, the panorama then turns in 1.2 seconds to where you look, the short way round. Last, the image fades into the world, HUD included, in one second. Portals, respawns and dimension changes keep the vanilla cut. The fade is off when Smooth Loading Screen is installed, which has its own transition.

The model-rotation patch also supports resource packs that use angles outside the vanilla 1.20.1 limits; it is not specific to a mod.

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
