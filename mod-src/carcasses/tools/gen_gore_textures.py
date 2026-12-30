#!/usr/bin/env python3
"""Writes the gore texture that every carcass shares: a 128x64 atlas, one texel per model pixel.

The places of the tiles are written next to it, in gore.json, which the mod reads, and a small meat texture for break
particles in textures/block/carcass.png. Run from anywhere:

    python3 tools/gen_gore_textures.py [folder to write to, instead of the mod's textures]

Same output on every run (fixed seeds). Standard library only.
"""
import json
import math
import random
import struct
import sys
import zlib
from pathlib import Path

TEXTURES = Path(__file__).resolve().parent.parent / "src/main/resources/assets/carcasses/textures"
WIDTH, HEIGHT = 128, 64

# Dark to light. Meat sits between a wet corpse's red and a dry maroon.
MEAT = [(70, 13, 15), (88, 18, 18), (107, 25, 23), (125, 33, 29), (141, 45, 38)]
SEAM = [(48, 8, 12), (58, 10, 13)]
DEEP = [(24, 5, 8), (35, 7, 10), (48, 10, 13)]
THIN_FAT = [(146, 78, 66), (164, 100, 84), (180, 122, 102)]     # fat or membrane with meat showing through
FAT = [(192, 160, 132), (208, 181, 151), (222, 200, 172), (231, 214, 190)]
BONE = [(160, 134, 110), (188, 165, 137), (207, 188, 160), (221, 206, 182)]
RAW_BONE = [(142, 72, 60), (172, 108, 90)]
TENDON = [(176, 134, 120), (196, 160, 144), (210, 182, 166)]
MUZZLE = [(66, 56, 58), (86, 74, 75), (104, 90, 90)]
TONGUE = [(122, 74, 84), (146, 92, 100), (164, 110, 114)]
ROPE = [(104, 82, 50), (134, 108, 68), (160, 132, 86)]
BLOOD = [(62, 6, 8), (84, 9, 10)]


class Noise:
    """Smooth value noise from 0 to 1; `wrap` makes x repeat."""

    def __init__(self, seed, wrap=None):
        self.seed, self.wrap = seed, wrap

    def _at(self, x, y):
        return random.Random(f"{self.seed}/{x % self.wrap if self.wrap else x}/{y}").random()

    def __call__(self, x, y):
        x0, y0 = math.floor(x), math.floor(y)
        fx, fy = (t * t * (3 - 2 * t) for t in (x - x0, y - y0))
        top = self._at(x0, y0) * (1 - fx) + self._at(x0 + 1, y0) * fx
        low = self._at(x0, y0 + 1) * (1 - fx) + self._at(x0 + 1, y0 + 1) * fx
        return top * (1 - fy) + low * fy


def pick(colours, value):
    return colours[max(0, min(len(colours) - 1, int(value * len(colours))))]


def stretch(value, gain=1.7):
    """Smooth noise bunches around the middle; spread it over all the colours."""
    return 0.5 + (value - 0.5) * gain


