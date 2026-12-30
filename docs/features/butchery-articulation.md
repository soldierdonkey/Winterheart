# butchery-articulation

The mod `winterheart_extra_gore` takes over butchering Butchery's player corpse (`butchery:playercorpse`): parts come off in a random order that follows a few rules, and the corpse is drawn from what is left, with ragged stumps, an open torso and loose gut. Cuts spray blood and drip. A creative-only corpse editor sets a corpse's state, for posing gore structures. The gore art is a first pass; the corpse moves to [carcasses](carcasses.md) and is redrawn there ([todo](../todo/carcasses-humanoids.md)).

## Files

- `mod-src/winterheart_extra_gore/`: the mod. Under `src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/`:
  - `Part.java`, `ButcheryCorpse.java` (Butchery's IDs, poses, stage order, saved data and Looting setting)
  - `CutRules.java` (loads the rules), `Cutting.java` (the click takeover)
  - `Stance.java` (the two poses, shared with the renderer), `Wounds.java` (where each wound is in the world)
  - `EffectRules.java` (loads the effects), `Effects.java` (cut sounds, spray and drips)
  - `CorpseState.java`, `CorpseStates.java` (the saved state)
  - `ModItems.java`, `CorpseEditorItem.java` (the dev item), `Network.java` (its message to the server)
  - `client/CorpseEditorScreen.java`, `client/Presets.java`
  - `client/ClientSetup.java` (renderer swap), `client/CorpseRenderer.java`, `client/Torso.java` (cavity and organs), `client/LooseGut.java`, `client/Stumps.java`, `client/CorpseSkins.java`, `client/Gore.java`, `client/Mesh.java`, `client/SkinBox.java`
- `mod-src/winterheart_extra_gore/src/main/resources/assets/winterheart_extra_gore/textures/entity/gore.png`: generated gore textures
- `mod-src/winterheart_extra_gore/src/main/resources/assets/winterheart_extra_gore/textures/item/corpse_editor.png`: generated editor icon
- `mod-src/winterheart_extra_gore/src/main/resources/assets/winterheart_extra_gore/{models/item/corpse_editor.json,lang/en_us.json}`: the editor's model and the screen's text
- `python/butchery_articulation/gen_gore_textures.py`: writes both PNGs
- `config/winterheart_extra_gore/presets.json`: the editor's presets, untracked (`.gitignore`)
- `datapacks/winterheart_butchery/data/winterheart_extra_gore/articulation/player.json`: which cuts the player corpse allows ([the pack](butchery-fixes.md) also holds other Butchery data)
- `datapacks/winterheart_butchery/data/winterheart_extra_gore/gore_effects/player.json`: the sounds and particles of a cut, and the drips
- `mods/winterheart_extra_gore-1.0.0.jar`: the built jar

## How it works

### Clean room

The mod uses Butchery's public IDs, block state properties and saved data keys, listed in [carcass-butchering](carcass-butchering.md#player-corpse-531). The poses were matched by eye against screenshots of the game, and the click's behaviour by watching it in game. No Butchery code or model data was read, and the jar has no compile dependency on it. Keep it that way. Gore Edition is All Rights Reserved too: its particles are used by ID only.

### Renderer

`ClientSetup` registers `CorpseRenderer` for the block entity type `butchery:playercorpse` in `EntityRenderersEvent.RegisterRenderers`. `mods.toml` loads the mod after Butchery, so the registration replaces Butchery's, without a mixin. Block, items, hooks and bleeding stay Butchery's.

- **Pose:** hanging for `blockstate` 1-10 and 20, otherwise sitting; turned by `facing`. The joints of both poses are in `Stance`.
- **Skin:** the owner from the block entity's `PlayerUUID` and `PlayerName` (reread at most once a second). An online player's skin is used directly, otherwise the profile is fetched as for a player head, with the default skin until it arrives. No owner: wide Steve. Slim skins get 3-pixel arms.
- **Geometry:** boxes in the vanilla 64x64 skin layout, drawn by `SkinBox`; gore boxes sample `gore.png` (64x64, 16x16 tiles, positions in `Gore`).
- **Stumps:** on the torso for each missing head or limb; on a head or limb whose torso is gone. A sitting corpse also gets a short torn end in place of a missing leg.
- **Torso:** the chest opens when `chest_skin` or `heart` is removed, the belly when `stomach`, `liver` or `intestines` is. Each opening is a pixel mask over the skin's front face, with a lip of flesh around it, inner walls and a spine. The chest holds ribs (snapped over the heart) and the heart; the belly the liver, stomach (or its torn ends) and intestines. A sitting corpse's belly opens one row less, as the legs pass through the bottom of the torso.
- **Loose gut:** while the stomach is gone, the intestines remain and the torso is there. Hanging, a loop and a loose end fall from the belly over the legs and swing with the level's game time, each corpse out of step. Sitting, a still coil lies between the legs and drapes over the right one to the floor.
- **Previews:** a block entity that is not the one in the world (JEI's carcass page, [butchery-jei](butchery-jei.md)) is drawn from its `blockstate` in Butchery's order.

### Cutting

`Cutting` handles `PlayerInteractEvent.RightClickBlock` at **high priority** and cancels it on both sides when all of these hold: main hand, the item is in one of the rules' tool tags, the corpse is drained (`isDrained`), and the player isn't sneaking or spectating. Butchery cuts from the same event at normal priority, so cancelling any later gives both its drops and ours. Bleeding and every other click stay Butchery's.

One click:

1. Picks the cut. A corpse with a fixed `order` takes the cut of the first part in it that is left, whatever the rules say. Otherwise, or once the order runs out, one of the possible cuts at random, each as likely as the others.
2. Rolls the cut's loot table once for each part it takes, with an empty tool (no Fortune). With `Looting Enchantment` on in `config/Butchery.toml`, one bonus is decided for the whole cut: Looting II adds 0 or 1 extra rolls (half each), III adds 0, 1 or 2 (3, 4 and 2 in 9). The head cut instead drops a `minecraft:player_head` with the owner's profile, named "<name> Head".
3. Wears the tool by 1 (not in creative), plays the corpse's block-break effect, axe strip and honey step sounds, and drops the items with a 10-tick pickup delay.
4. Saves the new state; with no part left, removes the block.

### Cut rules

`player.json` is read by `CutRules`, again on `/reload`:

| Key | Meaning |
| --- | --- |
| `tool_tags` | Item tags that cut |
| `lying`, `hanging` | The cuts of each pose |
| cut `parts` | Parts the click takes, whichever are left |
| cut `after` | Parts that must be gone first |
| cut `loot_table` | Rolled once per part taken |
| cut `owner_head` | `true` instead of a loot table: drops the owner's head |

Each pose must list every part in exactly one cut and be able to remove them all. If the file is missing or fails these checks, an `[ExtraGore]` error is logged and Butchery handles the clicks.

The shipped rules: the heart comes after the chest skin; liver and intestines after the stomach; the torso after everything else when hanging, and after everything but the legs when lying, where the legs then go together in one cut. A full corpse takes 10 clicks lying and 11 hanging, and drops what Butchery's would.

### Effects

On each cut, on top of Butchery's own feedback, the server plays the effects file's sounds at the corpse and sprays its particles from the wound of each part taken (both hips for the lying legs). The wound then drips: every `interval_ticks`, each open wound of the corpse drips with `chance`, until `seconds` after its last cut. Open wounds are where parts came off the torso and where it is open; with the torso gone, the ends of what is left.

Which corpses are dripping is only kept in memory (`Effects`), so drips end when the world closes, and a corpse posed with the editor or loaded from a structure doesn't drip (applying a pose also stops a cut corpse's drips).

`gore_effects/player.json` is read by `EffectRules`, again on `/reload`:

| Key | Meaning |
| --- | --- |
| `cut_sounds[]` | `sound`, `volume`, `pitch` (varied by 10% each time); all play together |
| `cut_spray[]` | `particle`, `count`, `spread` in blocks, `speed` |
| `drip` | Optional: `particle`, `seconds`, `interval_ticks`, `chance` per wound |

Shipped: honey block break, slime squish and leather armour sounds; 24 `gore_edition:generic_death_blood`, 4 `generic_meats` and 2 `generic_transparent_death_blood` per spray; `generic_blood_drops` drips for 60 s. Particles must be ones without options. An unknown sound or particle is left out with a warning, so without Gore Edition there is no blood but the sounds stay. A file that fails to load logs an error and cuts add nothing.

### Corpse editor

`winterheart_extra_gore:corpse_editor` is in the creative Tools tab, with no recipe and in no loot table. Used on a corpse in creative, it opens `CorpseEditorScreen` before the block's own use; in any other mode it does nothing but say so.

- **Screen:** one button per part marks it removed, and the button beside it gives it the next place in the fixed order (again takes it out). Ticking the torso removes what is inside it. Any combination can be set; removing every part removes the corpse. It shows the corpse's saved state when opened, changes nothing until Apply, and closes if the corpse goes.
- **Apply:** the client sends `Network`'s one message. The server accepts it from a creative player within 12 blocks, stops the corpse's drips and saves the state.
- **Presets:** the removed parts and order under a name, kept on this installation in `config/winterheart_extra_gore/presets.json` and shared by all its worlds. Saving under an existing name replaces it. Eight show per page. A file that can't be read is reported and left untouched.

### Gore structures

A posed corpse needs nothing special: its state and owner are ordinary block NBT. They are kept by vanilla structure templates (also when rotated, which turns the corpse) and by a WorldEdit save converted with `python/structures/nbt_to_structure.py` ([structures](structures.md)). No marker block is needed.

### Saved state

`CorpseStates` attaches the capability `winterheart_extra_gore:corpse` to the corpse's block entity. It saves in the block NBT under `ForgeCaps` as `removed` and `order` (lists of part names), and reaches clients with the block entity's own update packet.

- **No saved state:** the corpse is whole, whatever its `blockstate`, and writes an empty tag. A corpse Butchery had part-cut is reset to the uncut `blockstate` when a player right-clicks it or starts breaking it.
- **`blockstate`:** kept as a counter, one step per cut through the pose's values in Butchery's order, and 0 (lying) or 1 (hanging) with nothing removed. Butchery still reads it to decide what breaking the corpse drops.
- **Torso:** removing it also removes the chest skin and the organs.
- **`order`:** the fixed cut order, first cut first. Removed parts drop out of it.

Parts: `head`, `left_arm`, `right_arm`, `left_leg`, `right_leg`, `chest_skin`, `heart`, `stomach`, `liver`, `intestines`, `torso`. Left and right are the corpse's own.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |

The [cut rules](#cut-rules), the [effects file](#effects) and Butchery's `Looting Enchantment` setting.

## Changes

- 2026-11-30: Milestone 4, the last: the corpse editor with its screen and presets, cuts following a fixed order, and the check that structures keep poses. Removed the temporary `/extragore` command. Closed the todo. Tested in a hidden client on copies of `New World`, with a temporary probe mod (since removed) that pressed the use key, clicked and typed on the screen, and saved templates:
  - The screen at GUI scale 5; ticking, ordering, Apply, Cancel and reopening; the torso taking its insides.
  - Fixed orders cut as set in both poses, including lying legs and a torso before its organs.
  - Presets: save, load onto lying and hanging corpses, overwrite, delete, two pages, a restart, an unreadable file.
  - In the creative Tools tab with no recipe; refused in survival, after switching to survival with the screen open, and from too far; closed when the corpse went; every part removed took the corpse; applying stopped the drips.
  - Five posed corpses: a structure template placed unrotated and rotated, and from disk after a restart; a WorldEdit save converted to a datapack template and placed. All kept state, order and owner, with no blood; a placed one was cut in its saved order.
  - 150 corpses per pose again: no order rule broken and drops as before.
  - Headless load test without the probe: pass, joined 33 s after the wait began, 56 `ERROR` lines, none from the mod, no missing model or texture for it.
  - **Not tested:** a real mouse and keyboard, other GUI scales, jigsaw or worldgen placement, multiplayer, shaders.
- 2026-11-30: Milestone 3: cut sounds and blood spray, drips, and loose gut. The poses moved from the renderer to `Stance`. Tested in a hidden client on copies of `New World`, whose server ticked at the normal rate (about 20 ticks a second), with a temporary probe mod (since removed) that clicked, moved a camera, took screenshots and logged sound and particle packets:
  - Gore Edition's generic particles compared by screenshot before choosing.
  - Loose gut in both poses and four facings, present only between the stomach and intestine cuts, swinging between screenshots, and in the JEI mod's preview code.
  - Spray at the right wound for every kind of cut in both poses (right arm in all four facings), all sounds, also with the real use key.
  - Drips: one cut dripped for 60 s, a second cut 31 s in carried on to 90 s, removing the block stopped them, a command-posed corpse had none, and none returned after a restart.
  - `/reload` with an unknown sound and particle, a broken file and no `drip`.
  - 150 corpses per pose again: no order rule broken and drops as before.
  - Headless load test without the probe: pass, joined 28 s after the wait began, effects loaded, 56 `ERROR` lines, none from the mod.
  - **Not tested:** how the sounds sound to a person, many dripping corpses at once, structure templates, multiplayer, shaders.
- 2026-11-30: Milestone 2: random cut order and the click takeover, with rules in `winterheart_butchery`. Tested in a hidden client on copies of `New World`, with a temporary probe mod (since removed) that clicked as the player and tallied drops:
  - Butchery's own clicks were recorded first (300 corpses per pose, Looting I-IV, Looting and `Organs` off), then ours the same way (600 per pose, 300 per Looting level). Same items and amounts per cut and per corpse (the ranges on [butchery-jei](butchery-jei.md)'s player corpse page), no order rule broken, 10 or 11 clicks, `blockstate` as expected.
  - The first bulk run dropped everything twice, as the click was cancelled after Butchery's handler; now cancelled at high priority.
  - The real use key in both poses, wear, a knife, a breaking tool, offhand, wrong tool, creative, an undrained hanging corpse (Butchery bled it).
  - Breaking with the real mining path: uncut and old part-cut corpses give the corpse item, cut ones meat and flesh. Resetting old corpses on the break event was too late; now done when breaking starts.
  - Command-set states, then cuts. Overridden, unknown-part and impossible rules through `/reload`. Part-cut corpses in four facings survived a restart and were finished.
  - Headless load test without the probe: pass, joined 30 s after the wait began, rules loaded (10 lying, 11 hanging cuts), 56 `ERROR` lines, none from the mod.
  - **Not tested:** clicks by hand with a mouse, sneaking, a protection mod, structure templates, multiplayer, shaders.
- 2026-11-30: Milestone 1: added `winterheart_extra_gore` 1.0.0 with the renderer, saved state, `/extragore` and generated textures. Tested in a hidden client (`--keep-running`) on a copy of `New World`, with a temporary probe mod (since removed) that moved a spectator camera and took screenshots:
  - Screenshots of Butchery's renderer taken first, then of ours from the same angles: the intact and headless corpse line up in both poses.
  - Removed-part states in both poses, all four facings, every Butchery stage with no saved state, and all 21 stages through the JEI mod's preview code (not the JEI screen itself).
  - Saved states survived a restart and reached the client. Default, slim and ownerless skins drew, and one skin fetched by account name.
  - Headless load test without the probe: pass, joined 30 s after the wait began, `[ExtraGore] replaced the renderer of butchery:playercorpse`, saved state read back, 56 `ERROR` lines, none from the mod.
  - **Not tested:** right-click butchering by hand, structure templates, a multiplayer client, an online player's own skin, shaders.

## Gotchas

- Keep `Cutting.use` ahead of normal priority, and reset old corpses before the break event: Butchery acts on the click event itself, and the game reads the block state before the break event.
- A fixed order ignores the rules: a torso cut before the chest and belly are empty takes their parts with it, and those drop nothing.
- The editor's order buttons don't say whether the order breaks the rules.
- Blood that lands stays on the floor for a few seconds (Gore Edition's particles), then goes.
- JEI fits each stage to its box, so the hanging gut makes those preview stages smaller.
- While the rules fail to load, Butchery's cuts don't show, as a corpse with no saved state is drawn whole.
- A corpse part-cut before this mod counts as whole, so those parts drop a second time.
- Unlike Butchery's, a cut in creative doesn't wear the tool.
- A world datapack overriding `player.json` loses its place above `datapacks/` on the next `/reload`: edit the file here instead.
- Culling uses the box of Butchery's block entity, which is smaller than the corpse, so the corpse may vanish at the edge of the screen. Not observed or tested.
- The sitting legs hide the lower belly.
- An account skin whose hat area is solid black (`Notch`) draws a black head. A vanilla player head with that skin does the same in this pack.
- `mods.toml` accepts exactly Butchery `5.3.1`: recheck the block states, saved data keys and poses before changing it.
