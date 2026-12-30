# Carcasses

Animals leave carcasses that can be hung, bled and cut up for their meat.

Forge 1.20.1 mod by soldierdonkey2.

## What it does

This is an early prototype. It adds one block and item, `carcasses:carcass`: a cow carcass, lying or hanging, drawn whole, bled out and at each stage of being cut up. There is no gameplay yet, so it can only be had with commands:

```
/give @p carcasses:carcass
/setblock ~ ~ ~ carcasses:carcass[facing=north,pose=hanging]{Drained:1b,Removed:["head","skin"]}
```

The carcass wears whichever cow texture is loaded, at any resolution, as long as it keeps vanilla's layout.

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
| `when` | All must hold: a part name (there), `!part` (gone), `drained`, `!drained`, `lying`, `hanging` |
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
