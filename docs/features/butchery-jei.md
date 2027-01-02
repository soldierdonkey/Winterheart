# butchery-jei

Eight JEI categories for Butchery's hard-coded processes: tanning, skull crushing, acid, salt, blood collection, special bone meals, cleaning, and `winterheart_butchery:carcass`, showing Butchery's carcass workflows as one scrollable page per carcass: 102 pages: one for each carcass and humanoid corpse that can be butchered (colour variants separately, plus the skinned cat, pufferfish and ravager), and five for iron golems (the corpse, the repaired golem, and its arms, body and legs). The cow's behaviour is described in [carcass-butchering](carcass-butchering.md), which also holds the plan for [custom butchering](carcass-butchering.md#jei-support-planned).

## Files

- `mod-src/winterheart_butchery/`: the client-only mod. `client/ButcheryJei.java` (JEI plugin), `client/CarcassCategory.java` (slots), `client/CarcassWidget.java` (scrolling page), `client/CarcassModels.java` (entity and carcass rendering), `client/Tools.java` (tool tags), `client/CountlessItemRenderer.java` (ranged drop icons), `client/Carcass.java` (data)
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`: generated page data
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/lang/en_us.json`: labels and tooltips
- `python/butchery_jei/carcasses.json`: hand-kept table of each carcass's items, mob, preview stages, tools and loot tables
- `python/butchery_jei/processes.json`: hand-kept rules for every process but butchering
- `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/processes.json`: generated data for those
- `mod-src/winterheart_butchery/src/main/java/io/github/soldierdonkey2/winterheart_butchery/client/`: also `Processes.java`, `ProcessCategory.java`, `TanningCategory.java`, `SkullCategory.java`, `AcidCategory.java`, `SaltCategory.java`, `BloodCategory.java`, `BonemealCategory.java`, `CleaningCategory.java`
- `python/butchery_jei/gen_carcass_data.py`: adds the drops to that table and writes the mod's `carcasses.json`
- `mods/winterheart_butchery-1.0.0.jar`: built jar
- `config/jei/recipe-category-sort-order.ini`: JEI added the category to its order

## How it works

Butchery hard-codes which steps a carcass has, so `python/butchery_jei/carcasses.json` records them (read from the 5.2 jar, then re-read from 5.3.1 wherever its logic differs). Loot tables are not sent to the client, so `gen_carcass_data.py` reads each step's tables from the jar (or a datapack override) and writes the drops into the mod's `assets/winterheart_butchery/jei/carcasses.json`, using `Organs`, `Instant Bleeding`, `Farmers Delight`, `Skin Rack Yield`, `Salt Basin Yield` and `Skin Drying Time` from `config/Butchery.toml`. `processes.json` goes through the same script. The plugin reads both when JEI starts. Tools come from the item tags `forge:`/`c:cleaver`, `forge:`/`c:skinning_knives` and `butchery:boss_tool`; knives that are also cleavers are left out of the skinning slot. The mob and carcass are drawn from the game's own entity and block models, so no Butchery assets are copied. A stage with no block model, such as the player corpse, is drawn by the renderer Butchery registered for it, through Minecraft's block entity renderer dispatcher; its size is measured from what the renderer draws, and the item is shown if that fails. Block previews face the viewer and sway 30 degrees either way (`CarcassModels.angle`). With [butchery-articulation](butchery-articulation.md) installed, the player corpse's renderer is Winterheart's, so its stages show the gore. In the world its cuts then come in random order; the page keeps listing Butchery's order, and the drops are the same. The player corpse page draws a default-skin player. The player's head is not rolled from a loot table, so the table lists it under `gives`.

### Carcasses Butchery can't bleed

[butchery-fixes](butchery-fixes.md) makes every carcass bleed in 5.3.1, so all of them have a page. A carcass marked `broken` in `python/butchery_jei/carcasses.json` gets no page, and `broken_blood` keeps one off the blood pages; none is marked now. The salt page assumes the same mod's retry of a failed check.

Spider and cave spider pages preview the carcass laid down, because Butchery's hanging spider models cross the legs through each other.

Iron golems are taken apart with a hacksaw (`forge:`/`c:hacksaw`). A step that takes several clicks (iron golems 3, chicken plucking 4) says so on its tool slot, and its drops are the total over those clicks.

Steps list only what drops without Looting. The repaired golem page has a repair step in place of bleeding: the corpse and 3 iron ingots are its inputs. Each golem part page takes either the plain or the repaired part.

