# general-in-house-butchering

Replace Butchery (`butchery-5.3.1-forge-1.20.1.jar`) with our own butchering, inspired by it but limited to what the pack needs. A cow-only prototype comes first and decides whether the rest goes ahead.

- **Feature:** `general` (new feature: `carcasses`)
- **Added:** 2026-12-30
- **Progress:** 3/18 (keep in sync with the row in [../TODO.md](../TODO.md))

## Decisions

Settled on 2026-12-30. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Mobs, first release | The livestock pool of [mob-spawning](../features/mob-spawning.md) (cow, pig, sheep, chicken, rabbit, polar bear), plus player, zombie and villager, and the fish that fishing gives (cod, salmon, pufferfish) |
| Mobs, later | Committed, after the first release: the spawned hostiles (skeleton, spider, creeper, enderman). The engine must allow body layouts other than four-legged and humanoid from the start |
| Fish | Butchered lying only, with no hanging or bleeding |
| Gore Edition mobs | `gore_edition:cordyceps_zombie` and `gore_edition:baby_spider` get carcasses in the hostile stage, defined in the pack's datapack on the zombie and spider layouts, so `carcasses` doesn't need Gore Edition |
| Side systems | Hook, blood grate and blood, cleavers, skinning knives, hammers and skull crushing, skins and the tanning rack, salt (basin and formations), sulfur ore, animal fat, and cooking for the kept meats. Nothing else from Butchery; more is added when needed |
| Mod | A new standalone mod, a [submodule](../features/submodules.md): mod ID, folder and repo `carcasses`, feature name `carcasses`. It must work without Winterheart's core mod, Butchery or Gore Edition |
| What goes in `carcasses` | The engine, all species, the player corpse and its editor, the side systems and the JEI pages, with default data that works outside this pack. The pack overrides that data in `datapacks/`. `winterheart_extra_gore`, `winterheart_butchery` and `winterheart_butchery_fixes` are deleted at the end |
| Sulfur ore | Registered by the core mod `winterheart`, beside saltpeter, not in `carcasses`. Used for gunpowder; another use may be added later |
| Cutting order | The rules format of `winterheart_extra_gore` (parts, loot, what must come off first). The prototype cow has a fixed order: head, skin, cut 1, cut 2, cut 3. Animals get a random order within rules after a go, so each part is drawn separately from the start |
| Carcass model | Our own part layout and poses for each species, on the vanilla texture layout, coloured by whichever mob texture is loaded. Not the live model, so Entity Model Features and Fresh Animations don't affect it |
| Drops | Vanilla meat in varying amounts, plus our own items only where vanilla has none: fat, skins, blood, hooves, heads, human and bear meat, and one organ set shared by all species. The pack can swap in Farmer's Delight cuts through loot data. Distinct cuts per species come later |
| Carcass stack size | 8 to 16, configurable. The default of 16 is our pick within the user's range. Carcasses in different states don't stack together |
| Room to hang | Two air blocks are required under the hook. The hanging model stays within them |
| Beef from a cow | A fully cut cow gives 3 to 7 beef before Looting, about 5 on average |
| Breaking a carcass | At any stage it gives itself back as it is, with the parts already cut off still missing |
| Prototype bleeding | A hanging cow bleeds for 45 s with drips, and progress is saved. No blood fluid, grate or puddles until after a go |
| Repo | The prototype is a plain folder, `mod-src/carcasses/`. After a go it moves to its own public repo and becomes a submodule |
| Art generators | In `mod-src/carcasses/tools/`, not `python/carcasses/`, so they move with the mod to its own repo, like `mod-src/seppuku/tools/`. The exception in `AGENTS.md` covers every mod that has, or is decided to get, its own repo, not only this one |
| License | MIT |
| Pack overrides | A new datapack, `datapacks/winterheart_carcasses/`. `datapacks/winterheart_butchery/` is deleted with Butchery |
| Other Butchery work | Held until the go/no-go: [the gore art redo](butchery-articulation-gore-art-redo.md), [the deer compat](butchery-compat-deer-mod.md) and new Butchery patches |
| Removing Butchery | After livestock, fish, humanoids and side systems are done, before the spawned hostiles, which have vanilla drops until their stage |

## Steps

### Cow prototype

Runs beside Butchery, on a copy of a world. It may use Butchery's hook, tools and drop items by ID or tag.

