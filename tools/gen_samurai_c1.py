"""S1 part 2b lang (merged by gen_lang.py): the Paranoid Warrior, original text (WTFPL)."""
import os

NS = 'thaumicconcilium'
_old = {}
for _line in open(os.environ.get('TC_ORIGINAL_LANG', 'tools/original/en_US.lang'), encoding='utf-8'):
    _line = _line.rstrip('\n')
    if '=' in _line and not _line.startswith('#'):
        _k, _v = _line.split('=', 1)
        _old[_k.strip()] = _v

LANG = {
    f'entity.{NS}.samurai': _old['entity.ThaumicConcilium.Samurai.name'],
    f'item.{NS}.samurai_spawn_egg': _old['entity.ThaumicConcilium.Samurai.name'] + ' Spawn Egg',
    f'research.{NS}.samurai.title': _old['entity.ThaumicConcilium.Samurai.name'],
    f'research.{NS}.samurai.stage_0': _old['entry.thaumicconcilium.samurai1'],
}
