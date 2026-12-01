"""U-2 lang (merged by gen_lang.py): the Red-Powered Mind (original text, WTFPL) and the Seeing Eye (port text)."""
import os
NS = 'thaumicconcilium'
_old = {}
for _line in open(os.environ.get('TC_ORIGINAL_LANG', 'tools/original/en_US.lang'), encoding='utf-8'):
    _line = _line.rstrip('\n')
    if '=' in _line and not _line.startswith('#'):
        _k, _v = _line.split('=', 1); _old[_k.strip()] = _v

_NAME = _old['tile.RedPoweredMindBlock.name']
LANG = {
    f'block.{NS}.red_powered_mind': _NAME,
    f'entity.{NS}.red_powered_mind': _old['entity.ThaumicConcilium.RedPoweredMind.name'],
    f'item.{NS}.seeing_eye': 'Seeing Eye',
    f'research.{NS}.red_powered_mind.title': _old['tc.research_name.REDPOWEREDMIND'],
    f'research.{NS}.red_powered_mind.stage_0': _old['tc.research_text.REDPOWEREDMIND'],
    # Original pages first and second, then the port's note on the eye (the original took Automagy's Crystalline Eye).
    f'research.{NS}.red_powered_mind.stage_1': _old['entry.redpoweredmind.first'] + '<BR><BR>' + _old['entry.redpoweredmind.second'].replace('attaching a crystal eye', 'attaching a Seeing Eye')
        + '<BR><BR>The Seeing Eye is a spider eye steeped in vitreus and sensus. Use it on a block to bind it, then set it in the slot of an astral monitor; bound to a mind it shows the signal, bound to anything else it stays dark.',
    f'{NS}.tooltip.seeing_eye': 'Linked to %1$s %2$s %3$s (%4$s)',
    f'message.{NS}.seeing_eye.bound': 'Linked to the mind at %1$s %2$s %3$s',
}
