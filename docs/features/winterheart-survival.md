# winterheart-survival

The Forge mod `winterheart_survival`, which holds five survival mechanics. This doc covers the shared parts: startup, dependencies and config loading. Each mechanic has its own doc.

| Mechanic | Class | Doc |
| --- | --- | --- |
| Stalkers despawn when everyone is sane | `sanity/SanityDespawn` | [sanity](sanity.md) |
| Seppuku animation at low sanity | `sanity/SeppukuTrigger` | [seppuku](seppuku.md) |
| Iron base under a beacon | `world/BeaconBase` | [beacon-base](beacon-base.md) |
| Damaged limbs drift in health | `limb/LimbPoising` | [limb-poisoning](limb-poisoning.md) |
| Effects from nearby blocks | `proximity/Proximity` | [proximity-effects](proximity-effects.md) |

## Files

- `mod-src/winterheart_survival/src/main/java/io/github/soldierdonkey2/winterheart_survival/WinterheartSurvival.java`: `@Mod` entry point.
- `mod-src/winterheart_survival/src/main/java/io/github/soldierdonkey2/winterheart_survival/JsonConfig.java`: datapack JSON that is re-read on `/reload`.
- `mod-src/winterheart_survival/src/main/resources/META-INF/mods.toml`: dependencies.
- `mod-src/winterheart_survival/build.gradle`, `mod-src/winterheart_survival/gradle.properties`: build, version, metadata.
- `mod-src/winterheart_survival/README.md`, `mod-src/winterheart_survival/CHANGELOG.md`: for its CurseForge page.
- `mods/winterheart_survival-1.0.0.jar`: built jar.

The mechanics' own classes and data are listed in their docs.

## How it works

- **Startup.** The constructor registers each mechanic's class on the Forge event bus, calls `LimbPoising.init()`, and adds the two config files as reload listeners. It then logs `winterheart_survival loaded`.
- **Config.** `JsonConfig` reads one file from the loaded datapacks. If the file is missing or isn't valid JSON, it logs `could not read <file>` and keeps the current values. A missing key gets the default in the code. After a good read it logs `loaded <file>`.
- **Dependencies.** `winterheart` ([winterheart-core](winterheart-core.md)), `winterheart_guides` ([guides](guides.md)) and `winterheart_hud` ([survival-hud](survival-hud.md)) are mandatory and load first. The build compiles against their `build/classes/java/main` folders, so build those three before this one.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| all | `datapacks/winterheart_survival/data/winterheart/limb_poising/config.json` | see [limb-poisoning](limb-poisoning.md#config--tunables) | Limb poising |
| all | `datapacks/winterheart_survival/data/winterheart/proximity/rules.json` | see [proximity-effects](proximity-effects.md#config--tunables) | Proximity effects |

The sanity thresholds are constants in the code.

## Changes

- 2026-12-29: Wrote this doc. No change to the mod.

## Gotchas

- The mod and the datapack `datapacks/winterheart_survival/` share a name. The datapack also holds data this mod doesn't read ([survival-data](survival-data.md)).
- The code and data say "poising" (`limb_poising`); the feature name is `limb-poisoning`.
