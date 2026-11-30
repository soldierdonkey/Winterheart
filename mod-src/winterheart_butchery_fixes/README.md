# Winterheart: Butchery Fixes

**An add-on for the Winterheart modpack.** Fixes bleeding and salt making in Butchery.

Forge 1.20.1 mod by soldierdonkey2.

## What it does

- All cat colours, blue axolotls, brown horses and piglin brutes can be bled.
- Cats can be butchered on the hook once drained.
- A rabbit gives 250 mB of blood instead of filling the whole blood grate.
- A salt basin that misses a check (rain, snow, night or a covered sky) tries again instead of stalling.

## Requirements

- Minecraft **1.20.1**
- Forge **47.x** or newer 1.20.1 builds
- **Butchery 5.3.1** exactly

## For developers

### Building

Requires JDK 17 (or 21 to run Gradle 8.8).

```
./gradlew build
```

The reobfuscated jar is written to `build/libs/` and copied into the instance's `mods/` folder, replacing any older `winterheart_butchery_fixes-*.jar`.

### Publishing to CurseForge

```
CURSEFORGE_TOKEN=your-token ./gradlew publishCurseForge
```

Set `curseforge_project_id` in `gradle.properties` first and bump `mod_version`. **Never commit the API token.** Release notes come from `CHANGELOG.md`.

## Credits and license

Made by **soldierdonkey2** for the Winterheart modpack. License: **All Rights Reserved**.
