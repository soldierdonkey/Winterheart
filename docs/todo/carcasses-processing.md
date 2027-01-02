# carcasses-processing

Add what carcasses turn into: skins and tanning, salt, fat, organs, and human and bear meat, with their recipes.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Items: a skin per species, animal fat, hooves, heads, the shared organ set, human and bear meat, raw and cooked, and the [fish items](carcasses-fish.md#decisions) that replace Butchery's: cod fillet, salmon, pufferfish meat and spike
- [ ] Tanning rack: skin to leather with salt and water
- [ ] Salt: the basin and the salt formations, with their worldgen
- [ ] Recipes: cooking the meats and every recipe that uses fat, skins or salt
- [ ] Hunger, sanity and other effects of the meats and organs in the pack's survival data
- [ ] Switch the pack's carcass loot to the new items
- [ ] Test each process in game. Run the headless load test
- [ ] Update feature docs, data map, the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `datapacks/winterheart_recipes/`, `python/recipes/gen_recipes.py`
- `datapacks/winterheart_survival/`, `datapacks/winterheart_worldgen/`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/features/recipes.md`

## Open questions

- **Use of each organ, hoof and head:** undecided. Recommended: list what Butchery's are used for in this pack, and leave out any with no use.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview's side systems. Clean room: Butchery's tanning, salt and head processing aren't in [carcass-butchering](../features/carcass-butchering.md), so describe them from the game or JEI first.
- 2026-12-31: The loot of the livestock also has `butchery:wishbone` and `butchery:bird_foot` from the chicken, and a head of each animal. The tables to switch are in `datapacks/winterheart_carcasses/data/carcasses/loot_tables/`. What Butchery no longer gives is in the [gotchas](../features/carcasses.md#gotchas).
- 2027-01-01: Butchery's fish barrels (`butchery:cod_barrel`, `butchery:salmon_barrel`) can't be crafted any more, as they take its own fish carcasses ([gotchas](../features/carcasses.md#gotchas)). Decide whether we want our own.
