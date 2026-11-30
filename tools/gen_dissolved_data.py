"""S2 part 2: the Dissolved's data (original Dissolved.java, TCEntityRegistry; WTFPL). Facts: docs/design/s2-dissolved-original-facts.md.
Aspects: humanus, vacuos, alienis, limus 4 each. The host has no 'limus' (g1-host-facts: limus -> aqua), so aqua 4.
Run from the module root after gen_samurai_data.py and before gen_lang.py (lang: gen_dissolved_c1.py).
"""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

add_entity_aspects('dissolved', [('humanus', 4), ('vacuos', 4), ('alienis', 4), ('aqua', 4)])

# spawn (S2-2): monster, weight 5, groups 1-2, every Overworld biome; weight and blacklist from the config (ConfiguredSpawns,
# mobs.dissolvedSpawnChance / mobs.dissolvedBiomeBlacklist). The research gate is the spawn placement (TCSpawns).
w(f'data/{NS}/neoforge/biome_modifier/dissolved.json', {
    'type': f'{NS}:configured_spawns', 'biomes': '#minecraft:is_overworld',
    'spawners': [{'type': f'{NS}:dissolved', 'weight': 5, 'minCount': 1, 'maxCount': 2}]})

# drops (original): 0-5 void seeds, +0-1 per looting level, no chance roll.
w(f'data/{NS}/loot_table/entities/dissolved.json', {
    'type': 'minecraft:entity', 'random_sequence': f'{NS}:entities/dissolved',
    'pools': [{'rolls': 1.0, 'bonus_rolls': 0.0, 'entries': [{
        'type': 'minecraft:item', 'name': f'{T}:void_seed',
        'functions': [
            {'function': 'minecraft:set_count', 'add': False, 'count': {'type': 'minecraft:uniform', 'min': 0.0, 'max': 5.0}},
            {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting',
             'count': {'type': 'minecraft:uniform', 'min': 0.0, 'max': 1.0}}]}]}]})

spawn_egg_model('dissolved')

# research: the original's pages dissolved1 (text) and dissolved2 (the picture) as a hidden entry beside the Paranoid Warrior's,
# unlocked by scanning the mob. The picture is stage 1's image page and the icon.
copy_from_jar({'textures/gui/dissolved.png': 'gui/dissolved.png'})
entry('dissolved', -6, -4, f'{NS}:textures/gui/dissolved.png',
      [f'{NS}:fallen', f'{T}:scanned/entity/{NS}/dissolved'],
      [('humanus', 8), ('vacuos', 8)], stages=2, autounlock=True, meta=['hidden'], complexity=1)
