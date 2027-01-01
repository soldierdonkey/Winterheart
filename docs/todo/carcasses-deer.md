# carcasses-deer

Add [Deer Mod by ArisuwuMei](https://www.curseforge.com/minecraft/mc-mods/deermod-by-arisuwumei) to the pack, and make its deer a species of `carcasses`: they leave a carcass that is hung, bled and cut up like the cow's. Drawn by the [style guide](../../mod-src/carcasses/STYLE.md).

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-11-26
- **Progress:** 0/10 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Install `deermod-forge-0.6.1+1.20.1.jar` (CurseForge file `7355418`), check its dependencies, run `./fetch.sh --generate`
- [ ] Check the license in the jar (`LICENSE`, `META-INF/mods.toml`) and the source repo: asset exceptions, GPL-3.0 "only" or "or later"; update `THIRD_PARTY_NOTICES.md` if it needs an entry
- [ ] Smoke-test the pack headlessly with the new mod
- [ ] List the deer entity IDs, variants, babies, drops and spawning; decide whether `datapacks/winterheart_spawning` needs rules for them
- [ ] Settle the open questions below
- [ ] Draw the layout, lying and hanging, at every stage, with antlers, and with each deer's own texture if there are variants
- [ ] Species file, loot, entity tag and name. `replaces` takes the deer's own meat and hide out of its drops
- [ ] Test each variant in game (kill, hang, bleed, cut, restart), and run the headless load test
- [ ] Show the user the deer at every stage, beside the cow
- [ ] Update feature docs, data map, docs index and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mods.json`, `THIRD_PARTY_NOTICES.md`
- `datapacks/winterheart_carcasses/`, and a resource pack for the layout (see the first open question)
- `datapacks/winterheart_spawning/`
- `docs/features/carcasses.md`, `docs/features/mob-spawning.md`, `docs/data-map.md`, `CHANGELOG.md`

## Open questions

- **Where do the deer's files go?** Options: (a) in this pack, as decided for the Gore Edition mobs; (b) in the `carcasses` mod, so anyone with both mods gets them. Recommended: (a). `carcasses` is MIT and Deer Mod GPLv3, and a layout holds the sizes and texture positions of the deer's model. If the license check shows that is no problem, (b) is open too.
- **Cuts and loot:** Recommended: the cow's cuts, with the deer's own meat and hide in smaller amounts. The antlers likely come off in a cut of their own, allowed before bleeding, by the rule made for [the sheep's wool](../features/carcasses.md#cutting).

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-11-26: CurseForge lists Deer Mod as GPLv3, with no separate asset terms on its project or license pages. The source repo (`https://dawn.wine/ArisuwuMei/DeerMod`) returned 403, so it is unchecked. The jar has not been inspected.
- 2026-11-26: Deer models may be used, traced and modified only in something that is itself GPLv3, with the license text, attribution, change notices and source. Keep such assets out of `resourcepacks/winterheart_assets/` and the MIT `carcasses` repo.
- 2026-12-30: Rewritten from `butchery-compat-deer-mod`, which planned a separate GPLv3 mod with its own blocks for Butchery. Butchery is being removed, and `carcasses` needs only data files for a new animal, painted from the texture the deer already wears. The user chose this.
- 2026-12-30: If the deer have variants, this needs the per-individual texture code from `carcasses-livestock`, which is done ([looks](../features/carcasses.md#looks)). The JEI pages come with [carcasses-jei-pages](carcasses-jei-pages.md).
- 2026-12-31: The antlers can be a cut with `"before_bleeding": true` ([carcasses](../features/carcasses.md#cutting)). The head then needs `antlers` in its `after`. Otherwise the head can go first, and the antlers could still be cut from a deer that no longer shows them.
