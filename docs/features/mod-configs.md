# mod-configs

Settings for third-party mods, plus the starter kit, menus and pack load order.

## Files

- `config/` — mod settings
- `defaultconfigs/` — server config defaults copied into new worlds
- `config/packfinder/` — pack load order ([packfinder](packfinder.md))
- `config/starterkit/` — starter kit
- `config/fancymenu/` — menus
- `config/citadel-common.toml` — Citadel settings

## How it works

Each mod reads its own files from `config/`.

Only settings are tracked. Files that mods write out themselves (docs, examples, translations, themes, editor and session state) are ignored in [.gitignore](../../.gitignore) under `Config: written by mods`, and the mods recreate what they need on launch. When a mod is removed, delete its config in the same commit.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `April Fools Content` | `config/citadel-common.toml` | `false` (mod default `true`) | Citadel's April 1 content |
| `Welcome Message` | `config/Butchery.toml` | `false` (mod default `true`) | Butchery's message on first joining a world |
| `Skin Rack Yield` | `config/Butchery.toml` | `1.0` (mod default `2.0`) | Leather per skin from a skin rack. 1 is what Butchery 5.2 gave |
| `Salt Basin Yield` | `config/Butchery.toml` | `1.0` | Salt added by each of the basin's six stages |
| `Skin Drying Time` | `config/Butchery.toml` | `1800.0` | Ticks a wet skin takes to become leather |
| `Cow Carcass` | `config/Butchery.toml` | `false` (mod default `true`) | Cows drop Butchery's carcass. Off: ours replaces it ([carcasses](carcasses.md)) |
| `Pig Carcass` | `config/Butchery.toml` | `false` (mod default `true`) | Pigs drop Butchery's carcass. Off: ours replaces it ([carcasses](carcasses.md)) |
| `Sheep Carcass` | `config/Butchery.toml` | `false` (mod default `true`) | Sheep drop Butchery's carcass. Off: ours replaces it ([carcasses](carcasses.md)) |
| `Rabbit` | `config/Butchery.toml` | `false` (mod default `true`) | Rabbits drop Butchery's carcass. Off: ours replaces it ([carcasses](carcasses.md)) |
| `Chicken Carcass` | `config/Butchery.toml` | `false` (mod default `true`) | Chickens drop Butchery's carcass. Off: ours replaces it ([carcasses](carcasses.md)) |
| `Polar Bear` | `config/Butchery.toml` | `false` (mod default `true`) | Polar bears drop Butchery's carcass. Off: ours replaces it ([carcasses](carcasses.md)) |
| `Cod` | `config/Butchery.toml` | `false` (mod default `true`) | Killed cod drop Butchery's carcass. Off: [fishing](fishing.md) gives ours |
| `Salmon` | `config/Butchery.toml` | `false` (mod default `true`) | Killed salmon drop Butchery's carcass. Off: [fishing](fishing.md) gives ours |
| `Pufferfish` | `config/Butchery.toml` | `false` (mod default `true`) | No effect seen: Butchery's pufferfish [never drops](butchery-jei.md#gotchas). Off: [fishing](fishing.md) gives ours |
| `placementStateExceptions` | `config/carryon-common.toml` | adds `carcasses:carcass[pose]` | Carry On lays a hanging carcass down instead of refusing to place it ([carcasses](carcasses.md)). Read at startup |

## Changes

