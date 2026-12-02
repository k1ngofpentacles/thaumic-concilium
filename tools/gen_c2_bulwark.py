"""C2 part 1: the Crimson Bulwark's data (a Crimson Paladin subclass with its own entity type).
Mirrors the paladin's lines in gen_phase5a_data.py: loot table (:126), equipment table (:138), scan aspects (:148) plus praemunio 5,
spawn egg model. The outfit table lives in gen_crimson_outfits.py and the dagger tag in gen_phase5b_trunk.py (the Bulwark is added
beside the paladin there); the name and egg in gen_lang.py. The body texture is the paladin's (look: Fable round C2)."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from genlib import *

NAME = 'crimson_bulwark'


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
w(f'data/{NS}/loot_table/equipment/{NAME}.json', {'type': 'minecraft:equipment', 'random_sequence': f'{NS}:equipment/{NAME}',
    'pools': [_pool([{'type': 'minecraft:item', 'name': i}]) for i in
              ['thaumaturge:crimson_robe_helm', 'thaumaturge:crimson_plate_chest', 'thaumaturge:crimson_robe_legs', 'thaumaturge:crimson_boots']]})
add_entity_aspects(NAME, [('humanus', 10), ('victus', 10), ('alienis', 10), ('praecantatio', 10), ('praemunio', 5)])
spawn_egg_model(NAME)

# ---------------------------------------------------------------- part 2: mob_spell presets and the casting kit
# Folder: data/<ns>/castlelib/mob_spell/<id>.json (castlelib:mob_spell datapack registry; Castle Lib's own test data lives at
# tools/pack-test/.../data/castlelib_test/castlelib/mob_spell/bolt.json). Helper shapes copied from gen_phase1_data.py:89-94.
def n(part, settings=None, children=(), ns=T):
    d = {'part': f'{ns}:{part}'}
    if settings: d['settings'] = settings
    if children: d['children'] = list(children)
    return d
def spell(style, *children): return {'style': style, 'root': {'part': 'thaumaturge:origin', 'children': list(children)}}

# PROVISIONAL(c2-bulwark-spells): counter = riposte > earth (2) > air (2), the player's shape Riposte > effects (shield-foci-design §2): the release targets the attacker directly (a ray beneath would start at the attacker and miss it, RayDelivery:48-50); an effect passes its targets on (AbstractEffectBehavior.execute -> ctx.proceed). Ranged = projectile > fire (power 2). Both instant.
# card 1 A: the Aegis preset is the player's form, Self > Aegis (docs/design/shield-foci-design.md section 3).
MOB_SPELLS = {
    'aegis': spell('instant', n('self', children=[n('aegis', ns=NS)])),
    'bulwark_counter': spell('instant', n('riposte', ns=NS, children=[n('earth', {'power': 2}, children=[n('air', {'power': 2})])])),
    # card 6 A "damage plus knockback": aer affinity is knockback only, terra deals damage [HOST affinity data]; air last so the push follows the hit
    'bulwark_bolt': spell('instant', n('projectile', children=[n('fire', {'power': 2})])),
}
for _k, _v in MOB_SPELLS.items():
    w(f'data/{NS}/castlelib/mob_spell/{_k}.json', _v)

# PROVISIONAL(c2-bulwark-kit): every number below (ranges, cooldowns, weights, preference values, tier).
# follow_up has weight 0: CastKitGoal.pick skips weight <= 0 (CastKitGoal.java:110) while takeQueued (:73-88) does not look at weight,
# so it runs only through the guard's `then`.
_kit_move = lambda i, t, **kw: dict({'id': i, 'type': t}, **kw)
w(f'data/{NS}/castlelib/casting_kit/{NAME}.json', {
    'entities': f'{NS}:{NAME}',
    'tier': 'thaumaturge:focus_1',  # PROVISIONAL(c2-bulwark-kit)
    'moves': [
        _kit_move('guard', f'{NS}:guard', ticks=40, aegis=True, hand='off', max_range=4, cooldown=60, preference='ward',
                  then={'move': 'follow_up', 'trigger': f'{NS}:block_landed', 'window': 20}),
        _kit_move('riposte', f'{NS}:riposte', preset=f'{NS}:bulwark_counter', hand='off', max_range=6, cooldown=100, preference='ward'),
        _kit_move('ranged', 'castlelib:cast', preset=f'{NS}:bulwark_bolt', hand='main', min_range=6, max_range=16, cooldown=60,
                  preference='offense'),
        _kit_move('follow_up', 'castlelib:cast', preset=f'{NS}:bulwark_bolt', hand='main', weight=0, min_range=0, max_range=16, cooldown=0),
    ],
    'preference': {'ward': 1.5, 'offense': 1.0},
})
# ---------------------------------------------------------------- part 3: the hint entry and its four unlock paths (USER 2026-12-01)
# Blocked, riposted and killed by a Bulwark complete the key in code (CrimsonBulwark.teach); a scan completes it here.
w(f'data/{NS}/thaumaturge/scan/{NAME}.json', {'entities': [f'{NS}:{NAME}'], 'key': f'{NS}:scanned/{NAME}'})
# The hint entry (hidden + autounlock, one stage), free cell (-7, 9) in the crimson cluster; riposte_focus holds it as a hidden parent.
entry(NAME, -7, 9, f'{NS}:{NAME}_spawn_egg', [f'{NS}:thaumaturges', f'{NS}:scanned/{NAME}'],
      [('praemunio', 3), ('humanus', 3)], meta=['hidden'], complexity=1, stages=1, autounlock=True)
print('crimson bulwark data written')
