# carcasses-hostiles

Add carcasses for the hostiles that spawn: skeleton, spider, creeper and enderman, then Gore Edition's cordyceps zombie and baby spider. Drawn by the [style guide](../../mod-src/carcasses/STYLE.md).

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Spider: an eight-legged layout
- [ ] Creeper and enderman layouts. The enderman is about three blocks tall, so decide how it hangs
- [ ] Skeleton: bones only, so its stages differ from an animal's
- [ ] Decide the loot of each
- [ ] `gore_edition:cordyceps_zombie` and `gore_edition:baby_spider`: species in the pack's datapack, on the zombie and spider layouts. Check that their textures fit
- [ ] Test each one in game. Run the headless load test
- [ ] Show the user every species and stage
- [ ] Update feature doc, data map and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `docs/features/carcasses.md`, `CHANGELOG.md`

## Open questions

- **Which of them can be hung and bled?** Recommended: spider and creeper yes, skeleton no blood, enderman lying only because of its height.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. Committed, but after Butchery is gone; until then hostiles have vanilla drops. Needs [carcasses-humanoids](carcasses-humanoids.md) for the zombie layout.
- 2026-12-31: `hanging_room` goes up to 3 ([carcasses](../features/carcasses.md#hanging)). An enderman hung by the ankles would reach about 26 pixels below its block with the head and 48 with straight arms (estimated from the model's sizes), so it needs bent arms, a fourth block (`Species.MAX_ROOM` says what else to change) or no hanging.
- 2026-12-31: A `hitbox` goes up to 48 pixels in each direction ([carcasses](../features/carcasses.md#larger-than-a-block)), enough for an enderman lying (about 46, estimated from the model's sizes).
