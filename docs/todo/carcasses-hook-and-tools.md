# carcasses-hook-and-tools

Add our own hook, blood grate, blood, cleavers, skinning knives and hammers, so butchering no longer needs Butchery's.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/7 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Hook: block, model, placing and support rules, recipe
- [ ] Blood: a fluid, its bucket and bottle, puddles, and the blood grate that collects it from a bleeding carcass below a hook
- [ ] Cleavers and skinning knives: tiers, models, recipes. The models of [butchery-tool-models](../features/butchery-tool-models.md) can move over with their credit: parts are adapted from Tactical 3D Tools (CC-BY-4.0), so the MIT mod must name that
- [ ] Hammers, and crushing skulls with them
- [ ] Switch the pack's tool and hook tags to the new items
- [ ] Test each one in game. Run the headless load test
- [ ] Update feature docs, data map, the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `python/butchery_tools/`, `resourcepacks/winterheart_assets/assets/butchery/`
- `datapacks/winterheart_recipes/`, `python/recipes/gen_recipes.py`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/features/butchery-tool-models.md`

## Open questions

- **Tiers and durability** of the tools: undecided. Recommended: the tiers the pack can craft now, with their present durability.
- **What is blood used for?** Collecting it needs a purpose. Look at what the pack uses Butchery's for first.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview's side systems. Clean room: [carcass-butchering](../features/carcass-butchering.md) covers bleeding and the grate, but not hook placement, hammers or skulls. Write those from watching the game, not the jar.
- 2026-12-31: Room under a hook is checked only when hanging, and every block counts as in the way ([carcasses](../features/carcasses.md#hanging)). A blood grate that stays in the second block under a hook would keep the next cow from being hung, so the check in `Hanging.java` has to let it through.
- 2026-12-31: A hanging `hitbox` over 16 pixels fills the blocks below with `carcasses:carcass_extra` ([carcasses](../features/carcasses.md#larger-than-a-block)). A blood grate fits only below it: for the polar bear in the third block.
- 2026-12-31: The tip and shank of Butchery's hook and the knot of its rope reach into the carcass's block and show on small animals ([carcasses](../features/carcasses.md#gotchas)). Draw ours so that they stay above it. The feet of every hanging animal end 23.6 pixels above the bottom of its block ([style guide](../../mod-src/carcasses/STYLE.md#hanging)).
