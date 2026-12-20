import random
from lib import *


def ingot(base, glow=None, name='x'):
    a = Art(); c = hx(base)
    # shadow base
    a.poly([(4, 16), (28, 16), (30, 25), (2, 25)], shade(c, 0.55))
    # top face
    a.poly([(8, 9), (25, 9), (29, 16), (4, 16)], shade(c, 1.15))
    # front face
    a.poly([(4, 16), (29, 16), (27, 24), (6, 24)], c)
    a.poly([(5, 20), (28, 20), (27, 24), (6, 24)], shade(c, 0.78), bevel=False)
    # top bevel inner
    a.poly([(10, 11), (23, 11), (26, 14), (7, 14)], shade(c, 0.95), bevel=False)
    a.line((10, 10), (23, 10), shade(c, 1.5))
    a.px(9, 12, WHITE); a.px(10, 12, WHITE); a.px(8, 13, shade(c, 1.6))
    # engraved tech line
    if glow:
        nc = neon(glow)
        a.line((9, 18), (24, 18), nc[2]); a.line((9, 19), (24, 19), nc[0])
        a.px(12, 18, WHITE); a.px(20, 18, WHITE)
    else:
        a.line((9, 18), (24, 18), shade(c, 0.7))
    a.line((5, 17), (5, 23), shade(c, 1.35))
    return a.finish()


def dust(base, name):
    a = Art(); c = hx(base); rnd = random.Random(name)
    a.poly([(3, 26), (7, 20), (11, 15), (14, 11), (17, 9), (20, 12), (23, 16), (26, 20), (29, 26)], shade(c, 0.8))
    a.poly([(5, 26), (9, 21), (13, 16), (16, 12), (18, 12), (21, 16), (24, 20), (27, 26)], c)
    pts = [(x, y) for y in range(10, 26) for x in range(3, 30)]
    layer = a.img.load()
    for (x, y) in pts:
        if layer[x, y][3] > 0 and layer[x, y][:3] != (0, 0, 0):
            r = rnd.random()
            if r < 0.22:
                layer[x, y] = shade(c, 1.35)
            elif r < 0.38:
                layer[x, y] = shade(c, 0.62)
    # sparkle
    for (x, y) in ((14, 14), (19, 19), (10, 22)):
        a.px(x, y, WHITE)
    a.px(15, 14, SILVER); a.px(13, 14, SILVER); a.px(14, 13, SILVER)
    return a.finish()


def plate(base, glow=None):
    a = Art(); c = hx(base)
    a.poly([(4, 8), (27, 8), (28, 24), (5, 24)], shade(c, 0.85))
    a.poly([(5, 9), (26, 9), (27, 23), (6, 23)], c)
    for y in range(11, 22, 2):
        a.line((7, y), (26, y), shade(c, 1.12))
    a.line((6, 9), (26, 9), shade(c, 1.6))
    for (x, y) in ((7, 11), (24, 11), (7, 21), (24, 21)):
        a.rect(x, y, x + 1, y + 1, shade(c, 0.5), bevel=False)
        a.px(x, y, shade(c, 1.6))
    a.line((9, 21), (15, 11), shade(c, 1.45)); a.line((11, 21), (17, 11), shade(c, 1.3))
    a.line((19, 22), (23, 16), shade(c, 0.7))
    return a.finish()


def circuit(board, trace, chip_glow, name):
    a = Art(); b = hx(board); tr = hx(trace)
    a.poly([(3, 4), (29, 4), (29, 27), (3, 27)], shade(b, 0.7))
    a.poly([(4, 5), (28, 5), (28, 26), (4, 26)], b)
    rnd = random.Random(name)
    # traces
    for yy in (8, 12, 20, 23):
        a.line((5, yy), (11, yy), tr); a.line((11, yy), (11, yy + (2 if yy < 16 else -2)), tr)
        a.line((21, yy), (27, yy), tr)
        a.line((21, yy), (21, yy + (2 if yy < 16 else -2)), tr)
    a.line((16, 6), (16, 10), tr); a.line((16, 22), (16, 25), tr)
    # chip
    a.rect(11, 11, 21, 20, B1)
    a.rect(12, 12, 20, 19, B0, bevel=False)
    for x in range(12, 21, 2):
        a.px(x, 10, SILVER); a.px(x, 21, SILVER)
    for y in range(12, 20, 2):
        a.px(10, y, SILVER); a.px(22, y, SILVER)
    nc = neon(chip_glow)
    a.rect(14, 14, 18, 17, nc[1], bevel=False); a.rect(15, 15, 17, 16, nc[2], bevel=False); a.px(16, 15, WHITE)
    # solder pads / corner holes
    for (x, y) in ((6, 7), (26, 7), (6, 24), (26, 24)):
        a.px(x, y, GOLD); a.px(x + 1, y, shade(GOLD, 0.7))
    # status leds
    a.px(24, 8, nc[2]); a.px(8, 22, ORANGE)
    return a.finish()