A slot with a range label (`5-6`) hides the item's stack count, which holds the minimum for JEI++, so the two don't overlap.

A page shows the steps for a carcass **laid down**. Where a hung carcass gives different totals, a footer line says so and lists them on hover.

### Tanning, skull crushing and acid

| Category | Pages | Inputs | Outputs | Behaviour shown |
| --- | --- | --- | --- | --- |
| `winterheart_butchery:tanning` | 1, cycling the 28 skins | skin, salt | `minecraft:leather` | Place on `butchery:skin_rack`, salt (`forge:`/`c:salt`), then wet with a wet `butchery:sponge` or `butchery:rag`, wait 90 s (`Skin Drying Time`), take the leather |
| `winterheart_butchery:skull` | 1 per drop group (8) | placed head | the group's drops | One right-click with a hammer (`forge:`/`c:hammer`) |
| `winterheart_butchery:acid` | 1 per skeleton (27) | uncut carcass, `butchery:bottle_of_sulfuric_acid` | skeleton | 11 s; the glass bottle comes back, shown but not an output so JEI++ doesn't offer acid as a bottle source |

Which heads and carcasses a page lists comes from Butchery's block tags when JEI starts. Each head goes to the first group that matches, in the order of `processes.json`. A group or result whose tags are empty gets no page.

### Salt, blood, bone meals and cleaning

| Category | Pages | Inputs | Outputs | Behaviour shown |
| --- | --- | --- | --- | --- |
| `winterheart_butchery:salt` | 1 | water bucket | 6 `butchery:salt` (6 stages × `Salt Basin Yield`) | A check every 50 s needs daytime, open sky and no rain or snow; a failed one is retried ([butchery-fixes](butchery-fixes.md)). Salt is taken once the water is gone. The bucket comes back (tooltip) |
| `winterheart_butchery:blood` | 2: bottle and bucket | 1 carcass, 3 glass bottles or 1 bucket | 3 `butchery:bottle_of_blood` or 1 `butchery:blood_bucket` | A 1000 mB carcass bled over `butchery:blood_grate`; a bottle takes 333 mB |
| `winterheart_butchery:bonemeal` | 3 | bone meal, the block it changes | ice only | `butchery:icey_bone_meal`: water to ice. `butchery:sculkbonemeal`: grass block to sculk, 20%. `butchery:wither_bone_meal`: top of a rose bush to wither rose, 20%, else destroyed |
| `winterheart_butchery:cleaning` | 2: rag, sponge | the dry tool | none | A water source or water cauldron gives 5 or 10 cleans; each removes one `butchery:blood_puddle` |

The carcass counts as a blood input, so JEI++ prices blood honestly; a tree that needs both blood and meat counts a carcass for each. Carcasses that bleed less than 1000 mB (500: cats, chicken, axolotls, phantom, turtle, wolf; 250: bat, frogs, rabbit) are listed on hover with their amount, not as inputs. Husks bleed sand. Zombie kinds, drowned and zoglins fill the grate with `butchery:infected_blood`, but what is taken out is ordinary blood, so they share the blood pages. Which carcasses these are comes from `blood` and `blood_mb` in `python/butchery_jei/carcasses.json`; with `Instant Bleeding` most give 50 mB (`blood_mb_instant` names the ones that give 250).

Sculk and wither rose are shown in a render-only slot with an invisible output: R finds the page, JEI++ doesn't plan around a 20% change. The wet tool on a cleaning page is shown only. `CarcassModels.drawWater` draws the water block, which has no block model, and `drawHoldingWater` colours the water in the basin. Both use vanilla's default blue: outside a biome the pack's water colour comes out olive (`3a3d2e`), and the basin's comes out white. The basin is also tilted further (50 degrees) and lit from above (`lightFromAbove`), because the item lights leave its floor too dim to show the salt. The blood puddle preview is drawn three times brighter. A zoglin carcass's bare bone leg is part of Butchery's texture, not a rendering fault.

### Slot roles

