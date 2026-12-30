# winterheart-core-sulfur

Move sulfur and its ore from Butchery into the core mod `winterheart`, beside saltpeter, so gunpowder can still be made when Butchery goes.

- **Feature:** `winterheart-core` ([doc](../features/winterheart-core.md))
- **Added:** 2026-12-30
- **Progress:** 0/5 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Register sulfur, sulfur ore and deepslate sulfur ore, with textures of our own and loot tables
- [ ] Generate the ore as Butchery's does now, by moving its entry in `config/orespawn-worldgen.json` to the new IDs
- [ ] Switch `winterheart:gunpowder_from_saltpeter` to the new sulfur
- [ ] Run the headless load test, and find and mine the ore in game
- [ ] Update feature docs, data map and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart/`, `mods/winterheart-1.0.0.jar`
- `config/orespawn-worldgen.json`, `datapacks/winterheart_worldgen/`
- `datapacks/winterheart_recipes/data/winterheart/recipes/gunpowder_from_saltpeter.json`, `python/recipes/gen_recipes.py`
- `docs/features/winterheart-core.md`, `docs/features/worldgen.md`, `docs/features/recipes.md`, `CHANGELOG.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. Independent of the other todos, so it can be done at any time before [carcasses-replace-butchery](carcasses-replace-butchery.md).
- 2026-12-30: Where it generates now: `butchery:sulfur_ore` is enabled in `config/orespawn-worldgen.json` (overworld, y -64 to 80, `butchery:deepslate_sulfur_ore` below -1). Butchery's own generation is removed by `datapacks/winterheart_worldgen`. Read from the files, not checked in game.
