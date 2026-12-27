# Changelog

## 1.2.2

- A second key to open the command line: *Open Command (second key)*, in the Multiplayer category of the controls, on "/" by default. The modpack can then put vanilla *Open Command* on the key that types ":" on AZERTY keyboards while QWERTY keeps "/". Unbind it to turn it off.
- Keybind Atlas: a category whose name is a CMH Tweaks language key (`cmh.kc.*`) shows its name in the game language (English, French, Spanish), and Keybind Atlas keeps saving the key, so the name follows a later change of language. Other category names do not change.
- Keybind Atlas: on the first launch, a French or Belgian AZERTY keyboard is recognised and drawn instead of US QWERTY. This happens once, and a layout already set in `keybindatlas-client.toml` is never replaced.
- UniLib 1.2.1, the library of CraftPresence: language files written in compact JSON, with no space after the colon, are read correctly, and an empty value no longer stops the reading. A value UniLib cannot cut, such as a list or a value on the next line, is read as empty instead. The log says « UniLib translation fix active » once the fix runs. Until now, CraftPresence showed the translation keys of the Discord status instead of their text.
- Biome Particle Weather 5.2.4: in single player, lightning no longer creates its particles from the server thread. Neruina suspended the lightning bolt each time. The particles still show, created by the client.

## 1.2.1

- Tips 12.1: the tips of loading screens show at the top left instead of the bottom left. A new switch, `tipsTopLeft`, turns this off.
- `tweaks.properties`: a file written by an older version gets the switches it lacks, each with its comment and on by default. The lines already there do not change.

## 1.2.0

- Joining a world or server: "Loading terrain" now stays until the terrain around the player is built, 15 seconds more at most, so the chunks are no longer seen loading under the fade. With Immersive Panoramas, the connection screens keep its panorama instead of the dirt background; back in the world you left last, the panorama turns to where you look before fading into the world.
- Weather Glass: the check it runs on every modded block 2 seconds after each join no longer prepares every block model again. The full-cube answers found while the resources load are kept for the session: they come from collision shapes, which resource packs do not change. With MoreCulling and ModernFix, this check froze the game for about 30 seconds after joining; in the modpack, it now takes about 60 ms.
- TCLayer 3.8.1-beta.14: the pattern that reads Trinkets slot group names is compiled once instead of on every check of an accessory tag, with the same result. While EMI reloads after a join, these checks ran millions of times: in the modpack, they now make about 2.8 GB fewer short-lived allocations. With this and the Weather Glass fix, EMI now finishes reloading in about 70 seconds instead of 110.
- New `config/cmh_tweaks/tweaks.properties`, with one switch for each of these two tweaks.

## 1.1.0

- Gliders: updraft particles first check that the block makes updrafts (fire, magma, campfires) before looking for a glider in the Curios, Trinkets and Accessories slots. When the player is in the air, these searches ran for every animated block nearby and took about 4 % of the render thread; the 1.0.0 fix only covered the player on the ground or in water.
- Ember's Atlas: resource packs of icons made for Xaero's Minimap (Icon Xaero's, Xaero's Naturalist Icons, CMH Minimap Icons...) now show their icons on Ember's Atlas, with no conversion. Icons drawn from the 3D model or that change with the variant are left to Ember's Atlas, which cuts those faces from the mob's own texture.
- Create and Ember's Atlas: Create stations show as markers in a "Create stations" group, on the map, the minimap and as waypoints. They follow renamed and removed stations. Create draws its train map only on Xaero's World Map, JourneyMap and FTB Chunks, and Ember's Atlas has no way yet to draw tracks or trains, so only stations are shown.
- Joining a world or server: the last image of the loading screen fades into the world in one second, instead of cutting to it. Only on joining, not through portals or on respawn, and not when Smooth Loading Screen is installed.

## 1.0.1

- Immersive Panoramas: screens opened in a world (inventory, chests...) keep the vanilla background instead of a blur that flashed behind them with Iris shaders. The title screen panorama is unchanged.
- Default shader settings: `config/cmh_tweaks/shaderpacks/*.txt` files are copied to `shaderpacks/` on the first launch, without overwriting settings changed in game.

## 1.0.0

- First release: small client-side fixes for mods of the Create Me a Home modpack.
