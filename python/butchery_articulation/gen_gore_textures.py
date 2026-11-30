#!/usr/bin/env python3
"""Writes the textures of winterheart_extra_gore: the 64x64 gore atlas, in 16x16 tiles, and the corpse editor's icon.

The tile positions must match the `Gore` enum in the mod. Run from the instance root:

    python3 python/butchery_articulation/gen_gore_textures.py

The output is the same on every run (fixed seeds), so only a change here changes the PNG. Standard library only.
"""
import math
import random
import struct
import zlib
from pathlib import Path

OUTPUT = Path("mod-src/winterheart_extra_gore/src/main/resources/assets/winterheart_extra_gore/textures/entity/gore.png")
ICON = OUTPUT.parent.parent / "item" / "corpse_editor.png"
SIZE = 64
TILE = 16


def noise(seed, cell):
    """Smooth value noise over a tile, 0..1, with features about `cell` texels wide."""
    rng = random.Random(seed)
    steps = TILE // cell + 2
    grid = [[rng.random() for _ in range(steps)] for _ in range(steps)]

    def sample(x, y):
        gx, gy = x / cell, y / cell
        ix, iy = int(gx), int(gy)
        fx, fy = gx - ix, gy - iy
        top = grid[iy][ix] * (1 - fx) + grid[iy][ix + 1] * fx
        bottom = grid[iy + 1][ix] * (1 - fx) + grid[iy + 1][ix + 1] * fx
        return top * (1 - fy) + bottom * fy

    return sample


def ramp(colours, value):
    """The colour at `value` (0..1) along a list of colours, stepped so it stays pixelated."""
    index = min(len(colours) - 1, max(0, int(value * len(colours))))
    return colours[index]


def surface(seed, colours, cell=4, grain=0.35, stripes=0.0, slant=(1.0, 0.35)):
    """A mottled surface; `stripes` adds fibres running across the slant direction."""
    coarse, fine = noise(seed, cell), noise(seed + 1, 1)

    def at(x, y):
        value = coarse(x, y) * (1 - grain) + fine(x, y) * grain
        if stripes:
            wave = math.sin((x * slant[1] + y * slant[0]) * 1.9 + coarse(x, y) * 3)
            value += wave * stripes
        return ramp(colours, value)

    return at


def specks(base, seed, colour, share):
    rng = random.Random(seed)
    chosen = {(rng.randrange(TILE), rng.randrange(TILE)) for _ in range(int(TILE * TILE * share))}
    return lambda x, y: colour if (x, y) in chosen else base(x, y)


def veins(base, seed, colour, count):
    rng = random.Random(seed)
    cells = set()
    for _ in range(count):
        x, y = rng.randrange(TILE), 0
        while y < TILE:
            cells.add((x % TILE, y))
            if rng.random() < 0.5:
                x += rng.choice((-1, 1))
                cells.add((x % TILE, y))
            y += 1
    return lambda x, y: colour if (x, y) in cells else base(x, y)


def rings(layers, seed):
    """Concentric square rings from the edge inwards: [(width, painter), ...]; the last painter fills the middle."""
    wobble = noise(seed, 3)

    def at(x, y):
        edge = min(x, y, TILE - 1 - x, TILE - 1 - y) + (wobble(x, y) - 0.5) * 2.2
        depth = 0
        for width, painter in layers[:-1]:
            depth += width
            if edge < depth:
                return painter(x, y)
        return layers[-1][1](x, y)

    return at


FLESH = [(78, 8, 10), (104, 14, 14), (128, 20, 18), (150, 30, 24), (168, 46, 36)]
DARK = [(28, 2, 4), (42, 4, 7), (56, 7, 10), (70, 10, 13), (88, 15, 16)]
FAT = [(176, 140, 82), (204, 170, 104), (222, 192, 128)]
BONE = [(168, 150, 120), (196, 180, 148), (214, 200, 170), (230, 218, 192)]
SKIN_EDGE = [(96, 14, 14), (122, 24, 20)]

