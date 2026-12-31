# carcasses-model-style-guide

Write a style guide for carcass models, taken from the approved cow, so that agents can build every other species with the same look.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 7/7 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Decisions

Settled on 2026-12-30. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Detail on small bodies | Same box size as the cow, fewer pieces. The guide sets a smallest visible thickness and a typical step between boxes, measured from `cow.json`, and an order in which to merge, paint on or drop what falls below them |
| Meat colours | A few meat palettes with the same painted shapes, written by `tools/gen_gore_textures.py`. Bone and blood are shared by all species, and fat shifts only slightly. A palette is generated when its first species is drawn |
| Palettes | `red`: cow, sheep, polar bear, deer, humanoids and hostiles other than zombies. `pink`: pig, rabbit. `pale`: chicken, cod, pufferfish. `orange`: salmon. `rotten`: zombies. The guide also explains how to make one more |
| Choosing a palette | A required key at the top of every layout file, such as `"palette": "pink"`. Without it, or with an unknown name, the file is rejected with an error. `cow.json` gets `"palette": "red"`. Tiles keep their plain names. Needs a change in `CarcassLayout.java` and `tools/preview_layout.py`, done in this todo because the trial pig needs `pink` |
| Trial pig | Once the user approves it, its layout `pig.json` is committed as the start of the pig in [carcasses-livestock](carcasses-livestock.md), which adds the species file, loot, tag and name |
| Faults in the cow | Not fixed here. The guide describes the cow as approved and lists its faults as things not to copy. A fix gets its own todo |
| Rules for new bodies | Provisional, and marked as untested in the guide. The todo that first draws such a body corrects them in `STYLE.md`. The shared rules (box size, palettes) stay fixed |
| Example pictures | Drawn with a plain cow texture of our own, in vanilla's layout, written by a script and kept with the pictures in `mod-src/carcasses/docs/style/`, outside the jar. No picture there shows vanilla's or a resource pack's texture |

## Steps

- [x] Write down what makes the cow look right, with numbers from its layout: box sizes and how finely a body is split, proportions, how the lying and hanging poses sag and bend, the dead face, wounds and blood
- [x] Do the same for the gore: which `gore.json` tile goes where, meat, fat cap, bone and cut faces, colours, the meat palettes, which animals use each and how to make one more, and how each stage must read
- [x] Add the palette key to the layout format, in the mod and the previewer, set `red` in `cow.json`, and generate `pink`. Document the key in the mod's README. Rebuild the jar, check that the cow looks unchanged, and run the headless load test
- [x] Add rules for bodies unlike the cow: small animals, birds, fish, humanoids, spiders. Say what stays the same and what may change. Box size stays the same, so small bodies get fewer pieces: give the smallest thickness, the typical step and the order in which to drop pieces. Mark the rules for these bodies as provisional
- [x] Add the working method: start from `cow.json`, preview with `tools/preview_layout.py`, which pictures to make, and a pass/fail checklist for reviewers. Include example pictures of the cow, good and bad, drawn with a plain cow texture of our own that a script writes. Tell agents to preview with their local mob texture too
- [x] Try it: a fresh agent draws the pig from the guide alone. Fix what it got wrong or had to guess, then show the user the pig beside the cow. Once approved, commit its layout
- [x] Link the guide from the feature doc, the mod's README and every `carcasses-*` todo that draws something

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/STYLE.md` (new), `mod-src/carcasses/docs/style/` (new), `mod-src/carcasses/README.md`
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassLayout.java`, `mods/carcasses-1.0.0.jar`
- `mod-src/carcasses/tools/gen_gore_textures.py`, `mod-src/carcasses/tools/preview_layout.py`, `mod-src/carcasses/tools/gen_style_pictures.py` (new)
- `mod-src/carcasses/src/main/resources/assets/carcasses/textures/entity/gore.png`, `gore.json`
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json`, `pig.json` (new)
- `docs/features/carcasses.md`

## Open questions

None.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Asked for by the user, so that all models look alike. Do it before any other species.
- 2026-12-30: Inferred: the guide goes in the mod's own repo, beside the layouts it describes (mirrors where the layout format is documented, `mod-src/carcasses/README.md`).
- 2026-12-30: Clean room: describe our own cow. For Butchery's look use only [butchery-carcass-art](../audits/butchery-carcass-art.md), never its jar.
- 2026-12-30: Detail on small bodies: considered the cow's full anatomy scaled down, the same box size with fewer pieces, and fixed size classes. The user chose the second: animals look alike side by side, and reviewers can measure it.
- 2026-12-30: Meat colours: considered one palette for all, a few meat palettes, and a tint per species. The user chose the second: chicken and fish don't look like beef, and the painting style stays the same. A tint can only darken the beef red.
- 2026-12-30: Example pictures: considered a plain texture of our own, no pictures in the repo, and the pack's cow texture. The user chose the first: the repo is public, and neither vanilla's nor Fresh Animations' textures are ours.
- 2026-12-30: Inferred: the palettes are stacked in one `gore.png`, and `gore.json` says how far down each starts, so gore stays one texture and one draw call (mirrors how `CarcassMesh.java` draws all gore from one texture).
- 2026-12-30: Inferred: the hollow, tendon and face colours are shared by all palettes too, besides bone and blood (mirrors the "Meat colours" row under [Decisions](#decisions)).
- 2026-12-30: Inferred: `--check` was added to `preview_layout.py`, so that reviewers can measure the rules (mirrors its `--floor`).
- 2026-12-30: The trial pig was drawn from the guide alone by a separate agent. It passed, and its 21 remarks went into the guide. The user approved it on 2026-12-30 from the previewer's pictures, and its layout is committed.
