"""C4c parts 1 and 4: the Folk food tag (K1), the Tally Knot's textures, item models and model states, the Cut Thread.

The object (part 4): a short loop of waxed thread, one silverwood bead on it, no metal. Seen at 16 x 16, the loop hangs from
the bead at the top; the bead is the only thing that carries light (the pale end of crystal_ordo, #d9e6ff when lit, the
spent grey #59607a when it rests). One icon per state, drawn with the art kit:
  tally_knot          ready (bead bright)            tally_knot_resting  the ten minutes between calls (bead dull)
  tally_knot_frayed   thread parted at one point     cut_thread          a cut loop, no bead (a keepsake, a second item)
  cue frames (shown while a cue is younger than 20 ticks, see client/KnotClient):
  tally_knot_lit      answered: the bead lights, a little glow
  tally_knot_gutter   thin land: the bead dim, a spark below it
  tally_knot_pull_left / _right  cult near: the loop pulled out sideways, bead dark
  tally_knot_slack    nothing to give: the bead slipped to the bottom of a slack loop; no light anywhere in this frame
The model state is the item property thaumicconcilium:knot (client/KnotClient): 0 ready, 0.1 resting, 0.2 frayed,
0.5 lit, 0.6 gutter, 0.7 pull left, 0.8 pull right, 0.9 slack. Overrides are listed in ascending threshold order.
Run from the module root: python -I tools/gen_c4c_knot.py (also run by gen_all.py)."""
import sys, os
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.abspath(os.path.join(HERE, '..', '..', '..', 'tools', 'art-style')))
from genlib import *
import artkit
from artkit import Sprite, ramp, tone

# K1 (user, 2026-12-03): sweet foods. The wild fae's own foods join it when the trades (G3/G4) are built.
w(f'data/{NS}/tags/item/folk_food.json', {'replace': False, 'values': [
    'minecraft:sweet_berries', 'minecraft:glow_berries', 'minecraft:honey_bottle', 'minecraft:cookie']})

# ---------------------------------------------------------------- materials (the knot's own, shared by every frame)
artkit.MATERIALS['waxed_thread'] = ramp('a68c60', shift=10, spread=0.75)   # dull warm, waxed
artkit.MATERIALS['bead_spent'] = ramp('59607a', shift=12, spread=0.8)      # the dull bead: the "spent" grey of the fae palette
artkit.MATERIALS['bead_dark'] = ramp('3d4155', shift=10, spread=0.7)       # a bead with no light in it


def blank():
    return [['.'] * 16 for _ in range(16)]


def ring(g, cx, cy, rx, ry, ch='T', thick=1.55):
    """An elliptical loop of thread, about `thick` pixels wide."""
    for y in range(16):
        for x in range(16):
            dx, dy = (x - cx) / rx, (y - cy) / ry
            d = (dx * dx + dy * dy) ** 0.5
            if abs(d - 1.0) * min(rx, ry) <= thick / 2:
                g[y][x] = ch


def line(g, x0, y0, x1, y1, ch='T'):
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        x = round(x0 + (x1 - x0) * i / n)
        y = round(y0 + (y1 - y0) * i / n)
        if 0 <= x < 16 and 0 <= y < 16:
            g[y][x] = ch


def bead(g, x, y, ch='B'):
    """A round bead, 5 wide and 4 high, its corners trimmed; (x, y) is the top left."""
    for dy in range(4):
        for dx in range(5):
            if dy in (1, 2) or dx in (1, 2, 3):
                if 0 <= y + dy < 16 and 0 <= x + dx < 16:
                    g[y + dy][x + dx] = ch


def rows(g):
    return [''.join(r) for r in g]


def sprite(g, bead_mat, seed=3):
    return Sprite(rows(g), {'T': 'waxed_thread', 'B': bead_mat}, grain=0.09, seed=seed)


def hang():
    """The loop hanging from its bead (ready, resting, lit, gutter, frayed share it)."""
    g = blank()
    ring(g, 7.5, 8.6, 4.4, 5.2)
    # the two ends of the tie, hanging from the lower right
    line(g, 10, 12, 11, 14)
    line(g, 9, 13, 9, 15)
    return g


def finish_bright(s):
    # a pale glint on the lit side of the bead, from crystal_ordo's light end
    s.detail(6, 3, tone('crystal_ordo', 5)).detail(7, 3, tone('crystal_ordo', 4)).detail(6, 4, tone('crystal_ordo', 4))
    return s


OUT = f'assets/{NS}/textures/item'
SPRITES = {}

# ready: bead bright pale
g = hang(); bead(g, 6, 2); SPRITES['tally_knot'] = finish_bright(sprite(g, 'silverwood'))
# resting: the same, the bead dull
g = hang(); bead(g, 6, 2); SPRITES['tally_knot_resting'] = sprite(g, 'bead_spent').detail(7, 3, tone('bead_spent', 4))   # one dull glint: a bead, not a pebble
# frayed: the thread parted on the right, loose fibres at the break, bead dull
g = hang(); bead(g, 6, 2)
for y in (7, 8, 9):
    for x in (11, 12, 13):
        g[y][x] = '.'
