# general-dev-probe-mod

A permanent dev-only mod for testing in a hidden game: screenshots, camera moves, real clicks and drop counts, run from the shell. Today each piece of work writes a temporary probe mod and throws it away. On hold until the go/no-go of [general-in-house-butchering](general-in-house-butchering.md), whose steps 3 and 4 will show which commands are worth keeping.

- **Feature:** `general` (new feature; its name is an [open question](#open-questions))
- **Added:** 2026-12-30
- **Progress:** 0/7 (keep in sync with the row in [../TODO.md](../TODO.md))

## Open questions

Settle with `/resolve` before starting.

1. **Name:** mod ID, folder and feature name. Recommended: `winterheart_probe`, feature `winterheart-probe`.
2. **Jar:** track it in `mods/` like our other mods, or build it only when needed and ignore it. Tracked, it is always ready but is one more jar to untick at every export. Ignored, it can't ship from a fresh clone, but each user builds it first. Recommended: ignored.
3. **Commands:** which to keep. Decide from the list in [Notes](#notes) and what the carcass prototype ended up using.

## Steps

- [ ] Settle the open questions, and collect the commands used by the latest probe and by the past ones (`grep -rn probe docs/features/`)
- [ ] Create the mod with `./mod-src/_template/new-mod.sh <mod_id> "<name>" "<description>" --dev`, and follow the [dev-only checklist](../features/winterheart-mod-template.md#dev-only-mods)
- [ ] Looking: move the camera, hide the HUD, set the window size, take named screenshots, reload resources, and load an extra resource pack from a folder outside the repo
- [ ] Acting: use, attack and break as the player through the real input path, and count the items dropped
- [ ] Scripts: run a file of commands with waits and a "done" line in the log, started with `./run-pack.sh --send`, and report the server's tick rate
- [ ] Test every command in a `--headless --keep-running` game, and run the headless load test. Check that nothing happens unless a command is used
- [ ] Update feature docs, feature map and docs index. Name the mod in rule 7 of `AGENTS.md`, `docs/features/run-pack.md` and the briefs in `.claude/skills/`, so agents use it instead of writing a probe

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/<mod_id>/`
- `docs/features/<feature-name>.md`, `docs/feature-map.md`, `docs/README.md`
- `docs/features/run-pack.md`, `AGENTS.md`
- `.claude/skills/detailed-complete/SKILL.md`, `.claude/skills/quick-complete/SKILL.md`, `.claude/skills/bulk-todo/SKILL.md`
- `.gitignore`, `mods.json` (depends on open question 2)

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Asked for by the user while the cow prototype was being built. No CHANGELOG line is needed, as players never get this mod.
- 2026-12-30: The probe written for step 2 of the prototype was one 69-line class, `Probe.java`, in a temporary folder that may be gone by the time this starts. Its script commands were `wait`, `shot`, `reload`, `fov`, `size`, `hud`, `inv`, `close`, `slot`, `third`, `use`, `ticks` and `done`; any other line ran as a server command. It didn't count drops. Earlier probes did, and also logged sound and particle packets ([butchery-articulation](../features/butchery-articulation.md#changes)).
- 2026-12-30: The probe changes client options such as FOV and window size, which the game saves to the user's `options.txt`. The mod should restore them.
