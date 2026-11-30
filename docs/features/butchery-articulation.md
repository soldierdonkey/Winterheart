# butchery-articulation

The mod `winterheart_extra_gore` draws Butchery's player corpse (`butchery:playercorpse`) part by part from a set of removed parts, with ragged stumps and an open torso. Built in milestones ([todo](../todo/butchery-articulation-random-cut-order.md)); so far the renderer, the saved state and a temporary command. Butchery still handles every click, so parts still come off in its fixed order.

## Files

- `mod-src/winterheart_extra_gore/`: the mod. Under `src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/`:
  - `Part.java`, `ButcheryCorpse.java` (Butchery's IDs, poses and stage order)
  - `CorpseState.java`, `CorpseStates.java` (the saved state)
  - `TempCommands.java` (`/extragore`, temporary)
  - `client/ClientSetup.java` (renderer swap), `client/CorpseRenderer.java` (poses), `client/Torso.java` (cavity and organs), `client/Stumps.java`, `client/CorpseSkins.java`, `client/Gore.java`, `client/Mesh.java`, `client/SkinBox.java`
- `mod-src/winterheart_extra_gore/src/main/resources/assets/winterheart_extra_gore/textures/entity/gore.png`: generated gore textures
- `python/butchery_articulation/gen_gore_textures.py`: writes `gore.png`
- `mods/winterheart_extra_gore-1.0.0.jar`: the built jar

## How it works

### Clean room

The mod uses Butchery's public IDs, block state properties and saved data keys, listed in [carcass-butchering](carcass-butchering.md#player-corpse-531). The poses were matched by eye against screenshots of the game. No Butchery code or model data was read, and the jar has no compile dependency on it. Keep it that way.

### Renderer

`ClientSetup` registers `CorpseRenderer` for the block entity type `butchery:playercorpse` in `EntityRenderersEvent.RegisterRenderers`. `mods.toml` loads the mod after Butchery, so the registration replaces Butchery's, without a mixin. Block, items, hooks and bleeding stay Butchery's.

- **Pose:** hanging for `blockstate` 1-10 and 20, otherwise sitting; turned by `facing`.
- **Skin:** the owner from the block entity's `PlayerUUID` and `PlayerName` (reread at most once a second). An online player's skin is used directly, otherwise the profile is fetched as for a player head, with the default skin until it arrives. No owner: wide Steve. Slim skins get 3-pixel arms.
- **Geometry:** boxes in the vanilla 64x64 skin layout, drawn by `SkinBox`; gore boxes sample `gore.png` (64x64, 16x16 tiles, positions in `Gore`).
- **Stumps:** on the torso for each missing head or limb; on a head or limb whose torso is gone. A sitting corpse also gets a short torn end in place of a missing leg.
- **Torso:** the chest opens when `chest_skin` or `heart` is removed, the belly when `stomach`, `liver` or `intestines` is. Each opening is a pixel mask over the skin's front face, with a lip of flesh around it, inner walls and a spine. The chest holds ribs (snapped over the heart) and the heart; the belly the liver, stomach (or its torn ends) and intestines. A sitting corpse's belly opens one row less, as the legs pass through the bottom of the torso.
- **Previews:** a block entity that is not the one in the world (JEI's carcass page, [butchery-jei](butchery-jei.md)) is drawn from its `blockstate` in Butchery's order.

### Saved state

`CorpseStates` attaches the capability `winterheart_extra_gore:corpse` to the corpse's block entity. It saves in the block NBT under `ForgeCaps` as `removed` and `order` (lists of part names; `order` is not used yet), and reaches clients with the block entity's own update packet, so the mod has no network code. A corpse with no saved state writes an empty tag and is drawn from its `blockstate`. A saved state overrides the `blockstate`.

Parts: `head`, `left_arm`, `right_arm`, `left_leg`, `right_leg`, `chest_skin`, `heart`, `stomach`, `liver`, `intestines`, `torso`. Left and right are the corpse's own.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |

No settings. `/extragore set <pos> <part>...|none`, `get <pos>` and `clear <pos>` need permission level 2.

## Changes

- 2026-11-30: Milestone 1: added `winterheart_extra_gore` 1.0.0 with the renderer, saved state, `/extragore` and generated textures. Tested in a hidden client (`--keep-running`) on a copy of `New World`, with a temporary probe mod (since removed) that moved a spectator camera and took screenshots:
  - Screenshots of Butchery's renderer taken first, then of ours from the same angles: the intact and headless corpse line up in both poses.
  - Removed-part states in both poses, all four facings, every Butchery stage with no saved state, and all 21 stages through the JEI mod's preview code (not the JEI screen itself).
  - Saved states survived a restart and reached the client. Default, slim and ownerless skins drew, and one skin fetched by account name.
  - Headless load test without the probe: pass, joined 30 s after the wait began, `[ExtraGore] replaced the renderer of butchery:playercorpse`, saved state read back, 56 `ERROR` lines, none from the mod.
  - **Not tested:** right-click butchering by hand, structure templates, a multiplayer client, an online player's own skin, shaders.

## Gotchas

- Until the mod takes over the click, a cut on a corpse with a saved state changes nothing visible.
- The todo's rule that a corpse without a saved state counts as whole belongs to the click takeover: change `CorpseStates.removed` then, but keep previews drawn from `blockstate`.
- Culling uses the box of Butchery's block entity, which is smaller than the corpse, so the corpse may vanish at the edge of the screen. Not observed or tested.
- The sitting legs hide the lower belly.
- An account skin whose hat area is solid black (`Notch`) draws a black head. A vanilla player head with that skin does the same in this pack.
- `mods.toml` accepts exactly Butchery `5.3.1`: recheck the block states, saved data keys and poses before changing it.