def raw(base, vein, glow, name):
    a = Art(); c = hx(base); rnd = random.Random(name)
    a.poly([(5, 20), (4, 14), (8, 9), (14, 6), (21, 7), (27, 12), (28, 19), (24, 25), (16, 27), (9, 25)], shade(c, 0.8))
    a.poly([(7, 20), (6, 14), (9, 10), (14, 8), (20, 9), (25, 13), (26, 19), (23, 23), (16, 25), (10, 23)], c)
    a.poly([(9, 12), (14, 9), (19, 10), (14, 14)], shade(c, 1.25), bevel=False)
    v = hx(vein)
    for _ in range(9):
        x, y = rnd.randint(8, 24), rnd.randint(11, 23)
        a.rect(x, y, x + 1, y + 1, v, bevel=False)
        a.px(x, y, mix(v, WHITE, 0.5))
    if glow:
        nc = neon(glow)
        a.lines([(10, 22), (13, 18), (17, 19), (19, 15), (24, 14)], nc[1], 1)
        a.px(13, 18, nc[3]); a.px(19, 15, nc[3])
    return a.finish()


def shard():
    a = Art(); nc = neon('#c84dff'); d, m, b, h = nc
    a.poly([(16, 2), (24, 10), (22, 24), (16, 30), (10, 24), (8, 10)], d)
    a.poly([(16, 3), (16, 29), (10, 24), (8, 10)], m)                # left facet
    a.poly([(16, 3), (23, 10), (21, 24), (16, 29)], shade(b, 0.9))   # right facet
    a.poly([(16, 3), (20, 9), (16, 15), (11, 9)], mix(b, WHITE, 0.35), bevel=False)
    a.line((16, 15), (16, 28), WHITE)
    a.line((12, 11), (11, 22), mix(m, WHITE, 0.3))
    a.px(15, 8, WHITE); a.px(16, 7, WHITE)
    a.px(5, 8, b); a.px(4, 8, h); a.px(5, 7, h); a.px(5, 9, h)       # sparkles
    a.px(27, 22, b); a.px(26, 22, h); a.px(28, 22, h)
    return a.finish()


def multimeter():
    a = Art(); nc = neon('#46ffb0'); d, m, b, h = nc
    # probes
    a.lines([(10, 6), (8, 3), (4, 2)], hx('#ff3a3a'), 1)
    a.lines([(21, 6), (24, 3), (28, 2)], B4, 1)
    a.px(4, 2, WHITE); a.px(28, 2, WHITE)
    # body
    a.poly([(7, 6), (24, 6), (26, 28), (5, 28)], B3)
    a.poly([(9, 8), (22, 8), (23, 17), (8, 17)], B0, bevel=False)
    a.rect(10, 9, 21, 16, d, bevel=False)
    a.lines([(10, 14), (12, 14), (13, 11), (15, 15), (17, 10), (19, 13), (21, 13)], b, 1)
    a.px(11, 10, m); a.px(12, 10, m)
    # dial
    a.ell(10, 19, 21, 27, B2)
    a.ell(12, 20, 19, 26, B1, bevel=False)
    a.line((15, 21), (17, 23), ORANGE)
    a.px(16, 22, GOLD)
    a.px(7, 19, ORANGE); a.px(24, 19, GOLD)
    a.px(7, 23, b); a.px(24, 23, b)
    return a.finish()


def guide_book():
    a = Art(); nc = neon('#38e8ff'); d, m, b, h = nc
    a.poly([(5, 3), (27, 3), (27, 28), (5, 28)], B1)
    a.poly([(7, 4), (27, 4), (27, 27), (7, 27)], B2)
    a.poly([(4, 3), (8, 3), (8, 28), (4, 28)], B3)          # spine
    a.line((6, 5), (6, 26), STEEL)
    for y in (7, 12, 17, 22):
        a.rect(4, y, 8, y + 1, GOLD, bevel=False)
    # page edge
    a.line((27, 5), (27, 26), SILVER); a.line((28, 6), (28, 25), STEEL)
    # circuit frame
    a.lines([(10, 6), (25, 6), (25, 9)], m, 1)
    a.lines([(10, 25), (25, 25), (25, 22)], m, 1)
    a.lines([(10, 6), (10, 9)], m, 1); a.lines([(10, 25), (10, 22)], m, 1)
    # emblem: hex with atom
    a.poly([(17, 9), (22, 12), (22, 18), (17, 21), (12, 18), (12, 12)], B0, bevel=False)
    a.ellring(13, 11, 21, 19, m, 1)
    a.ell(16, 14, 18, 16, b, bevel=False); a.px(17, 15, WHITE)
    a.px(14, 12, ORANGE); a.px(20, 18, ORANGE)
    a.line((13, 23), (21, 23), m)
    return a.finish()


ITEMS = {
    'iron_dust': lambda: dust('#c9ced6', 'iron'),
    'gold_dust': lambda: dust('#f5cf3a', 'gold'),
    'copper_dust': lambda: dust('#e0793a', 'copper'),
    'iron_plate': lambda: plate('#aab4c2'),
    'gold_plate': lambda: plate('#f0c030'),
    'copper_plate': lambda: plate('#d9722f'),
    'basic_circuit': lambda: circuit('#1f7a46', '#7fe8a0', '#ffd24a', 'basic'),
    'advanced_circuit': lambda: circuit('#1a2f66', '#38e8ff', '#38e8ff', 'adv'),
    'raw_titanium': lambda: raw('#6f7d8c', '#cfe0f0', None, 'ti'),
    'titanium_ingot': lambda: ingot('#9fb4c8', '#38e8ff'),
    'raw_uranium': lambda: raw('#4a5a40', '#a8ff5a', '#6bff3a', 'u'),
    'uranium_ingot': lambda: ingot('#6aa84a', '#8cff3a'),
    'quantum_shard': shard,
    'quantum_ingot': lambda: ingot('#7a3cd6', '#ff4fe8'),
    'multimeter': multimeter,
    'guide_book': guide_book,
}
