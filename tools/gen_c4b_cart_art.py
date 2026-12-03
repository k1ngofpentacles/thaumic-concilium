"""C4b look 2: the gibbet cart (model layout and textures).

    python -I mods/thaumic-concilium/tools/gen_c4b_cart_art.py <workspace root>

Transcribes `cart_gibbet` and `_bed` of docs/concepts/fae/gen/figures.py (the sketch: pixels, 16 a block, y up, front = +z, the pole
at +z) box by box. It writes three things from the one box list below:
  * src/main/java/.../client/mob/GibbetCartParts.java : the generated part tree (LayerDefinition), parts named for the states;
  * textures/entity/gibbet_cart.png      : the base atlas (one slot per distinct material and size, shelf packed);
  * textures/entity/gibbet_cart_glow.png : the same layout, only the lit boxes (the lantern, the jar), drawn with RenderType.eyes.
The object: a cult's gibbet cart, seasoned timber bed on plank wheels with iron straps, an oak-and-iron post with a brace and a lantern
on a hook, a crimson pennant with the gold ring, a round iron cage under a brass rim hung by a chain, a glass jar of vis beneath it.

Space: the sketch's (x, y up, z front) are the entity's local space; the model part space is vanilla's (x, y down from 24, z), the
renderer turns it with scale(-1,-1,1) after the 180 degree yaw turn, so x_model = x, y_model = 24 - y, z_model = -z, and a sketch
rotation (rx, ry, rz) is (rx, -ry, -rz) in the part. A part that turns about q and then moves by v sits at q + v with its cubes
relative to q. Fractional sizes are an int box plus a CubeDeformation, so the unwrap is whole pixels. No pixel is taken from any other mod.
"""
import math
import os
import sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools', 'art-style'))
from artkit import MATERIALS
from pngio import write_png

MOD = os.path.join(ROOT, 'mods', 'thaumic-concilium', 'src', 'main')
OUT = os.path.join(MOD, 'resources', 'assets', 'thaumicconcilium', 'textures', 'entity')
JAVA = os.path.join(MOD, 'java', 'dev', 'movingcastle', 'thaumicconcilium', 'client', 'mob', 'GibbetCartParts.java')


def hexc(s):
    return (int(s[1:3], 16), int(s[3:5], 16), int(s[5:7], 16), 255)


def grime(c, k):
    return (round(c[0] * k + 52 * (1 - k)), round(c[1] * k + 46 * (1 - k)), round(c[2] * k + 42 * (1 - k)), 255)


def pad(r):
    r = list(r)
    while len(r) < 6:
        r.append(r[-1])
    return r


def scaled(c):
    return [tuple(max(0, min(255, round(v * f))) for v in c[:3]) + (255,) for f in (0.45, 0.62, 0.8, 1.0, 1.12, 1.25)]


RED = pad(hexc(c) for c in ("#150201", "#4e281a", "#832027", "#8c252c", "#95272e"))
CGOLD = pad(hexc(c) for c in ("#aa7a02", "#c78312", "#ce932e", "#d6af39"))
CIRON = pad(hexc(c) for c in ("#0c0c0c", "#1a1a1a", "#1e1e20", "#2a2a2e", "#48484e"))
VIS = hexc("#d9e6ff")
GLASS_OFF = hexc("#3a4048")

