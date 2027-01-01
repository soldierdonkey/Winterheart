# carcasses-replace-butchery

Move everything that names a `butchery:` ID to the new IDs, then remove Butchery and the three mods built on it.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/7 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] List every `butchery:` ID in use and what replaces it. Ask the user about any with no replacement
- [ ] Move tags, recipes, loot, proximity effects, guides and guide editor data over
- [ ] Replace Butchery blocks in the structures, including the goat head mount and rug in `watchtower.nbt`
- [ ] Remove Butchery, `winterheart_extra_gore`, `winterheart_butchery` and `winterheart_butchery_fixes`, with their datapack, configs, scripts and assets. Run `./fetch.sh --generate`
- [ ] Run the headless load test on a new world and on a copy of an old one. Compare its errors with a run from before
- [ ] Play a new world: kill, butcher, tan, cook, craft gunpowder, visit the three structures
- [ ] Close or rewrite the Butchery feature docs. Update feature map, data map, docs index, README.md and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart_extra_gore/`, `mod-src/winterheart_butchery/`, `mod-src/winterheart_butchery_fixes/`, and their jars in `mods/`
- `datapacks/winterheart_butchery/`, `datapacks/winterheart_carcasses/`
- `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`, `mod-src/winterheart_fishing/`
- `datapacks/winterheart_recipes/`, `python/recipes/gen_recipes.py`
- `datapacks/winterheart_survival/data/winterheart/tags/blocks/`, `datapacks/winterheart_survival/data/butchery/`
- `datapacks/winterheart_worldgen/data/butchery/`
- `datapacks/winterheart_guides/data/winterheart/guides/guides.json`, `tools/guide_editor/registry_ids.json`
- `datapacks/winterheart_structures/data/winterheart/structures/{beacon,shipwreck,watchtower}.nbt`
- `python/butchery_tools/`, `python/butchery_jei/`, `python/butchery_articulation/`, `resourcepacks/winterheart_assets/assets/butchery/`
- `config/Butchery.toml`, `config/item_obliterator.json5`, `config/orespawn-worldgen.json`, `config/jade/sort-order.json`, `config/jei/recipe-category-sort-order.ini`
- `mods.json`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview, with its file list, extended by a search for `butchery:` in tracked files. That search doesn't see inside `.nbt` files.
- 2026-12-30: Existing worlds lose their Butchery blocks and items, so do this before release. Needs livestock, fish, humanoids, hook and tools, processing, sulfur and the JEI pages first.
- 2026-12-31: The Butchering guide already names our carcasses, so only `#butchery:carcass` and `#butchery:skeletons` have to go from it. `#winterheart:gore` doesn't yet: our carcass is one block for fresh, drained and cut ones, and a block tag can't tell them apart.
