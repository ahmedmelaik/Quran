"""Checks that the recordings of every reciter in the catalog can be downloaded."""
import json
import sys
import urllib.request
from concurrent.futures import ThreadPoolExecutor

AYAHS = ['001001', '002286', '018110', '036083', '067001', '112001', '114006']


def works(url):
    request = urllib.request.Request(url, headers={'Range': 'bytes=0-99', 'User-Agent': 'curl/8'})
    try:
        with urllib.request.urlopen(request, timeout=30) as answer:
            return 'audio' in answer.headers.get('Content-Type', '') and len(answer.read()) > 0
    except OSError:
        return False


def check(qari):
    names = [ayah[:3] for ayah in AYAHS] if qari['db'] else AYAHS
    return qari, [name for name in names if not works(f"{qari['url']}{name}.mp3")]


catalog = json.load(open('common/audio/catalogs/hafs.json'))
with ThreadPoolExecutor(10) as pool:
    results = list(pool.map(check, catalog['qaris']))
for qari, missing in results:
    print('MISSING' if missing else 'ok', qari['id'], qari['nameResource'], qari['url'], *missing)
sys.exit(any(missing for _, missing in results))
