"""The Paranoid Warrior's look (S1 look round): katana and scabbard textures, void and shadow Fortress armour.

    python -I mods/thaumic-concilium/tools/gen_samurai_look.py <workspace root>

1. Katana and scabbard, three metals: our own art for our own box model (client/mob/SamuraiKatana.java; the UV boxes below
   mirror it). The object: a single-edged curved blade with a paler tempered edge, a small flat guard, a grip bound in
   cord over pale ray skin so that a row of diamonds shows, and a lacquered scabbard with a metal mouth and end cap and
   a cord tied round a knob. Nothing is taken from Tainted Magic or Thaumcraft 4, whose art the original used.
2. Void and shadow armour: ALTERED COPIES of Thaumaturge's fortress_layer_1/2.png (used with its author's permission,
   credited in CREDITS.md). Plates and leather are re-toned through our own ramps; gold, gems and masks are kept.
   Skipped, with a message, when the unpacked host jar is not there.
"""
import bisect
import colorsys
import os
import sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools', 'art-style'))
from artkit import ramp, MATERIALS
from pngio import read_png, write_png

OUT = os.path.join(ROOT, 'mods', 'thaumic-concilium', 'src', 'main', 'resources', 'assets', 'thaumicconcilium', 'textures', 'entity', 'samurai')
HOST = os.path.join(ROOT, 'reference', 'unpacked', 'thaumaturge', 'assets', 'thaumaturge', 'textures', 'models', 'armor')

# ---------------------------------------------------------------- palettes (kit ramps: 0 outline .. 3 base .. 5 highlight)
METALS = {
    'thaumium': dict(blade=MATERIALS['thaumic_metal'], edge=ramp('b4aadc', shift=10, spread=0.8), wrap=MATERIALS['cloth'],
                     skin=MATERIALS['bone'], fitting=MATERIALS['brass'], lacquer=ramp('40221e', shift=8, spread=1.1),
                     cord=MATERIALS['cloth']),
    'void': dict(blade=MATERIALS['void_metal'], edge=ramp('9668dc', shift=10, spread=0.8), wrap=MATERIALS['ink'],
                 skin=MATERIALS['bone'], fitting=MATERIALS['gold'], lacquer=ramp('38205e', shift=8, spread=1.1),
                 cord=MATERIALS['primordial']),
    'shadow': dict(blade=ramp('26262e', shift=8, spread=1.0), edge=ramp('c2c2d2', shift=10, spread=0.7), wrap=ramp('2c2a36', shift=8, spread=0.8),
                   skin=ramp('8a7eaa', spread=0.8), fitting=MATERIALS['foil'], lacquer=ramp('1a1a20', shift=6, spread=1.1),
                   cord=ramp('5c3a8c', spread=0.9)),
}

W, H = 64, 32


def box(px, u, v, dx, dy, dz, fn):
    """Paint the six faces of a model box at texOffs (u, v). fn(face, a, j) -> colour.
    'side': a = 0 at the back of the blade (+z) .. dz-1 at the cutting edge (-z), j = 0 at the end nearest the point;
    'edge' / 'back': the narrow faces looking to -z / +z, a across, j as before; 'tip' / 'butt': the end caps."""
    def put(x, y, c):
        px[y * W + x] = c
    for j in range(dz):
        for a in range(dx):
            put(u + dz + a, v + j, fn('tip', a, j))
            put(u + dz + dx + a, v + j, fn('butt', a, j))
    for j in range(dy):
        for a in range(dz):
            put(u + a, v + dz + j, fn('side', a, j))
            put(u + dz + dx + a, v + dz + j, fn('side', dz - 1 - a, j))
        for a in range(dx):
            put(u + dz + a, v + dz + j, fn('edge', a, j))
            put(u + 2 * dz + dx + a, v + dz + j, fn('back', a, j))


