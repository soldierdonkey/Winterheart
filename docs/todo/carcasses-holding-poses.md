# carcasses-holding-poses

Give a carried carcass its own holding poses, so the player's arms and the animal look right together. Now every carcass is held like any other item, and like any other block with Carry On.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-31
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Settle the open questions below
- [ ] Draw the poses for one small and one large animal, and show the user pictures in first and third person
- [ ] Build them, with the pose chosen in the species file or the layout
- [ ] The other animals
- [ ] Check other players' view, both hands, walking, sneaking and swimming, and mods that change the player's model
- [ ] Update feature doc, data map, the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `docs/features/carcasses.md`, `docs/data-map.md`, `CHANGELOG.md`

## Open questions

- **Which poses?** For example a rabbit or chicken held by the legs, a sheep or pig over the shoulders, a bear dragged.
- **For which way of carrying?** As an item in the hand, with Carry On, or both.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-31: Asked for by the user after looking at every animal in game: carcasses "should eventually gain custom holding poses". Not urgent.
