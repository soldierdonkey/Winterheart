# carcasses-humanoids

Add the player, zombie and villager on one shared body layout, and move the player corpse, its cut rules and the corpse editor from `winterheart_extra_gore` into `carcasses`. Drawn by the [style guide](../../mod-src/carcasses/STYLE.md).

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/10 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Draw the shared layout with new gore art (today's is a first pass), hanging and lying, with wide and slim arms, the opened torso, organs and stumps
- [ ] Player: save the owner, draw their skin, and keep it when picked up. Replace `butchery:playercorpse`
- [ ] Move the cut rules and effects from `datapacks/winterheart_butchery/`, in the carcass format
- [ ] Move the corpse editor over, working on any species if that costs little
- [ ] Zombie: rotten colours (the `rotten` [palette](../../mod-src/carcasses/STYLE.md#colours-and-palettes)) and loot
- [ ] Villager: robe and profession
- [ ] Switch the gore structures' corpses to ours
- [ ] Test each one in game, player death included. Run the headless load test
- [ ] Show the user every species and stage
- [ ] Update feature docs, data map, the mod's README and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `mod-src/winterheart_extra_gore/`, `python/butchery_articulation/`
- `datapacks/winterheart_butchery/data/winterheart_extra_gore/`
- `config/Butchery.toml`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/features/butchery-articulation.md`

## Open questions

- **Player corpse pose:** today it sits against a wall when not hanging. Options: (a) keep sitting as a third pose; (b) lying like the animals. Recommended: (a), as it keeps today's look and the posed corpses in structures.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. Needs the per-individual texture code of `carcasses-livestock`, which is done ([looks](../features/carcasses.md#looks)).
- 2026-12-30: Takes over from the closed todo `butchery-articulation-gore-art-redo`: the player corpse's gore art has to be redone before release. The style guide decides the look. For Butchery's look use only [butchery-carcass-art](../audits/butchery-carcass-art.md), never its jar.
- 2026-12-31: A sitting corpse can use a `hitbox` higher than a block ([carcasses](../features/carcasses.md#larger-than-a-block)). `Hitbox.java` needs to know only whether a pose hangs.
