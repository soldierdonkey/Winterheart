#!/usr/bin/env python3
"""Draws a carcass layout without the game: every stage from several angles, on one sheet.

    python3 tools/preview_layout.py <hide.png> <sheet.png> [--layout cow.json] [--stages 0,3,head+middle]
        [--size 320] [--views lying:180:-30,hanging:180:-5] [--floor]

hide.png is the mob's texture, from the vanilla jar or a resource pack. A stage is a number from 0 (fresh) to 5
(cut 2), or the removed parts joined with "+". A view is pose:yaw:pitch, where yaw 180 looks at the side the carcass
faces. --floor lists the lying elements that sink into the floor.

The maths matches CarcassMesh.java, and the light is close to the game's, but the game decides how it looks.
Needs numpy and Pillow.
"""
import argparse
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/carcasses"
FACES = ("front", "back", "right", "left", "top", "bottom")
NORMAL = {"front": (0, 0, -1), "back": (0, 0, 1), "right": (-1, 0, 0), "left": (1, 0, 0), "top": (0, -1, 0),
          "bottom": (0, 1, 0)}
TO_BLOCK = np.array([-1, -1, 1])
FORE = ["head", "skin", "shoulder", "right_foreleg", "left_foreleg"]
STAGES = [("fresh", [], False), ("drained", [], True), ("head off", FORE[:1], True), ("skinned", FORE[:2], True),
          ("cut 1", FORE, True), ("cut 2", FORE + ["middle"], True)]
SKY, FLOOR, GROUT = (112, 128, 140), (122, 118, 110, 255), (100, 97, 90, 255)


def rotation(turn):
    """Degrees about x, then y, then z."""
    x, y, z = (math.radians(a) for a in turn)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return (np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
            @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]))


def frames(layout, pose):
    """Where each joint ends up: a rotation and an offset."""
    pose = layout["poses"][pose]
    done = {}

    def frame(name):
        if name not in done:
            joint = layout["joints"][name]
            at = np.array(joint["at"], float) + np.array(pose.get("shifts", {}).get(name, [0, 0, 0]), float)
            if "parent" in joint:
                turned, moved = frame(joint["parent"])
            else:
                turned, moved = rotation(pose["root"]["turn"]), np.array(pose["root"]["at"], float)
            done[name] = turned @ rotation(pose["turns"].get(name, [0, 0, 0])), turned @ at + moved
        return done[name]

    for name in layout["joints"]:
        frame(name)
    return done


def corners(box, face):
    """Top left, bottom left, bottom right, top right as the texture sees them."""
    x0, y0, z0, x1, y1, z1 = box
    return {"front": [(x0, y0, z0), (x0, y1, z0), (x1, y1, z0), (x1, y0, z0)],
            "back": [(x1, y0, z1), (x1, y1, z1), (x0, y1, z1), (x0, y0, z1)],
            "right": [(x0, y0, z1), (x0, y1, z1), (x0, y1, z0), (x0, y0, z0)],
            "left": [(x1, y0, z0), (x1, y1, z0), (x1, y1, z1), (x1, y0, z1)],
            "top": [(x0, y0, z1), (x0, y0, z0), (x1, y0, z0), (x1, y0, z1)],
            "bottom": [(x0, y1, z1), (x0, y1, z0), (x1, y1, z0), (x1, y1, z1)]}[face]


def unwrap_uv(unwrap, box, face):
    """Texture rectangle of a face of a box cut out of an unwrapped one, vanilla style."""
    u, v, w, h, d = unwrap
    x0, y0, z0, x1, y1, z1 = box
    return {"front": (u + d + x0, v + d + y0, u + d + x1, v + d + y1),
            "back": (u + 2 * d + 2 * w - x1, v + d + y0, u + 2 * d + 2 * w - x0, v + d + y1),
            "right": (u + d - z1, v + d + y0, u + d - z0, v + d + y1),
            "left": (u + d + w + z0, v + d + y0, u + d + w + z1, v + d + y1),
            "top": (u + d + x0, v + d - z1, u + d + x1, v + d - z0),
            "bottom": (u + d + w + x0, v + d - z1, u + d + w + x1, v + d - z0)}[face]


def tile_uv(tile, box, face, stretch):
    x, y, w, h = tile
    if stretch:
        return x, y, x + w, y + h
    x0, y0, z0, x1, y1, z1 = box
    a0, a1, b0, b1 = {"front": (x0, x1, y0, y1), "back": (-x1, -x0, y0, y1), "right": (-z1, -z0, y0, y1),
                      "left": (z0, z1, y0, y1), "top": (x0, x1, -z1, -z0), "bottom": (x0, x1, -z1, -z0)}[face]

    def fit(low, high, size):
        length = min(size, high - low)
        start = (low + 8) % (size - length) if size - length > 1e-3 else 0
        return start, start + length

    (u0, u1), (v0, v1) = fit(a0, a1, w), fit(b0, b1, h)
    return x + u0, y + v0, x + u1, y + v1


