"""C4b look 4: the caravan ravager's cult gear (model layout and texture).

    python -I mods/thaumic-concilium/tools/gen_c4b_ravager_gear_art.py <workspace root>

Writes, from the one box list below:
  * src/main/java/.../client/mob/RavagerGearParts.java : the generated part tree (LayerDefinition), two parts: `blanket` (in the
    ravager model's own space, the body does not animate) and `collar` (in the NECK part's local space: the layer turns the pose with the
    ravager's neck, which lunges when it bites);
  * textures/entity/ravager_gear.png : the atlas (one slot per distinct material and size, shelf packed).
The ravager's own model and texture stay vanilla. Coordinates are vanilla's model space (x, y DOWN from the 24 line, z with the ravager's
rear at +z); the body is x +-7, y -12..8, z -8..8 (torso) and x +-6, y -10..8, z 8..21 (rump); the neck pivots at (0, -7, 5.5).
Cult cloth red and dull gold from the Concilium palette (docs/concepts/fae/round2/NOTES.md); wrought iron from the art kit.
The cart is joined to the ravager by a girth strap with an iron ring under the belly (lq-247); the cart's pole is pinned through it.
The trace chains from the collar (second in the drop order) are not built: the cart's pole ends under the ravager's belly, 1 pixel under the body between
its front legs (the cart sits 2.5 blocks behind the ravager's origin, its pole 44 pixels forward of the cart), so a chain from the collar's
side cannot reach it without passing through a front leg or the flank. No pixel is taken from any other mod.
"""
import os
import sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools', 'art-style'))
from artkit import MATERIALS  # noqa: F401  (kit import keeps the style lint's source of truth in view)
from pngio import write_png

MOD = os.path.join(ROOT, 'mods', 'thaumic-concilium', 'src', 'main')
OUT = os.path.join(MOD, 'resources', 'assets', 'thaumicconcilium', 'textures', 'entity')
JAVA = os.path.join(MOD, 'java', 'dev', 'movingcastle', 'thaumicconcilium', 'client', 'mob', 'RavagerGearParts.java')


def hexc(s):
    return (int(s[1:3], 16), int(s[3:5], 16), int(s[5:7], 16), 255)


def pad(r):
    r = list(r)
    while len(r) < 6:
        r.append(r[-1])
    return r


RED = pad(hexc(c) for c in ("#150201", "#4e281a", "#832027", "#8c252c", "#95272e"))
CGOLD = pad(hexc(c) for c in ("#aa7a02", "#c78312", "#ce932e", "#d6af39"))
CIRON = pad(hexc(c) for c in ("#0c0c0c", "#1a1a1a", "#1e1e20", "#2a2a2e", "#48484e"))

# material: (ramp, base tone, grain)
MAT = {
    # The blanket's cloth (lq-247): both names sit on tone 3, so with the face shading the cloth runs #832027..#95272e and
    # only a stray grain pixel reaches #4e281a. At tones 2 and 1 the flanks' far faces fell to the ramp's #150201: nearly black.
    'RED2': (RED, 3, 0.10),
    'RED1': (RED, 3, 0.10),
    'CGOLD2': (CGOLD, 2, 0.0),
    'CIRON3': (CIRON, 3, 0.08),
    'CIRON4': (CIRON, 4, 0.08),
    'STRAP': (MATERIALS['leather'], 2, 0.10),
}
SHADE = {'top': 1, 'front': 0, 'right': 0, 'left': -1, 'back': -1, 'bottom': -2}

# (part, (x, y, z), (dx, dy, dz), material); vanilla model space, see the header
BOXES = [
    # the blanket: over the torso and the rump, drapes down both flanks, a gold hem at their foot and along the front edge
    ('blanket', (-7.8, -12.9, -6.0), (15.6, 0.9, 14.0), 'RED2'),
    ('blanket', (-6.8, -10.9, 8.0), (13.6, 0.9, 13.8), 'RED2'),
    ('blanket', (7.0, -12.5, -6.0), (0.9, 11.0, 14.0), 'RED1'),
    ('blanket', (-7.9, -12.5, -6.0), (0.9, 11.0, 14.0), 'RED1'),
    ('blanket', (6.0, -10.5, 8.0), (0.9, 9.0, 13.8), 'RED1'),
    ('blanket', (-6.9, -10.5, 8.0), (0.9, 9.0, 13.8), 'RED1'),
    ('blanket', (6.95, -2.7, -6.0), (1.0, 1.2, 14.0), 'CGOLD2'),
    ('blanket', (-7.95, -2.7, -6.0), (1.0, 1.2, 14.0), 'CGOLD2'),
    ('blanket', (5.95, -2.7, 8.0), (1.0, 1.2, 13.8), 'CGOLD2'),
    ('blanket', (-6.95, -2.7, 8.0), (1.0, 1.2, 13.8), 'CGOLD2'),
    ('blanket', (-7.85, -13.0, -6.4), (15.7, 1.1, 0.9), 'CGOLD2'),
    # the girth strap (lq-247, the user: the cart must read as attached): dark leather round the chest just behind the front legs, over the
    # blanket and under the belly, a gold buckle on each flank below the hem, and under the belly an iron ring the cart's pole is pinned
    # through (the ring's hole is 12.5 to 14.7 pixels above the ground, 2.3 behind the ravager's middle: the pole's height and reach)
    ('blanket', (-8.3, -13.5, 1.0), (16.6, 0.6, 2.6), 'STRAP'),
    ('blanket', (7.9, -13.5, 1.0), (0.6, 22.0, 2.6), 'STRAP'),
    ('blanket', (-8.5, -13.5, 1.0), (0.6, 22.0, 2.6), 'STRAP'),
    ('blanket', (-8.5, 8.0, 1.0), (17.0, 0.6, 2.6), 'STRAP'),
    ('blanket', (8.4, 1.0, 1.3), (0.5, 2.5, 2.0), 'CGOLD2'),
    ('blanket', (-8.9, 1.0, 1.3), (0.5, 2.5, 2.0), 'CGOLD2'),
    ('blanket', (-2.0, 8.6, 1.8), (4.0, 0.7, 1.0), 'CIRON4'),
    ('blanket', (-2.0, 9.3, 1.8), (0.9, 2.2, 1.0), 'CIRON4'),
    ('blanket', (1.1, 9.3, 1.8), (0.9, 2.2, 1.0), 'CIRON4'),
    ('blanket', (-2.0, 11.5, 1.8), (4.0, 0.7, 1.0), 'CIRON4'),
    # the collar: an iron ring at the neck's base, behind the head (neck-local: world z -9..-6, y -12.8..8.8), with a stud each side
    ('collar', (-7.8, -5.8, -14.5), (15.6, 1.0, 3.0), 'CIRON3'),
    ('collar', (-7.8, 14.8, -14.5), (15.6, 1.0, 3.0), 'CIRON3'),
    ('collar', (6.8, -4.8, -14.5), (1.0, 19.6, 3.0), 'CIRON3'),
    ('collar', (-7.8, -4.8, -14.5), (1.0, 19.6, 3.0), 'CIRON3'),
    ('collar', (7.8, 3.6, -14.0), (0.5, 2.4, 2.0), 'CIRON4'),
    ('collar', (-8.3, 3.6, -14.0), (0.5, 2.4, 2.0), 'CIRON4'),
]


