# Carcasses

Animals leave carcasses that can be hung, bled and cut up for their meat.

Forge 1.20.1 mod by soldierdonkey2.

## What it does

This is an early prototype with one animal. An adult cow leaves a carcass in place of its beef and leather. It is one block and item, `carcasses:carcass`, drawn whole, bled out and at each stage of being cut up. Lay it on the ground, or hang it by clicking the underside or side of a chain with it; it needs two free blocks below. Then:

1. Click it with an axe to bleed it. That takes 45 seconds and only works while it hangs. Progress is saved.
2. Cut it up, hanging or on the ground: the head with an axe, the skin with shears, then three cuts of meat with an axe. Each click gives loot, and Looting works.

At any stage a carcass can be broken and gives itself back as it is. One taken down half-bled starts again. To get one with commands:

```
/give @p carcasses:carcass
/setblock ~ ~ ~ carcasses:carcass[facing=north,pose=hanging]{Drained:1b,Removed:["head","skin"]}
```

The carcass wears whichever cow texture is loaded, at any resolution, as long as it keeps vanilla's layout.

**With Butchery installed**, turn off its own cow carcass (`Cow Carcass = false` in `config/Butchery.toml`). Otherwise a cow leaves both, and Butchery deletes beef and leather lying nearby.

## Configuration

Everything is in datapack files, read again on `/reload`. To change one, put a file with the same path in a datapack. It replaces the whole file.

### Species files