# material: (ramp, base tone, grain)
MAT = {
    'TIMBER': ([grime(c, 0.8) for c in MATERIALS['seasoned_timber']], 2, 0.10),
    'TIMBER_D': ([grime(c, 0.75) for c in MATERIALS['seasoned_timber']], 1, 0.10),
    'OAK': ([grime(c, 0.7) for c in MATERIALS['hewn_oak']], 1, 0.12),
    'BRASS': ([grime(c, 0.85) for c in MATERIALS['brass']], 3, 0.06),
    'BRASS_D': ([grime(c, 0.85) for c in MATERIALS['brass']], 2, 0.06),
    'CIRON2': (CIRON, 2, 0.08),
    'CIRON3': (CIRON, 3, 0.08),
    'CIRON4': (CIRON, 4, 0.08),
    'RED2': (RED, 2, 0.10),
    'RED1': (RED, 1, 0.10),
    'CGOLD2': (CGOLD, 2, 0.0),
    'CGOLD1': (CGOLD, 1, 0.0),
    'RAG': ([grime(c, 0.7) for c in MATERIALS['burlap']], 2, 0.18),
    'RAG_D': ([grime(c, 0.7) for c in MATERIALS['burlap']], 1, 0.18),
    'EMBER': (MATERIALS['ember'], 4, 0.05),
    'VISJ': (scaled(VIS), 3, 0.03),
    'GLASS_OFF': (scaled(GLASS_OFF), 3, 0.05),
}
SHADE = {'top': 1, 'front': 0, 'right': 0, 'left': -1, 'back': -1, 'bottom': -2}


def noise(x, y, seed):
    n = (x * 73856093) ^ (y * 19349663) ^ (seed * 83492791)
    return ((n >> 7) & 0xff) / 255.0


# ---------------------------------------------------------------- the part tree
class P:
    def __init__(self, name, q=(0, 0, 0), rot=(0, 0, 0), move=(0, 0, 0)):
        self.name, self.q, self.rot, self.move = name, q, rot, move
        self.boxes, self.kids = [], []

    def box(self, at, size, mat, lit=False):
        self.boxes.append((at, size, mat, lit))
        return self

    def kid(self, p):
        self.kids.append(p)
        return p


root = P('root')


def add(parent, name, **kw):
    return parent.kid(P(name, **kw))


# --- fixed: the bed, clutter, pole, straps, axle
fixed = add(root, 'fixed')
for x in (-18, 15):
    wheel = add(root, 'wheel_%s' % ('l' if x < 0 else 'r'), q=(x, 11, 0))
    # A round plank wheel (lq-247). Eight planks, each as long as the wheel is wide and 2 R tan(pi/16) broad, turned in steps
    # of 22.5 degrees: together they are a regular 16-sided disc whose corners stand only 2 percent proud of its flats.
    # (Before: eight full SQUARES turned in steps of 11.25 degrees. A square's corners reach 1.41 R, so the rim had 32 teeth
    # nearly 4 pixels deep and the wheel read as a gear.) Each plank is a hair thicker than the next one, so their faces
    # never share a plane (no flicker) and the upright plank lies on top.
    R = 9.2
    BROAD = 2 * R * math.tan(math.pi / 16)
    for i in range(8):
        lift = 0.012 * (7 - i)
        add(wheel, 'slab%d' % i, q=(x, 11, 0), rot=(i * 22.5, 0, 0)).box(
            (x - lift, 11 - R, -BROAD / 2), (3 + 2 * lift, 2 * R, BROAD), 'TIMBER_D')
    for k, a in enumerate((0, 45)):
        add(wheel, 'strap%d' % k, q=(x, 11, 0), rot=(a * 2, 0, 0)).box((x - 0.3 if x < 0 else x + 2.8, 10, -8), (0.5, 2, 16), 'CIRON3')
    wheel.box((x - 0.6 if x < 0 else x + 2.6, 8.5, -2.5), (1, 5, 5), 'CIRON4')   # the hub cap: on the wheel, it turns with it
fixed.box((-16, 10, -1), (32, 2, 2), 'CIRON3')
fixed.box((-13, 13, -20), (26, 3, 40), 'TIMBER')
for z in (-20.3, 19.3):
    fixed.box((-13.4, 12.6, z), (26.8, 3.8, 1), 'CIRON3')
