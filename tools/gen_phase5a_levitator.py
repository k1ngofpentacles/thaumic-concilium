"""Generates phase-5a cycle 5 data: the Sanguine Levitator block (Thaumcraft 4's blockLifter, mechanics only: original art and code).
Run after gen_phase5a_data.py and before gen_lang.py.

Recipe (TC4 WEW/BNB/WAW): W greatwood planks, E terra shard -> essentia crystal of terra, A aer shard -> crystal of aer, N nitor (Thaumaturge's
yellow nitor, the base one), B Crimson Plating (lq-217, the user's answer A: it replaced the iron ingots); vis aer 10, terra 5.
Research: motion 3, flight 3, air 3 -> motus, volatus, aer; complexity 1; its parent is Crimson Initiation (the entry that holds the plating recipe).

Look (lq-217, the user's ruling on concept round 3, docs/concepts/levitator/round3/NOTES.md): a banded block of warm black coursed stone.
Top: black iron plate, gold ring, an iris of eight slits, a rivet in each corner. Sides: iron bands and corner posts, gold studs, coursed stone,
a crimson cloth runner, two small iron ports. Bottom: plain dark iron plate. Stopped: slits, centre and ports dark. Running (blockstate
`running`): slits, centre and ports a deep ruby, lit by data (neoforge_data block_light on a second set of faces that holds only the lit pixels).
All art is drawn here with the art kit's ramps (our own art).
"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..', 'tools', 'art-style'))
from artkit import tone, _noise

arcane_shaped('arcane_levitator', 'arcane_levitator', ['WEW', 'BNB', 'WAW'],
              {'W': it('thaumaturge:plank_greatwood'), 'E': crystal('terra'), 'A': crystal('aer'), 'N': it('thaumaturge:nitor_yellow'),
               'B': it(f'{NS}:crimson_plating')}, [('aer', 10), ('terra', 5)], 'arcane_levitator')

# LEVITATOR (Artifice tab, -3,-3 there): ours sits at (-6,13), under its parent; the parent is Crimson Initiation (it holds the Crimson Plating recipe).
entry('arcane_levitator', -6, 13, f'{NS}:arcane_levitator', [f'{NS}:crimson_initiation'], [('motus', 3), ('volatus', 3), ('aer', 3)],
      [f'{NS}:arcane_workbench/arcane_levitator'], complexity=1)

add_item_aspects('arcane_levitator', [('motus', 10), ('volatus', 10), ('aer', 10), ('machina', 5)])

# ---------------------------------------------------------------- block, item, model
w(f'assets/{NS}/blockstates/arcane_levitator.json', {'variants': {
    'running=false': {'model': f'{NS}:block/arcane_levitator'},
    'running=true': {'model': f'{NS}:block/arcane_levitator_on'}}})
w(f'assets/{NS}/models/block/arcane_levitator.json', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {
    'top': f'{NS}:block/arcane_levitator_top', 'bottom': f'{NS}:block/arcane_levitator_bottom', 'side': f'{NS}:block/arcane_levitator_side',
    'particle': f'{NS}:block/arcane_levitator_side'}})


def cube(faces, lit):
    el = {'from': [0, 0, 0], 'to': [16, 16, 16],
          'faces': {f: {'uv': [0, 0, 16, 16], 'texture': t, 'cullface': f} for f, t in faces.items()}}
    if lit:
        el['neoforge_data'] = {'block_light': 15}
    return el


# running: the lit-state textures, then a second cube that holds only the glowing pixels at a fixed block light (playbook 1.8)
w(f'assets/{NS}/models/block/arcane_levitator_on.json', {
    'render_type': 'minecraft:cutout',
    'textures': {'top': f'{NS}:block/arcane_levitator_top_on', 'bottom': f'{NS}:block/arcane_levitator_bottom',
                 'side': f'{NS}:block/arcane_levitator_side_on', 'top_glow': f'{NS}:block/arcane_levitator_top_glow',
                 'side_glow': f'{NS}:block/arcane_levitator_side_glow', 'particle': f'{NS}:block/arcane_levitator_side_on'},
    'elements': [cube({'down': '#bottom', 'up': '#top', 'north': '#side', 'south': '#side', 'west': '#side', 'east': '#side'}, False),
                 cube({'up': '#top_glow', 'north': '#side_glow', 'south': '#side_glow', 'west': '#side_glow', 'east': '#side_glow'}, True)]})
w(f'assets/{NS}/models/item/arcane_levitator.json', {'parent': f'{NS}:block/arcane_levitator'})
drop_self_loot('arcane_levitator')
w('data/minecraft/tags/block/mineable/axe.json', {'replace': False, 'values': [f'{NS}:arcane_levitator']})

# ---------------------------------------------------------------- textures (art kit ramps; layout from the concept round 3 hand-off)
CLEAR = (0, 0, 0, 0)
IRON, STONE, CLOTH, GOLD, RUBY = 'wrought_iron', 'char', 'cloth', 'gold', 'blood'


def grain(x, y, seed, amount=0.5):
    return _noise(x, y, seed) < amount


def side_pixels(lit):
    """Side face: bands, posts, studs, warm black coursed stone, crimson runner, two ports. Returns (full, glow-only)."""
    full, glow = [], []
    for y in range(16):
        for x in range(16):
            g = CLEAR
            if y in (0, 15):                                   # outer band row, the darker one
                c = tone(IRON, 0)
            elif y in (1, 14):
                c = tone(IRON, 1)
            elif x in (0, 15):                                 # corner posts, one pixel wide
                c = tone(IRON, 1) if not grain(x, y, 3, 0.25) else tone(IRON, 2)
            else:
                course, row = (y - 2) // 4, (y - 2) % 4
                if row == 3:                                   # mortar row
                    c = tone(STONE, 0)
                else:
                    joints = (4, 10) if course % 2 == 0 else (7, 13)
                    if x in joints:
                        c = tone(STONE, 0)
                    else:
                        c = tone(STONE, 2) if grain(x, y, 11, 0.5) else tone(STONE, 3)
                        if row == 0 and not grain(x, y, 5, 0.6):
                            c = tone(STONE, 4) if grain(x, y, 6, 0.2) else c   # a faint lit top edge on some stones
                if 6 <= x <= 9:                                # the runner, four wide, band to band
                    edge = x in (6, 9)
                    c = tone(CLOTH, 1) if edge else (tone(CLOTH, 2) if grain(x, y, 17, 0.55) else tone(CLOTH, 3))
                    if x == 7 and y % 4 == 1:
                        c = tone(CLOTH, 3)
                for px in (2, 11):                             # two small ports low in the stone, three pixels square
                    if px <= x <= px + 2 and 9 <= y <= 11:
                        if y == 9:
                            c = tone(IRON, 3)                  # the lighter rim on top
                        elif x == px + 1:
                            c = tone(IRON, 0)                  # the hole, dark when stopped
                            if lit:
                                c = tone(RUBY, 3) if y == 10 else tone(RUBY, 2)
                                g = c
                        else:
                            c = tone(IRON, 2)
            if (x in (0, 15)) and y in (1, 14):                # gold studs where post and band meet
                c = tone(GOLD, 2)
            full.append(c)
            glow.append(g)
    return full, glow


SLITS = set()
import math
for _k in range(8):
    _a = _k * math.pi / 4
    _r = 2.2
    while _r <= 4.9:
        SLITS.add((int(math.floor(8 + _r * math.cos(_a))), int(math.floor(8 + _r * math.sin(_a)))))
        _r += 0.35
CENTRE = {(7, 7), (8, 7), (7, 8), (8, 8)}


def plate_edge(x, y):
    """The plate's rim: lighter on the lit (top-left) edges, darker on the far ones, never one flat colour."""
    if x == 0 or y == 0:
        return tone(IRON, 2) if grain(x, y, 41, 0.6) else tone(IRON, 3)
    return tone(IRON, 0) if grain(x, y, 43, 0.6) else tone(IRON, 1)


