"""U-1 lang (merged by gen_lang.py): the Overanimated and the Alive Limb, original text (WTFPL)."""
import os
NS = 'thaumicconcilium'
_old = {}
for _line in open(os.environ.get('TC_ORIGINAL_LANG', 'tools/original/en_US.lang'), encoding='utf-8'):
    _line = _line.rstrip('\n')
    if '=' in _line and not _line.startswith('#'):
        _k, _v = _line.split('=', 1); _old[_k.strip()] = _v

LANG = {
    f'entity.{NS}.overanimated': _old['entity.ThaumicConcilium.Overanimated.name'],
    f'entity.{NS}.alive_limb': _old['entity.ThaumicConcilium.ThaumGib.name'],
    f'item.{NS}.overanimated_spawn_egg': _old['entity.ThaumicConcilium.Overanimated.name'] + ' Spawn Egg',
    f'research.{NS}.overanimated.title': _old['entity.ThaumicConcilium.Overanimated.name'],
    f'research.{NS}.overanimated.stage_0': _old['entry.thaumicconcilium.overanimated1'] + '<BR><BR>' + _old['entry.thaumicconcilium.overanimated2'],
}