def noise(x, y, seed):
    n = (x * 73856093) ^ (y * 19349663) ^ (seed * 83492791)
    return ((n >> 7) & 0xff) / 255.0


def isz(v):
    return max(1, int(round(v)))


def key_of(b):
    return (b[3], isz(b[2][0]), isz(b[2][1]), isz(b[2][2]))


slots = {}
for b in BOXES:
    slots.setdefault(key_of(b), None)
TEX_W = 128
order = sorted(slots, key=lambda k: (-(k[2] + k[3]), k))
x = y = shelf = 0
for k in order:
    w, h = 2 * (k[3] + k[1]), k[3] + k[2]
    if x + w > TEX_W:
        x, y, shelf = 0, y + shelf, 0
    slots[k] = (x, y, w, h)
    x += w
    shelf = max(shelf, h)
TEX_H = ((y + shelf + 15) // 16) * 16


def paint(px, key, u, v, seed):
    mat, dx, dy, dz = key
    ramp, tone, grain = MAT[mat]

    def put(xx, yy, face):
        t = tone + SHADE[face]
        r = noise(xx, yy, seed)
        if r < grain:
            t -= 1
        elif r > 1 - grain:
            t += 1
        px[yy * TEX_W + xx] = ramp[max(0, min(5, t))]
    for j in range(dz):
        for a in range(dx):
            put(u + dz + a, v + j, 'top')
            put(u + dz + dx + a, v + j, 'bottom')
    for j in range(dy):
        for a in range(dz):
            put(u + a, v + dz + j, 'right')
            put(u + dz + dx + a, v + dz + j, 'left')
        for a in range(dx):
            put(u + dz + a, v + dz + j, 'front')
            put(u + 2 * dz + dx + a, v + dz + j, 'back')


base = [(0, 0, 0, 0)] * (TEX_W * TEX_H)
for n, k in enumerate(order):
    u, v, _, _ = slots[k]
    paint(base, k, u, v, n + 1)
os.makedirs(OUT, exist_ok=True)
write_png(os.path.join(OUT, 'ravager_gear.png'), TEX_W, TEX_H, base)


def f(v):
    s = ('%.4f' % v).rstrip('0').rstrip('.')
    return (s if s not in ('', '-0') else '0') + 'F'


lines = []
for part in ('blanket', 'collar'):
    cubes = ''
    for b in BOXES:
        if b[0] != part:
            continue
        k = key_of(b)
        u, v, _, _ = slots[k]
        at, size = b[1], b[2]
        ints = (k[1], k[2], k[3])
        grow = [(size[i] - ints[i]) / 2.0 for i in range(3)]
        cubes += '\n                .texOffs(%d, %d).addBox(%s, %s, %s, %s, %s, %s, new CubeDeformation(%s, %s, %s))' % (
            u, v, f(at[0] + grow[0]), f(at[1] + grow[1]), f(at[2] + grow[2]), f(ints[0]), f(ints[1]), f(ints[2]),
            f(grow[0]), f(grow[1]), f(grow[2]))
    lines.append('        root.addOrReplaceChild("%s", CubeListBuilder.create()%s,\n                PartPose.ZERO);' % (part, cubes))

src = '''package dev.movingcastle.thaumicconcilium.client.mob;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * GENERATED by {@code tools/gen_c4b_ravager_gear_art.py} (the caravan ravager's cult gear, C4b look 4): do not edit; change the generator.
 * Two parts: {@code blanket} (vanilla ravager model space) and {@code collar} (the ravager's neck part's local space). Texture %dx%d.
 */
final class RavagerGearParts {
    static final int TEX_W = %d;
    static final int TEX_H = %d;

    private RavagerGearParts() {
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
%s
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
''' % (TEX_W, TEX_H, TEX_W, TEX_H, '\n'.join(lines))
with open(JAVA, 'w', newline='\n') as fh:
    fh.write(src)
print('ravager gear: %d slots, atlas %dx%d, %d boxes' % (len(slots), TEX_W, TEX_H, len(BOXES)))
