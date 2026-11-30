# butchery-fixes

Fixes things Butchery gets wrong, in two parts:

- A datapack fills block tags that Butchery reads but leaves missing, so sulfuric acid works on horse and wolf carcasses and a hammer breaks iron golem heads.
- The mod `winterheart_butchery_fixes` fixes carcasses that Butchery 5.3.1 can't bleed or butcher correctly, and the salt basin that stalls, with mixins.

## Files

- `mod-src/winterheart_butchery_fixes/`: the mod. `src/main/java/.../mixin/` holds the mixins; `CatBleeds.java` (ticks cat carcasses), `Cats.java` (cat IDs, drained flag), `BruteBleeding.java` (brute click), `CarcassUse.java` (block tick after a click), `BlueAxolotl.java`, `SaltBasin.java`, `Carcasses.java` (IDs and data keys)
- `mods/winterheart_butchery_fixes-1.0.0.jar`: the built jar
- `datapacks/winterheart_butchery/data/forge/tags/blocks/horse.json`: the 16 fresh and drained horse carcasses, zombie horses included
- `datapacks/winterheart_butchery/data/forge/tags/blocks/wolf.json`: the fresh and drained wolf carcass
- `datapacks/winterheart_butchery/data/butchery/tags/blocks/iron_heads.json`: the plain and repaired iron golem head
- `datapacks/winterheart_butchery/{pack.mcmeta,pack.properties,README.md,CHANGELOG.md}`: pack metadata and publishing text

## How it works

### Datapack

[packfinder](packfinder.md) loads the pack. Butchery checks the block tags itself, so no code is involved. The pack also holds the cut rules and effects of [butchery-articulation](butchery-articulation.md), under `data/winterheart_extra_gore/`.

| Tag | Read by | Result |
| --- | --- | --- |
| `forge:horse` | Butchery's horse acid logic (also reads `c:horse`) | An uncut carcass becomes `butchery:skeleton_horse_carcass` after 11 s |
| `forge:wolf` | Butchery's wolf acid logic (also reads `c:wolf`) | An uncut carcass becomes `butchery:wolf_skeleton` after 11 s |
| `butchery:iron_heads` | Butchery's head breaking | A hammer breaks the head and rolls `butchery:blocks/iron_heads_breakdown` (2 redstone, 1-8 iron nuggets, sometimes 1-3 iron ingots) |

The golem heads are also in `butchery:heads`, but `butchery:unbreakable_heads` keeps them out of that branch, so they reach the iron one.

[butchery-jei](butchery-jei.md) reads the same tags when JEI starts, so its acid and skull pages appear without a change to the mod.

### Mod

Server side logic; nothing is registered. `mods.toml` accepts exactly Butchery `5.3.1` and the mixins are required, so an update fails at load instead of silently losing the fixes.

| Fix | Butchery's behaviour | What the mod does |
| --- | --- | --- |
| Cats (all colours but all-black) | The block never ticks, so a click only sets `isBleeding` | `CatBleedingMixin` records the position in the level's saved data `winterheart_butchery_fixes_cat_bleeds`; each game tick `CatBleeds` calls Butchery's cat tick for it while its chunk ticks blocks, until the block is gone or no longer bleeding |
| Brown horse | No right-click, so the cleaver does nothing | `BrownHorseBlockMixin` adds `use`, which runs its bleeding procedure and makes sure a block tick is scheduled |
| Piglin brute | No right-click. Its bleeding procedure also starts a delayed bleed beside the block tick: 2000 mB in all, carrying on into a new brute corpse at the same position | `PiglinBruteBlockMixin` adds `use`, which calls our `BruteBleeding` instead: cleaver in the main hand (`forge:`/`c:cleaver`) on a hanging, not yet bleeding corpse sets `isBleeding`, swings and plays two sounds. Butchery's block tick does the rest |
| Blue axolotl | At the end of the bleed the fresh block is placed again | `AxolotlTickMixin` swaps a fresh blue carcass with `Timer` 450 or more for `butchery:drained_blue_axolotl_carcass`, with the same facing and pose. Stuck ones convert without more blood |
| Rabbit | Transfers blood every tick, filling the 16000 mB grate | `RabbitTickMixin` lets the transfer through only at `Timer` 45, 90, 135, 180 and 225 |
| Cats bled on a hook (all eleven) | The drained block lacks `isDrained` and ignores every tool until picked up and placed again | `CatTickMixin` sets `isDrained` when the cat tick leaves a drained cat |
| Salt basin | A check happens on one tick only; after a failed one the basin never advances | `BasinTickMixin` puts `Timer` back to `(stage - 1) * 1000` when the stage's check has passed by, so it comes again 1000 ticks later. A basin already stalled starts again |

