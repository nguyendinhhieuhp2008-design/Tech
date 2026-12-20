import random
from lib import *

TIERS = {
    'nano':       dict(shell='#243566', plate='#c4d6ea', dark='#0d1326', neon='#38e8ff', gem='#ff8a1c', style='fins'),
    'photon':     dict(shell='#dbe5f3', plate='#e8b83c', dark='#6f7c96', neon='#fff0a0', gem='#38e8ff', style='wings'),
    'plasma':     dict(shell='#3a1a5c', plate='#b934d1', dark='#150a24', neon='#ff4fe8', gem='#38f0ff', style='horns'),
    'cybernetic': dict(shell='#2a2d37', plate='#c2272f', dark='#0d0f14', neon='#ff3a3a', gem='#ffd24a', style='cyclops'),
    'quantum':    dict(shell='#241f6b', plate='#6b4cf2', dark='#0c0a2a', neon='#8cf0ff', gem='#ff4fe8', style='crystals'),
    'titan_exo':  dict(shell='#58636f', plate='#e0782a', dark='#151a22', neon='#ffb02e', gem='#ff3a1c', style='heavy'),
}


class T:
    def __init__(s, name):
        d = TIERS[name]
        s.name = name
        s.S = hx(d['shell']); s.P = hx(d['plate']); s.D = hx(d['dark'])
        s.nc = neon(d['neon']); s.gc = neon(d['gem']); s.style = d['style']


def helmet(name):
    t = T(name); a = Art(); S, P, D, nc = t.S, t.P, t.D, t.nc
    d, m, b, h = nc
    st = t.style
    # --- behind-shell extras
    if st == 'fins':
        a.poly([(6, 11), (3, 9), (1, 3), (4, 6), (6, 7)], P, mirror=True)
        a.line((1, 3), (3, 9), m, mirror=True)
    elif st == 'wings':
        a.poly([(6, 13), (1, 12), (0, 8), (3, 9), (0, 4), (4, 6), (3, 1), (7, 4)], P, mirror=True)
        a.line((1, 11), (0, 8), WHITE, mirror=True); a.line((3, 7), (3, 2), WHITE, mirror=True)
    elif st == 'horns':
        a.poly([(8, 6), (4, 5), (2, 2), (3, 0), (6, 2), (9, 3)], P, mirror=True)
        a.px(3, 1, h, mirror=True); a.line((5, 3), (7, 4), m, mirror=True)
    elif st == 'heavy':
        a.poly([(12, 0), (19, 0), (19, 6), (12, 6)], P)
        a.line((13, 2), (18, 2), m); a.line((13, 4), (18, 4), D)
    # --- shell
    a.poly([(15, 2), (11, 2), (8, 5), (6, 9), (5, 14), (5, 21), (6, 25), (9, 28), (13, 28), (15, 26)], S, mirror=True)
    a.poly([(15, 3), (11, 3), (8, 6), (7, 10), (15, 10)], P, mirror=True)
    a.line((15, 4), (15, 9), m, mirror=True)
    a.line((10, 5), (8, 8), b, mirror=True)
    # visor recess + glow
    a.poly([(15, 12), (8, 12), (6, 14), (7, 19), (15, 19)], D, bevel=False, mirror=True)
    if st == 'cyclops':
        a.line((8, 14), (11, 14), m, mirror=False)
        a.rect(7, 11, 10, 19, P)
        a.blob(21, 15, 3, nc)
        a.px(21, 15, WHITE)
        a.line((24, 10), (27, 4), STEEL); a.px(27, 4, b)
    else:
        a.poly([(15, 14), (9, 14), (8, 15), (9, 17), (15, 17)], m, bevel=False, mirror=True)
        a.line((9, 15), (15, 15), b, mirror=True)
        a.px(12, 15, h, mirror=True)
    # cheeks + jaw
    a.poly([(6, 19), (9, 19), (11, 25), (9, 27), (7, 24)], P, mirror=True)
    a.poly([(15, 22), (12, 22), (12, 26), (15, 26)], D, mirror=True)
    a.line((13, 23), (13, 25), B4, mirror=True); a.line((15, 23), (15, 25), B4)
    if st == 'heavy':
        a.line((7, 21), (9, 24), m, mirror=True); a.line((6, 20), (8, 23), D, mirror=True)
        a.poly([(15, 10), (6, 10), (5, 12), (15, 12)], P, mirror=True)
    if st == 'crystals':
        for cx, cy in ((3, 7), (2, 14), (3, 21)):
            a.gem(cx, cy, 2.2, nc); a.gem(31 - cx, cy, 2.2, nc)
    if st == 'fins' or st == 'horns':
        a.px(15, 2, WHITE); a.px(16, 2, WHITE)
    a.gem(15.5, 6.5, 1.4, t.gc) if st not in ('cyclops',) else None
    return a.finish()


