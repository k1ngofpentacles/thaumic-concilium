"""C4b look 1: the Small Folk's skin (the wick) and its glow layer.

    python -I mods/thaumic-concilium/tools/gen_c4b_fae_art.py <workspace root>

Writes assets/thaumicconcilium/textures/entity/fae.png (64x64, base) and fae_glow.png (the same layout, only the chest slit,
drawn in the light colour; the renderer draws it with RenderType.eyes while the fae is lit). The base texture carries the
slit in its spent colour, so a fae with no light shows a dark grey-blue slit and the glow layer is skipped.

The object: a captive of the crimson cult, a small grey-buff body (silverwood ramp, grimed toward brown-grey), a burlap rag
over the back and in two strips down the front leaving the one-pixel slit, an iron collar with a small gold tag, a broken
shackle on one ankle, black eyes and no mouth. The held things are our own boxes (client/mob/FaeModel.java; the UV boxes below
mirror it): a reed pipe with two dark bands and a pale bead, a bell chime of timber with three brass bells on hemp threads, a
jaw harp (iron fork, brass tongue). Palette: docs/concepts/fae/round2/NOTES.md. No pixel is taken from any other mod.
"""
import os
import sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools', 'art-style'))
from artkit import MATERIALS
from pngio import write_png

OUT = os.path.join(ROOT, 'mods', 'thaumic-concilium', 'src', 'main', 'resources', 'assets', 'thaumicconcilium', 'textures', 'entity')
W = H = 64

LIGHT = (0xd9, 0xe6, 0xff, 255)   # the wellspring's light, lit
SPENT = (0x59, 0x60, 0x7a, 255)   # the same slit with no vis in it
INK = (18, 16, 22, 255)
IRON_HI = (0x48, 0x48, 0x4e, 255)


def grime(c, k):
    """Pull a colour toward a dull brown-grey: nothing on a captive is clean."""
    return (round(c[0] * k + 52 * (1 - k)), round(c[1] * k + 46 * (1 - k)), round(c[2] * k + 42 * (1 - k)), 255)


SKIN = [grime(c, 0.8) for c in MATERIALS['silverwood']]
RAG = [grime(c, 0.7) for c in MATERIALS['burlap']]
OAK = [grime(c, 0.85) for c in MATERIALS['hewn_oak']]
REED = [grime(c, 0.95) for c in MATERIALS['parchment']]   # pale straw: the one pale warm thing on the fae
HOLE = grime(MATERIALS['seasoned_timber'][0], 0.9)
TIMBER = [grime(c, 0.9) for c in MATERIALS['seasoned_timber']]
IRON = MATERIALS['wrought_iron']
CHAR = MATERIALS['char']
BRASS = MATERIALS['brass']
GOLD = MATERIALS['gold']
HEMP = MATERIALS['hemp']
BONE = MATERIALS['silverwood']

# tone offset per face: light from the top left
SHADE = {'top': 1, 'front': 0, 'right': 0, 'left': -1, 'back': -1, 'bottom': -2}


def noise(x, y, seed):
    n = (x * 73856093) ^ (y * 19349663) ^ (seed * 83492791)
    return ((n >> 7) & 0xff) / 255.0


def box(px, u, v, dx, dy, dz, ramp, tone=3, seed=1, grain=0.12, fn=None):
    """Paint the six faces of a vanilla-unwrapped box at texOffs (u, v). fn(face, a, j) may return a colour or None."""
    def put(x, y, face, a, j):
        c = fn(face, a, j) if fn else None
        if c is None:
            t = tone + SHADE[face]
            r = noise(x, y, seed)
            if r < grain:
                t -= 1
            elif r > 1 - grain:
                t += 1
            c = ramp[max(0, min(5, t))]
        px[y * W + x] = c
    for j in range(dz):
        for a in range(dx):
            put(u + dz + a, v + j, 'top', a, j)
            put(u + dz + dx + a, v + j, 'bottom', a, j)
    for j in range(dy):
        for a in range(dz):
            put(u + a, v + dz + j, 'right', a, j)
            put(u + dz + dx + a, v + dz + j, 'left', a, j)
        for a in range(dx):
            put(u + dz + a, v + dz + j, 'front', a, j)
            put(u + 2 * dz + dx + a, v + dz + j, 'back', a, j)