- 2027-01-01: Turned off Butchery's `Cod`, `Salmon` and `Pufferfish`, as fishing gives ours. Tests in [carcasses](carcasses.md).
- 2026-12-31: Turned off Butchery's `Polar Bear`, as polar bears now drop ours. Tests in [carcasses](carcasses.md).
- 2026-12-31: Turned off Butchery's `Chicken Carcass`, as chickens now drop ours. Tests in [carcasses](carcasses.md).
- 2026-12-31: Turned off Butchery's `Rabbit`, as rabbits now drop ours. Tests in [carcasses](carcasses.md).
- 2026-12-31: Turned off Butchery's `Sheep Carcass`, as sheep now drop ours. Tests in [carcasses](carcasses.md).
- 2026-12-30: Turned off Butchery's `Pig Carcass`, as pigs now drop ours. Tests in [carcasses](carcasses.md).
- 2026-12-30: Turned off Butchery's `Cow Carcass`, as cows now drop ours. Tests in [carcasses](carcasses.md).
- 2026-12-30: Added `carcasses:carcass[pose]` to Carry On's `placementStateExceptions`. Tests in [carcasses](carcasses.md).
- 2026-11-29: Documented Butchery 5.3.1's new content, all left as shipped. The `butchery:dragon` check: by static reading only the death of an ender dragon summons it, no biome modifier names it, and a test world held none.
- 2026-11-29: Butchery `butchery-5.2-forge-1.20.1.jar` → `butchery-5.3.1-forge-1.20.1.jar`; `mods.json` now takes it from Modrinth. In `config/Butchery.toml` the mod removed `Show Hints` and added `Welcome Message`, `Skin Rack Yield`, `Salt Basin Yield`, `Skin Drying Time`, and two that were left at `false`, `Show Hints (Temporarily Disabled)` and `Farmers Delight Knives Drop Carcasses`; `Welcome Message` and `Skin Rack Yield` are changed from their defaults. Jade added its `butchery:player_corpse_status` entry to `config/jade/`. Headless load test on a copy of `New World`, twice: pass, joined 32 s after the wait began each time; the second run left `config/Butchery.toml` unchanged and had 56 `ERROR` lines. New Butchery messages against the last 5.2 log: 20 missing models for `butchery:drainedplayercorpse` stages (expected), the old `butchery:rawhumanmeat` and `butchery:cookedhumanmeat` IDs dropped from the world, and the one-time config correction. Nothing was tried in game.
- 2026-11-29 — tracked `config/fancymenu/options.txt` and `config/defaultoptions/options.txt` (Default Options' shipped settings). The `.gitignore` rule `options.txt` matched at any depth; it is now `/options.txt`, which covers only the player's own file. Checked with `git check-ignore`; not tested in game. Pulling this commit overwrites a clone's own copies of the two files.
- 2026-11-26 — untracked mod-written files (OreSpawn docs, Streams Reflowing guides and examples, Konkrete translations, Better Caves READMEs, Starter Kit descriptions and inactive kits, FancyMenu themes and state, WorldEdit sessions). Deleted configs of mods that aren't installed: Alex's Mobs, Butchery Alex's Mobs, NuclearCraft, Almost Unified, AutoHUD, Biome Spawn Point, Distant Horizons, Forgematica, Ponder, Realistic Torches, Roughly Enough Items, Thin Air. Headless test (`--world "New World"`): pass, joined 29 s after the wait began; none of the deleted configs came back, no tracked config changed, and no config-related ERROR lines turned up in a keyword search. A fresh clone, where the ignored files are absent, was not tested.
- 2026-11-26 — disabled Citadel's April Fools content. Not tested in game.

## Gotchas

- The game writes `config/Butchery.toml` again at every start, with the same content as long as all values are valid. So edit it with the game closed, and compare it with git after a run.
- `Weighted Carcasses` does nothing since Butchery 5.3, which switched carcass weight off "temporarily". Carrying a carcass no longer slows the player. 5.3 also switched off its overlay hints.
- Butchery's `hunter` enchantment lets bows and crossbows drop carcasses. It does nothing here, because `Only Cleavers Drop Carcasses` is off and every kill already drops them.
- `butchery:elder_spike_trap` is craftable, like `butchery:spike_trap`. Neither is in `#winterheart:gore`.
- `butchery:dragon` is not a mob of its own: it is the falling body that turns into the carcass after an ender dragon dies.
