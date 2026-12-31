# test-utils

Testing helpers: `/winterheart sanity off` and `/winterheart mob_spawns off` keep the sanity systems and mobs the tester didn't spawn out of a test; `/toggle_test` freezes the custom time at noon and blocks mob spawns; right-clicking some vanilla items prints or changes sanity and temperature.

## Files

- `mod-src/winterheart/src/main/java/io/github/soldierdonkey2/winterheart/api/TestMode.java`: `/toggle_test` (op), the spawn block, and `TestMode.enabled()`.
- `mod-src/winterheart/src/main/java/io/github/soldierdonkey2/winterheart/api/TestItems.java`: the right-click diagnostics.

- `mod-src/winterheart/src/main/java/io/github/soldierdonkey2/winterheart/api/TestSwitches.java`: the `/winterheart sanity` and `/winterheart mob_spawns` commands, their state and the spawn filter.
- `mod-src/winterheart/src/main/java/io/github/soldierdonkey2/winterheart/mixin/SanityCapMixin.java`, `mod-src/winterheart/src/main/resources/winterheart.mixins.json`: hold a player's sanity while it is off.
- `mod-src/winterheart/src/main/java/io/github/soldierdonkey2/winterheart/api/Sanity.java`: reads 100 while sanity is off.
- `mod-src/winterheart_spawning/src/main/java/io/github/soldierdonkey2/winterheart_spawning/Spawner.java`: stops while mob spawns are off.
- `mods/winterheart-1.0.0.jar`, `mods/winterheart_spawning-1.0.0.jar`: the built jars.

## How it works

### Sanity and mob spawn switches

| Command (permission 2) | Effect |
| --- | --- |
| `/winterheart sanity off` / `on` | Turns the sanity systems off or on |
| `/winterheart mob_spawns off` / `on` | Turns mobs that the tester didn't spawn off or on |
| `/winterheart sanity query`, `/winterheart mob_spawns query` | Prints the state |

- Every command ends by printing the state (`[Test] Sanity ON`), so running one twice gives the same state and the same reply. The two are independent of each other and of `/toggle_test`.
- Neither is saved. Both are on whenever a world loads (`ServerAboutToStartEvent`), so a forgotten switch can't disable the game in a real save.

**Sanity off.** All of the Sanity Dimension mod reads and writes a player's sanity through `getSanity` and `setSanity` of its capability class, on the server and the client. `SanityCapMixin` makes the first return "fully sane" and the second do nothing. This stops the drain and the gain, ours included (they go through `/sanity set`), and the shaders, overlays and sounds. No stalkers spawn, and [`SanityDespawn`](sanity.md) removes those already there within a second. The [seppuku](seppuku.md) trigger never fires. The brain on the HUD stays, showing a sane player. The stored value is frozen and saved with the player. Turned on again, everything continues from it: at 10 or less the seppuku animation plays.

**Mob spawns off.** `EntityJoinLevelEvent` fires for every entity that is added to a level. The handler cancels it for a `Mob`, and logs `[Test] Blocked minecraft:zombie at (x, y, z)`, unless one of these holds:

1. The mob was saved in a chunk.
2. It was already in the world while spawns were off (`known`, by UUID). A mob that goes through a portal or is put down with Carry On is added again.
3. The tester made it: the call stack contains `/summon`, a spawn egg, a dispenser, a mob bucket, breeding, a thrown egg, or a pumpkin or wither skull that completes a golem or wither (`TESTER`). The spawn type can't tell, because `/summon` with NBT sets none.
4. It is what another mob turned into (`LivingConversionEvent.Pre`), such as a pig struck by lightning.

So natural spawns, spawner blocks, structures, raids, stalkers and anything another mod adds are blocked. The scripted [spawner](mob-spawning.md) stops by itself, because a blocked wendigo would still count as that day's. Mobs already there stay: `/kill @e[type=!player]` removes them.

### /toggle_test and diagnostics

