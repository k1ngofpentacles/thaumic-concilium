"""Generates U-3 data: the Dope Squid ("Doped Squid"). Original (Concilium, WTFPL): entities/other/DopeSquid.java,
integration/HorizonsIntegration.java 174-199 (the vat recipe), registry/TCRecipeRegistry.java 1316-1340 (the display recipe),
registry/TCEntityRegistry.java 171-179 (aspects), registry/Thaumonomicon.java 955-983 (research), textures/entity/dope_squid.png,
textures/items/iconDopeSquid.png. Facts: docs/design/concilium-unscheduled-facts.md section 3; decision U5 A (port 1:1 in Concilium,
gated on Thaumic Bases and Thaumic Horizons). The lang is gen_u3_c1.py.
Run from the module root after gen_u2_data.py and before gen_lang.py.

Every recipe, the research entry and the vat recipe are conditioned on BOTH thaumicbases and thaumichorizons (the entity and its egg
exist whenever Bases is installed; see integration/thaumicbases/BasesEntities).

TC4 -> Thaumaturge: air shard / fire shard -> essentia crystals of aer / ignis (as the Arcane Levitator's shards); tobacco powder
metas 1-8 -> Bases' items in its enum order (eldritch, angry/fighting, saturating/hunger, wisdom/knowledge, miner's/mining,
relaxing/sanity, tainted, wispy); plant -> herba, magic -> praecantatio, man -> humanus, flight -> volatus, beast -> bestia. Vat
instability 4 raw as the other creature_infusion recipes (the display shows 4 / 2.5); aspect amounts kept (64 64 32 64). Scan aspects
MAN, MAGIC, LIFE, ENTROPY 4 -> humanus, praecantatio, victus, perditio, x2.5 as U-1 did (10 each).
"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

TH = 'thaumichorizons'
TB = 'thaumicbases'
COND = [{'type': 'neoforge:mod_loaded', 'modid': TB}, {'type': 'neoforge:mod_loaded', 'modid': TH}]

def cw(path, obj):
    w(path, {'neoforge:conditions': COND, **obj})

# ---------------------------------------------------------------- the creature infusion (Squid -> Dope Squid), original component order
COMPONENTS = [crystal('aer'), it(f'{TB}:tobacco_eldritch'), it(f'{TB}:tobacco_fighting'), it(f'{TB}:tobacco_hunger'),
              it(f'{TB}:tobacco_knowledge'), crystal('ignis'), it(f'{TB}:tobacco_mining'), it(f'{TB}:tobacco_sanity'),
              it(f'{TB}:tobacco_tainted'), it(f'{TB}:tobacco_wispy')]
ASPECTS = [('herba', 64), ('praecantatio', 64), ('humanus', 32), ('volatus', 64)]
cw(f'data/{NS}/recipe/creature_infusion/dope_squid.json', {
    'type': f'{TH}:creature_infusion', 'species': {'input': 'minecraft:squid', 'output': f'{NS}:dope_squid'},
    'components': COMPONENTS, 'aspects': aspects(ASPECTS), 'instability': 4, 'requires': gate('dope_squid', 1)})
cw(f'data/{NS}/recipe/infusion/display_dope_squid.json', {
    'type': f'{T}:infusion', 'catalyst': it(f'{TH}:vat_dummy'), 'components': COMPONENTS, 'aspects': aspects(ASPECTS),
    'instability': instab(4), 'research': gate('dope_squid', 1), 'result': {'count': 1, 'id': f'{NS}:dope_squid_spawn_egg'}})

# ---------------------------------------------------------------- research DOPESQUID (11, -2) cx2, concealed, warp 1
entry('dope_squid', 11, -2, f'{NS}:textures/research/dope_squid.png',
      [f'{NS}:thaumic_horizons', f'~{TH}:infusion_vat', f'~{TB}:tobacco_eldritch', f'~{TB}:tobacco_wispy', f'~{TB}:tobacco_angry',
       f'~{TB}:tobacco_mining', f'~{TB}:tobacco_wisdom', f'~{TB}:tobacco_tainted', f'~{TB}:tobacco_saturating', f'~{TB}:tobacco_sanity'],
      [('herba', 10), ('bestia', 10), ('praecantatio', 10), ('humanus', 10), ('volatus', 10)],
      [f'{NS}:infusion/display_dope_squid'], warp=1, complexity=2, meta=['hidden'])
_p = f'data/{NS}/thaumaturge/research_entry/dope_squid.json'
_e = r(_p)
w(_p, {'neoforge:conditions': COND, **_e})

# ---------------------------------------------------------------- scan aspects, egg model, art
add_entity_aspects('dope_squid', [('humanus', 10), ('praecantatio', 10), ('victus', 10), ('perditio', 10)])
# The entity type exists only with Bases: a data map entry for a missing type is a load error, so this one value is conditional
# (NeoForge's per-value form {"neoforge:conditions": [...], "neoforge:value": <value>}).
_m = f'data/{T}/data_maps/entity_type/entity_aspects.json'
_map = r(_m)
_map['values'][f'{NS}:dope_squid'] = {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': TB}],
                                      'neoforge:value': _map['values'][f'{NS}:dope_squid']}
w(_m, _map)
spawn_egg_model('dope_squid')
copy_from_jar({'textures/entity/dope_squid.png': 'entity/dope_squid.png', 'textures/items/iconDopeSquid.png': 'research/dope_squid.png'})

# ---------------------------------------------------------------- loot (DopeSquid.func_70628_a: nextInt(3 + looting) + 1 ink sacs)
w(f'data/{NS}/loot_table/entities/dope_squid.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}:entities/dope_squid', 'pools': [
    {'rolls': 1.0, 'bonus_rolls': 0.0, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:ink_sac', 'functions': [
        {'function': 'minecraft:set_count', 'add': False, 'count': {'type': 'minecraft:uniform', 'min': 1.0, 'max': 3.0}},
        {'function': f'{NS}:exact_enchant_bonus', 'enchantment': 'minecraft:looting'}]}]}]})