[JEI++](https://www.curseforge.com/minecraft/mc-mods/jei-plus-plus) builds recipe trees from input and output slots only.

| Slot | Role | Effect |
| --- | --- | --- |
| Fresh carcass | input, plus an invisible output | A tree for any drop costs one carcass |
| Every drop | output | Count is the guaranteed minimum (1 for a drop that isn't guaranteed); the range is drawn on the slot |
| Tools, `butchery:hook`, `butchery:rope` | catalyst | Never counted |
| Drained or repaired carcass | catalyst, plus an invisible output | Never counted |
| Repair material | input | Counted: 3 iron ingots for a repaired golem |

Looking up a fresh or drained carcass with R (recipes) or U (uses) opens the page. Skinning a cat leaves `butchery:cat_carcass`, which is an output of each cat page and the input of the skinned cat page, so a tree for skinned cat meat runs through both. JEI++ ignores the invisible outputs, because its tree only accepts a recipe whose output slots produce the item.

### Scrolling

JEI's scroll widgets take only a uniform slot grid or plain text, so `CarcassWidget` is a custom `ISlottedRecipeWidget` that owns every slot, moves them as it scrolls and clips to the viewport. The viewport height is chosen from the window height (`CarcassCategory.getHeight`); the page scrolls only when it doesn't fit. Wheel and scroll bar both work the offset.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `Organs` | `config/Butchery.toml` | true | Whether organ drops are listed (needs regenerating) |
| `Instant Bleeding` | `config/Butchery.toml` | false | Drops the bleed time from the label; blood amounts become the instant ones (needs regenerating) |
| `Skin Rack Yield` | `config/Butchery.toml` | 1 | Leather on the tanning page (needs regenerating) |
| `Salt Basin Yield` | `config/Butchery.toml` | 1 | Salt on the salt page (needs regenerating) |
| `Skin Drying Time` | `config/Butchery.toml` | 1800 | Wait on the tanning page, in ticks (needs regenerating) |
| `Farmers Delight` | `config/Butchery.toml` | false | Uses the `_fd_compat` loot tables (needs regenerating) |
| `Vampires Delight Eye` | `config/Butchery.toml` | false | Uses the vampire skull table (needs regenerating) |

Regenerate and rebuild, from the instance root:

```sh
python3 python/butchery_jei/gen_carcass_data.py
cd mod-src/winterheart_butchery && JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home ./gradlew build
```

## Changes

- 2026-11-29: Updated to Butchery 5.3.1 (`butchery-5.3.1-forge-1.20.1.jar`). New player corpse page and a preview drawn by Butchery's renderer; new bleed times and blood amounts; one pair of blood pages instead of two; 13 carcasses that can't be bled left out; salt and tanning numbers read from the config, with a salt stall warning. Rebuilt `mods/winterheart_butchery-1.0.0.jar`. Tested in game on a copy of `New World` with a temporary probe mod, since removed: all 133 pages built and drew (carcass 89, acid 27, skull 8, bone meal 3, blood 2, cleaning 2, tanning 1, salt 1), screenshots of the player, axolotl, salt, tanning and blood pages looked right, bat, brown axolotl, chicken and frog drained at about 250, 450, 900 and 900 ticks, a skin rack gave 1 leather, a basin gave 6 salt, and rain at one check stalled a basin. Headless load test without the probe: pass, joined 47 s after the wait began, 56 `ERROR` lines, none from the mod. **Not tested:** mouse input, R and U lookups, JEI++ trees, night or a covered sky at a salt check.
- 2026-11-26: Added the mod with the cow page. Builds.
- 2026-11-26: R and U on both the fresh and the drained cow carcass open the page. Headless load test (`New World`): pass, joined after 32 s, log line `[Butchery] JEI: added 1 carcass page(s)`, no errors from the mod.
- 2026-11-26: Added every other carcass (80 pages), boss tools, per-species steps, wrapping drop rows and the hanging warning. Tested headlessly in `New World` with a temporary probe, since removed, that built, drew and scrolled all 80 pages in the running game and looked up sample carcasses with R and U: pass, no failures. How the pages look, and mouse input, have not been tried in game.
- 2026-11-26: Added the 16 humanoid corpses and the ravager (97 pages), and stopped stack counts overlapping range labels. Tested the same way: a temporary probe built and drew all 97 pages and created their mobs in `New World` with no failures. Appearance not checked in game.
- 2026-11-26: Added five iron golem pages (102 pages). Fixed drops: the ravager listed its Looting bonus (`ravager_body_drop`) on every leg step, the enderman and sniffer showed several steps as one (the sniffer with the wrong tool), and chicken plucking showed 1 of 4 feathers. Every step was then compared with the jar's logic. `butchery:ravager_carcass` and four enderman carcass items open their pages. Spider pages preview the carcass laid down; the ender dragon and long mobs are sized to fit. Tested headlessly in `New World` with a temporary probe, since removed: all 102 pages built, and screenshots of sample pages checked. Mouse input not tried.
- 2026-11-27: Added the tanning, skull crushing and acid categories. Tested headlessly in `New World` with a temporary probe, since removed: all 33 pages built, sample R and U lookups found them, and screenshots were checked. Mouse input not tried.
- 2026-11-27: Block previews faced away from the viewer; they now face front and sway instead of turning a full circle.

- 2026-11-27: Added the salt, blood collection, special bone meal and cleaning pages. Headless load test (`New World`): pass, joined after 53 s, log line `[Butchery] JEI: added salt, 4 blood page(s), 3 bone meal page(s), 2 cleaning page(s)`, no errors from the mod. A temporary probe, since removed, built all 10 pages, ran sample R and U lookups, read the small-carcass tooltip and took screenshots; they led to fixing the olive water, the invisible basin water and crowded labels. Mouse input and JEI++ trees not tried.

- 2026-11-27: Tilted and lit the salt basin so the salt on its floor shows, brightened the blood puddle preview, and moved "4. Wait" on the tanning page up beside steps 1-3. Headless load test (`New World`): pass, joined after 31 s, no errors from the mod. The three pages were checked in screenshots from a temporary probe, since removed.
- 2026-11-27: Closed the salt basin, blood collection and world transformation todos on the user's word. No separate record of an in-game check of mouse input or JEI++ trees.
- 2026-11-30: [butchery-fixes](butchery-fixes.md) made the 13 undrainable carcasses and the rabbit bleed correctly, so their pages are back (102 carcass pages, rabbit 250 mB on the blood pages), and the salt page lost its stall warning (height 96). Rebuilt `mods/winterheart_butchery-1.0.0.jar`. Headless load test on a copy of `New World`: pass, joined after 30 s, `JEI: added 102 carcass page(s)`, `added salt, 2 blood page(s)`, no errors from the mod. **Not tested:** how the restored pages and the salt page look.

## Gotchas

- Not every carcass tracks its stage in the `blockstate` property: the enderman, sniffer, ravager and boss carcasses use a saved counter. When rechecking the table, follow each stage of that counter, and keep apart the loot rolled in Looting loops. The ravager's leg steps roll `ravager_body_drop`, saddle included, only as a Looting bonus.
- Farmer's Delight extras that Butchery spawns directly (not through a loot table) are not listed. They only drop with the `Farmers Delight` setting on.

- Golem parts give iron ingots, so JEI++ may offer a golem part page when choosing how a tree gets iron.

- `python/butchery_jei/carcasses.json` goes stale on a Butchery update; the generator only notices missing or unfamiliar loot tables. `carcasses.json` and `processes.json` in the mod also go stale if a loot table or one of the config keys above changes.
- `getHeight` mirrors JEI's internal screen sizing, assuming the default `recipeGuiHeight` of 350. Recheck it after updating JEI.
- The page's input is the fresh carcass, so JEI++ doesn't credit a drained carcass already in the inventory.
- Drops that aren't guaranteed count as 1 in a JEI++ tree, so trees through them are optimistic.
- Hanging is shown for carcasses that bleed. Others that can be hung are shown without it.

Behaviour of Butchery 5.3.1 that [butchery-fixes](butchery-fixes.md) doesn't change (it covers bleeding, the salt basin, and acid and hammer tags). Seen by reading the code unless marked as confirmed in game:

| Carcass | Behaviour |
| --- | --- |
| Tanning order | The guide book says wet then salt, and allows a water bottle. The logic wants salt first, then a wet sponge or rag |
| Infected blood | A bottle or bucket from an infected grate is ordinary blood. Confirmed in game |
| Cow, hanging | The first cut asks for the loot table `cow_cut_1_drop` without its namespace, so only the organs drop. Confirmed in game |
| Bat, hanging | No heart or lungs |
| Phantom | One fewer cut hanging than laid down, so less fat and membrane |
| Pillager | Hanging gives less fat and meat, and no bones |
| Piglin brute | Hanging gives 1 bone instead of 1-3 |
| Villager | Hanging gives one fewer intestines and stomach |
| Pufferfish | The drop on death asks for `butchery:blocks/pufferfish_carcass_loot`, which doesn't exist. The page shows no kill step. Nothing gives the item any more: [fishing](fishing.md) gives our own carcass |
| Wetting on a cauldron | The cauldron appears to keep all its water |
| Cleaning butcher's tables | Only `butchery:blood_puddle` was found to be cleanable |
| `butchery:black_cat_carcass` | Black cats drop `butchery:all_black_cat_carcass`; no mob was found that drops this one |
