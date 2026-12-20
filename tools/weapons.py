import math
from lib import *

DIAG = rot_uv((3.0, 29.0), (0.7071, -0.7071), (0.7071, 0.7071))


def uvpoly(a, pts, col, mirror_v=False, **kw):
    a.poly([DIAG(u, v) for u, v in pts], col, **kw)
    if mirror_v:
        a.poly([DIAG(u, -v) for u, v in pts], col, **kw)


def uvline(a, p0, p1, col, w=1):
    a.line(DIAG(*p0), DIAG(*p1), col, w)


def hilt(a, nc, gem=ORANGE):
    d, m, b, h = nc
    # pommel
    uvpoly(a, [(0, -1.6), (2, -2.5), (4.2, -1.8), (4.2, 1.8), (2, 2.5), (0, 1.6)], B3)
    a.gem(*DIAG(1.9, 0), 1.2, neon('#ff8a1c'))
    # grip
    uvpoly(a, [(4, -1.5), (11.5, -1.5), (11.5, 1.5), (4, 1.5)], B1)
    for u in (5.2, 7.2, 9.2):
        uvline(a, (u, -1.5), (u, 1.5), B4)
    uvline(a, (6.2, -1.5), (6.2, 1.5), GOLD)
    uvline(a, (8.2, -1.5), (8.2, 1.5), GOLD)
    # guard (winged)
    uvpoly(a, [(10.5, -2.6), (15, -2.4), (15, 2.4), (10.5, 2.6)], B3)
    wing = [(11, 2.2), (11.8, 5.5), (14.5, 8.8), (19, 10.6), (16.2, 6.4), (15.6, 2.4)]
    uvpoly(a, wing, B2, mirror_v=True)
    inner = [(12.2, 3), (12.8, 5.2), (14.6, 7.4), (16.8, 8.6), (15.2, 5.4), (14.8, 3)]
    uvpoly(a, inner, m, mirror_v=True, bevel=False)
    uvline(a, (13.2, 5.4), (17, 9), b)
    uvline(a, (13.2, -5.4), (17, -9), b)
    a.gem(*DIAG(12.7, 0), 1.5, neon('#ffd24a'))


def laser_sword():
    a = Art(); nc = neon('#38e8ff')
    hilt(a, nc)
    d, m, b, h = nc
    # emitter housing
    uvpoly(a, [(15, -2.4), (18.2, -2.2), (18.2, 2.2), (15, 2.4)], B2)
    uvline(a, (16.2, -2), (16.2, 2), b)
    uvline(a, (17.4, -2), (17.4, 2), m)
    # beam
    uvpoly(a, [(18.2, -2.6), (32.5, -2.6), (36.4, 0), (32.5, 2.6), (18.2, 2.6)], d, bevel=False)
    uvpoly(a, [(18.2, -1.9), (32.8, -1.9), (35.4, 0), (32.8, 1.9), (18.2, 1.9)], m, bevel=False)
    uvpoly(a, [(18.2, -1.1), (33.2, -1.1), (34.8, 0), (33.2, 1.1), (18.2, 1.1)], b, bevel=False)
    uvline(a, (18.2, 0), (34, 0), WHITE)
    return a.finish()


def plasma_sword():
    a = Art(); nc = neon('#ff4fe8')
    hilt(a, nc)
    d, m, b, h = nc
    uvpoly(a, [(15, -2.4), (18.2, -2.2), (18.2, 2.2), (15, 2.4)], B2)
    uvline(a, (16.2, -2), (16.2, 2), b)
    uvline(a, (17.4, -2), (17.4, 2), m)

    def wave(k, ph, tipu=36.4):
        top, bot = [], []
        for i in range(0, 14):
            u = 18.2 + i * 1.3
            w = (k + 0.8 * math.sin(u * 1.25 + ph)) * (1 if u < 32 else max(0.0, (tipu - u) / 4.4))
            top.append((u, -w)); bot.append((u, w))
        return top + [(tipu, 0)] + bot[::-1]
    uvpoly(a, wave(2.9, 0), d, bevel=False)
    uvpoly(a, wave(2.1, 0.4), m, bevel=False)
    uvpoly(a, wave(1.2, 0.8), b, bevel=False)
    uvline(a, (18.2, 0), (34, 0), WHITE)
    # sparks
    for (u, v) in ((22, 3.9), (27, -4.0), (31, 3.6)):
        a.px(*[int(round(t)) for t in DIAG(u, v)], h)
    return a.finish()


