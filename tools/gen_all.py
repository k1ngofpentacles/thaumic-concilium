#!/usr/bin/env python3
"""Run every generator in dependency order (run from the module root: python -I tools/gen_all.py).

Phase 4 before 6a/6b/6c (data maps are read-modify-write); lang last. Add new gen_phaseNx_data.py to PHASES.
"""
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
PHASES = ['gen_phase1_data.py', 'gen_phase2_data.py', 'gen_phase3_data.py', 'gen_phase3b_data.py',
          'gen_phase4_data.py', 'gen_phase6a_data.py', 'gen_phase6b_data.py', 'gen_phase6c_data.py', 'gen_phase7_data.py', 'gen_phase8_data.py', 'gen_phase8_protobody.py', 'gen_phase5a_data.py', 'gen_phase5a_levitator.py', 'gen_phase5a_tower.py',
          'gen_phase5b_data.py', 'gen_phase5b_trunk.py', 'gen_shield_foci_data.py', 'gen_wisp_variants.py', 'gen_art_redraw.py', 'gen_crimson_outfits.py', 'gen_c2_bulwark.py', 'gen_c3b_bard.py', 'gen_c4a_fae.py', 'gen_c4c_knot.py', 'gen_c4b_fae_art.py', 'gen_c4b_cart_art.py', 'gen_c4b_ravager_gear_art.py','gen_phase8_sin_auras.py', 'gen_phase10_data.py', 'gen_phase10_site.py', 'gen_phase10_site_look.py', 'gen_phase10_blood.py', 'gen_u1_data.py', 'gen_u2_data.py', 'gen_u2_eye.py', 'gen_u3_data.py', 'gen_samurai_data.py', 'gen_samurai_look.py', 'gen_dissolved_data.py', 'gen_s3_book_assets.py', 'gen_lang.py']

for name in PHASES:
    print('==', name, flush=True)
    r = subprocess.run([sys.executable, '-I', os.path.join(HERE, name)])
    if r.returncode != 0:
        sys.exit(f'{name} failed with exit code {r.returncode}')
print('all generators done')
