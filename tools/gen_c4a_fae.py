"""C4a part 1: the fae ("Small Folk") data: the casting kit, its two presets, the scan file, the hint entry, the spawn egg model.
Mirrors gen_c3b_bard.py. The name, egg and entry text are in gen_lang.py. The fae has no loot table (its one essentia crystal is
dropped in code, as the host wisp does)."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

NAME = 'fae'

# PROVISIONAL(c4a-wellspring): the budget capacity in vis (the default of a casting mob is 50).
CAPACITY = 200


def n(part, settings=None, children=(), ns=T):
    d = {'part': f'{ns}:{part}'}
    if settings: d['settings'] = settings
    if children: d['children'] = list(children)
    return d


def spell(style, *children):
    return {'style': style, 'root': {'part': 'thaumaturge:origin', 'children': list(children)}}


# bolt: the shape of mob_spell/bulwark_bolt.json (Projectile > Fire) with power 1 (the bulwark's is 2).
w(f'data/{NS}/castlelib/mob_spell/fae_bolt.json', spell('instant', n('projectile', children=[n('fire', {'power': 1})])))
# ward (G2: "a short ward on the player"): Projectile > Imbue terra (resistance), aimed at the ally target. Self > Aegis would
# ward the fae itself, since castlelib:cast's self part is the caster. PROVISIONAL(c4a-ward): potency 1, duration 2.
w(f'data/{NS}/castlelib/mob_spell/fae_ward.json', spell('instant', n('projectile', children=[
    {'part': 'thaumaturge:imbue', 'aspect': 'thaumaturge:terra', 'settings': {'potency': 1, 'duration': 2}}])))

# PROVISIONAL(c4a-hand): hand MAIN until Castle Lib has an instrument hand.
w(f'data/{NS}/castlelib/casting_kit/{NAME}.json', {
    'entities': f'{NS}:{NAME}',
    'tier': 'thaumaturge:focus_1',
    'capacity': CAPACITY,
    'loadout': {},
    'moves': [
        {'id': 'bolt', 'type': 'castlelib:cast', 'preset': f'{NS}:fae_bolt', 'hand': 'main', 'max_range': 16, 'cooldown': 40},
        {'id': 'ward', 'type': 'castlelib:cast', 'preset': f'{NS}:fae_ward', 'hand': 'main', 'max_range': 16, 'cooldown': 40},
    ],
})

spawn_egg_model(NAME)
# part 2: the creative-only caravan item (PROVISIONAL(c4a-qa-item)): the vanilla iron bars texture by reference, no new art
w(f'assets/{NS}/models/item/fae_caravan_spawner.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'minecraft:block/iron_bars'}})
add_entity_aspects(NAME, [('victus', 10), ('auram', 10), ('praecantatio', 5)])
w(f'data/{NS}/thaumaturge/scan/{NAME}.json', {'entities': [f'{NS}:{NAME}'], 'key': f'{NS}:scanned/{NAME}'})
# The hint entry (hidden + autounlock, one stage); it gates nothing. Cell (-5, 9), beside the Bard's (-6, 9).
entry(NAME, -5, 9, f'{NS}:{NAME}_spawn_egg', [f'{NS}:thaumaturges', f'{NS}:scanned/{NAME}'],
      [('victus', 3), ('auram', 3)], meta=['hidden'], complexity=1, stages=1, autounlock=True)
print('fae data written')
