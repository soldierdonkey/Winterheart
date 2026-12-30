# butchery-articulation-gore-art-redo

Redo the gore textures and models of `winterheart_extra_gore` before release. The current ones are a first pass. **Vague on purpose:** what is wrong with them and what they should become is not decided, so resolve this before starting.

- **Feature:** `butchery-articulation` ([doc](../features/butchery-articulation.md))
- **Added:** 2026-11-30
- **Progress:** 0/3 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

- [ ] Decide the look, who makes it and how (generated, painted or modelled)
- [ ] Redo the textures and models
- [ ] Update feature doc, CHANGELOG.md and the mod's README and CHANGELOG

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart_extra_gore/`
- `python/butchery_articulation/gen_gore_textures.py`
- `docs/features/butchery-articulation.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-11-30: Added. Required before release.
- 2026-12-29: Added a description of Butchery's cow, pig and sheep carcass art as a style reference: [butchery-carcass-art](../audits/butchery-carcass-art.md). The look is still undecided. Whoever makes the new art should use that page rather than open Butchery's jar ([clean room](../features/butchery-articulation.md#clean-room)).
- 2026-12-30: On hold until the cow prototype's go/no-go in [general-in-house-butchering](general-in-house-butchering.md#decisions), which may replace this work.
- 2026-12-30: The go/no-go was a go. `winterheart_extra_gore` will be deleted, and [the style guide](carcasses-model-style-guide.md) and [carcasses-humanoids](carcasses-humanoids.md) cover the look of the player corpse. Suggested: close this todo. The user decides.
