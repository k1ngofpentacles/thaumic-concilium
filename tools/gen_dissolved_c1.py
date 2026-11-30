"""S2 part 2 lang (merged by gen_lang.py): the Dissolved, original text (WTFPL)."""
import os

NS = 'thaumicconcilium'
_old = {}
for _line in open(os.environ.get('TC_ORIGINAL_LANG', 'tools/original/en_US.lang'), encoding='utf-8'):
    _line = _line.rstrip('\n')
    if '=' in _line and not _line.startswith('#'):
        _k, _v = _line.split('=', 1)
        _old[_k.strip()] = _v

LANG = {
    f'entity.{NS}.dissolved': _old['entity.ThaumicConcilium.Dissolved.name'],
    f'item.{NS}.dissolved_spawn_egg': _old['entity.ThaumicConcilium.Dissolved.name'] + ' Spawn Egg',
    f'research.{NS}.dissolved.title': _old['entity.ThaumicConcilium.Dissolved.name'],
    f'research.{NS}.dissolved.stage_0': _old['entry.thaumicconcilium.dissolved1'],
    f'research.{NS}.dissolved.stage_1': _old['entry.thaumicconcilium.dissolved2'],
}