def vibro_blade():
    a = Art(); nc = neon('#38e8ff')
    hilt(a, nc)
    d, m, b, h = nc
    uvpoly(a, [(15, -2.4), (18, -2.6), (18, 2.6), (15, 2.4)], B2)
    # white armoured blade
    uvpoly(a, [(18, -3.6), (31, -4), (36.4, 0), (31, 4), (18, 3.6)], SILVER)
    # dark fuller
    uvpoly(a, [(18.6, -1.3), (31.5, -1.1), (34.4, 0), (31.5, 1.1), (18.6, 1.3)], B1, bevel=False)
    uvline(a, (19, 0), (33.6, 0), b)
    uvline(a, (19, 0.9), (31, 0.7), m)
    uvline(a, (19, -0.9), (31, -0.7), m)
    # serrations
    for u in (20, 23, 26, 29):
        uvpoly(a, [(u, 3.7), (u + 1.3, 5.6), (u + 2.7, 3.9)], STEEL)
    # vibration marks
    for u in (21, 25, 29):
        uvline(a, (u, -2.4), (u + 1.4, -2.5), m)
    return a.finish()


def shock_gauntlet():
    a = Art(); nc = neon('#ffe94a'); d, m, b, h = nc
    # forearm cuff
    a.poly([(8, 23), (24, 23), (25, 30), (7, 30)], B2)
    a.rect(8, 25, 23, 26, B1, bevel=False)
    a.glow_line((9, 26), (22, 26), neon('#38e8ff'), 1)
    a.rect(7, 29, 24, 30, B3)
    # palm/back of hand
    a.poly([(7, 12), (25, 12), (26, 21), (24, 24), (8, 24), (6, 21)], B3)
    a.poly([(10, 14), (22, 14), (22, 21), (20, 22), (12, 22), (10, 21)], B2)
    a.gem(16, 18, 2.8, neon('#ff8a1c'))
    a.line((11, 16), (13, 16), m); a.line((19, 16), (21, 16), m)
    # thumb
    a.poly([(3, 14), (7, 13), (7, 20), (5, 21), (3, 18)], B3)
    a.rect(3, 15, 4, 16, m, bevel=False)
    # knuckle plates with spikes
    for i, x in enumerate((7, 11, 15, 19)):
        a.poly([(x, 7), (x + 3, 7), (x + 3, 13), (x, 13)], B4)
        a.rect(x + 1, 9, x + 2, 11, B1, bevel=False)
        a.poly([(x, 7), (x + 1.5, 3), (x + 3, 7)], SILVER)
        a.px(x + 1, 4, WHITE)
    # lightning arcs
    a.lines([(5, 6), (8, 4), (7, 2), (11, 1)], b, 1)
    a.lines([(27, 7), (24, 5), (26, 3), (22, 1)], b, 1)
    a.px(5, 6, WHITE); a.px(27, 7, WHITE)
    return a.finish()


