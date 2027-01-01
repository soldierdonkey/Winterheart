# carcasses-live-mob-models

Change the living mobs' models to look like their carcasses, following the [style guide](../../mod-src/carcasses/STYLE.md), so an animal doesn't change shape or style when it dies.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Compare each living mob with its fresh carcass, side by side in game: proportions, head, legs, tail, details
- [ ] Settle the open questions below, and add a section on living mobs to the style guide
- [ ] Cow first: change the living model and show the user it beside the carcass
- [ ] The other livestock, then fish, humanoids and hostiles, as their carcasses are finished
- [ ] Living sheep: dye all of the wool, not just the outer coat, as Minecraft 1.21.5 does
- [ ] Check animations, babies, saddles, armour and held items, and that carcasses still look right with the textures used
- [ ] Load the resource pack headlessly, then look at every mob in a running game
- [ ] Update feature docs, feature map, credits and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `resourcepacks/winterheart_assets/` or a new pack in `resourcepacks/`
- `mod-src/carcasses/STYLE.md`
- `config/packfinder/resourcepack_order.json`
- `docs/features/carcasses.md`, `docs/features/resource-packs.md`, `THIRD_PARTY_NOTICES.md`, `CHANGELOG.md`

## Open questions

- **How?** Living mobs are drawn by Entity Model Features with Fresh Animations. Options: (a) our own model files that keep Fresh Animations' movements; (b) our own models and animations; (c) replace the renderers in Java. Recommended: (a), the least work and it keeps the movements.
- **How close?** Options: (a) proportions and details only; (b) the same boxes as the carcass. Recommended: (a), as the carcass is split for cutting, which a living mob doesn't need.
- **Where does it go?** Recommended: a resource pack here, not the `carcasses` mod, because it depends on what this pack uses to draw mobs.
- **Colour of a shorn sheep?** If 1.21.5 also leaves a shorn sheep tinted (check this first), a living shorn red sheep would be reddish, but its carcass forgets its colour so that shorn sheep stack ([saved data](../features/carcasses.md#block-item-and-saved-data)). Options: (a) tint only sheep with wool; (b) tint shorn ones too and accept the difference; (c) keep the colour on the carcass, so shorn sheep no longer stack. Recommended: (a).

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Asked for by the user. The living mob follows the carcass, not the other way round.
- 2026-12-30: Fresh Animations' terms, read in the zip: remixing its models in our own resource pack is allowed with credit; unedited files may not be included. The terms on its project pages take precedence, so check those first.
- 2026-12-30: The mob's texture must keep vanilla's layout: the carcass is painted from it.
- 2026-12-30: Fresh Animations 1.10.4 has no model named for the rabbit or polar bear for 1.20.1, so those need separate handling.
- 2026-12-31: The step on the living sheep was asked for by the user: "implement the 1.21.5 fix to make sheep have all wool colored, not just the outer coat".
