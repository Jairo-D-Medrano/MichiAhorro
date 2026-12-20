# Genera la app lista para usar desde src/index.html:
#   android/app/src/main/assets/index.html  (lo que va dentro del APK)
#   web/  (versión web instalable, funciona sin internet)
# Uso: python3 tools/build.py      (los íconos aparte: python3 tools/iconos.py)
import base64, json, pathlib, re, shutil
ROOT = pathlib.Path(__file__).resolve().parent.parent
src = (ROOT / 'src/index.html').read_text(encoding='utf-8')
fd = ROOT / 'tools/fonts'
b64 = lambda f: base64.b64encode((fd / f).read_bytes()).decode()
fonts = ("<style>@font-face{font-family:Outfit;font-weight:400 500;font-display:swap;src:url(data:font/ttf;base64,%s) format('truetype')}"
         "@font-face{font-family:Outfit;font-weight:600 800;font-display:swap;src:url(data:font/ttf;base64,%s) format('truetype')}</style>"
         % (b64('Outfit-Regular.ttf'), b64('Outfit-Bold.ttf')))
assert src.count('<!--FUENTES-->') == 1
app = src.replace('<!--FUENTES-->', fonts)
version = re.search(r"const VERSION='([^']+)'", src).group(1)
gradle = (ROOT / 'android/app/build.gradle.kts').read_text()
gv = re.search(r'versionName = "([^"]+)"', gradle).group(1)
assert gv == version, f'La versión no coincide: src {version} y build.gradle.kts {gv}'

assets = ROOT / 'android/app/src/main/assets'
assets.mkdir(parents=True, exist_ok=True)
(assets / 'index.html').write_text(app, encoding='utf-8')
shutil.copy(fd / 'Outfit-OFL.txt', assets / 'Outfit-OFL.txt')

web = ROOT / 'web'
web.mkdir(exist_ok=True)
(web / 'index.html').write_text(app.replace('<!--FUENTES-->', '').replace(
    '<meta name="theme-color"', '<link rel="manifest" href="manifest.webmanifest">\n<link rel="apple-touch-icon" href="icon-192.png">\n<meta name="theme-color"', 1)
    .replace('load();applyTheme();render();', "load();applyTheme();render();\nif('serviceWorker' in navigator&&/^https?:/.test(location.protocol))navigator.serviceWorker.register('sw.js').catch(()=>{});", 1), encoding='utf-8')
(web / 'manifest.webmanifest').write_text(json.dumps({
    "name": "MichiAhorro", "short_name": "MichiAhorro", "description": "Controla tu dinero y junta para tus metas, sin internet.",
    "lang": "es", "start_url": "./", "scope": "./", "display": "standalone", "background_color": "#9B6FE3", "theme_color": "#8358dd",
    "icons": [{"src": "icon-192.png", "sizes": "192x192", "type": "image/png"}, {"src": "icon-512.png", "sizes": "512x512", "type": "image/png"},
              {"src": "icon-maskable-512.png", "sizes": "512x512", "type": "image/png", "purpose": "maskable"}]}, ensure_ascii=False, indent=2))
(web / 'sw.js').write_text("""const V='michiahorro-%s';
const FILES=['./','./index.html','./manifest.webmanifest','./icon-192.png','./icon-512.png','./icon-maskable-512.png'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(V).then(c=>c.addAll(FILES)).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==V).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{const r=e.request;if(r.method!=='GET'||new URL(r.url).origin!==location.origin)return;
  e.respondWith(caches.match(r,{ignoreSearch:true}).then(hit=>hit||fetch(r)))});
""" % version)
shutil.copy(fd / 'Outfit-OFL.txt', web / 'Outfit-OFL.txt')
print('listo', version, len(app), 'bytes')
