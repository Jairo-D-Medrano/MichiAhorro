# Dibuja los íconos (Android y web) a partir de tools/icon/gato.py. Necesita playwright + Chrome.
import os, sys, pathlib
ROOT = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools/icon'))
from gato import svg
from playwright.sync_api import sync_playwright
PUR = '#9B6FE3'
AR = str(ROOT / 'android/app/src/main/res') + '/'
D = {'mdpi': (48, 108), 'hdpi': (72, 162), 'xhdpi': (96, 216), 'xxhdpi': (144, 324), 'xxxhdpi': (192, 432)}
jobs = []
for d, (l, f) in D.items():
    os.makedirs(AR + 'mipmap-' + d, exist_ok=True)
    jobs.append((AR + f'mipmap-{d}/ic_launcher.png', l, svg(l, scale=.86, bgc=PUR)))
    jobs.append((AR + f'mipmap-{d}/ic_launcher_foreground.png', f, svg(f, bg=False, scale=.56)))
W = str(ROOT / 'web') + '/'
os.makedirs(W, exist_ok=True)
jobs += [(W + 'icon-192.png', 192, svg(192, scale=.86, bgc=PUR)), (W + 'icon-512.png', 512, svg(512, scale=.86, bgc=PUR)),
         (W + 'icon-maskable-512.png', 512, svg(512, rx=0, scale=.68, bgc=PUR))]
with sync_playwright() as p:
    b = p.chromium.launch(executable_path=os.environ.get('CHROME', '/usr/bin/google-chrome'))
    for path, size, sv in jobs:
        pg = b.new_page(viewport={'width': size, 'height': size})
        pg.set_content(f'<html><body style="margin:0;background:transparent">{sv}</body></html>')
        pg.screenshot(path=path, omit_background=True, clip={'x': 0, 'y': 0, 'width': size, 'height': size})
        pg.close()
    b.close()
print('íconos listos')
