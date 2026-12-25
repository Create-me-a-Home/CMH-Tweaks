# Changelog

## Unreleased

- Weather Glass: the check it runs on every modded block 2 seconds after each join no longer prepares every block model again. The full-cube answers are kept for the session and forgotten when the models reload (F3+T, resource pack change). With MoreCulling and ModernFix, this check froze the game for up to 30 seconds after joining.
- Interactive Foliage 2.3: from the join until 30 seconds after the entry fade, its foliage work gets at most 4 ms per frame instead of up to 16 ms.
- EMI: a new switch, `holdUntilEmiLoaded` (off by default), keeps "Loading terrain" until EMI has finished loading, 15 seconds more at most.
- New `config/cmh_tweaks/tweaks.properties`, with one switch for each of these tweaks.

## 1.1.1

- Joining a world or server: "Loading terrain" now stays until the terrain around the player is built, 15 seconds more at most, so the chunks are no longer seen loading under the fade. With Immersive Panoramas, the connection screens keep its panorama instead of the dirt background; back in the world you left last, the panorama turns to where you look before fading into the world.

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