s = sprite(g, 'bead_spent')
s.detail(10, 7, tone('waxed_thread', 3)).detail(11, 6, tone('waxed_thread', 4)).detail(10, 10, tone('waxed_thread', 2)).detail(12, 11, tone('waxed_thread', 3))
SPRITES['tally_knot_frayed'] = s
# cut thread: a loop cut open at the top, no bead, the cut ends splayed and pale
g = blank(); ring(g, 7.5, 8.4, 4.8, 5.4, thick=2.2)
for y in (2, 3, 4):
    for x in (6, 7, 8, 9):
        g[y][x] = '.'
line(g, 10, 12, 11, 14); line(g, 9, 13, 9, 15)
s = sprite(g, 'bead_spent', seed=5)
s.detail(5, 3, tone('waxed_thread', 5)).detail(10, 3, tone('waxed_thread', 5)).detail(4, 2, tone('waxed_thread', 4)).detail(11, 2, tone('waxed_thread', 4))
SPRITES['cut_thread'] = s
# lit (cue: answered): the bead is crystal_ordo's pale end, with a little glow
g = hang(); bead(g, 6, 2); s = sprite(g, 'crystal_ordo').halo('crystal_ordo', alpha=90, reach=1)
SPRITES['tally_knot_lit'] = s
# gutter (cue: thin land): the bead dim, a spark below it inside the loop
g = hang(); bead(g, 6, 2); s = sprite(g, 'bead_spent')
s.detail(7, 6, tone('crystal_ordo', 5)).detail(8, 6, tone('crystal_ordo', 3)).detail(7, 7, tone('crystal_ordo', 2))
SPRITES['tally_knot_gutter'] = s
# pull left / right (cue: cult near): the loop pulled out sideways toward the cult, the bead dark
for side, sx in (('left', 1), ('right', -1)):
    # drawn pulled to the left (the bead at the hand end, right); the right-hand frame is its mirror
    g = blank()
    ring(g, 6.0, 8.0, 5.2, 3.4)
    bead(g, 11, 6)
    if sx < 0:
        g = [row[::-1] for row in g]
    SPRITES[f'tally_knot_pull_{side}'] = sprite(g, 'bead_dark', seed=7)
# slack (cue: nothing to give): the bead slipped to the bottom of a slack, sagging loop; dark, no light at all
g = blank(); ring(g, 7.5, 7.0, 5.8, 3.4)
bead(g, 5, 8)
SPRITES['tally_knot_slack'] = sprite(g, 'bead_dark', seed=9)

for name, sp in SPRITES.items():
    sp.save(os.path.join(ROOT, OUT, name + '.png'))

# ---------------------------------------------------------------- models
CUE_MODELS = {  # property value -> model suffix (ascending: the last override whose threshold is reached wins)
    0.1: 'resting', 0.2: 'frayed', 0.5: 'lit', 0.6: 'gutter', 0.7: 'pull_left', 0.8: 'pull_right', 0.9: 'slack'}
# How the knot is held (lq-247: with the stock flat-item hold only the bead was in the own view, a grey lump, and from
# outside the loop lay flat across the fist). A person holds a loop of thread pinched at the bead and lets it hang:
#   own view: the whole loop, small, low at the edge of the view, turned to face the eye, the bead on top;
#   from outside: the bead at the fist, the loop hanging below it and facing ahead (in the hand's frame +y is ahead of
#   the fist and +z is up the arm, so a quarter turn about x stands the sprite up).
# The left hand mirrors the right. Every state's model carries the same hold, so a cue frame does not jump.
HOLD = {
    'firstperson_righthand': {'rotation': [0, -45, 6], 'translation': [0.5, 4.3, 0], 'scale': [0.32, 0.32, 0.32]},
    'firstperson_lefthand': {'rotation': [0, -45, 6], 'translation': [0.5, 4.3, 0], 'scale': [0.32, 0.32, 0.32]},
    'thirdperson_righthand': {'rotation': [90, 0, 0], 'translation': [0, 1.5, -2.6], 'scale': [0.45, 0.45, 0.45]},
    'thirdperson_lefthand': {'rotation': [90, 0, 0], 'translation': [0, 1.5, -2.6], 'scale': [0.45, 0.45, 0.45]},
}
for name in SPRITES:
    if name == 'cut_thread':
        continue
    w(f'assets/{NS}/models/item/{name}.json' if name != 'tally_knot' else f'assets/{NS}/models/item/tally_knot.json',
      {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/{name}'}, 'display': HOLD,
       **({'overrides': [{'predicate': {f'{NS}:knot': v}, 'model': f'{NS}:item/tally_knot_{suffix}'}
                         for v, suffix in sorted(CUE_MODELS.items())]} if name == 'tally_knot' else {})})
w(f'assets/{NS}/models/item/cut_thread.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/cut_thread'}})
# ---------------------------------------------------------------- sounds.json (read-modify-write; the ogg files come from gen_c4c_knot_sounds.py)
sj = r(f'assets/{NS}/sounds.json')
for snd in ('knot_answer', 'knot_thin', 'knot_cult', 'knot_empty'):
    sj[snd] = {'subtitle': f'subtitles.{NS}.{snd}', 'sounds': [{'name': f'{NS}:{snd}', 'stream': False}]}
w(f'assets/{NS}/sounds.json', sj)
print('c4c knot data written')