fixed.box((-1.75, 12.5, 19.6), (3.5, 3, 1.4), 'CIRON4')                # the pole's hinge on the bed's front band
# The pole (lq-247, the user: "make sure the cart's handles read as attached to the ravager"): hinged at the bed's front, 18 pixels to
# the iron ring that hangs from the ravager's girth strap (gen_c4b_ravager_gear_art.py; the ring is 38 pixels ahead of the axle when
# the cart is 2.5 blocks behind), with an iron pin through the ring. The renderer turns and stretches it to the ring (CartRide.pole).
pole = add(root, 'pole', q=(0, 14, 20))
pole.box((-1, 13, 20), (2, 2, 18), 'TIMBER_D')
pole.box((-0.75, 12.85, 37.0), (1.5, 1.5, 2.5), 'CIRON4')
for (x, z, w, d, hgt), m in zip(((-11, 9, 7, 8, 6), (4, 10, 6, 6, 5), (-10, -19, 6, 5, 4)), ('RAG_D', 'OAK', 'RAG')):
    fixed.box((x, 16, z), (w, hgt, d), m)                            # two sacks and a crate (the first thing to drop)

# --- jar: lit (closed), dark (opened), broken stub (smashed); the brass caps stay with the first two
add(root, 'jar_lit').box((-2.5, 16, -2.5), (5, 7, 5), 'VISJ', True)
add(root, 'jar_dark').box((-2.5, 16, -2.5), (5, 7, 5), 'GLASS_OFF')
caps = add(root, 'jar_caps')
caps.box((-2.9, 23, -2.9), (5.8, 1.4, 5.8), 'BRASS')
caps.box((-2.9, 15.7, -2.9), (5.8, 0.9, 5.8), 'BRASS_D')
broken = add(root, 'jar_broken')
broken.box((-2.5, 16, -2.5), (5, 2, 5), 'GLASS_OFF')
broken.box((3, 16, -1.5), (2, 0.6, 1.5), 'GLASS_OFF')

# --- the post: turns about its foot (the smashed cart leans it); arm full or stub, brace, hook, lantern, the chain left hanging
mast = add(root, 'mast', q=(0, 16, -16))
mast.box((-1.5, 16, -17.5), (3, 38, 3), 'TIMBER_D')
mast.box((-2, 16, -18), (4, 3, 4), 'CIRON3')
add(mast, 'arm_full', q=(0, 16, -16)).box((-1.5, 51, -17.5), (3, 3, 26), 'TIMBER')
add(mast, 'arm_stub', q=(0, 16, -16)).box((-1.5, 51, -17.5), (3, 3, 8), 'TIMBER')
add(mast, 'brace', q=(0, 41, -14.5), rot=(-45, 0, 0)).box((-1, 40, -14.5), (2, 2, 15), 'TIMBER_D')
mast.box((-2.4, 44, -18.6), (1, 3.2, 1), 'CIRON3')
add(mast, 'lantern', q=(0, 16, -16)).box((-3.4, 40.6, -19.2), (2, 3.2, 2), 'EMBER', True)
add(mast, 'chain_stub', q=(0, 16, -16)).box((-0.5, 47, -10.5), (1, 6, 1), 'CIRON4')

# --- the pennant on the arm's tip (full cart only); the cult's ring in four gold bits on both faces
pen = add(root, 'pennant')
pen.box((-0.4, 43, 8.6), (0.8, 10, 6), 'RED2')
pen.box((-0.5, 42.4, 8.6), (1, 0.8, 6), 'CGOLD1')
pen.box((-0.5, 23, -0.5), (1, 1.4, 1), 'BRASS_D')                    # the chain's eye on the bed, under the cage
for fx in (-0.7, 0.4):
    for dy, dz, h, w in ((0, 0, 1, 4), (3, 0, 1, 4), (1, 0, 2, 1), (1, 3, 2, 1)):
        pen.box((fx, 46 + dy, 9.6 + dz), (0.3, h, w), 'CGOLD2')


# --- the cage: round in plan, twelve bars on a 14 x 14 floor, brass rim, two-step cap
RING = [(-6.5, -2.5), (-6.5, 1.5), (5.5, -2.5), (5.5, 1.5), (-2.5, -6.5), (1.5, -6.5), (-2.5, 5.5), (1.5, 5.5),
        (-5.2, -5.2), (4.2, -5.2), (-5.2, 4.2), (4.2, 4.2)]
DOOR = (5, 4)


