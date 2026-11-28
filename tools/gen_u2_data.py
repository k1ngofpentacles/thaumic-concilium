"""Generates U-2 data: the Red-Powered Mind (block, creature infusion, research) and the Seeing Eye. Original (Concilium, WTFPL):
integration/HorizonsIntegration.java 130-161 (the recipe), research/Thaumonomicon.java 933-953, blocks/RedPoweredMindBlock.java,
textures/models/red_powered_mind.png, textures/items/iconRedMind.png. Facts: docs/design/concilium-unscheduled-facts.md section 2;
decisions U2 and U2a-c in concilium-unscheduled-decisions.md. The lang is gen_u2_c1.py.
Run from the module root after gen_u1_data.py and before gen_lang.py.

TC4 -> Thaumaturge: Liquid Death bucket -> thaumaturge:liquid_death_bucket (the item id; TC4 itemBucketDeath), void seed ->
thaumaturge:void_seed, cristallum -> vitreus, instability 4 raw as the other creature_infusion recipes (the display shows 4 / 2.5).
Research parents: BRAINLITTERING (ours), LIQUIDDEATH -> thaumaturge:liquid_death, ELDRITCHMINOR -> thaumaturge:base_eldritch ("Void
Seeds", the eldritch tab's first entry; Thaumaturge has no entry of that name), hidden CRYSTALBRAIN (Automagy, tier C) dropped.
"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

TH = 'thaumichorizons'

# ---------------------------------------------------------------- the creature infusion (Mad Thaumaturge -> Red-Powered Mind)
bucket = it('liquid_death_bucket')
rsb = it('minecraft:redstone_block')
COMPONENTS = [bucket, it('minecraft:repeater'), rsb, rsb, rsb, bucket, it('void_seed'), bucket, rsb, rsb, rsb, it('minecraft:comparator')]
ASPECTS = [('vitreus', 64), ('cognitio', 64), ('sensus', 32), ('machina', 32)]
w(f'data/{NS}/recipe/creature_infusion/red_powered_mind.json', {
    'type': f'{TH}:creature_infusion', 'species': {'input': f'{NS}:mad_thaumaturge', 'output': f'{NS}:red_powered_mind'},
    'components': COMPONENTS, 'aspects': aspects(ASPECTS), 'instability': 4, 'requires': gate('red_powered_mind', 1)})
w(f'data/{NS}/recipe/infusion/display_red_powered_mind.json', {
    'type': f'{T}:infusion', 'catalyst': it(f'{TH}:vat_dummy'), 'components': COMPONENTS, 'aspects': aspects(ASPECTS),
    'instability': instab(4), 'research': gate('red_powered_mind', 1), 'result': {'count': 1, 'id': f'{NS}:red_powered_mind'}})

# ---------------------------------------------------------------- the Seeing Eye (U2a A: crucible, a spider eye with vitreus 2 and sensus 4)
crucible('seeing_eye', 'red_powered_mind', [('vitreus', 2), ('sensus', 4)], it('minecraft:spider_eye'), 'seeing_eye')
# Crafting a Seeing Eye alone gives a fresh, unbound one (the result stack carries no link).
w(f'data/{NS}/recipe/seeing_eye_clear.json', {
    'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [it(f'{NS}:seeing_eye')],
    'result': {'count': 1, 'id': f'{NS}:seeing_eye'}})

# ---------------------------------------------------------------- research REDPOWEREDMIND (9, 4) cx3, concealed, warp 5
entry('red_powered_mind', 9, 4, f'{NS}:textures/research/red_powered_mind.png',
      [f'{NS}:brain_littering', f'~{T}:liquid_death', f'~{T}:base_eldritch'],
      [('cognitio', 10), ('machina', 10), ('vitreus', 10), ('sensus', 10)],
      [f'{NS}:infusion/display_red_powered_mind', f'{NS}:crucible/seeing_eye'], warp=5, complexity=3, meta=['hidden'])

# ---------------------------------------------------------------- art and models
copy_from_jar({'textures/models/red_powered_mind.png': 'block/red_powered_mind.png',
               'textures/items/iconRedMind.png': 'research/red_powered_mind.png'})
PARTICLE = f'{T}:block/flesh_block'      # Thaumaturge's flesh block, by reference (the original used TC4's fleshblock)
DISPLAY = {
    'gui': {'rotation': [30, 225, 0], 'scale': [0.7, 0.7, 0.7]},
    'ground': {'translation': [0, 3, 0], 'scale': [0.3, 0.3, 0.3]},
    'fixed': {'scale': [0.6, 0.6, 0.6]},
    'thirdperson_righthand': {'translation': [0, 2.5, 0], 'scale': [0.4, 0.4, 0.4]},
    'thirdperson_lefthand': {'translation': [0, 2.5, 0], 'scale': [0.4, 0.4, 0.4]},
    'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.4, 0.4, 0.4]},
    'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.4, 0.4, 0.4]}}
w(f'assets/{NS}/models/item/red_powered_mind.json', {'parent': 'minecraft:builtin/entity', 'gui_light': 'side',
                                                    'textures': {'particle': PARTICLE}, 'display': DISPLAY})
w(f'assets/{NS}/models/block/red_powered_mind.json', {'textures': {'particle': PARTICLE}})
block_state_simple('red_powered_mind')
drop_self_loot('red_powered_mind')
# The Seeing Eye is the vanilla spider eye, tinted cold (ItemColor in TCClient.itemColors): PROVISIONAL icon, this model file is the only thing to change.
w(f'assets/{NS}/models/item/seeing_eye.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'thaumicconcilium:item/seeing_eye'}})