def chest(name):
    t = T(name); a = Art(); S, P, D, nc = t.S, t.P, t.D, t.nc
    d, m, b, h = nc
    st = t.style
    # extras behind
    if st == 'fins':
        a.poly([(3, 8), (0, 4), (0, 0), (5, 4), (7, 6)], P, mirror=True); a.line((0, 1), (3, 6), m, mirror=True)
    elif st == 'wings':
        a.poly([(4, 10), (0, 9), (0, 5), (3, 6), (1, 1), (6, 4)], P, mirror=True); a.line((0, 7), (0, 5), WHITE, mirror=True); a.line((2, 4), (2, 2), WHITE, mirror=True)
    # arms
    a.poly([(1, 11), (7, 11), (8, 27), (2, 27)], S, mirror=True)
    a.poly([(1, 22), (8, 22), (8, 27), (2, 27)], P, mirror=True)
    a.line((3, 24), (7, 24), m, mirror=True)
    # torso
    a.poly([(15, 6), (10, 6), (6, 8), (5, 13), (7, 19), (8, 27), (10, 29), (15, 29)], S, mirror=True)
    # chest plate
    a.poly([(15, 8), (10, 8), (9, 15), (11, 20), (15, 23)], P, mirror=True)
    a.line((15, 9), (11, 10), SILVER if st != 'photon' else WHITE, mirror=True)
    a.line((10, 15), (13, 19), D, mirror=True)
    # abs
    for y in (24, 26):
        a.line((11, y), (14, y), D, mirror=True)
    # side neon
    a.glow_line((7, 15), (7, 22), nc, 1, mirror=True)
    # belt
    a.rect(8, 27, 15, 29, D, mirror=True)
    a.gem(15.5, 28, 1.4, t.gc)
    # shoulders
    a.poly([(1, 9), (5, 4), (10, 5), (10, 11), (4, 13), (1, 12)], P, mirror=True)
    a.line((2, 10), (5, 6), SILVER if st != 'photon' else WHITE, mirror=True)
    a.line((4, 11), (9, 9), D, mirror=True)
    if st == 'horns':
        a.poly([(3, 6), (1, 1), (6, 4)], P, mirror=True); a.px(1, 1, h, mirror=True)
        a.poly([(7, 4), (6, 0), (9, 4)], P, mirror=True)
    if st == 'heavy':
        a.poly([(0, 8), (5, 3), (11, 4), (11, 12), (3, 14), (0, 12)], P, mirror=True)
        a.line((2, 9), (7, 5), m, mirror=True); a.line((2, 11), (9, 7), D, mirror=True)
    if st == 'cyclops':
        a.rect(0, 12, 4, 22, D, mirror=False)
        a.line((1, 14), (3, 14), m); a.line((1, 17), (3, 17), m)
    if st == 'crystals':
        a.gem(2, 6, 2, nc); a.gem(29, 6, 2, nc); a.gem(1, 18, 1.8, nc); a.gem(30, 18, 1.8, nc)
    # core
    a.ell(12, 11, 19, 18, D, bevel=False)
    a.ell(13, 12, 18, 17, m, bevel=False)
    a.ell(14, 13, 17, 16, b, bevel=False)
    a.px(15, 14, h); a.px(16, 14, h); a.px(15, 15, h)
    a.ellring(11, 10, 20, 19, B1, 1)
    return a.finish()


