#!/usr/bin/env python3
"""
Generuje:
  - klatki ekranu tytulowego z tools/title.gif
  - tekstury kosmetykow (wings / hats / capes / back)
  - assets/katana/cosmetics.json (lista kosmetykow)
Uruchom z katalogu glownego repo:  python3 tools/gen_assets.py
Wymaga: pip install pillow
"""
import os, math, random, json
from PIL import Image, ImageDraw, ImageOps

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.normpath(os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'katana'))
COS = os.path.join(ASSETS, 'textures', 'cosmetics')
TITLE = os.path.join(ASSETS, 'textures', 'gui', 'title')
os.makedirs(COS, exist_ok=True)
os.makedirs(TITLE, exist_ok=True)


# ---------------------------------------------------------------- tytul
def title_frames():
    im = Image.open(os.path.join(HERE, 'title.gif'))
    n = im.n_frames
    for i in range(n):
        im.seek(i)
        im.convert('RGB').resize((854, 480), Image.LANCZOS).save(
            os.path.join(TITLE, f'frame_{i:03d}.png'), optimize=True)
    fps = round(1000 / (im.info.get('duration', 100) or 100))
    print(f'title: {n} klatek, ~{fps} fps')
    return n, fps


# ---------------------------------------------------------------- helpers
def lerp(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def jitter(c, x, y, amt, seed=0):
    n = ((x * 7349 + y * 9151 + seed * 131) % (2 * amt + 1)) - amt
    return tuple(max(0, min(255, v + n)) for v in c)


def faces(u, v, w, h, d):
    return [(u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h),
            (u + d, v + d, w, h), (u + d + w, v + d, d, h), (u + d + w + d, v + d, w, h)]


def fill_box(img, u, v, w, h, d, fn):
    px = img.load()
    for (x0, y0, fw, fh) in faces(u, v, w, h, d):
        for y in range(y0, y0 + fh):
            for x in range(x0, x0 + fw):
                if 0 <= x < img.width and 0 <= y < img.height:
                    px[x, y] = tuple(fn(x, y)) + (255,)


def fill_all(img, fn):
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            px[x, y] = tuple(fn(x, y)) + (255,)


def new(w=64, h=64):
    return Image.new('RGBA', (w, h), (0, 0, 0, 0))


# ---------------------------------------------------------------- wings
def paint_wing(kind, pal):
    W, H, S = 20, 24, 10
    big = Image.new('L', (W * S, H * S), 0)
    d = ImageDraw.Draw(big)

    colmap = {1: 0, 2: 1, 3: 2}

    def P(pts, idx):
        d.polygon([(x * S, y * S) for x, y in pts], fill=idx)

    if kind == 'feather':
        root = (19.0, 7.0)

        counter = [10]

        def feather(t, L, wd, pi):
            idx = counter[0]; counter[0] += 1; colmap[idx] = pi
            r = math.radians(t)
            dx, dy = -math.cos(r), math.sin(r)
            px_, py_ = -dy, dx
            p = lambda a, b: (root[0] + dx * L * a + px_ * wd * b, root[1] + dy * L * a + py_ * wd * b)
            P([p(0, .4), p(.55, .8), p(1, 0), p(.55, -.8), p(0, -.4)], idx)

        for t, L in zip([-44, -28, -12, 3, 18, 34, 50], [8, 12, 15, 16, 15, 13, 10]):
            feather(t, L, 2.6, 2)
        for i, (t, L) in enumerate(zip([-58, -42, -26, -10, 6, 22, 38, 54], [9, 14, 18, 20, 19, 17, 14, 11])):
            feather(t, L, 2.0, i % 2)
    elif kind == 'bat':
        P([(19, 6.5), (14, 1), (7, -.5), (.5, .5), (2.5, 8), (5, 6.5), (6.5, 13.5), (9.5, 11),
           (11, 18), (14, 14), (15.5, 20), (18, 13), (19, 10)], 1)
        for a, b in [((19, 7), (.5, .5)), ((19, 7), (2.5, 8)), ((19, 7), (6.5, 13.5)),
                     ((19, 7), (11, 18)), ((19, 7), (15.5, 20))]:
            d.line([(a[0] * S, a[1] * S), (b[0] * S, b[1] * S)], fill=2, width=int(S * 1.1))
        d.line([(19 * S, 6.5 * S), (14 * S, 1 * S), (.5 * S, .5 * S)], fill=2, width=int(S * 1.4))
    else:  # butterfly
        d.ellipse([(1) * S, (0) * S, 20 * S, 13 * S], fill=1)
        d.ellipse([6.5 * S, 10 * S, 19.5 * S, 21 * S], fill=2)
        for cx, cy, r in [(6, 5, 2.2), (12, 8, 1.6), (13, 15.5, 2.2), (16, 4, 1.4)]:
            d.ellipse([(cx - r) * S, (cy - r) * S, (cx + r) * S, (cy + r) * S], fill=3)

    small = big.resize((W, H), Image.NEAREST)
    sp = small.load()
    out = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    op = out.load()
    for y in range(H):
        for x in range(W):
            idx = sp[x, y]
            if not idx:
                continue
            t = (19 - x) / 19.0
            base = pal['abc'][colmap.get(idx, 0)]
            c = lerp(base, pal['tip'], t * 0.8)
            c = jitter(c, x, y, 6)
            nb = [(x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)]
            edge = any((nx < 0 or ny < 0 or nx >= W or ny >= H or sp[nx, ny] == 0) for nx, ny in nb)
            inner = any((0 <= nx < W and 0 <= ny < H and sp[nx, ny] > idx) for nx, ny in nb)
            if edge:
                c = pal['edge']
            elif inner:
                c = lerp(c, pal['edge'], .55)
            elif y > 0 and sp[x, y - 1] == 0:
                c = lerp(c, (255, 255, 255), .25)
            op[x, y] = c + (255,)
    return out


def wing_texture(name, kind, pal):
    img = paint_wing(kind, pal)
    tex = new(64, 64)
    tex.paste(img, (22, 1))                 # tylna (widoczna) sciana
    tex.paste(ImageOps.mirror(img), (1, 1))  # przednia sciana
    tex.save(os.path.join(COS, name + '.png'))


# ---------------------------------------------------------------- capes
def cape_pixels(style):
    W, H = 10, 16
    img = Image.new('RGBA', (W, H))
    px = img.load()
    rnd = random.Random(style)
    for y in range(H):
        for x in range(W):
            t = y / (H - 1)
            if style == 'sun':
                c = lerp((14, 14, 16), (34, 32, 36), t)
                if math.hypot(x - 4.5, y - 5) < 3.6: c = (212, 24, 36)
                if abs((x - 9) + (y - 2) * .55) < .7 and y > 3: c = (240, 240, 240)
                if y >= 14: c = (170, 16, 26)
                if y == 13: c = (235, 235, 235)
            elif style == 'sakura':
                c = lerp((40, 22, 48), (18, 10, 26), t)
            elif style == 'galaxy':
                c = lerp((24, 10, 66), (80, 22, 118), (math.sin(x * .6 + y * .35) + 1) / 2)
            elif style == 'inferno':
                v = t * 1.25 + .22 * math.sin(x * 1.7 + y * .5) - .12
                c = (30, 5, 5) if v < .3 else (170, 25, 10) if v < .55 else (240, 110, 15) if v < .8 else (255, 222, 70)
            elif style == 'cyber':
                c = (10, 12, 30)
                if x % 4 == 1: c = (0, 190, 220)
                if y % 4 == 1: c = (210, 0, 140)
                if y >= 14: c = (0, 240, 255)
            else:  # moon
                c = lerp((8, 14, 40), (26, 40, 84), t)
                if math.hypot(x - 5.5, y - 5) < 3.6 and math.hypot(x - 7.2, y - 4) > 3.1: c = (244, 244, 214)
            px[x, y] = jitter(c, x, y, 3) + (255,)
    if style == 'sakura':
        for _ in range(14):
            x, y = rnd.randint(0, 9), rnd.randint(0, 15)
            px[x, y] = (255, 176, 206, 255)
            if x < 9: px[x + 1, y] = (255, 218, 232, 255)
    if style in ('galaxy', 'moon'):
        for _ in range(12 if style == 'galaxy' else 8):
            x, y = rnd.randint(0, 9), rnd.randint(0, 15)
            if px[x, y][2] < 200 or style == 'galaxy':
                px[x, y] = (255, 255, 255, 255) if rnd.random() > .3 else (150, 240, 255, 255)
    return img


def cape_texture(name, style, edge):
    img = cape_pixels(style)
    tex = new(64, 32)
    tex.paste(img, (12, 1))
    tex.paste(ImageOps.mirror(img), (1, 1))
    px = tex.load()
    for (x0, y0, w, h) in [(1, 0, 20, 1), (0, 1, 1, 16), (11, 1, 1, 16)]:
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                px[x, y] = edge + (255,)
    tex.save(os.path.join(COS, name + '.png'))


# ---------------------------------------------------------------- hats
def tex_kasa():
    t = new()
    fill_all(t, lambda x, y: jitter((190, 160, 90) if (x + y) % 4 == 0 else (224, 198, 122), x, y, 6))
    return t


def tex_horns(base, tip):
    t = new()
    fill_all(t, lambda x, y: jitter(base, x, y, 8))
    fill_box(t, 0, 8, 1, 3, 1, lambda x, y: tip)
    return t


def tex_ears(base, tip):
    t = new()
    fill_all(t, lambda x, y: jitter(base, x, y, 5))
    fill_box(t, 0, 8, 2, 2, 1, lambda x, y: tip)
    return t


def tex_solid(base, hi=None):
    t = new()
    fill_all(t, lambda x, y: jitter(hi if hi and (x + 2 * y) % 7 == 0 else base, x, y, 6))
    return t


def tex_tophat():
    t = new()
    black = lambda x, y: jitter((20, 20, 24), x, y, 4)
    fill_box(t, 0, 0, 12, 1, 12, black)
    fill_box(t, 0, 16, 8, 7, 8, black)
    fill_box(t, 0, 34, 8, 2, 8, lambda x, y: jitter((190, 20, 32), x, y, 5))
    return t


# ---------------------------------------------------------------- back items
def tex_katana(saya, wrap, wrap2):
    t = new()
    # kaboid 1x20x1  -> v=1..21 ; rekojesc v1..7, saya v7..21
    def f(x, y):
        if y <= 6:
            return wrap if y % 2 == 0 else wrap2
        if y >= 20: return (200, 200, 210)
        return lighten(saya, .12) if x == 1 else saya
    fill_box(t, 0, 0, 1, 20, 1, f)
    fill_box(t, 8, 0, 3, 1, 3, lambda x, y: (222, 178, 60))
    return t


def lighten(c, a): return lerp(c, (255, 255, 255), a)


def tex_backpack():
    t = new()
    def f(x, y):
        c = (120, 78, 40)
        if y in (5, 6, 7) and x < 24: c = (92, 58, 30)
        if 11 <= x <= 12 and 6 <= y <= 9: c = (225, 180, 60)
        return jitter(c, x, y, 7)
    fill_box(t, 0, 0, 8, 10, 4, f)
    fill_box(t, 0, 16, 6, 3, 1, lambda x, y: jitter((140, 92, 48), x, y, 6))
    return t


def tex_quiver():
    t = new()
    fill_box(t, 0, 0, 3, 10, 3, lambda x, y: jitter((96, 62, 34) if y % 4 else (50, 30, 18), x, y, 6))
    fill_box(t, 0, 16, 1, 3, 1, lambda x, y: (206, 168, 104) if y > 17 else (200, 30, 40))
    return t


# ---------------------------------------------------------------- build
def main():
    frames, fps = title_frames()
    items = []

    def add(id_, type_, name, rarity, model, glow=False):
        items.append(dict(id=id_, type=type_, name=name, rarity=rarity, model=model, glow=glow))

    # wings
    wing_texture('wings_angel', 'feather', dict(abc=[(255, 255, 255), (228, 234, 248), (205, 216, 242)], tip=(180, 198, 235), edge=(140, 155, 190)))
    wing_texture('wings_raven', 'feather', dict(abc=[(38, 32, 50), (62, 46, 84), (24, 20, 32)], tip=(90, 50, 120), edge=(12, 10, 18)))
    wing_texture('wings_demon', 'bat', dict(abc=[(130, 16, 28), (40, 10, 14), (130, 16, 28)], tip=(80, 8, 16), edge=(20, 4, 8)))
    wing_texture('wings_neon', 'feather', dict(abc=[(0, 235, 255), (255, 0, 190), (120, 90, 255)], tip=(255, 255, 255), edge=(255, 255, 255)))
    wing_texture('wings_dragon', 'bat', dict(abc=[(34, 140, 76), (14, 60, 34), (34, 140, 76)], tip=(20, 90, 50), edge=(235, 190, 60)))
    wing_texture('wings_butterfly', 'butterfly', dict(abc=[(255, 130, 195), (140, 160, 255), (255, 255, 255)], tip=(190, 100, 230), edge=(70, 30, 90)))
    add('wings_angel', 'wings', 'Angel Wings', 'rare', 'wings')
    add('wings_raven', 'wings', 'Raven Wings', 'epic', 'wings')
    add('wings_demon', 'wings', 'Demon Wings', 'epic', 'wings')
    add('wings_neon', 'wings', 'Neon Wings', 'legendary', 'wings', True)
    add('wings_dragon', 'wings', 'Dragon Wings', 'legendary', 'wings')
    add('wings_butterfly', 'wings', 'Butterfly Wings', 'rare', 'wings')

    # capes
    for id_, style, edge, name, rar in [
        ('cape_sun', 'sun', (90, 8, 14), 'Rising Sun Cape', 'epic'),
        ('cape_sakura', 'sakura', (20, 10, 26), 'Sakura Cape', 'rare'),
        ('cape_galaxy', 'galaxy', (14, 6, 40), 'Galaxy Cape', 'legendary'),
        ('cape_inferno', 'inferno', (90, 12, 6), 'Inferno Cape', 'epic'),
        ('cape_cyber', 'cyber', (0, 90, 110), 'Cyber Cape', 'rare'),
        ('cape_moon', 'moon', (6, 10, 28), 'Moonlight Cape', 'common')]:
        cape_texture(id_, style, edge)
        add(id_, 'cape', name, rar, 'cape')

    # hats
    tex_kasa().save(os.path.join(COS, 'hat_kasa.png'))
    tex_horns((150, 16, 26), (240, 232, 210)).save(os.path.join(COS, 'hat_horns.png'))
    tex_ears((28, 28, 34), (232, 132, 162)).save(os.path.join(COS, 'hat_cat_ears.png'))
    tex_ears((232, 122, 32), (252, 252, 252)).save(os.path.join(COS, 'hat_fox_ears.png'))
    tex_solid((255, 232, 130), (255, 255, 210)).save(os.path.join(COS, 'hat_halo.png'))
    tex_solid((238, 190, 44), (255, 236, 150)).save(os.path.join(COS, 'hat_crown.png'))
    tex_tophat().save(os.path.join(COS, 'hat_tophat.png'))
    add('hat_kasa', 'hat', 'Kasa (Straw Hat)', 'common', 'kasa')
    add('hat_horns', 'hat', 'Oni Horns', 'epic', 'horns')
    add('hat_cat_ears', 'hat', 'Cat Ears', 'rare', 'ears')
    add('hat_fox_ears', 'hat', 'Kitsune Ears', 'epic', 'ears')
    add('hat_halo', 'hat', 'Halo', 'legendary', 'halo', True)
    add('hat_crown', 'hat', 'Crown', 'legendary', 'crown')
    add('hat_tophat', 'hat', 'Top Hat', 'common', 'tophat')

    # back
    tex_katana((18, 18, 22), (150, 20, 30), (30, 30, 34)).save(os.path.join(COS, 'back_katana_kuro.png'))
    tex_katana((160, 18, 28), (20, 20, 24), (50, 50, 56)).save(os.path.join(COS, 'back_katana_aka.png'))
    tex_backpack().save(os.path.join(COS, 'back_backpack.png'))
    tex_quiver().save(os.path.join(COS, 'back_quiver.png'))
    add('back_katana_kuro', 'back', 'Katana (Kuro)', 'legendary', 'katana')
    add('back_katana_aka', 'back', 'Katana (Aka)', 'legendary', 'katana')
    add('back_backpack', 'back', 'Backpack', 'common', 'backpack')
    add('back_quiver', 'back', 'Quiver', 'rare', 'quiver')

    with open(os.path.join(ASSETS, 'cosmetics.json'), 'w', encoding='utf-8') as f:
        json.dump(items, f, indent=2)
    print(f'cosmetics: {len(items)} sztuk')
    return frames, fps


if __name__ == '__main__':
    main()
