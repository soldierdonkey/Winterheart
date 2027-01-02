# carcasses-random-cut-order

Cut animals up in a random order within rules, as the player corpse already is, instead of the cow's fixed one.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/7 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Decide the cuts and rules of each species: which parts come off together, and what must go first
- [ ] Split the loot over the new cuts, keeping the totals of each animal ([pack data](../features/carcasses.md#pack-data))
- [ ] Check that every reachable set of missing parts looks right by the [style guide](../../mod-src/carcasses/STYLE.md), and draw what is missing
- [ ] Save the order in `Order` if it has to be fixed when the animal dies
- [ ] Test the totals over many carcasses in both poses. Run the headless load test
- [ ] Show the user a few cut-up runs
- [ ] Update feature doc, the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `docs/features/carcasses.md`, `CHANGELOG.md`

## Open questions

- **When is the order picked?** Options: (a) at each click, among the cuts allowed; (b) when the animal dies, saved in `Order`. Recommended: (a), which the engine already does when several cuts are allowed.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. The species format already supports it, and `Order` is a reserved key.
- 2027-01-01: The fish have two or three cuts, and each needs the one before: the lower fillet lies under the upper one, and a pufferfish's meat under its skin. Only the head of a cod or a salmon could come later ([stages](../features/carcasses.md#stages-of-the-cow)).