def shown(element, removed, drained, pose):
    if element.get("part") in removed or ("meat" in element and "hide" not in element and "skin" not in removed):
        return False
    for condition in element.get("when", []):
        key = condition.lstrip("!")
        holds = drained if key == "drained" else pose == key if key in ("lying", "hanging") else key not in removed
        if holds == condition.startswith("!"):
            return False
    return True


def boxes(layout, gore, element, skinned):
    """The boxes an element draws: (box, turn, centre, faces, texture rectangle of a face, texture)."""
    omit = element.get("omit", [])
    if "path" in element:
        points = [np.array(p, float) for p in element["path"]]
        width, height = (size / 2 for size in element["size"])
        tile = gore["tiles"][element["tile"]]
        lengths = [np.linalg.norm(b - a) for a, b in zip(points, points[1:])]
        run, total, lap = 0, sum(lengths), min(width, 0.3)
        for i, (a, b, length) in enumerate(zip(points, points[1:], lengths)):
            dx, dy, dz = (b - a) / length
            turn = rotation([math.degrees(math.asin(-dy)), math.degrees(math.atan2(dx, dz)), 0])
            box = np.array([-width, -height, -length / 2 - lap, width, height, length / 2 + lap])
            texture = box + np.array([0, 0, run + length / 2] * 2)
            span = tile[0] + tile[2] * run / total, tile[0] + tile[2] * (run + length) / total
            skip = {"front"} if i else set()
            skip |= {"back"} if i < len(lengths) - 1 else set()

            def uv(face, texture=texture, span=span):
                if element.get("stretch") and face in ("right", "left"):
                    ends = span if face == "left" else span[::-1]
                    return ends[0], tile[1], ends[1], tile[1] + tile[3]
                return tile_uv(tile, texture, face, False)

            yield box, turn, (a + b) / 2, [f for f in FACES if f not in omit and f not in skip], uv, "gore"
            run += length
        return
    box = np.array(element["box"], float)
    if "hide" in element:
        unwrap, texture = layout["unwraps"][element["hide"]], "hide"
        piece = element.get("slice", [0, 0, 0, *unwrap[2:]])
        if skinned and "meat" in element:
            meat, texture = gore["unwraps"][element["meat"]], "gore"
            piece = [s * meat[2 + i % 3] / unwrap[2 + i % 3] for i, s in enumerate(piece)]
            unwrap = meat
            inset = element.get("inset", 0)
            box += np.array([inset, 0, inset, -inset, 0, -inset])
        ends = element.get("ends", {}) if texture == "hide" else {}
        uv = lambda face: ends.get(face) or unwrap_uv(unwrap, piece, face)
    elif "meat" in element:
        unwrap, texture = gore["unwraps"][element["meat"]], "gore"
        uv = lambda face: unwrap_uv(unwrap, element.get("slice", [0, 0, 0, *unwrap[2:]]), face)
    else:
        tile, texture = gore["tiles"][element["tile"]], "gore"
        uv = lambda face: tile_uv(tile, box, face, element.get("stretch", False))
    yield box, np.eye(3), np.zeros(3), [f for f in FACES if f not in omit], uv, texture


def quads(layout, gore, pose, removed, drained):
    """Every quad in block space, in pixels: corners, normal, texture rectangle, texture, element number."""
    joints = frames(layout, pose)
    for number, element in enumerate(layout["elements"]):
        if not shown(element, removed, drained, pose):
            continue
        count, *step = element.get("repeat", [1, 0, 0, 0])
        turned, moved = joints[element["joint"]]
        for box, turn, centre, faces, uv, texture in boxes(layout, gore, element, "skin" in removed):
            for copy in range(count):
                for mirrored in (False, True) if element.get("mirror") else (False,):
                    for face in faces:
                        at = np.array(corners(box, face), float) @ turn.T + centre + np.array(step, float) * copy
                        normal = turn @ np.array(NORMAL[face], float)
                        if mirrored:
                            at[:, 0] *= -1
                            normal[0] *= -1
                        yield ((at @ turned.T + moved) * TO_BLOCK, (turned @ normal) * TO_BLOCK, uv(face), texture,
                               number)


LIGHTS = [np.array(v) / np.linalg.norm(v) for v in ([0.2, 1, -0.7], [-0.2, 1, 0.7])]