def cage_body(c, door_bars):
    for i, (x, z) in enumerate(RING):
        if i in DOOR and not door_bars:
            continue
        c.box((x, 2, z), (1, 14, 1), 'CIRON4')
    c.box((-7, 16, -7), (14, 1.5, 14), 'BRASS_D')
    c.box((-5, 17.5, -5), (10, 2, 10), 'CIRON3')
    c.box((-2, 19.5, -2), (4, 1.5, 4), 'BRASS')


hang = add(root, 'hang', q=(0, 51, 0))                                # sways; the cage and its chain hang from here
hang.box((-0.5, 45, -0.5), (1, 6, 1), 'CIRON4')
cage = add(hang, 'cage', q=(0, 0, 0), move=(0, 24, 0))
cage_body(cage, True)
add(cage, 'floor_solid').box((-7, 0, -7), (14, 2, 14), 'CIRON3')
frame = add(cage, 'frame')
for x, z, w, d in ((-7, -7, 14, 1.4), (-7, 5.6, 14, 1.4), (-7, -7, 1.4, 14), (5.6, -7, 1.4, 14)):
    frame.box((x, 0.6, z), (w, 1.4, d), 'CIRON3')
trap = add(cage, 'trap', q=(0, 1.2, -7), rot=(80, 0, 0))               # the floor hangs from its rear hinge (O1, the user's answer)
trap.box((-7, 0, -7), (14, 1.6, 14), 'CIRON3')
trap.box((-1, -0.6, 4.4), (2, 0.8, 2.4), 'BRASS')
latch = add(cage, 'latch')
latch.box((-2.5, 8, -7), (5, 1.2, 1), 'BRASS')
latch.box((-2.5, 2, -6.9), (5, 1, 1), 'CIRON3')
latch.box((-2.5, 15, -6.9), (5, 1, 1), 'CIRON3')

# --- smashed: the cage burst on the ground beside the cart, loose bars, a pole piece, a scrap of the pennant
burst = add(root, 'burst', q=(0, 0, 0), rot=(0, 30, 78), move=(-27, 7, -22))
cage_body(burst, False)
burst.box((-7, 0, -7), (14, 2, 14), 'CIRON3')
ruin = add(root, 'ruin')
add(ruin, 'bar_a', q=(-40, 0, -8), rot=(0, 40, 0)).box((-40, 0, -8), (1, 1, 15), 'CIRON4')
add(ruin, 'bar_b', q=(-30, 0, 16), rot=(0, -65, 0)).box((-30, 0, 16), (1, 1, 13), 'CIRON4')
add(ruin, 'pole_piece', q=(0, 0, 12), rot=(0, 70, 0), move=(14, 0, 4)).box((-1.5, 0, 12), (3, 3, 17), 'TIMBER')
add(ruin, 'rag', q=(18, 0, -6), rot=(0, 25, 0)).box((18, 0, -6), (0.8, 0.8, 9), 'RED2')


# ---------------------------------------------------------------- the atlas
def isz(v):
    return max(1, int(round(v)))


slots = {}          # key -> [u, v, w, h]


def key_of(box):
    at, size, mat, lit = box
    return (mat, lit, isz(size[0]), isz(size[1]), isz(size[2]))


def collect(p):
    for b in p.boxes:
        slots.setdefault(key_of(b), None)
    for k in p.kids:
        collect(k)


collect(root)
TEX_W = 256
order = sorted(slots, key=lambda k: (-(k[3] + k[4]), k))
x = y = shelf = 0
for k in order:
    w, h = 2 * (k[4] + k[2]), k[4] + k[3]
    if x + w > TEX_W:
        x, y, shelf = 0, y + shelf, 0
    slots[k] = (x, y, w, h)
    x += w
    shelf = max(shelf, h)
