"""Generates U-1 data: the Overanimated and its Alive Limbs (ThaumGib). Original (Concilium, WTFPL): mobs/Overanimated.java, mobs/ThaumGib.java,
TCEntityRegistry.java 157-164 and 345-360, Thaumonomicon.java 221-222 and 245. Facts: docs/design/concilium-unscheduled-facts.md section 1.
Run from the module root after gen_phase4_data.py / gen_phase10_data.py and before gen_lang.py (the lang is gen_u1_c1.py).
"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

HORIZONS = [{'type': 'neoforge:mod_loaded', 'modid': 'thaumichorizons'}]

# ---------------------------------------------------------------- spawn: monster, weight 5 (TCConfig.overanimatedSpawnChance), groups 1-2, every biome
# but the Causal Bouillon (as the Mad Thaumaturge's modifier), only with Thaumic Horizons (the original registered the mob only then).
add_spawns('overanimated', 'overanimated', 5, 1, 2,
           biomes={'type': 'neoforge:not', 'value': f'{NS}:causal_bouillon'}, cond=HORIZONS)

# ---------------------------------------------------------------- loot
# The Overanimated's own onDeath is empty: no drops. An explicit empty table (the default path of the entity type).
w(f'data/{NS}/loot_table/entities/overanimated.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}:entities/overanimated', 'pools': []})

# Alive Limb (ThaumGib.func_70628_a): r = nextInt(10): 0-3 beef (40%), 4-6 chicken (30%), 7-9 pork (30%); count nextInt(2) + looting (exactly).
def _meat(item, weight):
    return {'type': 'minecraft:item', 'name': f'{T}:{item}', 'weight': weight, 'functions': [
        {'function': 'minecraft:set_count', 'add': False, 'count': {'type': 'minecraft:uniform', 'min': 0.0, 'max': 1.0}},
        {'function': f'{NS}:exact_enchant_bonus', 'enchantment': 'minecraft:looting'}]}
w(f'data/{NS}/loot_table/entities/alive_limb.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}:entities/alive_limb', 'pools': [
    {'rolls': 1.0, 'bonus_rolls': 0.0, 'entries': [_meat('chunk_beef', 4), _meat('chunk_chicken', 3), _meat('chunk_pork', 3)]}]})

# ---------------------------------------------------------------- scan aspects (MAN, MAGIC, LIFE, ELDRITCH 4; FLESH, MAGIC, LIFE, ENTROPY 4; x2.5)
add_entity_aspects('overanimated', [('humanus', 10), ('praecantatio', 10), ('victus', 10), ('alienis', 10)])
add_entity_aspects('alive_limb', [('forbiddenmagic:corpus', 10), ('praecantatio', 10), ('victus', 10), ('perditio', 10)])

spawn_egg_model('overanimated')

# ---------------------------------------------------------------- art (Concilium's own, WTFPL)
copy_from_jar({'textures/entity/overanimated.png': 'entity/overanimated.png', 'textures/gui/overanimated.png': 'gui/overanimated.png'})

# ---------------------------------------------------------------- bestiary
# The original's two pages (overanimated1 text, overanimated2 the picture) gated on TCHORIZONS and on scanning an Overanimated. The 'fallen'
# entry cannot carry a conditioned page, so (as for the Burned Witch and the Sloppy Alchemist) the pages are a hidden child entry of
# 'fallen' whose file is conditioned on Horizons, opened by scanning the Overanimated. Scanning it also opens the bestiary itself.
entry('overanimated', -2, -4, f'{NS}:textures/gui/overanimated.png',
      [f'{NS}:fallen', f'{T}:scanned/entity/{NS}/overanimated'],
      [('humanus', 8), ('praecantatio', 8)], stages=1, autounlock=True, meta=['hidden'], complexity=1)
_p = f'data/{NS}/thaumaturge/research_entry/overanimated.json'
_e = r(_p)
w(_p, {'neoforge:conditions': HORIZONS, **_e})
