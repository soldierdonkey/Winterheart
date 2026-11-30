# butchery-articulation-random-cut-order

A new mod, `winterheart_extra_gore`, that adds more articulation to butchering animals. Body parts come off in a random order that follows a few rules, instead of Butchery's fixed order. A dev-only item sets the exact state of the corpse it is used on. The player corpse comes first.

Purpose:

1. Make butchering more random and less procedural.
2. Allow more natural posing of corpses, especially in gore structures.

- **Feature:** `butchery-articulation` (new; create `docs/features/butchery-articulation.md` from [../_template.md](../_template.md))
- **Added:** 2026-11-28
- **Progress:** 0/10 (keep in sync with the row in [../TODO.md](../TODO.md))

## Behaviour

Player corpse (`butchery:drainedplayercorpse`), visible parts:

| Pose | Butchery today (fixed) | Wanted |
| --- | --- | --- |
| On the ground | head, arm, arm, stomach, torso, legs | Random order. Head, both arms and stomach (any order) come before torso, and legs come last |
| On a hook | head, arm, arm, leg, leg, stomach, torso | Random order. Torso comes last |

**Stages with no visible change** (JEI lists skin, heart, liver and intestine) stay as separate clicks in both poses. Each comes after the stomach and before the torso.

Each cut drops the loot of the part it removes, so a full butchering drops the same items as today, just in a different order.

The rules are data: each part lists the parts that must come off before it. Other animals reuse the same format later.

**Dev-only item:** creative only (in no survival recipe or loot). Used on a corpse, it applies a set state to that corpse: which parts are already gone, and optionally a fixed order for the rest.

**Gore structures:** a posed corpse keeps its state when saved in a structure template. Use extra block NBT on the corpse if that works. If not, use a marker block of ours that holds the state.

**JEI ([butchery-jei](../features/butchery-jei.md)):** no change. The order may differ, but each part still drops what it drops today.

## Guidelines

- Butchery is All Rights Reserved. Don't copy, trace or ship its models, textures or code, adapt its decompiled code, or mixin into its classes (see the notes in [butchery-compat-deer-mod.md](butchery-compat-deer-mod.md)). Refer to its blocks, blockstate properties and loot tables by ID only.
- Only change which parts of Butchery's model the game displays. At runtime, use the baked models Butchery already loads and hide the quads of removed parts. Ship no model data of our own derived from theirs.
- Behaviour follows the clean-room spec in [carcass-butchering.md](../features/carcass-butchering.md). Extend that spec for the player corpse where needed.

## Steps

- [ ] Map the player corpse: for each value of the `blockstate` property (0–19), record the pose (ground or hook), the part it removes (visible or not), and its loot table under `butchery:blocks/…`. Check whether the corpse block has a block entity. Record the result in `carcass-butchering.md`
- [ ] Create `mod-src/winterheart_extra_gore/` from `mod-src/_template/new-mod.sh`
- [ ] Define the data format and write the player rules to `datapacks/winterheart_butchery/data/winterheart_extra_gore/articulation/player.json` (re-read on `/reload`)
- [ ] Store each corpse's state: remaining order and parts removed. Use the corpse's block entity NBT if it has one, otherwise per-position saved data. Sync it to clients, and clear it when the block is removed
- [ ] Take over the cut: intercept the right-click on a drained corpse with the right tool, pick the next part from the rules, roll that part's loot table, apply Looting and organs as the spec says, advance the `blockstate` property, and remove the block after the last cut
- [ ] Client: at bake time, work out which quads belong to each visible part by diffing consecutive stage models in Butchery's fixed order. Wrap the corpse's model to show the full body minus the removed parts, reading the state through model data
- [ ] Add the creative-only dev item: apply a state (parts removed, optional fixed order) to the clicked corpse
- [ ] Gore structures: save a posed corpse in a structure template and place it. If extra block NBT doesn't survive, add a marker block that carries the state and applies it on placement
- [ ] Headless load test, then butcher on the ground and on a hook in a running game: check the order rules, drop totals against JEI, rendering from all four facings, and save/reload
- [ ] Update feature doc, feature map, docs index and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart_extra_gore/`
- `datapacks/winterheart_butchery/data/winterheart_extra_gore/articulation/player.json`
- `docs/features/butchery-articulation.md`
- `docs/features/carcass-butchering.md`
- `docs/feature-map.md`
- `docs/README.md`
- `CHANGELOG.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-11-28: Decided: a new mod, `winterheart_extra_gore`, not `winterheart_butchery` (which stays JEI only).
- 2026-11-28: Decided: stages with no visible change are separate clicks, after the stomach and before the torso, in both poses.
- 2026-11-28: Decided: the dev item is creative only.
- 2026-11-28: Decided: gore structures carry the state as extra block NBT if that works, else a marker block. Structure templates only save NBT for blocks with a block entity, so if Butchery's corpse has none, the marker block is the route.
- 2026-11-28: Decided: the fresh corpse (`butchery:playercorpse`, before draining) is not involved. Only `butchery:drainedplayercorpse` is.
- 2026-11-28: Butchery 5.3.1 (installed on 2026-11-29) rebuilds the player corpse: `butchery:playercorpse` stages 0–20 share one model, a renderer draws the parts in code, and the drained corpse's stage models are gone. If the update lands first, recheck which block is butchered (the decision above may need revisiting) and replace the step that diffs stage models. Both corpse blocks have block entities in 5.2 and 5.3.1. A Forge capability attached to that block entity saves into its NBT, which structure templates keep, so the marker block may not be needed.
- 2026-11-29: The update has landed. Stages, tools, breaking and the death drop are in [carcass-butchering](../features/carcass-butchering.md#player-corpse-531), tested in game. Butchering now happens on `butchery:playercorpse`; `butchery:drainedplayercorpse` is retired, so the "only the drained corpse" decision above is void. The corpse is drawn in code from the owner's skin and has no per-stage models to compare, so the model-diffing step needs a new approach, and the loot of the head is no longer a table. Resolve these before starting. The session that ran the update read Butchery's compiled logic, so it must not implement this.