class Tile:
    """Texels nobody painted stay transparent, which is how fat, scraps and torn edges get an irregular outline."""

    def __init__(self, name, x, y, width, height, seed, box=None):
        self.name, self.x, self.y, self.width, self.height, self.box = name, x, y, width, height, box
        self.rng = random.Random(seed)
        self.seed = seed
        self.pixels = [[None] * width for _ in range(height)]

    def put(self, x, y, colour):
        if 0 <= x < self.width and 0 <= y < self.height:
            self.pixels[y][x] = colour

    def cells(self):
        return ((x, y) for y in range(self.height) for x in range(self.width))

    def clusters(self, colours, cell=(3, 2), weights=None, keep=lambda x, y: True):
        """Blocky mottling: every texel takes the tone of the nearest scattered seed."""
        cw, ch = cell
        seeds = []
        for gy in range(-1, self.height // ch + 2):
            for gx in range(-1, self.width // cw + 2):
                tone = self.rng.choices(colours, weights)[0]
                seeds.append((gx * cw + self.rng.random() * cw, gy * ch + self.rng.random() * ch, tone))
        for x, y in self.cells():
            if keep(x, y):
                near = min(seeds, key=lambda s: ((s[0] - x) / cw) ** 2 + ((s[1] - y) / ch) ** 2)
                self.put(x, y, near[2])
        return self


def skinned_body(cap=False):
    """A skinned trunk, painted all the way round and unwrapped like a mob's body: 12 wide, 18 long, 10 deep.

    Round the body, `spine` is how far a texel is from the middle of the back: under 6 is the back, 6 to 16 a flank and
    over 16 the belly. `y` runs from the neck to the rump. The two flanks differ.
    """
    w, h, d = 12, 18, 10
    around = 2 * (w + d)
    t = Tile("fat_cap" if cap else "skinned_body", 64 if cap else 0, 36 if cap else 0, around, h + d, 11, (w, h, d))
    edge, holes, grain, tone = (Noise(f"body{i}", wrap) for i, wrap in ((1, 11), (2, 22), (3, None), (4, 11)))
    for x in range(around):
        spine = abs((x + 0.5 - 38 + 22) % around - 22)
        side = 1 if 16 <= x < 38 else -1
        for y in range(h):
            back = y / (h - 1)                              # 0 at the neck, 1 at the rump
            # Muscle: long fibres that fan out from the spine, steeper over the ribs than over the loin.
            slope = 0.9 - 0.7 * back
            along, across = spine + y * slope, y - spine * slope
            value = 0.42 * grain(along / 7 + 40 * side, across / 1.5) + 0.58 * tone(x / 4, y / 5)
            colour = pick(MEAT, stretch(value, 1.8))
            # Gaps between the muscles: behind the shoulder, along the loin, in front of the haunch.
            seams = (y - 5.6 - 0.32 * (spine - 7) * (1 if side > 0 else 0.8), y - 12.6 + 0.42 * (spine - 7),
                     spine - 8.4 - 1.6 * math.sin(y / 3.1 + side))
            for i, seam in enumerate(seams):
                if abs(seam) < 0.5 and spine > 5 and (i < 2 or y > 6) and holes(x / 2, y / 2 + 9 * i) > 0.3:
                    colour = pick(SEAM, holes(x, y))
                elif 0.5 <= seam < 1.5 and 6 < spine < 17 and holes(x / 2 + 5, y / 2 + 9 * i) > 0.7:
                    colour = pick(THIN_FAT, holes(x, y + 30))
            # The fat cap: thick on the loin and rump, thin on the shoulder, fraying out down the flanks.
            depth = 4.4 + 4.2 * back - 1.6 * max(0, back - 0.8) * 5
            fat = 0.9 - spine / depth + 1.2 * (edge(x / 4, y / 3.2) - 0.5) + 1.5 * min(0.1, holes(x / 2.3 + 9, y / 2.7) - 0.45)
            # Where the knife went too deep: windows of meat in the cap.
            for at_x, at_y, wide, long in ((40.6, 8.6, 1.5, 2.3), (35.2, 12.6, 2.1, 1.4), (39.5, 15.2, 1.7, 1.2)):
                near = ((x - at_x) / wide) ** 2 + ((y - at_y) / long) ** 2
                fat = min(fat, 0.1 + 0.3 * near + 0.3 * (holes(x / 1.4, y / 1.4 + 50) - 0.5))
            # Loose fat in the flank fold and at the brisket.
            for at_spine, at_y, wide, long in ((15.5, 13.6, 4.2, 2.6), (19.5, 5.2, 2.6, 2.2)):
                near = ((spine - at_spine - 0.6 * side) / wide) ** 2 + ((y - at_y - 0.7 * side) / long) ** 2
                fat = max(fat, 0.66 * (1 - near) + 0.5 * (holes(x / 1.7, y / 1.7) - 0.45))
            if fat > 0.4:
                colour = pick(THIN_FAT[2:] + FAT, stretch(0.45 * fat + 0.55 * tone(x / 1.8, y / 2.2), 1.6))
            elif fat > 0.2:
                colour = pick(THIN_FAT, (fat - 0.2) * 5)
            elif spine > 16.5 and holes(x / 2.4, y / 3) > 0.52:   # membrane over the belly
                colour = pick(THIN_FAT, 0.9 * holes(x / 1.5 + 3, y / 2))
            if spine > 21 and holes(x, y / 1.5) > 0.3:            # the white line along the belly
                colour = pick(TENDON, holes(x + 7, y))
            t.put(x, d + y, colour)
            if cap and fat <= 0.52:
                t.put(x, d + y, None)
    for x in range(0 if cap else d, 0 if cap else d + 2 * w):                                 # ends of the box, mostly hidden
        for y in range(d):
            t.put(x, y, pick(MEAT, stretch(tone(x / 2 + 20, y / 2))))
    return t


def fat_cap():
    """Only the thick fat of the skinned body, to be drawn just above it, so that its edge has depth."""
    return skinned_body(cap=True)


def skinned_leg():
    """A skinned leg, unwrapped: 4 wide, 12 long, 4 deep. Muscle bellies above, white tendon towards the hoof."""
    t = Tile("skinned_leg", 44, 0, 16, 16, 14, (4, 12, 4))
    grain, holes = Noise("leg1", 8), Noise("leg2", 16)
    for x in range(16):
        for y in range(12):
            value = 0.7 * grain(x / 2, y / 5) + 0.3 * holes(x, y / 2)
            colour = pick(MEAT, stretch(value, 1.9))
            if y < 8 and abs((x + 0.7 * math.sin(y / 2)) % 5 - 2) < 0.5 and holes(x / 2, y / 2) > 0.4:
                colour = pick(SEAM, holes(x, y))
            tendon = (y - 6.2) / 3 + 1.5 * (holes(x / 1.4, y / 3 + 9) - 0.5)
            if tendon > 0.75:
                colour = pick(TENDON, holes(x, y + 7))
            elif tendon > 0.5:
                colour = pick(THIN_FAT, holes(x, y + 7))
            elif holes(x / 2.5 + 3, y / 2.5 + 20) > 0.72:         # a patch of fat left on the muscle
                colour = pick(THIN_FAT + FAT[:2], holes(x / 1.5, y / 1.5 + 40))
            t.put(x, 4 + y, colour)
    for x in range(4, 12):
        for y in range(4):
            t.put(x, y, pick(MEAT, stretch(grain(x / 1.5, y / 1.5 + 30))))
    return t


def ring(t, wide, high):
    """How far inside an oval each texel is: 1 in the middle, 0 at its edge."""
    cx, cy = (t.width - 1) / 2, (t.height - 1) / 2
    return {(x, y): 1 - math.hypot((x - cx) / wide, (y - cy) / high) for x, y in t.cells()}


def cut_torso():
    """The trunk cut across, back at the top: fat rim, muscle beside the spine, vertebra. The hollow is a hole."""
    t = Tile("cut_torso", 80, 0, 12, 10, 21).clusters(MEAT[1:], (2, 2))
    for x, y in t.cells():
        side = min(x, 11 - x)
        if side == 0 and y in (0, 9):
            t.put(x, y, None)                                      # the corners are cut off, like the body's
        elif y == 0 or (side + y == 1) or (side < 3 and y == 1 and t.rng.random() < 0.6):
            t.put(x, y, t.rng.choice(FAT))
        elif side == 0:
            t.put(x, y, t.rng.choice(FAT[:2] + THIN_FAT if y < 6 else THIN_FAT[:2] + MEAT[1:3]))
        elif y == 9:
            t.put(x, y, t.rng.choice(THIN_FAT + FAT[:1]))
        elif (y in (5, 6, 7) and side >= 2) or (y == 8 and side >= 3) or (y == 4 and 2 < side < 4):
            t.put(x, y, None)
    for x, y in ((2, 4), (9, 4), (1, 7), (10, 6), (4, 8), (8, 8), (3, 4)):
        t.put(x, y, t.rng.choice(TENDON[:2]))                      # the lining of the hollow
    for x, y in ((5, 1), (6, 1), (5, 2), (6, 2), (5, 3), (6, 3)):
        t.put(x, y, t.rng.choice(BONE[1:]))
    t.put(4, 3, BONE[1])
    t.put(7, 3, BONE[0])
    t.put(6, 2, RAW_BONE[0])                                       # marrow
    t.put(5, 4, BONE[0])
    t.put(6, 4, RAW_BONE[1])
    return t


def cut_neck():
    """Severed neck: ragged rim, wet muscle, vertebra towards the back and the open windpipe below it."""
    t = Tile("cut_neck", 92, 0, 8, 8, 22).clusters(MEAT[1:], (2, 2))
    for x, y in t.cells():
        side = min(x, 7 - x, y, 7 - y)
        if side == 0:
            t.put(x, y, t.rng.choice(FAT[:3] if y < 3 else THIN_FAT + FAT[:1] + MEAT[1:3]))
    for x, y in ((3, 1), (4, 1), (2, 2), (3, 2), (4, 2), (5, 2), (3, 3), (4, 3)):
        t.put(x, y, t.rng.choice(BONE[1:]))
    t.put(3, 2, RAW_BONE[0])
    t.put(4, 2, DEEP[2])
    for x, y in ((3, 5), (4, 5)):
        t.put(x, y, DEEP[0])
    for x, y in ((2, 5), (5, 5), (3, 6), (4, 6), (3, 4)):
        t.put(x, y, t.rng.choice(TENDON))
    return t


def cut_limb():
    """Where a leg came off: a ragged round of meat with the joint in it."""
    t = Tile("cut_limb", 100, 0, 6, 6, 23).clusters(MEAT[1:], (2, 2))
    for x, y in t.cells():
        side = min(x, 5 - x), min(y, 5 - y)
        if side == (0, 0):
            t.put(x, y, None)
        elif 0 in side:
            t.put(x, y, t.rng.choice(THIN_FAT + FAT[:2] + MEAT[2:4]))
    for x, y in ((2, 2), (3, 2), (2, 3), (3, 3)):
        t.put(x, y, t.rng.choice(BONE[1:]))
    t.put(3, 3, RAW_BONE[1])
    return t


def scrap(name, x, y, width, height, seed, cover):
    """Meat left between the ribs: fibres and membrane with holes and a torn outline."""
    t = Tile(name, x, y, width, height, seed)
    holes, grain = Noise(f"{name}1"), Noise(f"{name}2")
    for px, py in t.cells():
        edge = min((px + 0.5) / 3, (width - px - 0.5) / 3, (py + 0.5) / 1.2, (height - py - 0.5) / 1.2, 1)
        value = holes(px / 2.6, py / 1.8)
        if value * 0.75 + edge * 0.35 > 1 - cover:
            meat = grain((px + py) / 3.5, (py - px) / 1.2)
            thin = holes(px / 1.6 + 30, py / 1.6)
            t.put(px, py, pick(THIN_FAT, meat) if thin > 0.64 else pick(MEAT[:4], stretch(meat)))
    return t


def rib_meat():
    return scrap("rib_meat", 60, 0, 18, 7, 24, 0.66)


def rib_scraps():
    return scrap("rib_scraps", 60, 7, 18, 7, 25, 0.44)


def cavity():
    """Inside of the chest and belly: near black, with the ribs faintly showing through the lining."""
    t = Tile("cavity", 80, 10, 16, 16, 31).clusters(DEEP, (3, 3))
    for x, y in t.cells():
        if y % 4 == 1 and t.rng.random() < 0.7:
            t.put(x, y, t.rng.choice([(66, 18, 20), (78, 26, 26)]))
    return t


def hollow():
    return Tile("hollow", 96, 10, 16, 16, 32).clusters(DEEP, (3, 3))


def flesh():
    t = Tile("flesh", 112, 10, 16, 16, 33).clusters(MEAT, (2, 2), (2, 4, 4, 2, 1))
    for _ in range(9):
        x, y = t.rng.randrange(16), t.rng.randrange(16)
        t.put(x, y, t.rng.choice(THIN_FAT))
        t.put(x + 1, y, t.rng.choice(THIN_FAT[:2]))
    return t


def bone():
    t = Tile("bone", 0, 32, 16, 16, 34).clusters(BONE, (3, 3), (1, 3, 5, 3))
    for _ in range(14):
        x, y = t.rng.randrange(16), t.rng.randrange(16)
        t.put(x, y, t.rng.choice(RAW_BONE + BONE[:1]))
    return t


def rib():
    """A rib along its length, spine end first: raw where the meat was pulled off, gristle at the breastbone."""
    t = Tile("rib", 16, 32, 18, 4, 35).clusters(BONE[1:], (4, 2), (2, 4, 3))
    for x, y in t.cells():
        raw = 0.5 if x < 2 else 0.12
        if t.rng.random() < raw:
            t.put(x, y, t.rng.choice(RAW_BONE + THIN_FAT[:1]))
        elif x > 13:
            t.put(x, y, t.rng.choice(TENDON[1:] + BONE[2:3]))
    return t


def fat():
    return Tile("fat", 48, 32, 16, 16, 36).clusters(FAT + THIN_FAT[2:], (3, 3), (2, 4, 4, 1, 1))


def muzzle():
    """Bare nose, 6x4: nostrils in the lower corners, dry and dull."""
    t = Tile("muzzle", 0, 48, 6, 4, 41).clusters(MUZZLE, (2, 2))
    for x in (1, 4):
        t.put(x, 1, (30, 24, 26))
        t.put(x, 2, (30, 24, 26))
    return t


def tongue():
    return Tile("tongue", 8, 48, 8, 8, 42).clusters(TONGUE, (2, 3))


def eye():
    """A dead eye under its lid, 3x2, nose side first: shadow, then a clouded white with no pupil, and a wet rim."""
    t = Tile("eye", 16, 48, 3, 2, 43)
    for y, row in enumerate((((26, 18, 19), (34, 25, 26), (26, 18, 19)), ((70, 40, 40), (158, 154, 148), (112, 106, 102)))):
        for x, colour in enumerate(row):
            t.put(x, y, colour)
    return t


def rope():
    t = Tile("rope", 24, 48, 8, 8, 44)
    for x, y in t.cells():
        t.put(x, y, ROPE[(x + y) % 3])
    return t


def blood():
    return Tile("blood", 32, 48, 16, 16, 45).clusters(BLOOD, (2, 4))


def dried_blood():
    """Runs of dried blood from a wound at the top, thinning out downwards."""
    t = Tile("dried_blood", 48, 48, 12, 12, 46)
    lengths = (3, 4, 4, 6, 7, 11, 9, 5, 5, 4, 8, 3)
    for x, length in enumerate(lengths):
        for y in range(length):
            t.put(x, y, t.rng.choice(BLOOD[:1] * 2 + BLOOD[1:]))
    return t


TILES = [skinned_body, fat_cap, skinned_leg, rib_meat, rib_scraps, cut_torso, cut_neck, cut_limb, cavity, hollow, flesh, bone,
         rib, fat, muzzle, tongue, eye, rope, blood, dried_blood]


def png(pixels):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    raw = b"".join(b"\x00" + bytes(channel for pixel in row for channel in pixel) for row in pixels)
    header = struct.pack(">IIBBBBB", len(pixels[0]), len(pixels), 8, 6, 0, 0, 0)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)
    print("wrote", path)


def listed(places):
    return ",\n".join(f'    "{name}": {json.dumps(place)}' for name, place in places.items())


def main():
    textures = Path(sys.argv[1]) if len(sys.argv) > 1 else TEXTURES
    atlas = [[(0, 0, 0, 0)] * WIDTH for _ in range(HEIGHT)]
    taken, tiles, unwraps = {}, {}, {}
    for make in TILES:
        tile = make()
        if tile.box:
            unwraps[tile.name] = [tile.x, tile.y, *tile.box]
        else:
            tiles[tile.name] = [tile.x, tile.y, tile.width, tile.height]
        for x, y in tile.cells():
            at = tile.x + x, tile.y + y
            if at in taken:
                raise SystemExit(f"{tile.name} overlaps {taken[at]}")
            taken[at] = tile.name
            if tile.pixels[y][x]:
                atlas[at[1]][at[0]] = (*tile.pixels[y][x], 255)
    write(textures / "entity/gore.png", png(atlas))
    write(textures / "entity/gore.json", (f'{{\n  "size": [{WIDTH}, {HEIGHT}],\n  "unwraps": {{\n{listed(unwraps)}\n  }},\n'
                                          f'  "tiles": {{\n{listed(tiles)}\n  }}\n}}\n').encode())
    write(textures / "block/carcass.png", png([[(*colour, 255) for colour in row] for row in flesh().pixels]))


if __name__ == "__main__":
    main()
