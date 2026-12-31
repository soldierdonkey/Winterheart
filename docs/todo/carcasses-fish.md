# carcasses-fish

Add carcasses for cod, salmon and pufferfish, cut up lying down with no hanging or bleeding, and have fishing give them. Drawn by the [style guide](../../mod-src/carcasses/STYLE.md).

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/7 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Draw the three layouts, lying only, with stages that suit a fish
- [ ] Add their species files, loot, names, and the item's look in the hand
- [ ] Let `catchItems` in `winterheart_fishing` name a carcass with its species, and switch the three fish to ours
- [ ] Keep killed fish dropping no carcass, ours included (`fishDropNoCarcass`)
- [ ] Turn off Butchery's fish carcasses in `config/Butchery.toml`
- [ ] Test catching, placing and cutting each fish in game. Run the headless load test
- [ ] Update feature docs and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `mod-src/winterheart_fishing/`, `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`
- `config/Butchery.toml`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/features/fishing.md`

## Open questions

- **Cuts of a fish:** Options: (a) head, then two fillets; (b) one cut that gives everything. Recommended: (a), short but still the same activity.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview.
- 2026-12-30: All species share one item, `carcasses:carcass`, with the species in its data, so a plain item ID can't name a cod carcass.
