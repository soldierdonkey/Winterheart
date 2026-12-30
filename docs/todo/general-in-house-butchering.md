# general-in-house-butchering

Replace Butchery (`butchery-5.3.1-forge-1.20.1.jar`) with our own butchering, inspired by it but limited to what the pack needs. A cow-only prototype comes first and decides whether the rest goes ahead.

- **Feature:** `general` (new feature; its name is an [open question](#open-questions))
- **Added:** 2026-12-30
- **Progress:** 0/13 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

### Cow prototype

Runs beside Butchery, on a copy of a world. It may use Butchery's hook, tools and drop items by ID or tag.

- [ ] Settle the [open questions](#open-questions) marked **before the prototype**
- [ ] Draw a cow carcass, lying and hanging, from the vanilla cow's model and texture at runtime, with shared gore for every cut stage: head off, skinned, cut 1, cut 2
- [ ] Make it playable: an adult cow drops the carcass in place of its beef and leather, and it can be placed, hung, bled and cut up for loot. Cuts and loot come from a data file, not cow-specific code. Turn off `Cow Carcass` in `config/Butchery.toml` for the test
- [ ] Test it in a running game: the [go/no-go checks](#gono-go-checks), plus the headless load test
- [ ] **Go/no-go:** the user looks at the prototype in game and decides. On a no, record why, remove the prototype and close this todo

### After a go

- [ ] Settle the scope: which mobs, side systems, items and recipes to keep. Then split the steps below into smaller ones or separate todos
- [ ] Core animals: pig, sheep, chicken, then goat, rabbit, horse and wolf
- [ ] Humanoids on one shared body layout: player, zombie and villager. Move the player corpse, its cut rules and the corpse editor over from `winterheart_extra_gore`
- [ ] Supporting systems kept in scope: hooks, blood grates, tools, tanning, salt, sulfur, meat and organ items, and their recipes
- [ ] JEI pages for the new carcasses and processes
- [ ] Move everything that names a `butchery:` ID to the new IDs (see [Files](#files))
- [ ] Remove Butchery and `winterheart_butchery_fixes`, run `./fetch.sh --generate`, and run the headless load test. Existing worlds lose their Butchery blocks and items, so do this before release
- [ ] Update feature docs, feature map, docs index and CHANGELOG.md

## Go/no-go checks

1. The cow reads as a carcass, not as a posed living cow, in both poses and at every stage. This is the user's call.
2. It looks right beside Gore Edition's blood and the player corpse.
3. One adult cow gives one carcass and no beef or leather. A calf gives no carcass. Beef and leather already on the ground stay.
4. It bleeds only when hanging, and the bleed survives a reload.
5. Hanging and lying give the same loot.
6. State and looks survive a restart, in all four facings.
7. A second species would need a data file and a pose, not new logic. Say what the cow needed that breaks this.

## Open questions

- **Before the prototype:** where does the code live? Suggested: a new mod, as `winterheart_extra_gore` requires exactly Butchery `5.3.1` and `winterheart_butchery` is the JEI plugin. Its mod ID and feature name are needed too, as registry IDs are hard to change later.
- **Before the prototype:** keep Butchery's cow stages, or cut in a random order like the player corpse?
- **After a go:** which mobs? Suggested: the core animals and humanoids above. Skip bosses, golems and slimes. If nearly all 102 carcass entries in `python/butchery_jei/carcasses.json` are wanted, patching Butchery is the better choice.
- **After a go:** which side systems and which of Butchery's 473 recipes? Suggested: skip taxidermy and most decorations.

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

Prototype:

- `mod-src/<new mod>/`
- `datapacks/winterheart_butchery/`
- `docs/features/<new feature>.md`

After a go, places that name `butchery:` IDs or depend on Butchery:

- `mod-src/winterheart_extra_gore/`
- `mod-src/winterheart_butchery/`, `python/butchery_jei/`
- `mod-src/winterheart_butchery_fixes/`
- `mod-src/winterheart_fishing/`, `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`
- `datapacks/winterheart_recipes/`, `python/recipes/gen_recipes.py`
- `datapacks/winterheart_survival/data/winterheart/tags/blocks/`, `datapacks/winterheart_survival/data/butchery/`
- `datapacks/winterheart_guides/data/winterheart/guides/guides.json`, `tools/guide_editor/registry_ids.json`
- `datapacks/winterheart_structures/data/winterheart/structures/{beacon,shipwreck,watchtower}.nbt`
- `python/butchery_tools/`, `resourcepacks/winterheart_assets/assets/butchery/`
- `config/Butchery.toml`, `config/item_obliterator.json5`
- `mods.json`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: The user chose to plan the replacement, with the cow prototype first. Reasons: the patches and reworks Butchery has needed ([butchery-fixes](../features/butchery-fixes.md), [butchery-articulation](../features/butchery-articulation.md)), and bugs in logic repeated per species.
- 2026-12-30: Clean room: Butchery is All Rights Reserved. Implement from [carcass-butchering](../features/carcass-butchering.md), without opening the jar, and don't ship edited copies of its textures or models. The spec covers only the cow and the player corpse; design other species ourselves.
- 2026-12-30: Art is the main cost and risk. Only the tool models and the player corpse have been replaced so far. Runtime drawing from the mob's own model is untested for animals; `winterheart_extra_gore` does it with player skins.
- 2026-12-30: `config/Butchery.toml` has drop switches per mob, so species can move over one at a time.
- 2026-12-30: Suggested, not decided: hold [the gore art redo](butchery-articulation-gore-art-redo.md), [the deer compat](butchery-compat-deer-mod.md) and new Butchery patches until the go/no-go. The prototype affects the first, and deer could become a species here.
