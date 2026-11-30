# butchery-articulation

The mod `winterheart_extra_gore` takes over butchering Butchery's player corpse (`butchery:playercorpse`): parts come off in a random order that follows a few rules, and the corpse is drawn from what is left, with ragged stumps and an open torso. Built in milestones ([todo](../todo/butchery-articulation-random-cut-order.md)); effects, the dev item and gore structures are still to come.

## Files

- `mod-src/winterheart_extra_gore/`: the mod. Under `src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/`:
  - `Part.java`, `ButcheryCorpse.java` (Butchery's IDs, poses, stage order, saved data and Looting setting)
  - `CutRules.java` (loads the rules), `Cutting.java` (the click takeover)
  - `CorpseState.java`, `CorpseStates.java` (the saved state)
  - `TempCommands.java` (`/extragore`, temporary)
  - `client/ClientSetup.java` (renderer swap), `client/CorpseRenderer.java` (poses), `client/Torso.java` (cavity and organs), `client/Stumps.java`, `client/CorpseSkins.java`, `client/Gore.java`, `client/Mesh.java`, `client/SkinBox.java`
- `mod-src/winterheart_extra_gore/src/main/resources/assets/winterheart_extra_gore/textures/entity/gore.png`: generated gore textures
- `python/butchery_articulation/gen_gore_textures.py`: writes `gore.png`
- `datapacks/winterheart_butchery/data/winterheart_extra_gore/articulation/player.json`: which cuts the player corpse allows ([the pack](butchery-fixes.md) also holds other Butchery data)
- `mods/winterheart_extra_gore-1.0.0.jar`: the built jar

## How it works

### Clean room

The mod uses Butchery's public IDs, block state properties and saved data keys, listed in [carcass-butchering](carcass-butchering.md#player-corpse-531). The poses were matched by eye against screenshots of the game, and the click's behaviour by watching it in game. No Butchery code or model data was read, and the jar has no compile dependency on it. Keep it that way.

### Renderer

`ClientSetup` registers `CorpseRenderer` for the block entity type `butchery:playercorpse` in `EntityRenderersEvent.RegisterRenderers`. `mods.toml` loads the mod after Butchery, so the registration replaces Butchery's, without a mixin. Block, items, hooks and bleeding stay Butchery's.

- **Pose:** hanging for `blockstate` 1-10 and 20, otherwise sitting; turned by `facing`.
- **Skin:** the owner from the block entity's `PlayerUUID` and `PlayerName` (reread at most once a second). An online player's skin is used directly, otherwise the profile is fetched as for a player head, with the default skin until it arrives. No owner: wide Steve. Slim skins get 3-pixel arms.
- **Geometry:** boxes in the vanilla 64x64 skin layout, drawn by `SkinBox`; gore boxes sample `gore.png` (64x64, 16x16 tiles, positions in `Gore`).
- **Stumps:** on the torso for each missing head or limb; on a head or limb whose torso is gone. A sitting corpse also gets a short torn end in place of a missing leg.
- **Torso:** the chest opens when `chest_skin` or `heart` is removed, the belly when `stomach`, `liver` or `intestines` is. Each opening is a pixel mask over the skin's front face, with a lip of flesh around it, inner walls and a spine. The chest holds ribs (snapped over the heart) and the heart; the belly the liver, stomach (or its torn ends) and intestines. A sitting corpse's belly opens one row less, as the legs pass through the bottom of the torso.
- **Previews:** a block entity that is not the one in the world (JEI's carcass page, [butchery-jei](butchery-jei.md)) is drawn from its `blockstate` in Butchery's order.

### Cutting

`Cutting` handles `PlayerInteractEvent.RightClickBlock` at **high priority** and cancels it on both sides when all of these hold: main hand, the item is in one of the rules' tool tags, the corpse is drained (`isDrained`), and the player isn't sneaking or spectating. Butchery cuts from the same event at normal priority, so cancelling any later gives both its drops and ours. Bleeding and every other click stay Butchery's.

One click:

1. Picks one of the possible cuts at random, each as likely as the others.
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

### Saved state

`CorpseStates` attaches the capability `winterheart_extra_gore:corpse` to the corpse's block entity. It saves in the block NBT under `ForgeCaps` as `removed` and `order` (lists of part names; `order` is not used yet), and reaches clients with the block entity's own update packet, so the mod has no network code.

- **No saved state:** the corpse is whole, whatever its `blockstate`, and writes an empty tag. A corpse Butchery had part-cut is reset to the uncut `blockstate` when a player right-clicks it or starts breaking it.
- **`blockstate`:** kept as a counter, one step per cut through the pose's values in Butchery's order, and 0 (lying) or 1 (hanging) with nothing removed. Butchery still reads it to decide what breaking the corpse drops.
- **Torso:** removing it also removes the chest skin and the organs.
- **`order`:** not used yet.

Parts: `head`, `left_arm`, `right_arm`, `left_leg`, `right_leg`, `chest_skin`, `heart`, `stomach`, `liver`, `intestines`, `torso`. Left and right are the corpse's own.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |

The [cut rules](#cut-rules) and Butchery's `Looting Enchantment` setting. `/extragore set <pos> <part>...|none`, `get <pos>` and `clear <pos>` need permission level 2; setting every part removes the corpse.

## Changes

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
- While the rules fail to load, Butchery's cuts don't show, as a corpse with no saved state is drawn whole.
- A corpse part-cut before this mod counts as whole, so those parts drop a second time.
- Unlike Butchery's, a cut in creative doesn't wear the tool.
- A world datapack overriding `player.json` loses its place above `datapacks/` on the next `/reload`: edit the file here instead.
- Culling uses the box of Butchery's block entity, which is smaller than the corpse, so the corpse may vanish at the edge of the screen. Not observed or tested.
- The sitting legs hide the lower belly.
- An account skin whose hat area is solid black (`Notch`) draws a black head. A vanilla player head with that skin does the same in this pack.
- `mods.toml` accepts exactly Butchery `5.3.1`: recheck the block states, saved data keys and poses before changing it.
