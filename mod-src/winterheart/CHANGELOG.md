# Changelog

## Unreleased

### Added
- Single-player command listener for run-pack (`--send`/`--console`/`--run`) on 127.0.0.1. Off unless the game was started with `WINTERHEART_RCON`.
- `/winterheart sanity on|off|query` and `/winterheart mob_spawns on|off|query`, for testing without sanity effects or mobs the tester didn't spawn. Both are on whenever a world loads.

### Changed
- Refuses to load on a dedicated server: the pack is singleplayer only.

## 1.0.0 - First release

Minecraft 1.20.1, Forge 47+.

### Added
- Metal part, saltpeter, nitrate bottle, guide book and lost page items; the limb poising effect.
- `winterheart:shapeless_with_remainders` recipe type.
- Brewing changes (all recipes removed, crude nitrate + charred planks added).
- Saltpeter leaves its bottles when taken from a furnace.
- Remap of the old `kubejs:` item IDs.
