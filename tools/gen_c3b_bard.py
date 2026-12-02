"""C3b part 1: the Crimson Bard's data (drum bard; a CrimsonCultist subclass with its own entity type).
Mirrors gen_c2_bulwark.py: loot table, equipment table (the cleric robe set), scan aspects, spawn egg model. The outfit table is in
gen_crimson_outfits.py, the stun tag in gen_phase5b_trunk.py, the name and egg in gen_lang.py. Body texture is the paladin's
(look: Fable round C3b). No kit, no research yet (parts 2 and 3)."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

NAME = 'crimson_bard'


def _count(lo, hi):
    return [{'function': 'minecraft:set_count', 'add': False, 'count': {'type': 'minecraft:uniform', 'min': float(lo), 'max': float(hi)}},
            {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting',
             'count': {'type': 'minecraft:uniform', 'min': 0.0, 'max': 1.0}}]


def _item(name, weight=1, funcs=None):
    e = {'type': 'minecraft:item', 'name': name, 'weight': weight}
    if funcs:
        e['functions'] = funcs
    return e


def _pool(entries):
    return {'rolls': 1.0, 'bonus_rolls': 0.0, 'entries': entries}


def base_pool():  # same as gen_phase5a_data.base_pool: EntityCultist.dropFewItems
    return _pool([_item('thaumaturge:curio_knowledge'), _item('thaumaturge:void_seed'),
                  _item('minecraft:gold_nugget', 2, _count(1, 3)), {'type': 'minecraft:empty', 'weight': 6}])


w(f'data/{NS}/loot_table/entities/{NAME}.json', {'type': 'minecraft:entity', 'pools': [base_pool(), base_pool()],
                                                 'random_sequence': f'{NS}:entities/{NAME}'})
# the cleric-like robe set (all four ids checked with packindex)
w(f'data/{NS}/loot_table/equipment/{NAME}.json', {'type': 'minecraft:equipment', 'random_sequence': f'{NS}:equipment/{NAME}',
    'pools': [_pool([{'type': 'minecraft:item', 'name': i}]) for i in
              ['thaumaturge:crimson_robe_helm', 'thaumaturge:crimson_robe_chest', 'thaumaturge:crimson_robe_legs', 'thaumaturge:crimson_boots']]})
add_entity_aspects(NAME, [('humanus', 10), ('victus', 10), ('alienis', 10), ('praecantatio', 10), ('sensus', 5)])
spawn_egg_model(NAME)
# ---------------------------------------------------------------- part 2: the beat preset and the casting kit
# PROVISIONAL(c3-bard-kit): every number below. Helpers as in gen_c2_bulwark.py; a node may carry an aspect.
def n(part, settings=None, children=(), ns=T, aspect=None):
    d = {'part': f'{ns}:{part}'}
    if aspect: d['aspect'] = aspect
    if settings: d['settings'] = settings
    if children: d['children'] = list(children)
    return d
def spell(style, *children): return {'style': style, 'root': {'part': 'thaumaturge:origin', 'children': list(children)}}

# Two presets (the aura takes one child and a focus_1 budget is 20, so the three effects do not fit in one spell; executive's call).
# rally: Aura > Imbue motus (speed) > Imbue terra (resistance): an effect passes its targets on (AbstractEffectBehavior.execute ->
# ctx.proceed). dirge: Aura > Burst vinculum (slowness, no damage). The side filter is BeatSides.
RALLY_RADIUS, RALLY_DURATION, RALLY_POTENCY = 4, 2, 1
DIRGE_RADIUS = 4
w(f'data/{NS}/castlelib/mob_spell/bard_rally.json', spell('instant', n('aura', {'radius': RALLY_RADIUS}, children=[
    n('imbue', {'potency': RALLY_POTENCY, 'duration': RALLY_DURATION}, aspect='thaumaturge:motus', children=[
        n('imbue', {'potency': RALLY_POTENCY, 'duration': RALLY_DURATION}, aspect='thaumaturge:terra')])])))
w(f'data/{NS}/castlelib/mob_spell/bard_dirge.json', spell('instant', n('aura', {'radius': DIRGE_RADIUS}, children=[
    n('burst', {'power': 1, 'radius': 1}, aspect='thaumaturge:vinculum')])))
w(f'data/{NS}/castlelib/casting_kit/{NAME}.json', {
    'entities': f'{NS}:{NAME}',
    'tier': 'thaumaturge:focus_1',
    'moves': [{'id': 'rally', 'type': f'{NS}:drum', 'preset': f'{NS}:bard_rally', 'beats': 4, 'max_range': 14,
               'cooldown': 100, 'preference': 'support'},
              {'id': 'dirge', 'type': f'{NS}:drum', 'preset': f'{NS}:bard_dirge', 'beats': 4, 'max_range': 10,
               'cooldown': 100, 'preference': 'control'}],
    'preference': {'support': 1.0, 'control': 1.0},
})
# ---------------------------------------------------------------- part 3: the hint entry and its encounter paths (USER card 2 A, 2026-12-01)
# Slowed by, killed by and killing a bard complete the key, the hint and scanned/drum in code (CrimsonBard.teach). A scan completes
# only its file's key, and the host runs every matching scan file (ScanningManager.scanTarget loops over all entries), so two files:
# one for the bard's key, one for scanned/drum (scan/drum.json is untouched).
w(f'data/{NS}/thaumaturge/scan/{NAME}.json', {'entities': [f'{NS}:{NAME}'], 'key': f'{NS}:scanned/{NAME}'})
w(f'data/{NS}/thaumaturge/scan/{NAME}_drum.json', {'entities': [f'{NS}:{NAME}'], 'key': f'{NS}:scanned/drum'})
# The hint entry (hidden + autounlock, one stage); it gates nothing. Free cell (-6, 9) in the crimson cluster, beside the Bulwark's (-7, 9).
entry(NAME, -6, 9, f'{NS}:{NAME}_spawn_egg', [f'{NS}:thaumaturges', f'{NS}:scanned/{NAME}'],
      [('humanus', 3), ('praecantatio', 3)], meta=['hidden'], complexity=1, stages=1, autounlock=True)
print('crimson bard data written')
