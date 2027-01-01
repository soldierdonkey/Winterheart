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
- 2026-12-31: How Carry On holds a carcass now, from step 14 of [carcasses-livestock](carcasses-livestock.md). How we tell it which one to draw is in the [feature doc](../features/carcasses.md#drawing).
  - **It draws first person in two ways.** With First-person Model, as in the pack, its third-person code does it: the animal at 0.6 of its size, across the chest. Without that mod it has code of its own, and the animal stays at the bottom of the screen whatever the pitch. A pose has to fit both.
  - **How much of the screen it covers**, and how high its upper edge is, both in % of the screen; the crosshair is at 50. Calculated from the vertices at 16:9 and a field of view of 70, without the player's body:

    | | Pack, looking level | Pack, 30 degrees down | Without First-person Model |
    | --- | --- | --- | --- |
    | Full block, for comparison | 5, to 13 | 28, to 53 | 43, to 53 |
    | Rabbit | 0 | 8, to 35 | 6, to 21 |
    | Chicken | 0, to 1 | 11, to 45 | 11, to 29 |
    | Pig | 1, to 6 | 32, to 48 | 29, to 43 |
    | Sheep | 6, to 17 | 33, to 56 | 26, to 32 |
    | Cow | 6, to 15 | 39, to 55 | 33, to 45 |
    | Polar bear | 21, to 31 | 58, to 69 | 44, to 50 |

    Pictures from the game agree: a rabbit or a chicken is out of sight in the pack until the player looks down, and the bear's back is just under the crosshair without First-person Model.
  - **Carry On's own scripts** (datapack) can tell carcasses apart by their data, and turn, move and resize a block, per script. They are off in the pack (`useScripts`), and weren't tried.
