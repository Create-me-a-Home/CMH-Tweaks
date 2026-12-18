# CMH Tweaks

Small client-side fixes for mods of the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack (Fabric, Minecraft 1.20.1):

- performance patches, such as skipping a second full resource reload at startup;
- Stellarity leather armour textures without CIT Resewn;
- model rotations at any angle, for resource packs made for newer Minecraft versions.

Each patch keeps the original mod's behaviour, and is skipped when that mod is absent.

## Supported mods

- **The Aether**, with **Tips**: avoids an unnecessary resource reload when the active pack list has not changed.
- **Gliders**: avoids searching accessory slots when the entity is on the ground or in water.
- **Immersive Panoramas**: keeps the vanilla background behind screens opened in a world, instead of a blur that flashes with Iris shaders. The title screen panorama is unchanged.
- **Stellarity**: displays its leather armour textures without CIT Resewn, including with Iris shaders.

Default shader settings: on the first launch, `config/cmh_tweaks/shaderpacks/*.txt` files are copied to `shaderpacks/` when the player has no settings for that shader pack yet. Settings changed in game are never overwritten.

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