flesh = specks(surface(11, FLESH, cell=4, stripes=0.16), 12, (52, 3, 6), 0.07)
muscle = veins(surface(21, FLESH, cell=3, stripes=0.22, slant=(0.3, 1.0)), 22, (190, 150, 130), 2)
bone = specks(specks(surface(31, BONE, cell=5), 32, (128, 34, 28), 0.08), 33, (150, 128, 98), 0.06)
marrow = rings([(3, surface(41, BONE, cell=2)), (2, surface(43, [(120, 40, 32), (150, 64, 48)], cell=2)),
                (0, surface(45, DARK, cell=2))], 46)

TILES = {
    # (column, row): painter
    (0, 0): flesh,
    (1, 0): rings([(2, surface(51, SKIN_EDGE, cell=2)), (2, surface(52, FAT, cell=2)), (4, muscle),
                   (0, surface(53, DARK, cell=3))], 54),
    (2, 0): bone,
    (3, 0): marrow,
    (0, 1): specks(surface(61, DARK, cell=4, stripes=0.12), 62, (110, 24, 22), 0.05),
    (1, 1): veins(surface(71, [(86, 6, 14), (110, 10, 20), (134, 18, 28), (156, 34, 40)], cell=4), 72,
                  (58, 14, 44), 4),
    (2, 1): specks(surface(81, [(98, 38, 20), (116, 48, 24), (134, 60, 30), (152, 74, 38)], cell=6, grain=0.2), 82,
                   (200, 132, 98), 0.05),
    (3, 1): veins(surface(91, [(158, 86, 82), (178, 102, 94), (196, 120, 106), (208, 136, 118)], cell=5), 92,
                  (134, 44, 50), 3),
    (0, 2): None,  # intestine, below
}


def intestine():
    """Pink tube with darker creases every few texels."""
    base = surface(101, [(172, 90, 92), (192, 108, 106), (208, 126, 120), (220, 144, 134)], cell=4, grain=0.25)
    crease = noise(102, 3)

    def at(x, y):
        phase = (x + int(crease(x, y) * 3)) % 4
        if phase == 0:
            return (128, 48, 56)
        if phase == 2 and y % 5 == 1:
            return (232, 168, 156)
        return base(x, y)

    return specks(at, 103, (120, 22, 26), 0.05)


TILES[(0, 2)] = intestine()


def editor_icon():
    """The corpse editor: a scalpel pointing up and to the right, its blade bloodied. Rows of characters."""
    rows = [
        "................",
        ".............oo.",
        "............owbo",
        "...........owbbo",
        "..........owbbo.",
        ".........owbbo..",
        "........owbbo...",
        ".......ommmo....",
        "......ohhmo.....",
        ".....ohgho......",
        "....ohghho......",
        "...ohghho.......",
        "..ohghho........",
        ".ohhhho.........",
        ".ohhoo..........",
        "..oo............",
    ]
    colours = {".": (0, 0, 0, 0), "o": (34, 30, 36, 255), "w": (236, 240, 244, 255), "b": (150, 24, 24, 255),
               "m": (140, 146, 156, 255), "h": (196, 170, 70, 255), "g": (120, 96, 36, 255)}
    return [[colours[c] for c in row] for row in rows]


def png(pixels):
    height, width = len(pixels), len(pixels[0])
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    raw = b"".join(b"\x00" + bytes(channel for pixel in row for channel in pixel) for row in pixels)
    header = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")


def main():
    pixels = [[(0, 0, 0, 0)] * SIZE for _ in range(SIZE)]
    for (column, row), painter in TILES.items():
        for y in range(TILE):
            for x in range(TILE):
                pixels[row * TILE + y][column * TILE + x] = (*painter(x, y), 255)
    for path, image in ((OUTPUT, pixels), (ICON, editor_icon())):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(png(image))
        print(f"wrote {path}")


if __name__ == "__main__":
    main()
