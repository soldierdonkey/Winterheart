# general-dev-probe-mod

A permanent dev-only mod for testing in a hidden game: screenshots, camera moves, real clicks and drop counts, run from the shell. Today each piece of work writes a temporary probe mod and throws it away.

- **Feature:** `general` (new feature: `winterheart-probe`)
- **Added:** 2026-12-30
- **Progress:** 0/9 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-30. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Commands | Everything generic that past probes needed: camera, HUD, FOV, window size, screenshots, resource reload, inventory and slot; use, attack and break; drop counts; clicking, typing and pressing keys in a screen; a log of the sounds and particles the client receives; repeating a block of commands and totalling its drops; waits; any other line runs as a server command. Checks specific to one mod still get a temporary probe |
| Jar | Never in `mods/`. It stays in the mod's ignored `build/` folder, and the new flag `./run-pack.sh --probe` builds it if needed and has Forge load it from there (`--fml.mods`, `--fml.mavenRoots`). Without the flag the game runs without it. If Forge won't load it that way, run-pack copies it into `mods/` for the run and removes it afterwards, and git ignores it |
| Scripts | The game runs the script, so waits are exact to the tick. The new option `./run-pack.sh --probe-script FILE` starts it, prints its output as it goes and waits for the end: exit 0 if it worked, non-zero if a command failed or it timed out. It works on a running game, or on launch together with `--headless --world`. Single commands also work through `--send` |
| When to start | Any time. It no longer waits for the go/no-go of [general-in-house-butchering](general-in-house-butchering.md), since the commands are settled |
| User's options | While probe changes are active the game doesn't write `options.txt`, and the old values return when the script ends. The file stays as it was even after a crash |
| Extra resource packs | A command takes the path of a folder or zip, e.g. `pack /tmp/test-pack`, and loads it until the script ends. One script can load several in turn |
| Pausing | No `--headless` run ever pauses, with or without the probe. run-pack tells the core mod `winterheart` that the run is headless, and the core mod then ignores every cause: lost focus, guide popups (`/pause` from Multiplayer Server Pause), resource reloads and pausing screens. Replies to `--send`, `--run` and `--console` in such a run start with the server tick, e.g. `[tick 4200] The time is 3`. `--allow-pause` turns this off, for testing pausing itself. Other launches are unchanged |
| Guide popups | In `--headless` runs a guide still unlocks and is logged, but its book doesn't open, so it can't cover screenshots or block clicks. `--allow-pause` brings popups back |
| Name | Mod ID and folder `winterheart_probe`, feature name `winterheart-probe`, command `/probe` |
| Screenshots | Saved in `local/probe/`, which git already ignores. A script can give another folder |

## Steps

- [ ] Write the exact command list and syntax from the [Commands](#decisions) decision
- [ ] Create the mod with `./mod-src/_template/new-mod.sh winterheart_probe "Winterheart: Probe" "<description>" --dev`, and follow the [dev-only checklist](../features/winterheart-mod-template.md#dev-only-mods). Remove its `copyJarToMods` task, so the jar never lands in `mods/`
- [ ] Add `--probe` to `tools/run_pack`: build the jar if needed and load it from the build folder. Check that the mod loads with the flag and not without it
- [ ] Stop headless runs from pausing: `tools/run_pack` passes the headless setting and `--allow-pause`, the core mod ignores the pauses and adds the tick to replies, and `winterheart_guides` opens no popups. Test each cause, and check that a normal launch still pauses
- [ ] Looking: move the camera, hide the HUD, set the window size, take named screenshots, reload resources, and load an extra resource pack by path. Keep the changes out of `options.txt`
- [ ] Acting: use, attack and break as the player through the real input path, and count the items dropped. Click, type and press keys in an open screen. Log the sounds and particles the client receives
- [ ] Scripts: run a file of commands with waits and repeated blocks, and report the server's tick rate. Mark each run's output and its end in the log, so run-pack can tell runs apart. Add `--probe-script FILE` to `tools/run_pack`, with a timeout and exit codes
- [ ] Test every command in a `--headless --keep-running --probe` game, and run the headless load test with and without `--probe`. Check that nothing happens unless a command is used
- [ ] Update feature docs, feature map and docs index. Name the mod in rule 7 of `AGENTS.md`, `docs/features/run-pack.md` and the briefs in `.claude/skills/`, so agents use it instead of writing a probe. Correct what those files say about the hidden client barely ticking the server or pausing

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart_probe/`
- `docs/features/winterheart-probe.md`, `docs/feature-map.md`, `docs/README.md`
- `docs/features/run-pack.md`, `AGENTS.md`
- `.claude/skills/detailed-complete/SKILL.md`, `.claude/skills/quick-complete/SKILL.md`, `.claude/skills/bulk-todo/SKILL.md`
- `mod-src/winterheart/`, `mods/winterheart-1.0.0.jar`, `docs/features/winterheart-core.md`
- `mod-src/winterheart_guides/`, `mods/winterheart_guides-1.0.0.jar`, `docs/features/guides.md`
- `tools/run_pack/src/main.rs`, `tools/run_pack/src/launch.rs`
- `.gitignore` (only for the fallback in the [Jar](#decisions) decision)

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Asked for by the user while the cow prototype was being built. No CHANGELOG line is needed, as players never get this mod.
- 2026-12-30: The probe written for step 2 of the prototype was one 69-line class, `Probe.java`, in a temporary folder that may be gone by the time this starts. Its script commands were `wait`, `shot`, `reload`, `fov`, `size`, `hud`, `inv`, `close`, `slot`, `third`, `use`, `ticks` and `done`; any other line ran as a server command. It didn't count drops. Earlier probes did, and also logged sound and particle packets ([butchery-articulation](../features/butchery-articulation.md#changes)).
- 2026-12-30: The probe changes client options such as FOV and window size, which the game saves to the user's `options.txt`. How the mod avoids that: [User's options](#decisions).
- 2026-12-30: Commands: considered the prototype probe's commands plus drop counts, everything generic that past probes needed, that plus an API for other mods to add commands, and deciding after the prototype. The user chose the second: each group has already been written and thrown away at least once, and an API would put test code in mods that ship.
- 2026-12-30: Jar: considered tracking it in `mods/`, ignoring it there, and loading it from outside `mods/` with a run-pack flag. The user chose the last: it can't be exported, stays out of the user's own game, and load tests run without it. Forge 47.4.10's loader reads both arguments (seen in its bytecode), but no launch with them has been tried.
- 2026-12-30: Scripts: considered the game running the script while the caller watches the log, the same with run-pack waiting for it, and the shell sending each line. The user chose the second: one command per test that returns pass or fail. A `--send` reply is cut off after 30 s, too short for long scripts.
- 2026-12-30: Pausing: the user wants headless runs to be predictable, so that waiting always means time has passed. Considered no pausing while the probe is in use, none in any headless run with the tick in replies, a world frozen until a command advances it, and only reporting pauses. The user chose the second. 1.20.1 has no tick freeze, and script waits are already exact.
- 2026-12-30: Of the 17 logged run-pack games that stayed open at least 30 s after joining, 12 paused at least once (`Saving and pausing game...`). The logs don't say which were hidden. The game assumes it has focus until macOS reports a loss, so the pause menu opens at no fixed time. Commands are still answered while paused.