# ----------------------------------------------------------------- guns
def grip(a, x0, y0, col=B1, lean=-1):
    a.poly([(x0, y0), (x0 + 6, y0), (x0 + 5 + lean, y0 + 5), (x0 + 3 + lean, y0 + 11), (x0 - 2 + lean, y0 + 11), (x0 - 1, y0 + 5)], col)
    for yy in (y0 + 4, y0 + 6, y0 + 8):
        a.line((x0 - 1 + lean // 1, yy), (x0 + 3 + lean, yy), B4)


def trigger(a, x, y):
    a.lines([(x, y), (x + 1, y + 3), (x + 5, y + 3), (x + 5, y)], B3)
    a.px(x + 3, y + 1, STEEL)


def laser_pistol():
    a = Art(); nc = neon('#38e8ff'); d, m, b, h = nc
    a.rect(6, 9, 24, 15, B3)
    a.rect(7, 7, 23, 8, B4)
    a.rect(4, 6, 6, 8, B3)
    a.rect(24, 10, 28, 13, B2)
    a.rect(28, 9, 29, 14, STEEL)
    a.rect(29, 11, 30, 12, b); a.px(30, 11, WHITE)
    a.rect(11, 11, 18, 13, B0, bevel=False)
    a.line((12, 12), (17, 12), b); a.line((12, 11), (17, 11), m); a.line((12, 13), (17, 13), d)
    a.line((20, 11), (22, 11), B1); a.line((20, 13), (22, 13), B1)
    a.px(8, 11, ORANGE); a.px(8, 12, GOLD)
    grip(a, 7, 15, B1, -1)
    trigger(a, 13, 15)
    return a.finish()


def plasma_gun():
    a = Art(); nc = neon('#ff4fe8'); d, m, b, h = nc
    a.rect(5, 10, 21, 18, B3)
    # plasma tank
    a.rect(8, 4, 20, 9, B2)
    a.rect(9, 5, 19, 8, d, bevel=False)
    a.rect(10, 6, 18, 7, m, bevel=False)
    a.line((10, 6), (18, 6), b)
    for x in (12, 15, 18):
        a.px(x, 7, h)
    a.rect(7, 4, 8, 9, STEEL); a.rect(20, 4, 21, 9, STEEL)
    # barrel
    a.poly([(21, 11), (26, 9), (30, 9), (30, 17), (26, 17), (21, 15)], B2)
    a.rect(28, 11, 29, 15, b, bevel=False); a.px(29, 13, WHITE)
    a.line((23, 12), (27, 11), m); a.line((23, 14), (27, 15), m)
    a.rect(6, 12, 9, 15, B1, bevel=False); a.line((7, 13), (8, 13), b)
    a.px(18, 12, ORANGE); a.px(18, 13, GOLD)
    grip(a, 7, 18, B1, -1)
    trigger(a, 13, 18)
    return a.finish()


def ray_gun():
    a = Art(); nc = neon('#46ffb0'); d, m, b, h = nc
    a.poly([(3, 12), (8, 8), (20, 9), (24, 12), (20, 16), (8, 17)], B3)
    a.poly([(1, 5), (6, 9), (6, 13), (3, 12)], B2)   # tail fin
    a.poly([(8, 5), (14, 5), (16, 9), (8, 9)], B2)   # top fin
    a.line((9, 6), (14, 6), m)
    a.rect(24, 11, 26, 13, B2)
    for x in (20, 23, 26):
        a.rect(x, 8, x + 1, 17, B4)
        a.line((x, 9), (x, 16), m)
    a.blob(29, 12, 2.5, nc)
    a.rect(10, 11, 17, 14, B0, bevel=False)
    a.line((11, 12), (16, 12), b); a.line((11, 13), (16, 13), m)
    grip(a, 6, 17, B1, -1)
    trigger(a, 12, 17)
    return a.finish()


def pulse_rifle():
    a = Art(); nc = neon('#38a8ff'); d, m, b, h = nc
    a.rect(8, 10, 24, 16, B3)
    a.poly([(1, 10), (8, 10), (8, 18), (4, 19), (1, 15)], B2)    # stock
    a.line((2, 12), (7, 12), B4)
    a.rect(24, 11, 29, 13, B2)
    for x in (25, 27):
        a.rect(x, 10, x, 14, B4)
    a.rect(29, 10, 30, 14, STEEL)
    a.rect(10, 7, 21, 9, B4)                                     # rail
    a.rect(12, 5, 14, 7, B2); a.px(13, 5, m)                      # sight
    a.rect(15, 16, 19, 23, B2)                                   # mag
    a.line((16, 17), (16, 22), b); a.line((18, 17), (18, 22), m)
    for x in (17, 19, 21):
        a.rect(x, 12, x + 1, 14, b, bevel=False)
    a.px(11, 12, ORANGE); a.px(11, 13, GOLD)
    grip(a, 9, 16, B1, -1)
    return a.finish()


def railgun():
    a = Art(); nc = neon('#ffe94a'); d, m, b, h = nc
    a.rect(5, 6, 29, 10, STEEL)
    a.rect(5, 6, 29, 7, SILVER)
    a.rect(5, 16, 29, 20, STEEL)
    a.rect(5, 19, 29, 20, B4)
    a.rect(6, 11, 29, 15, d, bevel=False)
    a.rect(6, 12, 29, 14, m, bevel=False)
    a.line((6, 13), (29, 13), b)
    for x in (7, 11, 15, 19, 23):
        a.px(x, 13, WHITE)
    for x in (10, 16, 22):
        a.rect(x, 5, x + 1, 21, B3)
        a.line((x, 6), (x, 20), B4)
    a.rect(1, 8, 5, 18, B2)
    a.rect(2, 11, 4, 15, B0, bevel=False); a.line((2, 13), (4, 13), b)
    a.poly([(26, 4), (31, 4), (31, 8), (29, 6)], B3)
    a.poly([(26, 22), (31, 22), (31, 18), (29, 20)], B3)
    grip(a, 3, 20, B1, -1) if False else None
    a.poly([(8, 21), (13, 21), (12, 26), (9, 29), (5, 29), (6, 25)], B1)
    return a.finish()


def quantum_sniper():
    a = Art(); nc = neon('#a07bff'); d, m, b, h = nc
    nc2 = neon('#38f0ff')
    a.rect(14, 11, 31, 13, B2)
    for x in (18, 22, 26, 30):
        a.rect(x, 10, x + 1, 14, B4)
    a.line((14, 12), (31, 12), m)
    a.rect(4, 9, 16, 16, B3)
    a.poly([(0, 9), (4, 9), (4, 17), (2, 21), (0, 17)], B2)
    # scope
    a.rect(8, 4, 21, 7, B2)
    a.rect(8, 4, 9, 7, STEEL); a.rect(20, 4, 21, 7, STEEL)
    a.rect(9, 5, 9, 6, nc2[2], bevel=False); a.rect(20, 5, 20, 6, nc2[2], bevel=False)
    a.line((11, 5), (18, 5), B4)
    a.rect(11, 7, 12, 9, B3); a.rect(17, 7, 18, 9, B3)
    # quantum core
    a.rect(6, 11, 10, 13, B0, bevel=False)
    a.line((7, 12), (9, 12), b); a.px(8, 12, WHITE)
    a.px(13, 10, nc2[2]); a.px(15, 15, nc2[2])
    a.rect(11, 16, 14, 22, B2); a.line((12, 17), (12, 21), m)
    a.rect(30, 9, 31, 14, STEEL)
    return a.finish()


def freeze_gun():
    a = Art(); nc = neon('#7fe6ff'); d, m, b, h = nc
    a.rect(8, 10, 22, 17, SILVER)
    a.rect(8, 10, 22, 11, WHITE)
    a.rect(9, 13, 17, 15, B2, bevel=False); a.line((10, 14), (16, 14), b)
    # coolant tank
    a.rect(3, 6, 12, 11, B2)
    a.rect(4, 7, 11, 10, d, bevel=False)
    a.rect(5, 8, 10, 9, m, bevel=False)
    a.px(6, 8, WHITE); a.px(9, 9, WHITE); a.px(8, 7, b)
    a.rect(2, 6, 3, 11, STEEL); a.rect(12, 6, 13, 11, STEEL)
    # nozzle
    a.poly([(22, 10), (27, 8), (30, 8), (30, 18), (27, 18), (22, 16)], WHITE)
    a.rect(28, 11, 29, 15, b, bevel=False)
    a.poly([(30, 9), (31, 7), (31, 11)], m); a.poly([(30, 17), (31, 19), (31, 14)], m)
    a.line((24, 12), (27, 11), m); a.line((24, 14), (27, 15), m)
    grip(a, 9, 17, B1, -1)
    trigger(a, 15, 17)
    return a.finish()


def lightning_gun():
    a = Art(); nc = neon('#ffe94a'); d, m, b, h = nc
    a.rect(5, 10, 20, 17, B3)
    a.rect(6, 8, 18, 9, B4)
    for x, y0, y1 in ((21, 6, 20), (24, 7, 19), (27, 8, 18)):
        a.rect(x, y0, x + 1, y1, STEEL)
        a.line((x, y0 + 1), (x, y1 - 1), m)
    a.rect(20, 12, 30, 14, B1, bevel=False)
    a.line((20, 13), (30, 13), b)
    a.lines([(30, 13), (31, 10), (29, 9), (31, 6)], WHITE)
    a.lines([(30, 13), (31, 16), (29, 17), (31, 20)], b)
    a.rect(8, 12, 14, 14, B0, bevel=False)
    a.lines([(9, 12), (10, 14), (11, 12), (12, 14), (13, 12)], b)
    a.px(16, 12, ORANGE); a.px(16, 13, GOLD)
    grip(a, 7, 17, B1, -1)
    trigger(a, 13, 17)
    return a.finish()


def shoulder_cannon():
    a = Art(); nc = neon('#ff7a1a'); d, m, b, h = nc
    a.rect(3, 8, 24, 18, B3)
    for x in (7, 12, 17):
        a.rect(x, 7, x + 1, 19, B4)
    a.poly([(24, 6), (30, 5), (30, 21), (24, 20)], B2)
    a.ell(25, 8, 30, 18, B0, bevel=False)
    a.ell(26, 10, 29, 16, m, bevel=False); a.ell(27, 11, 28, 15, b, bevel=False)
    a.rect(4, 10, 6, 16, B0, bevel=False); a.line((5, 11), (5, 15), b)
    a.rect(9, 11, 11, 15, B0, bevel=False); a.line((10, 12), (10, 14), m)
    a.line((13, 13), (16, 13), m)
    a.rect(9, 3, 16, 6, B2); a.rect(10, 4, 15, 5, nc[0], bevel=False); a.px(12, 4, b)  # sight
    a.poly([(8, 19), (18, 19), (16, 25), (10, 25)], B2)
    a.rect(11, 20, 15, 22, B1, bevel=False); a.line((12, 21), (14, 21), b)
    a.poly([(20, 19), (24, 19), (22, 28), (18, 28)], B1)
    return a.finish()


def grenade(nc, ring, style):
    a = Art(); d, m, b, h = nc
    a.ell(6, 8, 26, 28, B2)
    a.ell(8, 10, 24, 26, B3, bevel=False)
    a.ell(8, 10, 22, 24, B3)
    # equator band
    a.rect(6, 17, 26, 19, B1, bevel=False)
    a.glow_line((7, 18), (25, 18), nc, 1)
    # side plates
    a.poly([(9, 12), (13, 10), (12, 16), (9, 16)], B4)
    a.poly([(23, 12), (19, 10), (20, 16), (23, 16)], B4)
    if style == 'emp':
        a.lines([(16, 20), (14, 23), (17, 23), (15, 27)], WHITE)
        a.lines([(16, 20), (14, 23), (17, 23), (15, 27)], b)
        a.px(16, 20, WHITE)
        a.px(10, 22, m); a.px(22, 22, m)
    else:
        a.blob(16, 23, 3, nc)
        a.ellring(12, 19, 20, 27, B1, 1)
        a.blob(16, 23, 2, nc)
    # cap + pin + lever
    a.rect(12, 5, 20, 8, STEEL)
    a.rect(13, 3, 19, 5, B4)
    a.ellring(20, 1, 26, 7, SILVER, 1)
    a.line((21, 8), (24, 11), STEEL)
    a.poly([(19, 5), (25, 8), (26, 12), (23, 12), (21, 9)], B3)
    a.px(14, 4, b)
    return a.finish()


def emp_grenade():
    return grenade(neon('#38a8ff'), '#38a8ff', 'emp')


def plasma_grenade():
    return grenade(neon('#ff4fe8'), '#ff4fe8', 'plasma')


def energy_bow():
    a = Art(); nc = neon('#38f0ff'); d, m, b, h = nc
    cx, cy, r = 29.0, 16.0, 13.0
    pts = []
    for i in range(0, 25):
        t = math.radians(-76 + i * (152 / 24))
        pts.append((cx - r * math.cos(t), cy + r * math.sin(t)))
    a.lines(pts, B1, 5)
    a.lines(pts, B3, 3)
    a.lines(pts, B4, 1)
    # armour segments
    for i in (3, 8, 15, 20):
        x, y = pts[i]
        a.rect(int(x) - 1, int(y) - 1, int(x) + 2, int(y) + 2, STEEL)
    # glow limbs
    a.lines(pts[2:10], m, 1)
    a.lines(pts[14:23], m, 1)
    # tips (spikes)
    a.poly([(pts[0][0] + 1, pts[0][1] - 1), (pts[0][0] + 3, pts[0][1] - 2.5), (pts[0][0] + 4, pts[0][1] + 1)], SILVER)
    a.poly([(pts[-1][0] + 1, pts[-1][1] + 1), (pts[-1][0] + 3, pts[-1][1] + 2.5), (pts[-1][0] + 4, pts[-1][1] - 1)], SILVER)
    # grip
    a.rect(2, 12, 7, 20, B2)
    a.rect(3, 14, 6, 18, B0, bevel=False)
    a.gem(4.5, 16, 1.6, neon('#ff8a1c'))
    # string + energy arrow
    sx0, sy0 = int(pts[0][0]) + 3, int(pts[0][1]); sx1, sy1 = int(pts[-1][0]) + 3, int(pts[-1][1])
    a.line((sx0 + 1, sy0), (22, 16), m); a.line((sx1 + 1, sy1), (22, 16), m)
    a.line((8, 16), (28, 16), b)
    a.poly([(28, 14), (31, 16), (28, 18)], WHITE)
    a.px(22, 16, WHITE)
    return a.finish()


WEAPONS = {
    'laser_sword': laser_sword, 'plasma_sword': plasma_sword, 'vibro_blade': vibro_blade,
    'shock_gauntlet': shock_gauntlet, 'laser_pistol': laser_pistol, 'plasma_gun': plasma_gun,
    'ray_gun': ray_gun, 'pulse_rifle': pulse_rifle, 'railgun': railgun, 'quantum_sniper': quantum_sniper,
    'freeze_gun': freeze_gun, 'lightning_gun': lightning_gun, 'shoulder_cannon': shoulder_cannon,
    'emp_grenade': emp_grenade, 'plasma_grenade': plasma_grenade, 'energy_bow': energy_bow,
}
