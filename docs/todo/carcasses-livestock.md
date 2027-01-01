# carcasses-livestock

Add carcasses for the pig, sheep, chicken, rabbit and polar bear, drawn by the [style guide](../../mod-src/carcasses/STYLE.md). The pig needs only data; wool, coats and the polar bear's size need new code.

- **Feature:** `carcasses` ([doc](../features/carcasses.md))
- **Added:** 2026-12-30
- **Progress:** 16/16 (keep in sync with the row in [../TODO.md](../TODO.md))

Part of [replacing Butchery](general-in-house-butchering.md), which holds the [decisions](general-in-house-butchering.md#decisions) and the order of the todos.

## Decisions

Settled on 2026-12-30. Change them here if the plan changes.

| Topic | Decision |
| --- | --- |
| Looks of the individual | The species file says which saved value (NBT) of the animal to read and what to call each result, such as `coat`: `white`. The carcass saves those names, and the layout and loot use them. No Java for a single animal. Carcasses with different looks don't stack together |
| Wool | Shearing is a cut of its own, with shears: it takes the part `wool` and gives wool in the sheep's colour. The skin comes off after it, with the skinning knife. A sheep that was sheared alive leaves a carcass with `wool` already gone |
| When it can be shorn | At any time before the skin, also before bleeding, in both poses. A cut can be marked in the species file as allowed before bleeding; the deer's antlers will likely use the same rule |
| Shorn sheep | Once the wool is off, the carcass forgets its colour, so shorn sheep of all colours stack, also with one that was sheared alive (user, 2026-12-30) |
| Tooltip of a shorn sheep | `Shorn`, also for one that was sheared alive, through an optional name in the language file for a missing part. It stands in place of `Partly butchered` as long as nothing else is gone (user, 2026-12-31) |
| Cuts of the chicken and rabbit | Head, feathers or skin, then two cuts of meat: front and rear |
| Meat before Looting | Pig 3 to 6, sheep 2 to 5, chicken 1 to 2, rabbit 1 to 2, polar bear 4 to 9 |
| Other loot | In the pack, Butchery's items for bear meat, skins, hooves, heads and the rest, as for the cow, until [carcasses-processing](carcasses-processing.md) makes our own. The mod's own data uses vanilla items |
| Bleeding time | Chicken and rabbit 15 s, pig and sheep 35 s, polar bear 60 s. The cow stays at 45 s |
| Free blocks under the hook | Chicken and rabbit one, pig and sheep two as the cow, polar bear three |
| Polar bear size | Full size |
| Review by the user | Pictures of the first of each kind before the next is drawn: the sheep's wool, the rabbit (first small body) and the chicken (first bird). Everything in game at the end |
| Rare looks | The killer bunny's coat is one of the rabbit's coats. A rabbit named Toast shows its real coat and a sheep named `jeb_` its real wool colour |
| Look of the rabbit | As in the pictures the user approved, tail and rope included: "the rabbit is right, keep going" (user, 2026-12-31). Except the face, after seeing it in game: "fresh rabbit eyes are too small and the nose is too large, and they are on the same vertical level. they do not carry the same feel as the vanilla rabbit does" (user, 2026-12-31) |
| The rabbit's face | Nose and eyes as large as on the living rabbit and in the same places, and the eyes shut tight: "shut tight for the rabbit" (user, 2026-12-31). Picked from pictures, as "B", over a dull slit as on the other animals |
| The chicken's face | Stays, though its eyes have a milder form of the same fault: "leave the chicken as it is" (user, 2026-12-31). The [style guide](../../mod-src/carcasses/STYLE.md#small-bodies) names it as an approved exception |
| Killer bunny's eyes | Closed, like those of every other coat. The tooltip names it: "keep the eyes closed" (user, 2026-12-31) |
| Size in an inventory slot | Every carcass is drawn larger there than at first: "carcasses are too small in the inventory" (user, 2026-12-31, after seeing them in game). Small animals stay somewhat smaller than large ones: the polar bear fills the slot, a rabbit is 12.5 of its 16 pixels wide. Picked by the user from pictures, as "B", over every animal filling the slot (user, 2026-12-31). This replaces the true size in the slot |
| Look of the chicken | As in the pictures the user approved, on a hook and a rope included: "the chicken is right, keep going" (user, 2026-12-31) |
| Butchery's chicken legs and wings | Not in the loot, so nothing gives them any more. A [gotcha](../features/carcasses.md#gotchas) in the feature doc says so (recommended, and the user let it stand, 2026-12-31) |
| Hitbox | Each species asks for its own in `hitbox` in its species file, for each pose, smaller or larger than a block. Without one it is one block, as now. The cow keeps its own |
| Larger than a block | Where the `hitbox` goes beyond the carcass's own block, extra, invisible blocks registered by the mod fill the space, so all of it can be clicked and bumped into. A click on one, or breaking one, counts for the whole carcass. The saved data stays on the main block |
| Carry On without enough room | The carcass isn't put down: the click does nothing and the player goes on carrying it. Done by cancelling Forge's `BlockEvent.EntityPlaceEvent`, which Carry On 2.1.2.7 posts before placing. If it is ever placed without that check, it drops as an item with its state |
| Look of the polar bear | As in the pictures the user approved, on a hook and a rope included: "the bear is right, keep going" (user, 2026-12-31) |
| A dead bear's fish | Its cod or salmon comes out with the last cut, at vanilla's chances, not at the kill (recommended, and the user let it stand, 2026-12-31) |
| Text of the Butchering page | It is to say that the head comes off before the skin, and that a sheep has to be shorn first: "update the guide text too, keep going" (user, 2026-12-31). We proposed a wording and the user approved it: "the guide text is right, keep going" (user, 2026-12-31). It was one line too long for the page, so the user picked a shorter version from pictures: "right, with the underline corrected" (user, 2026-12-31) |
| Cracks on a large carcass | They may not show if the attack button stays held while a carcass is put back in the same place. "leaving the cracks is fine" (user, 2026-12-31). A [gotcha](../features/carcasses.md#gotchas) in the feature doc says so |
| Bear meat without the pack | 4 to 9 beef in the mod's own data, as vanilla has no bear meat (recommended, and the user let it stand, 2026-12-31) |
| Carry On and a hanging polar bear | It can't be lifted from the floor, as its own block is over 2.5 blocks from the player's feet. Left so: "leaving it is fine" (user, 2026-12-31). `maxDistance` in `config/carryon-common.toml` stays. A [gotcha](../features/carcasses.md#gotchas) in the feature doc says so |
| The Butchering guide | Looking at one of our carcasses unlocks it too: `carcasses:carcass` and, for the ends of a polar bear, `carcasses:carcass_extra` are in the guide's `match` in `datapacks/winterheart_guides/data/winterheart/guides/guides.json`. The gore effects (`#winterheart:gore`), which tell fresh from drained by the block, come later (recommended, and the user let it stand, 2026-12-31) |

## Steps

- [x] Add a script that scales the cow's layout to a new body and works out the wound points from the pose. Both were hand work in the pig test
- [x] Pig: start from the approved `pig.json` layout ([carcasses](../features/carcasses.md#changes)), and add the species file, loot, tag and name. Turn off its Butchery carcass in `config/Butchery.toml`, here and for each animal below
- [x] Engine: read the looks named in the species file from the animal when it dies, and save them on the carcass. Let the layout pick a texture by look, and an element use a second texture and a tint. Let loot depend on a look
- [x] Engine: a cut can be allowed before bleeding
- [x] Engine: a species can set the free room it needs under a hook, now fixed at two blocks
- [x] Sheep: dyed wool as a part of its own, cut off with shears for wool in the right colour, and the sheared sheep under it. A sheep sheared alive starts without `wool`, which the engine has to support. Show the user pictures
- [x] Rabbit: one species with every coat, the killer bunny's included. Show the user pictures
- [x] Chicken: two-legged layout with wings and feathers. Show the user pictures
- [x] Engine: a `hitbox` may be larger than a block, and longer than it is wide. Extra blocks fill the rest: placing, hanging, clicking, breaking, losing the hook, explosions and Carry On treat them and the main block as one
- [x] Polar bear: full size, larger than the cow, with extra blocks and bear meat
- [x] Test each one in game (kill, hang, bleed, cut, restart), and the frame time of 50 mixed carcasses. Run the headless load test
- [x] Show the user every species and stage in game
- [x] Update feature doc, data map, the mod's README and CHANGELOG.md
- [x] From the user's look: Carry On shows the carcass it carries, not always a cow
- [x] From the user's look: carcasses are larger in an inventory slot
- [x] From the user's look: the rabbit's face, with larger eyes above a smaller nose, as on the living one. Show the user pictures

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

- `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`
- `datapacks/winterheart_carcasses/`
- `config/Butchery.toml`, `docs/features/mod-configs.md`, `docs/features/carcass-butchering.md`
- `docs/features/carcasses.md`, `CHANGELOG.md`, `docs/data-map.md`, `docs/feature-map.md`
- `datapacks/winterheart_guides/data/winterheart/guides/guides.json`, `tools/guide_editor/registry_ids.json`, `docs/features/guides.md`

## Notes

Decisions, open questions, dead ends. Newest at the bottom, dated.

- 2026-12-30: Split from the overview. What the pig test needed is in the overview's [notes](general-in-house-butchering.md#notes), under go/no-go check 7.
- 2026-12-30: The code for looks that differ between individuals is also needed for player skins, so [carcasses-humanoids](carcasses-humanoids.md) comes after this.
- 2026-12-30: Looks: considered describing them in the species file, Java code for each animal, and one species for each look. The user chose the first: the deer and other modded animals then need only data files. Player skins still need some Java.
- 2026-12-30: Wool: considered giving it with the skin, shearing as a cut of its own, and dropping it at the kill as vanilla does. The user chose the second, against the recommendation of the first: it is the most realistic, and the sheared look has to be drawn anyway.
- 2026-12-30: Polar bear: considered full size with a one-block hitbox, a smaller bear within two blocks, full size with extra blocks, and lying only. The user chose full size with extra blocks in the registry, for larger mobs in general.
- 2026-12-30: Hitboxes: considered extra blocks only for species that ask for them, also for hanging cows, sheep and pigs, and for everything longer than a block. The user chose that every species, small or large, asks for the hitbox it needs, with one block as the default.
- 2026-12-30: Step 1, the script `mod-src/carcasses/tools/fit_layout.py`:
  - Inferred: one script with two commands, in the mod's `tools/`, that imports `preview_layout.py` (mirrors `mod-src/carcasses/tools/gen_style_pictures.py`).
  - Inferred: its numbers are constants at the top (mirrors `mod-src/carcasses/tools/gen_gore_textures.py`).
  - Inferred: the cow's hand-set wounds in `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cow.json` stay, as they are within a pixel of the computed ones, and so does the approved `pig.json` (current values are kept).
  - Inferred: the pig can be the base too, and legs can come from another layout, because the pig has short legs and none of the cow's faults (mirrors `mod-src/carcasses/STYLE.md`, "Faults of the cow").
  - Inferred: merging and splitting boxes and drawing the head stay hand work (mirrors `mod-src/carcasses/STYLE.md`, "Working method").
  - Inferred: bodies too small for three sections, such as the chicken's and the rabbit's, are refused (mirrors `mod-src/carcasses/STYLE.md`, "Box sizes").
  - Inferred: wounds are written with one decimal (mirrors `point` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Species.java`, which takes any number).
- 2026-12-30: Step 2, the pig:
  - Inferred: pork 1-2 in each of the three cuts, so 3 to 6 and 4.5 on average (mirrors `datapacks/winterheart_carcasses/data/carcasses/loot_tables/cow/`, within the 3 to 6 decided above).
  - Inferred: the rest of the pack's loot is what Butchery's pig gives, with 1 bone (mirrors `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`).
  - Inferred: in the mod's own data a pig's skin gives 1-2 leather, although vanilla pigs give none, and the last cut one bone (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cow/`).
  - Inferred: `replaces` is pork and cooked pork only. Farmer's Delight's ham from a knife stays, like fat, as an extra drop (mirrors "Drops of the animal" in `docs/features/carcasses.md`).
  - Inferred: `hitbox` 16 x 10 lying and 10 x 16 hanging, as close to the pig's trunk as the cow's is to its own (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cow.json`).
  - Inferred: the same cuts, order, tools and stack size as the cow (mirrors the same file).
  - Inferred: `#carcasses:pig` holds only `minecraft:pig` (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/tags/entity_types/cow.json`).
  - Inferred: the name is "Pig Carcass" (mirrors `mod-src/carcasses/src/main/resources/assets/carcasses/lang/en_us.json`).
  - Inferred: the unreleased changelog lines now name both animals instead of getting new ones (mirrors rule 6 in `AGENTS.md`: one unreleased section, and nothing is released yet).
- 2026-12-31: Step 3, the looks. The format is in the [mod's README](../../mod-src/carcasses/README.md#looks):
  - Inferred: the saved key is `Looks`, a compound of strings (mirrors `Removed` and the other keys in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassState.java`).
  - Inferred: the default look is written too, so a later change of `default` doesn't recolour old carcasses. A missing one is filled in when the carcass is picked or broken (mirrors "placed and picked" in `docs/features/carcasses.md`, "Block, item and saved data").
  - Inferred: unknown names are kept and count as the default (mirrors "Unknown names are kept" for `Removed` there).
  - Inferred: a look can name a `part` and is forgotten with it, so shorn sheep of every colour stack (mirrors `CarcassState.toItem`, which makes equal carcasses equal items).
  - Inferred: `starts_without` in the species file writes `Removed`, and was made in this step (mirrors the decision on wool above: "leaves a carcass with `wool` already gone").
  - Inferred: `nbt` is a path, and `id` is added to what can be read (mirrors vanilla's `/data` command).
  - Inferred: two creative tab entries a species, with the default looks (mirrors `addToTab` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Carcasses.java`).
  - Inferred: the tooltip names a look only if the language file has a name for it (mirrors `appendHoverText` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassItem.java`, which tells apart stacks that look alike).
  - Inferred: a layout lists its `looks`, so that mistakes are found (mirrors `parts` in the layouts). A name it doesn't list is drawn as the first one, with one warning (mirrors the warning for a missing layout in `CarcassLayouts.java`).
  - Inferred: the loot condition `carcasses:look` takes several looks at once (mirrors `properties` of vanilla's `block_state_property`).
  - Inferred: the network version stays `"1"`, as the packet has the same form and nothing is released yet.
- 2026-12-31: Step 4, cuts before bleeding. The format is in the [mod's README](../../mod-src/carcasses/README.md#species-files), what a click does in the [feature doc](../features/carcasses.md#cutting):
  - Inferred: a tool that fits both bleeding and an early cut starts the bleeding, and the next click cuts (mirrors "Dual-purpose knives" in `docs/features/carcass-butchering.md`, where such a knife acts as a cleaver).
  - Inferred: the key is `before_bleeding`, `false` when missing (mirrors "allowed before bleeding" in the decisions above).
  - Inferred: such a cut also works while the animal bleeds (mirrors "At any time before the skin" there).
  - Inferred: a flag that can do nothing gives a warning, and the file still loads (mirrors `stack_size` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Species.java`).
  - Inferred: a cut can name its own effects file, by ID, as shearing with blood would look wrong (mirrors `loot_table` in the species file).
  - Inferred: a missing effects file gives a warning, and the cut works (mirrors a missing sound in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassEffects.java`).
  - Inferred: the effects file for shearing comes with the sheep (mirrors step 3, which added looks that no species uses yet).
  - Inferred: tooltip and creative tab stay (mirrors `appendHoverText` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassItem.java` and `addToTab` in `Carcasses.java`, which name no single cut).
- 2026-12-31: The pig's neck, between steps 4 and 5 and not a step of its own. After seeing the pig in game and step 3's test sheep, the user said: "with the pig and the provisional sheep, the necks are far too long and skinny". The cow's neck is fine and stays. The user approved the new pig from the previewer's pictures ("the new neck is right"), its snout pointing down when it hangs included. This replaces the earlier approval of the pig's neck and holds for every animal drawn from now on. The rules are in the [style guide](../../mod-src/carcasses/STYLE.md#the-neck):
  - Inferred: the head stands out by 0.3 of the body's depth plus the gap between head and body of the living mob, at least 1 (mirrors `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json`: gap 0, out 2.9, depth 10).
  - Inferred: the neck's thickness is measured on the head as well as on the shoulder (mirrors the same file: 7.8 x 7.4 behind a head of 8 x 8).
  - Inferred: 1 pixel of neck stays visible, though the living pig shows none (mirrors `mod-src/carcasses/STYLE.md`: the neck holds the throat wound and the cut face).
  - Inferred: a short neck has its dried blood on the jaw (mirrors "Wounds and blood" there).
  - Inferred: `--head-gap` is required in `fit_layout.py scale`, so that nobody forgets it (mirrors `--texture` and `--palette` in the same script).
  - Inferred: the neck rules are in the style guide's checklist, not in `preview_layout.py --check`, as birds and people need other ones (mirrors the checklist's lines on slack, also measured by hand).
  - Inferred: birds and people get short necks too, in the guide's provisional rules (the user's comment was about every animal drawn from now on).
  - Inferred: no new changelog line (mirrors step 2, which kept one unreleased line for the cow and the pig).
- 2026-12-31: Step 5, the room under a hook. The format is in the [mod's README](../../mod-src/carcasses/README.md#species-files), what a click does in the [feature doc](../features/carcasses.md#hanging):
  - Inferred: the key is `hanging_room` and counts blocks from the hook, the carcass's own included (mirrors "Free blocks under the hook" in the decisions above, and `stack_size` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Species.java`).
  - Inferred: without the key it is 2 (mirrors the value that was fixed in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Hanging.java`).
  - Inferred: the cow and the pig name it although it is the default (mirrors `stack_size` in `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cow.json`).
  - Inferred: 3 is the most (mirrors the polar bear in the decisions above, and the box in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassBlockEntity.java` within which a carcass is drawn).
  - Inferred: a number out of range gives a warning and is brought into range (mirrors `stack_size` in `Species.java`).
  - Inferred: on a species that can't hang, the key gives a warning (mirrors `before_bleeding`, which warns where it can do nothing).
  - Inferred: a species that can't hang, or has no working file, still gives no message (current behaviour of `Hanging.java` kept).
  - Inferred: one text in the language file for each number (mirrors the names of looks in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassItem.java`, whose keys end in the value).
  - Inferred: `preview_layout.py --check` finds the species file by the layout's name, and `--room` stands in while there is none (mirrors the mod's README: a layout has the name of its species file).
  - Inferred: the network version stays `"1"`, and the pack's changelog gets no line, as players see no change until the rabbit (mirrors steps 3 and 4).
- 2026-12-31: With step 5, `fit_layout.py scale` got two things that the review of the pig's neck asked for. Inferred: it lengthens a neck that would end short of the shoulder, and only warns of a hanging head that is turned too far, as turning it is hand work (mirrors `mod-src/carcasses/STYLE.md`, "Working method").
- 2026-12-31: Step 6, the sheep. The user approved the pictures after one change: two loose clumps of wool on the back are gone, as from behind they looked like plates ("the wool in the back should be smoother"). The [style guide](../../mod-src/carcasses/STYLE.md#a-thick-coat) says so for later animals. What it gives is in the [feature doc](../features/carcasses.md#pack-data):
  - Inferred: wool 1 to 3, and Looting adds none (mirrors vanilla's shearing).
  - Inferred: mutton 1-2, 0-1 and 1-2 in the three cuts (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/pig/`, within the 2 to 5 decided above); the ribs give the least.
  - Inferred: in the mod's own data the bone comes with cut 2, not cut 3 as for the pig, so that no click gives nothing (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/pig/cut_3.json`, otherwise the same amounts).
  - Inferred: the rest of the pack's loot is what Butchery's sheep gives, with 1-3 bones (mirrors `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`).
  - Inferred: the pack has no wool table of its own, as wool is a vanilla item (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/carcass_effects/shear.json`: what is vanilla stays the mod's).
  - Inferred: the tool is `#forge:shears` itself (mirrors the mod's README: it has a tag of its own only where a pack may want other tools).
  - Inferred: wool and head can go in either order, and the skin needs both (mirrors "At any time before the skin" above).
  - Inferred: one `hitbox` with and without wool, the pig's (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/pig.json`: about the trunk; the sheep's lies between its shorn and its woolly size).
  - Inferred: no spray when shearing, as a spray can't follow the colour (mirrors the example in the mod's README).
  - Inferred: `#carcasses:sheep` holds only `minecraft:sheep`, and the name is "Sheep Carcass" (mirrors the pig's).
  - Inferred: the colour lines read `Light blue wool` (mirrors `Red wool` in the mod's README).
  - Inferred: the nose is painted with the pink of the ears (mirrors `mod-src/carcasses/STYLE.md`: a texture of ours only for what the mob's lacks).
  - Inferred: the unreleased changelog lines now name the sheep too (mirrors step 2).
  - Inferred: the key for a missing part is `carcass.<namespace>.<path>.without.<part>` (mirrors `starts_without` in the species file, and the keys of looks in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassItem.java`).
  - Inferred: with several parts gone, their names show only if each has one, and otherwise `Partly butchered` alone, so a skinned sheep isn't `Shorn` (mirrors "instead of `Partly butchered` when nothing else is gone").
  - Inferred: `Bled out` keeps its own line above it (mirrors `Bled out` and `Partly butchered`, which already show together).
- 2026-12-31: Step 9, hitboxes larger than a block, built before steps 7 and 8, which wait for the user's verdict on pictures. The format is in the [mod's README](../../mod-src/carcasses/README.md#hitbox), what happens to the blocks in the [feature doc](../features/carcasses.md#larger-than-a-block). A hanging polar bear can't be lifted with Carry On from the floor, as its own block is over 2.5 blocks from the player's feet; the user on that: "leaving it is fine". So `maxDistance` in `config/carryon-common.toml` stays.
  - Inferred: the third number of a `hitbox` is the length, and two numbers mean what they did (mirrors `hitbox` in `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cow.json`).
  - Inferred: at most 48 in each direction, centred on the carcass's block (mirrors `MAX_ROOM` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Species.java`, and the box in `CarcassBlockEntity.java` within which a carcass is drawn).
  - Inferred: a number out of range gives a warning and is brought into range (mirrors `stack_size` in `Species.java`).
  - Inferred: a hanging hitbox taller than its room raises the room, with a warning if the key is there (mirrors `limited` in `Species.java`).
  - Inferred: the ID is `carcasses:carcass_extra`, final once worlds hold it (mirrors "extra, invisible blocks" in the decisions above).
  - Inferred: its place from the carcass is in the block state, without a block entity (mirrors vanilla's bed and door).
  - Inferred: hardness, sound, map colour and fluids are the carcass's (mirrors `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Carcasses.java`).
  - Inferred: laying one down may replace grass, snow and water, hanging needs air (mirrors vanilla's bed, and `isEmptyBlock` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Hanging.java`).
  - Inferred: a message for blocks in the way and none for mobs, also with Carry On (mirrors `Hanging.java`).
  - Inferred: overwriting its own block by command gives no item (mirrors the cow).
  - Inferred: an extra block taken by anything but a player breaks the carcass, with its item (mirrors "However it is broken" in the feature doc).
  - Inferred: `/setblock` without room drops the carcass (mirrors the decision above on Carry On without its check, from which it can't be told apart).
  - Inferred: a carcass that already stands is never taken down for lack of room (mirrors `hanging_room`, which takes nothing down after `/reload`).
  - Inferred: Carry On's classes are used directly, as an optional mod from Modrinth (mirrors the comment in `mod-src/_template/build.gradle`).
  - Inferred: no line in the pack's changelog, as players see no change until the polar bear (mirrors steps 3 to 5).
- 2026-12-31: Step 7, the rabbit, built after step 9. It is the first body narrower than 6 pixels, so the [style guide](../../mod-src/carcasses/STYLE.md#small-bodies) now has tested rules for those. What it gives is in the [feature doc](../features/carcasses.md#pack-data):
  - Inferred: it is as large as the living adult, not enlarged (mirrors `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json`, `pig.json` and `sheep.json`, all at the living size).
  - Inferred: its texels are as large as on the living rabbit, for the meat too (mirrors `mod-src/carcasses/STYLE.md`: "The hide is the mob's own texture").
  - Inferred: one box for each section of the body, and no part `middle` (mirrors `mod-src/carcasses/STYLE.md`, "Small bodies").
  - Inferred: `hitbox` 12 x 5 lying and 6 x 10 hanging, about the trunk and head, so never an extra block (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/pig.json`: about the trunk).
  - Inferred: rabbit 0-1 in the front and 1 in the rear (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/sheep/`, within the 1 to 2 decided above); the rear has more meat.
  - Inferred: 1 hide, more with Looting (mirrors `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`, and the skin in `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cow/skin.json`).
  - Inferred: in the pack always two feet, as from Butchery's rabbit; in the mod's own data as often as in vanilla (mirrors the same `jei/carcasses.json`, and vanilla's loot table of the rabbit).
  - Inferred: the loot of Butchery's three cuts is spread over two, with the same sums (mirrors the same `jei/carcasses.json`).
  - Inferred: in the mod's own data the front gives a bone too, so that no click gives nothing (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/sheep/cut_2.json`).
  - Inferred: the tables are named `front` and `rear` (mirrors "Cuts of the chicken and rabbit" above).
  - Inferred: the pack has no table for the hide (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/sheep/wool.json`: what is vanilla stays the mod's).
  - Inferred: the look `coat` has no `part` and stays to the last cut, as the paws keep their fur (mirrors the mod's README: a `part` only where all that shows the look goes with it).
  - Inferred: the tooltip lines read `Brown fur`, and `Killer bunny` (mirrors `Red wool` in `mod-src/carcasses/src/main/resources/assets/carcasses/lang/en_us.json`).
  - Inferred: the killer bunny has no loot, shape or eyes of its own (mirrors "Rare looks" above, and vanilla's loot).
  - Inferred: `#carcasses:rabbit` holds only `minecraft:rabbit` (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/tags/entity_types/sheep.json`).
  - Inferred: the unreleased changelog lines now name the rabbit too (mirrors step 6).
- 2026-12-31: Step 8, the chicken. It is the first bird, so the [style guide](../../mod-src/carcasses/STYLE.md#birds) now has tested rules for those, which replace the provisional ones on half open wings and a limp neck. What it gives is in the [feature doc](../features/carcasses.md#pack-data):
  - Inferred: it is as large as the living adult (mirrors `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json`, `pig.json`, `sheep.json` and `rabbit.json`).
  - Inferred: one plain box for each section of the feathers (mirrors `rabbit.json` there, and "the wool in the back should be smoother" in step 6 above).
  - Inferred: the wings are folded in both poses, unlike the style guide's provisional rule (mirrors the living chicken in vanilla's model; an open wing looked like a loose plate).
  - Inferred: it has a short tail, though vanilla's chicken has none (mirrors `mod-src/carcasses/STYLE.md`: "A tail if a real animal has one").
  - Inferred: the feathers are the part `skin` (mirrors `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassLayout.java`, which knows only that name for what lies over the meat).
  - Inferred: the parts are named `right_wing`, `right_leg` and so on (mirrors `mod-src/carcasses/tools/fit_layout.py`, which looks for limbs that end in `leg` or `wing`).
  - Inferred: it is plucked with the skinning knife, or with shears in the mod's own data (mirrors `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`, and the skin in `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/rabbit.json`).
  - Inferred: plucking takes one click, not Butchery's four (mirrors every other cut of ours, and "Cuts of the chicken and rabbit" above).
  - Inferred: chicken 1 in the front and 0-1 in the rear (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/rabbit/` the other way round, within the 1 to 2 decided above); the breast has the most meat.
  - Inferred: in the pack 4 feathers, more with Looting (mirrors the same `jei/carcasses.json`, and the skin in `datapacks/winterheart_carcasses/data/carcasses/loot_tables/cow/skin.json`).
  - Inferred: in the mod's own data 1-2 feathers, more with Looting (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cow/skin.json`, where vanilla's 0-2 leather became 1-2).
  - Inferred: always a wishbone (mirrors the same `jei/carcasses.json`; `Wishbone Chance` in `config/Butchery.toml` is about Butchery's own carcass).
  - Inferred: the loot of Butchery's three cuts is spread over two, with the same sums (mirrors `datapacks/winterheart_carcasses/data/carcasses/loot_tables/rabbit/`).
  - Inferred: in the mod's own data the rear gives a bone, so that no click gives nothing (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/rabbit/front.json`).
  - Inferred: `hitbox` 12 x 7 lying and 8 x 12 hanging, about the trunk and head (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/rabbit.json`).
  - Inferred: `#carcasses:chicken` holds only `minecraft:chicken`, and the name is "Chicken Carcass" (mirrors the rabbit's).
  - Inferred: a plucked one says `Partly butchered`, not `Plucked`, as its head is always gone too (mirrors the skinned sheep).
  - Inferred: it has its true size in an inventory slot (mirrors the decision of that time on the rabbit in a slot, since replaced).
  - Inferred: the unreleased changelog lines now name the chicken too (mirrors step 7).
- 2026-12-31: Step 10, the polar bear. It is the first species with extra blocks and the first body wider than 13 pixels, so the [style guide](../../mod-src/carcasses/STYLE.md#large-bodies) now has tested rules for those. What it gives is in the [feature doc](../features/carcasses.md#pack-data):
  - Inferred: it is as large as the living adult, which the game draws at 1.2 (mirrors `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/cow.json` and the others there, and "Full size" above).
  - Inferred: `hitbox` 16 x 16 x 40 lying and 16 x 32 hanging, about the trunk (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/cow.json`).
  - Inferred: the parts, cuts, order, tools and stack size of the cow (mirrors the same file).
  - Inferred: bear meat 1-3, 1-3 and 2-3 in the three cuts (mirrors Butchery's bear in `mod-src/winterheart_butchery/src/main/resources/assets/winterheart_butchery/jei/carcasses.json`, raised to the 4 decided above; the last cut has the most, as in `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cow/cut_3.json`).
  - Inferred: the rest of the pack's loot is what Butchery's bear gives, with more skins by Looting (mirrors the same `jei/carcasses.json`, and `datapacks/winterheart_carcasses/data/carcasses/loot_tables/cow/skin.json`). It has no hooves.
  - Inferred: `replaces` is cod, salmon and their cooked forms (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/carcasses/rabbit.json`, which replaces all that vanilla's rabbit drops).
  - Inferred: in the mod's own data the skin gives 1-3 leather and the head a bone (mirrors `mod-src/carcasses/src/main/resources/data/carcasses/loot_tables/cow/`, with the number of Butchery's bear skins).
  - Inferred: `#carcasses:polar_bear` holds only `minecraft:polar_bear`, and the name is "Polar Bear Carcass" (mirrors the chicken's).
  - Inferred: hide and meat are separate elements (mirrors `mod-src/carcasses/src/main/resources/assets/carcasses/carcasses/rabbit.json`).
  - Inferred: three sections and no ridge on the back (mirrors "the wool in the back should be smoother" in step 6 above).
  - Inferred: a stub of a tail (mirrors the one vanilla paints on the living bear).
  - Inferred: `preview_layout.py` refuses `ends` other than `top` and `bottom` (mirrors `ends()` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassLayout.java`).
  - Inferred: the unreleased changelog lines now name the polar bear too (mirrors step 8).
- 2026-12-31: Steps 11 and 13, all animals together and the docs. Results are in the [feature doc](../features/carcasses.md#changes). The text of the Butchering page changed in a commit of its own. Only the user's look at every species and stage in the game is left. Inferred on the way:
  - Inferred: the guide names two IDs, not a tag (mirrors `salt` in `datapacks/winterheart_guides/data/winterheart/guides/guides.json`, which lists its blocks).
  - Inferred: the guide editor's `tools/guide_editor/registry_ids.json` is renewed in the guide's commit (mirrors commit `0617f17`).
  - Inferred: the frame time is measured with the go/no-go's cow scene in it, and only differences within a round count (mirrors the table of the go/no-go in `docs/features/carcasses.md`).
  - Inferred: "good enough" is up to 2 ms for 50 carcasses, or no more than 50 living cows cost (mirrors `docs/todo/general-in-house-butchering.md`, Notes, step 4).
  - Inferred: the graphics chip gets constant work between the measured frames, as its clock otherwise probably spoils the comparison (nothing to mirror; the first run without it is in the feature doc too).
  - Inferred: the pack's changelog has one line for each thing a player notices, in place of one long line (mirrors rule 6 in `AGENTS.md`).
  - Inferred: the user's look happens in `saves/Carcass Test`, in creative mode, with functions from a datapack that only that throwaway world has (mirrors the go/no-go session, which used ready-made rows).
- 2026-12-31: The user went through all 31 checks in game. Three things were wrong and are now steps of their own: Carry On always shows a cow, carcasses are too small in the inventory, and the rabbit's face. "everything else works". Holding poses, which the user wants later, are in [carcasses-holding-poses](carcasses-holding-poses.md).
- 2026-12-31: Step 14, the carcass in Carry On's hands. Cause, fix and results are in the [feature doc](../features/carcasses.md#drawing). Size and place stayed; they belong to [carcasses-holding-poses](carcasses-holding-poses.md):
  - Inferred: Carry On's classes are used directly, and only if the mod is loaded (mirrors `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarryOnSupport.java`, and `Carcasses.java` there).
  - Inferred: a half-bled carcass is shown as not bled while carried (mirrors `toItem` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/CarcassState.java`).
  - Inferred: it is drawn lying, also when lifted from a hook (mirrors `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassItemRenderer.java`, and `carcasses:carcass[pose]` in `config/carryon-common.toml`).
  - Inferred: size and place stay as Carry On gives them (mirrors every other block it carries).
  - Inferred: a line in the pack's changelog, though the fault was never released (mirrors rule 6 in `AGENTS.md`).
- 2026-12-31: Step 15, the size in an inventory slot. The user chose the size (see Decisions). How it works and the results are in the [feature doc](../features/carcasses.md#drawing):
  - Inferred: the view turns by 20 degrees, from 215 to 235, as a long animal is foreshortened and so gets larger. It was in the pictures the user picked from (mirrors nothing in the repo; a vanilla block has 225).
  - Inferred: a slot's 16 pixels are the limit, and nothing reaches over the edge (mirrors vanilla's `assets/minecraft/models/block/block.json`, whose block is 15.7 pixels high in a slot).
  - Inferred: a cut carcass keeps the size and place of the whole one, so nothing jumps or grows at a cut (mirrors `bounds()` in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/client/CarcassMesh.java`, by which it was centred before).
  - Inferred: angle and overall size stay in the item's model (mirrors `mod-src/carcasses/src/main/resources/assets/carcasses/models/item/carcass.json`, which has them for every other way to show the item).
- 2027-01-01: Step 16, the rabbit's face. The user chose the version (see Decisions). Cause, measures and results are in the [feature doc](../features/carcasses.md#changes):
  - Inferred: nose and eyes have the living rabbit's size in texels (mirrors `mod-src/carcasses/STYLE.md`: "The hide is the mob's own texture, with texels as large as on the living mob").
  - Inferred: the nose sits 0.14 lower than on the living one, so that no part of a shut eye is beside it (mirrors the user's "on the same vertical level" above).
  - Inferred: the lids have the coat's darkest plain texel, not a colour of ours (mirrors the sheep's nose in `mod-src/carcasses/STYLE.md`: a colour "that every pack keeps in one place").
  - Inferred: the killer bunny has wider lids and slits of its own, by its coat (mirrors `when` with `coat=black` in `mod-src/carcasses/README.md`). Its eyes stay closed, as decided.
  - Inferred: `--check` allows hide of 0.6 by the size of the layout's own texels (mostly under 0.8 pixels) and by whole texels, not by species (mirrors `hide` and `slice`, which it already reads in `mod-src/carcasses/tools/preview_layout.py`).
  - Inferred: no changelog line, as no line says anything about the face and the rabbit isn't released (mirrors the pig's shorter neck).
