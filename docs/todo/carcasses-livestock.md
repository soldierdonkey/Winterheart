# carcasses-livestock

Add carcasses for the pig, sheep, chicken, rabbit and polar bear, drawn by the [style guide](../../mod-src/carcasses/STYLE.md). The pig needs only data; wool and coats need new code.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/11 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Add a script that scales the cow's layout to a new body and works out the wound points from the pose. Both were hand work in the pig test
- [ ] Pig: start from the `pig.json` layout of the [style guide's trial](carcasses-model-style-guide.md#decisions), and add the species file, loot, tag and name. Turn off its Butchery carcass in `config/Butchery.toml`, here and for each animal below
- [ ] Engine: save what differs between individuals (texture variant, tint), and let an element of the layout use a second texture and a tint
- [ ] Engine: a species can set the free room it needs under a hook, now fixed at two blocks
- [ ] Sheep: dyed wool and sheared sheep, with wool loot in the right colour
- [ ] Rabbit: one species with every coat
- [ ] Chicken: two-legged layout with wings and feathers
- [ ] Polar bear: larger than the cow, with bear meat
- [ ] Test each one in game (kill, hang, bleed, cut, restart), and the frame time of 50 mixed carcasses. Run the headless load test
- [ ] Show the user every species and stage
- [ ] Update feature doc, data map, the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `config/Butchery.toml`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/data-map.md`

## Open questions

- **Polar bear size:** a hitbox is at most one block and the hanging room two. Options: (a) allow larger hitboxes and more room; (b) draw it slightly small, inside two blocks; (c) lying only. Recommended: (a) for the room and keep the one-block hitbox, as the cow already overhangs its own.
- **Bear meat, skins and hooves** are our own items, made in [carcasses-processing](carcasses-processing.md). Until then the pack's loot can use Butchery's, as the cow does.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. What the pig test needed is in the overview's [notes](general-in-house-butchering.md#notes), under go/no-go check 7.
- 2026-12-30: The code for looks that differ between individuals is also needed for player skins, so [carcasses-humanoids](carcasses-humanoids.md) comes after this.
