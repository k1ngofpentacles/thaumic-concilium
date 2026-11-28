#!/usr/bin/env python3
"""U-2 Seeing Eye icon (original pixels, drawn with the art kit; nothing sampled from the vanilla spider eye).

Object: a spider eye steeped in vitreus and sensus, so it is now a glassy crystal eyeball: pale cyan-blue glass, a dark
violet-blue pupil, one glint top left, and a short stalk trailing down the diagonal to the lower right. Three-quarter,
lit from the top left (kit default), beside Thaumaturge crystals so the kit's default ramps are kept.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', '..', 'tools', 'art-style'))
from artkit import Sprite, ramp, tone, MATERIALS, SHINY

MATERIALS['crystal_seeing'] = ramp('7fc4ee', shift=14, spread=1.0)
MATERIALS['seeing_pupil'] = ramp('4a3aa8', shift=10, spread=0.9)
SHINY.add('crystal_seeing')

ROWS = [
    '................',
    '................',
    '....gggggg......',
    '...gggggggg.....',
    '..gggggggggg....',
    '..ggggppgggg....',
    '..gggppppggg....',
    '..gggppppggg....',
    '..ggggppgggg....',
    '..gggggggggg....',
    '...gggggggggg...',
    '....ggggggggss..',
    '..........sss...',
    '...........ss...',
    '............s...',
    '................',
]

s = Sprite(ROWS, {'g': 'crystal_seeing', 'p': 'seeing_pupil', 's': 'crystal_seeing'}, seed=11)
# one bright glint on the upper left of the glass, a faint reflected light low right
s.detail(4, 4, tone('crystal_seeing', 5))
s.detail(5, 3, tone('crystal_seeing', 5))
s.detail(4, 5, tone('crystal_seeing', 4))
s.detail(9, 9, tone('crystal_seeing', 4))
out = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'thaumicconcilium', 'textures', 'item', 'seeing_eye.png')
s.save(out)
print('wrote', os.path.normpath(out))
