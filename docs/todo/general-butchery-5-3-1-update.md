# general-butchery-5-3-1-update

Update Butchery from `butchery-5.2-forge-1.20.1.jar` to `butchery-5.3.1-forge-1.20.1.jar` ([CurseForge file 9112343](https://www.curseforge.com/minecraft/mc-mods/butchery/files/9112343)), and adapt everything in the pack that the update changes.

- **Feature:** `general` (touches butchery-jei, carcass-butchering, fishing, mod-configs, guides and structures; the jar diff below shows the rest unaffected)
- **Added:** 2026-11-28
- **Progress:** 10/12 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-11-29. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Re-checking 5.2 behaviour | Targeted static re-read: for everything [butchery-jei](../features/butchery-jei.md) and [carcass-butchering](../features/carcass-butchering.md) describe, re-read the 5.3.1 logic where its class differs from 5.2, then confirm in a running game (steps 4, 8 and 11) |
| `butchery:firstjoin` advancement | Keep. It has no display, so players never see it |
| `butchery:cleaver` item tag | `client/Tools.java` unchanged. The tag lists six Butchery cleavers that `forge:cleaver` already has |
| Retired `butchery:drainedplayercorpse` | In `datapacks/winterheart_structures/data/winterheart/structures/shipwreck.nbt`, replace it with `butchery:playercorpse` (`blockstate=0`, same facing, `ForgeData` `isDrained`). Document the leftover drained block. No model override and no conversion code. The item is not blacklisted in Item Obliterator. The same swap covers the two hanging corpses in `config/starterstructure/schematics/Spawn_v2.3.schem`, added while carrying out step 4 |
| Old item IDs in existing saves | No remapping. `butchery:rawhumanmeat` and `butchery:cookedhumanmeat` items in 5.2 saves are lost |
| `config/Butchery.toml` yields | `Skin Rack Yield` = 1 (as 5.2; the 5.3.1 default is 2). `Salt Basin Yield` = 1 and `Skin Drying Time` = 1800 ticks, the defaults, which match 5.2 |
| JEI yield values | `python/butchery_jei/gen_carcass_data.py` reads the three keys from `config/Butchery.toml`, as it does `Organs`. They are no longer fixed numbers in `processes.json` |
| JEI player corpse page | Drop `butchery:drainedplayercorpse`: the page shows `butchery:playercorpse` being hung, bled and cut. R/U on the old item no longer opens it |
| JEI player corpse preview | `client/CarcassModels.java` creates the stage's block entity on the client and draws it through Minecraft's block entity renderer dispatcher, naming no Butchery class. Default skin; sized from what the renderer draws; it shows the item if that fails |
| In-game checks | Claude drives logic with temporary probes and screenshots, then gives the user a short checklist for what needs real play, such as looks and mouse input |
| `Welcome Message` | Off (`false`) |
| `butchery:elder_spike_trap` | Keep as is, like `butchery:spike_trap`: not blacklisted, not in `winterheart:gore` |
| `hunter` enchantment | Leave it. Document that it has no effect while `Only Cleavers Drop Carcasses` is off |
| Butchery 5.3.1 bugs found during step 5 | Keep 5.3.1 and document them; no fix in the pack for now. The player should not encounter the carcasses that can't be bled, and the new player corpse is important. The rabbit grate bug is acceptable. A later fix is specified in [butchery-fixes-bleeding-mixins](butchery-fixes-bleeding-mixins.md) |

## What changed in 5.3.1

From the file page and a name-and-data diff of the two jars (2026-11-28, no code decompiled). The player corpse row also draws on static reading of its logic (2026-11-29, see Notes). The 5.3.1 changelog only lists fixes since 5.3: slim and regular player corpse models, enderman carcasses not draining, and enderman butchering particles.

| Area | Change | Affects us |
| --- | --- | --- |
| Metadata | Version `5.3.1`, Minecraft `[1.20.1]`, Forge, JEI optional, still `All Rights Reserved`. Released 2026-10-09, 17.9 MB | `mods.json` |
| Renamed items | `butchery:rawhumanmeat` → `butchery:raw_human_meat`, `butchery:cookedhumanmeat` → `butchery:cooked_human_meat` (loot tables, `butchery:meat` tag and recipes follow) | `python/butchery_jei/carcasses.json`, generated JEI data, `tools/guide_editor/registry_ids.json` |
| Player corpse | Bleeding keeps `butchery:playercorpse` and sets `isDrained`; cutting runs on that block, stages 0–20, drawn by `PlayercorpseRenderer` (with a slim model). `butchery:drainedplayercorpse` is still registered but nothing cuts it, breaking it drops nothing, and its stages 1–20 point at 20 removed models. Hanging a drained corpse item places stage 1; no survival source of that item was found. `butchery:blocks/playercorpse` now drops the corpse instead of air. `player_corpse_loot` lost a pool | Shipwreck structure, JEI player page, [articulation todo](butchery-articulation-random-cut-order.md) |
| Other loot | `creeper_cut_2_drop`: weight 100 → 25 plus a new entry. New `skin_rack_leather` and `elder_spike_trap` tables | JEI data (regenerate) |
| Axolotl carcasses | The five axolotl carcasses gained block entities. No renderer is registered for them | JEI previews should be unchanged (confirm) |
| Enderman | Draining fixed. Recipe `butchery:endermanheartrecipe` removed. `enderman_heart` gained a tooltip | JEI enderman page |
| New content | `butchery:elder_spike_trap` (block, item, recipe), `hunter` enchantment, `butchery:dragon` entity, `butchery:firstjoin` advancement, `structures/test_nether_house.nbt` (in no structure set), Jade integration, own mixin config, item tags `butchery:cleaver`, `butchery:heads`, `butchery:ranged_weapons` | See Decisions (step 9) |
| Config keys | Added `Multipliers` (section), `Salt Basin Yield`, `Skin Drying Time`, `Skin Rack Yield`, `Welcome Message`. Removed `Show Hints` | `config/Butchery.toml` |
| Unchanged | Block IDs (apart from the new trap), worldgen files (structure sets, biome modifiers, configured features), the three fish `*carcassdropProcedure` classes, key mapping classes, JEI integration file count. `forge:horse`, `forge:wolf` and `butchery:iron_heads` are still not shipped | Nothing to change in datapacks or structures for these (the shipwreck changes for the player corpse), `config/orespawn-worldgen.json`, `config/item_obliterator.json5`, keybindings or [butchery-fixes](../features/butchery-fixes.md) |

## Steps

- [x] Put `butchery-5.3.1-forge-1.20.1.jar` in `mods/` and remove `butchery-5.2-forge-1.20.1.jar`. Run `./fetch.sh --generate` and commit `mods.json` ([fetch](../features/fetch.md))
- [x] `config/Butchery.toml`: let the game add the new keys, keep our values, and drop `Show Hints`. Set `Welcome Message` to `false`. Set `Skin Rack Yield` to 1 and leave `Salt Basin Yield` (1) and `Skin Drying Time` (1800) at their defaults. Record them in [mod-configs](../features/mod-configs.md)
- [x] Headless load test (rule 7). Check `logs/latest.log` for new Butchery errors (5.2 already logged unparseable loot tables, see [run-pack](../features/run-pack.md)) and the mixin applying. Missing models for `butchery:drainedplayercorpse` stages 1–20 are expected
- [x] Player corpse: swap the shipwreck's `butchery:drainedplayercorpse` for a drained `butchery:playercorpse` ([structures](../features/structures.md)). In a running game, confirm the new flow and record each stage's tool, part and loot table, on the ground and on a hook. Check that the shipwreck corpse can be butchered and see how it looks
- [x] [butchery-jei](../features/butchery-jei.md): re-read the 5.3.1 logic for every behaviour the doc and its data files describe (carcass steps, tools and hanging differences, the other seven categories, the behaviour table under Gotchas) where the class differs from 5.2. Correct `python/butchery_jei/carcasses.json` and `processes.json` from it, including the player entry (no drained item, steps, `preview` states, `raw_human_meat`) and the enderman entry (draining now works). Make `gen_carcass_data.py` read `Skin Rack Yield`, `Salt Basin Yield` and `Skin Drying Time` from the config, showing the leather count on the tanning page. Rerun `python3 python/butchery_jei/gen_carcass_data.py` to pick up the loot changes, then rebuild `winterheart_butchery`. Update the doc's "read from the 5.2 jar" lines
- [x] Check JEI previews for the player corpse and the five axolotls. The player corpse has no block render shape, so `CarcassModels` shows it as an item: draw its stages through the block entity renderer dispatcher there (see Decisions), keeping the item as the fallback. The axolotls keep block models, so confirm they still draw
- [x] Compare JEI page counts with 5.2 (acid 27, skull 8, plus carcass, tanning, blood, bone meal, cleaning and salt)
- [x] [fishing](../features/fishing.md): the mixin targets still exist, but `ButcheryCarcassMixin` is `@Pseudo` and fails silently. Catch and kill a cod, salmon and pufferfish in game and confirm that no carcass drops
- [x] New content: keep the elder spike trap and the `hunter` enchantment as shipped, and document both. Check whether `butchery:dragon` spawns on its own (the jar ships no biome modifier for it)
- [x] [guides](../features/guides.md): run `/winterheart dump_ids`, copy the result over `tools/guide_editor/registry_ids.json`, and validate `datapacks/winterheart_guides/data/winterheart/guides/guides.json` in the guide editor
- [ ] In-game spot checks: butcher a cow on the ground and on a hook, drain and butcher an enderman, pour acid on a horse and a wolf, hammer an iron golem head, open every Winterheart Butchery JEI page
- [ ] Update every touched feature doc's Changes, re-read the changed logic behind [carcass-butchering](../features/carcass-butchering.md), correct the spec and mark it as covering 5.3.1, and add a CHANGELOG.md line with the jar name and version. Hand the player corpse findings to the [articulation todo](butchery-articulation-random-cut-order.md)

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mods.json`
- `config/Butchery.toml`
- `datapacks/winterheart_structures/data/winterheart/structures/shipwreck.nbt`
- `docs/features/structures.md`
- `config/worldedit/schematics/shipwreck.schem`
- `config/starterstructure/schematics/Spawn_v2.3.schem`
- `python/butchery_jei/carcasses.json`
- `python/butchery_jei/gen_carcass_data.py`
- `python/butchery_jei/processes.json`
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/processes.json`
- `mod-src/winterheart_butchery/src/main/java/io/github/soldierdonkey2/winterheart_butchery/client/CarcassModels.java`
- `mod-src/winterheart_butchery/src/main/java/io/github/soldierdonkey2/winterheart_butchery/client/TanningCategory.java`
- `mod-src/winterheart_butchery/src/main/java/io/github/soldierdonkey2/winterheart_butchery/client/Processes.java`
- `tools/guide_editor/registry_ids.json`
- `datapacks/winterheart_guides/data/winterheart/guides/guides.json`
- `docs/features/butchery-jei.md`
- `docs/features/carcass-butchering.md`
- `docs/features/fishing.md`
- `docs/features/mod-configs.md`
- `CHANGELOG.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-11-28: Butchery is All Rights Reserved. The diff above used file names, IDs, data JSON, lang keys and config key strings only. No code was decompiled, and no models or textures were copied.
- 2026-11-28: `winterheart_butchery`'s `mods.toml` accepts any Butchery version (`versionRange="*"`), so a breaking change won't stop the game loading. It will only show up in JEI pages and logs.
- 2026-11-28: The 5.3.1 jar was downloaded to a session scratchpad, which doesn't persist. Fetch it again from the file page to repeat the diff.
- 2026-11-29: Re-checking 5.2 behaviour. Options: in-game checks only, a targeted static re-read, or a full re-read. Chose targeted: logic classes for the cow, salt basin and blood grate differ between the jars, so spot checks would miss changes, and a full re-read mostly repeats unchanged work. Under the spec's clean-room rules, a session that does this re-read must not write the [articulation](butchery-articulation-random-cut-order.md) or [deer compat](butchery-compat-deer-mod.md) implementation.
- 2026-11-29: Static reading of the player corpse logic in both jars (nothing run in game). In 5.2 bleeding swapped `butchery:playercorpse` for `butchery:drainedplayercorpse`; in 5.3.1 no bleeding or cutting logic touches the drained block. The [articulation todo](butchery-articulation-random-cut-order.md) decision that only the drained corpse is involved no longer holds.
- 2026-11-29: Retired drained corpse. Options: edit the shipwreck only, also convert drained corpses in code, only document it, or stay on 5.2. Chose editing the shipwreck: it is the only survival case found, and the pack is unreleased, so creative and old-save corpses don't justify code. Revisit if the swapped corpse looks wrong. Restoring the 20 models was set aside: it fixes looks only and recreates files Butchery deleted.
- 2026-11-29: Static reading of yields in both jars: a skin rack gave 1 leather in 5.2 and gives `Skin Rack Yield` leather in 5.3.1; each of the basin's six salt stages adds `Salt Basin Yield`, so the default still totals 6 (the config comment says 5); `butchery:blocks/skin_rack_leather` is named by no class.
- 2026-11-29: JEI player corpse preview. Options: draw through the block entity renderer dispatcher, draw the whole hanging block model despite the invisible render shape, or leave the item. Chose the dispatcher: it is the only one that shows the cut stages. Untried; static reading shows `PlayercorpseRenderer` takes the stage from the block state and the skin from the block entity, and never reads `isDrained`, so the swapped shipwreck corpse should look undrained with a default skin.
- 2026-11-29: Jar swapped. `fetch --generate` sources 5.3.1 from Modrinth, because the CurseForge app didn't install it: `minecraftinstance.json` still lists 5.2. The game added one key the diff above missed, `Farmers Delight Knives Drop Carcasses` (default `false`, kept).
- 2026-11-29: The shipwreck was not the only survival case: the starter structure `Spawn_v2.3.schem` also held two drained corpses, at stage 1, which has no model. The earlier search covered `datapacks/` only. Swapped them the same way and edited `shipwreck.schem` too, so a re-export keeps the change. Stage table: [carcass-butchering](../features/carcass-butchering.md#player-corpse-531).
- 2026-11-29: **Paused during step 5: 13 carcasses can't be bled in 5.3.1.** Measured in game (each hung over a `butchery:blood_grate`, clicked with a cleaver, read after more than 1100 ticks): the ten `butchery:*_cat_carcass` colours other than `all_black_cat`, `blue_axolotl_carcass`, `regular_brown_horse_carcass` and `piglin_brute_corpse` stay undrained, so they can't be butchered. By static reading, 5.3 moved bleeding to block ticks: the cats never call theirs, the brown horse and piglin brute never start it on a click, and the blue axolotl's places the undrained block. 5.2 wired all of them. 5.3.1 is the newest release on Modrinth. Waiting for a decision on whether to keep the update.
- 2026-11-29: Other results for steps 5 and 12, measured in the same runs. Blood per carcass (mB): 500 for `all_black_cat`, chicken, the other four axolotls, phantom, turtle and wolf; 250 for bat and the frogs; 16000 for rabbit (a bug: it fills the whole grate); none for husk; 1000 for the rest. Drowned, zoglin and the zombie kinds fill `butchery:infected_blood`, but a bottle or bucket taken from that grate is ordinary blood. Enderman drains and butchers.
- 2026-11-29: Static reading for the remaining steps, not yet confirmed in game. Cutting procedures are unchanged apart from the player's. Timed bleeds last 900 ticks, except bat 250 and axolotls 450. The salt basin checks at every 1000 ticks, and a check that finds night, rain or no sky seems to stop it for good. `Instant Bleeding` now gives 50 mB for most carcasses. `butchery:dragon` is summoned only when an ender dragon dies, and falls to become its carcass.
- 2026-11-29: Step 8's kill half passed: three each of cod, salmon and pufferfish killed by a player dropped no carcass, while a cow did. Catching was not tested. From step 11, passed: cow hanging and lying, enderman, acid on horse and wolf, hammering both golem heads. `/winterheart dump_ids` ran for step 10, but its output was not kept in the repo.
- 2026-11-29: Undrainable carcasses. Options: go back to 5.2, keep 5.3.1 and drain them with a Winterheart mod, or keep 5.3.1 and document it. Chose documenting. Checked by reading the pack's files, not in game: the spawner's pools have no cat, horse, axolotl or piglin brute, villages, swamp huts and bastions (`nether_complexes`) are switched off, and the overworld map has only cold biomes. The exception is the rabbit grate bug: `minecraft:rabbit` is in `livestock_pool`.
- 2026-11-29: Catching a cod, salmon and pufferfish with a rod goes on the user's checklist: it needs real play.
- 2026-11-29: JEI page counts against 5.2: acid 27 and skull 8 unchanged; carcass 102 to 89 (the 13 that can't be bled); blood 4 to 2 (infected grates give ordinary blood); bone meal 3, cleaning 2, tanning 1 and salt 1 unchanged. The player corpse preview needs no fixed size: the renderer's vertices are measured.
