# Carcasses

Animals leave carcasses that can be hung, bled and cut up for their meat.

Forge 1.20.1 mod by soldierdonkey2.

## What it does

Nothing yet: this is an early prototype without gameplay. The cow comes first.

## Requirements

- Minecraft **1.20.1**
- Forge **47.x** or newer 1.20.1 builds

## For developers

### Building

Requires JDK 17 (or 21 to run Gradle 8.8).

```
./gradlew build
```

The reobfuscated jar is written to `build/libs/`. In a checkout at `mod-src/carcasses/` inside a modpack instance, it is also copied into the instance's `mods/` folder, replacing any older `carcasses-*.jar`.

### Publishing to CurseForge

```
CURSEFORGE_TOKEN=your-token ./gradlew publishCurseForge
```

Set `curseforge_project_id` in `gradle.properties` first and bump `mod_version`. **Never commit the API token.** Release notes come from `CHANGELOG.md`.

## Credits and license

Made by **soldierdonkey2**. License: **[MIT](LICENSE)**.