The mixins were written clean-room, from a behaviour spec and measurements in a running game, without reading Butchery's compiled logic. Keep it that way: don't decompile the jar to change them. They call Butchery's procedures and copy none of its code.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |

The mod has no settings.

## Changes

- 2026-11-30: The pack gained the player corpse's cut effects ([butchery-articulation](butchery-articulation.md), tested there). No change to the tags or the mod.
- 2026-11-30: The pack gained the player corpse's cut rules ([butchery-articulation](butchery-articulation.md), tested there); its README, changelog and description mention them. No change to the tags or the mod.
- 2026-11-30: Added `winterheart_butchery_fixes` 1.0.0. Tested in a game started with `--keep-running` on a copy of `New World`, with a temporary probe mod (since removed) that right-clicked blocks as the player and watched blood grates:
  - Without the mod, every symptom in the table was reproduced except the cats' drained flag, found later (also on the all-black cat, without the mod).
  - With it: ten cats 500 mB and drained at tick 900, brown horse and piglin brute 1000 mB at 900, blue axolotl 500 mB at 450, rabbit 250 mB at 900; all-black cat, black horse, piglin, brown axolotl and cow as before. The fixed carcasses butchered to the end on the hook. Facing carried over, and two of a kind didn't speed each other up.
  - Reloading halfway still ended in the same results. A broken or replaced carcass got no more blood. A brown horse and a brute with their block tick removed bled. Stuck axolotls converted on load. A cat clicked before the mod was installed bled after a new click.
  - Salt: six salt in clear daytime; after rain, a covered sky or night at a check it advanced 1000 ticks later and finished; a basin stalled without the mod finished; a failed check survived a reload. Rain and night needed `/toggle_test` or `/customtime` ([time-system](time-system.md)). These ran before the brute and drained-flag changes, which don't touch the basin.
  - The world loaded with the jar removed.
  - Headless load test without the probe: pass, joined after 30 s, no errors from the mod.
  - **Not tested:** mouse clicks by hand, sounds and particles, `Instant Bleeding`, a multiplayer client.
- 2026-11-29: Checked on Butchery 5.3.1, which still ships none of the three tags. In game on a copy of `New World`, with a temporary probe mod, since removed: acid turned a black horse carcass into `butchery:skeleton_horse_carcass` and a wolf carcass into `butchery:wolf_skeleton`, and an iron hammer broke the plain and the repaired iron golem head.
- 2026-11-27: Added the pack. Headless load test (`New World`): pass, joined after 27 s, `Found new data pack winterheart_butchery`, and JEI went from 7 to 8 skull pages and from 25 to 27 acid pages, so the three tags load. No log errors about them. Pouring acid and hammering heads has not been tried in game.
- 2026-11-27: Zombie horses stay included (confirmed). Closed the todo on the user's word; no separate record of an in-game check of acid or the hammer.

## Gotchas

- Butchery's own `forge:horse_carcass` and `forge:drained_horse_carcass` block tags are uneven and not read by acid, so the IDs are listed instead of referencing them.
- Zombie horses are included on purpose, as in Butchery's `forge:horse_carcass`.
- As with other carcasses, acid used on one that has already been cut is spent and does nothing (from static reading).
- Recheck after updating Butchery: it may start shipping these tags, or fix the bugs. To update, test each fix against the new version, then change the version in `mods.toml` and `build.gradle`.
- A cat clicked before the mod was installed is not recorded: click it again, or pick it up and hang it again. Drained cats left on a hook before the mod must be picked up and placed again.
- The brute's click ignores `Instant Bleeding` (off in the pack), and a brute bled without a grate leaves no blood puddle.
- `BrownHorseBlockMixin` and `PiglinBruteBlockMixin` extend `Block` so that `reobfJar` renames `use` to `m_6227_`. Check with `javap` after a build change.
- Still broken in 5.3.1 and left alone: see the table in [butchery-jei](butchery-jei.md#gotchas). Two more, seen in code only and unreachable with the pack's config: with `Instant Bleeding` most carcasses give 50 mB instead of 1000, and with `Only Cleavers Drop Carcasses` a cleaver kill of a piglin drops an evoker corpse.