TEX_H = ((y + shelf + 15) // 16) * 16


def paint(px, key, u, v, glow, seed):
    mat, lit, dx, dy, dz = key
    ramp, tone, grain = MAT[mat]

    def put(xx, yy, face):
        if glow:
            f = {'top': 1.0, 'front': 0.96, 'right': 0.96, 'left': 0.9, 'back': 0.9, 'bottom': 0.85}[face]
            c = VIS if mat == 'VISJ' else ramp[min(5, tone + 1)]
            px[yy * TEX_W + xx] = tuple(round(a * f) for a in c[:3]) + (255,)
            return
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
glow = [(0, 0, 0, 0)] * (TEX_W * TEX_H)
for n, k in enumerate(order):
    u, v, _, _ = slots[k]
    paint(base, k, u, v, False, n + 1)
    if k[1]:
        paint(glow, k, u, v, True, n + 1)
write_png(os.path.join(OUT, 'gibbet_cart.png'), TEX_W, TEX_H, base)
write_png(os.path.join(OUT, 'gibbet_cart_glow.png'), TEX_W, TEX_H, glow)


# ---------------------------------------------------------------- the Java
def f(v):
    s = ('%.4f' % v).rstrip('0').rstrip('.')
    return (s if s not in ('', '-0') else '0') + 'F'


def vec(d):
    return (d[0], -d[1], -d[2])


def java_part(p, parent_q, parent_name, depth, lines, counter, absolute):
    q = p.q
    org = tuple(q[i] + p.move[i] for i in range(3))
    if absolute:
        pos = (org[0], 24 - org[1], -org[2])
    else:
        pos = vec(tuple(org[i] - parent_q[i] for i in range(3)))
    rot = tuple(math.radians(v) for v in (p.rot[0], -p.rot[1], -p.rot[2]))
    var = 'p%d' % counter[0]
    counter[0] += 1
    cubes = ''
    for at, size, mat, lit in p.boxes:
        k = key_of((at, size, mat, lit))
        u, v, _, _ = slots[k]
        ints = (k[2], k[3], k[4])
        grow = [(size[i] - ints[i]) / 2.0 for i in range(3)]
        rel = (at[0] - q[0], at[1] - q[1], at[2] - q[2])
        x0 = rel[0]
        y0 = -(rel[1] + size[1])
        z0 = -(rel[2] + size[2])
        cubes += '\n                .texOffs(%d, %d).addBox(%s, %s, %s, %s, %s, %s, new CubeDeformation(%s, %s, %s))' % (
            u, v, f(x0 + grow[0]), f(y0 + grow[1]), f(z0 + grow[2]), f(ints[0]), f(ints[1]), f(ints[2]), f(grow[0]), f(grow[1]), f(grow[2]))
    pad_ = '        '
    lines.append('%sPartDefinition %s = %s.addOrReplaceChild("%s", CubeListBuilder.create()%s,\n%s        PartPose.offsetAndRotation(%s, %s, %s, %s, %s, %s));'
                 % (pad_, var, parent_name, p.name, cubes, pad_, f(pos[0]), f(pos[1]), f(pos[2]), f(rot[0]), f(rot[1]), f(rot[2])))
    for k in p.kids:
        java_part(k, q, var, depth + 1, lines, counter, False)


lines = []
counter = [0]
for top in root.kids:
    java_part(top, (0, 0, 0), 'root', 0, lines, counter, True)

src = '''package dev.movingcastle.thaumicconcilium.client.mob;

import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * GENERATED by {@code tools/gen_c4b_cart_art.py} (the gibbet cart, C4b look 2): do not edit; change the generator. The parts the renderer
 * switches by state are the root's children: jar_lit, jar_dark, jar_caps, jar_broken, mast (arm_full, arm_stub, chain_stub), hang (cage:
 * floor_solid, frame, trap, latch), pennant, burst, ruin. Texture %dx%d.
 */
final class GibbetCartParts {
    static final int TEX_W = %d;
    static final int TEX_H = %d;

    private GibbetCartParts() {
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
%s
        return LayerDefinition.create(mesh, TEX_W, TEX_H);
    }
}
''' % (TEX_W, TEX_H, TEX_W, TEX_H, '\n'.join(lines))
os.makedirs(os.path.dirname(JAVA), exist_ok=True)
with open(JAVA, 'w', newline='\n') as fh:
    fh.write(src)
print('gibbet cart: %d slots, atlas %dx%d, %d parts' % (len(slots), TEX_W, TEX_H, counter[0]))
