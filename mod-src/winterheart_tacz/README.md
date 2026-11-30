# Winterheart: TACZ Compat

**An add-on for the Winterheart modpack.** Makes [Timeless and Classics Zero](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) guns work in first person while [First-person Model](https://www.curseforge.com/minecraft/mc-mods/first-person-model) shows your body.

Forge 1.20.1 mod by soldierdonkey2.

## What it does

While a gun is on screen:

- TACZ's gun and arms are shown as they are without First-person Model, including the put-away animation.
- Your torso and legs stay visible, without a second pair of arms.

Everything else behaves as First-person Model does on its own, including a gun held in the offhand. There are no settings.

## Requirements

- Minecraft **1.20.1**
- Forge **47.x** or newer 1.20.1 builds
- Timeless and Classics Zero **1.1.8** or newer
- First-person Model **2.7.3** or newer

Client side only. An update to either mod that removes something this one hooks into stops the game from loading, with an error naming the hook.

## For developers

### Building

Requires JDK 17 (or 21 to run Gradle 8.8).

```
./gradlew build
```

The reobfuscated jar is written to `build/libs/` and copied into the instance's `mods/` folder, replacing any older `winterheart_tacz-*.jar`.

### Publishing to CurseForge

```
CURSEFORGE_TOKEN=your-token ./gradlew publishCurseForge
```

Set `curseforge_project_id` in `gradle.properties` first and bump `mod_version`. **Never commit the API token.** Release notes come from `CHANGELOG.md`.

## Credits and license

Made by **soldierdonkey2** for the Winterheart modpack. License: **All Rights Reserved**.
