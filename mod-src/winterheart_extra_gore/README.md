# Winterheart: Extra Gore

**An add-on for the Winterheart modpack.** Redraws Butchery's player corpse with ragged stumps, an open torso and removable organs.

Forge 1.20.1 mod by soldierdonkey2.

## What it does

- The player corpse is drawn from its owner's skin, sitting on the floor or hanging from a hook as in Butchery.
- A removed head, arm or leg leaves a ragged stump with a jutting bone.
- The chest opens to snapped ribs and the heart; the belly opens to the liver, stomach and intestines.
- Operators can set a corpse's missing parts with a command (temporary, until there is a tool for it):
  `/extragore set <x y z> <part>...` (or `none`), `/extragore get <x y z>`, `/extragore clear <x y z>`.
  Parts: `head`, `left_arm`, `right_arm`, `left_leg`, `right_leg`, `chest_skin`, `heart`, `stomach`, `liver`,
  `intestines`, `torso`.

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

The reobfuscated jar is written to `build/libs/` and copied into the instance's `mods/` folder, replacing any older `winterheart_extra_gore-*.jar`. The gore textures are generated: run `python3 python/butchery_articulation/gen_gore_textures.py` from the instance root after changing the script.

### Publishing to CurseForge

```
CURSEFORGE_TOKEN=your-token ./gradlew publishCurseForge
```

Set `curseforge_project_id` in `gradle.properties` first and bump `mod_version`. **Never commit the API token.** Release notes come from `CHANGELOG.md`.

## Credits and license

Made by **soldierdonkey2** for the Winterheart modpack. License: **All Rights Reserved**. Contains no code, models or textures from Butchery.
