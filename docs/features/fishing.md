# fishing

Fishing rods catch the real fish swimming in the water. `winterheart_fishing` is our Forge 1.20.1 port of Simple Fishing Overhaul 1.1.0 (pajic, MIT), which only ships for Fabric and NeoForge 26.x. Fish No Stuck fixes fish freezing in place (MC-182763).

## Files

- `mod-src/winterheart_fishing/`: the mod (Java, Gradle, mixins; own README/CHANGELOG). Package `io.github.soldierdonkey2.winterheart_fishing`.
- `.../Config.java`: reads the settings JSON, with the items in `catchItems`, on load and `/reload`.
- `.../fishing/`: `FishingSession` (per-bobber logic), `FishingLoot`, `FishingParticles`, `FishingUtil`, `FishState`/`FishAccess`/`HookAccess`, `FishEvents` (goals, drops, reload listener), `goal/{GetLuredGoal,GetCaughtGoal}`.
- `.../cast/CastCharging.java`: hold to charge a cast.
- `.../client/ClientSetup.java`: casting bar overlay.
- `.../mixin/`: `FishingHook`, `AbstractFish`, `FishMoveControl`, `RandomStrollGoal`, `FollowFlockLeaderGoal`; `client/` holds the two casting animations.
- `mod-src/winterheart_fishing/src/main/resources/assets/winterheart_fishing/textures/gui/cast_bar_{background,progress}.png`: from the original.
- `mod-src/winterheart_fishing/src/main/resources/META-INF/LICENSE-simple-fishing-overhaul`: the original's license, shipped in the jar.
- `mods/winterheart_fishing-1.0.0.jar`: built jar (tracked).
- `datapacks/winterheart_fishing/`: `data/winterheart/fishing/config.json`, README, CHANGELOG, `pack.properties`.
- `mods/fishnostuck-mc1.20.1-v1.0.3-forge.jar`: Fish No Stuck 1.0.3 (third-party, listed in `mods.json`, no config).

## How it works

1. Each server tick a bobber floats, the mixin runs `FishingSession.tickCatching` around vanilla's `FishingHook#catchingFish`. When it lands, and then every `intrigueRerollInterval` ticks, fish in the intrigue area may become interested (`FishState.hook`).
2. Vanilla's lure timer only runs while an `AbstractFish` is within `catchRadius`. When it ends, one fish is picked (closer and interested ones are favoured). `GetLuredGoal` swims it to the bobber, and the session holds vanilla's approach timer until it arrives.
3. On the bite `GetCaughtGoal` pins the fish under the bobber. Reeling in during the bite removes it and gives its `catchItems` item (our own [carcass](carcasses.md) for cod, salmon and pufferfish), or its entity loot table if it has no entry, such as a tropical fish. With `junkAndTreasure` on, the non-`#minecraft:fishes` items from vanilla's fishing roll come with it. Only a caught fish gives XP.
4. Casting: right-click starts a use of up to 60 ticks; releasing (or a full charge) calls the rod's `use`, scales the bobber's velocity and sets a 30-tick cooldown. Reeling in is instant.
5. Killing a fish: `fishDropNoLoot` cancels `LivingDropsEvent`, so it leaves nothing. With that off it leaves vanilla's loot, but still no carcass: `datapacks/winterheart_carcasses/` empties the entity tags by which [carcasses](carcasses.md#drops-of-the-animal) would give ours, and Butchery's own switches for the three are off in `config/Butchery.toml`. Those only stop the drop: Butchery's fish carcasses can still be laid down and cut up ([carcasses](carcasses.md#gotchas)).

Fish with an empty loot table, a custom name or (with `protectReleasedFish`) from a bucket are never caught. Rods extending `FishingRodItem` work. The spawn cabin's rod is in a barrel in `Spawn_v2.3.schem` (see [structures](structures.md)).

## Config / tunables

All in `datapacks/winterheart_fishing/data/winterheart/fishing/config.json`. Defaults are the original's, except for `catchItems` and `junkAndTreasure`, which are ours.

