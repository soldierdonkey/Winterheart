# carcass-butchering

Clean-room behaviour spec of how Butchery (`butchery-5.3.1-forge-1.20.1.jar`) turns a dead animal into a carcass and then into items. It is written so that someone who has never looked inside that jar can build the same behaviour, as [carcasses](carcasses.md) does for the animals that have moved over. None of what follows is our code: [butchery-jei](butchery-jei.md) displays it, and [butchery-articulation](butchery-articulation.md) redraws the player corpse and replaces its click.

## Files

- `docs/features/carcass-butchering.md`: this spec.
- `config/Butchery.toml`: Butchery's settings; the keys below are read from it (owned by [mod-configs](mod-configs.md)).

## How it works

### Clean-room rules

- **Source:** static reading of the 5.2 jar (data files, in-game guide book, compiled logic) and `config/Butchery.toml`, then of the 5.3.1 logic where it differs. The cow's bleed time and blood amount and all its butchering stages were confirmed in a running game on 5.3.1; the rest was not.
- **Contents:** behaviour, numbers and public IDs only. No code, class names, models, textures, hitbox shapes or text from Butchery, which is All Rights Reserved.
- **Implementers:** work from this document. Don't open or decompile the jar. Whoever wrote or extends this spec from the jar should not write the implementation. If something is missing, ask for the spec to be extended.
- **Scope:** the **cow** is the reference animal. Other species differ in drops and sometimes in stages and tools, and this spec does not describe them, apart from the [player corpse](#player-corpse-531).

"Must" below describes the observed behaviour. Behaviour that looks like a bug is listed under [Gotchas](#gotchas) so an implementer can decide whether to copy it.

### Overview

```
adult cow dies
  -> fresh carcass (item)
  -> hung from a hook or rope          cleaver: bleed, 45 s
  -> drained carcass (hanging, or picked up and laid down)
  -> cleaver: head
  -> skinning knife: skin
  -> cleaver: cut 1
  -> cleaver: cut 2
  -> cleaver: cut 3, carcass gone
```

### Terms and IDs

| Thing | ID or tag |
| --- | --- |
| Fresh carcass (block and item) | `butchery:cow_carcass` |
| Drained carcass (block and item) | `butchery:drained_cow_carcass` |
| Hanging supports | `butchery:hook`, `butchery:rope` |
| Blood collector | `butchery:blood_grate` |
| Cleaver (held item) | item tag `forge:cleaver` or `c:cleaver` |
| Skinning knife (held item) | item tag `forge:skinning_knives` or `c:skinning_knives` |
| Animals that give a cow carcass | entity type tag `forge:cow` or `c:cow` (Butchery lists `minecraft:cow`) |

A carcass block has a horizontal facing, a pose (lying or hanging), a fresh or drained condition and, once drained, a butchering stage.

### 1. Getting a carcass

When an entity in the cow tag dies, a carcass drops only if all of these hold:

1. It is not a baby.
2. The species switch (`Cow Carcass`) is on.
3. If `Only Cleavers Drop Carcasses` is on, the killer's main hand holds an item in `butchery:cleaver` (Butchery's own cleavers, not the whole `forge:cleaver` tag) or one with the Butcher or Hunter enchantment (`butchery:butcherstouch`, `butchery:hunter`). With `Farmers Delight Knives Drop Carcasses` also on, an item in `farmersdelight:tools/knives` counts too. If the first setting is off, any death counts, including deaths with no killer.

Then:

- One fresh carcass item spawns where the animal died, with a 10-tick pickup delay.
- One tick later, every `minecraft:beef` and `minecraft:leather` item entity within 20 blocks is deleted. This is how vanilla drops are replaced.

If the conditions fail, vanilla drops are left alone.

### 2. Carrying

Carrying a carcass has no effect. Butchery 5.3 switched carcass weight off "temporarily", so `Weighted Carcasses` does nothing. Carcasses are still tagged light (`butchery:weighted_carcass_l`) or heavy (`butchery:weighted_carcass_ll`); cow carcasses are heavy. Up to 5.2 a non-creative player carrying one got Slowness I (light) or II (heavy), one level less per Strength level.

### 3. Placing and hanging

- **Lying:** placing the item as an ordinary block gives a lying carcass.
- **Hanging:** right-click a hook or rope while holding a fresh or drained carcass in either hand. The block directly below the support must be air. A hanging carcass of the same condition appears there, oriented to match the support, and one item is consumed (not in creative). The hook plays a chain sound. The rope plays its own sound.
- **Rope wear:** each hang advances the rope's visual state. After three hangs the rope is full, and right-clicking it with a carcass breaks the rope with no drop. Whether anything resets the rope was not traced.

A drained carcass counts as drained however it was placed.

### 4. Bleeding

**Trigger:** right-click a fresh, **hanging** carcass with a cleaver in the main hand, while it is not already bleeding. On a lying carcass nothing happens. The cleaver takes no damage.

On the click: arm swing, a sweep-attack sound and a sticky (honey block) hit sound. The carcass is marked as bleeding.

**Timed bleed** (`Instant Bleeding` off):

- Progress is saved with the carcass and advances only while it ticks: it pauses when the world is closed or the chunk unloaded, and resumes afterwards.
- Blood drip particles fall about every 28 ticks, a few at a time.
- 50 mB of blood goes into a grate below at ticks 45, 90, and so on up to 900: 20 transfers, 1000 mB in total.
- At tick 900 (45 s) the block becomes a drained, hanging carcass with the same facing.
- If the carcass is removed before then, no further blood is transferred, and a new carcass in the same place starts from nothing.

**Instant bleed** (`Instant Bleeding` on): on the click the carcass becomes drained, one particle burst plays, and only 50 mB goes into a grate below (5.2 gave 1000 mB; static reading).

**Blood grate:** the carcass looks straight down up to 16 blocks and uses the first grate that is set to accept its blood. Blocks in between don't matter. The fluid is `butchery:blood`. Collecting other mods' blood from it is chosen by sneak-right-clicking with an empty bucket or bottle (Butchery's 5.3 changelog; not traced).

**Blood puddle** (`Blood Puddle` on): 40 ticks after a cleaver click on a fresh carcass, if there is no grate within 16 blocks below, a puddle block appears on the first floor below. With `Blood Spread` on it can then grow into the blocks around it, up to 3x3.

### 5. Butchering stages

Only drained carcasses can be butchered. No table is needed: both the lying and the hanging pose work, wherever the block is (but see the hanging first cut under [Gotchas](#gotchas)). Each right-click with the right tool in the main hand does exactly one stage, in this order:

| Stage | Tool | Loot table (`butchery:blocks/…`) | Drops (cow) | With `Organs` on |
| --- | --- | --- | --- | --- |
| 1. Head | cleaver | `cow_head_drop` | 1 `butchery:cow_head` | nothing extra |
| 2. Skin | skinning knife | `cow_skin_drop` | 1–2 `butchery:cow_skin` | nothing extra |
| 3. Cut 1 | cleaver | `cow_cut_1_drop` | `butchery:animal_fat`, `butchery:raw_chuck_steak`, `butchery:raw_ribeye_steak`, 2 `butchery:hoof` | `butchery:heart`, `butchery:lungs` (`organs_drop_1`) |
| 4. Cut 2 | cleaver | `cow_cut_2_drop` | `butchery:animal_fat`, `butchery:raw_rump_steak`, `butchery:raw_sirloin_steak` | 2 `butchery:kidney`, `butchery:liver` (`organs_drop_2`) |
| 5. Cut 3 | cleaver | `cow_cut_3_drop` | `butchery:animal_fat`, `butchery:raw_tbone_steak`, 2 `butchery:hoof`, 1–4 `minecraft:bone` | `butchery:intestines`, `butchery:stomach` (`organs_drop_3`) |

Quantities are 1 unless stated. Totals without Looting: 1 head, 1–2 skins, 3 fat, 5 steaks, 4 hooves, 1–4 bones, plus 7 organ items.

The wrong tool for the current stage does nothing.

Every successful stage:

- Costs the tool 1 durability (normal Unbreaking rules apply). The tool breaks when it runs out.
- Swings the arm and plays an axe-strip sound (volume 0.3) and a sticky (honey block) step sound.
- Shows block-break particles of the carcass.
- Changes the carcass model to show what has been removed.
- Drops its items at the carcass with a 10-tick pickup delay.

Stage 5 removes the block and adds bone-block break particles. It leaves no skeleton.

### 6. Looting

With `Looting Enchantment` on, Looting on the held tool can re-roll a stage's loot table. This applies to stages 2–5, and to the organ table when organs are on. Stage 1 (head) never gets a bonus. The extra rolls for each table are decided independently:

| Looting level | 0 extra | 1 extra | 2 extra |
| --- | --- | --- | --- |
| I | always | – | – |
| II | 1/2 | 1/2 | – |
| III | 1/3 | 4/9 | 2/9 |
| IV or higher | always | – | – |

The drop tables list Fortune bonuses, but they are rolled with no tool in context, so Fortune has no effect.

### 7. Breaking a placed carcass

Applies when a player breaks the block. In creative nothing drops.

| State when broken | Drop |
| --- | --- |
| Fresh | the fresh carcass item |
| Drained, no stage done | the drained carcass item |
| Drained, one or more stages done | 1 `minecraft:beef`; remaining loot is lost |

The block's own loot table drops nothing, so other kinds of destruction (such as explosions) give nothing. Block hardness is 1 and blast resistance 10.

### Acceptance checks

1. Killing an adult cow gives one carcass and no vanilla beef or leather. Killing a calf gives no carcass.
2. A lying fresh carcass cannot be bled or butchered.
3. A hung carcass clicked with a cleaver drains after 45 s and fills a grate below with 1000 mB.
4. A drained carcass gives drops only in the order head, skin, cut 1, cut 2, cut 3, then disappears.
5. A whole drained carcass can be picked up and butchered on the ground with the same results.
6. Breaking a part-butchered carcass gives one raw beef.

### Not covered

Other species and their special tools (hacksaws, hammers), boss carcasses, butcher's tables, hook and rope placement and support rules, what happens when a support is broken, head and skin processing, the meat items and their recipes, and Farmer's Delight or Vampirism compatibility.

## Player corpse (5.3.1)

How `butchery-5.3.1-forge-1.20.1.jar` butchers `butchery:playercorpse`, read from the jar and checked in a running game. Tools are cleavers (`forge:cleaver` or `c:cleaver`).

- **One block for both conditions.** Bleeding does not swap the block. The drained condition is the `isDrained` flag, kept in the block's saved data and on the item.
- **Death:** a player killed by an entity drops one corpse item named "<name> Corpse", carrying `PlayerUUID` and `PlayerName`, and nothing else from `butchery:blocks/player_corpse_loot`. A death with no killer, such as `/kill` or a fall, drops no corpse (as in 5.2; static reading). With `Only Cleavers Drop Carcasses` on, the killer needs a cleaver or a carcass enchantment.
- **Placing:** as an ordinary block it lies (`blockstate` 0). Right-clicking a hook or rope with it hangs it (`blockstate` 1).
- **Bleeding:** right-click a hanging, undrained corpse with a cleaver. After 900 ticks `isDrained` is set.
- **Butchering:** only a drained corpse. Each click advances `blockstate`, costs 1 durability and drops one part.
- **Breaking:** at `blockstate` 0 or 1 it drops the corpse item, keeping `isDrained`. At any later stage it drops 1 `butchery:raw_human_meat` and 1 `butchery:flesh`.
- **Looks:** the corpse is drawn from the player's skin (the default skin if it has no owner). Draining does not change how it looks.
- **Block data:** states `blockstate` (0-20) and `facing` (north, south, east, west). The block entity type is also `butchery:playercorpse`; it saves the owner as the strings `PlayerUUID` and `PlayerName`, both empty when there is none, and sends them to clients.
- **Poses** (watched in game): lying, the corpse sits slumped on the floor facing `facing`, legs spread forwards; hanging, it hangs upright by the neck, head bowed. Arms and legs come off right side first (the corpse's own).
- **Retired block:** `butchery:drainedplayercorpse` is still registered but cannot be butchered. Breaking it drops nothing, and its stages 1-20 have no models. Hanging its item gives stage 1.

| Click | Lying: stage, part, loot table | Hanging: stage, part, loot table |
| --- | --- | --- |
| 1 | 0 → 11, head | 1 → 2, head |
| 2 | 11 → 12, arm, `player_arm_drop` | 2 → 3, arm, `player_arm_drop` |
| 3 | 12 → 13, arm, `player_arm_drop` | 3 → 4, arm, `player_arm_drop` |
| 4 | 13 → 14, chest skin, `player_chest_skin_drop` | 4 → 5, leg, `player_leg_drop` |
| 5 | 14 → 15, heart, `player_heart_drop` | 5 → 6, leg, `player_leg_drop` |
| 6 | 15 → 16, stomach, `player_stomach_drop` | 6 → 7, chest skin, `player_chest_skin_drop` |
| 7 | 16 → 17, liver, `player_liver_drop` | 7 → 8, heart, `player_heart_drop` |
| 8 | 17 → 19, intestines, `player_intestine_drop` | 8 → 9, stomach, `player_stomach_drop` |
| 9 | 19 → 18, body, `player_body_drop` | 9 → 10, liver, `player_liver_drop` |
| 10 | 18 → gone, legs, `player_leg_drop` twice | 10 → 20, intestines, `player_intestine_drop` |
| 11 | — | 20 → gone, body, `player_body_drop` |

In Winterheart the corpse of a player who dies is not left behind: MineZero rewinds to its checkpoint, and after a mob kill in game no corpse was found at the death spot. Corpses in structures are unaffected.

Loot tables are under `butchery:blocks/…`. The head is not rolled from a table: it drops one `minecraft:player_head` carrying the corpse's owner. Looting can re-roll every part but the head.

### Each click (watched in game)

- **Where it happens:** Butchery cuts from the right-click-block event, at normal priority. Cancelling the click later doesn't stop it.
- **Accepted:** an item in `forge:cleaver` or `c:cleaver` (which includes Farmer's Delight knives) in the main hand, on a drained corpse. Creative wears it down too.
- **Feedback:** the block-break effect (event 2001) of the corpse block's default state, `minecraft:item.axe.strip` and `minecraft:block.honey_block.step` (both neutral, volume 0.3), and an arm swing. The last cut adds nothing.
- **Drops:** spawned at the block position with a 10-tick pickup delay. The head has `SkullOwner` with whichever of `Id` and `Name` the corpse records, no tag with neither, and the item name "<name> Head" when there is a name.
- **Amounts** without Looting: arm 1 raw human meat, 1-2 fat; leg 1 meat (the lying legs click gives 2); chest skin 1-3 flesh; heart 1 heart, 2 kidneys; stomach, liver and intestines 1 each; body 1-4 meat, 1-5 flesh, 1-5 fat, 1-4 bones.
- **Looting:** matches [Looting](#6-looting) for every part but the head. The lying legs click decides one bonus for both legs. The `Organs` setting changes nothing here.
- **Breaking:** what drops depends on the block state read when the break starts, before the break event.

## JEI support (planned)

**No longer planned:** Butchery is being replaced, and [our own JEI pages](../todo/carcasses-jei-pages.md) go in `carcasses`. Kept as input for those. It says how custom butchering should appear in the carcass pages of [butchery-jei](butchery-jei.md). This section describes Winterheart's own mod, not Butchery. **Not built yet:** the mod reads only its own data file.

### Goal

A mod adds pages by shipping a data file. It needs no Java code and no dependency on `winterheart_butchery` or JEI. Its pages behave like the built-in ones: R and U on the carcasses, JEI++ recipe trees, scrolling.

### Changes needed in `winterheart_butchery`

1. Read `assets/<namespace>/jei/carcasses.json` from every namespace and merge the `animals` lists. Skip and log a file that fails to parse, without losing the others.
2. Name each page `<namespace>:carcass/<id>`, so two mods can use the same `id`. JEI++ saves recipe choices by this name, so existing `winterheart_butchery` names must stay.
3. Move what is fixed in code into optional fields, defaulting to today's behaviour: `supports` (the hook and rope items), `tools` (item tags per tool name) and `state_property` (the preview block property).
4. Let a step name be any translation key, falling back to the built-in names.
5. Show the category when any file has pages, even without Butchery installed.

### Data format

`{"animals": [animal, ...]}`. Fields marked new don't exist yet.

| Field | Type | Meaning |
| --- | --- | --- |
| `id` | string | Page name, unique within the namespace |
| `entity` | entity ID, optional | Mob that drops the carcass. Without it there is no kill step |
| `entity_nbt` | SNBT string, optional | Picks a variant |
| `fresh` | item IDs | Carcass that a recipe tree costs |
| `drained` | item IDs, optional | Bled carcass. Required when `bleeds` is true |
| `bleeds` | boolean | Shows the hang and bleed steps |
| `bleed_seconds` | integer | 0 shows no time |
| `tray` | boolean | Notes that it is butchered on a metal tray |
| `repair` | `{item, count}`, optional | Material that turns the carcass into the repaired one; counted as an input |
| `repaired` | item IDs, with `repair` | The repaired carcass |
| `preview` | list of `[block ID, state]` | Stages of the rotating model, in order; at least one. `state` is a string value of the block's `blockstate` property |
| `steps` | list | One per right-click, in order |
| `steps[].name` | string | `head`, `skin`, `plucking`, `armor`, `wing`, `leg`, `spike`, `heart`, `arm`, `body`, `stomach`, `liver`, `intestine`, `fur`, `cut` (numbered) |
| `steps[].tool` | string | `cleaver`, `skinning_knife`, `hacksaw` or `boss` |
| `steps[].clicks` | integer | Right-clicks the step takes; 1 for most |
| `steps[].drops[]` | list | `item`, `min`, `max`, `chance` (true if not guaranteed), `organ` |
| `hanging_differences[]` | list, optional | `item`, `laid`, `hanging`: totals shown when hanging changes them |
| `supports`, `tools`, `state_property` | new, optional | See step 3 above |

### What a custom butchering mod must provide

- A preview block with an ordinary block model. A block drawn by a block entity renderer shows only as its item.
- Item and block IDs for every carcass, stage and drop.
- Drop numbers that match its loot tables. Generate the file from those tables so they can't drift apart; `python/butchery_jei/gen_carcass_data.py` shows the approach for Butchery.
- If it reuses Butchery's tools, nothing else: the default tool names already point at Butchery's tags.

### Acceptance checks

1. A mod that ships only the data file, items and blocks gets a page.
2. R and U on its fresh and drained carcasses open that page.
3. A JEI++ tree for one of its drops costs one fresh carcass and no tools.
4. A broken file logs an error and leaves other pages working.

## Config / tunables

All in `config/Butchery.toml`. "Pack" is the value Winterheart ships.

| Key | Section | Pack | Effect |
| --- | --- | --- | --- |
| `Cow Carcass` | `Mobs` | false | Cows drop carcasses. Off because [carcasses](carcasses.md) replaces them. `Pig Carcass`, `Sheep Carcass`, `Rabbit`, `Chicken Carcass`, `Polar Bear`, `Cod`, `Salmon` and `Pufferfish` are off too. [What a switch does to carcasses from before](carcasses.md#gotchas) |
| `Only Cleavers Drop Carcasses` | `General` | false | Restrict carcass drops to cleaver or Butcher's Touch kills |
| `Instant Bleeding` | `General` | false | Skip the 45 s bleed |
| `Farmers Delight Knives Drop Carcasses` | `Farmers Delight Compatibility` | false | Knives count as cleavers for carcass drops |
| `Organs` | `General` | true | Organ drops in cuts 1–3 |
| `Weighted Carcasses` | `General` | true | Nothing in 5.3.1 (was carry slowness) |
| `Looting Enchantment` | `General` | true | Looting bonus rolls |
| `Blood Puddle` | `General` | true | Puddles when no grate is below |
| `Blood Spread` | `General` | true | Puddles can spread |

## Changes

- 2027-01-01: The pack turned `Cod`, `Salmon` and `Pufferfish` off for [carcasses](carcasses.md).
- 2026-12-31: The pack turned `Polar Bear` off for [carcasses](carcasses.md).
- 2026-12-31: The pack turned `Chicken Carcass` off for [carcasses](carcasses.md).
- 2026-12-31: The pack turned `Rabbit` off for [carcasses](carcasses.md).
- 2026-12-31: The pack turned `Sheep Carcass` off for [carcasses](carcasses.md).
- 2026-12-30: The pack turned `Pig Carcass` off for [carcasses](carcasses.md).
- 2026-12-30: The pack turned `Cow Carcass` off for [carcasses](carcasses.md). Butchery's behaviour is unchanged.
- 2026-11-30: Added what [each click](#each-click-watched-in-game) on a player corpse does, for [butchery-articulation](butchery-articulation.md). Watched in a running game by clicking 300 corpses per pose, with Looting I-IV and `Organs` off, and by logging the packets; not from the jar.
- 2026-11-30: Added the player corpse's block data, poses and arm and leg order, for [butchery-articulation](butchery-articulation.md). From watching a running game and reading its saved data, not from the jar.
- 2026-11-29: Added the player corpse's death drop. Tested in game on a copy of `New World`: with the two MineZero jars set aside for one run, a zombie kill dropped one named corpse item with `PlayerUUID` and `PlayerName`, and hanging it kept both; with MineZero installed, no corpse was found after the rewind.
- 2026-11-29: Brought the cow spec up to 5.3.1 by re-reading the logic that differs: who counts as a cleaver kill, no carcass weight, a bleed that is saved with the carcass and starts transferring at tick 45, 50 mB when instant, no bleeding of lying carcasses, 3x3 puddles. Tested in game with a temporary probe mod, since removed: a hung cow drained with 1000 mB in the grate, and butchered hanging and lying with the stages above. Carcass drops, puddles, instant bleeding and breaking were not tried.
- 2026-11-29: Added [Player corpse (5.3.1)](#player-corpse-531). Read from the 5.3.1 jar, then tested in a copy of `New World` with a temporary probe mod, since removed: hung, bled, and butchered all 11 clicks hanging and all 10 lying, picked a drained corpse up and laid it down, and broke a part-butchered one. Stages and drops matched. Looting not tested.
- 2026-11-26: Wrote the spec from `butchery-5.2-forge-1.20.1.jar`. Documentation only; nothing was tested in game.
- 2026-11-26: Added the planned [JEI support](#jei-support-planned) for custom butchering, and the hanging first cut gotcha, found by static reading.

## Gotchas

Observed in Butchery, or inferred from its logic where marked. An implementation does not need to copy these.

- **Drop cleanup is too broad:** it deletes all raw beef and leather item entities within 20 blocks, including ones players dropped.
- **Hanging first cut:** on a hanging cow, stage 3 asks for its loot table under an ID that doesn't exist, so only the organ drops appear. A lying cow gives the full stage 3 drops. Confirmed in game on 5.3.1.
- **Looting I does nothing**, and so do levels above III.
- **Dual-purpose knives:** Butchery puts `#farmersdelight:tools/knives` in both tool tags. An item in both is treated as a cleaver, so it can never skin. This reaches Winterheart, which ships `FarmersDelight-1.20.1-1.3.4.jar` and does not override those tags. On [our own carcasses](carcasses.md#cutting) such a knife does both: it bleeds the animal and makes every cut but shearing.
- **Creative mode** still wears down the tool when butchering.
