# carcasses-simple-graphics

**Optional.** Add a setting that draws carcasses in a simple, Butchery-like style: plain boxes with solid textures, instead of the detailed models. It also suits slow computers.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Settle the open questions below
- [ ] Add the setting, switchable without a restart
- [ ] Draw the simple cow at every stage, lying and hanging, and show the user
- [ ] Add the other species
- [ ] Measure the frame time of 50 carcasses in both styles. Check the item, the hand and switching in game. Run the headless load test
- [ ] Update feature doc, the [style guide](../../mod-src/carcasses/STYLE.md), the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `mod-src/carcasses/STYLE.md`
- `docs/features/carcasses.md`, `CHANGELOG.md`

## Open questions

- **How is it drawn?** Options: (a) a second, simpler layout file per species, drawn as now; (b) ordinary block models built into the chunk, nearly free to draw but a second drawing path. Recommended: (a) first, and (b) only if speed is the main reason.
- **Setting:** Recommended: a client setting, off by default, so each player chooses.
- **Animals' colours:** Options: (a) solid textures of our own per species; (b) the mob's loaded texture on plain boxes. Recommended: (a), which is what "solid boxy textures" asks for.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Asked for by the user as an optional last step.
- 2026-12-30: Clean room: only the general style is Butchery's. Draw our own boxes and textures from [butchery-carcass-art](../audits/butchery-carcass-art.md), without its jar.
