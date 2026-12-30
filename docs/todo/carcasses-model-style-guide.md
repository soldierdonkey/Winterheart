# carcasses-model-style-guide

Write a style guide for carcass models, taken from the approved cow, so that agents can build every other species with the same look.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/6 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Steps

- [ ] Write down what makes the cow look right, with numbers from its layout: box sizes and how finely a body is split, proportions, how the lying and hanging poses sag and bend, the dead face, wounds and blood
- [ ] Do the same for the gore: which `gore.json` tile goes where, meat, fat cap, bone and cut faces, colours, and how each stage must read
- [ ] Add rules for bodies unlike the cow: small animals, birds, fish, humanoids, spiders. Say what stays the same and what may change
- [ ] Add the working method: start from `cow.json`, preview with `tools/preview_layout.py`, which pictures to make, and a pass/fail checklist for reviewers. Include example pictures of the cow, good and bad
- [ ] Try it: a fresh agent draws the pig from the guide alone. Fix what it got wrong or had to guess, then show the user the pig beside the cow
- [ ] Link the guide from the feature doc, the mod's README and every `carcasses-*` todo that draws something

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/STYLE.md` (new), `mod-src/carcasses/README.md`
- `docs/features/carcasses.md`

## Open questions

- **Example pictures:** they would show the mob's texture, and the guide would sit in a public repo. Options: (a) pictures with a plain texture of our own; (b) keep them out of the repo; (c) use the pack's cow texture. Recommended: (a), as neither vanilla's nor Fresh Animations' textures are ours.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Asked for by the user, so that all models look alike. Do it before any other species.
- 2026-12-30: Inferred: the guide goes in the mod's own repo, beside the layouts it describes (mirrors where the layout format is documented, `mod-src/carcasses/README.md`).
- 2026-12-30: Clean room: describe our own cow. For Butchery's look use only [butchery-carcass-art](../audits/butchery-carcass-art.md), never its jar.