def top_pixels(lit):
    """Top: black iron plate, gold ring, eight-slit iris, a rivet in each corner."""
    full, glow = [], []
    for y in range(16):
        for x in range(16):
            g = CLEAR
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if x in (0, 15) or y in (0, 15):
                c = plate_edge(x, y)
            else:
                c = tone(IRON, 1) if grain(x, y, 21, 0.6) else tone(IRON, 2)
                if 5.3 <= d < 6.9:                             # the gold ring, dull, lit from the top left
                    c = tone(GOLD, 2)
                    if x + y < 15 and d < 6.2:
                        c = tone(GOLD, 3)
                elif d < 5.3:
                    c = tone(IRON, 0)                          # inside the ring: the dark iris
                    if (x, y) in SLITS or (x, y) in CENTRE:
                        if lit:
                            c = tone(RUBY, 2)
                            if (x, y) in CENTRE:
                                c = tone(RUBY, 3)
                            if (x, y) == (7, 7):
                                c = tone(RUBY, 4)              # the one brightest step, top centre only
                            g = c
                        else:
                            c = tone(IRON, 1)
            if (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)):
                c = tone(IRON, 4)                              # corner rivets
            full.append(c)
            glow.append(g)
    return full, glow


def bottom_pixels():
    px = []
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                c = plate_edge(x, y)
            else:
                c = tone(IRON, 1) if grain(x, y, 31, 0.6) else tone(IRON, 2)
                if _noise(x, y, 33) < 0.12:
                    c = tone(IRON, 3)                          # a few worn flecks
                if (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)):
                    c = tone(IRON, 4)
            px.append(c)
    return px


T = f'{A}/textures/block'
s_off, _ = side_pixels(False)
s_on, s_glow = side_pixels(True)
t_off, _ = top_pixels(False)
t_on, t_glow = top_pixels(True)
write_png(f'{T}/arcane_levitator_side.png', 16, 16, s_off)
write_png(f'{T}/arcane_levitator_side_on.png', 16, 16, s_on)
write_png(f'{T}/arcane_levitator_side_glow.png', 16, 16, s_glow)
write_png(f'{T}/arcane_levitator_top.png', 16, 16, t_off)
write_png(f'{T}/arcane_levitator_top_on.png', 16, 16, t_on)
write_png(f'{T}/arcane_levitator_top_glow.png', 16, 16, t_glow)
write_png(f'{T}/arcane_levitator_bottom.png', 16, 16, bottom_pixels())