| Key | Default | Effect |
| --- | --- | --- |
| `catchRadius` | 2 | Blocks around the bobber where a fish counts as catchable |
| `intrigueChance` | 0.33 | Chance a fish gets interested; Lure raises it up to 2x |
| `intrigueRadius`, `intrigueDepth` | 3, 9 | Area where fish can get interested |
| `lureBonusMultiplier` | 1.67 | Lure III radius multiplier (depth uses twice this) |
| `intrigueRerollInterval`, `intrigueRerollChanceMultiplier` | 40, 0.25 | Repeat rolls while floating |
| `minInterestTicks`, `maxInterestTicks`, `boredTicks` | 400, 800, 600 | How long interest and boredom last |
| `intriguedFishWeight` | 3 | Preference for interested fish |
| `maxApproachTicks`, `arrivalDistance` | 200, 1.5 | Approach time limit and bite distance |
| `minRelureTicks`, `maxRelureTicks` | 20, 60 | Wait after a failed approach |
| `castCharging`, `minCastDistanceMultiplier`, `maxCastDistanceMultiplier` | true, 0.25, 1.75 | Cast charging and its velocity range |
| `fishDropNoLoot` | true | Killed fish drop nothing. Off: vanilla's loot, and no carcass |
| `catchItems` | cod, salmon, pufferfish carcasses (empty if unset) | Entity id → item a catch gives, with optional NBT ([format](#catch-items)) |
| `junkAndTreasure` | false | Junk and treasure can come with a catch |
| `allowFishingWithoutFish` | false | Junk and treasure from water without fish (needs `junkAndTreasure` too) |
| `protectReleasedFish` | true | Bucket-released fish can't be caught |
| `castBar`, `firstPersonAnimation`, `thirdPersonAnimation` | true | Casting visuals |

### Catch items

The three fish give `carcasses:carcass` with the species in its data:

```json
"minecraft:cod": "carcasses:carcass{BlockEntityTag:{Species:'carcasses:cod',id:'carcasses:carcass'}}"
```

The `id` is the block entity's, which the game adds to every carcass that was killed, broken, picked or taken from the creative tab. The carcass works without it, but then it doesn't stack with those ([why](carcasses.md#block-item-and-saved-data)).

An entry of `catchItems` is an item ID with optional NBT, as in `/give`, without a count: `"minecraft:cod": "minecraft:cod"` or `"minecraft:cod": "minecraft:stick{display:{Name:'\"Fish\"'}}"`. Vanilla's own `ItemParser` reads it, when a world loads and on `/reload`. Each catch gives one item, with its own copy of the NBT.

- **Bad entries:** an unknown item, also one of a mod that isn't there, broken NBT, an empty text, a tag or anything after the item. Each logs one warning per load, `[Fishing] catchItems: <fish> gives its loot table, as its entry "..." can't be read: <why>`, and that fish gives its loot table. The other entries still work.
- **Not noticed:** NBT that is well formed but means nothing to the item, such as a misspelt species, and an unknown fish on the left.
- **A file that can't be read at all** logs an error, and the values from before stay, as with every other key.

## Changes

- 2027-01-01: Removed `fishDropNoCarcass` and `ButcheryCarcassMixin`, which kept Butchery's carcasses away from killed fish. Its switches `Cod`, `Salmon` and `Pufferfish` do that, and the emptied entity tags of `datapacks/winterheart_carcasses/` keep ours away. A `config.json` that still has the key works: the game ignores it, without a warning. Killed fish leave nothing, as before. The build passed. Kills with `fishDropNoLoot` on and off, and catches with and without the rod, are in [carcasses](carcasses.md#changes), 2027-01-01. Headless load of the shipped jar (`--world "Carcass Test"`): passed, joined in 26 s, `[Fishing] config loaded`, 56 `ERROR` lines as before, none from the mod.
- 2027-01-01: Butchery's `Cod`, `Salmon` and `Pufferfish` are off. This doc said that they also control placing and cutting up its carcasses, from a reading of the code; in the game they don't. Killed fish leave nothing, as before. Tests in [carcasses](carcasses.md#changes).
- 2027-01-01: Catching a cod, salmon or pufferfish gives our own carcass instead of Butchery's. Carcasses of Butchery's that players already have stay as they are. A catch counts as before for everything else: one experience orb, the sanity that `sanitydim` gives for fishing, and no `fish_caught` statistic or Fishy Business advancement, which want a raw fish and still come with a tropical one. Tested in the hidden client at 20 ticks a second, with the same probe. With the mod's own code for reeling in: 43 catches of each of the three fish gave one carcass each, with experience and no other item; they flew to the player and stacked to 16, also with one from the creative tab and with one that was laid down, broken and picked up again. 20 tropical fish gave their own item. One of each, caught, laid down and cut to the end, gave the loot of [carcasses](carcasses.md). With a rod and the use key, from the cast to reeling in, in a small glass tank with five fish: each of the three and a tropical fish bit by itself after 120 to 630 ticks and ended in the inventory (the tropical fish on the second try: the first time it was reeled in but didn't reach the inventory). 35 of each fish killed, by a player, burning, from a bucket or by nobody, left nothing. Headless load: the run in the entry below. **Not tested:** how casting and reeling in feel with a real mouse, and how the carcass looks as it flies up.
- 2027-01-01: `catchItems` takes an item with NBT, as in `/give`, for the carcasses of [carcasses](carcasses.md), which are one item for all animals. Entries are now read once per load instead of at each catch, so a bad one warns right after `/reload`. Plain IDs work as before. The build passed. The loader, run outside the game on 9 good and 14 bad entries and 4 unreadable files, read each as described above. In the hidden client at 20 ticks a second, with a temporary probe mod (since removed) that reels a biting fish in with the mod's own code, and test datapacks over ours: after `/reload` with an unknown mod's item, broken NBT and an empty text, each logged one warning and 20 catches of each fish gave raw fish, while a fourth, good entry gave its item; plain IDs (`minecraft:stick`, `butchery:salmon_carcass`) gave their items; with `junkAndTreasure` on, junk came along; a broken file logged one error and kept the values. Headless load of the shipped jar (`--world "Carcass Test"`): passed, joined in 27 s, `[Fishing] config loaded`, 56 `ERROR` lines as before, none from the mod. **Not tested:** the mod without `carcasses`, and a dedicated server.
- 2026-11-29: Checked against Butchery 5.3.1. In game on a copy of `New World`, with a temporary probe mod, since removed: three each of cod, salmon and pufferfish killed by a player dropped no carcass, while a killed cow dropped one. **Not tested:** catching a fish with a rod.
- 2026-11-26: Junk and treasure no longer come with a catch (new `junkAndTreasure` key, off). Tested headlessly on a copy of `New World` with a temporary probe (removed from the shipped jar): 40 cod catches dropped exactly 40 `butchery:cod_carcass` and nothing else. Final load of the shipped jar: joined in 30 s, 58 `ERROR` lines, none from the mod.
- 2026-11-26: Killed fish no longer drop Butchery carcasses (`fishDropNoCarcass`), and catching a cod, salmon or pufferfish gives its carcass (`catchItems`). Tested headlessly on a copy of `New World` with a temporary probe (removed from the shipped jar): catches gave `butchery:cod_carcass` (plus junk, `minecraft:leather`), `butchery:salmon_carcass`, `butchery:pufferfish` and `minecraft:tropical_fish`; nine killed cod, salmon and pufferfish left no item. Final load of the shipped jar: joined in 31 s, 58 `ERROR` lines, none from the mod. **Not tested:** placing and butchering a caught carcass.
- 2026-11-26: Added `winterheart_fishing` 1.0.0 and its datapack. Left out the original's netherite fishing rod (this pack blacklists netherite items), painting and config screen. Tested headlessly on a copy of `New World` with a temporary probe command (removed from the shipped jar) that ticked a bobber and a cod by hand in a glass tank: no bite in 4000 ticks in empty water or with a bucket cod; three wild cod bit (after 170 to 780 ticks), each gave 1 cod and 1 XP orb and was removed; a killed cod dropped only `butchery:cod_carcass`; a 1-tick charge cast at speed 0.32 and a full one at 2.04. Final load of the shipped jar: joined in 29 s, `[Fishing] config loaded`, no `ERROR` line from the fishing mods. **Not tested:** playing it with real input, the casting bar and animations on screen, Lure, `allowFishingWithoutFish`.
- 2026-11-26: Replaced Aquaculture 2.5.7, Aquaculture Delight 1.1.1 and Stardew Fishing 3.7 with Fish No Stuck 1.0.3. Removed their configs, the Neptunium rule in `config/item_obliterator.json5`, the minigame key in `config/defaultoptions/keybindings.txt`, their IDs in `tools/guide_editor/registry_ids.json` (edited by hand, not re-dumped) and their blocks in the schematics. Blacklisted Display Delight's `displaydelight:acd_*` display items, which it still registers without Aquaculture Delight and which have no textures. Headless load of a throwaway copy of `New World` reset to uninitialized, so the starter structure generated: pass, joined in 50 s; `data get block -8 66 20` showed the barrel with `minecraft:fishing_rod`; no `ERROR` line names the removed mods or Fish No Stuck. The `displaydelight:acd_*` blacklist line was added after that run; a second headless load passed (30 s, config read, 58 `ERROR` lines, the same count as earlier runs). Not tested: fishing itself, fish behaviour, loading a world that already holds removed items. Simple Fishing Overhaul was requested too, but it has no 1.20.1 Forge build.

## Gotchas

- **Ice between the bobber and the player holds a catch back.** The item flies low over the water, as in vanilla, hits the side of the ice and sinks beside it. It isn't lost, unless it lies there for the five minutes that any item lasts: it floats up again, and standing at the edge picks it up, within about 8 seconds in water 3 blocks deep. Calculated, not seen in the game: deeper water takes longer, about 10 seconds at 5 blocks and up to 21 at 8 or more, and a player who stands a little to the side of the hole can draw the item up under the ice, where it is out of reach until the ice is broken. Through a hole of one block, all 8 catches from 3 and 4 blocks away stayed in the hole ([tests](carcasses.md#changes), 2027-01-01). Water in this pack freezes within minutes, unless there is light beside it. The user chose to leave it so (2027-01-01), over throwing the item higher beside ice and putting it straight into the inventory.
- **A cast close to the player takes longer to get a bite,** as vanilla's fish swim away from a player within 8 blocks. In a pond of 5 x 7 blocks with ten fish, a bite took 150 to 2954 ticks with the bobber 4 blocks away (8 bites), and 167 to 611 with it 6 to 7 blocks away (18 bites).
- Existing worlds lose every Aquaculture, Aquaculture Delight and Stardew Fishing item, block and entity. Their first load also logs one `Tried to load unrecognized recipe` error per unlocked recipe.
- `./fetch.sh --generate` keeps the Fish No Stuck entry, which was written into `mods.json` by hand with its CurseForge IDs; the CurseForge app does not know the jar was added.
- The starter structure is placed only when a world is created, so existing worlds don't get the barrel.
- Other mods that redirect the same calls in `FishingHook` would conflict (`defaultRequire` 1 makes it crash on load).
