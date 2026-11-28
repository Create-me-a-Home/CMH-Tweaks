# CMH Tweaks

Small client-side fixes for mods of the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack (Fabric, Minecraft 1.20.1):

- performance patches, such as skipping a second full resource reload at startup;
- Stellarity leather armour textures without CIT Resewn;
- model rotations at any angle, for resource packs made for newer Minecraft versions.

Each patch keeps the original mod's behaviour, and is skipped when that mod is absent.

## Building

Requires Java 17.

```
./gradlew build
```

The jar is written to `build/libs/`.

## AI notice

This project is developed with the help of AI coding assistants (Claude, Codex, Mistral). They help write and review the code, scripts, configuration and documentation, under Peyrlac's direction: Peyrlac decides what is made, tests it and validates every change before it is released. The design and the artistic direction are Peyrlac's.

## License

GNU GPL v3, see [LICENSE](LICENSE), with additional terms in [NOTICE](NOTICE): forks must keep the credit and a link to the original, be marked as modified, and never be presented as someone else's work. Made by Peyrlac for the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack.