- `/toggle_test` flips an in-memory flag (off after a restart). When turned on it runs `time set 6000`. While on: the time system doesn't tick, and `MobSpawnEvent.FinalizeSpawn` is cancelled. The scripted spawner checks `TestMode.enabled()` itself.
- Diagnostics: nether star = sanity +10, netherite ingot = sanity -10, quartz = temperature +5 (each prints before and after), end portal frame prints current and previous sanity, nether brick prints a line.

## Changes

- 2026-12-30: Added `/winterheart sanity on|off|query` and `/winterheart mob_spawns on|off|query`. The core mod has a mixin config now. Binaries: `mods/winterheart-1.0.0.jar`, `mods/winterheart_spawning-1.0.0.jar`. Tested on `Carcass Test` in the hidden client with a temporary probe mod that keeps the server at 20 ticks a second:
  - **Sanity.** On, at 0 for 20 s: bleached picture, black brain, 2 stalkers, the insanity and heartbeat sounds at full loudness. Off: normal picture and brain within 4 s, no stalkers, both sounds at 0. Hurting a pig 15 times, `/sanity set` and `/sanity add` left the stored value at 0.88 (on, 5 hits took it from 0.50 to 0.56). At sanity 5 the player stood for 15 s while off, and was in the seppuku animation 11 s after `on`. After leaving and reopening the world, and after a restart, both switches were on and the stored 0.6 was kept.
  - **Spawns off.** A pig spawner block for 10 s, 20 s of day, 30 s at sanity 0 and 30 s of midnight added no mob to the 59 there. The log had 13 blocked pigs and 5 blocked stalkers, and the scripted spawner did nothing. With both on, the same gave 13 pigs from the spawner in 10 s, scripted flocks and 2 stalkers. On natural ground at midnight with `doMobSpawning true`: 0 mobs in 30 s while off, 101 while on.
  - **Still appear while off:** `/summon` plain, with NBT and through `execute`; a spawn egg on the ground, on a pig and from a dispenser; a cod from a bucket; chickens from 32 thrown eggs; a calf and a goat kid (parents put in love with NBT, not fed); an iron golem from a placed pumpkin; the zombified piglin of a pig struck by lightning; a pig sent to the Nether; a pig put down with Carry On; 150 cows saved in a far chunk.
  - Each command given twice gave the same reply. `/toggle_test` works as before.
  - **Client headless (rule 7)** with four of the commands as `--run`: joined in 29 s, exit 0, 56 ERROR lines, same as before, no mixin warning from `winterheart`.
  - **Not tested:** mobs from structures, raids and new chunks (new chunks brought none here with spawns on either), a built wither, and a MineZero rewind while a switch is off.
- 2026-11-22: Ported from `kubejs/server_scripts/utils/test_mode.js` and `tests.js` to the core mod (step 4 of the closed todo `general-kubejs-removal`). The spawn block uses `FinalizeSpawn` instead of KubeJS's `checkSpawn`. Tested: `/toggle_test` registered. The flag, the spawn block and the items weren't exercised.

## Gotchas

- While sanity is off, `/sanity set` and `/sanity add` report success but change nothing. Sleeping then records 100 as the morning's sanity (`previous_sanity_<uuid>`).
- Mobs that would have come with new chunks or structures while spawns are off don't come later.
- Turtle eggs, frogspawn and sniffer eggs hatch into nothing while spawns are off.
- A mob that wasn't in the world when spawns were turned off, such as one being carried with Carry On, is lost when it is put down.
- A mob that a mod swaps for another without `LivingConversionEvent` disappears while spawns are off.
- A mod that runs `/summon` itself gets through. None was found in the jars of `mods/`, but Butchery and Gore Edition weren't looked at.
- With `doMobSpawning true`, natural spawning keeps trying while spawns are off, and each try is a log line (over 7000 in 30 s at night). The pack sets it to `false`.
- `/toggle_test` blocks every spawn that has a spawn type, so a plain `/summon` and spawn eggs too. Use `/winterheart mob_spawns off` for tests with those.
- Stalkers only spawn where the ground is higher than the player's feet, so a flat test platform gets none even at sanity 0.