def base():
    px = [(0, 0, 0, 0)] * (W * H)
    # head 5x5x5: black eyes (1 wide, 2 tall, columns 1 and 3), no mouth
    def head(face, a, j):
        if face == 'front' and a in (1, 3) and j in (2, 3):
            return INK
        return None
    box(px, 0, 0, 5, 5, 5, SKIN, 3, 1, fn=head)
    # body 3x5x2: the slit is the middle column of the front, rows 2..4
    def body(face, a, j):
        if face == 'front' and a == 1 and 2 <= j <= 4:
            return SPENT
        return None
    box(px, 0, 10, 3, 5, 2, SKIN, 2, 2, fn=body)
    box(px, 20, 0, 1, 4, 1, SKIN, 2, 3)            # leg (the left one is the same, mirrored)
    box(px, 24, 0, 1, 5, 1, SKIN, 2, 4)            # arm
    box(px, 28, 0, 1, 2, 4, SKIN, 2, 5)            # ear
    # collar (iron, near black, one highlight on its top face), tag (gold)
    def collar(face, a, j):
        return IRON_HI if face == 'top' and a == 1 and j == 0 else None
    box(px, 0, 17, 4, 1, 3, IRON, 2, 6, fn=collar)
    box(px, 14, 17, 1, 1, 1, GOLD, 3, 7, grain=0)
    # rag: back piece and the two front strips (one drawing, the left strip is the same)
    box(px, 10, 10, 4, 5, 1, RAG, 2, 8, grain=0.2)
    box(px, 20, 10, 1, 5, 1, RAG, 2, 9, grain=0.2)
    # shackle: ring and the trailing link (two links share it)
    box(px, 30, 10, 2, 1, 2, IRON, 2, 10)
    box(px, 30, 13, 1, 1, 2, IRON, 2, 11)
    # reed pipe: pale straw (the one pale warm thing on the fae, so it reads apart from the rag behind it), two dark bands, a bone bead
    def pipe(face, a, j):
        # three finger holes on the face turned out from the back (the unwrap's first strip) and on the one turned up
        along = a if face in ('right', 'left') else j
        return HOLE if face in ('right', 'top') and along in (2, 4, 6) else None
    box(px, 0, 22, 1, 1, 9, REED, 3, 12, grain=0.08, fn=pipe)
    box(px, 20, 22, 1, 1, 1, TIMBER, 1, 13, grain=0)
    box(px, 24, 22, 1, 1, 1, BONE, 4, 14, grain=0)
    # bell chime: stem, crossbar, bell, three threads of unequal length
    box(px, 28, 22, 1, 6, 1, TIMBER, 3, 15)
    box(px, 32, 22, 7, 1, 1, OAK, 3, 16)
    box(px, 48, 22, 1, 1, 1, BRASS, 3, 17, grain=0)
    for k, (u, n) in enumerate(((52, 2), (56, 3), (60, 4))):
        box(px, u, 22, 1, n, 1, HEMP, 2, 18 + k, grain=0.1)
    # jaw harp (half-pixel boxes): thong, the iron bow (top, side, shoulder) and arm, the brass tongue and its trigger
    box(px, 0, 34, 1, 1, 1, HEMP, 2, 21, grain=0)
    box(px, 4, 34, 5, 1, 1, IRON, 4, 22, grain=0.1)
    box(px, 16, 34, 1, 2, 1, IRON, 3, 23, grain=0)
    box(px, 20, 34, 2, 1, 1, IRON, 3, 24, grain=0)
    box(px, 26, 34, 1, 3, 1, IRON, 4, 25, grain=0.1)
    box(px, 30, 34, 1, 7, 1, BRASS, 4, 26, grain=0)
    box(px, 34, 34, 1, 1, 2, BRASS, 4, 27, grain=0)
    return px


def glow():
    px = [(0, 0, 0, 0)] * (W * H)
    for j in range(2, 5):                           # the body's front face starts at (2, 10 + 2)
        px[(10 + 2 + j) * W + (2 + 1)] = LIGHT
    return px


write_png(os.path.join(OUT, 'fae.png'), W, H, base())
write_png(os.path.join(OUT, 'fae_glow.png'), W, H, glow())
print('fae textures written')
