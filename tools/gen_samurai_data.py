"""S1 part 2b: the Paranoid Warrior's data (original Samurai.java, TCEntityRegistry; WTFPL). Facts: docs/design/s1-samurai-original-facts.md.
Aspects: MAN, MAGIC, WEAPON, ARMOR 4 -> humanus, praecantatio, aversio (telum), praemunio (the host has no 'tutamen'; praemunio is its protection aspect).
Run from the module root after gen_u3_data.py and before gen_lang.py (lang: gen_samurai_c1.py).
"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

# aspects (original 4 each, kept: the amounts here are scan values, not x2.5)
add_entity_aspects('samurai', [('humanus', 4), ('praecantatio', 4), ('aversio', 4), ('praemunio', 4)])

# spawn: monster, weight 5, group 3-5, every overworld biome. Weight and biome blacklist from the config (ConfiguredSpawns,
# original paranoidWarriorSpawnChance / paranoidWarriorBiomeBlacklist). The research gate is the spawn placement (TCSpawns).
w(f'data/{NS}/neoforge/biome_modifier/samurai.json', {
    'type': f'{NS}:configured_spawns', 'biomes': '#minecraft:is_overworld',
    'spawners': [{'type': f'{NS}:samurai', 'weight': 5, 'minCount': 3, 'maxCount': 5}]})

# drops (original, no looting): 40% one of ring / amulet blank; always 4-13 nuggets of the metal by Type.
def _type(t):
    return [{'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'nbt': '{Type:%db}' % t}}]

def _nuggets(item, types):
    cond = [{'condition': 'minecraft:any_of', 'terms': [c for t in types for c in _type(t)]}] if len(types) > 1 else _type(types[0])
    return {'type': 'minecraft:item', 'name': item, 'conditions': cond,
            'functions': [{'function': 'minecraft:set_count', 'add': False,
                           'count': {'type': 'minecraft:uniform', 'min': 4.0, 'max': 13.0}}]}

w(f'data/{NS}/loot_table/entities/samurai.json', {
    'type': 'minecraft:entity', 'random_sequence': f'{NS}:entities/samurai',
    'pools': [
        {'rolls': 1.0, 'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.4}],
         'entries': [{'type': 'minecraft:item', 'name': f'{T}:ring_mundane', 'weight': 1},
                     {'type': 'minecraft:item', 'name': f'{T}:amulet_mundane', 'weight': 1}]},
        {'rolls': 1.0, 'bonus_rolls': 0.0,
         'entries': [_nuggets(f'{T}:nugget_thaumium', [0]), _nuggets(f'{T}:nugget_void', [1, 2])]},
    ]})

spawn_egg_model('samurai')

# research: the original's pages samurai1 (text) and samurai2 (the picture) as a hidden entry beside the alchemist's, child of 'fallen',
# unlocked by scanning the mob (no Tainted Magic gate, as for the Paladin). The picture is the icon.
copy_from_jar({'textures/gui/samurai.png': 'gui/samurai.png'})
entry('samurai', -5, -4, f'{NS}:textures/gui/samurai.png',
      [f'{NS}:fallen', f'{T}:scanned/entity/{NS}/samurai'],
      [('humanus', 8), ('aversio', 8)], stages=1, autounlock=True, meta=['hidden'], complexity=1)
