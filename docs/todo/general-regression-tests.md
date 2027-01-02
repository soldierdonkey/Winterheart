# general-regression-tests

Keep useful tests and rerun them. Today most in-game checks are temporary probes that are deleted after one use, so nothing notices when a later change breaks what they proved. Checks that need the game become scripts for the [probe mod](general-dev-probe-mod.md), and pure rules get unit tests that run without the game.

- **Feature:** `general`
- **Added:** 2027-01-02
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

Without the game, can start now:

- [ ] List the rules worth testing in our mods, and which can be separated from Minecraft classes. First candidates: the day length and phase formulas in `winterheart_time`, and the cutting order and drops in `carcasses`
- [ ] Add JUnit to `mod-src/_template/build.gradle` and to the mods chosen, as `mod-src/packfinder/build.gradle` has it
- [ ] Move the chosen rules into classes without Minecraft types where needed, with no change in behaviour, and write their tests. Show that each test fails when its rule is broken
- [ ] Add one command that runs the unit tests of every mod that has them, and exits non-zero if any fails

In the game, after [general-dev-probe-mod](general-dev-probe-mod.md) is done:

- [ ] Choose where the scripts are kept, and how each gets a known start: which world it copies, and its time, mobs and sanity
- [ ] Turn the most valuable past probes into scripts that check their own result. The feature docs' Changes entries say what they did. Start with one each for carcasses, the sanity and mob spawn switches, and guides
- [ ] Add one command that runs all the scripts in one hidden game on a copy of the world, and lists which passed and failed
- [ ] Update feature docs, feature map and docs index. Add to `AGENTS.md` and the skills when to run each command, and that a bug fix brings a test where one is possible

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/_template/build.gradle`
- `mod-src/winterheart_time/`, `mod-src/carcasses/` (a submodule), and other mods chosen in the first step
- `tools/run_pack/`
- `AGENTS.md`, `.claude/skills/`
- `docs/features/run-pack.md`, `docs/features/winterheart-mod-template.md`, `docs/feature-map.md`, `docs/README.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2027-01-02: From a comparison with the `roblox-proc` repo, whose tests are kept and rerun on every game. Only `packfinder` has unit tests here.
- 2027-01-02: Screenshots still need someone to look at them. A script can only check what it can count or read, such as drops, blocks, log lines and replies.
- 2027-01-02: The probe mod's todo says that checks specific to one mod still get a temporary probe. This doesn't change that: only checks that its generic commands can express become scripts.