`data/<namespace>/carcasses/<path>.json` holds the rules of the species `<namespace>:<path>`, and its look is in a [layout file](#drawing-carcasses) with the same name. [cow.json](src/main/resources/data/carcasses/carcasses/cow.json) is the example to copy.

| Key | Meaning | When missing |
| --- | --- | --- |
| `entity` | The entity that leaves it: an ID, or a `#tag` | the file is rejected |
| `replaces` | Items taken out of the animal's drops: IDs or `#tags` | nothing is taken out |
| `stack_size` | Carcasses in a stack, 8 to 16 | 16 |
| `hitbox` | `[width, height]` in pixels for `lying` and `hanging`, each 1 to 16. A lying one stands on the bottom of the block, a hanging one hangs from the top. Without `hanging`, it can't be hung | `lying` is `[16, 12]` |
| `bleeding` | `tool_tags`, `seconds`, and the `wound` it drips from. Needs a `hanging` hitbox, or the file is rejected | it can be cut at once |
| `cuts` | The list of cuts, for both poses. Use `lying` and `hanging` lists instead to make them differ | the file is rejected |

Each click with the right tool makes one cut. If several are possible, a random one is made.

| Key of a cut | Meaning | When missing |
| --- | --- | --- |
| `parts` | The parts it takes, as named in the layout. Every part is in exactly one cut | the file is rejected |
| `after` | Parts that must be gone first | none |
| `tool_tags` | Item tags; a tool in any of them works | the file is rejected |
| `loot_table` | Rolled once for the cut | the file is rejected |
| `wound` | Where the blood sprays from, for `lying` and `hanging` | the middle of the hitbox |

A wound is `[x, y, z]` in pixels from the bottom centre of the block, for a carcass that faces north, with y up. It has to follow the pose in the layout file by hand.

A mistake in a file is logged as an error, and only that species is left out.

### Effects

The sounds and blood of all species are in `data/carcasses/carcass_effects/default.json`.

| Key | Meaning |
| --- | --- |
| `hang_sounds`, `bleed_sounds`, `cut_sounds` | Lists of `sound`, `volume` and `pitch` (both default to 1) |
| `cut_spray` | List of bursts from the wound: `particle`, `count`, `spread` in blocks, `speed` |
| `bleed_drip` | The same keys, sent every `interval_ticks` with a `chance` of 0 to 1 |

A `particle` is written as in the `/particle` command, options included. A sound or particle that doesn't exist, such as one of a mod that isn't installed, is left out with a warning.

### Tags

| Tag | What it holds |
| --- | --- |
| `carcasses:cow` (entity types) | The animals that leave a cow carcass |
| `carcasses:cleavers` (items) | Axes, and `#forge:cleaver` and `#c:cleaver` |
| `carcasses:skinning_knives` (items) | Shears, and `#forge:tools/knives`, `#forge:skinning_knives` and `#c:skinning_knives` |
| `carcasses:hanging_supports` (blocks) | Chains, and Butchery's hook and rope if it is installed |

## Requirements

- Minecraft **1.20.1**
- Forge **47.x** or newer 1.20.1 builds

## For developers

### Building

Requires JDK 17 (or 21 to run Gradle 8.8).

```
./gradlew build
```

The reobfuscated jar is written to `build/libs/`. In a checkout at `mod-src/carcasses/` inside a modpack instance, it is also copied into the instance's `mods/` folder, replacing any older `carcasses-*.jar`.

### Drawing carcasses

A carcass is drawn from a layout file in a resource pack, `assets/<namespace>/carcasses/<path>.json` for the species `<namespace>:<path>`. Press F3+T to reload it. `cow.json` is the example to copy.

Everything is in pixels, 16 to a block. In the animal's own space, x points to its left, y along the spine from neck to tail and z from belly to back. A pose puts that in the block: the origin is the bottom centre, x and y are flipped (so y points down), and -z is the side the carcass faces.

| Key | Meaning |
| --- | --- |
| `texture`, `texture_size` | The mob's texture, and the size its coordinates are given in |
| `parts` | The parts that can be cut off. `skin` turns the hide into meat |
| `unwraps` | `[u, v, width, height, depth]` of each box in the mob's texture, laid out as in vanilla |
| `joints` | A tree: `at` in the space of the `parent` (optional) |
| `poses` | `lying`, and `hanging` if it can hang. `root` places the animal (`at`, `turn`), `turns` and `shifts` bend and move joints |
| `elements` | What to draw, below |

Turns are degrees about x, then y, then z.

| Element key | Meaning |
| --- | --- |
| `joint`, `box` | The joint it hangs on, and two corners in that joint's space |
| `path`, `size` | Instead of `box`: a bar through a list of points, `size` thick across x and y. Ribs are made of these |
| `part` | Drawn only while this part is there |
| `when` | All must hold: a part name (there), `!part` (gone), `drained` (also while bleeding), `!drained`, `lying`, `hanging` |
| `hide`, `slice` | Paints it from an unwrap of the mob's texture, using this piece of it (two corners, default all) |
| `ends` | Other places in the mob's texture for the `top` and `bottom` faces, each `[u1, v1, u2, v2]`. Needed when a box is cut into pieces: without it, every piece of a leg ends in the hoof's sole. Not used once it turns to meat |
| `meat` | Paints it from an unwrap in `gore.json` once the skin is gone. With `hide`, the same `slice` is used, scaled to the size of the painted animal. Without `hide`, it is drawn only when skinned |
| `inset` | How much slimmer it gets in x and z when it turns to meat |
| `tile`, `stretch` | Paints it with a tile from `gore.json`: one texel per pixel, or with `stretch` the whole tile on each face |
| `omit` | Faces left out: `front` (-z), `back`, `right` (-x), `left`, `top` (-y), `bottom` |
| `mirror`, `repeat` | Also draws it with x negated; `[count, dx, dy, dz]` draws copies |

A mistake in a file is logged as an error that names the element, and only that species isn't drawn.

The meat, fat, bone and blood in `textures/entity/gore.png` are shared by all species and generated. Two tools help, and need no game:

```
python3 tools/gen_gore_textures.py                   # writes gore.png, gore.json and the particle texture
python3 tools/preview_layout.py cow.png sheet.png    # draws every stage; needs numpy and Pillow
```

`cow.png` is the mob's texture, from the game or a resource pack. `preview_layout.py --help` lists the options. It does the same maths as `CarcassLayout.java`, so change both together.

### Publishing to CurseForge

```
CURSEFORGE_TOKEN=your-token ./gradlew publishCurseForge
```

Set `curseforge_project_id` in `gradle.properties` first and bump `mod_version`. **Never commit the API token.** Release notes come from `CHANGELOG.md`.

## Credits and license

Made by **soldierdonkey2**. License: **[MIT](LICENSE)**.