def legs(name):
    t = T(name); a = Art(); S, P, D, nc = t.S, t.P, t.D, t.nc
    d, m, b, h = nc
    st = t.style
    # legs
    a.poly([(14, 9), (7, 9), (6, 15), (7, 26), (8, 30), (14, 30), (14, 24)], S, mirror=True)
    # thigh plate
    a.poly([(13, 10), (8, 10), (8, 15), (13, 15)], P, mirror=True)
    a.line((9, 11), (12, 11), SILVER if st != 'photon' else WHITE, mirror=True)
    # knee
    a.poly([(8, 16), (14, 16), (14, 22), (11, 24), (8, 22)], P, mirror=True)
    a.gem(11, 19, 1.6, nc) ; a.gem(20, 19, 1.6, nc)
    # shin neon
    a.glow_line((13, 25), (13, 29), nc, 1, mirror=True)
    a.rect(7, 28, 14, 30, D, mirror=True)
    # waist
    a.poly([(15, 3), (7, 3), (6, 8), (15, 10)], S, mirror=True)
    a.rect(7, 3, 15, 4, P, mirror=True)
    a.gem(15.5, 6.5, 1.8, t.gc)
    a.line((8, 6), (11, 7), D, mirror=True)
    # side hip plates
    a.poly([(6, 4), (3, 6), (3, 12), (6, 13)], P, mirror=True)
    a.line((4, 7), (4, 11), m, mirror=True)
    if st == 'horns':
        a.poly([(8, 17), (5, 18), (4, 15), (8, 15)], P, mirror=True); a.px(4, 15, h, mirror=True)
    if st == 'crystals':
        a.gem(3, 20, 1.6, nc); a.gem(28, 20, 1.6, nc)
    if st == 'heavy':
        a.rect(7, 25, 14, 27, P, mirror=True); a.line((8, 26), (13, 26), m, mirror=True)
    return a.finish()


def boots(name):
    t = T(name); a = Art()
    st = t.style

    def one(dx, dy, f, front):
        S, P, D = shade(t.S, f), shade(t.P, f), shade(t.D, f)
        d, m, b, h = [shade(c, f) for c in t.nc]
        def tr(pts):
            return [(x + dx, y + dy) for x, y in pts]
        if front and st in ('wings', 'fins'):
            a.poly(tr([(19, 12), (25, 10), (28, 5), (22, 7)]), P)
        a.poly(tr([(9, 7), (19, 7), (20, 18), (24, 21), (25, 28), (3, 28), (3, 23), (6, 20), (9, 19)]), S)
        a.poly(tr([(9, 7), (19, 7), (19, 10), (9, 10)]), P)
        a.line((10 + dx, 8 + dy), (18 + dx, 8 + dy), WHITE if st == 'wings' else SILVER)
        a.poly(tr([(10, 11), (18, 11), (18, 17), (10, 18)]), P)
        a.line((14 + dx, 12 + dy), (14 + dx, 16 + dy), b)
        a.line((12 + dx, 14 + dy), (16 + dx, 14 + dy), m)
        a.poly(tr([(3, 23), (6, 20), (10, 21), (10, 26), (3, 26)]), P)
        a.poly(tr([(19, 22), (24, 22), (25, 27), (19, 27)]), P)
        a.rect(3 + dx, 27 + dy, 25 + dx, 29 + dy, D)
        a.line((4 + dx, 28 + dy), (24 + dx, 28 + dy), m)
        a.px(8 + dx, 28 + dy, h); a.px(20 + dx, 28 + dy, h)
        if front:
            if st == 'horns':
                a.poly(tr([(19, 19), (25, 17), (22, 14)]), P)
            if st == 'crystals':
                a.gem(22 + dx, 13 + dy, 2, t.nc)
            if st == 'heavy':
                a.rect(9 + dx, 18 + dy, 19 + dx, 19 + dy, P)
            if st == 'cyclops':
                a.rect(11 + dx, 22 + dy, 13 + dx, 23 + dy, b)
    one(4, -3, 0.62, False)
    one(0, 0, 1.0, True)
    return a.finish()


