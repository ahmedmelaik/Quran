"""Writes the adhkar and hadiths under app/src/main/assets/texts, word for word from their sites.

python3 .github/fetch_texts.py [folder that keeps the downloads]

Adhkar: hisnmuslim.com, checked against the book on risala.prh.gov.sa.
Hadiths and the forty of an-Nawawi: hadeethenc.com, which asks for its version number to be shown.
"""
import collections
import difflib
import html
import io
import json
import pathlib
import re
import sqlite3
import sys
import tempfile
import unicodedata
import urllib.request
import zipfile

ASSETS = pathlib.Path(__file__).parent.parent / 'app/src/main/assets/texts'
CACHE = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else tempfile.mkdtemp())
HISN = 'https://www.hisnmuslim.com/api/ar/'
BOOK = 'https://risala.prh.gov.sa/ar/contents/51'
ENCYCLOPEDIA = 'https://hadeethenc.com/ar/browse/'

MARKS = '[\u0610-\u061a\u064b-\u065f\u0670\u06d6-\u06ed\u0640\u200c-\u200f\u202a-\u202e]'

# The site gives 1 for these although their own text, and the book, say how often: id -> words, count
COUNTS = {83: ('سبع مرات', 7), 148: ('سبع مرات', 7), 119: ('ثلاث مرات', 3), 130: ('ثلاث مرات', 3)}

# Chapter 27 holds the adhkar of the morning and of the evening. The text of these says which one it is for.
DAY = 27
MORNING, EVENING = (271, 'أذكار الصباح'), (272, 'أذكار المساء')
ONLY = {93: 'إذا أصبح', 94: 'إذا أصبح', 95: 'إذا أصبح', 97: 'إذا أمسى'}
# "[وإذا أمسى قال: ...]" after these is the complete wording for the evening; after others it is only its beginning
FULL_EVENING = (78, 89)

# Number among the forty -> id in the encyclopedia. The page of a hadith confirms its number, except for those in
# UNNUMBERED, which the encyclopedia quotes from al-Bukhari, Muslim or at-Tirmidhi.
NAWAWI = dict(enumerate((
    66511, 4563, 66512, 66513, 66514, 66515, 66516, 4211, 66517, 66518, 66519, 65255, 66520, 4714, 5437, 4709, 66521,
    4302, 66522, 66523, 66524, 66525, 66526, 4810, 4558, 66527, 66540, 66529, 66530, 66510, 4307, 66531, 66532, 65001,
    4706, 4801, 66533, 66534, 4216, 4704, 66535, 5456
), 1))
UNNUMBERED = {2, 8, 14, 15, 16, 24, 25, 34, 35, 36, 40, 42}


def get(url, name):
    path = CACHE / name
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        with urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'}), timeout=60) as page:
            path.write_bytes(page.read())
    return path.read_bytes()


def plain(text):
    return re.sub(MARKS, '', text)


def clean(text):
    """Letters in the shapes of an old encoding become normal letters, and runs of spaces become one."""
    text = re.sub('[\ufb50-\ufbff\ufe70-\ufefc]+', lambda match: unicodedata.normalize('NFKC', match[0]), text)
    return re.sub(r'[ \t\r\xa0]+', ' ', text).strip()


def words(text):
    text = plain(text.replace('ﷺ', ' صلى الله عليه وسلم '))
    for letters, one in (('أإآٱ', 'ا'), ('ى', 'ي'), ('ة', 'ه'), ('ؤ', 'و'), ('ئ', 'ي')):
        text = re.sub(f'[{letters}]', one, text)
    return re.findall('[\u0621-\u064a]+', text)


def write(name, value):
    path = ASSETS / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, separators=(',', ':')) + '\n', encoding='utf-8')


def hisn(name):
    return json.loads(get(HISN + name, f'hisn/{name}').decode('utf-8-sig'), strict=False)


def book():
    page = re.sub(r'(?s)<(script|style)[^>]*>.*?</\1>', '', get(BOOK, 'book.html').decode())
    page = re.sub(r'<(p|br|h\d|div|li)[^>]*>', '\n', page)
    return html.unescape(re.sub('<[^>]+>', '', page))


def split_day(items):
    """The adhkar of the morning and those of the evening."""
    morning, evening = [], []
    for number, dhikr in items:
        said = ONLY.get(number)
        if said:
            assert said in plain(dhikr['text']), dhikr
        text, _, note = dhikr['text'].partition('[')
        if not note.strip().startswith('وإذا أمسى'):
            text = dhikr['text']
        text = text.strip()
        if said != 'إذا أمسى':
            morning.append({**dhikr, 'text': text})
        if said != 'إذا أصبح':
            if number in FULL_EVENING:
                dhikr = {**dhikr, 'text': re.fullmatch(r'\s*وإذا أمسى قال:\s*([^]]*)]', note)[1]}
            evening.append(dhikr)
    return morning, evening


