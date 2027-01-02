# carcasses

Our own mod `carcasses`, meant to replace Butchery: animals leave carcasses that are hung, bled and cut up for their meat. So far it has the cow, the pig, the sheep, the rabbit, the chicken, the polar bear, the cod, the salmon and the pufferfish. In this pack the three fish come from [fishing](fishing.md#catch-items); a killed one leaves nothing. The user approved the prototype, which had only the cow, on 2026-12-30. What is still to come is in the [overview](../todo/general-in-house-butchering.md). Other animals still leave Butchery's carcasses.

## Files

- `mod-src/carcasses/`: git submodule of <https://github.com/soldierdonkey/carcasses> ([submodules](submodules.md)), with its own README, CHANGELOG, LICENSE and `.gitignore`. The paths below that start with it are in that repo.
- `mod-src/carcasses/README.md`: how to use it, and the species, effects and layout file formats
- `mod-src/carcasses/STYLE.md`: the style guide: how a species has to look, taken from the cow, with a checklist
- `mod-src/carcasses/docs/style/`: its example pictures, and the plain cow texture they are drawn with. Generated, not in the jar
- `mod-src/carcasses/LICENSE`: MIT, also packed into the jar
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Carcasses.java`: entry point; registers the block, item and block entity
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassState.java`: the saved data, used by the block entity and the item
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassBlock.java`, `CarcassBlockEntity.java`, `CarcassItem.java`, `CarcassPose.java`: the block, its data and its item
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Hitbox.java`: the space a carcass fills, and each block's share of it
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassExtraBlock.java`: the invisible block that fills a hitbox larger than a block
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarryOnSupport.java`: lets Carry On lift and put down such a carcass, and looks up which one a player carries; only loaded with that mod
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Species.java`: the rules of a species, read and checked from its data file
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/SpeciesFiles.java`: loads those files
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Looks.java`: the looks that a species file names: read from the animal, kept on the carcass, looked up for drawing and loot
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/LookCondition.java`: the loot condition `carcasses:look`
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Hanging.java`: hangs a carcass from a hook, rope or chain, or says why it can't
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassEffects.java`: loads the effects files; plays the sounds and blood
- `mod-src/carcasses/src/main/resources/data/carcasses/carcass_effects/default.json`: those sounds and blood
- `mod-src/carcasses/src/main/resources/data/carcasses/carcass_effects/shear.json`: the sound of shearing, without blood
- `mod-src/carcasses/src/main/resources/data/carcasses/carcass_effects/fish.json`: the sounds and smaller spray of cutting up a fish
- `config/carryon-common.toml`: how Carry On puts a carcass down (owned by [mod-configs](mod-configs.md))
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Butchering.java`: the click that starts the bleeding or makes a cut, and the bleeding itself
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/AnimalDrops.java`: puts the carcass in an animal's drops
- `config/Butchery.toml`: `Cow Carcass`, `Pig Carcass`, `Sheep Carcass`, `Rabbit`, `Chicken Carcass`, `Polar Bear`, `Cod`, `Salmon` and `Pufferfish` are off (owned by [mod-configs](mod-configs.md))
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Network.java`: sends the species files to players
- `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cow.json`, `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/pig.json`, `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/sheep.json`, `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/rabbit.json`, `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/chicken.json`, `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/polar_bear.json`: the rules of the cow, the pig, the sheep, the rabbit, the chicken and the polar bear
- `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cod.json`, `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/salmon.json`, `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/pufferfish.json`: the rules of the three fish
- `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cow/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/pig/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/sheep/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/rabbit/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/chicken/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/polar_bear/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cod/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/salmon/`, `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/pufferfish/`: what each cut gives, vanilla items only
- `mod-src/carcasses/src/main/resources/data/carcasses/tags/`: which animals leave a cow's, a pig's, a sheep's, a rabbit's, a chicken's, a polar bear's, a cod's, a salmon's or a pufferfish's carcass, and what counts as a cleaver, skinning knife or support
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassLayouts.java`: loads the layout files
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassLayout.java`: reads one layout and turns it into a mesh
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassMesh.java`: the quads, and which of them a state shows
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/LayoutLook.java`: a look as a layout draws it: conditions, textures and tints by name
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassRenderer.java`, `CarcassItemRenderer.java`, `ClientSetup.java`: draw the block and the item
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarryOnModel.java`: tells the item's renderer which carcass a player carries; only used with Carry On
- `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/LargeCarcasses.java`: outline, cracks and break particles of a carcass of several blocks
- `mod-src/carcasses/src/main/resources/data/carryon/tags/blocks/block_blacklist.json`, `mod-src/carcasses/src/main/resources/data/forge/tags/blocks/relocation_not_supported.json`: other mods never move an extra block alone
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json`: the cow: joints, both poses, every element
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/pig.json`: the same for the pig
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/sheep.json`: the same for the sheep, with its wool
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/rabbit.json`: the same for the rabbit, with a texture for each of its seven coats
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/chicken.json`: the same for the chicken, with its feathers
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/polar_bear.json`: the same for the polar bear, over three blocks
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cod.json`: the same for the cod, lying only, as the other fish
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/salmon.json`: the same for the salmon
- `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/pufferfish.json`: the same for the pufferfish, fully puffed
- `mod-src/carcasses/src/main/resources/assets/carcasses/textures/entity/gore.png`, `gore.json`: shared meat, fat, bone and blood, with one block of tiles for each meat palette, and where each tile is. Generated
- `mod-src/carcasses/src/main/resources/assets/carcasses/textures/block/carcass.png`: break particles. Generated
- `mod-src/carcasses/src/main/resources/assets/carcasses/blockstates/carcass.json`, `blockstates/carcass_extra.json`, `models/block/carcass.json`, `models/item/carcass.json`, `lang/en_us.json`: particle-only block model, item display, names
- `mod-src/carcasses/tools/gen_gore_textures.py`: writes the generated textures
- `mod-src/carcasses/tools/preview_layout.py`: draws a layout without the game. `--check` measures it against the style guide
- `mod-src/carcasses/tools/fit_layout.py`: scales a layout to another body, and works out a species' wound points from its pose
- `mod-src/carcasses/tools/gen_style_pictures.py`: writes the pictures of the style guide
- `mods/carcasses-1.0.0.jar`: the built jar
- `datapacks/winterheart_carcasses/`: the pack's loot tables, tool and support tags, effects, and the emptied entity tags of the three fish
- `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`: `catchItems` gives the carcasses of the three fish (owned by [fishing](fishing.md))

## How it works

### Standalone

The mod must work without `winterheart`, Butchery and Gore Edition. It has no dependency on them in `mods.toml` or `build.gradle`; anything of theirs is referred to by ID or tag, and its absence must be harmless. It is a [submodule](submodules.md), so its own files don't mention this pack.

### Pack data

The mod's own data uses vanilla items only: axes, shears, chains, beef, pork, mutton, rabbit or chicken, leather, wool, rabbit hide and feet, feathers, cod, salmon, pufferfish, bone meal, and bones. `datapacks/winterheart_carcasses/` overrides it so that cows, pigs, sheep, rabbits, chickens, polar bears and the three fish give what Butchery's do, with beef, pork, mutton and chicken in place of its cuts. "L" adds 0 to 1 a level of Looting:

| Cut | Tool | Cow, in the pack | Pig, in the pack | Sheep, in the pack |
| --- | --- | --- | --- | --- |
| Wool | `#forge:shears` | | | 1-3 wool in the sheep's colour, also in the mod's own data |
| Head | `#forge:cleaver`, `#c:cleaver` | 1 `butchery:cow_head` | 1 `butchery:pig_head` | 1 `butchery:sheep_head` |
| Skin | `#forge:skinning_knives`, `#c:skinning_knives` | 1-2 `butchery:cow_skin`, L | 1-2 `butchery:pig_skin`, L | 1-2 `butchery:sheep_skin`, L |
| Cut 1 | as the head | 1-2 beef, L; 1 `butchery:animal_fat`; 2 `butchery:hoof`; `butchery:heart`; `butchery:lungs` | 1-2 pork, L; the rest as the cow | 1-2 mutton, L; the rest as the cow |
| Cut 2 | as the head | 1-2 beef, L; 1 fat; 2 `butchery:kidney`; `butchery:liver` | 1-2 pork, L; the rest as the cow | 0-1 mutton, L; the rest as the cow |
| Cut 3 | as the head | 1-3 beef, L; 1 fat; 2 hooves; 1-4 bones; `butchery:intestines`; `butchery:stomach` | 1-2 pork, L; 1 bone; the rest as the cow | 1-2 mutton, L; 1-3 bones; the rest as the cow |

Without Looting a cow gives 3 to 7 beef, 5 on average, a pig 3 to 6 pork, 4.5 on average, and a sheep 2 to 5 mutton, 3.5 on average. In the mod's own data the head of a pig or a sheep gives a bone and the skin 1-2 leather, as the cow's do. The sheep's bone comes with cut 2, so that this cut always gives something.

Wool is 1 to 3, as from shearing a living sheep, and Looting adds none, as in vanilla. A sheep that is killed no longer drops its 1 wool. The pack has no table of its own for it.

The rabbit has two cuts of meat, `front` and `rear`:

| Cut | Tool | Rabbit, in the pack | Rabbit, in the mod's own data |
| --- | --- | --- | --- |
| Head | as above | 1 `butchery:rabbit_head` | 1 bone |
| Skin | as above | 1 `minecraft:rabbit_hide`, L (the mod's table) | the same |
| Front | as the head | 0-1 rabbit, L; 1 `butchery:animal_fat`; `butchery:heart`; `butchery:lungs` | 0-1 rabbit, L; 1 bone |
| Rear | as the head | 1 rabbit, L; 2 fat; 2 `minecraft:rabbit_foot`; 1 bone; 2 `butchery:kidney`; `butchery:liver`; `butchery:intestines`; `butchery:stomach` | 1 rabbit, L; a rabbit's foot in 10%, and 3% more a level of Looting |

That is 1 to 2 rabbit, 1.5 on average. Apart from the meat it is what Butchery's rabbit gives, with the loot of its three cuts in two. In the mod's own data the foot comes as often as from killing a rabbit in vanilla.

The chicken has the same cuts. Its `skin` is its feathers, which come off in one click:

| Cut | Tool | Chicken, in the pack | Chicken, in the mod's own data |
| --- | --- | --- | --- |
| Head | as above | 1 `butchery:chicken_head` | 1 bone |
| Skin | as above | 4 feathers, L | 1-2 feathers, L |
| Front | as the head | 1 chicken, L; 1 `butchery:animal_fat`; 1 `butchery:wishbone`; `butchery:heart`; `butchery:lungs` | 1 chicken, L |
| Rear | as the head | 0-1 chicken, L; 2 fat; 2 `butchery:bird_foot`; 1 bone; 2 `butchery:kidney`; `butchery:liver`; `butchery:intestines`; `butchery:stomach` | 0-1 chicken, L; 1 bone |

That is 1 to 2 chicken, 1.5 on average. Apart from the meat it is what Butchery's chicken gives, which has to be plucked in four clicks of 1 feather each.

The polar bear has the cuts of the cow. Its meat is Butchery's `butchery:raw_polar_bear_meat`, which cooks to `butchery:cooked_polar_bear_meat`; the mod alone gives beef, as vanilla has no bear meat:

| Cut | Tool | Polar bear, in the pack | Polar bear, in the mod's own data |
| --- | --- | --- | --- |
| Head | as above | 1 `butchery:polar_bear_head` | 1 bone |
| Skin | as above | 1-3 `butchery:polar_bear_skin`, L | 1-3 leather, L |
| Cut 1 | as the head | 1-3 bear meat, L; 1-5 `butchery:animal_fat`; `butchery:heart`; `butchery:lungs` | 1-3 beef, L |
| Cut 2 | as the head | 1-3 bear meat, L; 1-5 fat; 2 `butchery:kidney`; `butchery:liver` | 1-3 beef, L |
| Cut 3 | as the head | 2-3 bear meat, L; 1-5 fat; 1-3 bones; `butchery:intestines`; `butchery:stomach`; the fish | 2-3 beef, L; 1-3 bones; the fish |

That is 4 to 9 meat, 6.5 on average. The fish is what a living bear drops in vanilla, by the same chances: 0-2 cod, or in a quarter of the cases salmon, L. Apart from the fish and the least number of meat, 4 and not 3, it is what Butchery's polar bear gives.

The fish aren't gutted. The user chose Butchery's amounts:

| Cut | Tool | Cod, in the pack | Salmon, in the pack | In the mod's own data |
| --- | --- | --- | --- | --- |
| Head | as above | 1 bone meal (the mod's table) | the same | 1 bone meal |
| Upper fillet | as the skin above | 1 `butchery:raw_cod_fillet`, L | 1 `butchery:raw_salmon`, L | 1 cod or salmon, L |
| Lower fillet | as the skin above | 0-1 cod fillet, L; 1 bone | 0-2 raw salmon, L; 1 bone | 0-1 cod or 0-2 salmon, L; 1 bone |

| Cut | Tool | Pufferfish, in the pack | Pufferfish, in the mod's own data |
| --- | --- | --- | --- |
| Skin | as above | 1-10 `butchery:pufferfish_spike`, L | 1 bone meal |
| Meat | as the head | 1-3 `butchery:raw_pufferfish`, L; 1 bone | 1-3 pufferfish, L; 1 bone |

That is 1 to 2 cod fillets, 1.5 on average, 1 to 3 raw salmon, 2 on average, and 1 to 3 pufferfish meat, 2 on average.

Carcasses hang from `butchery:hook` and `butchery:rope` only, and the blood is Gore Edition's. The datapack overrides no species file, as that would replace all of it.

### Clean room

Butchery and Gore Edition are All Rights Reserved. The mod is written from [carcass-butchering](carcass-butchering.md) (behaviour) and [the carcass art audit](../audits/butchery-carcass-art.md) (looks, in words), without opening either jar. Keep it that way.

### Species data

`data/<namespace>/carcasses/<path>.json` holds the rules of species `<namespace>:<path>`: which entity leaves the carcass, what it replaces, stack size, hitbox, room to hang, bleeding and cuts. The format is in the [mod's README](../../mod-src/carcasses/README.md#species-files). No rule of an animal is in Java.

1. `SpeciesFiles` reads the files when a world loads and on `/reload`, and logs `[Carcasses] loaded N species`. A file with a mistake is logged and skipped, and only that species is affected.
2. On `OnDatapackSyncEvent` (joining, `/reload`) `Network` sends the text of the files to each player over the channel `carcasses:main`, and their game parses it the same way. It needs the hitbox, the stack size and the tool tags. In single player both sides share the loaded files, so nothing is sent.
3. The species' `Hitbox` gives the shape of the carcass's block, and of each extra block of a [larger one](#larger-than-a-block), and `CarcassItem.getMaxStackSize` the stack size.

A carcass whose species has no working file keeps its data and can still be placed, broken and picked up. It has the cow's hitbox.

### Looks

A look is what differs between animals of one species, such as a rabbit's coat. The species file says in `looks` which NBT value to read, what to call each result, and the default; `starts_without` says which parts an animal may have lost alive. The format is in the [mod's README](../../mod-src/carcasses/README.md#looks). The sheep uses both: the look `wool` is its `Color`, by the names of the 16 dyes, and one with `Sheared` starts without the part `wool`. A sheep named `jeb_` keeps its real colour. The rabbit's look `coat` is its `RabbitType`: `brown`, `white`, `black`, `white_splotched`, `gold`, `salt`, and `evil` for 99, the killer bunny, which has nothing else of its own. A rabbit named `Toast` keeps its real coat. The coat stays saved to the last cut, as the paws keep their fur.

1. When the animal dies, `AnimalDrops` asks `Looks.fresh`, which saves the animal to NBT (`NbtPredicate.getEntityTagToCompare`, plus its `id`), reads the paths and writes the names into the carcass's `Looks`. For a species without looks the animal isn't saved. A value without a name gives the default and one warning.
2. `Looks.of` says what a look of a carcass is. Drawing, loot and tooltip all ask it, so they agree: the default when the name is missing or unknown, and nothing once the look's `part` is gone.
3. `CarcassState.toItem` makes every item, so kills, pick block, breaking and the creative tab treat looks the same: the default is filled in, and a look whose `part` is gone is left out.

### Block, item and saved data

One block, item and block entity, all `carcasses:carcass`, serve every species: a datapack can't register blocks, and the pack is to add species of its own. A second block, `carcasses:carcass_extra`, fills the rest of a [hitbox larger than a block](#larger-than-a-block). It has no item and no data.

- Block states: `facing` (the side the belly points to) and `pose` (`lying`, `hanging`). Those of the extra block are `x`, `y` and `z`: its place from the carcass, plus 1, 2 and 1.
- Saved data, on the block entity and in the item's `BlockEntityTag`:

| Key | Type | Meaning | When missing |
| --- | --- | --- | --- |
| `Species` | string | Which animal | `carcasses:cow` |
| `Drained` | boolean | It has bled out | false |
| `Bleed` | int | Ticks it has been bleeding. Only while it bleeds | 0 |
| `Removed` | list of strings | Parts cut off. Unknown names are kept | none |
| `Looks` | compound of strings | Looks of this animal by name, such as `wool`: `red`. Unknown ones are kept | the species' defaults |

These names are final: worlds will hold them. `Order` is reserved for a later step. What hasn't started isn't written. The block entity always writes `Species`, because Forge ignores an update packet without data.

The item stacks to the species' `stack_size`; carcasses in different states don't stack together. An untouched cow has no tag as an item, so one from pick block stacks with one from a recipe, a loot table or a plain `/give`. `Removed` is written in alphabetical order, so the order of cutting doesn't matter either. All others have `BlockEntityTag`, in which the game also writes `id:"carcasses:carcass"`. Three things can differ: a `/give` without that `id`, a `/give` that spells out the default values, and creative Ctrl + pick block, which copies all the block's data. Those make their own stack until the carcass is placed and picked. So data that should stack with the mod's own fish has to read `{BlockEntityTag:{Species:"carcasses:cod",id:"carcasses:carcass"}}`, as what [fishing](fishing.md#catch-items) gives does.

Carcasses with different looks don't stack. The default is written too, so changing it later doesn't change the carcasses there are; one without `Looks` gets the default when it is broken or picked. A look with a `part` isn't written once that part is gone, so shorn sheep of every colour stack, also with one that was sheared alive.

Placed by hand, a carcass lies, faces the player and keeps the item's state. Pick block copies the state. The tooltip names a look if the language file has `carcass.<namespace>.<path>.<look>.<name>`, and says `Bled out` when drained. With parts gone it says `Partly butchered`, or, if the language file has `carcass.<namespace>.<path>.without.<part>` for every one of them, those names. So a sheep without wool is `Shorn`, also when it was sheared alive, until its head comes off too. A cod or a salmon without its head is `Headless`, and `Partly butchered` once the upper fillet is off too; a pufferfish without its skin is `Skinned`. A fresh and a drained carcass of each species, with the default looks, are in the creative Food & Drinks tab; of a fish, which doesn't bleed, only the fresh one.

### Drops of the animal

`AnimalDrops` listens to `LivingDropsEvent` at `LOWEST` priority, after other mods have added their drops. If the entity matches a species, is no baby and `doMobLoot` is on, it takes the species' `replaces` items out of that animal's own drop list and adds one carcass. Items on the ground are never touched, unlike Butchery, which deletes beef and leather within 20 blocks.

- How it died doesn't matter. Looting adds nothing to a kill; it counts when cutting.
- Extra drops stay: fat from Hardcore Torches, tallow from Immersive Weathering, a pig's saddle, and the ham that Farmer's Delight's knives give half the time. The feather that those knives add to a chicken goes with the others. Cooked beef, pork, mutton, rabbit, chicken and fish go, so an animal on fire leaves a normal carcass. No other mod's loot modifiers name polar bears, so nothing else drops.
- `#carcasses:cow` holds only `minecraft:cow`, so a mooshroom still leaves Butchery's carcass. `#carcasses:pig` holds only `minecraft:pig`, `#carcasses:sheep` only `minecraft:sheep`, `#carcasses:rabbit` only `minecraft:rabbit`, `#carcasses:chicken` only `minecraft:chicken`, and `#carcasses:polar_bear` only `minecraft:polar_bear`, the only bear in the pack besides pandas.
- `#carcasses:cod`, `#carcasses:salmon` and `#carcasses:pufferfish` hold the living fish of that name in the mod's own data. Its carcass takes the place of the fish, raw or cooked, and of the bone meal that vanilla adds in 5%. The pack empties the three tags, as its carcasses come from [fishing](fishing.md): a killed fish leaves none, and with `fishDropNoLoot` on, as shipped, nothing else either. With that setting off it leaves vanilla's loot, all of it. Only a death looks at these tags, so catching, laying down, cutting and the creative tab don't need them.
- The chicken of a chicken jockey leaves a carcass as any other. Its rider is an entity of its own with drops of its own, so killing one doesn't touch the other. Eggs aren't drops of a dead chicken and stay as they are.
- If two species match one entity, the first by ID is used, with a warning.

The animal's switch in `config/Butchery.toml` (`Cow Carcass`, `Pig Carcass`, `Sheep Carcass`, `Rabbit`, `Chicken Carcass`, `Polar Bear`, `Cod`, `Salmon`, `Pufferfish`) must be off, or it gives both carcasses, and Butchery deletes the beef and leather around a cow. Of the fish, whose tags the pack empties, a killed cod or salmon would leave only Butchery's carcass, and a pufferfish none.

### Hanging

1. `CarcassItem.onItemUseFirst` runs before the clicked block's own `use`, as Butchery's hook may answer every click itself. It acts only on a block in `#carcasses:hanging_supports`, when not sneaking, with either hand.
2. The species' `hanging_room` says how many blocks under the support must be air, the carcass's own included: two for the cow, the pig and the sheep, one for the rabbit and the chicken, three for the polar bear. If they aren't, the action bar says `Needs two free blocks below to hang`, with a text for each number. With an entity in the carcass's own block nothing happens. In both cases the carcass isn't laid against the hook instead. The same goes for a species without a hanging hitbox, such as a fish: the action bar says `This is too small to be hung`. Sneaking skips all of this, and lays any carcass down as a block.
3. The block below becomes `pose=hanging` with the item's state. It faces as the support does, or towards the player if the support has no direction.

With a hitbox larger than a block, the blocks it reaches beside the carcass must be air too, or the action bar says `Needs more free space around it to hang`. The room is never less than the hitbox takes. Blocks under the hook that the hitbox doesn't reach stay ordinary air, and room is checked only when hanging, so a blood grate can go there later. A larger `hanging_room` after `/reload` takes nothing down. When the support is gone, the carcass breaks and drops itself. That is checked only when the block above changes, so one placed by command without a hook stays.

### Larger than a block

A `hitbox` can be up to 48 pixels in each direction, and longer than it is wide; the format is in the [mod's README](../../mod-src/carcasses/README.md#hitbox). Where it reaches out of the carcass's own block, `CarcassExtraBlock` fills the blocks around: at most one further to each side, and two up or down. Only the polar bear needs any: one on each side when it lies, along its spine, and one below when it hangs. Its head and forelegs hang in a third block, which stays free.

**The rule that keeps carcasses from being lost or doubled:** only the carcass's own block ever makes an item, at the moment it goes. An extra block never drops anything and holds no data. Its state says where the carcass is, and `CarcassExtraBlock.carcass` returns it only if one stands there and its hitbox takes in this place. Shape, clicks, breaking and tidying up all ask that one method. An extra block that no carcass claims has no shape, can be replaced like air, and removes itself after a second or, if it wasn't loaded when the carcass went or shrank, on a random tick (about a minute).

| Way in | What happens |
| --- | --- |
| By hand | All blocks must be free, or hold something a placed block replaces, such as grass, snow or water. Otherwise nothing is placed and the action bar says `Needs more free space to lie here`. With a mob in the way nothing happens. Other mods see one placing of several blocks, and can undo all of it |
| By command, a structure or another mod | The extra blocks come on the next tick. Without room the carcass drops itself |
| Loaded, or after `/reload` | Missing extra blocks are filled in, and those no longer needed go. Where something is in the way, the carcass stays without that block until the next load |

| Way out | What happens |
| --- | --- |
| A player breaks any block of it | All of it goes at once. The item, with its state, appears at the block that was broken; none in creative |
| Its hook goes, or the last cut | As for a small one, and its extra blocks go with it |
| An extra block goes in another way: explosion, `/setblock`, another mod | The carcass breaks one tick later and drops its item, if it still stands then |
| Its own block is overwritten by command | All of it goes, without an item |

The tick in between is there because an explosion, `/fill` or `/clone ... move` takes the blocks one after the other: only then is it known whether the carcass goes too.

A click on an extra block is handed on to the carcass, so bleeding and cuts work anywhere, and loot appears in front of the clicked spot. `LargeCarcasses` draws the outline around all of it, the cracks on the carcass, and the bits over all of it. `CarryOnSupport` makes Carry On lift the carcass by any of its blocks, and cancels putting it down where there is no room, so the player goes on carrying it. Placed without that check, as when the player dies, it drops as an item if there is no room. The mod is built against Carry On from Modrinth, but runs without it.

None of this loads a chunk: a neighbour that isn't loaded is left alone and tidied up later.

### Bleeding

A click with one of the species' `bleeding.tool_tags` starts it: main hand, hanging, not drained and not bleeding yet. It costs no durability. `Bleed` then counts ticks while the chunk ticks, so it stops and goes on with the chunk and the world. At `bleeding.seconds` the carcass is `Drained`. Players are only told at the start and the end. The slit throat shows from the start, and blood drips from `bleeding.wound`.

A half-bled carcass that is taken down or laid down has to bleed again from the start. What was cut off stays off.

A tool that could also make an [early cut](#cutting) starts the bleeding first; the next click cuts.

### Cutting

Works on a drained carcass, or at once if the species doesn't bleed, the same in both poses. An **early cut**, one with `before_bleeding` in the species file, also works on a fresh or bleeding carcass, in both poses, and bleeding goes on meanwhile. The sheep's wool is one. Its skin needs both head and wool gone.

What a click does, by what the held tool fits, for a species that bleeds. "Nothing" passes the click on:

| State | Only an early cut | Only bleeding | Both | Only a normal cut |
| --- | --- | --- | --- | --- |
| Fresh, lying | cuts | nothing | cuts | nothing |
| Fresh, hanging | cuts | starts bleeding | starts bleeding | nothing |
| Bleeding | cuts | nothing | cuts | nothing |
| Drained | cuts | nothing | cuts | cuts |

If an early cut's `after` list needs a normal cut, it waits for that one, and so for the bleeding. A warning says so when the data loads, unless `starts_without` names the part. If early cuts take every part, the block is gone and it never bleeds.

One click with the main hand makes one cut:

1. The possible cuts are those whose `after` parts are gone and whose tool is held; a random one is made. The cow's lists leave one at a time.
2. Its loot table is rolled once, with the position, block, tool and player, so vanilla's `looting_enchant` works. There is no `this` entity, so loot that other mods add to cows isn't added. The condition `carcasses:look` makes loot depend on a [look](#looks). If the table is missing, an error is logged and nothing is cut.
3. The tool loses 1 durability, not in creative. The loot appears in front of the clicked spot, with a 10-tick pickup delay.
4. The parts are added to `Removed`. When all are gone, so is the block.

### Effects

`data/carcasses/carcass_effects/default.json` has the sounds and blood of hanging, bleeding and cutting for all species, except the cuts of the fish ([format](../../mod-src/carcasses/README.md#effects)). Blood sprays from the cut's `wound`. The mod's own file uses vanilla particles.

Each cut also plays the event of the block breaking, with its sound and red bits, unless `cut_break` is off.

A cut can name another file with `effects`, for example for shearing without blood. That file's `cut_sounds`, `cut_spray` and `cut_break` then replace those of `default.json`, with nothing taken over. It is a file of its own because the pack replaces `default.json` as a whole. A missing one gives a warning, and the cut has only the event of the block breaking. The sheep's wool uses `carcasses:shear`: the sound of shearing, no blood and no block event.

The cuts of the cod, the salmon and the pufferfish use `carcasses:fish`, in the mod and in the pack. It sprays less, and only particles that are gone within about 2 seconds: the pack's `default.json` hid most of a cod at first when its upper fillet was cut, and the stain of `gore_edition:generic_meats` could then cover the spine for more than 30 seconds. How large a particle is and how long it stays can't be set here, only which one, how many and how fast. `cut_break` is off, as the red bits of the event can't be made fewer; its sound is in the list instead. A change to the cutting sounds in `default.json` has to be made in `fish.json` too.

### Breaking

However it is broken (by a player, an explosion, or its hook going), a carcass gives itself back as it is, with what has been cut off still missing. In creative it drops nothing. One that fills several blocks: [Larger than a block](#larger-than-a-block).

### Stages of the cow

Parts: `head`, `skin`, `right_foreleg`, `left_foreleg`, `shoulder`, `middle`, `right_hindleg`, `left_hindleg`, `rump` (left and right are the animal's own). Each is drawn on its own, so any set can be missing.

| Stage | `Removed` | Shows |
| --- | --- | --- |
| Fresh | none | The hide, eyes shut, tongue out. No wound |
| Drained | none, `Drained` set | A slit throat and dried blood, the only difference from fresh |
| Head off | `head` | Neck in cross-section |
| Skinned | + `skin` | Red meat under a ragged fat cap. Hooves keep their hide |
| Cut 1 | + `shoulder`, `right_foreleg`, `left_foreleg` | Front ribs, and the hollow of the trunk |
| Cut 2 | + `middle` | The whole rib cage, up to the rump |

The pig has the same parts and stages. The sheep has one part more, `wool`, over the hide. It can go at any time before the skin, so whole, drained and head off exist with and without it. Fresh and shorn, it shows no wound.

The rabbit has no `middle`: its stages end with `shoulder` and the forelegs gone, and the next cut takes the rest. It is as large as the living one, which the game draws at 0.6, so its texels are 0.6 pixels, on the fur and on the meat. Hide and meat are separate elements ([style guide](../../mod-src/carcasses/STYLE.md#small-bodies)). Its face has the living rabbit's measures: the nose is as large, and the eyes, shut tight, are as large and in the same place, with lids in the coat's own shadow. The killer bunny has wider lids of its own, as its eyes are twice as wide.

The chicken has the same stages. Its parts are `head`, `skin`, `right_wing`, `left_wing`, `shoulder`, `right_leg`, `left_leg` and `rump`, and without `skin` it is plucked. It is as large as the living one, with texels of 1 pixel. Feathers and meat are separate elements, with one plain box a section for the feathers, so that the back is smooth, and the wings folded close to it. Its shanks and feet keep their skin. The rules for all this are in the [style guide](../../mod-src/carcasses/STYLE.md#birds). It is the first animal with the palette `pale`.

The polar bear has the parts and stages of the cow. It is as large as the living one, which the game draws at 1.2, so its texels are 1.2 pixels: 3 blocks long lying and 3.4 high hanging. Skinned, it keeps the fur on its paws. Hide and meat are separate elements, as vanilla unwraps its trunk in two halves. The rules are in the [style guide](../../mod-src/carcasses/STYLE.md#large-bodies).

The three fish lie only. They neither hang nor bleed, and can be cut as soon as they are laid down. They are as large as the living ones, with texels of 1 pixel; the rules are in the [style guide](../../mod-src/carcasses/STYLE.md#fish).

| Fish | Parts | Stages |
| --- | --- | --- |
| Cod (palette `pale`), salmon (`orange`) | `head`, `upper_fillet`, `lower_fillet` | Whole, eyes open and mouth open; head off; upper fillet off, with the spine on the lower one. The spine, the tail fin and the fins on the back belong to no part |
| Pufferfish (`pale`) | `skin`, `meat` | Whole, fully puffed; skinned, slimmer, with its beak, eyes and tail fin |

The hanging cow reaches 15.8 pixels below its block, the sheep 13.4 and the pig 9, so all fit in their two blocks (`hanging_room`), and the polar bear 31.4, so it fits in three. The rabbit ends 6 above the bottom of its own, the chicken 3.4. `preview_layout.py --check` holds a layout to the room of its species.

### Drawing

1. `CarcassLayouts` reads every `assets/<namespace>/carcasses/<path>.json` on a resource reload, with `gore.json`, and logs `[Carcasses] loaded N carcass layouts`. The format is in the [mod's README](../../mod-src/carcasses/README.md#drawing-carcasses).
2. `CarcassLayout` bakes each pose into quads in block space. `CarcassMesh` keeps the condition of each group of quads.
3. The renderer turns the mesh to `facing` and draws the quads whose condition holds: first those with the mob's texture, then those with each of the layout's further `textures`, then those with `gore.png`. Each texture that shows is one draw call for each carcass.
4. A texture can depend on a [look](#looks), and so can a `tint`, which is multiplied into the vertex colours, and whether an element shows (`when`). A name that the layout doesn't list is drawn as its first one, with one warning until the next reload.

The mob's texture is bound by name each frame, so whichever texture of the animal is loaded shows, at any resolution. A species without a layout isn't drawn, and one warning is logged. One without a `hanging` pose, such as a fish, is drawn lying if it hangs all the same, by command, and one warning is logged then.

A layout's `palette` picks one of the blocks of tiles stacked in `gore.png`: `CarcassLayout` adds that block's place, from `palettes` in `gore.json`, to every tile. So all species share one texture and one draw call for gore. Colours and which animal uses which are in the [style guide](../../mod-src/carcasses/STYLE.md#colours-and-palettes).

**In an inventory slot** (also the hotbar, the creative inventory and JEI), `CarcassItemRenderer` scales the lying animal by how large it looks at the angle that `display.gui` in `models/item/carcass.json` gives: its width or its height there, whichever is larger. From `SLOT_FULL_SIZE` up, about the polar bear, it fills the 16 pixels of the slot. A smaller one fills `(size / SLOT_FULL_SIZE) ^ SLOT_SIZE_DIFFERENCE` of it, so it stays somewhat smaller, but far less so than in truth: a rabbit takes 12.5 pixels. What is seen is centred. Size and place are those of the whole, fresh animal at every stage: what is cut off leaves a gap, and the rest doesn't jump or grow. `CarcassMesh.seen` measures each mesh once, and again after a resource reload. Held, dropped, framed and carried ones are not fitted: they show how large each animal is.

**Carried with Carry On**, a carcass is drawn by that mod, as an item. The item is new and has no data, which would be a whole cow. But first Carry On asks the game for the item's model and says for which player. `ClientSetup` wraps that model in `CarryOnModel` if Carry On is installed: it looks up what this player carries (`CarryOnSupport.carried`) and hands the state to `CarcassItemRenderer`, which uses it for the next item only, and only without a display context, as Carry On draws. So slots, hands, item frames and items on the ground show their own data. What a player carries is in Carry On's synced data, block entity included, so other players see it too; Carry On also saves it with the player. A half-bled carcass is drawn as not bled, as its item is, since it has to start again once laid down.

The meat is painted as an unwrapped animal (`skinned_body`), not as repeating tiles, so fat and muscle follow the body across its sections. `fat_cap` repeats only the thick fat, drawn just above the body to give its edge depth.

## Config / tunables

| Key | File | Default | Effect |
| --- | --- | --- | --- |
| `poses` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json` | see file | How the cow lies and hangs |
| `elements` | same | see file | What is drawn at each stage |
| loot tables | `datapacks/winterheart_carcasses/data/carcasses/loot_tables/cow/` | see files | What each cut gives |
| tool and support tags | `datapacks/winterheart_carcasses/data/carcasses/tags/` | see files | What cuts it, what it hangs from |
| sounds and blood | `datapacks/winterheart_carcasses/data/carcasses/carcass_effects/default.json` | see file | Effects of hanging, bleeding and cutting |
| fish: sounds and blood | `datapacks/winterheart_carcasses/data/carcasses/carcass_effects/fish.json`; for the mod alone `mod-src/carcasses/src/main/resources/data/carcasses/carcass_effects/fish.json` | 3 bursts of `gore_edition:generic_death_blood`, spread and speed 0.04; 8 bits of redstone block, spread 0.04, speed 0.03 | Effects of cutting up a fish |
| `Cow Carcass` | `config/Butchery.toml` | false | On: cows drop Butchery's carcass too |
| `Pig Carcass` | `config/Butchery.toml` | false | On: pigs drop Butchery's carcass too |
| `palette` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json` | `red` | Colour of the meat. Required in every layout |
| `PALETTES` and the colour lists at the top | `mod-src/carcasses/tools/gen_gore_textures.py` | see file | Gore colours; run it after a change |
| `stack_size` | `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cow.json` | 16 | Carcasses in a stack, 8 to 16 |
| `bleeding.seconds` | same | 45 | How long it bleeds |
| `cuts` | same | see file | Order, tools and loot table of each cut |
| `replaces` | same | beef, cooked beef, leather | What the carcass replaces |
| `hitbox` | same | 16 x 12 lying, 12 x 16 hanging | Outline and collision: width, height and maybe length, each 1 to 48. Over 16, extra blocks fill the rest |
| `hanging_room` | same | 2, also when missing | Free blocks needed under the hook, 1 to 3 |
| pig: loot tables | `datapacks/winterheart_carcasses/data/carcasses/loot_tables/pig/` | see files | What each cut of the pig gives |
| pig: `poses`, `elements`, `palette` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/pig.json` | see file; `pink` | How the pig looks |
| pig: `bleeding.seconds` | `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/pig.json` | 35 | How long it bleeds |
| pig: `replaces` | same | pork, cooked pork | What the carcass replaces |
| pig: `hitbox` | same | 16 x 10 lying, 10 x 16 hanging | Outline and collision |
| pig: `hanging_room` | same | 2 | Free blocks needed under the hook |
| pig: `stack_size`, `cuts` | same | 16, see file | As for the cow |
| sheep: loot tables | `datapacks/winterheart_carcasses/data/carcasses/loot_tables/sheep/` | see files | What each cut of the sheep gives |
| sheep: wool | `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/sheep/wool.json` | 1-3 | Wool from shearing the carcass, in the pack too |
| `Sheep Carcass` | `config/Butchery.toml` | false | On: sheep drop Butchery's carcass too |
| sheep: `poses`, `elements`, `palette` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/sheep.json` | see file; `red` | How the sheep looks |
| sheep: `tints` | same | the 16 colours of wool | Colour of the wool |
| sheep: `bleeding.seconds` | `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/sheep.json` | 35 | How long it bleeds |
| sheep: `replaces` | same | mutton, cooked mutton, the 16 wools | What the carcass replaces |
| sheep: `hitbox` | same | 16 x 10 lying, 10 x 16 hanging | Outline and collision |
| sheep: `hanging_room` | same | 2 | Free blocks needed under the hook |
| sheep: `looks`, `starts_without` | same | `wool` from `Color`; `wool` gone if `Sheared` | Colour of the wool, and whether it has any |
| sheep: `stack_size`, `cuts` | same | 16; see file | As for the pig, with the wool as one more cut |
| shearing sound | `mod-src/carcasses/src/main/resources/data/carcasses/carcass_effects/shear.json` | `minecraft:entity.sheep.shear` | Sound of cutting off the wool |
| rabbit: loot tables | `datapacks/winterheart_carcasses/data/carcasses/loot_tables/rabbit/` | see files | What the head, front and rear of the rabbit give |
| rabbit: hide | `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/rabbit/skin.json` | 1, more with Looting | Hide from skinning, in the pack too |
| `Rabbit` | `config/Butchery.toml` | false | On: rabbits drop Butchery's carcass too |
| rabbit: `texture`, `poses`, `elements`, `palette` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/rabbit.json` | see file; `pink` | How the rabbit looks, and the texture of each coat |
| rabbit: `bleeding.seconds` | `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/rabbit.json` | 15 | How long it bleeds |
| rabbit: `replaces` | same | rabbit, cooked rabbit, rabbit hide, rabbit's foot | What the carcass replaces |
| rabbit: `hitbox` | same | 12 x 5 lying, 6 x 10 hanging | Outline and collision |
| rabbit: `hanging_room` | same | 1 | Free blocks needed under the hook |
| rabbit: `looks` | same | `coat` from `RabbitType` | Its coat |
| rabbit: `stack_size`, `cuts` | same | 16; see file | Head, skin, front, rear |
| chicken: loot tables | `datapacks/winterheart_carcasses/data/carcasses/loot_tables/chicken/` | see files | What the head, feathers, front and rear of the chicken give |
| `Chicken Carcass` | `config/Butchery.toml` | false | On: chickens drop Butchery's carcass too |
| chicken: `poses`, `elements`, `palette` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/chicken.json` | see file; `pale` | How the chicken looks |
| chicken: `bleeding.seconds` | `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/chicken.json` | 15 | How long it bleeds |
| chicken: `replaces` | same | chicken, cooked chicken, feather | What the carcass replaces |
| chicken: `hitbox` | same | 12 x 7 lying, 8 x 12 hanging | Outline and collision |
| chicken: `hanging_room` | same | 1 | Free blocks needed under the hook |
| chicken: `stack_size`, `cuts` | same | 16; see file | Head, feathers, front, rear |
| polar bear: loot tables | `datapacks/winterheart_carcasses/data/carcasses/loot_tables/polar_bear/` | see files | What each cut of the polar bear gives |
| `Polar Bear` | `config/Butchery.toml` | false | On: polar bears drop Butchery's carcass too |
| polar bear: `poses`, `elements`, `palette` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/polar_bear.json` | see file; `red` | How the polar bear looks |
| cod, salmon, pufferfish: `poses`, `elements`, `palette` | `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cod.json`, `salmon.json`, `pufferfish.json` | see files; `pale`, `orange`, `pale` | How the fish look |
| polar bear: `bleeding.seconds` | `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/polar_bear.json` | 60 | How long it bleeds |
| polar bear: `replaces` | same | cod, cooked cod, salmon, cooked salmon | What the carcass replaces |
| polar bear: `hitbox` | same | 16 x 16 x 40 lying, 16 x 32 hanging | Outline and collision: two extra blocks lying, one hanging |
| polar bear: `hanging_room` | same | 3 | Free blocks needed under the hook |
| polar bear: `stack_size`, `cuts` | same | 16; see file | As for the cow |
| `Cod`, `Salmon`, `Pufferfish` | `config/Butchery.toml` | false | On: a killed cod or salmon drops Butchery's carcass. A pufferfish never does ([why](butchery-jei.md#gotchas)) |
| fish: entity tags | `datapacks/winterheart_carcasses/data/carcasses/tags/entity_types/cod.json`, `salmon.json`, `pufferfish.json` | empty | Which entities leave a fish carcass when killed. Without these files: the living fish of that name |
| fish: loot tables | `datapacks/winterheart_carcasses/data/carcasses/loot_tables/cod/`, `salmon/`, `pufferfish/` | see files | What the fillets, and the skin and meat of the pufferfish, give |
| fish: head | `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cod/head.json`, `salmon/head.json` | 1 bone meal | What the heads give, in the pack too |
| fish: `replaces` | `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cod.json`, `salmon.json`, `pufferfish.json` | the fish, raw and cooked, bone meal | What the carcass replaces |
| fish: `hitbox` | same | cod 7 x 3 x 15, salmon 10 x 4 x 16, pufferfish 12 x 9 x 12, lying only | Outline and collision. Without `hanging`, it can't be hung |
| fish: `stack_size`, `cuts` | same | 16; see files | Head, upper fillet, lower fillet; for the pufferfish skin, meat |
| `display.gui.rotation` | `mod-src/carcasses/src/main/resources/assets/carcasses/models/item/carcass.json` | `[30, 235, 0]` | Angle at which a slot shows the animal |
| `display.gui.scale` | same | `[1, 1, 1]` | Size of all animals in a slot: at 1 the largest fill its 16 pixels; above 1 they stick out |
| `SLOT_FULL_SIZE` | `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassItemRenderer.java` | 2.21 | How large an animal has to look in a slot, in blocks, to fill it |
| `SLOT_SIZE_DIFFERENCE` | same | 0.25 | How much smaller the others are: 0 fills the slot with every animal, 1 keeps their true sizes to each other |
| `looks` | a species file in `data/<namespace>/carcasses/` | none; the cow, the pig, the chicken, the polar bear and the fish have none | Which saved values of the animal the carcass keeps, their names and the default |
| `starts_without` | same | none | Parts an animal may have lost alive |
| `before_bleeding` | a cut in a species file | `false` | On: the cut can also be made before the animal has bled out |
| `effects` | same | `carcasses:default`; the fish: `carcasses:fish`; the sheep's wool: `carcasses:shear` | Effects file with the sounds and blood of this cut |
| `cut_break` | an effects file in `data/<namespace>/carcass_effects/` | `true` | Off: cutting doesn't also sound and look like the block breaking |
| `MOST`, `SIDE`, `HEIGHT` | `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Hitbox.java` | 48, 1, 2 | Largest side of a hitbox, and how far extra blocks can be from the carcass. They belong together, and `SIDE` and `HEIGHT` set the saved states of the extra block |
| `LEFTOVER_TICKS` | `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassExtraBlock.java` | 20 | When a new extra block looks whether a carcass claims it |
| `carry_on_version` | `mod-src/carcasses/gradle.properties` | `edGQD16r` | Modrinth's ID of the Carry On it is built against (2.1.2.7) |
| `looks`, `textures`, `tints` | a layout in `assets/<namespace>/carcasses/` | none | Textures and colours by look |
| `carcasses:look` | a loot table of a cut | none | Loot by look |
| `KEEP` | `mod-src/carcasses/tools/fit_layout.py` | 2.2 | Sides up to this many pixels aren't scaled |
| `RIB_PITCH` | same | 1.65 | Distance between ribs, and so their number |
| `NARROW`, `NARROW_STEP`, `NARROW_INSET` | same | 11, 1.05, 0.3 | Below this body width, the largest step between shells and the largest inset |
| `NECK_OUT`, `NECK_LEAST` | same | 0.3, 1 | Length of a scaled neck: how far out the head stands |
| `NECK_WIDTH`, `NECK_DEPTH` | same | see file | Thickness of a scaled neck, from the head and the shoulder |
| `NECK_REACH` | same | 10 | Largest turn, in degrees, that brings a scaled neck to the floor |
| `NECK_IN` | same | 2 | Least that a scaled neck reaches into the shoulder |
| `HEAD_TURN`, `LONG_NECK_TURN`, `LONG_NECK` | same | 16, 35, 2 | Turn of the hanging head, in degrees, above which `scale` warns; the second when the head stands this far out |
| `OUT` | same | 0.3 | How far the bleeding wound lies in front of the throat |
| `--tolerance` | same | 1 | How far, in pixels, a wound may be from the computed point |

## Changes

- 2027-01-01: Closed the todo `carcasses-fish`: fishing gives our carcasses of cod, salmon and pufferfish. The user looked at them in the game: "all fine". The reasons for each decision are in the todo file in git history. What is still wanted has todos of its own: [our own fillets, meat and spikes](../todo/carcasses-processing.md) and [holding poses](../todo/carcasses-holding-poses.md).
- 2027-01-01: Tested the cod, the salmon and the pufferfish from the cast to the last cut, on the files as they are shipped. No code or data changed. In the hidden client with a temporary probe mod, since removed (server at 20 ticks a second, `Carcass Test`), sanity and mob spawns off:
  - **The whole way, with the rod, the use key and the attack key:** nine natural bites, three of each fish, each in fresh water that a glowing floor kept from freezing, after 157 to 707 ticks. Every carcass reached the inventory. One of each was laid down and cut to the end with cleaver and skinning knife, and its loot picked up by walking over it: 1 cod fillet, 1 bone meal and 1 bone; 2 raw salmon, 1 bone meal and 1 bone; 6 spikes, 1 pufferfish meat and 1 bone. Two of each were cut once, broken by hand, and stacked.
  - **After a restart** the half-cut ones were the same, on the ground and in the inventory, stacked with each other, and could be cut to the end. The cod needed a second run: in the first, the attack key did nothing to it in the first moments after joining.
  - **Blood:** every cut sent what `fish.json` says, 14 in the pack and 8 in the mod alone.
  - **Ice:** a pufferfish reeled in with ice between it and the player, one block or two rows, stopped at the ice and sank beside it. With the ice gone, the player stepped in and had it. Through a hole of one block in a sheet of ice, from 3 and 4 blocks away, all 8 catches stayed in the hole. They floated up again, and the player got each one by standing at the edge, between 3 and 8 seconds later. So the pufferfish that was lost in the entry below was most likely still in the water. Nothing was changed ([gotcha](fishing.md#gotchas)). Two more casts through the hole had no bite in 90 seconds.
  - **A cod disappeared** from a test pond of ten within a few minutes, in 3 of 12 fillings that were watched, and never more than one. Cause not found.
  - **Without the pack:** a game folder with only this mod and the probe. Each fish, killed with a sword, left its carcass, which was picked up, laid down and cut up with axe and shears: 1 cod, 3 salmon and 1 pufferfish, each with 1 bone meal and 1 bone. No ERROR lines.
  - **Killed fish in the pack:** the counts, with `fishDropNoLoot` on and off, are in the entry below and weren't repeated, as nothing has changed since. One of each, killed with a sword in water, left nothing.
  - **Load test** without the probe, `./run-pack.sh --headless --world "Carcass Test"`: pass, joined in 32 s, `loaded 9 species`, `loaded 9 carcass layouts`, effects `files: 3`, `[Fishing] config loaded`, 56 ERROR lines as before, none from `carcasses` or the fishing mod.
  - **Not tested:** how casting, the spray and the sounds feel, flicker while walking around a fish, shaders, and a second player. The user looks at the first three in the game. Seen in the pictures, and older than these carcasses: while a cast is charged, the player's raised arms cover up to half of the screen.
- 2027-01-01: The pack empties `#carcasses:cod`, `#carcasses:salmon` and `#carcasses:pufferfish`, so a killed fish leaves no carcass whatever [fishing](fishing.md)'s settings say. Until now only its `fishDropNoLoot` kept ours away. Nothing changes with the settings as shipped, and nothing changed in the mod, where a killed fish still leaves its carcass. Tested in the hidden client with a temporary probe mod, since removed (server at 20 ticks a second, `Carcass Test`), with [fishing](fishing.md)'s mixin against Butchery's fish carcasses already removed:
  - **As shipped:** 55 of each fish killed left nothing: by a player, burning, by `/kill`, and 5 from a bucket.
  - **With `fishDropNoLoot` off**, by a test datapack: 20 of each left 20 fish, cooked from a burning cod or salmon, with bone meal from 7 of the 60, and no carcass of ours or Butchery's. The same for 5 of each with the removed `fishDropNoCarcass` still in the file, set to false.
  - **With that setting off and the tags filled again:** 5 of each left 5 of ours, so the test would have noticed one. This is also what the mod's own tags do; the mod without the pack wasn't launched.
  - **Others:** 6 cows and 9 chickens left ours, 3 squid Butchery's.
  - **Catches:** 44 of each fish, pulled in without the wait for a bite, gave one of ours each. They stacked with one of the creative tab, and could be laid down, broken and cut up with their loot. Caught with a rod, from the cast to the inventory: a cod, a salmon, two pufferfish and a tropical fish. A third pufferfish was reeled in but didn't reach the inventory, most likely held by ice, which does that (entry above): the test's water, used for the third fish in a row, starts to freeze over within a minute. The next cast there, for a tropical fish, landed on ice and caught nothing. In fresh water all came.
  - **What the tags hold**, by `/forge tags`: `forge:cod`, `forge:salmon`, `forge:pufferfish` and the same three of `c:` hold only vanilla's fish, so no other mob of the pack counts as one of them. Ours are known and empty.
  - **Load test** without the probe, `./run-pack.sh --headless --world "Carcass Test"`: pass, joined in 26 s, `loaded 9 species`, `[Fishing] config loaded`, and the same 56 ERROR lines as before, none from the change. A first try crashed in GLFW while the game looked for the monitor, as the laptop's lid was opened at that moment.
- 2027-01-01: Butchery's `Cod`, `Salmon` and `Pufferfish` in `config/Butchery.toml` are off, as fishing gives ours. Killed fish leave nothing, as before. Nothing changed in the mod. Tested in the hidden client with a temporary probe mod, since removed (server at 20 ticks a second, `Carcass Test`), once with the switches on and, after a restart, with them off:
  - **Butchery's own carcasses work the same with the switches off** ([gotchas](#gotchas)). Cod, salmon and pufferfish: laid down by hand, cut by its cleaver to the end (1 or 2 cuts) with the same kinds of loot, hung from its hook and cut there, broken, and laid down before the restart and cut after it. The same for drained cows, pigs, sheep, rabbits, chickens and polar bears, whose switches were on for the first run only: laid, first two cuts, broken, and from before the restart. A fresh cow hung and bled out. The goat, whose switch stays on, was the control.
  - **The switches alone stop the drop.** With `fishDropNoCarcass` off by a test datapack, cod and salmon that a player killed left Butchery's carcass with the switches on, and nothing with them off (15 of each, 5 of them burning, and 5 more by `/kill`, which left nothing either way). Butchery's pufferfish dropped in neither case ([why](butchery-jei.md#gotchas)). With `fishDropNoLoot` off, every killed fish left ours, as the entity tags still hold them, and Butchery's only with the switches on and `fishDropNoCarcass` off.
  - **As shipped:** 35 of each fish killed left nothing, and a chicken still left ours. 43 catches of each fish gave one of ours each, which stacked; one of each, laid down and cut up, gave its loot.
  - **Load test** without the probe, `./run-pack.sh --headless --world "Carcass Test"`: pass, joined in 26 s, `loaded 9 species`, `[Fishing] config loaded`, 56 ERROR lines as before, none from `carcasses` or the fishing mod. The game wrote `config/Butchery.toml` again without a change.
  - **Not tested:** the later cuts of the six animals, and other entities than vanilla's cod, salmon and pufferfish that Butchery's three switches may be for, by tags such as `forge:cod`.
- 2027-01-01: Cutting up a fish sprays less blood, in the pack and in the mod alone. The user had seen pictures of a cod partly or mostly hidden by the blood at first and then stained: "yes, smaller spray for all three fish". Each cut sent 8 `gore_edition:generic_death_blood`, 4 `gore_edition:generic_meats` and the red bits of the block event. It now sends 3 of the first, slower and closer together, and nothing else; the mod alone sends 8 bits of redstone block instead of 12 and the event ([Effects](#effects)). No Java changed. Tested with a temporary probe mod, since removed, in hidden clients on `Carcass Test` (a copy of a world, server at 20 ticks a second), sanity and mob spawns off, with the player's visible breath off in the client config for the pictures, since put back:
  - **Which particle does what:** each was sent alone at the wound of a cod. `generic_death_blood` makes the mound, and is gone between 0.7 and 1.5 seconds later, whether 1, 3 or 8 are sent. `generic_meats` makes the stain, still there after 30 seconds.
  - **How much of the fish is hidden**, counted in pictures against a clean one of the same stage: the cod's upper fillet 54 to 67% before (three cuts) and 6 to 22% now (six) after 0.4 seconds, and 1 to 32% before and nothing now after 5 seconds. The other stages at most 21% now after 0.4 seconds, and nothing from 1.5 seconds on. Some blood showed at every cut.
  - **Other amounts:** 1 burst could hardly be seen at the salmon's upper fillet and the pufferfish's skin. 4 bits of redstone block showed nothing at one of ten cuts, so the mod alone has 8.
  - **Sounds:** every cut of the fish sent the same sounds as before, that of the block breaking included. Its pitch now varies by up to 10%, like the others'.
  - **Other animals:** eight cuts of a chicken sent the same sounds, particles and events to the same places with the old and the new jar. The species files of the six other animals and both `default.json` are unchanged.
  - **Without the pack:** a game folder with only this mod and the probe. The same cuts sent what the mod's own file says; the fish stayed visible, one cod hidden to 43% after 0.4 seconds, and the last bits were gone before 5 seconds. No ERROR lines.
  - **Load test** without the probe, `./run-pack.sh --headless --world "Carcass Test"`: pass, joined in 28 s, `loaded 9 species`, `loaded effects: 2 sprays, drips; files: 3` (2 before). 56 ERROR lines as before, none from `carcasses`, and no warning about an effects file or a particle.
- 2027-01-01: Fishing gives the carcasses of cod, salmon and pufferfish. Nothing changed in the mod itself; the tests are in [fishing](fishing.md#changes).
- 2027-01-01: The cod, the salmon and the pufferfish can be laid down and cut up: species files, loot, names and tags. Nothing gives them in survival yet: fishing still gives Butchery's, and a killed fish leaves nothing as before. Clicked onto a hook, they say `This is too small to be hung`, as the user asked, and so does any species that can't hang; before, such a click did nothing and said nothing. How carcasses are drawn in the hand, in a slot, on the ground and in an item frame didn't change. Tested with a temporary probe mod, since removed, in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second), sanity and mob spawns off:
  - **Cutting, in the pack:** each fish laid down was cut at once, in order, with cleaver and skinning knife, and all the way with a Farmer's Delight knife. The tool of another cut, shears, a stick, an axe and a bare hand did nothing. Each cut cost 1 durability and sprayed blood at the wound.
  - **Loot, in the pack**, 100 of each: 1 to 2 cod fillets, 1.46 on average, 1 to 3 raw salmon, 1.92, and 1 to 3 pufferfish meat, 1.96, always with 1 bone; 1 bone meal from every head; 1 to 10 spikes, 5.3. 50 with Looting III: 4.4 cod fillets, 4.9 raw salmon, 3.7 pufferfish meat and 6.8 spikes on average, still 1 bone and 1 bone meal.
  - **Hook and rope:** every stage of each fish, from either hand, in creative mode and with no room below, stayed in the hand with the message. Sneaking laid all three, and a chicken, down beside the support. A chicken and a cow hung from either hand, and said how much room they need without it.
  - **Moving:** a laid and broken fish stacked with two others, whole and at each half-cut stage. Pick block, shallow water and Carry On kept it as it was. One made by a command without the `id` didn't stack ([why](#block-item-and-saved-data)).
  - **Saving:** all eight stages were the same after a restart. The cod without its upper fillet was then cut, and that worked.
  - **Killed fish, in the pack:** 35 of each, hit by a player, burning, from a bucket or by `/kill`, left nothing with the present fishing config. Three chickens left one carcass each.
  - **Without the pack:** a game folder with only this mod and the probe. 60 of each fish, killed in the same four ways, left one carcass each and no fish or bone meal. 40 of each cut with axe and shears gave 1 to 2 cod, 1 to 3 salmon and 1 to 3 pufferfish, and only vanilla items; clicks, a chain, stacks, tooltips as in the pack. No ERROR lines.
  - **Pictures:** in first and third person, in a slot, on the ground and in an item frame all three are recognisable. The cod is small in a frame, and in first person the salmon and the pufferfish run a little over the edge of the screen, as the chicken does. Cutting off the upper fillet hides most of a cod behind blood at first, and a stain stays for more than 30 seconds, gone after 90.
  - **Load test** without the probe, `./run-pack.sh --headless --world "Carcass Test"`: pass, joined in 26 s, `loaded 9 species`, `loaded 9 carcass layouts`. `/loot` gave Butchery's fillet, raw salmon, spikes and pufferfish meat. 56 ERROR lines as before, none from `carcasses`.
- 2027-01-01: Drew the cod, the salmon and the pufferfish. Nothing changes for players yet: they have no species files. The gore texture got the palette `orange` for the salmon and two tiles, `cut_fillet` and `fish_eye`; all older tiles keep their places and pixels. A layout without a hanging pose no longer logs a warning at every load, only when such a carcass hangs, and `preview_layout.py` draws and checks it. The style guide's rules for [fish](../../mod-src/carcasses/STYLE.md#fish) are now tested, with the stages of the [cuts](#stages-of-the-cow). The user looked at pictures of every stage before anything was committed: "they look good. the fins are fine", with one change, a third rib below the cod's spine, so that it has 3 above and 3 below. Tested with a temporary probe mod, since removed, in a hidden client on `Carcass Test` (sanity and mob spawns off):
  - **Pictures:** every stage of the three, placed with `/setblock`, from the front, from behind and from above. They look like the approved ones, rib included, with no faces fighting for the same place and no gaps. These are stills: nobody has walked around them yet.
  - **Other animals:** every vertex, colour and texture place of cow, pig, sheep, rabbit, chicken and polar bear, in 188 states, is the same with the old and the new jar, allowing for the taller texture.
  - **Under a chain,** set by command: drawn lying, with the one warning. None at loading.
  - **Tools:** `preview_layout.py --floor --check` finds nothing in the three layouts, and `gen_gore_textures.py` writes the committed texture again.
  - **Headless load test** with the final jar (`--world "Carcass Test"`), passed: joined in 26 s, 6 species, 9 layouts and the effects loaded (2 files), 56 ERROR lines, the same ones as with the jar before, none from `carcasses`.
- 2027-01-01: Closed the todo `carcasses-livestock`: pigs, sheep, chickens, rabbits and polar bears leave our carcass. The user looked at every animal and stage in the game and found three faults, since fixed: the cow in Carry On's hands, the size in inventory slots and the rabbit's face. "everything else works". The reasons for each decision are in the todo file in git history. Not tested: a second player, shaders, mobs walking around carcasses, and the final version on a dedicated server. What is still wanted has todos of its own: [holding poses](../todo/carcasses-holding-poses.md), and [living animals that match their carcasses](../todo/carcasses-live-mob-models.md), dyed wool included.
- 2027-01-01: The rabbit has the face of the living one, with its eyes shut tight. The user had seen it in the game: "fresh rabbit eyes are too small and the nose is too large, and they are on the same vertical level. they do not carry the same feel as the vanilla rabbit does". Only its layout changed, and the style guide with its checker. From two versions in pictures they picked the one with shut eyes over a dull slit as on the other animals, and left the chicken's face as it is. Three rules of the style guide were the cause: hide had to be 0.8 thick, which made the nose too large; the eye was a slit under the lid, which on a rabbit is beside the nose; and one pair of lids served all coats, so wide that it read as a plate. The guide now has rules for the [face of a small animal](../../mod-src/carcasses/STYLE.md#small-bodies), with the chicken as an approved exception. `preview_layout.py --check` allows hide of 0.6 where a side shows a whole texel, only in a layout whose texels are mostly under 0.8 pixels, so of these six only in the rabbit's. Tested in hidden clients on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed, sanity and mob spawns off:
  - **Measures**, calculated from the layouts, in pixels, seen straight from the front (all coats but the killer bunny):

    | | Living | Before | Now |
    | --- | --- | --- | --- |
    | Nose | 0.6 x 0.6 | 0.9 x 0.85 | 0.6 x 0.6 |
    | Area of both eyes, lids included | 1.44 | 0.39, only the slits read as eyes | 1.68, of which the slits 0.40 |
    | Middle of the eyes above the middle of the nose | 0.60 | 0.23 | 0.44 |

  - **Pictures** before and after, all seven coats beside the living rabbit from the same angles: straight into the face, from above, from low down, from below when hanging, fresh and bled, and from a player's eyes 1.6, 3 and 6 blocks away. In all of them the eyes are above the nose, and nothing of the lids looks loose from the side.
  - **Killer bunny:** in the first build it had a second lid beside the usual one, and the edge between them showed as a dotted bright line, while the slit closed only half of the eye. It now has one wide pair of lids and slits.
  - **No living eye shows:** with the eyes painted in a loud colour, the previewer finds none of it from 108 directions, on the head alone and on the whole animal in both poses, fresh and bled, in any coat.
  - **No flicker** in pictures from three places a little apart, 16 and 40 blocks away.
  - **Only the face changed:** in 20 of the rabbit's 28 states, for every coat, the 42 quads of the old nose, lids and eyes are gone and 30 new ones are there; all others are the same, and so are the 8 states without the head. The other five species have the same vertices in all 160 states, and as items in 450 drawings. In the jar only `rabbit.json` differs.
  - **Cuts:** bled, all cuts in their order, lying and hanging, with some wrong tools tried before each. The head comes off in one cut, face and all.
  - **Inventory slot** at GUI scale 2 to 5: 12.5 pixels wide as before, nothing outside the slot. **Carry On** draws three coats and one without its head as they are.
  - Headless run without the probe (`--world "Carcass Test"`) passed: joined in 27 s, 6 species, 6 layouts, 56 ERROR lines, none from `carcasses`.
  - Not tested: a resource pack with its own rabbit (none in the instance has one) and shaders.
- 2026-12-31: Carcasses are larger in an inventory slot; the user had found them too small. The view there turned from 215 to 235 degrees, as a long animal looks shorter from there and so can be larger, and what is seen is centred ([Drawing](#drawing)). Small animals stay somewhat smaller than large ones, which the user picked from pictures over every animal filling its slot. `SLOT` is gone. Tested in hidden clients on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed, sanity and mob spawns off:
  - **Size**, width x height in the 16 x 16 pixels of a slot, from the game's own vertices, and how much of the slot the whole animal covers, calculated from the layouts:

    | | Before | After |
    | --- | --- | --- |
    | Cow | 14.6 x 9.6, 36% | 15.3 x 11.9, 45% |
    | Pig | 12.4 x 8.7, 26% | 14.4 x 13.0, 45% |
    | Sheep | 13.6 x 9.0, 30% | 15.1 x 11.8, 41% |
    | Rabbit | 6.7 x 3.8, 5% | 12.5 x 8.5, 23% |
    | Chicken | 8.2 x 5.1, 9% | 13.1 x 10.0, 26% |
    | Polar bear | 14.8 x 11.4, 39% | 15.7 x 16.0, 59% |

  - **Nothing outside a slot:** in pictures of the inventory at GUI scale 2, 3, 4 and 5, with 27 carcasses and 9 other items, no pixel changed outside the slots. No whole animal is off centre, and none of the 30 states that were drawn reaches past the edge. By calculation none of 195 states does (each stage, and each part gone alone).
  - **Pictures** before and after: inventory and hotbar at the four scales, the creative inventory and JEI at scale 3. In the inventory six whole, six bled out with head and skin off, red, light blue and shorn sheep, two rabbit coats, the last stage of four, and stacks of 16, whose number is as readable as on white wool. JEI lists all carcasses as one entry, so only the chicken was seen there.
  - **Only the slot changed:** with the jar before and after, all six in five states have the same vertices held in both hands, in first and third person, dropped, in an item frame, on a head and as Carry On draws them, and so have 188 states in the world. Carry On still draws what it carries.
  - **Other species:** a test animal larger than the bear filled the slot and stayed inside it, and one much smaller than the rabbit was 9.6 pixels high. After a resource reload all were the same as before it.
  - Headless run without the probe (`--world "Carcass Test"`) passed: joined in 28 s, 6 species, 6 layouts, 56 ERROR lines, none from `carcasses`.
  - Not tested: a resource pack that turns the item otherwise, and the screens of other mods, such as backpacks. They should follow, as they draw items in the same way.
- 2026-12-31: Carry On shows the carcass that is carried; before, it always showed a whole cow, in every view. Only the picture was wrong, what was put down was right. Cause: Carry On draws a new item without data, which for us is a cow ([Drawing](#drawing)). New class `CarryOnModel`; size and place stay as Carry On gives them. Tested in hidden clients on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed, sanity and mob spawns off:
  - **What is drawn:** Carry On's own functions give the same vertices as the item with that data, in 188 checks: every stage and look of all six, a half-bled one (drawn as not bled) and one without data (a cow). With the old jar 185 of them failed.
  - **Pictures** of 12 carcasses, before and after: first person looking level and 30 and 60 degrees down, third person from both sides. Once in the pack, with First-person Model, and once with only Carry On, which then draws first person in another way.
  - **Lifted and put down by key**, one of each species: right in the hands, and with its data once down. Test species of several blocks too, lifted by each block, with and without room, as when extra blocks were added.
  - **Other players:** three at once, with a red sheep, a skinned bear and a killer bunny, while the player carried a chicken. Each had its own, and a plain cow in the hotbar and one on the ground stayed cows. They existed only in the client, with the data that a server would send.
  - **After a restart** the red sheep was still in the hands, and after a trip to the Nether and back.
  - **Polar bear:** looking level it leaves the crosshair free. Its back reaches 25% of the screen's height in the middle in the pack and 47% with only Carry On; the crosshair is at 50%. Looking down to put it down, it hides the spot in the pack, as the cow and the sheep do.
  - **Without Carry On** and the pack: bears killed, hung, bled and cut as before, no ERROR lines.
  - Headless run without the probe (`--world "Carcass Test"`) passed: joined in 27 s, 6 species, 6 layouts, 56 ERROR lines, none from `carcasses`.
  - Not tested: a real second player, a dedicated server, and carrying while walking, sneaking or swimming.
- 2026-12-31: Tested all six animals together. No change to the mod but two sentences in its README and CHANGELOG, so its jar is the same. Corrected this doc where it spoke only of the cow or was out of date. Everything ran on the committed jar, in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off:
  - **Killed in the same tick:** two of each and a young one of each, among beef, red wool, cod, feathers and rabbit's feet lying there: two carcasses of each, nothing from the young ones, none of Butchery's, and the items stayed. Picked up, they made six stacks of 2.
  - **Side by side on six hooks without a gap**, the bear between the cow and the rabbit: all hung, and all six bled at once, each for its own time: 301 ticks for the rabbit and the chicken, 701 for the pig and the sheep, 901 for the cow and 1201 for the bear. The sheep was shorn meanwhile.
  - **Cut in turn**, one cut of each animal at a time, once hanging and once laid down without a gap: 58 cuts, each within its loot table, and the others untouched each time. A bear broken by its end left its neighbours standing, and a rabbit broken beside it left the bear whole.
  - **Restart:** every stage of all six in both poses and four facings (74), and a chest with 27 stacks of them, were the same. Six that had bled for 46 ticks went on to the end after it.
  - **Worlds of older jars:** one saved by the jar before extra blocks (cow, pig, sheep), then by the one before the polar bear (rabbit, chicken), then opened with this one: the same data and shapes each time, and the carcasses could be cut and lost their hooks as usual.
  - **Frame time**, on a Mac (M3, 16 GB, on mains power) at 3200x1800 with vsync off, render distance 6: the time to draw a frame, not frames per second, because the window was hidden. Median of 10 s with 50 things in view, half of the carcasses hanging, in five rounds (`bleeding`: three, with empty scenes of its own). The differences are within a round, as the median of the rounds, with the least and the most:

    | Scene | Median, ms | More than empty, ms |
    | --- | --- | --- |
    | Empty platform | 7.6, 7.2, 7.0, 7.8, 8.2 | |
    | 50 mixed carcasses, at every stage | 9.2, 9.3, 8.8, 8.6, 9.7 | 1.6 (0.8 to 2.1) |
    | The same, the 25 hanging ones bleeding | 8.7, 8.9, 10.6 | 1.6 (1.3 to 2.4) |
    | 50 cows at cut 2, as in the go/no-go | 9.5, 10.3, 9.0, 9.6, 9.3 | 1.9 (1.2 to 3.1) |
    | 50 polar bears at cut 2, the most there is to draw | 10.0, 10.7, 10.0, 11.1, 9.8 | 3.0 (1.6 to 3.5) |
    | 50 living cows | 10.6, 10.0, 10.1, 9.9, 9.7 | 2.8 (1.6 to 3.1) |
    | 50 living animals, mixed as the carcasses | 11.0, 9.7, 10.6, 9.4, 10.5 | 2.5 (1.6 to 3.6) |

    So 50 mixed ones are within the [measure](../todo/general-in-house-butchering.md#notes) of 2 ms, and cost less than 50 living animals. The empty scene varied by 16% between rounds, so a few tenths mean nothing. Only the differences can be compared with the go/no-go's, where the empty scene took 4.3 ms.
  - **A first run of it doesn't count:** 50 bears came out 0.6 ms cheaper than nothing (50 mixed ones 1.5 ms dearer). Probably the graphics chip lowered its clock in light scenes, but the clock wasn't measured. Two things differ from the run above: the first four of its five rounds were on battery, and the chip got no extra work. For the run above the probe gave it 8 ms of other work before each frame, outside the measured time.
  - **Server:** a tick took 1.1 ms with 50 carcasses, 1.2 without, and 1.5 to 1.7 with 50 living animals.
  - **The [Butchering page](guides.md)** unlocks at ours too.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 26 s, 6 species, 6 layouts and the effects loaded (2 files), 56 ERROR lines, none from `carcasses`. One earlier launch with the probe failed while loading, in ClientSort (`ConcurrentModificationException` in its key bindings); the next one worked.
  - Not tested: a second player, mobs walking around, shaders, a real mouse, how it sounds, and frames per second in a window that is shown. The user hasn't looked at all of them in the game yet.
- 2026-12-31: Polar bears leave our carcass; `Polar Bear` in `config/Butchery.toml` is off. It is the first species with extra blocks ([Larger than a block](#larger-than-a-block)) and the first body wider than 13 pixels, so the style guide's rules for [large bodies](../../mod-src/carcasses/STYLE.md#large-bodies) are now tested. The mod got data (a species file, a layout, five loot tables, a tag, a name), and `CarcassItemRenderer` draws an animal that is too long for a slot smaller there. `preview_layout.py` refuses `ends` on other faces than `top` and `bottom`, as the game does. The user approved the look from the previewer's pictures and from pictures of a draft in the game. Tested in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off:
  - **Drops:** about 240 bears left one carcass each: killed by hand, with `/kill`, a fall, fire, a cactus, drowning, lightning, cold, magic, wither, an arrow, TNT, Looting III, a Farmer's Delight knife and a cleaver, and while angry. Never fish or Butchery's carcass, and on fire never cooked fish. Nothing from 20 cubs and with `doMobLoot` off; a cub beside its killed mother lived. Cod and salmon on the ground stayed. Goats still leave Butchery's.
  - **Water, ice and tight places:** in deep, shallow and running water, on ice and powder snow, over a hole in the ice, in a shaft and a corridor one block wide, under a ceiling one block high, in cobwebs, in fences and inside solid stone: one carcass each time, and still there after 5 seconds. Two killed at once left two. In lava the item burns, as a cow's does and any other item.
  - **Clicks, both poses:** each tool in every state: only a cleaver starts the bleeding, nothing cuts before it ends, and five clicks take it apart. Hung and bled, it wasn't drained after 1100 ticks and was after 1200. All five cuts also worked on each end of a lying one in four facings, with the loot in front of that end, and on the lower block of a hanging one from the floor.
  - **From alive to the last cut**, once in each pose: the drips and the sprays came from the points in the species file.
  - **Loot:** 200 cut up without Looting, 100 a pose: 4 to 9 meat, 6.4 on average, 1 to 3 skins, 9 fat and 1 fish, three quarters of it cod. 100 with Looting III: 6 to 16 meat, 11.2 on average, and 1 to 6 skins. The rest as in the [table](#pack-data). Raw bear meat cooked in a furnace, a smoker and on a campfire.
  - **Stacks and tooltips:** two killed and one broken made a stack of 3; `Bled out` and `Partly butchered` show.
  - **Room:** stone and cobweb at 1 to 4 blocks under a hook and a rope: refused at 1, 2 and 3, with `Needs three free blocks below to hang`. Glass at each place where an extra block goes, in both poses: nothing placed or used, and lying the message is `Needs more free space to lie here`. Laid down in shallow water it is whole, without water in its blocks.
  - **Blocks as one:** laid and hung in four facings, broken at each block in survival (one item with its state) and creative (none), and taken by commands, TNT, a creeper, pistons, `/clone`, structures and a lost hook: no carcass lost or doubled, and no extra block left over. Walking into it stops at the end of the box. Outline, cracks and bits cover all of it.
  - **Moving:** hung, broken, laid down, lifted by each block and put down with Carry On, with its head off all the while. From the floor a hanging one is out of Carry On's reach ([Gotchas](#gotchas)). After a restart all states and extra blocks were the same, also across chunk borders, and one saved while it bled (`Bleed` 208 in the world's file) went on to the end. With only one side of a chunk border loaded nothing was lost either.
  - **Looks:** every stage in both poses, from the front, behind and the side or head end, on `butchery:hook` and `butchery:rope`, and the outline, are the same as in the approved pictures; only edges moved by less than a pixel, with the camera, and specks and the player's potion swirls in the air differ. Every vertex is that of the approved draft. No gaps, and no flickering seen in the still pictures. In the previewer, `--check --floor` and `wounds --check` find nothing.
  - **Only the bear's slot changed:** with the jar before and after, every vertex of all six species was compared in every way an item is shown (slot, both hands, dropped, item frame, head), in five states: the same but for rounding, except the bear in a slot, which now shows whole. In the world, in 188 states, all are the same, and so are the pictures of slots, item frames and the placed ones. Held in first person was only seen without the pack, as the hidden client shows no held item in it.
  - **Without the pack:** a game folder with only this mod and the probe: an axe bled and cut it on a chain, shears took the skin. 60 cut up without Looting gave 4 to 9 beef, 6.4 on average, 1 to 3 leather, bones and fish; 30 with Looting III 7 to 16 beef. Kills, cubs, clicks, stacks, tooltips, room and extra blocks as in the pack. No ERROR lines from `carcasses`.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 29 s, 6 species, 6 layouts and the effects loaded (2 files), 56 ERROR lines, none from `carcasses`. The WARN and ERROR lines are those of the jar before. One WARN names ours, as before: `Object did not get ID it asked for. Name: carcasses:carcass_extra`. Forge writes it when it first loads a world saved before that block existed.
  - Not tested: a dedicated server and a second player, mobs walking around a bear, shaders, frame time (measured with all the animals later; a bear has up to 784 quads, a cow 605).
- 2026-12-31: Chickens leave our carcass; `Chicken Carcass` in `config/Butchery.toml` is off. The mod got data (a species file, a layout, four loot tables, a tag, a name) and the meat palette `pale`; its Java code is unchanged. It is the first bird, so the style guide's rules for [birds](../../mod-src/carcasses/STYLE.md#birds) are now tested, and `preview_layout.py` takes the wings off with the front. The user approved the look from the previewer's pictures and from pictures of a draft in the game. Tested in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off:
  - **Drops:** over 150 chickens, killed by hand, with `/kill`, a cactus, fire, drowning, lightning, cold, magic, wither, an arrow, a fox, Looting III, a Farmer's Delight knife and a cleaver, left one carcass each. Never chicken, feathers or Butchery's carcass, on fire never cooked chicken, and nothing from 15 chicks and with `doMobLoot` off. Fat from Hardcore Torches in about a quarter. A fall doesn't hurt chickens, in vanilla either. Chicken, feathers and eggs on the ground stayed. Goats still leave Butchery's.
  - **Chicken jockeys:** with the chicken killed, one carcass, and the zombie lived; with the zombie killed, none of ours, and the chicken lived.
  - **Clicks, both poses:** each tool in every state: only a cleaver starts the bleeding, nothing cuts before it ends, and four clicks take head, feathers, front and rear. Hung and bled, it wasn't drained after 200 ticks and was after 300.
  - **From alive to the last cut**, once in each pose: the drips and the sprays came from the points in the species file.
  - **Loot:** 200 cut up without Looting, 100 a pose: 1 to 2 chicken, 1.4 on average, and 4 feathers. 100 with Looting III: 2 to 8 chicken, 4.4 on average, and 4 to 7 feathers, 5.5 on average. The rest as in the [table](#pack-data), always 1 wishbone, 2 feet and 3 fat.
  - **Stacks and tooltips:** two killed and one broken made a stack of 3; `Bled out` and `Partly butchered` show.
  - **Room under the hook:** stone and cobweb at 1 to 4 blocks, on a hook and a rope: refused only in its own block, with the right message.
  - **Never an extra block:** in four facings and both poses with stone on every side.
  - **Moving:** hung, broken, laid down, lifted and put down with Carry On, with its head off all the while. After a restart all states were the same, and one saved while it bled (`Bleed` 208 in the world's file) went on to the end.
  - **Looks:** every stage in both poses, from the front and behind, is the same as in the approved pictures, and the pictures on `butchery:hook`, `butchery:rope` and a chain match those of the approved draft pixel for pixel, but for specks in the air. No gaps, and no flickering seen in the still pictures. In the previewer, `--check --floor` finds nothing with vanilla's texture and Fresh Animations', and `wounds --check` nothing either.
  - **Cow, pig, sheep and rabbit as before:** `gore.png` is now 192 pixels high, not 128, so all their meat has new texture coordinates. In 128 states every vertex, colour and texture is the same and each coordinate points at the same pixel, whose colour hasn't changed. 144 pictures from the game, with the old and the new jar, show the same animals.
  - **Without the pack:** a game folder with only this mod and the probe: an axe bled and cut it on a chain, shears plucked it. 60 cut up without Looting gave 1 to 2 chicken, 1.5 on average, 1 to 2 feathers and 2 bones; 30 with Looting III 2 to 8 chicken and 1 to 5 feathers. Kills, chicks, jockeys, eggs, clicks, stacks, tooltips and room as in the pack. No ERROR lines at all.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 25 s, 5 species, 5 layouts and the effects loaded (2 files), 56 ERROR lines, none from `carcasses`. The WARN and ERROR lines are those of the jar before. One WARN names ours: `Object did not get ID it asked for. Name: carcasses:carcass_extra`. It isn't new: Forge writes it when it first loads a world saved before that block existed, and gives the block a free number. After the world was saved it was gone.
  - Not tested: a dedicated server and a second player, shaders, frame time (measured with all the animals later).
- 2026-12-31: Rabbits leave our carcass, in their own coat; `Rabbit` in `config/Butchery.toml` is off. Only data was added to the mod: a species file, a layout, four loot tables, a tag and names. It is the first body narrower than 6 pixels, so the style guide's rules for [small bodies](../../mod-src/carcasses/STYLE.md#small-bodies) are now tested, and `fit_layout.py wounds` also finds the belly where hide and meat are separate elements. The user approved the look from the previewer's pictures. Tested in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off:
  - **Drops:** 3 rabbits of each coat, the killer bunny's included, left 3 carcasses with that coat's name; three named `Toast` had their real coat. Another 105, by hand, `/kill`, a fall, fire, Looting III, a Farmer's Delight knife and a cleaver, left one carcass each. Never rabbit, hide, a foot or Butchery's carcass, and nothing from 17 young ones and with `doMobLoot` off. Rabbit, hide and feet on the ground stayed. Goats still leave Butchery's.
  - **Clicks, both poses:** only a cleaver starts the bleeding, nothing cuts before it ends, and four clicks take head, skin, front and rear. Cleaver, skinning knife, shears and a stick did nothing where it wasn't their turn. Hung and bled, it wasn't drained after 200 ticks and was after 300.
  - **From alive to the last cut**, once in each pose: the drips and the sprays came from the points in the species file.
  - **Loot:** 200 cut up without Looting, 100 a pose: 1 to 2 rabbit, 1.4 on average. 100 with Looting III: 1 to 8 rabbit, 4.6 on average, and 1 to 4 hide, 2.6 on average. The rest as in the [table](#pack-data), always 2 feet and 3 fat.
  - **Stacks and tooltips:** two black ones killed and one broken made a stack of 3, a killed brown one and one placed without `Looks` a stack of 2, a killer bunny and a white one stayed apart. All seven names show, with `Bled out` and `Partly butchered` below.
  - **Room under the hook:** stone and cobweb at 1 to 4 blocks, on a hook and a rope: refused only in its own block, with the right message.
  - **Never an extra block:** in four facings and both poses with stone on every side, and laid by hand between stones.
  - **Moving a killer bunny:** hung, broken, laid down, lifted and put down with Carry On: still its coat on both sides. After a restart all states were the same, and one saved while it bled went on to the end.
  - **Looks:** every stage in both poses from the front and behind, from the same angles as the approved pictures: the same. All seven coats beside living ones, the killer bunny's eyes shut. No gaps, and no flickering seen in the still pictures. On `butchery:hook` the metal shows in front of the thighs and behind the feet ([Gotchas](#gotchas)). In the previewer, `--check --floor` finds nothing with any of the seven textures, and `wounds --check` nothing either.
  - **Cow, pig and sheep as before:** every vertex, colour and texture, in 100 states, is the same with the old and the new jar. Neither the mod's code nor their data changed.
  - **Without the pack:** a game folder with only this mod and the probe: an axe bled and cut it on a chain, shears took the skin. 260 cut up without Looting gave 1 to 2 rabbit, 1.5 on average, 1 hide, 2 bones and 19 feet; 130 with Looting III gave 22 feet. Coats, young ones, clicks, stacks, tooltips and room as in the pack. No ERROR lines at all.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 26 s, 4 species, 4 layouts and the effects loaded (2 files), 56 ERROR lines, none from `carcasses`. One WARN, `carcasses:carcass_extra` got ID 3273 instead of 1379: expected once on a world last saved before that block existed.
  - Not tested: a dedicated server and a second player, other rabbit textures (no pack in the instance has one), shaders, frame time (measured with all the animals later).
- 2026-12-31: A `hitbox` can be larger than a block and longer than it is wide; invisible extra blocks fill the rest and count as one with the carcass ([Larger than a block](#larger-than-a-block)). No species needs it yet, so nothing changes for players until the polar bear. Tested in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off. Six test species, from 1 to 27 blocks, came from a temporary datapack that is in no repo; one had the size meant for the polar bear, 16 x 16 x 40 lying and 16 x 32 hanging. A script worked out the extra blocks by itself and compared them on both sides, and counted all carcasses before and after each case: standing, on the ground, held and carried:
  - **Placing:** 22 laid and 18 hung by hand, in all four facings (two for the largest), then taken by their own block or by losing the hook: 3 carcasses before, 3 after, no extra block left.
  - **Breaking:** at each of 55 extra blocks in survival: one item with its state. At 25 of them in creative: none.
  - **Every other way out:** stone, air and `/fill` over an extra block, all of it filled with and without `destroy`, its own block overwritten or destroyed, 25 explosions of TNT, two side by side blown up by a creeper, `/clone` with and without `move`, half of one cloned, structures turned and mirrored, one turned on the spot, a lone extra block. Each gave what the tables above say. Water, lava and pistons change nothing.
  - **Too little room:** glass at each place, laid (14) and hung (12): nothing placed or used, and the right message; the lying ones placed by command dropped themselves. Grass, snow and water are replaced; a torch and a slab aren't. Mobs in the way, two side by side, and another mod that forbids the placing: everything as before.
  - **Clicks:** the crosshair on both ends of the bear in four facings, and on its lower block when hung: bleeding, cuts, and loot in front of the clicked end. A click on each of 36 extra blocks of the others cut too. Pick block copies the state. A player who walks into it stops at the end of the box.
  - **Carry On:** lifted by each of 23 blocks and put down with room; with glass in the way the player went on carrying it, saw the message, and could put it down once the glass was gone. Put down as at a death: whole with room, one item with its state without.
  - **Changed files:** smaller, larger, broken, gone and back, by `/reload`, with carcasses standing there: the extra blocks followed and no carcass was lost. One beside glass stayed without that block. Wrong numbers gave three warnings and three errors, all naming the species.
  - **Loading:** six across chunk borders were the same after a restart. With only one side of a border loaded, far from the spawn: an extra block whose carcass went disappears later, and one that went is put back, or left out if stone stands there. This found the one fault, now fixed: such a carcass broke, and dropped its item, when its chunk had been loaded for a moment before.
  - **Seen as one:** outline around the whole box in four facings and hanging, cracks on the carcass while its end is mined and gone after, bits over all of it.
  - **Cow, pig and sheep as before:** 24 placed and saved with the old jar have the same data and shapes with the new one, and could be cut, broken, carried and dropped from the hook. By hand, hung, broken, blown up and moved with Carry On in four facings, from alive to the last cut in both poses, and the room under the hook: the probe's log is the same with both jars, apart from chance (loot, drips) and timing. So is every vertex, colour and texture, in 100 states. They never get an extra block. With 204 hanging cows a server tick took 1.9 ms, and 2.4 with the old jar (2.1 and 2.3 without cows).
  - **Without the pack:** a game folder with only this mod and the probe, so also without Carry On: the bear and two others laid, broken, hung on a chain and dropped. No ERROR lines from `carcasses`.
  - **On a dedicated server**, without players, started from the mod's folder: it loaded, a bear got its extra blocks, and broke into one item when one was taken away.
  - The mod builds from a clean clone; Gradle fetches Carry On from Modrinth.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 25 s, 3 species, 3 layouts and the effects loaded (2 files), 56 ERROR lines, none from `carcasses`.
  - Not tested: a second player, mobs walking around a large carcass, shaders.
- 2026-12-31: Sheep leave our carcass, with their wool as a part of its own: shears take it off for wool in its colour, before or after bleeding, and one that was sheared alive has none. The tooltip can name a missing part ([Block, item and saved data](#block-item-and-saved-data)), and says `Shorn`. A cut whose loot comes to zero no longer drops an empty item for a tick. The user approved the look from the previewer's pictures, with a smooth back. Tested in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off:
  - **Drops:** 2 sheep of each of the 16 colours left 2 carcasses with that colour's name, and no wool or mutton; 9 sheared alive had `Removed` `wool` and no `Looks`; two named `jeb_` had their real colour. Another 100, by hand, `/kill`, a fall, fire, Looting III, a Farmer's Delight knife and a cleaver, left one carcass each and none of Butchery's. Nothing from 15 lambs and with `doMobLoot` off. Fat from Hardcore Torches still drops. Mutton and wool on the ground stayed. Goats still leave Butchery's.
  - **Shearing, both poses:** shears took the wool, and nothing else, off a fresh, a drained and, hanging, a bleeding one, before and after the head. The skin came off only without wool and head. One shorn while it bled was drained on time, after 700 ticks. They did nothing to one sheared alive. Shearing sent only `entity.sheep.shear`: no blood, no block event.
  - **From alive to the last cut**, once in each pose: the drips and the sprays came from the points in the species file.
  - **Loot:** 200 cut up without Looting, 100 a pose: 2 to 5 mutton, 3.5 on average, and 1 to 3 wool, 2.1 on average. 100 with Looting III: 4 to 12 mutton, 8.0 on average, and the same wool. 10 of each colour gave only that colour's wool. After the change for loot that comes to zero, 80 more without Looting and 40 with it: the same, and no empty items. The other items as in the table above.
  - **Stacks:** two reds killed and one broken made a stack of 3, beside 2 whites. A shorn red, a shorn white and a black one sheared alive: one stack of 3.
  - **Tooltip:** `Red wool`; `Shorn`, also when sheared alive; `Bled out` and `Shorn`; and with the head gone too `Bled out` and `Partly butchered`. With names for two parts it shows both, and with one nameless part gone only `Partly butchered`. The cow's and the pig's are as before.
  - **Moving a red one:** hung, broken, laid down, lifted and put down with Carry On: still red on both sides. After a restart all states were the same, and a shorn one went on bleeding to the end.
  - **Room under the hook:** stone and cobweb at 1 to 4 blocks, on a hook and a rope: it hung only with two free blocks.
  - **Looks:** every state in both poses from the front, the head and behind, with Fresh Animations' texture, beside the cow and, for the 16 colours, beside living sheep: no gaps, no loose plates on the back, no flickering seen in the still pictures. In the previewer, `--check --floor` finds nothing with vanilla's and Fresh Animations' texture, and `wounds --check` nothing either.
  - **Cow and pig as before:** every vertex, colour and texture, in 64 states, is the same with the old and the new jar, and no tool does anything else to them.
  - **Without the pack:** a game folder with only this mod and the probe, so with vanilla's textures: an axe bled and cut it on a chain, shears took wool and then the skin. 60 cut up without Looting gave 2 to 5 mutton, leather, bones and red wool, nothing else, and 5 of each colour only that wool. Colours, lambs, shearing, tooltips and room as in the pack. No ERROR lines from `carcasses`.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 25 s, 3 species, 3 layouts and the effects loaded (2 files), 56 ERROR lines, none from `carcasses`.
  - Not tested: a dedicated server and a second player, how shearing sounds, other sheep textures in the game, shaders, frame time (measured with all the animals later).
- 2026-12-31: A species sets how many free blocks it needs under a hook, 1 to 3 (`hanging_room`, [Hanging](#hanging)). The cow and the pig need two, as before, so nothing changes for players until an animal needs another number. Tested in hidden clients with a temporary probe mod, since removed, that pressed the use key (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off. The other numbers came from test species in a temporary datapack that is in no repo:
  - **Each number, in both directions:** a block of stone at 1, 2, 3 and 4 blocks under the hook, and none. A species that needs 1, 2 or 3 blocks, and one without the key (2), hung only with the stone further down than that. Otherwise no block was placed, no item was used, and the message named the right number. For 3 also with cobwebs.
  - **Cow and pig as before:** the same distances, a cobweb and cave air in the second block, a pig in the carcass's own block (nothing happens) and one below it (it hangs), Butchery's rope, and a species without a file. The probe's log is the same with the old and the new jar.
  - **Only when hanging:** one that needs 3 stayed when its lower blocks were filled, and one that needs 1 when a reload made it 3; the next one was then refused. With the hook gone it dropped as one item.
  - **Mistakes:** 0, 4 and 2.5 gave one warning each and worked as 1, 3 and 2. The key on a species that can't hang gave a warning. The text `"2"` skipped that species with one line. A `stack_size` of 3 still warns and becomes 8.
  - **Species files read again from the text that a server sends**, on one machine: the same for 1 and 3.
  - **Without the pack:** a game folder with only this mod and the probe, on a chain: cow, pig, 1 and 3 did the same. No ERROR lines.
  - **`preview_layout.py --check`** takes the room from the species file or `--room`. The sheets of the cow and the pig are the same files as before, and so is what it finds: the cow's four known overlaps, nothing in the pig. With `--room 1` both fail. A scaled draft of the polar bear, 20.3 below its block, fails with 2 and fits with 3.
  - **`fit_layout.py scale`** lengthens a neck that would end short of the shoulder, and warns of a hanging head that is turned too far for its neck. The cow and the pig at their own size and the style guide's sheep come out the same as before. A body 9 wide with a head 2 off it has no hole at the shoulder any more.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 25 s, 2 species, 2 layouts and the effects loaded, 56 ERROR lines, none from `carcasses`.
  - Not tested: a dedicated server and a second player; how an animal that needs 1 or 3 blocks looks when it hangs, as none is drawn yet.
- 2026-12-31: The pig has a short, thick neck; before, it was long and thin. Lying, its head no longer sticks out as far; hanging, its snout points down. The [style guide](../../mod-src/carcasses/STYLE.md#the-neck) has rules for necks, and `fit_layout.py scale` follows them (new option `--head-gap`). No code changed, and the cow is as before:
  - **In the previewer**, with vanilla's and Fresh Animations' texture: `--check --floor` finds nothing in the pig, at all stages in both poses. Each part gone alone, with and without the skin, looked at. `wounds --check` finds nothing for the pig and the cow. Lying, the pig ends at x 16.6 (was 18.4); its trunk and `hitbox` didn't move.
  - **`fit_layout.py scale`:** the cow and the pig scaled to their own size come out the same, to one decimal. A sheep from the style guide's command gets a neck of 6.6 x 4.7, with the head 1 out.
  - **In hidden clients** with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off. Every vertex, colour and texture of the cow, in 32 states, is the same as with the old jar; the pig's differ. One pig went from alive to the last cut, hanging: the drips and the spray of the head came from the new wound points. All six stages in both poses from three sides, and beside the cow, with Fresh Animations' texture: no gaps behind the head, no corner of it in the shoulder, no flickering seen in the still pictures.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 25 s, 2 species, 2 layouts and the effects loaded, 56 ERROR lines, none from `carcasses`.
  - Not tested: other pig textures in the game, shaders.
- 2026-12-31: A cut can be allowed before bleeding (`before_bleeding`, [Cutting](#cutting)) and can have its own sounds and blood (`effects`, `cut_break`, [Effects](#effects)). No species uses them yet, so nothing changes for players. Tested in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off. A test sheep that bleeds in 10 s, from a temporary datapack and resource pack that are in no repo, stood in for `minecraft:sheep`:
  - **Cow and pig as before:** cleaver, skinning knife, shears, Farmer's Delight knife and stick did nothing to a fresh one lying. Hanging, only cleaver and Farmer's Delight knife did anything: they started the bleeding, and then none of the five cut. Drained, head and skin came off in that order in both poses, with the same sounds, sprays and block event as with the old jar. One cow and one pig went from alive to the last cut in each pose, with the loot in the table above. Every vertex, colour and texture of both, in 64 states, is the same with the old and the new jar.
  - **Every state of the table under [Cutting](#cutting), both poses:** shears took the wool off a fresh, a bleeding and a drained sheep; the skin came off only after wool and head. Shorn while it bled (`Bleed` 118), it was drained on time. A cleaver on a fresh hanging one bled it, also when the cleaver could shear; the next click cut. On a drained one that cleaver took wool and head in two clicks. A Farmer's Delight knife bled it and never sheared. Without `bleeding` in the file everything worked at once.
  - **The last part cut early:** the block was gone and the loot there, lying and hanging, also while it bled.
  - **Sounds and blood:** shearing sent only `entity.sheep.shear` and bits of white wool, no blood and no block event. The same cut without `effects` had all of the usual ones.
  - **Moving:** shorn and broken while it bled, the item had `Removed` `wool` and no `Bleed`. A red and a white one shorn fresh and one sheared alive made one stack of 3; the tooltip is `Partly butchered`. After a restart, `Removed` was the same, and `Bleed` went on to the end.
  - **Drawing:** fresh, shorn, shorn and bleeding, shorn and drained looked at in both poses: a wound on the last two only.
  - **Mistakes:** `"yes"` and `1` for `before_bleeding`, and an effects ID with a capital letter, each skipped that species with one line; `"no"` for `cut_break` skipped that effects file. A missing effects file and a key that can do nothing each gave one warning a load, and the cuts worked.
  - The size of an animal's mesh no longer depends on the cow's species file. With the old jar the test rabbit's changed when the cow got a look named `coat`; with the new one it doesn't.
  - **Without the pack:** a game folder with only this mod and the probe: an axe bled the cow and cut nothing before it had bled out; the sheep was shorn before bleeding in both poses and cut up to the end. No ERROR lines.
  - In the previewer, the default sheet and `--check --floor` of the cow and the pig are the same as before, and `wounds --check` finds nothing for either. `--check` finds the cow's four known overlaps and nothing in the pig.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 26 s, 2 species, 2 layouts and the effects loaded, 56 ERROR lines, none from `carcasses`.
  - Not tested: a dedicated server and a second player, how shearing sounds, Carry On with a half-bled carcass.
- 2026-12-31: Species files can name the looks of an animal ([Looks](#looks)): read when it dies, saved in `Looks`, and used by layouts (texture, tint, `when`) and loot (`carcasses:look`). No species uses them yet, so nothing changes for players. Tested in hidden clients with a temporary probe mod, since removed (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world), with sanity and mob spawns off. Two test species stood in for `minecraft:sheep` and `minecraft:rabbit`, from a temporary datapack and resource pack that are in no repo:
  - **Cow and pig as before:** every vertex, colour and texture that their meshes give, in 64 states (fresh, bleeding, drained, each stage and each part gone alone, both poses), is the same with the old and the new jar. So are the creative tab and the data of all stages. Carcasses and a chest of carcass items saved with the old jar loaded the same. A given, a killed and a broken cow made one stack of 3 without a tag. 60 of each cut up, 30 a pose, 10 of those with Looting III: the items and ranges of the table above.
  - **When it dies:** one sheep of each of the 16 colours and one rabbit of each of the 7 types (99 is the killer bunny) left a carcass with the right name. A sheep named `jeb_` and a rabbit named `Toast` kept their real ones. Two red sheep sheared alive had `Removed` `wool` and no `Looks`. 2 lambs and 2 young rabbits left nothing. A type without a name, and a typo in `nbt`, gave the default and one warning for two kills. Paths were read from other animals: `VillagerData.profession` (text), and `id`, `Tame` and a fraction (`FallDistance`) as three looks of one species for a horse and a donkey.
  - **Stacks:** 3 reds in one stack (two killed, one broken), beside a stack of 2 whites (one killed, one placed without `Looks`). A shorn red, a shorn white and a red sheared alive: one stack of 3.
  - **Moving a red one:** hung, broken, laid down, lifted and put down with Carry On, copied with pick block: still red on both sides. Four with `Looks`, an unknown name or none were the same after a restart.
  - **Lost names:** `teal`, and a colour taken out of the species file, were drawn as the default and kept in the data; the colour was back once the file named it again. A name that only the layout lacks gave one warning. Without the species file it was still drawn in its colour.
  - **Drawing:** 16 colours and 7 coats looked at in both poses beside the living animals: the same colours. The 16 tints equal what the game works out for wool. Order hide, wool, meat, and only the wool is tinted. A 128 x 64 texture of the wool and of a rabbit fitted. The items were looked at in the inventory.
  - **Loot:** 48 sheep each of red, black and without `Looks`: 1 to 3 wool of that colour (white without), never another. 48 rabbits each of `evil`, `brown` and without: a rabbit's foot from `evil` only. Vanilla's `location_check` on `Looks` worked beside it. The table rolled without a carcass gave nothing and no error.
  - **Mistakes:** nine species files and eight layouts with one each were skipped, each with one line that says what is wrong; the others loaded.
  - **Species files read again from the text that a server sends**, on one machine: kills, data and drawing were the same.
  - **Frame time**, a first look: median of 5 s in three rounds, window hidden, vsync off, 50 fresh ones lying in view. Empty 7.7, 8.0 and 7.4 ms. More than empty: pigs 1.8, 1.8 and 2.0 ms, test sheep in 16 colours 2.4, 2.0 and 2.0, test rabbits in 7 coats 2.0, 2.4 and 1.7.
  - **Without the pack:** a game folder with only this mod and the probe: the same kills, and loot of both species in both poses. One click at the very start of the first loot run did nothing, which put the cuts of the first two sheep out of step; the 36 red sheep of a second run had no such problem. No ERROR lines.
  - In the previewer, cow and pig are pixel for pixel the same as before at all stages, and `wounds --check` finds nothing for either. `--check` finds the cow's four known overlaps and nothing in the pig.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 26 s, 2 species, 2 layouts and the effects loaded, 56 ERROR lines, none from `carcasses`.
  - Not tested: a dedicated server and a second player, so the species files over a real connection; shaders.
- 2026-12-30: Pigs leave our carcass; `Pig Carcass` in `config/Butchery.toml` is off. Only data was added: a species file, five loot tables here and in the datapack, a tag and a name for the layout that was already there. Tested in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second), in the pack on `Carcass Test` (a copy of a world):
  - **Drops:** 103 adult pigs, one at a time: 20 killed by the player, 20 with a Farmer's Delight knife, 10 with that knife while on fire, 10 each with Looting III, with a cleaver, on fire, by `/kill` and by falling, and 3 with a saddle. 1 carcass each, no pork, cooked pork or Butchery carcass. The saddles dropped, and the knife gave ham from 6 of 20 and smoked ham from 4 of 10. 10 piglets, and 5 pigs with `doMobLoot` off: nothing. 5 cows left our carcass, 5 calves nothing, 5 sheep Butchery's. 5 pork and 5 cooked pork on the ground stayed.
  - **From a living pig to the last cut**, in survival, in both poses: a cleaver did nothing to a lying one; hung, it had `Bleed` 660 shortly before the end and was drained after 700 ticks; then head, skin, cuts 1 to 3, one a click, and the block was gone. The drips and sprays came from the wound points of the species file.
  - **Loot:** 100 pigs cut up in each pose, and 50 with Looting III. Pork 3 to 6 a pig, 4.36 on average lying and 4.48 hanging; with Looting III 9.10 and 8.66. Everything else as in the table above, every time.
  - **Restart:** all six stages in both poses had the same data afterwards, and `Bleed` went on.
  - **Looks:** each stage in both poses from three sides, and beside the cow, with Fresh Animations' texture. The hide fits, `pink` is clearly paler than the cow's red, texels and ribs are as large as the cow's, and there were no dark bands, gaps or flickering faces. A small light dash shows beside the lower eye. 216 quads lying, 228 hanging. The outline is 16 x 10 and 10 x 16 on both sides.
  - **Without the pack:** a game folder with only this mod and the probe. 24 adult pigs left 24 carcasses, 4 piglets nothing. A chain, an axe and shears did the whole job. 30 pigs in each pose gave 3 to 6 pork (4.60 and 4.53 on average), leather and bones only. No ERROR lines.
  - An earlier run of the hanging test doesn't count: the player's sanity had run out from the killing, and a mob of the Sanity mod stood in the way of the clicks.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 38 s, 2 species, 2 layouts and the effects loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
  - Not tested: other pig textures in the game, a dedicated server, shaders, a real mouse, how it sounds.
- 2026-12-30: `fit_layout.py wounds` now also works out the hanging wounds of a species file that has only a `lying` list, which the game uses for both poses. Tested on a copy of the cow's file: 11 wounds instead of 6, and written into an emptied copy they pass `--check`. The cow's own file is unchanged and still passes. No build and no headless run: `tools/` isn't in the jar.
- 2026-12-30: Added `mod-src/carcasses/tools/fit_layout.py`. `scale` makes a first layout for an animal of another size from the cow's or the pig's, and `wounds` works out the wound points from the pose. How to use them is in the [style guide](../../mod-src/carcasses/STYLE.md#working-method). Nothing changes for players. Measured:
  - The cow and the pig scaled to their own size come out the same, to two decimals.
  - The cow's 11 wounds, set by hand, are 0.10 to 0.74 pixels from the computed ones.
  - The cow scaled to the pig's size, with the pig's legs, against the approved pig: joints within 0.36 pixels, body boxes within 0.16 (the belly's sag 0.6), ribs within 0.46, wounds 0.08 to 0.69. With the cow's legs, the upper ones are turned by 53 and 54 degrees; the pig has 50.
  - `--write` on a copy of the cow's species file changed only the wounds, and `--check` then passed. An existing file, a missing unwrap, an unknown palette and the chicken's size are each refused with one line.
  - A scaled layout still needs hand work: the head, and a few faces in one plane that `preview_layout.py --check` lists (four pairs in the scaled pig).
  - No build and no headless run: no layout, species file or jar changed, and `tools/` isn't in the jar.
  - Not tested: in the game. The points use the same maths as `CarcassBlock.toWorld`.
- 2026-12-30: Added the style guide `mod-src/carcasses/STYLE.md`, a required `palette` key in layout files with the palettes `red` and `pink`, and `--check` in `preview_layout.py`. Added the pig's layout, drawn by a separate agent from the guide alone as its trial, and approved by the user from the previewer's pictures. Nothing changes for players: the cow is `red`, and no animal leaves a pig carcass yet.
  - In the previewer the cow is pixel for pixel the same as before, at all six stages in five views, with vanilla's and Fresh Animations' texture. The `red` tiles are identical to the old `gore.png`.
  - Headless run on a jar without the pig (`--world "Carcass Test"`), with three temporary layouts in `resourcepacks/winterheart_assets/`, since removed: joined in 27 s. The one without a palette and the one with an unknown name were each skipped with one clear error; a pink cow loaded. 58 ERROR lines: those two and the usual 56.
  - Headless run on the committed jar, without temporary layouts, passed: joined in 27 s, 2 layouts and 1 species loaded, 56 ERROR lines, none from `carcasses`.
  - `--check` finds nothing in the pig. In the cow it finds the four overlaps that the guide lists among its faults.
  - Not tested: how the pig and `pink` look in the game. Only the previewer has shown them.
- 2026-12-30: Moved the source to its own public repo, <https://github.com/soldierdonkey/carcasses>, with the history of `mod-src/carcasses/` (9 commits), and mounted it at the same path as a submodule. No change to the mod or its jar. A clone of the split history, outside this pack, built a jar with the same contents as `mods/carcasses-1.0.0.jar`. No load test, as nothing the game loads changed.
- 2026-12-30: Tested the prototype for the [go/no-go](../todo/general-in-house-butchering.md#gono-go-session). No change to the mod. Everything ran on the committed jar, in hidden clients with a temporary probe mod, since removed, that pressed the keys (server at 20 ticks a second). In the pack, on `Carcass Test` (a copy of a world):
  - **From a living cow to the last cut**, in survival: two cows with AI killed with an iron sword, 1 carcass each, picked up. One was hung, bled (`Bleed` 4, 390, 861, then drained) and cut up; the block was gone. The other was laid down, where a cleaver did nothing, then mined, hung, bled for 45 s, mined (the item stayed drained), laid down and cut up. Both: head, skin, cuts 1 to 3; 6 beef, 1 head, 1 and 2 skins. Wear a cow: cleaver 4, knife 1.
  - **Drops:** 90 adult cows, one at a time: 30 killed by the player, and 10 each with Looting III, on fire, with a Farmer's Delight knife, with a cleaver, by `/kill` and by falling. 1 carcass each, no beef, cooked beef, leather or Butchery carcass. 10 calves, and 10 cows with `doMobLoot` off: nothing. 10 mooshrooms and 5 pigs: Butchery's carcasses. 5 beef and 5 leather on the ground stayed.
  - **Restart:** 28 carcasses (fresh, head off and cut 2 in both poses, bleeding hanging) in four facings. The same data afterwards, with `Bleed` going on, and the same look from the same camera in the same light.
  - **Frame time**, on a Mac (M3, 16 GB) at 3200x1800 with vsync off, render distance 6: the time to draw a frame, not frames per second, because the window was hidden. Median of 10 s, in three rounds, with 50 things in view. The empty scene varied by 9% between rounds.

    | Scene | Median, ms | More than empty, ms |
    | --- | --- | --- |
    | Empty platform | 4.3, 3.9, 4.3 | |
    | 50 carcasses at cut 2, half of them hanging | 7.6, 7.5, 7.4 | 3.3, 3.6, 3.1 |
    | 50 living cows | 8.4, 7.8, 8.1 | 4.1, 3.8, 3.8 |
    | 50 `butchery:drained_cow_carcass`, uncut | 4.6, 3.9, 4.4 | 0.4, 0, 0.2 |
    | The same at `blockstate` 8 | 4.5, 4.2, 4.5 | 0.2, 0.3, 0.2 |

    The slowest 1% of frames (p99), more than empty by round: carcasses 7.9, 6.3 and 2.2 ms, cows 7.0, 2.7 and 4.8 ms.

    An earlier run doesn't count: dead cows' drops from one scene were left in the next.
  - **Without the pack:** a separate game folder with only this mod and the probe, so no Butchery, Gore Edition or core mod. 5 cows left 5 carcasses and 2 calves nothing. A chain, an axe and shears did the whole job, with vanilla blood and only beef, leather and bones. A half-bled one went on after a restart. The only error line was the one for the rejected species file of the entry below; there a pig kept its pork.
  - **A second species:** in that folder, a pig made from a layout, a species file, five loot tables, an entity tag and a name, without Java. 5 pigs left 5 pig carcasses, 2 piglets nothing. Cut up in both poses: the hanging one bled for 45 s first, the lying one was placed drained; the same after a restart; the cow beside it unchanged. All stages were looked at in both poses. It isn't in the repo. What it took is in the todo's Notes.
  - **Held in first person:** without the pack it shows, a little larger than a block. In the pack nothing showed in the hand, and neither did stone, so that isn't this mod.
  - Headless run without the probe (`--world "Carcass Test"`), passed: joined in 37 s, 1 species and the effects loaded, 56 ERROR lines, none from `carcasses` and no new ones.
  - Not tested: a dedicated server (the pack is [single player only](singleplayer-only.md)), a second player and the species packet, shaders, modded cows, a real mouse, how it sounds.
- 2026-12-30: A species file with `bleeding` but no `hanging` hitbox is now rejected. Such a carcass could never be bled or cut, so the animal would have given nothing. Tested with a temporary world datapack holding a species for `minecraft:pig`, and `/reload`, in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed:
  - `bleeding` and only a `lying` hitbox: one error, `species probe:bad skipped: bleeding needs a hanging hitbox, as only a hanging carcass bleeds`, and 1 species loaded. A pig then dropped what it does without the file (Butchery's carcass), and a cow our carcass.
  - Without `bleeding`, or with both hitboxes: 2 species loaded, no error.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 27 s, 1 species and the effects loaded, 56 ERROR lines, none from `carcasses` and no new ones compared with `logs/2026-12-29-6.log.gz`.
- 2026-12-30: Cows drop our carcass; `Cow Carcass` in `config/Butchery.toml` is off. Tested in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed, one cow at a time:
  - 100 adult cows killed by the player, 30 with Looting III, 30 on fire, 30 with a Farmer's Delight knife, 20 with a cleaver, 20 with `/kill`, 10 by falling: 1 carcass each, no beef, cooked beef, leather or Butchery carcass. Hardcore Torches' fat still dropped.
  - 20 calves, and 10 cows with `doMobLoot` off: nothing. 20 mooshrooms and 5 pigs: Butchery's carcasses, as before.
  - 5 beef and 5 leather lying 3 blocks away were still there 40 ticks after a kill.
  - With the species file broken, cows gave vanilla's beef and leather. With two species for the cow, the first was used and one warning logged.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 39 s, 1 species and the effects loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
  - Not tested: modded cows, cows killed by other mobs, a dedicated server.
- 2026-12-30: Added `datapacks/winterheart_carcasses/`. Tested in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed:
  - The loot is in the entry below: it was measured with this datapack.
  - With the datapack moved away for one run, the mod's own data worked: an axe, shears and a chain, 5 cuts of beef, leather and bones, and blood from vanilla particles. With it, a chain doesn't hold a carcass.
  - On the same hook, `butchery:pig_carcass` still hung, drained, and gave its head, skin and first cut. No Butchery blood puddle appeared under our bleeding cow.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 36 s, 1 species and the effects loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
  - Not tested: the datapack or the mod in a game without Butchery and Gore Edition.
- 2026-12-30: Carcasses bleed and are cut up for loot. Tested in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed, that pressed the use key; loot with the pack's tables of the next entry, as they were built together:
  - Bleeding: a cleaver did nothing to a lying carcass and started a hanging one; a second click changed nothing; no wear. Drained after 900 ticks. Four carcasses at `Bleed:642` went on from there after a restart. Out of loaded chunks it paused. Taken down or moved by Carry On half-bled: a fresh one.
  - Order: head, skin, cut 1, cut 2, cut 3, block gone, one cut a click. At each stage, hanging, the wrong tool, an empty hand, a block, the tool in the offhand and sneaking changed nothing. A Farmer's Delight knife made all five cuts. A tool with 1 durability left broke; creative didn't wear it.
  - 200 cows cut up in each pose, and 100 with Looting III: every cut gave the same in both poses. Beef 1-2, 1-2 and 1-3 (3 to 7 a cow, 5.0 on average), and 9.4 on average with Looting III. The loot then appeared inside the carcass, which flung it up to 4 blocks away, so it was moved to the clicked spot and 100 and 50 a pose were cut again, with the same amounts.
  - All 32 other states in four facings and both poses were the same after a restart.
  - Blood and spray looked at in screenshots in both poses, two facings, with Gore Edition's particles and with vanilla's: at the wounds.
  - An unknown sound or particle, a broken effects file and a missing loot table: one log line each.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 43 s, 1 species and the effects loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
  - Not tested: a real mouse, how it sounds, a dedicated server.
- 2026-12-30: Carcasses can be hung, and give themselves back when broken. In `config/carryon-common.toml`, `carcasses:carcass[pose]` was added to `placementStateExceptions`. Tested in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed, that pressed the use, sneak and attack keys:
  - Hung from `butchery:hook` in all four facings (belly away from the wall), from `butchery:rope`, and from a chain with the mod's own tags; from the offhand; with its state kept. Butchery's hook and rope didn't change or take the item. Blocked first or second block: the message, nothing used. A pig in the way: nothing happens. Sneaking lays it down.
  - Mined at each stage in both poses, picked up and placed: the same state. In creative no drop. The hook mined away at three stages, and TNT: it dropped itself.
  - Carry On before the setting: it lifted a hanging carcass and refused to put it down. With it, hanging and lying ones went down lying, with their state.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 28 s, 1 species and the effects loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
- 2026-12-30: Added the species files, with the cow's rules, loot tables and tags. Only the stack size and hitbox are used yet. Tested in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed:
  - `stack_size` through a temporary datapack and `/reload`: with 8, carcasses given one at a time filled stacks of 8. 4 and 99 logged a warning that 8 and 16 are used.
  - A part in two cuts, an `after` order that can't be finished and an unknown item each logged one clear line; the first two skipped the species. A carcass without a species could be placed, mined and picked up.
  - The hitbox was the same on both sides, in both poses. Water next to a carcass didn't wash it away.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 26 s, 1 species loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
  - Not tested: the packet, as single player doesn't send it.
- 2026-12-30: Removed the black bands at the leg joints. Each piece of a leg ended in the hoof's sole, which showed as a black edge at the elbows, knees and hocks wherever the legs had their hide. A new layout key, `ends`, paints those ends with plain hide from the front of the leg. The upper ends got the same, as on vanilla's texture they showed a thin white edge above the hooves.
  - Looked at in the previewer with both textures, then in a hidden client with a temporary probe mod, since removed: fresh, drained and head off, in both poses, from the front, head end and behind, and each leg joint close up from three sides; each part removed alone, in both poses; the skinned and cut stages; the item; the whole cow with vanilla's and a 128x64 texture. No black bands, light slivers or gaps at the leg joints. The steps between the pieces still show as slightly darker or lighter hide, from the light.
  - The mesh is the same size: 269 quads lying, 281 hanging, in the game and in `preview_layout.py`. No overlapping faces in one plane.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 34 s, 1 layout loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
- 2026-12-30: Untouched carcasses now stack however they were obtained, and so do those with the same parts cut off in another order. Pick block gave an untouched one a tag with only its species, so it didn't stack with a plain `/give`. Tested in a hidden client on `Carcass Test` (server at 18 to 20 ticks a second) with a temporary probe mod, since removed, that pressed the pick, drop and use keys:
  - A plain `/give`, a picked one, and one dropped and picked up again made one stack with no tag. A placed carcass with explicit default values did too, once picked. As items, those made a stack of their own.
  - `["skin","head"]` and `["head","skin"]` gave the same item when picked, and stacked.
  - Untouched carcasses placed by hand or by command had `Species` on the client right away, and all states were unchanged there after a restart.
  - Headless run without the probe, on the committed jar (`--world "Carcass Test"`), passed: joined in 35 s, 1 layout loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`.
- 2026-12-30: Added the cow carcass: block, item, saved data, layout files, the cow in both poses and its gore. Looked at in a hidden client on `Carcass Test` (a copy of a world, server at 20 ticks a second) with a temporary probe mod, since removed, that moved a camera and took screenshots, in five rounds of changes. The shots used night vision, because without it the test platform is very dark even at noon (cause not traced; it dims the stone as much as the cow).
  - Looked right: all six stages in both poses from the front, head end and behind; all four facings; hanging from `butchery:hook`; beside a living cow, the player corpse and Gore Edition's blood; by torchlight; as a dropped item, in item frames and in the inventory; at 40 blocks; with its block just off screen; each part removed alone. Missed then: the black bands at the leg joints, fixed in the entry above.
  - The cow texture as shipped (Fresh Animations), vanilla's, and a 128x64 one all fit.
  - An unknown species drew nothing and logged one warning per reload. A carcass placed by hand kept its state. States survived a restart.
  - The mesh in the game matches `preview_layout.py`: lying 269 quads, hanging 281. No overlapping faces in one plane at any stage, checked by calculation.
  - Headless run without the probe (`--world "Carcass Test"`) passed: joined in 35 s, 1 layout loaded, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`. That run used a build from just before the committed jar. A review repeated it on the committed jar: passed, 31 s, 56 ERROR lines.
  - Not tested: the item held in first person (the hidden client showed no hand, even with stone), a dedicated server, the mod without the rest of the pack, shader packs.
- 2026-12-30: Added the empty mod from the template, MIT licensed. The build passed. Headless run (`--world "Carcass Test"`, a copy of a world) passed: joined in 29 s, `carcasses loaded` in the log, 56 ERROR lines, none from `carcasses` and no new messages compared with `logs/2026-12-29-6.log.gz`. Not tested without the rest of the pack, or on a dedicated server.

## Gotchas

- **Rearranged textures:** a resource pack that moves parts of an animal's texture around looks wrong on its carcass. The user accepted that when choosing how carcasses are drawn ([overview](../todo/general-in-house-butchering.md#notes)).
- **The face is ours.** In a resource pack the eyes and muzzle may not be where vanilla has them: Fresh Animations' cow has none there, as its own model draws them. So each layout draws eyelids, dull eyes, a muzzle and a tongue over the head.
- **`/give` ignores `stack_size`:** vanilla's command hands out stacks of the item's own 16. They stay as they are, but don't grow.
- **`forceSolidOn` is needed:** with `dynamicShape` the game no longer works out that the block is solid, and water would wash it away.
- **Butchery's side still expects its own carcasses:** `#winterheart:gore` ([proximity-effects](proximity-effects.md)) looks for `#butchery:carcass`, so our animals don't trigger it, and JEI still shows Butchery's pages for them. They move over later. The Butchering [guide](guides.md) names ours too: `carcasses:carcass`, and `carcasses:carcass_extra` for the ends of a polar bear. It doesn't say that fish are cut up on the ground: "Leave the page as it is" (user, 2027-01-01).
- **With `Cow Carcass` off, only mooshrooms still give Butchery's steaks** (`butchery:raw_chuck_steak`, `raw_ribeye_steak`, `raw_rump_steak`, `raw_sirloin_steak` and `raw_tbone_steak`), by `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`. Nothing gives Butchery's cow carcasses any more, nor `butchery:cow_skeleton`: sulfuric acid makes it from Butchery's carcass only ([butchery-jei](butchery-jei.md)). The same goes for the skeletons of the other animals below. The recipes that need the steaks, where beef doesn't work: cooking them, turning them into beef (`butchery:beefconversion`, and `farmersdelight:cutting/beef_conversion` on Farmer's Delight's board) and making beef mince (`butchery:beefmincerecipe`).
- **With `Pig Carcass` off, pigs no longer give Butchery's pork cuts:** `butchery:raw_pork_belly`, `raw_pork_leg`, `raw_pork_loin`, `raw_pork_shoulder` and `raw_ham`. Only the carcasses of piglins and piglin brutes still do (`Piglin` and `Piglin Brute` in `config/Butchery.toml`, both on), by `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`; whether a player can get at piglins wasn't tested. Nothing gives `butchery:pig_skeleton` or Butchery's pig carcasses any more. The recipes that need the cuts, where a porkchop doesn't work: cooking them, cutting them on Farmer's Delight's board (a porkchop still gives bacon there by a recipe of its own), and the pages `butchery:sausagerecipe` and `butchery:bloodsausagerecipe` of the meat grinder. The grinder itself wasn't tried.
- **With `Sheep Carcass` off, only goats still give Butchery's lamb cuts** (`Goat Carcass` in `config/Butchery.toml`, on): `butchery:raw_leg_of_lamb`, `raw_lamb_shoulder`, `raw_lamb_rib`, `raw_lamb_sirloin` and `raw_lamb_loin`. Nothing gives `butchery:sheep_skeleton` or Butchery's sheep carcasses any more. The recipes that need the cuts, where mutton doesn't work: cooking them, making lamb mince (`butchery:lambmincerecipe`), and cutting them on Farmer's Delight's board (mutton still gives chops there by a recipe of its own).
- **Butchery's hook and rope reach into the carcass's block.** The tip of `butchery:hook` stands out in front of the hanging animal and its shank behind it, and the knot of `butchery:rope` is as wide as the rabbit's thighs. On the cow, the pig and the sheep little of that shows; on the rabbit the metal is in plain sight, and the knot hides the thighs. The chicken's feet stand in front of the metal, whose tip ends in its tail. The layouts are drawn without a support.
- **`Rabbit` is the name of Butchery's switch for its rabbit carcass**, without `Carcass`, as `Polar Bear`, `Cod`, `Salmon` and `Pufferfish` are, and unlike the other four. With it off nothing gives Butchery's rabbit carcasses any more; its `rabbit_head` comes from ours.
- **With `Chicken Carcass` off, nothing gives Butchery's chicken cuts any more:** `butchery:raw_chicken_leg` and `raw_chicken_wing`, nor its chicken carcasses and `butchery:chicken_skeleton`. `chicken_head`, `bird_foot` and `wishbone` come from ours. `Wishbone Chance` in the same file is about Butchery's own chicken carcass, so it no longer does anything. The recipes that need the cuts, where a chicken doesn't work: cooking them, and cutting them on Farmer's Delight's board (a chicken still gives chicken cuts there by a recipe of its own).
- **With `Polar Bear` off, nothing gives Butchery's polar bear carcasses and `butchery:polarbear_skeleton` any more.** Its meat, skin and head come from ours. The raw meat cooks into `butchery:cooked_polar_bear_meat` in a furnace, a smoker and on a campfire. The only recipe that takes Butchery's bear carcasses is `butchery:scrapsrecipe` (4 `butchery:meat_scraps`), which takes other carcasses and heads as well.
- **Butchery's own carcasses can still be used with their switch off:** the switches in `config/Butchery.toml` of the nine animals named here only stop the drop at a death. A `butchery:cod_carcass`, `salmon_carcass` or `pufferfish`, or a drained cow, pig, sheep, rabbit, chicken or polar bear of Butchery's, can still be laid down, cut and broken with its switch off, also one that was laid down before. The fish can also be hung and cut there, and a fresh cow hung and bled. Not tried: the later cuts of the six animals, and the other five fresh ([tests](#changes)).
- **Nothing gives Butchery's cod and salmon carcasses or its pufferfish any more** (`butchery:cod_carcass`, `salmon_carcass`, `pufferfish`), as [fishing](fishing.md#catch-items) gives ours. Our carcass doesn't work in the recipes that take the first two: `butchery:codbarrel_crafting` and `butchery:salmon_barrel_crafting`, for its fish barrels, and `butchery:scrapsrecipe`. The barrels do nothing, so the user chose not to keep them. No recipe takes its pufferfish.
- **Wool over skinned meat can't be reached in the game**, only by command: the trunk's meat is then not drawn, as the wool leaves out what it covers. `preview_layout.py` draws its stages by number that way, so name them (`wool+head+skin`).
- **The creative tab is filled when a world is joined:** a species added with `/reload` shows there after rejoining.
- **The datapack needs Butchery:** a loot table that names a missing item fails as a whole, and no hook or tool would be left. The mod alone doesn't.
- **No `type` in the loot tables:** with `minecraft:block`, `looting_enchant` logs a problem, as blocks have no killer.
- **Wound points repeat the pose:** they are in the species file, the pose in the layout. After moving a pose, run `fit_layout.py wounds --write`.
- **Carry On** keeps the pose of a block it lifts, and won't put a hanging carcass down where nothing holds it. The setting in `config/carryon-common.toml` lays it down. It is read at startup only.
- **Carry On draws a carried block from an item without data.** If a later version no longer asks for the item's model with the player, every carried carcass is a cow again. It draws first person in two ways: with First-person Model, as in the pack, through its third-person code, and without that mod through code of its own. Test both after a change.
- **Carry On's reach is measured to the carcass's own block:** 2.5 blocks from the player's feet to its middle. So a carcass that hangs three blocks above the floor can't be lifted from there, whichever block is clicked. It can still be broken and carried as an item. A hanging polar bear always is that high. It was left so on purpose: "leaving it is fine" (user, 2026-12-31).
- **Overwriting a carcass's own block by command gives no item**, large or small, as with any block. Overwriting one of its extra blocks does.
- **A missing extra block only comes back when the carcass is loaded again** or after `/reload`, not when what stood in its place goes.
- **Cracks on a carcass of several blocks aren't seen by other players** when an extra block is mined. They can also be missing for the player who mines it, if the attack button stays held while a carcass is put back in the same place as the last one. A new click shows them, and breaking works either way. Left so on purpose: "leaving the cracks is fine" (user, 2026-12-31).
- **The lower half of a hanging cow, pig or sheep can't be clicked:** the head and forelegs hang in the block below, outside the hitbox. Of a polar bear it is the lowest third.
- **Everything reaches outside the block:** the cow is about 2.4 blocks long lying, tail included, but its hitbox is one block. The polar bear's snout ends half a block beyond its own, and the salmon's head and tail stand out by 4.6 pixels each.
- **Pieces of a box need `ends`:** a face the piece doesn't share with the whole box is still taken from the whole box, so a piece of a leg shows the hoof's sole.
- **Many carcasses in view cost frame time:** about 1.6 ms for 50 mixed ones, 1.9 ms for 50 cows at cut 2 (3.3 when first measured) and 3.0 ms for 50 polar bears at cut 2, the most there is to draw; 50 living cows cost 2.8 ms ([Changes](#changes), 2026-12-31). The fish weren't measured, as they have less to draw: 50 salmon without the upper fillet, the most of any fish, are 13,100 quads, and those 50 mixed ones are 14,051. Butchery's block models cost almost nothing. Every vertex is sent again each frame; a vertex buffer for each state would be the fix.
- **A copied layout is mostly new numbers:** for a pig, nearly every box and all 11 wound points changed. `fit_layout.py` does most of it. The gore tiles and the skinned painting fitted as they are.
- **Names of parts are final** once a world has carcasses without them, as `Removed` holds them.
- **Names of looks are final** once a world has carcasses with them: a renamed one counts as the default. Changing `default` only affects carcasses without `Looks`.
- **A mistyped name in a `carcasses:look` condition gives no error**, it just never holds. Loot tables and species files load independently.
- **Same maths twice:** `CarcassLayout.java` and `preview_layout.py` must change together. So must the limits of `hanging_room`, which are in `Species.java` and `preview_layout.py`.
