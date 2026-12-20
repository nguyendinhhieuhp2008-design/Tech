"""Tiny pixel-art toolkit: bevelled polygons, mirroring, outlines. 32x32 sprites."""
import math
from PIL import Image, ImageDraw, ImageOps

N = 32


def hx(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def shade(c, f):
    return (max(0, min(255, int(c[0] * f))), max(0, min(255, int(c[1] * f))), max(0, min(255, int(c[2] * f))), c[3] if len(c) > 3 else 255)


def mix(a, b, t):
    return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3)) + (255,)


# ---- palette -------------------------------------------------------------
B0 = hx('#090c16')   # near black
B1 = hx('#131a2e')
B2 = hx('#1e2845')
B3 = hx('#2d3b63')
B4 = hx('#445688')
B5 = hx('#6a80b0')
WHITE = hx('#eef7ff')
SILVER = hx('#bcd0e6')
STEEL = hx('#8397b8')
ORANGE = hx('#ff8a1c')
GOLD = hx('#ffd24a')
OUTLINE = hx('#05070d')


def neon(h):
    """returns (dark, mid, bright, hot) variants of a neon colour"""
    c = hx(h)
    return (shade(c, 0.45), shade(c, 0.8), mix(c, WHITE, 0.25), mix(c, WHITE, 0.8))


class Art:
    def __init__(self, n=N):
        self.n = n
        self.img = Image.new('RGBA', (n, n), (0, 0, 0, 0))

    # -- internals
    def _commit(self, layer, mirror):
        self.img.alpha_composite(layer)
        if mirror:
            self.img.alpha_composite(ImageOps.mirror(layer))

    def _new(self):
        return Image.new('RGBA', (self.n, self.n), (0, 0, 0, 0))

    # -- primitives
    def poly(self, pts, col, bevel=True, mirror=False, hi=1.38, lo=0.62):
        m = Image.new('L', (self.n, self.n), 0)
        ImageDraw.Draw(m).polygon([(float(x), float(y)) for x, y in pts], fill=255)
        mp = m.load()
        layer = self._new()
        lp = layer.load()
        n = self.n
        for y in range(n):
            for x in range(n):
                if not mp[x, y]:
                    continue
                c = col
                if bevel:
                    up = y > 0 and mp[x, y - 1]
                    dn = y < n - 1 and mp[x, y + 1]
                    lf = x > 0 and mp[x - 1, y]
                    rt = x < n - 1 and mp[x + 1, y]
                    top_left = (not up) or (not lf)
                    bot_right = (not dn) or (not rt)
                    if top_left and not bot_right:
                        c = shade(col, hi)
                    elif bot_right and not top_left:
                        c = shade(col, lo)
                lp[x, y] = c
        self._commit(layer, mirror)

    def rect(self, x0, y0, x1, y1, col, **kw):
        self.poly([(x0, y0), (x1, y0), (x1, y1), (x0, y1)], col, **kw)

    def line(self, p0, p1, col, w=1, mirror=False):
        layer = self._new()
        ImageDraw.Draw(layer).line([p0, p1], fill=col, width=w)
        self._commit(layer, mirror)

    def lines(self, pts, col, w=1, mirror=False):
        layer = self._new()
        ImageDraw.Draw(layer).line(pts, fill=col, width=w, joint='curve')
        self._commit(layer, mirror)

    def px(self, x, y, col, mirror=False):
        layer = self._new()
        if 0 <= x < self.n and 0 <= y < self.n:
            layer.putpixel((int(x), int(y)), col)
        self._commit(layer, mirror)

    def ell(self, x0, y0, x1, y1, col, bevel=True, mirror=False, **kw):
        m = Image.new('L', (self.n, self.n), 0)
        ImageDraw.Draw(m).ellipse([x0, y0, x1, y1], fill=255)
        mp = m.load()
        layer = self._new()
        lp = layer.load()
        n = self.n
        for y in range(n):
            for x in range(n):
                if not mp[x, y]:
                    continue
                c = col
                if bevel:
                    up = y > 0 and mp[x, y - 1]
                    lf = x > 0 and mp[x - 1, y]
                    dn = y < n - 1 and mp[x, y + 1]
                    rt = x < n - 1 and mp[x + 1, y]
                    if (not up) or (not lf):
                        if dn and rt:
                            c = shade(col, 1.35)
                    elif (not dn) or (not rt):
                        c = shade(col, 0.65)
                lp[x, y] = c
        self._commit(layer, mirror)

    def ellring(self, x0, y0, x1, y1, col, w=1, mirror=False):
        layer = self._new()
        ImageDraw.Draw(layer).ellipse([x0, y0, x1, y1], outline=col, width=w)
        self._commit(layer, mirror)

    def arc(self, box, a0, a1, col, w=1):
        layer = self._new()
        ImageDraw.Draw(layer).arc(box, a0, a1, fill=col, width=w)
        self._commit(layer, False)

    def glow_line(self, p0, p1, nc, w=1, mirror=False):
        """neon strip: dark edge, mid, bright core. nc = neon() tuple"""
        d, m, b, h = nc
        if w >= 3:
            self.line(p0, p1, d, w, mirror)
            self.line(p0, p1, m, w - 2, mirror)
            self.line(p0, p1, b, 1, mirror)
        elif w == 2:
            self.line(p0, p1, m, 2, mirror)
            self.line(p0, p1, b, 1, mirror)
        else:
            self.line(p0, p1, b, 1, mirror)

    def gem(self, cx, cy, r, nc):
        d, m, b, h = nc
        pts = [(cx, cy - r), (cx + r, cy), (cx, cy + r), (cx - r, cy)]
        self.poly(pts, m, bevel=False)
        self.poly([(cx, cy - r * 0.55), (cx + r * 0.55, cy), (cx, cy + r * 0.55), (cx - r * 0.55, cy)], b, bevel=False)
        self.px(int(cx), int(cy), h)

    def blob(self, cx, cy, r, nc):
        d, m, b, h = nc
        self.ell(cx - r, cy - r, cx + r, cy + r, d, bevel=False)
        self.ell(cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1, m, bevel=False)
        if r >= 2:
            self.ell(cx - r + 2, cy - r + 2, cx + r - 2, cy + r - 2, b, bevel=False)
        self.px(int(cx), int(cy), h)

    # -- finish
    def finish(self, outline=OUTLINE):
        n = self.n
        src = self.img.copy()
        sp = src.load()
        dp = self.img.load()
        for y in range(n):
            for x in range(n):
                if sp[x, y][3] > 0:
                    continue
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    xx, yy = x + dx, y + dy
                    if 0 <= xx < n and 0 <= yy < n and sp[xx, yy][3] > 0:
                        dp[x, y] = outline
                        break
        return self.img


def rot_uv(origin, d, p):
    """return a function mapping (u,v)->(x,y) for diagonal sprites"""
    def T(u, v):
        return (origin[0] + u * d[0] + v * p[0], origin[1] + u * d[1] + v * p[1])
    return T