def adhkar():
    printed = book()
    titles = {int(number): title for number, title in re.findall(r'(?m)^\s*(\d+)\. (.*)$', printed)}
    chapters, all_items = [], []
    for entry in hisn('husn_ar.json')['العربية']:
        (_, found), = hisn(f"{entry['ID']}.json").items()
        items = []
        for one in found:
            text, count = clean(one['ARABIC_TEXT']), one['REPEAT']
            if one['ID'] in COUNTS:
                said, right = COUNTS[one['ID']]
                assert said in plain(text) and count == 1, one
                count = right
            items.append((one['ID'], {'text': text, 'count': count}))
        all_items += [(entry['ID'], number, dhikr) for number, dhikr in items]
        if entry['ID'] == DAY:
            chapters += [{'id': number, 'title': title, 'items': part}
                         for (number, title), part in zip((MORNING, EVENING), split_day(items))]
        else:
            title = clean(entry['TITLE'])
            # a misread letter in the title on the site
            if 'مترلا' in title:
                title = plain(titles[entry['ID']]).split('\t')[0].strip()
            chapters.append({'id': entry['ID'], 'title': title, 'items': [dhikr for _, dhikr in items]})
    write('adhkar.json', {'chapters': chapters})
    print(len(chapters), 'chapters,', len(all_items), 'adhkar')
    compare(all_items, words(printed))


def compare(items, printed):
    """Prints every word in which a dhikr differs from the book."""
    places = collections.defaultdict(list)
    for place, pair in enumerate(zip(printed, printed[1:])):
        places[pair].append(place)
    same = 0
    for chapter, number, dhikr in items:
        said = words(dhikr['text'])
        votes = collections.Counter(
            (place - index) // 12 for index, pair in enumerate(zip(said, said[1:])) if len(places[pair]) < 40
            for place in places[pair])
        if not votes:
            print(chapter, number, 'not found:', dhikr['text'])
            continue
        start = max(votes, key=lambda block: votes[block] + votes[block + 1]) * 12
        near = printed[max(0, start - 15):start + len(said) + 40]
        matcher = difflib.SequenceMatcher(None, said, near, autojunk=False)
        blocks = [block for block in matcher.get_matching_blocks() if block.size]
        first, last = blocks[0].b, blocks[-1].b + blocks[-1].size
        changes = [f"[{' '.join(said[a:b])}] -> [{' '.join(near[c:d])}]"
                   for kind, a, b, c, d in matcher.get_opcodes()
                   if kind != 'equal' and not (kind == 'insert' and (d <= first or c >= last))]
        if changes:
            print(chapter, number, *changes)
        else:
            same += 1
    print(same, 'of', len(items), 'have exactly the words of the book')


def encyclopedia():
    with zipfile.ZipFile(io.BytesIO(get(ENCYCLOPEDIA + 'download/ar/sqlite', 'encyclopedia.zip'))) as archive:
        name, = (name for name in archive.namelist() if name.endswith('.sqlite'))
        database = CACHE / 'encyclopedia.sqlite'
        database.write_bytes(archive.read(name))
    with zipfile.ZipFile(io.BytesIO(get(ENCYCLOPEDIA + 'download/ar', 'encyclopedia.xlsx'))) as sheet:
        version = re.search(r'\(v([\d.]+)\)', sheet.read('xl/sharedStrings.xml').decode())[1]

    connection = sqlite3.connect(database)
    hadiths = {}
    for number, *values in connection.execute(
            'SELECT id, title, hadeeth, attribution, grade, explanation FROM hadeeths ORDER BY tarteeb, id'):
        title, text, attribution, grade, explanation = ((value or '').strip() for value in values)
        assert title and text, number
        hadiths[number] = dict(id=number, title=title, text=text, attribution=attribution, grade=grade,
                               explanation=explanation)

    categories = {number: (title, parent) for number, title, parent in
                  connection.execute('SELECT id, title, parent_id FROM categories')}
    members = collections.defaultdict(set)
    for category, number in connection.execute('SELECT category_id, hadeeth_id FROM category_hadeeth'):
        # up to the subjects below the seven main ones
        while (parent := categories[category][1]) and categories[parent][1]:
            category = parent
        if number in hadiths:
            members[category].add(number)
    for old in (ASSETS / 'hadith').glob('*.json'):
        old.unlink()
    index = []
    for category in sorted(members, key=lambda one: (categories[one][1] or one, one)):
        items = [hadith for number, hadith in hadiths.items() if number in members[category]]
        index.append({'id': category, 'title': categories[category][0].strip(), 'count': len(items)})
        write(f'hadith/{category}.json', {'items': items})
    write('hadith/index.json', {'version': version, 'categories': index})
    print('version', version, len(hadiths), 'hadiths,', len(set().union(*members.values())), 'in', len(index), 'subjects')
    return hadiths


def nawawi(hadiths):
    items = []
    for number, key in NAWAWI.items():
        page = get(f'{ENCYCLOPEDIA}hadith/{key}', f'nawawi/{key}.html').decode()
        said = re.search(r'"reference":"الأربعون النووية - (\d+)"', page)
        assert (said is None) if number in UNNUMBERED else int(said[1]) == number, (number, key)
        items.append({**hadiths[key], 'id': number})
    write('nawawi.json', {'items': items})
    print(len(items), 'of an-Nawawi')


if __name__ == '__main__':
    adhkar()
    nawawi(encyclopedia())
