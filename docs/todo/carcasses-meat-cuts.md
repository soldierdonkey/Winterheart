# carcasses-meat-cuts

Give the species where it matters their own cuts of meat, instead of one vanilla meat each.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/5 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Decide which species get cuts, which cuts, and how they compare to Farmer's Delight's
- [ ] Add the items, textures, food values and cooking recipes
- [ ] Split the loot over the parts they come from
- [ ] Check them in recipes that take the vanilla meat. Run the headless load test
- [ ] Update feature doc, data map and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `datapacks/winterheart_recipes/`, `datapacks/winterheart_survival/`
- `docs/features/carcasses.md`, `CHANGELOG.md`

## Open questions

- **Own cuts or Farmer's Delight's?** Options: (a) loot data that gives Farmer's Delight cuts, no new items; (b) our own items. Recommended: (a) first, and (b) only for what it lacks.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. Later work, not needed for the first release.