def draw(faces, textures, yaw, pitch, size, scale, centre, floor):
    image = np.full((size, size, 3), SKY, np.uint8)
    depth = np.full((size, size), 1e9)
    view = rotation([-pitch, 0, 0]) @ rotation([0, -yaw, 0])

    def triangle(at, uv, texture, texture_size, shade):
        s = np.stack([size / 2 + at[:, 0] * scale, size / 2 - at[:, 1] * scale], 1)
        x0, y0 = np.maximum(np.floor(s.min(0)).astype(int), 0)
        x1, y1 = np.minimum(np.ceil(s.max(0)).astype(int), size - 1)
        (ax, ay), (bx, by), (cx, cy) = s
        area = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
        if x0 > x1 or y0 > y1 or abs(area) < 1e-6:
            return
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + .5, np.arange(y0, y1 + 1) + .5)
        a = ((by - cy) * (gx - cx) + (cx - bx) * (gy - cy)) / area
        b = ((cy - ay) * (gx - cx) + (ax - cx) * (gy - cy)) / area
        c = 1 - a - b
        z = -(a * at[0, 2] + b * at[1, 2] + c * at[2, 2])
        spot = np.s_[y0:y1 + 1, x0:x1 + 1]
        u, v = (a * uv[0][i] + b * uv[1][i] + c * uv[2][i] for i in (0, 1))
        h, w = texture.shape[:2]
        pixels = texture[np.clip((v / texture_size[1] * h).astype(int), 0, h - 1),
                         np.clip((u / texture_size[0] * w).astype(int), 0, w - 1)]
        ok = (a >= -1e-6) & (b >= -1e-6) & (c >= -1e-6) & (z < depth[spot]) & (pixels[..., 3] > 25)
        image[spot][ok] = np.clip(pixels[..., :3][ok] * shade, 0, 255)
        depth[spot][ok] = z[ok]

    def quad(at, normal, uv, texture, _=None):
        u0, v0, u1, v1 = uv
        eu, ev = .02 * np.sign(u1 - u0), .02 * np.sign(v1 - v0)
        uv = [(u0 + eu, v0 + ev), (u0 + eu, v1 - ev), (u1 - eu, v1 - ev), (u1 - eu, v0 + ev)]
        shade = min(1, .4 + .6 * sum(max(0, normal @ light) for light in LIGHTS))
        at = (at - centre) @ view.T
        for i in ([0, 1, 2], [0, 2, 3]):
            triangle(at[i], [uv[j] for j in i], *textures[texture], shade)

    for x in range(-24, 40, 16):
        for z in range(-24, 40, 16):
            quad(np.array([(x, floor, z), (x, floor, z + 16), (x + 16, floor, z + 16), (x + 16, floor, z)], float),
                 np.array([0, 1., 0]), (0, 0, 16, 16), "floor")
    for face in faces:
        quad(*face)
    return Image.fromarray(image)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("hide")
    parser.add_argument("sheet")
    parser.add_argument("--layout", default=str(ASSETS / "carcasses/cow.json"))
    parser.add_argument("--gore", default=str(ASSETS / "textures/entity/gore.png"))
    parser.add_argument("--stages", default="0,1,2,3,4,5")
    parser.add_argument("--size", type=int, default=320)
    parser.add_argument("--views", default="lying:180:-30,lying:120:-28,lying:325:-28,hanging:180:-5,hanging:325:-8")
    parser.add_argument("--floor", action="store_true")
    args = parser.parse_args()

    layout = json.loads(Path(args.layout).read_text())
    gore = json.loads(Path(args.gore).with_suffix(".json").read_text())
    tile = np.zeros((16, 16, 4), np.uint8)
    tile[...] = FLOOR
    tile[0, :] = tile[:, 0] = GROUT
    load = lambda path: np.array(Image.open(path).convert("RGBA"))
    textures = {"hide": (load(args.hide), layout["texture_size"]), "gore": (load(args.gore), gore["size"]),
                "floor": (tile, (16, 16))}
    stages = [STAGES[int(s)] if s.isdigit() else (s, s.split("+"), True) for s in args.stages.split(",")]
    views = [(v.split(":")[0], *map(float, v.split(":")[1:])) for v in args.views.split(",")]

    sheet = Image.new("RGB", (args.size * len(stages), args.size * len(views)))
    for i, (name, removed, drained) in enumerate(stages):
        for j, (pose, yaw, pitch) in enumerate(views):
            faces = list(quads(layout, gore, pose, set(removed), drained))
            centre = np.array([0, 5, -3.]) if pose == "lying" else np.array([0, 1., 0])
            picture = draw(faces, textures, yaw, pitch, args.size, args.size / 46, centre, 0 if pose == "lying" else -24)
            ImageDraw.Draw(picture).text((4, 4), f"{name} {pose} {yaw:g}", fill=(255, 255, 255))
            sheet.paste(picture, (i * args.size, j * args.size))
            if pose not in [v[0] for v in views[:j]]:
                at = np.concatenate([f[0] for f in faces])
                print(f"{name} {pose}: {len(faces)} quads, {at.min(0).round(1)} to {at.max(0).round(1)}")
                if args.floor and pose == "lying":
                    low = {}
                    for f in faces:
                        low[f[4]] = min(low.get(f[4], 99), f[0][:, 1].min())
                    for number, y in low.items():
                        element = layout["elements"][number]
                        if y < -0.05 or element["joint"].endswith(("shank", "head", "jaw", "tail_end")):
                            print(f"  element {number} on {element['joint']}: lowest {y:.2f}")
    sheet.save(args.sheet)
    print("wrote", args.sheet)


if __name__ == "__main__":
    main()
