# carcasses-fish

Add carcasses for cod, salmon and pufferfish, cut up lying down with no hanging or bleeding, and have fishing give them. Drawn by the [style guide](../../mod-src/carcasses/STYLE.md).

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 7/7 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Decisions

Settled on 2027-01-01. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Cuts of a fish | Cod and salmon: head, upper fillet, lower fillet. Pufferfish: spiny skin, then meat. No gutting |
| Loot of cod and salmon, in the pack | Head: 1 bone meal. Upper fillet: 1 `butchery:raw_cod_fillet` or `butchery:raw_salmon`. Lower fillet: 0-1 cod fillet or 0-2 raw salmon, and 1 bone. In all 1-2 and 1-3, as Butchery gives |
| Loot of the pufferfish, in the pack | Skin: 1-10 `butchery:pufferfish_spike`. Meat: 1-3 `butchery:raw_pufferfish` and 1 bone, as Butchery gives |
| Loot in the mod's own data | The same amounts in vanilla items: `minecraft:cod`, `minecraft:salmon` and `minecraft:pufferfish`, and 1 bone meal in place of the spikes |
| Looting | Adds 0 to 1 a level to the fish meat and the spikes, not to bones and bone meal. The amounts above are without it |
| Tools | `#carcasses:cleavers` for the heads and the pufferfish's meat, `#carcasses:skinning_knives` for the fillets and the pufferfish's skin |
| Pufferfish shape | Fully puffed, lying on its side |
| Drawings | Approved by the user from pictures of every stage, with one change: the cod without its upper fillet has 3 ribs above and 3 below the spine (the draft had 2 below). Fins and bones stay as thick as drawn |
| Tooltip | `Headless` for a cod or a salmon without its head, and `Partly butchered` without its upper fillet too. `Skinned` for a pufferfish without its skin |
| Stacks | 16, for fish in the same state |
| Blood of a fish | A smaller spray than other animals, for all three: a little blood at every cut, the fish stays visible while it is cut, and no stain covers the cod's spine. Effects file `carcasses:fish`, in the mod and in the pack. 3 bursts in the pack, 8 bits in the mod alone, and no flying red bits |
| Guide page | The Butchering page stays as it is: it doesn't say that fish are cut up on the ground |
| Size of the item | True size in the hand, on the ground and in an item frame. Poses are in [carcasses-holding-poses](carcasses-holding-poses.md) |
| A fish clicked onto a hook or chain | It isn't hung or laid down, and the action bar says `This is too small to be hung`. The same for any species that can't hang. Sneaking lays it down beside the hook, as every carcass |
| `catchItems` format | An item ID with optional NBT, as in `/give`: `"minecraft:cod": "carcasses:carcass{BlockEntityTag:{Species:'carcasses:cod',id:'carcasses:carcass'}}"`. With the `id` they stack with other carcasses. Plain IDs keep working. An entry that can't be read logs a warning and gives the fish's loot table, as an unknown item does now |
| Killed fish | `datapacks/winterheart_carcasses/` empties the entity tags `#carcasses:cod`, `#carcasses:salmon` and `#carcasses:pufferfish`, so they leave no carcass. In the mod alone they do. `fishDropNoCarcass` and `ButcheryCarcassMixin` are removed from `winterheart_fishing`; `fishDropNoLoot` stays |
| After Butchery | Our own items replace its fillets, raw salmon, pufferfish meat and spike, made in [carcasses-processing](carcasses-processing.md) |

## Steps

