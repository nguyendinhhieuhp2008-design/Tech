"""Turn every 32x32 item sprite into a real 3D cuboid model (bevelled relief),
one palette texture per item. Output:
  assets/futuretech/models/item/3d/<name>.json    (elements + display)
  assets/futuretech/textures/item/pal/<name>.png  (16x16 colour palette)
  assets/futuretech/models/item/<name>.json       (separate_transforms: 2D in GUI, 3D elsewhere)
"""
import os, sys, json, glob
from collections import deque
from PIL import Image

ROOT = sys.argv[1]
RES = os.path.join(ROOT, 'src/main/resources/assets/futuretech')
TEX = os.path.join(RES, 'textures/item')
M3D = os.path.join(RES, 'models/item/3d')
PAL = os.path.join(TEX, 'pal')
os.makedirs(M3D, exist_ok=True); os.makedirs(PAL, exist_ok=True)

OUTLINE = (5, 7, 13)
HANDHELD = {'laser_sword', 'plasma_sword', 'vibro_blade'}
NO_GLOW = {'iron_dust', 'gold_dust', 'copper_dust', 'iron_plate', 'gold_plate', 'copper_plate',
           'raw_titanium', 'raw_uranium', 'titanium_ingot', 'uranium_ingot', 'quantum_ingot'}

DISPLAY_HANDHELD = {
    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]},
    "fixed": {"rotation": [0, 180, 0], "scale": [1, 1, 1]},
}
DISPLAY_FLAT = {
    "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [0.55, 0.55, 0.55]},
    "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [0.55, 0.55, 0.55]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]},
    "fixed": {"rotation": [0, 180, 0], "scale": [1, 1, 1]},
}


def is_glow(c):
    mx, mn = max(c[:3]), min(c[:3])
    return (mx >= 225 and mx - mn >= 70) or mn >= 232


def build(name):
    im = Image.open(os.path.join(TEX, name + '.png')).convert('RGBA')
    n = im.size[0]
    px = im.load()
    solid = [[px[x, y][3] > 0 for x in range(n)] for y in range(n)]
    # distance from edge (4-neighbourhood)
    dist = [[0] * n for _ in range(n)]
    q = deque()
    for y in range(n):
        for x in range(n):
            if solid[y][x]:
                edge = any(not (0 <= x + dx < n and 0 <= y + dy < n and solid[y + dy][x + dx])
                           for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if edge:
                    dist[y][x] = 1; q.append((x, y))
    while q:
        x, y = q.popleft()
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            xx, yy = x + dx, y + dy
            if 0 <= xx < n and 0 <= yy < n and solid[yy][xx] and dist[yy][xx] == 0:
                dist[yy][xx] = dist[y][x] + 1; q.append((xx, yy))
    # per pixel: colour + half thickness
    glow_ok = name not in NO_GLOW
    cell = [[None] * n for _ in range(n)]
    for y in range(n):
        for x in range(n):
            if not solid[y][x]:
                continue
            c = px[x, y][:3]
            d = dist[y][x]
            if c == OUTLINE:
                h = 0.5
            else:
                h = {1: 0.75, 2: 1.25}.get(d, 1.75)
            g = glow_ok and is_glow(c)
            if g:
                h = max(h, 1.0) + 0.25
            cell[y][x] = (c, h, g)
    # palette (<=256 colours)
    colours = sorted({v[0] for row in cell for v in row if v})
    if len(colours) > 256:
        raise SystemExit(f'{name}: too many colours')
    idx = {c: i for i, c in enumerate(colours)}
    pal = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for c, i in idx.items():
        pal.putpixel((i % 16, i // 16), c + (255,))
    pal.save(os.path.join(PAL, name + '.png'))

    def uv(c):
        i = idx[c]; u, v = i % 16, i // 16
        return [u + 0.3, v + 0.3, u + 0.7, v + 0.7]

    # greedy rectangles
    used = [[False] * n for _ in range(n)]
    elements = []
    for y in range(n):
        for x in range(n):
            if not cell[y][x] or used[y][x]:
                continue
            key = cell[y][x]
            w = 1
            while x + w < n and cell[y][x + w] == key and not used[y][x + w]:
                w += 1
            h_ = 1
            while y + h_ < n and all(cell[y + h_][x + k] == key and not used[y + h_][x + k] for k in range(w)):
                h_ += 1
            for yy in range(y, y + h_):
                for xx in range(x, x + w):
                    used[yy][xx] = True
            c, hz, g = key
            # hidden-side culling: side faces only where neighbour is lower
            def lower(xx, yy):
                if not (0 <= xx < n and 0 <= yy < n) or not cell[yy][xx]:
                    return True
                return cell[yy][xx][1] < hz
            west = any(lower(x - 1, yy) for yy in range(y, y + h_))
            east = any(lower(x + w, yy) for yy in range(y, y + h_))
            up = any(lower(xx, y - 1) for xx in range(x, x + w))
            down = any(lower(xx, y + h_) for xx in range(x, x + w))
            s = n / 16.0
            x0, x1 = x / s, (x + w) / s
            y1, y0 = (n - y) / s, (n - (y + h_)) / s
            face = {"uv": uv(c), "texture": "#p"}
            if g:
                face["neoforge_data"] = {"block_light": 15, "sky_light": 15}
            faces = {"north": dict(face), "south": dict(face)}
            if west: faces["west"] = dict(face)
            if east: faces["east"] = dict(face)
            if up: faces["up"] = dict(face)
            if down: faces["down"] = dict(face)
            elements.append({"from": [x0, y0, 8 - hz], "to": [x1, y1, 8 + hz], "faces": faces})
    model = {
        "textures": {"p": f"futuretech:item/pal/{name}", "particle": f"futuretech:item/pal/{name}"},
        "elements": elements,
        "display": DISPLAY_HANDHELD if name in HANDHELD else DISPLAY_FLAT,
    }
    json.dump(model, open(os.path.join(M3D, name + '.json'), 'w'), separators=(',', ':'))
    wrapper = {
        "loader": "neoforge:separate_transforms",
        "gui_light": "front",
        "base": {"parent": f"futuretech:item/3d/{name}"},
        "perspectives": {
            "gui": {"parent": "minecraft:item/generated", "textures": {"layer0": f"futuretech:item/{name}"}}
        },
    }
    json.dump(wrapper, open(os.path.join(RES, 'models/item', name + '.json'), 'w'), indent=2)
    return len(elements)


if __name__ == '__main__':
    tot = 0
    for f in sorted(glob.glob(os.path.join(TEX, '*.png'))):
        name = os.path.splitext(os.path.basename(f))[0]
        if name == 'palette':
            continue
        e = build(name)
        tot += e
        print(f'{name}: {e} boxes')
    print('total', tot)