def katana(name, p):
    px = [(0, 0, 0, 0)] * (W * H)
    blade, edge, wrap, skin, fit, lac, cord = p['blade'], p['edge'], p['wrap'], p['skin'], p['fitting'], p['lacquer'], p['cord']

    def blade_fn(face, a, j):
        if face == 'edge':
            return edge[5]
        if face == 'back':
            return blade[2]
        if face != 'side':
            return blade[3]
        if a == 0:                                   # the flat of the blade, by its back: a ridge line every few pixels
            return blade[4 if j % 4 == 1 else 3]
        return edge[5 if j % 3 == 0 else 4]          # the tempered edge, rippling

    def point_fn(face, a, j):
        if face == 'side' and a == 0:
            return blade[4]
        return blade_fn(face, a, j)

    box(px, 0, 0, 1, 9, 2, blade_fn)                 # blade section (three share it)
    box(px, 8, 0, 1, 5, 2, point_fn)                 # point, full width
    box(px, 16, 0, 1, 2, 1, lambda f, a, j: edge[5] if f in ('side', 'edge', 'tip') else blade[3])   # point, the last pixel
    box(px, 22, 0, 1, 2, 2, lambda f, a, j: fit[4 if j == 0 else 3] if f == 'side' else fit[2])       # blade collar

    def guard_fn(face, a, j):
        if face in ('tip', 'butt'):                  # the flat faces of the guard, 4 x 5: dark corners round it off
            corner = a in (0, 3) and j in (0, 4)
            centre = a in (1, 2) and j in (1, 2, 3)
            return fit[1] if corner else fit[2] if centre else fit[4 if face == 'tip' else 3]
        return fit[3 if face == 'side' else 2]
    box(px, 0, 12, 4, 1, 5, guard_fn)

    def grip_fn(face, a, j):
        if face in ('tip', 'butt'):
            return wrap[1]
        if j % 3 == 1 and a == (j // 3) % 2:         # ray skin showing between the crossings of the cord
            return skin[2 if face == 'side' else 1]
        return wrap[3 if (j + a) % 2 == 0 else 2]
    box(px, 0, 19, 2, 10, 2, grip_fn)
    box(px, 10, 19, 2, 1, 2, lambda f, a, j: fit[2] if f == 'butt' else fit[4] if f == 'side' else fit[3])   # pommel cap

    def saya_fn(face, a, j):
        if face in ('tip', 'butt'):
            return lac[1]
        if face == 'edge':
            return lac[3 if j % 5 == 2 else 2]
        if face == 'back':
            return lac[1]
        if a == 1:                                   # the gloss of the lacquer runs down the middle
            return lac[5 if j == 3 else 4 if j in (2, 4, 7) else 3]
        return lac[2 if a == 2 else 1 if j % 4 == 0 else 2]
    box(px, 32, 0, 2, 9, 3, saya_fn)
    box(px, 32, 13, 2, 2, 3, lambda f, a, j: fit[1] if f == 'tip' else fit[4 if (f == 'side' and a == 1) else 3] if f in ('side', 'edge') else fit[2])
    box(px, 44, 13, 2, 1, 3, lambda f, a, j: fit[5 if (f == 'side' and a == 1) else 4] if f in ('side', 'edge', 'butt') else fit[2])
    box(px, 32, 19, 2, 1, 3, lambda f, a, j: cord[4 if a % 2 == 0 else 3] if f in ('side', 'edge') else cord[2])
    box(px, 44, 19, 1, 2, 1, lambda f, a, j: cord[3 if j == 0 else 2])
    write_png(os.path.join(OUT, f'katana_{name}.png'), W, H, px)


for _name, _p in METALS.items():
    katana(_name, _p)

# ---------------------------------------------------------------- armour: altered copies of the host's Fortress texture
ARMOUR = {
    # plates, leather and straps
    'void': (ramp('38206c', shift=10, spread=1.25), ramp('221c34', shift=8, spread=0.9)),
    'shadow': (ramp('1b1b24', shift=6, spread=1.15), ramp('4c2270', shift=10, spread=0.9)),
}


def kind(r, g, b):
    h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    h *= 360
    if 200 <= h <= 300 and s >= 0.06 and v < 0.4:
        return 'plate', v
    if (h <= 30 or h >= 340) and s > 0.3 and v < 0.5:
        return 'leather', v
    return None, v


def along(tones, t):
    """A colour t (0..1) of the way from tone 0.6 to tone 4.2 of a ramp: the copy keeps the host's shading, in our tones."""
    x = 0.6 + 3.6 * t
    i = min(int(x), len(tones) - 2)
    f = x - i
    return tuple(round(tones[i][c] * (1 - f) + tones[i + 1][c] * f) for c in range(3))


def armour(name, plate, leather):
    for layer in ('fortress_layer_1.png', 'fortress_layer_2.png'):
        wid, hei, px = read_png(open(os.path.join(HOST, layer), 'rb').read())
        values = {'plate': [], 'leather': []}
        for r, g, b, a in px:
            if a:
                k, v = kind(r, g, b)
                if k:
                    values[k].append(v)
        for k in values:
            values[k].sort()
        out = []
        for r, g, b, a in px:
            k, v = kind(r, g, b) if a else (None, 0)
            if k:
                rank = bisect.bisect_left(values[k], v) / max(1, len(values[k]) - 1)   # the host's value, as its rank
                out.append(along(plate if k == 'plate' else leather, min(1.0, rank) ** 1.2) + (a,))
            else:
                out.append((r, g, b, a))
        write_png(os.path.join(OUT, layer.replace('fortress_', f'fortress_{name}_')), wid, hei, out)


if os.path.exists(os.path.join(HOST, 'fortress_layer_1.png')):
    for _name, (_plate, _leather) in ARMOUR.items():
        armour(_name, _plate, _leather)
else:
    print('unpacked Thaumaturge not found, armour variants not refreshed:', HOST)
print('samurai look written to', OUT)
