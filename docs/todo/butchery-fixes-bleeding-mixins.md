# butchery-fixes-bleeding-mixins

Fix the carcasses that Butchery 5.3.1 can't bleed correctly, with mixins in a Winterheart mod. This replaces the current choice of only documenting them ([update todo](general-butchery-5-3-1-update.md)). This file is also the clean-room spec the implementer works from.

- **Feature:** `butchery-fixes` ([doc](../features/butchery-fixes.md))
- **Added:** 2026-11-29
- **Progress:** 0/8 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

| Topic | Decision |
| --- | --- |
| Approach | Mixins into Butchery, chosen by the user on 2026-11-29 for these fixes only. It is an exception to the "no mixins into Butchery" rule of the [deer compat](butchery-compat-deer-mod.md) and [articulation](butchery-articulation-random-cut-order.md) todos, which keep it |
| When | Later. Until then 5.3.1 ships with the bugs documented |
| In scope | The 13 carcasses that never drain, and the rabbit that fills a whole blood grate |
| Not in scope | The [other known bugs](#other-known-bugs-not-in-scope), unless the user adds them |
| Mod | New mod `winterheart_butchery_fixes` (server side logic). `winterheart_butchery` stays client-only JEI |
| Butchery version | `mods.toml` accepts exactly `5.3.1`, and the mixins are required (not `@Pseudo`), so an update fails loudly instead of silently |

## Clean-room rules

- **Implementer:** a session or person that has not read Butchery's compiled logic. The session of 2026-11-29 that ran the update wrote this spec after reading it, so it must not implement it.
- **Sources:** this file, [carcass-butchering](../features/carcass-butchering.md), public IDs and a running game. Don't decompile Butchery or inspect its class contents. If something is missing or wrong, ask for this spec to be extended.
- **What this file holds:** behaviour, numbers, public IDs, and the class names and method signatures a mixin needs to attach to. No Butchery code.
- **What the mod holds:** our own code only. No Butchery code, models or textures. Calling a Butchery method is fine; copying its body is not.

## Spec

### Terms

| Thing | Meaning |
| --- | --- |
| Hanging carcass | A carcass block with `blockstate=1`, under `butchery:hook` or `butchery:rope` |
| Fresh, drained | Two different blocks, for example `butchery:black_cat_carcass` and `butchery:drained_black_cat_carcass` |
| Bleeding data | Keys in the carcass block entity's persistent data: `isBleeding` (boolean), `isDrained` (boolean), `Timer` (double, ticks bled) |
| Blood grate | `butchery:blood_grate`, up to 16 blocks straight below, 16000 mB tank |

Vanilla method names, official / runtime: `use` = `m_6227_`, `onPlace` = `m_6807_`, `tick` = `m_213897_`.

### How a working carcass bleeds in 5.3.1

1. Right-clicking the block runs the carcass's **bleeding procedure**. With a cleaver (`forge:cleaver` or `c:cleaver`) on a hanging fresh carcass it sets `isBleeding`.
2. While the block ticks, once per game tick, its **tick procedure** adds 1 to `Timer`, drips particles, puts 50 mB into the grate at set times, and at the end places the drained block and clears `isBleeding`.
3. Blocks that tick this way schedule themselves one tick ahead, from `onPlace` and again from each `tick`.

All procedures are static methods named `execute` in `net.mcreator.butchery.procedures`:

| Kind | Descriptor |
| --- | --- |
| Bleeding (right-click) | `(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V` |
| Tick | `(Lnet/minecraft/world/level/LevelAccessor;DDD)V` |
| `FillbloodgrateProcedure` (one 50 mB transfer) | `(Lnet/minecraft/world/level/LevelAccessor;DDD)V` |

Block classes are in `net.mcreator.butchery.block`.

### Wanted results

Each broken carcass must end up like its working sibling. "Fills" are 50 mB each, one every 45 ticks, starting at tick 45.

| Fresh block (`butchery:`) | Becomes | Fills | Total | Drained at tick | Sibling |
| --- | --- | --- | --- | --- | --- |
| `black_cat_carcass`, `british_shorthair_cat_carcass`, `calico_cat_carcass`, `jellie_cat_carcass`, `persian_cat_carcass`, `ragdoll_cat_carcass`, `red_cat_carcass`, `siamese_cat_carcass`, `tabby_cat_carcass`, `white_cat_carcass` | `drained_<same colour>_cat_carcass` | 10 | 500 mB | 900 | `all_black_cat_carcass` |
| `regular_brown_horse_carcass` | `drained_regular_brown_horse_carcass` | 20 | 1000 mB | 900 | `regular_black_horse_carcass` |
| `piglin_brute_corpse` | `drained_piglin_brute_corpse` | 20 | 1000 mB | 900 | `piglin_corpse` |
| `blue_axolotl_carcass` | `drained_blue_axolotl_carcass` | 10 | 500 mB | 450 | `brown_axolotl_carcass` |
| `rabbit_carcass` | `drained_rabbit_carcass` | 5 | 250 mB (as 5.2) | 900 | — |

The facing and the hanging pose carry over to the drained block.

### Fix 1: cats never drain

- **Symptom:** the click sets `isBleeding`, then nothing happens. No blood, no drained block.
- **Cause:** the ten blocks never tick. They have `use` only. The all-black cat block also has `onPlace` and `tick`.
- **Attach to:** bleeding `CatcarcassbleedingProcedure` (shared by all eleven colours), tick `CatcarcassOnTickUpdateProcedure` (handles all eleven). Block classes: `BlackcatcarcassBlock`, `BritishshorthaircatcarcassBlock`, `CalicocatcarcassBlock`, `JelliecatcarcassBlock`, `PersiancatcarcassBlock`, `RagdollcatcarcassBlock`, `RedcatcarcassBlock`, `SiamesecatcarcassBlock`, `TabbycatcarcassBlock`, `WhitecatcarcassBlock`.
- **Required:** while one of these carcasses has `isBleeding`, the cat tick procedure runs exactly once per game tick. Leave `AllblackcatcarcassBlock` alone, or it bleeds at double speed.
- **Suggested:** inject at the end of the bleeding procedure; if the block is one of the ten and now bleeding, record its position in our own per-level saved data. A server tick handler calls the tick procedure for each recorded position until the block is gone or no longer bleeding. This adds no methods to Butchery's blocks.
- **Careful:** carcasses already hung and clicked before the fix have `isBleeding` set but are not recorded. A new click may do nothing on them; picking them up and hanging them again is acceptable.

### Fix 2: brown horse and piglin brute ignore the cleaver

- **Symptom:** the click does nothing at all, and `isBleeding` is never set.
- **Cause:** the blocks tick (`onPlace` and `tick` are there and call the tick procedure) but have no `use`, so the bleeding procedure never runs.
- **Attach to:** blocks `RegularBrownhorsecarcassBlock` and `PiglinbrutecorpseBlock`. Bleeding `RegularbrownhorsecarcassbleedingProcedure` and `PiglinbrutecorpsebleedingProcedure`. Their tick procedures (`HorsecarcassOnTickUpdateProcedure`, `PiglinbrutecorpseOnTickUpdateProcedure`) need no change.
- **Required:** right-clicking either block runs its bleeding procedure with the clicked position and the player, as its sibling does, and the click counts as used (`InteractionResult.SUCCESS`). Butchering clicks on other blocks are unaffected.
- **Suggested:** a mixin that adds a `use` override to the two block classes. Check that the method is remapped to `m_6227_` in the built jar; a dev-only name would silently never be called.
- **Careful:** a carcass saved from a world before 5.3.1 may have no scheduled tick, because `onPlace` doesn't run again. When a click starts bleeding, make sure one tick is scheduled.

### Fix 3: blue axolotl never finishes

- **Symptom:** 500 mB reaches the grate, then the block stays `blue_axolotl_carcass` with `Timer` 450 and `isBleeding` false. Clicking again sets `isBleeding`, and `Timer` counts up for ever.
- **Cause:** at tick 450 the tick procedure places the fresh block where the other colours get their drained block.
- **Attach to:** tick `AxolotlcarcassOnTickUpdateProcedure` (all five colours).
- **Required:** the blue carcass becomes `drained_blue_axolotl_carcass` when its bleed ends, in the same state a brown one ends in (compare their block data with `/data get block`). A carcass already stuck (`Timer` of 450 or more, still fresh) converts too, without filling the grate again. The other four colours are unaffected, and an unclicked blue carcass never converts.
- **Suggested:** inject at the end of the tick procedure and check the block ID and `Timer`.

### Fix 4: rabbit fills the whole grate

- **Symptom:** one rabbit puts 16000 mB into an empty grate.
- **Cause:** the tick procedure calls the 50 mB transfer on every bleeding tick, not only at the set times.
- **Attach to:** the call to `FillbloodgrateProcedure.execute` inside `RabbitcarcassOnTickUpdateProcedure.execute`.
- **Required:** the transfer happens only when `Timer` is 45, 90, 135, 180 or 225. Draining still finishes at tick 900. No other carcass's transfers change.
- **Suggested:** `@Redirect` (or an equivalent wrapper) on that one call, reading `Timer` from the block entity at the same position.

## Acceptance checks

Run each over an empty `butchery:blood_grate`, with `Instant Bleeding` off.

1. Every carcass in [Wanted results](#wanted-results) turns into its listed drained block at its listed tick, and the grate holds the listed total.
2. Each drained result can be butchered to the end with the usual tools.
3. `all_black_cat_carcass`, `regular_black_horse_carcass`, `piglin_corpse`, `brown_axolotl_carcass` and `cow_carcass` behave as before the mod: same ticks, same totals.
4. Saving and reloading the world halfway through a bleed still ends in the listed result.
5. Breaking a bleeding carcass stops it: no further blood, no drained block appearing, no errors in the log. Placing another carcass in the same spot doesn't inherit its progress.
6. Two carcasses of the same kind bleeding at once don't speed each other up.
7. Removing the mod from `mods/` leaves the world loadable.

## Other known bugs (not in scope)

Found in the same update. Add them to this todo only if the user asks. The Reachable column assumes the pack's current config.

| Bug | Reachable | Fix route |
| --- | --- | --- |
| A grate holding `butchery:infected_blood` gives `butchery:bottle_of_blood` or `butchery:blood_bucket`, not the infected items. The grate's block data has `isInfectedButchery` | Yes (zombies) | Mixin: `BloodgratewithdrawbloodProcedure` (bleeding descriptor) |
| Hanging cow: the first body cut drops only organs, because it asks for the loot table `minecraft:cow_cut_1_drop` | Yes | No mixin: a datapack table `data/minecraft/loot_tables/cow_cut_1_drop.json` with the contents of `butchery:blocks/cow_cut_1_drop` |
| Salt basin: seen in code only. A stage seems to advance only if it is day, dry and under open sky on the exact tick its timer reaches a multiple of 1000, and one miss stalls the basin | Yes | Mixin: `BasinupdatetickProcedure`, descriptor `(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;)V`. Confirm in game first |
| `Instant Bleeding`: seen in code only. Most carcasses give 50 mB instead of 1000 | No (setting is off) | Mixin: `InstantfillbloodgrateProcedure`, `InstantfillinfectedbloodgrateProcedure` (tick descriptor) |
| A cleaver kill of a piglin drops an evoker corpse: seen in code only | No (`Only Cleavers Drop Carcasses` is off) | Mixin: `PiglincorpsedropProcedure` |
| Pufferfish death asks for the missing table `butchery:blocks/pufferfish_carcass_loot`: seen in code and data | No ([fishing](../features/fishing.md) blocks fish carcass drops) | Datapack table |

## Steps

- [ ] In a clean-room session, create `mod-src/winterheart_butchery_fixes/` from `mod-src/_template/new-mod.sh`, with mixin build setup as in `mod-src/winterheart_fishing/`
- [ ] Fix 1: cats
- [ ] Fix 2: brown horse and piglin brute
- [ ] Fix 3: blue axolotl
- [ ] Fix 4: rabbit
- [ ] Headless load test, then run every [acceptance check](#acceptance-checks) in a running game with a temporary probe or by hand
- [ ] JEI: in `python/butchery_jei/carcasses.json`, remove the `broken` marks from the 13 carcasses and give the rabbit `blood_mb` 250 without `broken_blood`. Run `python3 python/butchery_jei/gen_carcass_data.py` and rebuild `winterheart_butchery`
- [ ] Update `docs/features/butchery-fixes.md`, `docs/features/butchery-jei.md` (gotchas), the feature map, the docs index and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart_butchery_fixes/`
- `python/butchery_jei/carcasses.json`
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`
- `docs/features/butchery-fixes.md`
- `docs/features/butchery-jei.md`
- `docs/feature-map.md`
- `docs/README.md`
- `CHANGELOG.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-11-29: Written from static reading of `butchery-5.3.1-forge-1.20.1.jar`. Measured in game: all the symptoms in fixes 1-4. Causes and signatures come from the reading and have not been tested with a mixin.
- 2026-11-29: Before starting, check whether a newer Butchery release has fixed these. If it has, drop this todo and update instead.