- [x] Create `mod-src/carcasses/` with `new-mod.sh` (not `--standalone` yet), with the MIT license
- [x] Draw a cow carcass, lying and hanging, from our own part layout and the loaded cow texture, with shared gore for every cut stage: head off, skinned, cut 1, cut 2
- [x] Make it playable: an adult cow drops the carcass in place of its beef and leather, and it can be placed, hung, bled and cut up for loot. Cuts and loot come from a data file, not cow-specific code. Turn off `Cow Carcass` in `config/Butchery.toml` for the test
- [ ] Test it in a running game: the [go/no-go checks](#gono-go-checks), plus the headless load test
- [ ] **Go/no-go:** the user looks at the prototype in game and decides. On a no, record why, remove the prototype and close this todo

### After a go

- [ ] Move `mod-src/carcasses/` to its own public repo and mount it as a submodule ([steps](../features/submodules.md#moving-another-mod-to-its-own-repo)). Ask the user first, as this pushes to GitHub
- [ ] Split the steps below into smaller ones or separate todos, following the [decisions](#decisions)
- [ ] Other livestock: pig, sheep, chicken, rabbit and polar bear
- [ ] Fish: cod, salmon and pufferfish, and `winterheart_fishing` giving them
- [ ] Random cutting order for animals: new cuts, rules and loot split for each species
- [ ] Humanoids on one shared body layout: player, zombie and villager. Move the player corpse, its cut rules and the corpse editor over from `winterheart_extra_gore`
- [ ] Supporting systems: hook, blood grate and blood, cleavers, skinning knives, hammers and skull crushing, tanning, salt, fat and meat items, and their recipes. Sulfur and its ore go in `winterheart`
- [ ] JEI pages for the new carcasses and processes, in `carcasses`
- [ ] Move everything that names a `butchery:` ID to the new IDs (see [Files](#files))
- [ ] Remove Butchery, `winterheart_extra_gore`, `winterheart_butchery` and `winterheart_butchery_fixes`, run `./fetch.sh --generate`, and run the headless load test. Existing worlds lose their Butchery blocks and items, so do this before release
- [ ] Spawned hostiles: skeleton, spider, creeper and enderman, then Gore Edition's cordyceps zombie and baby spider. Check that their textures fit the zombie and spider layouts
- [ ] Distinct meat cuts for the species where they matter
- [ ] Update feature docs, feature map, docs index and CHANGELOG.md

## Go/no-go checks

1. The cow reads as a carcass, not as a posed living cow, in both poses and at every stage. This is the user's call.
2. It looks right beside Gore Edition's blood and the player corpse.
3. One adult cow gives one carcass and no beef or leather. A calf gives no carcass. Beef and leather already on the ground stay.
4. It bleeds only when hanging, and the bleed survives a reload.
5. Hanging and lying give the same loot.
6. State and looks survive a restart, in all four facings.
7. A second species would need a data file and a pose, not new logic. Say what the cow needed that breaks this.

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

Prototype:

- `mod-src/carcasses/`, `.gitmodules`
- `datapacks/winterheart_carcasses/`
- `config/Butchery.toml`, `config/carryon-common.toml`
- `docs/features/carcasses.md`

After a go, places that name `butchery:` IDs or depend on Butchery:

- `mod-src/winterheart_extra_gore/`
- `mod-src/winterheart_butchery/`, `python/butchery_jei/`
- `mod-src/winterheart_butchery_fixes/`, `datapacks/winterheart_butchery/`
- `mod-src/winterheart/` (sulfur)
- `mod-src/winterheart_fishing/`, `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`
- `datapacks/winterheart_recipes/`, `python/recipes/gen_recipes.py`
- `datapacks/winterheart_survival/data/winterheart/tags/blocks/`, `datapacks/winterheart_survival/data/butchery/`
- `datapacks/winterheart_guides/data/winterheart/guides/guides.json`, `tools/guide_editor/registry_ids.json`
- `datapacks/winterheart_structures/data/winterheart/structures/{beacon,shipwreck,watchtower}.nbt`
- `python/butchery_tools/`, `resourcepacks/winterheart_assets/assets/butchery/`
- `config/Butchery.toml`, `config/item_obliterator.json5`
- `mods.json`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: The user chose to plan the replacement, with the cow prototype first. Reasons: the patches and reworks Butchery has needed ([butchery-fixes](../features/butchery-fixes.md), [butchery-articulation](../features/butchery-articulation.md)), and bugs in logic repeated per species.
- 2026-12-30: Clean room: Butchery is All Rights Reserved. Implement from [carcass-butchering](../features/carcass-butchering.md), without opening the jar, and don't ship edited copies of its textures or models. The spec covers only the cow and the player corpse; design other species ourselves.
- 2026-12-30: Art is the main cost and risk. Only the tool models and the player corpse have been replaced so far. Drawing with the mob's own texture at runtime is untested for animals; `winterheart_extra_gore` does it with player skins.
- 2026-12-30: `config/Butchery.toml` has drop switches per mob, so species can move over one at a time.
- 2026-12-30: Mobs: considered livestock and corpses, the same plus spawned hostiles, and livestock only. The user chose the first, with the hostiles as a guaranteed later stage. Goat, horse and wolf were dropped from the earlier suggestion because the spawner never places them.
- 2026-12-30: Side systems: considered a survival core, the core plus processing (grinder, skull crushing, acid) and the core plus decoration. The user chose the core with hammers and skull crushing. The goat head mount and rug in `watchtower.nbt` therefore need replacing.
- 2026-12-30: Mod: considered growing `winterheart_butchery`, a new mod, and growing `winterheart_extra_gore`. The user chose a new standalone mod named `carcasses`, which can also be used outside this pack.
- 2026-12-30: Contents of `carcasses`: considered everything, everything but salt and sulfur, and the engine alone. The user chose everything but sulfur ore, so the mod is complete by itself and three Winterheart mods can go.
- 2026-12-30: Cutting order: considered a fixed order, a random one within rules, and cutting the part the player clicks. The user chose fixed for the prototype, to judge the art sooner, and random later.
- 2026-12-30: Carcass model: considered our own layout with the live texture, posing the live model, and hand-made models. The user chose the first: cuts line up whatever resource packs are loaded, and the player corpse already works this way. A pack that rearranges a mob's texture will look wrong on its carcass.
- 2026-12-30: Drops: considered own cuts for every species, vanilla meat plus shared parts, and vanilla items only. The user chose the second, with distinct cuts later: far fewer items to draw and balance, and the meat works in other mods' recipes.
- 2026-12-30: Step 1, decided without asking, so check them:
  - Inferred: the mod is named `Carcasses`, with the package `io.github.soldierdonkey2.carcasses` and a description that doesn't mention this pack (mirrors `mod-src/packfinder/gradle.properties`)
  - Inferred: MIT is set by a `LICENSE` file, `mod_license` and the license packed into the jar (mirrors `mod-src/packfinder/`)
  - Inferred: the mod has its own `.gitignore` and `.gitattributes`, and a README without pack wording, from the start (mirrors the `--standalone` part of `mod-src/_template/new-mod.sh`)
  - Inferred: the version stays 1.0.0 until the first release (mirrors `mod-src/_template/gradle.properties`)
  - Inferred: the empty jar is committed with its source (mirrors `mods/winterheart_extra_gore-1.0.0.jar`, added the same way in `bcd9fd1`)
  - Inferred: no `CHANGELOG.md` line until the cow is playable (mirrors `AGENTS.md`, rule 6)
  - Inferred: `mods.toml` has no optional dependency on Butchery, because IDs and tags are looked up while the game runs (unlike `mod-src/winterheart_extra_gore/src/main/resources/META-INF/mods.toml`, which must load after it)
- 2026-12-30: Step 2, decided without asking, so check them. What was built and tested is in [carcasses](../features/carcasses.md):
  - Inferred: one block, item and block entity for every species, with the species in saved data (mirrors the Gore Edition mobs row under [Decisions](#decisions): a datapack can't register blocks)
  - Inferred: the bled-out condition and the removed parts are saved on the block entity, not block states (mirrors `isDrained` in `docs/features/carcass-butchering.md` and `mod-src/winterheart_extra_gore/src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/CorpseState.java`)
  - Inferred: part names in snake_case, with left and right the animal's own (mirrors `mod-src/winterheart_extra_gore/src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/Part.java`)
  - Inferred: the layout is a JSON file in a resource pack, reloaded with F3+T (mirrors `mod-src/winterheart_extra_gore/src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/CutRules.java`, which reloads from a datapack)
  - Inferred: the skeleton stays until the last cut (mirrors the bones in cut 3 of `docs/features/carcass-butchering.md`)
  - Inferred: hardness 1, blast resistance 10 and honey block sounds (mirrors `docs/features/carcass-butchering.md`)
  - Our own choices, with nothing to mirror: the carcass has its own dead face; no organs are drawn; the udder and tail go with the hide; draining shows only as the slit throat and blood; the cow has a tail, which vanilla's lacks, because from behind the body read as a box without one
- 2026-12-30: Go/no-go check 7, from the art side (corrected after review; the first version said no species would need Java). A species shaped like the cow, with one plain texture, such as a pig, needs only a layout file with its own poses. The skinned painting is scaled to any four-legged body; a body that isn't one also needs its own painting in `gen_gore_textures.py`. These need Java, and all are in the first release:
  - A sheep with wool: the wool is a second texture (`sheep_fur.png`) that is dyed. A carcass now has one mob texture and no tint
  - The player corpse: a skin for each carcass, where the texture is now fixed per species
  - Rabbits: a coat for each carcass. Without Java, each coat would have to be its own species
  - Any size other than the cow's, such as a chicken or rabbit: the hitbox is fixed in `CarcassBlock.java`. The server can't take the size from the layout, which only the client loads, so it belongs in the data file of the next step
  - All of these add to the design and replace nothing: a texture and a tint for each element, a saved variant, and a size in the data file. The block, the saved data and the layout format stay
- 2026-12-30: Step 3, decided without asking, so check them. What was built and tested is in [carcasses](../features/carcasses.md):
  - Inferred: tuning, stack size included, is in the species file and not in a Forge config (mirrors `AGENTS.md`, "Where things go")
  - Inferred: the species file's cuts and their checks (mirrors `mod-src/winterheart_extra_gore/src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/CutRules.java`), except that a loot table is rolled once for a cut, not for each part
  - Inferred: the effects file and leaving out what doesn't exist (mirrors `datapacks/winterheart_butchery/data/winterheart_extra_gore/gore_effects/player.json`)
  - Inferred: bleeding, sounds, tool wear, pickup delay and facing as the hook does (mirrors `docs/features/carcass-butchering.md`)
  - Inferred: a half-bled carcass that is taken down starts again (mirrors `docs/features/carcass-butchering.md`)
  - Inferred: Looting works through vanilla's loot function, not Butchery's odds, where Looting I did nothing (mirrors vanilla's `minecraft:entities/cow` loot table)
  - Inferred: the pack's loot is Butchery's cow with beef for its steaks, and organs aren't multiplied by Looting (mirrors the stages in `docs/features/carcass-butchering.md` and the Drops row under [Decisions](#decisions))
  - Inferred: the mod's own data uses vanilla items and tools, and the pack limits tools and supports to Butchery's (mirrors the "What goes in `carcasses`" row under [Decisions](#decisions))
  - Inferred: `Cow Carcass = false` is committed, so until the go/no-go cows in the pack use the prototype (mirrors the step's own text). On a no, revert that commit
  - Inferred: the second block under a hook is checked only when hanging and stays usable (mirrors the blood grate in the Side systems row under [Decisions](#decisions))
  - Inferred: creative items go in a vanilla tab (mirrors `mod-src/winterheart_extra_gore/src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/ModItems.java`)
  - Our own choices, with nothing to mirror: loot appears at the clicked spot, because inside the carcass it was flung up to 4 blocks away; Carry On lays a hanging carcass down (`config/carryon-common.toml`); a mooshroom keeps Butchery's carcass
- 2026-12-30: Go/no-go check 7, from the gameplay side. Another animal needs a layout, a species file, loot tables, an entity tag and a name, and no Java, except for these:
  - Drops that depend on the animal, such as a sheep's wool colour or the owner of a player's head: nothing about the individual is saved yet
  - A hitbox is at most one block, and two air blocks under a hook is a fixed number: too much for a chicken, too little for anything taller than the cow
  - Wound points are in the species file but follow the pose in the layout, so moving the pose means updating them by hand
  - Already covered by the format: no hanging or no bleeding (fish), different cuts in each pose, and a random order
