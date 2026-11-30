# outfits-player-skin-uniforms

Make the player look like Lt. Kaamos in tiered uniforms painted onto the skin, instead of bulky armour models. Worn armour makes the player look huge, doesn't suit the setting, and its bulk doesn't line up with TACZ's first-person arms.

- **Feature:** `outfits` (new; no feature doc yet)
- **Added:** 2026-11-29
- **Progress:** 0/10 (keep in sync with the row in [../TODO.md](../TODO.md))

## Steps

- [ ] Try the look without code: paint Kaamos in one uniform and set it as the player's skin, add `net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer` to `hiddenLayers` in `config/firstperson.json`, then aim, reload and look down with a gun. Try wide and slim arms. The user decides whether painted uniforms look good enough; undo the config change afterwards
- [ ] Decide the open questions in Notes
- [ ] Write the feature doc and scaffold `mod-src/winterheart_outfits/` (`./_template/new-mod.sh`), client side
- [ ] Force the Kaamos skin and its arm width on the player
- [ ] Stop worn armour drawing on the player
- [ ] Combine the skin with one overlay per equipped piece, mapped from item IDs by a data file, rebuilt only when equipment changes
- [ ] Paint the overlays, and rename and re-icon the armour items
- [ ] Add 3D hats, hoods or pouches, if decided
- [ ] Test in a running game: first person with and without a gun, third person, inventory preview, Fresh Moves face, Entity Texture Features, cutscenes and Butchery's player corpse
- [ ] Update the feature doc, feature map, `docs/README.md`, CHANGELOG.md and the mod's README and CHANGELOG

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/winterheart_outfits/`
- `mods/`
- `config/firstperson.json`
- `docs/features/outfits.md`
- `docs/README.md`
- `docs/feature-map.md`
- `CHANGELOG.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-11-29: The idea: (1) enforce Lt. Kaamos's skin, (2) replace armour with tiered uniforms, (3) draw them on the skin instead of as a separate layer.
- 2026-11-29: Open questions:
  - How many uniform tiers, and which armour items map to each?
  - Keep the existing armour items (proposed, so recipes, protection, durability and temperature values carry on) or add new ones?
  - Hide armour in third person too (proposed: yes, so both views match)?
  - What does a helmet look like: painted, or a small 3D model?
  - Wide or slim arms?
  - What happens to enchantment glint, armour trims, leather dye and wear, which a painted skin doesn't show?
- 2026-11-29: Nothing below was tested in game; it comes from reading code and pack files.
- 2026-11-29: TACZ 1.1.8 draws first-person arms through vanilla `PlayerRenderer#renderRightHand`/`renderLeftHand`, which use the player's skin (arm and sleeve) and no armour layer. So painted sleeves should show on the gun arms. The arms still won't be joined to the torso.
- 2026-11-29: One override of the player's skin texture and model name on `AbstractClientPlayer` should cover third person, First-person Model's body, TACZ's arms and the inventory preview.
- 2026-11-29: First-person Model's `hiddenLayers` takes render layer class names and applies to its first-person body only.
- 2026-11-29: Armour that looks obtainable (from item names and `config/item_obliterator.json5`): leather, chainmail, iron, gold, diamond and the Legendary Survival Overhaul snow set. Netherite, all Butchery armour and the desert set are blacklisted.
- 2026-11-29: Fresh Moves (`resourcepacks/-1.21.2 Fresh Moves v3.1 (With Animated Eyes).zip`) replaces the player model (`player.jem`, `player_slim.jem`) and draws brows and eyes from spare skin pixels (the brows around u 60–62, v 6–7). The skin and overlays must keep them right. Its effect on TACZ's arms is unchecked.
- 2026-11-29: `config/entity_texture_features.json` has `skinFeaturesEnabled` on; those features are switched by marker pixels in the skin.
- 2026-11-29: The skin's outer layer gives only slight depth. Capes, elytra and backpacks are separate layers and are not part of this.
- 2026-11-29: Armour was hidden before by `Hidden-Armor-1.2.0.zip`, since removed.
- 2026-11-29: Separate from [`winterheart_tacz`](../features/tacz-first-person.md). Its clean-room rules don't apply here.
