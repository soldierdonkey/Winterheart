# general-in-house-butchering

Replace Butchery (`butchery-5.3.1-forge-1.20.1.jar`) with our own butchering, inspired by it but limited to what the pack needs. The cow prototype is done and the user decided go. This file is the overview: decisions, order and history. The work is in the [todos](#todos) below.

- **Feature:** `general` (new feature: `carcasses`)
- **Added:** 2026-12-30
- **Progress:** 9/24 (keep in sync with the row in [../TODO.md](../TODO.md))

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
| Drops | Vanilla meat in varying amounts, plus our own items only where vanilla has none: fat, skins, blood, hooves, heads, human and bear meat, and one organ set shared by all species. The fish are an exception, with [fillets and meat of their own](carcasses-fish.md#decisions). The pack can swap in Farmer's Delight cuts through loot data. Distinct cuts per species come later |
| Carcass stack size | 8 to 16, configurable. The default of 16 is our pick within the user's range. Carcasses in different states don't stack together |
| Room to hang | Set for each species: two air blocks under the hook for the cow, others in the [feature doc](../features/carcasses.md#hanging). The hanging model stays within them |
| Beef from a cow | A fully cut cow gives 3 to 7 beef before Looting, about 5 on average |
| Breaking a carcass | At any stage it gives itself back as it is, with the parts already cut off still missing |
| Prototype bleeding | A hanging cow bleeds for 45 s with drips, and progress is saved. No blood fluid, grate or puddles until after a go |
| Repo | <https://github.com/soldierdonkey/carcasses>, public, mounted at `mod-src/carcasses/` as a submodule since the go |
| Art generators | In `mod-src/carcasses/tools/`, not `python/carcasses/`, so they move with the mod to its own repo, like `mod-src/seppuku/tools/`. The exception in `AGENTS.md` covers every mod that has, or is decided to get, its own repo, not only this one |
| License | MIT |
| Pack overrides | A new datapack, `datapacks/winterheart_carcasses/`. `datapacks/winterheart_butchery/` is deleted with Butchery |
| Other Butchery work | No new Butchery patches. The gore art redo is closed: [carcasses-humanoids](carcasses-humanoids.md) redraws the player corpse. The deer compat became [carcasses-deer](carcasses-deer.md) |
| Removing Butchery | After livestock, fish, humanoids and side systems are done, before the spawned hostiles, which have vanilla drops until their stage |

## Steps

### Cow prototype

Runs beside Butchery, on a copy of a world. It may use Butchery's hook, tools and drop items by ID or tag.

- [x] Create `mod-src/carcasses/` with `new-mod.sh` (not `--standalone` yet), with the MIT license
- [x] Draw a cow carcass, lying and hanging, from our own part layout and the loaded cow texture, with shared gore for every cut stage: head off, skinned, cut 1, cut 2
- [x] Make it playable: an adult cow drops the carcass in place of its beef and leather, and it can be placed, hung, bled and cut up for loot. Cuts and loot come from a data file, not cow-specific code. Turn off `Cow Carcass` in `config/Butchery.toml` for the test
- [x] Test it in a running game: the [go/no-go checks](#gono-go-checks), plus the headless load test
- [x] **Go/no-go:** the user looks at the prototype in game and decides. Use the [go/no-go session](#gono-go-session). On a no, follow [its steps](#on-a-no)

### After a go

- [x] Move `mod-src/carcasses/` to its own public repo and mount it as a submodule ([steps](../features/submodules.md#moving-another-mod-to-its-own-repo)). Ask the user first, as this pushes to GitHub
- [x] Split the rest into separate todos, below

### Todos

In this order. Tick one when its todo is closed.

- [x] `carcasses-model-style-guide`: [style guide](../../mod-src/carcasses/STYLE.md) for the models, so every species looks alike.
- [x] `carcasses-livestock`: pig, sheep, chicken, rabbit and polar bear.
- [ ] [carcasses-fish](carcasses-fish.md): cod, salmon and pufferfish, given by fishing.
- [ ] [carcasses-random-cut-order](carcasses-random-cut-order.md): random cutting order for animals.
- [ ] [carcasses-humanoids](carcasses-humanoids.md): player, zombie and villager; move the player corpse and its editor over.
- [ ] [carcasses-hook-and-tools](carcasses-hook-and-tools.md): hook, blood and grate, cleavers, skinning knives, hammers.
- [ ] [carcasses-processing](carcasses-processing.md): tanning, salt, fat, organs, meats and their recipes.
- [ ] [winterheart-core-sulfur](winterheart-core-sulfur.md): move it and its ore from Butchery into the core mod. Any time before Butchery is removed.
- [ ] [carcasses-jei-pages](carcasses-jei-pages.md): JEI pages for carcasses and processes.
- [ ] [carcasses-replace-butchery](carcasses-replace-butchery.md): move all `butchery:` IDs over and remove Butchery.
- [ ] [carcasses-hostiles](carcasses-hostiles.md): spawned hostiles, then two Gore Edition mobs. After the first release.
- [ ] [carcasses-meat-cuts](carcasses-meat-cuts.md): distinct meat cuts per species. After the first release.
- [ ] [carcasses-deer](carcasses-deer.md): add Deer Mod and make its deer a species. Any time after livestock.
- [ ] [carcasses-live-mob-models](carcasses-live-mob-models.md): restyle the living mobs to match their carcasses.
- [ ] [carcasses-holding-poses](carcasses-holding-poses.md): poses for holding and carrying a carcass.
- [ ] [carcasses-simple-graphics](carcasses-simple-graphics.md): setting for simple, boxy graphics. Optional.
- [ ] Close this todo: move the decisions that still matter into [carcasses](../features/carcasses.md)

## Go/no-go checks

1. The cow reads as a carcass, not as a posed living cow, in both poses and at every stage. This is the user's call.
2. It looks right beside Gore Edition's blood and the player corpse.
3. One adult cow gives one carcass and no beef or leather. A calf gives no carcass. Beef and leather already on the ground stay.
4. It bleeds only when hanging, and the bleed survives a reload.
5. Hanging and lying give the same loot.
6. State and looks survive a restart, in all four facings.
7. A second species would need a data file and a pose, not new logic. Say what the cow needed that breaks this.

## Go/no-go session

For the user, 10 to 15 minutes. Every command below was run as written, by a temporary probe that pressed the keys, in this world, which was then put back as it was. The world needs no probe.

**Start.** Open the pack as usual and load the world **Carcass Check**. It is a copy, and nothing in it matters. Type `/toggle_test` once: it stays noon and nothing spawns. Don't type it again unless you restart the game, as that turns it off. You are in creative, with a sword, a cleaver and a skinning knife in slots 1 to 3. If one is missing:

```
/give @s minecraft:iron_sword
/give @s butchery:iron_cleaver
/give @s butchery:iron_skinning_knife
```

The place is lit by invisible lights, because the pack is very dark outdoors even at noon. For more light: `/effect give @s minecraft:night_vision 600 0 true`. To end it: `/effect clear @s minecraft:night_vision`.

**1. Look (4 min).** In front of you, six stages lie in one row and hang in another, with signs. To their right are the player corpse, whole and cut, and a living cow.

- Does each one read as a dead animal, not a cow in an odd pose? All six stages, hanging and lying? (check 1)
- Do they fit beside the player corpse? (check 2)
- Walk past, circle them, step back to the fence. Does anything flicker, shimmer or vanish at the screen's edge?

**2. Kill two cows (2 min).** The pen and three free hooks are to the right of the living cow. Type:

```
/gamemode survival
/effect give @s minecraft:resistance 1200 4 true
```

The second keeps a fall or a mob from killing you, which would set off MineZero's rewind. It doesn't stop cold, but the place stays at about 19 degrees in test mode. Go into the pen through the gate and kill two cows with the sword.

- Each leaves one carcass, no beef or leather. Some fat from another mod is normal.
- Pick them up. With F5, does a carcass look right in the hand? In first person you may see nothing: in the test the pack didn't show a held stone block either.

For another cow, `/summon minecraft:cow 928 65 55 {PersistenceRequired:1b}` puts one in the pen. Spawn eggs don't work while the test mode is on.

**3. Hang and bleed (2 min).** Right-click a hook with a carcass. Then right-click the carcass with the cleaver, on its upper half: the lower half can't be clicked.

- You hear a chain, then a cut. Blood drips from the throat for 45 seconds. Does it look and sound right?
- Meanwhile lay the second carcass on the ground and click it with the cleaver. Nothing should happen.

**4. Cut it up (3 min).** When it has bled out: cleaver (head), knife (skin), then cleaver three times.

- One click, one cut. Is it clear when to use which tool? Do the sound, the blood and the flying loot feel right?
- Does the blood fit the carcass? (check 2)

**5. Lying (2 min).** Type the line below, lay the carcass down and cut it the same way. After the skin, break it by hand and place it again: it should be as you left it.

```
/give @s carcasses:carcass{BlockEntityTag:{Species:"carcasses:cow",Drained:1b}}
```

**6. Load again (1 min).** Leave one half-cut, save and quit to the title, and load the world again. It should be unchanged.

**Then decide: go or no-go.** Useful to note: what looks wrong and at which stage, sounds that are too loud or missing, and clicks that did nothing. Afterwards delete the world `saves/Carcass Check`.

What the tests showed, details in [carcasses](../features/carcasses.md#changes):

- Checks 3 to 6 passed: drops, bleeding, same loot in both poses, restart.
- Check 7 passed for a pig: data files, a layout and a pose, no Java. Sheep (wool), rabbits (coats) and player corpses (skins), all in the first release, still need Java; more under [Notes](#notes).
- 50 cut carcasses in view cost about 3.3 ms a frame, about as much as 50 living cows (3.9 ms); Butchery's carcasses almost nothing.
- The mod works alone, without Butchery, Gore Edition and the core mod.
- Not tested: a dedicated server, a second player, shaders, modded cows, how it sounds.

### On a no

At once, by hand: close the game, delete `mods/carcasses-1.0.0.jar`, and set `"Cow Carcass" = true` in `config/Butchery.toml`. Cows leave Butchery's carcass again. Our carcasses disappear from worlds that have them.

Then one commit, which hasn't been tried:

1. Remove `mod-src/carcasses/`, `mods/carcasses-1.0.0.jar`, `datapacks/winterheart_carcasses/`, `docs/features/carcasses.md`, the `!mods/carcasses-*.jar` line in `.gitignore`, `carcasses:carcass[pose]` in `config/carryon-common.toml` and the `carcasses` line in `CHANGELOG.md`. Set `Cow Carcass` as above.
2. Remove its rows and mentions from `README.md`, `docs/README.md`, `docs/feature-map.md`, `docs/data-map.md`, `docs/features/mod-configs.md` and `docs/features/carcass-butchering.md`.
3. Run `./fetch.sh --generate` and the headless load test.
4. Take `butchery-articulation-gore-art-redo` and `butchery-compat-deer-mod` (since closed and rewritten) off hold. Fix the links to this todo in [the probe mod todo](general-dev-probe-mod.md).
5. Close this todo as [README.md](README.md#finishing-a-todo) says, with the reason in the commit message. Git history keeps the prototype.

The generator exception in `AGENTS.md` stays: it covers every mod with its own repo.

## Files

Paths this todo is expected to touch (repo-relative, in backticks).

Prototype:

- `mod-src/carcasses/`, `.gitmodules`
- `datapacks/winterheart_carcasses/`
- `config/Butchery.toml`, `config/carryon-common.toml`
- `docs/features/carcasses.md`

Everything that names a `butchery:` ID: see [carcasses-replace-butchery](carcasses-replace-butchery.md#files). Each todo lists its own files.

## Open questions

- **Test the mod on a dedicated server?** Deferred, blocks no step. The pack is single player only ([singleplayer-only](../features/singleplayer-only.md)), and a test server needs the user to accept the Minecraft EULA. Options: (a) not at all; (b) now; (c) before the mod's first public release. Recommended: (c), as other people may put it on a server.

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
  - Inferred: `Cow Carcass = false` is committed, so until the go/no-go cows in the pack use the prototype (mirrors the step's own text). On a no, follow [these steps](#on-a-no); reverting `25ca429` isn't enough and doesn't apply cleanly, because it also changed the jar, which has changed again since
  - Inferred: the second block under a hook is checked only when hanging and stays usable (mirrors the blood grate in the Side systems row under [Decisions](#decisions))
  - Inferred: creative items go in a vanilla tab (mirrors `mod-src/winterheart_extra_gore/src/main/java/io/github/soldierdonkey2/winterheart_extra_gore/ModItems.java`)
  - Our own choices, with nothing to mirror: loot appears at the clicked spot, because inside the carcass it was flung up to 4 blocks away; Carry On lays a hanging carcass down (`config/carryon-common.toml`); a mooshroom keeps Butchery's carcass
- 2026-12-30: Go/no-go check 7, from the gameplay side. Another animal needs a layout, a species file, loot tables, an entity tag and a name, and no Java, except for these:
  - Drops that depend on the animal, such as a sheep's wool colour or the owner of a player's head: nothing about the individual is saved yet
  - A hitbox is at most one block, and two air blocks under a hook is a fixed number: too much for a chicken, too little for anything taller than the cow
  - Wound points are in the species file but follow the pose in the layout, so moving the pose means updating them by hand
  - Already covered by the format: no hanging or no bleeding (fish), different cuts in each pose, and a random order
- 2026-12-30: Step 4, results of the go/no-go checks on the committed jar. Numbers and methods are in [carcasses](../features/carcasses.md#changes):
  - 1 and 2: not decided, they are the user's. Screenshots of all stages, and of both poses beside a cut player corpse and fresh blood, are ready
  - 3: passed. 90 adult cows killed in seven ways left 1 carcass each and no beef or leather; 10 calves left nothing; beef and leather on the ground stayed
  - 4: passed. A lying one doesn't start; a hanging one took 45 s; the count went on after a restart
  - 5: passed in step 3 with 300 cows; the loot code is unchanged. One cow in each pose, from the kill to the last cut, agreed
  - 6: passed. 28 carcasses in four facings had the same data and looked the same after a restart
  - 7: passed for a pig, below
- 2026-12-30: Go/no-go check 7, tried with a pig (not kept): a species file, five loot tables, an entity tag, a layout, a name, and no Java. The jar was the committed one.
  - Kept from the cow: the cuts with their order and tools, bleeding time, stack size, all gore tiles, 4 of the 16 joint turns lying and 13 hanging. The skinned painting fitted the smaller body
  - Changed by hand: nearly every box in the layout (scaled by three factors, one each for body, legs and tail), the head and snout, the root of both poses, two rounds of poses, and all 11 wound points
  - So a new animal is mostly layout work. A script that scales the cow's layout did most of it, and working out wound points from the layout would remove the rest of the hand work
  - The exceptions in the two notes above on check 7 stay: wool, coats and players' skins, drops that depend on the individual, and the fixed one-block hitbox and two blocks of room. The hitbox can be set smaller in the species file since step 3
- 2026-12-30: Step 4, decided without asking, so check them:
  - Inferred: the leftover fix came first, so the tests are of the final jar (mirrors `docs/features/carcasses.md`, "on the committed jar")
  - Inferred: a species that bleeds but can't hang is an error that skips it, not a warning (mirrors the other checks in `mod-src/carcasses/src/main/java/io/github/soldierdonkey2/carcasses/Species.java`)
  - Inferred: the mod alone ran in a second game folder through `RUN_PACK_GAME_DIR`, so no jar in `mods/` was touched (mirrors `docs/features/run-pack.md`)
  - Inferred: the user's world is a fresh copy of `New World` (mirrors the throwaway copies in `docs/features/run-pack.md`)
  - Inferred: the checklist is kept in this file (mirrors `docs/todo/README.md`)
  - Inferred: the pig isn't committed, although it works towards "Other livestock" (mirrors the scope of the prototype under [Steps](#steps))
  - Our own choice, with nothing to mirror: up to 2 ms a frame for 50 carcasses, or no more than 50 living cows cost, counts as fine; above 4 ms as a problem. The pack's 70 fps limit leaves 14 ms a frame
- 2026-12-30: Go/no-go: the user decided **go**, and asked to move `carcasses` to its own repo.
- 2026-12-30: Split the remaining steps into one todo each. The user added three: the style guide, restyling the living mobs to match, and an optional setting for simple graphics.