PIECES = {'helmet': helmet, 'chestplate': chest, 'leggings': legs, 'boots': boots}


def armor_items():
    out = {}
    for tn in TIERS:
        for pn, fn in PIECES.items():
            out[f'{tn}_{pn}'] = fn(tn)
    return out


# ----------------------------------------------------- worn armor layers 64x32
def worn_layer(name, layer):
    t = T(name)
    rnd = random.Random(name + str(layer))
    im = Image.new('RGBA', (64, 32), (0, 0, 0, 255))
    px = im.load()
    S, P, D = t.S, t.P, t.D
    d, m, b, h = t.nc
    for x in range(64):
        for y in range(32):
            v = 1.0 + rnd.uniform(-0.05, 0.05)
            c = shade(S, v)
            # panel seams every 8px
            if x % 8 == 0 or y % 8 == 7:
                c = shade(S, 0.55)
            elif x % 8 == 1 or y % 8 == 0:
                c = shade(S, 1.25)
            px[x, y] = c
    def R(x0, y0, x1, y1, c):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                px[x, y] = c
    # head (layer 1 only)
    if layer == 1:
        R(8, 8, 15, 9, P); R(8, 10, 15, 10, shade(P, 0.6))
        R(8, 11, 15, 13, t.D); R(9, 12, 14, 12, m); R(9, 11, 14, 11, d)
        px[11, 12] = h; px[12, 12] = h
        R(0, 8, 7, 9, P); R(16, 8, 23, 9, P); R(24, 8, 31, 9, P)
        R(8, 14, 15, 15, shade(P, 0.8)); R(10, 14, 13, 15, D)
        R(8, 0, 15, 7, shade(P, 0.9)); R(11, 0, 12, 7, m)
        # body
        R(20, 20, 27, 22, P); R(20, 23, 27, 31, S)
        R(22, 24, 25, 27, D); R(23, 25, 24, 26, b); px[23, 25] = h
        R(20, 29, 27, 30, D); R(23, 29, 24, 30, t.gc[1])
        R(32, 20, 39, 31, shade(S, 0.8)); R(35, 21, 36, 30, m)
        # arms
        R(44, 16, 47, 19, P); R(44, 24, 47, 27, P); R(45, 25, 46, 26, m)
        R(40, 20, 43, 23, P); R(48, 20, 51, 23, P); R(52, 20, 55, 23, P)
        R(44, 28, 47, 31, D); R(45, 29, 46, 29, m)
        # boots part of the leg sheet (lower)
        R(0, 28, 15, 31, D); R(4, 29, 7, 29, m); R(0, 26, 15, 27, P)
        R(4, 20, 7, 23, P)
        R(0, 16, 15, 17, P)
    else:
        # leggings use the leg sheet + waist
        R(20, 20, 27, 22, P); R(20, 23, 27, 26, S); R(23, 23, 24, 24, t.gc[1]); R(22, 27, 25, 27, D)
        R(16, 20, 19, 22, P); R(28, 20, 31, 22, P); R(32, 20, 39, 22, P)
        R(4, 20, 7, 23, P); R(5, 21, 6, 22, m)
        R(4, 24, 7, 27, shade(P, 0.9)); R(5, 25, 6, 26, b); px[5, 25] = h
        R(0, 20, 3, 31, shade(S, 0.85)); R(8, 20, 11, 31, shade(S, 0.85)); R(12, 20, 15, 31, shade(S, 0.7))
        R(4, 28, 7, 31, D); R(5, 29, 6, 29, m)
        R(0, 16, 15, 17, P)
    return im