- [x] Draw the three layouts, lying only, with the stages of the [cuts](#decisions): cod and salmon whole, head off, and upper fillet off with the spine showing; pufferfish whole and skinned. Correct the stages in the style guide's Fish section to match
- [x] Add their species files, loot (vanilla items in the mod, Butchery's in `datapacks/winterheart_carcasses/`), names, and the item's look in the hand
- [x] Let `catchItems` in `winterheart_fishing` take an item with NBT (`FishingLoot.fish`, [format](#decisions)), and switch the three fish to ours
- [x] Turn off Butchery's fish carcasses in `config/Butchery.toml` (`Cod`, `Salmon`, `Pufferfish`)
- [x] Keep killed fish dropping no carcass: empty the three entity tags in the pack, and remove `fishDropNoCarcass` and `ButcheryCarcassMixin`
- [x] Test catching, placing and cutting each fish in game, and that killed ones leave no carcass, also with `fishDropNoLoot` off. Run the headless load test
- [x] Update feature docs and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `mod-src/winterheart_fishing/`, `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`
- `config/Butchery.toml`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/features/fishing.md`

## Open questions

- **Should a catch get past ice?** Blocks no step. Reeled in through a hole in the ice, it stays in the hole until the player stands at the edge ([gotcha](../features/fishing.md#gotchas)). Options: (a) leave it, as in vanilla; (b) `winterheart_fishing` throws it higher when there is ice beside the bobber; (c) it goes straight into the inventory. Recommended: (a), as the catch isn't destroyed, and stepping to the edge was enough in all 8 tests, in water 3 blocks deep. By calculation, deeper water takes longer, and the item can come up under the ice, which then has to be broken.

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview.
- 2026-12-30: All species share one item, `carcasses:carcass`, with the species in its data, so a plain item ID can't name a cod carcass.
- 2027-01-01: Cuts: considered a short set with the pufferfish on its own, one cut that gives everything, and a full set with gutting. The user chose the first: it keeps the activity without four clicks for little meat, and every stage is easy to tell apart.
- 2027-01-01: `catchItems`: considered an item with NBT, a loot table, and asking `carcasses` for the caught animal's carcass. The user chose the first: a small change that keeps the two mods independent, and these fish have no looks to carry over.
- 2027-01-01: Inferred: parts are `head`, `upper_fillet` and `lower_fillet`, and for the pufferfish `skin` and `meat` (mirrors the Decisions above, and `CarcassLayout.java`, where only the name `skin` turns hide into meat). They are final once worlds hold them.
- 2027-01-01: Inferred: the fish are as large as the living ones (mirrors `chicken.json` and `rabbit.json`).
- 2027-01-01: Inferred: the skeleton, tail fin and back fins belong to no part (mirrors the ribs in `cow.json`).
- 2027-01-01: Inferred: the pufferfish has a short tail with a fin, though vanilla's puffed one has none (mirrors the chicken's tail and STYLE.md, "Proportions").
- 2027-01-01: Inferred: two new shared tiles, `cut_fillet` and `fish_eye`, as no tile shows a fish's inside or an open eye (mirrors `cut_torso` and `eye` in `gen_gore_textures.py`).
- 2027-01-01: Inferred: the carcass also replaces cooked fish and bone meal (mirrors `chicken.json`, and vanilla's loot tables `minecraft:entities/cod`, `salmon` and `pufferfish`).
- 2027-01-01: Inferred: a carcass takes one block, also the salmon's, whose head and tail stand out (mirrors the cow's `hitbox`).
- 2027-01-01: Inferred: the cuts use the sounds and blood of all others (mirrors `chicken.json`, which names no `effects`). Replaced: see Blood of a fish in the [Decisions](#decisions).
- 2027-01-01: Inferred: the pack has no table of its own for the heads, as they are the same (mirrors the rabbit's `skin.json`).
- 2027-01-01: Found in step 2: an item made from the first example of the `catchItems` decision, which had no `id`, works, but doesn't stack with a carcass that was laid and broken, killed or taken from the creative tab. Those also have the `id` that the game writes. With `{BlockEntityTag:{Species:'carcasses:cod',id:'carcasses:carcass'}}` they stack, so the example now has it.
- 2027-01-01: Inferred: `catchItems` is read once per load, and a bad entry warns then, not at each catch (mirrors the reload listener in `Config.java`, where every other key is read).
- 2027-01-01: Inferred: an entry with anything after the item, such as a count, counts as unreadable (mirrors `/give`, which takes the count as a separate argument).
- 2027-01-01: Inferred: the docs say why the `id` is in the entries, as the JSON can't hold a comment (mirrors the `id` in `docs/features/carcasses.md`, "Block, item and saved data").
- 2027-01-01: The user approved Looting, the tooltips, stacks of 16, the true size and sneaking at a hook ("those are fine, keep going"). They moved from here to the Decisions.
- 2027-01-01: The user saw pictures of the cuts and asked for a "smaller spray for all three fish". Built between steps 3 and 4. It isn't a step, so Progress doesn't count it. On the Butchering guide page: "Leave the page as it is."
- 2027-01-01: Inferred: one effects file for all three fish, named `fish`, in the mod and replaced as a whole by the pack (mirrors `shear.json`, and `default.json` in both).
- 2027-01-01: Inferred: `cut_break` is off for fish, as its red bits are as many and as large as on a chicken and can't be made fewer. Its sound stays, as an entry of the list (mirrors `shear.json`, and `SoundType.HONEY_BLOCK` in `Carcasses.java`).
- 2027-01-01: Inferred: the stain is avoided by not sending the particle that leaves it. The wounds stay where the cuts are (mirrors `wound` in `mod-src/carcasses/README.md`).
- 2027-01-01: Inferred: the amounts, 3 bursts in the pack and 8 bits in the mod alone. No precedent: the fish stays visible and some blood shows at every cut, while 1 burst could hardly be seen at two cuts and 4 bits showed nothing at one ([tests](../features/carcasses.md#changes)). The user then saw the pack's spray beside the old one: "keep the spray as it is".
- 2027-01-01: Found in step 4: Butchery's own fish carcasses can still be laid down and cut up with their switches off, so nobody loses any ([gotchas](../features/carcasses.md#gotchas)). `docs/features/fishing.md` had said otherwise. The switches alone stop the drop, so `fishDropNoCarcass` can go.
- 2027-01-01: Inferred: the emptied tags have `"replace": true` and no entries (mirrors `datapacks/winterheart_carcasses/data/carcasses/tags/items/cleavers.json`).
- 2027-01-01: Inferred: no line in `CHANGELOG.md` for step 5, as players notice nothing (mirrors step 4).
- 2027-01-01: Inferred: a `config.json` that still has `fishDropNoCarcass` gives no warning (mirrors every other unknown key in `Config.java`).
- 2027-01-01: All steps are done. The todo stays open until the user has looked at the fish in the game.
- 2027-01-01: Inferred: no measurement of the frame time for fish, as they have fewer quads than the mix that was within the limit (mirrors the measure in the [overview](general-in-house-butchering.md#notes), step 4).
