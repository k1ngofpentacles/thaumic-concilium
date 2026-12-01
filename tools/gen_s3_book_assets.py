"""S3-1: copies the two book pictures of the original's Polished Infusion and Void Permeation pages (Thaumic Concilium 1.1.1,
WTFPL) unaltered. Run from the module root (tools/gen_all.py does it)."""
import os
import shutil

NS = 'thaumicconcilium'
SRC = os.environ.get('TC_ORIGINAL_ASSETS', '../../reference/unpacked/ThaumicConcilium-1.1.1/assets/thaumicconcilium')
OUT = f'src/main/resources/assets/{NS}/textures/gui'

os.makedirs(OUT, exist_ok=True)
for name in ('crystal_book.png', 'rift_book.png'):
    shutil.copyfile(os.path.join(SRC, 'textures/gui', name), os.path.join(OUT, name))
    print('copied', name)
