# carcasses-jei-pages

Add JEI pages for our carcasses and processes to `carcasses`, replacing those `winterheart_butchery` adds for Butchery.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Carcass page, built from the species files and loot tables, with a preview of each stage
- [ ] Pages for tanning, skull crushing, salt and collecting blood
- [ ] Send players what the pages need, as loot tables aren't sent to them
- [ ] Hide Butchery's pages for animals that have moved over
- [ ] Check every page in game, and that the mod works without JEI. Run the headless load test
- [ ] Update feature docs, the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `mod-src/winterheart_butchery/`, `python/butchery_jei/`
- `config/jei/recipe-category-sort-order.ini`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/features/butchery-jei.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. Start from the existing pages: [butchery-jei](../features/butchery-jei.md). Best done once [carcasses-hook-and-tools](carcasses-hook-and-tools.md) and [carcasses-processing](carcasses-processing.md) are in.
- 2026-12-31: A page also has to show what the livestock brought: looks (16 wools and 7 coats), a cut that is allowed before bleeding, loot that depends on a look, and how many blocks must be free under the hook ([carcasses](../features/carcasses.md#looks)).
- 2026-12-31: JEI lists all our carcasses as one entry, drawn as a chicken, as they are one item that differs only in its data. Each species needs an entry of its own there (a JEI subtype by species), best with the first step.
- 2027-01-01: The pages of cod, salmon and pufferfish have no hanging and no bleeding, and in the pack no kill either: the carcass comes from [fishing](../features/fishing.md#catch-items), as their entity tags are empty there.
