"""U-3 lang (merged by gen_lang.py): the Dope Squid, original text (WTFPL)."""
import os
NS = 'thaumicconcilium'
_old = {}
for _line in open(os.environ.get('TC_ORIGINAL_LANG', 'tools/original/en_US.lang'), encoding='utf-8'):
    _line = _line.rstrip('\n')
    if '=' in _line and not _line.startswith('#'):
        _k, _v = _line.split('=', 1); _old[_k.strip()] = _v

LANG = {
    f'entity.{NS}.dope_squid': _old['entity.ThaumicConcilium.DopeSquid.name'],
    f'item.{NS}.dope_squid_spawn_egg': _old['entity.ThaumicConcilium.DopeSquid.name'] + ' Spawn Egg',
    f'research.{NS}.dope_squid.title': _old['tc.research_name.DOPESQUID'],
    f'research.{NS}.dope_squid.stage_0': _old['tc.research_text.DOPESQUID'],
    f'research.{NS}.dope_squid.stage_1': _old['entry.dopesquid.first'],
}
