# general-butchery-5-3-1-update

Update Butchery from `butchery-5.2-forge-1.20.1.jar` to `butchery-5.3.1-forge-1.20.1.jar` ([CurseForge file 9112343](https://www.curseforge.com/minecraft/mc-mods/butchery/files/9112343)), and adapt everything in the pack that the update changes.

- **Feature:** `general` (touches butchery-jei, carcass-butchering, fishing, mod-configs and guides; the jar diff below shows the rest unaffected)
- **Added:** 2026-11-28
- **Progress:** 0/12 (keep in sync with the row in [../TODO.md](../TODO.md))

## What changed in 5.3.1

From the file page and a name-and-data diff of the two jars (2026-11-28, no code decompiled). The 5.3.1 changelog only lists fixes since 5.3: slim and regular player corpse models, enderman carcasses not draining, and enderman butchering particles.

| Area | Change | Affects us |
| --- | --- | --- |
| Metadata | Version `5.3.1`, Minecraft `[1.20.1]`, Forge, JEI optional, still `All Rights Reserved`. Released 2026-10-09, 17.9 MB | `mods.json` |
| Renamed items | `butchery:rawhumanmeat` → `butchery:raw_human_meat`, `butchery:cookedhumanmeat` → `butchery:cooked_human_meat` (loot tables, `butchery:meat` tag and recipes follow) | `python/butchery_jei/carcasses.json`, generated JEI data, `tools/guide_editor/registry_ids.json` |
| Player corpse | `butchery:playercorpse` stages now run 0–20 and all share one model. New `PlayercorpseRenderer`, `PlayercorpseCustomBakedModel` and a slim model draw the parts in code. The 20 `drainedplayercorpseblockstates_blockstate_*` models were removed, but `butchery:drainedplayercorpse` and its blockstate (which still points at them) remain. `butchery:blocks/playercorpse` now drops the corpse instead of air. `player_corpse_loot` lost a pool | JEI player page, [articulation todo](butchery-articulation-random-cut-order.md) |
| Other loot | `creeper_cut_2_drop`: weight 100 → 25 plus a new entry. New `skin_rack_leather` and `elder_spike_trap` tables | JEI data (regenerate) |
| Axolotl carcasses | The five axolotl carcasses gained block entities | JEI previews may now show as items |
| Enderman | Draining fixed. Recipe `butchery:endermanheartrecipe` removed. `enderman_heart` gained a tooltip | JEI enderman page |
| New content | `butchery:elder_spike_trap` (block, item, recipe), `hunter` enchantment, `butchery:dragon` entity, `butchery:firstjoin` advancement, `structures/test_nether_house.nbt` (in no structure set), Jade integration, own mixin config, item tags `butchery:cleaver`, `butchery:heads`, `butchery:ranged_weapons` | Decide per item (step 9) |
| Config keys | Added `Multipliers` (section), `Salt Basin Yield`, `Skin Drying Time`, `Skin Rack Yield`, `Welcome Message`. Removed `Show Hints` | `config/Butchery.toml` |
| Unchanged | Block IDs (apart from the new trap), worldgen files (structure sets, biome modifiers, configured features), the three fish `*carcassdropProcedure` classes, key mapping classes, JEI integration file count. `forge:horse`, `forge:wolf` and `butchery:iron_heads` are still not shipped | Nothing to change in datapacks, structures, `config/orespawn-worldgen.json`, `config/item_obliterator.json5`, keybindings or [butchery-fixes](../features/butchery-fixes.md) |

## Steps

- [ ] Put `butchery-5.3.1-forge-1.20.1.jar` in `mods/` and remove `butchery-5.2-forge-1.20.1.jar`. Run `./fetch.sh --generate` and commit `mods.json` ([fetch](../features/fetch.md))
- [ ] `config/Butchery.toml`: let the game add the new keys, keep our values, and drop `Show Hints`. Decide on `Welcome Message` (suggest off) and on the `Multipliers`, salt basin and skin rack values. Record them in [mod-configs](../features/mod-configs.md)
- [ ] Headless load test (rule 7). Check `logs/latest.log` for new Butchery errors, missing models for `butchery:drainedplayercorpse`, and the mixin applying (5.2 already logged unparseable loot tables, see [run-pack](../features/run-pack.md))
- [ ] In a running game, work out the new player corpse flow: does it still drain into `butchery:drainedplayercorpse`, or is it cut up as `butchery:playercorpse` through stages 1–20? Record each stage's tool, part and loot table, on the ground and on a hook
- [ ] [butchery-jei](../features/butchery-jei.md): update the player entry in `python/butchery_jei/carcasses.json` (fresh/drained IDs, steps, `preview` states, `raw_human_meat`), and recheck the enderman entry (draining now works). Rerun `python3 python/butchery_jei/gen_carcass_data.py` to pick up the loot changes, then rebuild `winterheart_butchery`. Update the doc's "read from the 5.2 jar" lines
- [ ] Check JEI previews for the player corpse and the five axolotls. They are now drawn by block entity renderers, so `CarcassModels` may show them as items. Fix it there if they look wrong
- [ ] Compare JEI page counts with 5.2 (acid 27, skull 8, plus carcass, tanning, blood, bone meal, cleaning and salt). Add `butchery:cleaver` to the tool tags read by `client/Tools.java` if it adds anything that `forge:cleaver` and `c:cleaver` don't
- [ ] [fishing](../features/fishing.md): the mixin targets still exist, but `ButcheryCarcassMixin` is `@Pseudo` and fails silently. Catch and kill a cod, salmon and pufferfish in game and confirm that no carcass drops
- [ ] New content: decide on the elder spike trap (keep it, remove it with Item Obliterator, or add it to `winterheart:gore` in `datapacks/winterheart_survival`), the `hunter` enchantment, the `firstjoin` advancement and the dragon entity. Check whether `butchery:dragon` spawns on its own
- [ ] [guides](../features/guides.md): run `/winterheart dump_ids`, copy the result over `tools/guide_editor/registry_ids.json`, and validate `datapacks/winterheart_guides/data/winterheart/guides/guides.json` in the guide editor
- [ ] In-game spot checks: butcher a cow on the ground and on a hook, drain and butcher an enderman, pour acid on a horse and a wolf, hammer an iron golem head, open every Winterheart Butchery JEI page
- [ ] Update every touched feature doc's Changes, mark [carcass-butchering](../features/carcass-butchering.md) as covering 5.3.1, and add a CHANGELOG.md line with the jar name and version. Hand the player corpse findings to the [articulation todo](butchery-articulation-random-cut-order.md)

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mods.json`
- `config/Butchery.toml`
- `python/butchery_jei/carcasses.json`
- `python/butchery_jei/processes.json`
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/processes.json`
- `mod-src/winterheart_butchery/src/main/java/io/github/soldierdonkey2/winterheart_butchery/client/CarcassModels.java`
- `mod-src/winterheart_butchery/src/main/java/io/github/soldierdonkey2/winterheart_butchery/client/Tools.java`
- `datapacks/winterheart_survival/data/winterheart/tags/blocks/gore.json`
- `config/item_obliterator.json5`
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
