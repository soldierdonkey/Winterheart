# carcasses-fish

Add carcasses for cod, salmon and pufferfish, cut up lying down with no hanging or bleeding, and have fishing give them. Drawn by the [style guide](../../mod-src/carcasses/STYLE.md).

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 0/7 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Decisions

Settled on 2027-01-01. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Cuts of a fish | Cod and salmon: head, upper fillet, lower fillet. Pufferfish: spiny skin, then meat. No gutting |
| Loot of cod and salmon, in the pack | Head: 1 bone meal. Upper fillet: 1 `butchery:raw_cod_fillet` or `butchery:raw_salmon`. Lower fillet: 0-1 cod fillet or 0-2 raw salmon, and 1 bone. In all 1-2 and 1-3, as Butchery gives |
| Loot of the pufferfish, in the pack | Skin: 1-10 `butchery:pufferfish_spike`. Meat: 1-3 `butchery:raw_pufferfish` and 1 bone, as Butchery gives |
| Loot in the mod's own data | The same amounts in vanilla items: `minecraft:cod`, `minecraft:salmon` and `minecraft:pufferfish`, and 1 bone meal in place of the spikes |
| Tools | `#carcasses:cleavers` for the heads and the pufferfish's meat, `#carcasses:skinning_knives` for the fillets and the pufferfish's skin |
| Pufferfish shape | Fully puffed, lying on its side |
| `catchItems` format | An item ID with optional NBT, as in `/give`: `"minecraft:cod": "carcasses:carcass{BlockEntityTag:{Species:'carcasses:cod'}}"`. Plain IDs keep working. An entry that can't be read logs a warning and gives the fish's loot table, as an unknown item does now |
| Killed fish | `datapacks/winterheart_carcasses/` empties the entity tags `#carcasses:cod`, `#carcasses:salmon` and `#carcasses:pufferfish`, so they leave no carcass. In the mod alone they do. `fishDropNoCarcass` and `ButcheryCarcassMixin` are removed from `winterheart_fishing`; `fishDropNoLoot` stays |
| After Butchery | Our own items replace its fillets, raw salmon, pufferfish meat and spike, made in [carcasses-processing](carcasses-processing.md) |

## Steps

- [ ] Draw the three layouts, lying only, with the stages of the [cuts](#decisions): cod and salmon whole, head off, and upper fillet off with the spine showing; pufferfish whole and skinned. Correct the stages in the style guide's Fish section to match
- [ ] Add their species files, loot (vanilla items in the mod, Butchery's in `datapacks/winterheart_carcasses/`), names, and the item's look in the hand
- [ ] Let `catchItems` in `winterheart_fishing` take an item with NBT (`FishingLoot.fish`, [format](#decisions)), and switch the three fish to ours
- [ ] Turn off Butchery's fish carcasses in `config/Butchery.toml` (`Cod`, `Salmon`, `Pufferfish`)
- [ ] Keep killed fish dropping no carcass: empty the three entity tags in the pack, and remove `fishDropNoCarcass` and `ButcheryCarcassMixin`
- [ ] Test catching, placing and cutting each fish in game, and that killed ones leave no carcass, also with `fishDropNoLoot` off. Run the headless load test
- [ ] Update feature docs and CHANGELOG.md

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `mod-src/winterheart_fishing/`, `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`
- `config/Butchery.toml`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/features/fishing.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview.
- 2026-12-30: All species share one item, `carcasses:carcass`, with the species in its data, so a plain item ID can't name a cod carcass.
- 2027-01-01: Cuts: considered a short set with the pufferfish on its own, one cut that gives everything, and a full set with gutting. The user chose the first: it keeps the activity without four clicks for little meat, and every stage is easy to tell apart.
- 2027-01-01: `catchItems`: considered an item with NBT, a loot table, and asking `carcasses` for the caught animal's carcass. The user chose the first: a small change that keeps the two mods independent, and these fish have no looks to carry over.
