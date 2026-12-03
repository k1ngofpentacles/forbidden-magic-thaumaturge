"""Generates Forbidden Magic's Thaumaturge datapack content from the shared core catalogs.

The core describes aspects, research and recipes in host-neutral terms (tools/catalog.json, dumped by
tools/CatalogDump.java). Thaumaturge registers all of these from datapack JSON, so this script lowers the catalog
into that JSON once, at build time, instead of a runtime adapter doing it. Run from the repo root:

    python3 tools/gen_thaumaturge_data.py

Scaling (TC4 -> Thaumaturge, which uses TC6-sized numbers):
  * infusion essentia x2, infusion-enchantment essentia x4, crucible essentia x3
  * object/entity aspects x2.5 (Forbidden's additions only; Thaumaturge's own values for an item are kept)
  * arcane: vis = sum of the TC4 costs (min 5), crystals = ceil(cost / 10) per aspect
  * research note aspects ceil(n / 2), clamped to 2..6; complexity clamped to 1..3
"""
import json, math, os
from collections import OrderedDict

ROOT = 'src/main/resources'
NS = 'forbiddenmagic'
FALLBACK = 'packs/infernum_fallback'   # under ROOT; must match TtFallbackPacks.INFERNUM_PACK
T = 'thaumaturge'
CAT = json.load(open('tools/catalog.json'))
# Thaumaturge's own data maps, needed to merge object/entity aspects. The workspace's tools/decompile.ps1 unpacks
# the Thaumaturge jar to reference/unpacked/thaumaturge; TT_DATA overrides the location.
TT_JAR_DATA = os.environ.get('TT_DATA') or next(
    (p for p in ('../../reference/unpacked/thaumaturge/data/thaumaturge', '/tmp/ttjar/data/thaumaturge') if os.path.isdir(p)),
    '../../reference/unpacked/thaumaturge/data/thaumaturge')

written = []
def w(path, obj):
    p = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write('\n')
    written.append(path)

# ------------------------------------------------------------------ aspect ids (mirrors TtAspects.CONCEPTS)
CONCEPTS = {
    'air': 'aer', 'earth': 'terra', 'fire': 'ignis', 'water': 'aqua', 'order': 'ordo', 'entropy': 'perditio',
    'aura': 'auram', 'beast': 'bestia', 'craft': 'fabrico', 'crystal': 'vitreus', 'darkness': 'tenebrae',
    'eldritch': 'alienis', 'energy': 'potentia', 'exchange': 'permutatio', 'flesh': 'forbiddenmagic:corpus', 'flight': 'volatus',
    'greed': 'desiderium', 'heal': 'victus', 'hunger': 'desiderium', 'life': 'victus', 'magic': 'praecantatio',
    'mechanism': 'machina', 'metal': 'metallum', 'mind': 'cognitio', 'mine': 'instrumentum', 'plant': 'herba',
    'poison': 'mortuus', 'senses': 'sensus', 'soul': 'spiritus', 'taint': 'vitium', 'tool': 'instrumentum',
    'trap': 'vinculum', 'travel': 'motus', 'tree': 'herba', 'void': 'vacuos', 'weapon': 'aversio', 'cloth': 'fabrico',
    'slime': 'aqua', 'light': 'lux', 'cold': 'gelum', 'death': 'mortuus', 'undead': 'exanimis', 'man': 'humanus',
    'armor': 'praemunio', 'motion': 'motus', 'glass': 'vitreus', 'weather': 'aer',
}
TC4_TAGS = {'corpus': 'forbiddenmagic:corpus', 'pannus': 'fabrico', 'limus': 'aqua', 'lucrum': 'desiderium', 'venenum': 'mortuus',
            'fames': 'desiderium', 'telum': 'aversio', 'sano': 'victus', 'tutamen': 'praemunio', 'iter': 'motus',
            'messis': 'herba', 'perfodio': 'instrumentum', 'arbor': 'herba', 'meto': 'herba'}
INFERNUM = 'thaumadditions:infernum'

def full(x):
    """A mapping value is a Thaumaturge path, or a full id for an aspect of ours (corpus)."""
    return x if ':' in x else f'{T}:{x}'

def aspect(cid):
    ns, path = cid.split(':', 1)
    if cid == f'{NS}:infernus':
        return INFERNUM
    if ns == NS and path.startswith('concept/'):
        return full(CONCEPTS[path[len('concept/'):]])
    if ns == 'thaumcraft':
        return full(TC4_TAGS.get(path, CONCEPTS.get(path, path)))
    return cid

def amounts(lst, scale=1.0, rnd=round):
    out = OrderedDict()
    for a in lst:
        k = aspect(a['aspect'])
        out[k] = out.get(k, 0) + a['amount']
    return [{'aspect': k, 'amount': max(1, int(rnd(v * scale)))} for k, v in out.items()]

def nice(v):
    """Round essentia to tidy numbers the way Thaumaturge's own recipes are written."""
    return v if v < 10 else int(5 * round(v / 5))

# ------------------------------------------------------------------ items
HOST = {
    'elemental_pickaxe': {'item': f'{T}:elemental_pickaxe'}, 'elemental_shovel': {'item': f'{T}:elemental_shovel'},
    'enchanted_fabric': {'item': f'{T}:fabric'}, 'greatwood_log': {'tag': f'{T}:greatwood_logs'},
    'silverwood_log': {'tag': f'{T}:silverwood_logs'}, 'mixed_crystal_cluster': {'tag': f'{T}:placeable_crystals'},
    'mundane_belt': {'item': f'{T}:girdle_mundane'}, 'mundane_ring': {'item': f'{T}:ring_mundane'},
    'primordial_pearl': {'item': f'{T}:primordial_pearl'}, 'salis_mundus': {'item': f'{T}:salis_mundus'},
    'scribing_tools': {'item': f'{T}:scribing_tools'}, 'tainted_goo': {'item': f'{T}:tainted_goo'},
    'thaumium_axe': {'item': f'{T}:thaumium_axe'}, 'thaumium_pickaxe': {'item': f'{T}:thaumium_pickaxe'},
    'thaumium_shovel': {'item': f'{T}:thaumium_shovel'}, 'thaumium_sword': {'item': f'{T}:thaumium_sword'},
    'thaumium_block': {'item': f'{T}:metal_thaumium'}, 'vis_amulet': {'item': f'{T}:amulet_vis'},
    'void_seed': {'item': f'{T}:void_seed'}, 'warded_jar': {'item': f'{T}:jar_normal'}, 'zombie_brain': {'item': f'{T}:brain'},
    # TC4's balanced shard is a plain primal shard; any essentia crystal stands in for it.
    'balanced_shard': {'item': f'{T}:essentia_crystal'},
    'entropy_shard': {'type': 'neoforge:components', 'items': f'{T}:essentia_crystal',
                      'components': {f'{T}:crystal_aspect': {'aspect': f'{T}:perditio'}}},
}

# With Thaumic Horizons loaded, its Balanced Shard (item tag c:balanced_shards) replaces the any-crystal stand-in.
# Recipes that use it are written twice: under the original id with a mod_loaded condition, and as <id>_no_horizons
# with the opposite condition (see the recipe loop). SHARD_MODE is 'horizons' or 'fallback' while one is written.
SHARD_TAG = {'tag': 'c:balanced_shards'}
HORIZONS = 'thaumichorizons'
SHARD_MODE = 'fallback'

def uses_shard(node):
    return 'host:item/balanced_shard' in json.dumps(node)

def ingredient(i):
    ns, path = i['id'].split(':', 1)
    if ns == 'host':
        if path.split('/', 1)[1] == 'balanced_shard' and SHARD_MODE == 'horizons':
            return dict(SHARD_TAG)
        return dict(HOST[path.split('/', 1)[1]])
    return {'tag': i['id']} if i['kind'] == 'TAG' else {'item': i['id']}

BLINK_SPELL = {'style': 'instant', 'root': {'part': f'{T}:origin', 'children': [{'part': f'{NS}:blink_focus'}]}}

def result(o):
    r = {'count': o['count'], 'id': o['item']}
    if o['item'] == f'{NS}:blink_focus':
        r['components'] = {f'{T}:spell': BLINK_SPELL}
    return r

# ------------------------------------------------------------------ research keys
def rkey(cid):
    return cid.split('/', 1)[1]

PARENTS = {  # TC4 research -> Thaumaturge research
    'thaumium': f'{T}:metallurgy', 'infusion': f'{T}:infusion', 'infusionenchantment': f'{T}:infusion_enchantment',
    'elementalpick': f'{T}:elemental_tools', 'elementalshovel': f'{T}:elemental_tools', 'voidmetal': f'{T}:base_eldritch',
    'etherealbloom': f'{T}:ethereal_bloom', 'distilessentia': f'{T}:essentia_smelter', 'rod_silverwood': f'{T}:rod_silverwood',
    'visamulet': f'{T}:vis_amulet', 'transgold': f'{T}:metal_purification', 'research': f'{T}:research',
    'primpearl': f'{T}:primordial_pearl',
}
OURS = {rkey(r['id']) for r in CAT['research']}

def parent(cid):
    k = rkey(cid)
    return f'{NS}:{k}' if k in OURS else PARENTS[k]

# ------------------------------------------------------------------ aspects
BLEND = {'ADDITIVE': 1, 'NORMAL': 771}
for a in CAT['aspects']:
    comps = [aspect(c) for c in a['components']]
    obj = {'tag': None, 'color': a['color'], 'components': comps, 'blend': BLEND.get(a['blendMode'], 771), 'texture': a['texture']}
    if a['id'] == f'{NS}:infernus':
        # Fallback for Thaumic Additions CE's infernum. It must not sit at TA CE's own path in our jar: datapacks
        # override by path, so a conditioned copy there would shadow TA CE's file and leave infernum undefined.
        # It lives in a built-in pack that TtFallbackPacks registers only when thaumadditions is absent.
        # (Briefly in Interstice in 0.3.0; back here since 0.3.1, USER card 2026-12-03 "Back in Forbidden Magic".)
        obj['tag'] = 'infernum'
        w(f'{FALLBACK}/pack.mcmeta',
          {'pack': {'pack_format': 48, 'description': 'Forbidden Magic: infernum aspect without Thaumic Additions'}})
        w(f'{FALLBACK}/data/thaumadditions/thaumaturge/aspect/infernum.json', obj)
    else:
        obj['tag'] = a['id'].split(':')[1]
        w(f'data/{NS}/thaumaturge/aspect/{obj["tag"]}.json', obj)

# Corpus (TC4's FLESH: death + beast) is Forbidden Magic's own aspect, not a catalog one; the icon is original art
# (tools/gen_corpus_icon.py). TC4 flesh uses (sub collar, luxuria, bacon) map to it through CONCEPTS above.
CORPUS = f'{NS}:corpus'
w(f'data/{NS}/thaumaturge/aspect/corpus.json', {
    'tag': 'corpus', 'color': 15615885, 'components': [f'{T}:mortuus', f'{T}:bestia'], 'blend': 771,
    'texture': f'{NS}:textures/aspects/corpus.png'})

# ------------------------------------------------------------------ recipes
recipe_ids = {}   # catalog recipe id -> thaumaturge recipe id
recipe_alts = {}  # recipe id -> its no-Horizons variant id (research pages list both; the unloaded one shows nothing)
def gate(r):
    return {'entry': f'{NS}:{rkey(r["research"])}'}

DISPLAY = {  # display catalysts for the enchantment infusions
    'wrath': 'minecraft:diamond_sword', 'greedy': 'minecraft:golden_sword', 'consuming': 'minecraft:iron_pickaxe',
    'educational': 'minecraft:iron_sword', 'corrupting': 'minecraft:iron_pickaxe',
    # Fiery Core and Impact only go on the Chameleon (morphic) tools, as in the original; the book shows that tool.
    'cluster': f'{NS}:morph_pickaxe', 'impact': f'{NS}:morph_shovel', 'voidtouched': f'{NS}:morph_pickaxe',
}
_w = w
def variants(r):
    if not uses_shard(r):
        return [(None, None)]
    loaded = {'type': 'neoforge:mod_loaded', 'modid': HORIZONS}
    return [('horizons', [loaded]), ('fallback', [{'type': 'neoforge:not', 'value': loaded}])]

def writer(mode, cond):
    suffix = '_no_horizons' if mode == 'fallback' else ''
    def wv(path, obj):
        if cond:
            obj = {'neoforge:conditions': cond} | obj
        _w(path[:-5] + suffix + '.json' if suffix else path, obj)
    return wv

for r, (mode, cond) in [(r, v) for r in CAT['recipes'] for v in variants(r)]:
    SHARD_MODE = mode or 'fallback'
    w = writer(mode, cond)
    name = r['id'].split('/', 1)[1]
    kind = r['$type']
    if kind == 'Infusion':
        rid = f'infusion/{name}'
        asp = [{'aspect': x['aspect'], 'amount': nice(x['amount'])} for x in amounts(r['aspects'], 2)]
        w(f'data/{NS}/recipe/{rid}.json', {
            'type': f'{T}:infusion', 'aspects': asp, 'catalyst': ingredient(r['central']),
            'components': [ingredient(c) for c in r['components']], 'instability': max(1, min(10, r['instability'])),
            'research': gate(r), 'result': result(r['result'])})
    elif kind == 'InfusionEnchantment':
        rid = f'infusion_enchantment/{name}'
        ench = r['enchantment'].split(':')[1]
        asp = [{'aspect': x['aspect'], 'amount': nice(x['amount'])} for x in amounts(r['aspects'], 4)]
        w(f'data/{NS}/recipe/{rid}.json', {
            'type': f'{NS}:infusion_enchantment', 'enchantment': r['enchantment'], 'aspects': asp,
            'components': [ingredient(c) for c in r['components']], 'display_catalyst': {'item': DISPLAY[ench]},
            'instability': max(1, min(10, r['instability'])), 'research': gate(r)})
    elif kind == 'Crucible':
        rid = f'crucible/{name}'
        w(f'data/{NS}/recipe/{rid}.json', {
            'type': f'{T}:crucible', 'aspects': amounts(r['aspects'], 3), 'catalyst': ingredient(r['catalyst']),
            'research': gate(r), 'result': result(r['result'])})
    elif kind in ('ArcaneShaped', 'ArcaneShapeless'):
        rid = f'arcane_workbench/{name}'
        costs = amounts(r['aspects'])
        base = {'vis': max(5, sum(c['amount'] for c in costs)),
                'crystals': [{'aspect': c['aspect'], 'amount': math.ceil(c['amount'] / 10)} for c in costs],
                'research': gate(r), 'result': result(r['result'])}
        if kind == 'ArcaneShapeless':
            obj = {'type': f'{T}:arcane_workbench_shapeless', 'ingredients': [ingredient(i) for i in r['ingredients']]} | base
        else:
            keys, pattern, letters = {}, [], iter('ABCDEFGHIJKLMNOPQRSTUVWXYZ')
            for y in range(r['height']):
                row = ''
                for x in range(r['width']):
                    ing = r['pattern'][y * r['width'] + x]
                    if ing is None:
                        row += ' '
                        continue
                    js = json.dumps(ingredient(ing), sort_keys=True)
                    if js not in keys:
                        keys[js] = next(letters)
                    row += keys[js]
                pattern.append(row)
            obj = {'type': f'{T}:arcane_workbench_shaped', 'pattern': pattern,
                   'key': {v: json.loads(k) for k, v in keys.items()}} | base
        w(f'data/{NS}/recipe/{rid}.json', obj)
    elif kind == 'CraftingReference':
        rid = r['recipe'].split(':')[1]   # an ordinary crafting recipe already in data/forbiddenmagic/recipe
    else:
        raise SystemExit(f'unknown recipe kind {kind}')
    if mode == 'fallback':
        recipe_alts[f'{NS}:{rid}'] = f'{NS}:{rid}_no_horizons'
    else:
        recipe_ids[r['id']] = f'{NS}:{rid}'
w = _w

# ------------------------------------------------------------------ research
en = json.load(open(f'{ROOT}/assets/{NS}/lang/en_us.json', encoding='utf-8'))
ru = json.load(open(f'{ROOT}/assets/{NS}/lang/ru_ru.json', encoding='utf-8'))

def parse_lang(path):
    """A 1.7.10 .lang file (UTF-8, maybe with BOM and CRLF) as a dict."""
    d = OrderedDict()
    for line in open(path, encoding='utf-8-sig'):
        line = line.rstrip('\r\n')
        if line.strip() and not line.startswith('#') and '=' in line:
            k, v = line.split('=', 1)
            d[k.strip()] = v
    return d

# Translations that come straight from the original mod's .lang files (WTFPL, copied to tools/original/).
# Port key -> original key for research and aspect text; every other port key is matched by its English value
# (original en_US text), which is how item, block and enchantment names are found. Port keys the original never
# had stay untranslated and fall back to English in game.
ORIG_LANGS = {'fr_fr': 'fr_FR', 'ja_jp': 'ja_JP', 'ko_kr': 'ko_KR', 'zh_cn': 'zh_CN'}
orig_en = parse_lang('tools/original/en_US.lang')
orig_by_val = {}
for _k, _v in orig_en.items():
    orig_by_val.setdefault(_v, []).append(_k)

def orig_key(key):
    for a, b in (('tc.research_name.', 'forbidden.research_name.'), ('tc.research_text.', 'forbidden.research_text.'),
                 (f'{NS}.research_page.', 'forbidden.research_page.')):
        if key.startswith(a):
            return b + key[len(a):]
    return key

src_by_code = {'en_us': en, 'ru_ru': ru}
lang = {'en_us': OrderedDict(), 'ru_ru': OrderedDict()}
direct = {}   # code -> port keys translated by English-value matching (items, blocks, ...)
for code, name in ORIG_LANGS.items():
    o = parse_lang(f'tools/original/{name}.lang')
    s, d = {}, OrderedDict()
    for k, v in en.items():
        ok = orig_key(k)
        if ok != k or k.startswith('tc.'):
            if ok in o:
                s[k] = o[ok]
            continue
        if k.startswith(('research.', f'{NS}.research_')):
            continue
        for cand in orig_by_val.get(v, ()):
            if cand in o and o[cand].strip():
                d[k] = o[cand]
                break
    src_by_code[code] = s
    direct[code] = d
    lang[code] = OrderedDict(d)

def tr(code, key):
    return src_by_code[code].get(key, en.get(key, key))

CATEGORY = f'{NS}:forbidden'
w(f'data/{NS}/thaumaturge/research_category/forbidden.json', {
    'background': CAT['category']['background'], 'overlay_background': f'{T}:textures/gui/gui_research_back_over.png',
    'icon': CAT['category']['icon'], 'index': 30, 'required_research': f'{T}:unlock_infusion',
    'formula': [{'aspect': INFERNUM, 'amount': 20}, {'aspect': f'{NS}:ira', 'amount': 10},
                {'aspect': f'{T}:praecantatio', 'amount': 10}, {'aspect': f'{NS}:invidia', 'amount': 5},
                {'aspect': f'{NS}:superbia', 'amount': 5}, {'aspect': f'{NS}:gula', 'amount': 5},
                {'aspect': f'{NS}:desidia', 'amount': 5}, {'aspect': f'{NS}:luxuria', 'amount': 5}]})
for code in lang:
    lang[code][f'research_category.{NS}.forbidden'] = tr(code, 'tc.research_category.FORBIDDEN')

META = {'ROUND_ICON': 'round', 'AUTO_UNLOCK': 'autounlock', 'HIDDEN': 'hidden'}
for r in CAT['research']:
    key = rkey(r['id'])
    pages = [p for st in r['stages'] for p in st['pages']]
    texts = [p['reference'] for p in pages if p['pageKind'] == 'TEXT']
    recipes = [recipe_ids[p['reference']] for p in pages if p['pageKind'] != 'TEXT']
    # Recipes gated on this entry that its pages leave out (Reforged's catalog drops the Infernal Wand Core's
    # infusion page; the 1.7.10 original showed it), so every gated recipe is visible in the book.
    recipes += [recipe_ids[x['id']] for x in CAT['recipes']
                if x.get('research') == r['id'] and recipe_ids[x['id']] not in recipes]
    shown = []
    for rid in recipes:
        shown.append(rid)
        if rid in recipe_alts:
            shown.append(recipe_alts[rid])
    recipes = shown
    lkey = texts[0].split('.')[2] if texts else key.upper()
    name = f'research.{NS}.{key}.title'
    for code in lang:
        lang[code][name] = tr(code, f'tc.research_name.{lkey}')
    stub = 'STUB' in r['flags'] or 'AUTO_UNLOCK' in r['flags']
    warp = sum(st['warp'] for st in r['stages'])
    complexity = max(1, min(3, r['complexity']))
    if stub:
        chunks = [texts]
    else:
        chunks = [texts[:1], texts[1:] or texts[:1]]
    stages = []
    for i, chunk in enumerate(chunks):
        tkey = f'research.{NS}.{key}.stage_{i}'
        for code in lang:
            lang[code][tkey] = '<BR><BR>'.join(tr(code, t) for t in chunk)
        stages.append({'text': tkey})
    if not stub:
        stages[0]['required_knowledge'] = [{'type': 'theory', 'category': CATEGORY, 'amount': 1 if complexity < 3 else 2}]
    if recipes:
        stages[-1]['recipes'] = recipes
    if warp:
        stages[-1]['warp'] = warp
    parents = [parent(p) for p in r['parents']] + ['~' + parent(p) for p in r['hiddenParents']]
    parents = list(OrderedDict.fromkeys(parents))
    icon = r['icon']['value']
    obj = {'category': CATEGORY, 'name': name, 'parents': parents, 'column': r['column'], 'row': r['row'],
           'icons': [icon], 'stages': stages}
    if r['siblings']:
        obj['siblings'] = [f'{NS}:{rkey(s)}' for s in r['siblings']]
    meta = [META[f] for f in r['flags'] if f in META]
    if meta:
        obj['meta'] = meta
    if r['noteCost']:
        obj['note_aspects'] = [{'aspect': x['aspect'], 'amount': min(6, max(2, math.ceil(x['amount'] / 2)))} for x in amounts(r['noteCost'])]
    obj['complexity'] = complexity
    w(f'data/{NS}/thaumaturge/research_entry/{key}.json', obj)

# English research text brought up to the port's mechanics (text step, 2026-12-01). Only en_us: the other languages keep
# the original translations. Each fix names the sentence it replaces or the stage it extends; carried-over sentences
# are otherwise never touched.
WRATH_OLD = ("Unlike the original monster spawners, the Wrath Cage responds to redstone controls instead of the presence "
             "of human beings and can run much faster than the ancient devices.")
WRATH_NEW = ("Like the original monster spawners, the Wrath Cage stirs only when a human being stands within sixteen "
             "blocks of it, but it also answers to redstone controls and can run much faster than the ancient devices.")
# 16-block player gate kept (user, 2026-11-28; docs/PORT_STATUS.md "Kept deviation"); a redstone signal still stops it.
assert WRATH_OLD in lang['en_us'][f'research.{NS}.wrathcage.stage_0'], 'Wrath Cage sentence changed upstream'
# Emerald ore in an Infernal Furnace (E1, 0.2.9: #c:ores/emerald -> emerald fragment, chance 0.25). Stage 1 repeated
# stage 0 before; it now carries the furnace sentence after the original page.
EMERALD_ADD = ("<BR><BR>You have also noticed that emerald ore smelted in an Infernal Furnace now and then leaves an "
               "emerald fragment behind, about one time in four, and more often with bellows at its side.")
# A language whose line still equals the English one is untranslated (the writer drops it so the game falls back to
# English); change it the same way, or it would keep the old English line.
_k_wrath, _k_em = f'research.{NS}.wrathcage.stage_0', f'research.{NS}.transemerald.stage_1'
_en_wrath, _en_em = lang['en_us'][_k_wrath], lang['en_us'][_k_em]
for code in lang:
    if lang[code].get(_k_wrath) == _en_wrath:
        lang[code][_k_wrath] = _en_wrath.replace(WRATH_OLD, WRATH_NEW)
    if lang[code].get(_k_em) == _en_em:
        lang[code][_k_em] = _en_em + EMERALD_ADD

# ------------------------------------------------------------------ aspect lang
for a in CAT['aspects']:
    tag = a['id'].split(':')[1]
    ns, t = ('thaumadditions', 'infernum') if tag == 'infernus' else (NS, tag)
    for code in lang:
        desc = tr(code, f'tc.aspect.{tag}')
        lang[code][f'aspect.{ns}.{t}'] = t.capitalize()
        lang[code][f'aspect.{ns}.{t}.desc'] = desc.split(',')[0].strip()
        lang[code][f'aspect.{ns}.{t}.help'] = desc

CORPUS_LANG = {  # (name, desc, help); the original had no text for it (TC4 supplied it)
    'en_us': ('Corpus', 'Flesh', 'Flesh, Body'), 'ru_ru': ('Corpus', 'Плоть', 'Плоть, Тело'),
    'fr_fr': ('Corpus', 'Chair', 'Chair, Corps'), 'ja_jp': ('Corpus', '肉体', '肉体、身体'),
    'ko_kr': ('Corpus', '육체', '육체, 몸'), 'zh_cn': ('Corpus', '肉体', '肉体,身躯'),
}
for code, (n, d, h) in CORPUS_LANG.items():
    lang[code][f'aspect.{NS}.corpus'] = n
    lang[code][f'aspect.{NS}.corpus.desc'] = d
    lang[code][f'aspect.{NS}.corpus.help'] = h

# ------------------------------------------------------------------ the Blink Focus spell part and focus tier
w(f'data/{NS}/thaumaturge/spell_part/blink_focus.json', {
    'aspect': f'{T}:perditio', 'behavior': {'type': f'{NS}:blink_focus'}, 'color': CAT['blinkPresentation']['color'],
    'complexity': 6, 'icon': f'{NS}:textures/foci/blink_focus.png', 'research': {'entry': f'{NS}:focusblink'},
    'vis': 3.0, 'max_per_spell': 1,
    'settings': [
        {'key': 'upgrade', 'min': 0, 'max': 2, 'default': 0, 'name': f'spell.{NS}.setting.upgrade', 'complexity': 4.0, 'vis': 1.0,
         'labels': [f'spell.{NS}.value.blink_focus.upgrade.{v}' for v in ('none', 'hellfire', 'pandemonium')]},
        {'key': 'potency', 'min': 0, 'max': 3, 'default': 0, 'name': f'spell.{NS}.setting.potency', 'complexity': 2.0, 'vis': 0.5},
        {'key': 'enlarge', 'min': 0, 'max': 3, 'default': 0, 'name': f'spell.{NS}.setting.enlarge', 'complexity': 2.0, 'vis': 0.5},
    ]})
for code, vals in (('en_us', ('Forbidden Blink', 'Upgrade', 'Potency', 'Enlarge', 'None', 'Hellfire', 'Pandemonium',
                             'Teleports you up to 128 blocks to the block you look at. Hellfire burns what waits there; Pandemonium drags the hostile creatures there to where you stood.')),
                   ('ru_ru', ('Запретный скачок', 'Улучшение', 'Сила', 'Охват', 'Нет', 'Адское пламя', 'Пандемониум',
                             'Переносит вас на блок, на который вы смотрите, до 128 блоков. Адское пламя сжигает тех, кто там ждёт; Пандемониум переносит враждебных существ туда, где вы стояли.'))):
    lang[code][f'spell.{NS}.blink_focus.name'] = vals[0]
    lang[code][f'spell.{NS}.blink_focus.desc'] = vals[7]
    lang[code][f'spell.{NS}.setting.upgrade'] = vals[1]
    lang[code][f'spell.{NS}.setting.potency'] = vals[2]
    lang[code][f'spell.{NS}.setting.enlarge'] = vals[3]
    for v, label in zip(('none', 'hellfire', 'pandemonium'), vals[4:]):
        lang[code][f'spell.{NS}.value.blink_focus.upgrade.{v}'] = label
w(f'data/{T}/data_maps/item/spell_focus.json', {'values': {f'{NS}:blink_focus': {'complexity': 20, 'depth': 6, 'repeats': 1}}})

# ------------------------------------------------------------------ object and entity aspects
# (target, [(semantic aspect, TC4 amount)], merge-with-Thaumaturge?) -- from the TC4 adapter's aspect table.
I, G, S, V, D, L, IR = (f'{NS}:infernus', f'{NS}:gula', f'{NS}:superbia', f'{NS}:invidia', f'{NS}:desidia',
                        f'{NS}:luxuria', f'{NS}:ira')
def c(x): return f'{NS}:concept/{x}'
ITEMS = [
    ('minecraft:netherrack', [(I, 1)]), ('minecraft:nether_star', [(I, 8), (S, 8)]), ('minecraft:nether_wart', [(I, 1)]),
    ('minecraft:nether_brick', [(I, 1)]), ('minecraft:nether_bricks', [(I, 2)]), ('minecraft:ghast_tear', [(IR, 4)]),
    ('minecraft:wither_skeleton_skull', [(I, 4)]), ('minecraft:creeper_head', [(IR, 2)]), ('minecraft:tnt', [(IR, 2)]),
    ('minecraft:golden_helmet', [(S, 2)]), ('minecraft:golden_chestplate', [(S, 1)]), ('minecraft:golden_leggings', [(S, 1)]),
    ('minecraft:golden_boots', [(S, 1)]), ('minecraft:golden_sword', [(S, 2)]),
    ('#minecraft:beds', [(c('craft'), 3), (c('cloth'), 6), (D, 4)]),
    ('minecraft:ender_eye', [(c('senses'), 4), (c('eldritch'), 4), (c('magic'), 3), (V, 4)]),
    ('minecraft:cake', [(G, 7)]), ('minecraft:cookie', [(G, 1)]), ('minecraft:fire_charge', [(IR, 1)]),
    ('minecraft:comparator', [(c('mechanism'), 2), (c('order'), 2), (V, 2)]), ('minecraft:saddle', [(L, 2)]),
    ('minecraft:lead', [(c('beast'), 2), (c('cloth'), 2), (c('slime'), 1), (L, 2)]),
    ('#c:ores/quartz', [(c('crystal'), 3), (I, 2)]),
    ('#forbiddenmagic:item_bacon', [(c('flesh'), 6), (c('life'), 6), (c('energy'), 6), (c('beast'), 4), (G, 6)]),
    (f'{NS}:emerald_fragment', [(c('crystal'), 1)]), (f'{NS}:black_dye', [(c('darkness'), 1)]),
    (f'{NS}:umbral_rose', [(c('plant'), 1), (c('life'), 1), (c('senses'), 1), (c('darkness'), 1)]),
    (f'{NS}:umbral_rose_bush', [(c('plant'), 1), (c('life'), 1), (c('senses'), 1), (c('darkness'), 1)]),
    (f'{NS}:riding_crop', [(c('tree'), 2), (c('cloth'), 2), (c('beast'), 1), (L, 1), (c('weapon'), 1)]),
    (f'{NS}:taint_fruit', [(c('taint'), 2), (c('poison'), 1)]), (f'{NS}:taint_coal', [(c('taint'), 2), (c('entropy'), 2)]),
    (f'{NS}:taint_leaves', [(c('taint'), 1), (c('plant'), 1)]), (f'{NS}:taint_log', [(c('taint'), 1), (c('tree'), 3)]),
    (f'{NS}:taint_planks', [(c('tree'), 1)]), (f'{NS}:taint_stone_brick', [(c('earth'), 1)]),
    (f'{NS}:gluttony_shard', [(I, 1), (G, 2), (c('crystal'), 1)]),
    (f'{NS}:wrath_shard', [(I, 1), (IR, 2), (c('crystal'), 1)]), (f'{NS}:envy_shard', [(I, 1), (V, 2), (c('crystal'), 1)]),
    (f'{NS}:taint_shard', [(c('taint'), 3), (c('crystal'), 1)]), (f'{NS}:pride_shard', [(I, 1), (S, 2), (c('crystal'), 1)]),
    (f'{NS}:lust_shard', [(I, 1), (L, 2), (c('crystal'), 1)]), (f'{NS}:sloth_shard', [(I, 1), (D, 2), (c('crystal'), 1)]),
    (f'{NS}:greed_shard', [(I, 1), (c('greed'), 2), (c('crystal'), 1)]),
]
ENTITIES = [
    ('thaumaturge:brainy_zombie', [(IR, 3)]), ('thaumaturge:giant_brainy_zombie', [(IR, 4)]),
    ('thaumaturge:firebat', [(IR, 1), (I, 2)]), ('minecraft:wither_skeleton', [(I, 3)]), ('minecraft:creeper', [(IR, 2)]),
    ('minecraft:wither', [(I, 7), (IR, 7)]), ('minecraft:ocelot', [(D, 3)]), ('minecraft:enderman', [(S, 4), (V, 4)]),
    ('minecraft:ghast', [(I, 3), (IR, 3)]), ('minecraft:zombified_piglin', [(IR, 6)]), ('minecraft:ender_dragon', [(S, 10)]),
    ('thaumaturge:taintacle', [(L, 3)]), ('minecraft:pig', [(G, 3)]), ('minecraft:magma_cube', [(I, 1)]),
    # Original DarkAspects.java:180 gave witchery.demon NETHER 8 (infernus; x2.5 = 20). Conditional: see OPTIONAL_ENTITIES.
    ('witchery:demon', [(I, 8)]),
]
# Entities of optional mods: the entry is wrapped with a mod_loaded condition (a bare unregistered key only logs an error).
OPTIONAL_ENTITIES = {'witchery:demon': 'witchery'}

def lower(table, existing):
    out = OrderedDict()
    for target, adds in table:
        base = existing.get(target)
        merged = OrderedDict((e['aspect'], e['amount']) for e in base) if base else OrderedDict()
        for sem, n in adds:
            # With a Thaumaturge entry present, add only Forbidden's own aspects; otherwise the full TC4 list.
            if base and not (sem.startswith(f'{NS}:') and not sem.startswith(f'{NS}:concept/')):
                continue
            k = aspect(sem)
            merged[k] = merged.get(k, 0) + max(1, round(n * 2.5))
        out[target] = [{'aspect': k, 'amount': v} for k, v in merged.items()]
    return out

tt_items = json.load(open(f'{TT_JAR_DATA}/data_maps/item/base_aspects.json'))['values']
tt_entities = json.load(open(f'{TT_JAR_DATA}/data_maps/entity_type/entity_aspects.json'))['values']
item_values = lower(ITEMS, tt_items)

# Vanilla items TC4 itself gave FLESH (ConfigAspects.java 329-381, 619), at TC4's amount (CORPUS_SCALE 2.5, rounded half up).
# (item, TC4 amount, replace) -- replace: TC4's item had no LIFE/HEAL, so the host's victus stood in for the flesh.
# A data map entry replaces the whole entry, so the host's list is rewritten in full with corpus added.
CORPUS_SCALE = 2.5
CORPUS_ITEMS = [
    ('minecraft:rotten_flesh', 2, True), ('minecraft:bone', 1, True), ('minecraft:zombie_head', 4, False),
    ('thaumaturge:brain', 2, True),
    ('minecraft:cod', 3, False), ('minecraft:salmon', 3, False), ('minecraft:tropical_fish', 3, False),
    ('minecraft:pufferfish', 3, False),
    ('minecraft:cooked_cod', 4, True), ('minecraft:cooked_salmon', 4, True),
    ('minecraft:chicken', 3, False), ('minecraft:cooked_chicken', 4, True),
    ('minecraft:porkchop', 3, False), ('minecraft:cooked_porkchop', 3, True),
    ('minecraft:beef', 4, False), ('minecraft:cooked_beef', 4, True),
]
for target, n, replace in CORPUS_ITEMS:
    base = tt_items.get(target) or (tt_items.get('#c:bones') if target == 'minecraft:bone' else None)
    merged = OrderedDict((e['aspect'], e['amount']) for e in (base or []))
    for e in item_values.get(target, []):
        merged[e['aspect']] = e['amount']
    if replace:
        merged.pop(f'{T}:victus', None)
    merged[CORPUS] = merged.get(CORPUS, 0) + int(n * CORPUS_SCALE + 0.5)
    item_values[target] = [{'aspect': k, 'amount': v} for k, v in merged.items()]
w(f'data/{T}/data_maps/item/base_aspects.json', {'values': item_values})
entity_values = lower(ENTITIES, tt_entities)
for target, modid in OPTIONAL_ENTITIES.items():
    entity_values[target] = {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': modid}],
                             'value': entity_values[target]}
w(f'data/{T}/data_maps/entity_type/entity_aspects.json', {'values': entity_values})

# ------------------------------------------------------------------ tags
def tag(path, values):
    w(path, {'replace': False, 'values': values})
tag('data/curios/tags/item/ring.json', [f'{NS}:ring_nutrition'])
tag('data/curios/tags/item/necklace.json', [f'{NS}:sub_collar'])
tag(f'data/{T}/tags/item/scribing_tools.json', [f'{NS}:crystalwell', f'{NS}:primewell']
    # Bloody and Bound Scribing Tools exist only with Neo Vitae (gen_neovitae_data.py)
    + [{'id': f'{NS}:{r}', 'required': False} for r in ('bloodwell', 'boundwell')])
tag(f'data/{T}/tags/item/wand_rods.json', [f'{NS}:tainted_rod', f'{NS}:infernal_rod', f'{NS}:profane_rod', f'{NS}:equivalent_rod']
    # Botania rods exist only with Botania (gen_botania_data.py), the blood rods only with Neo Vitae (gen_neovitae_data.py)
    + [{'id': f'{NS}:{r}', 'required': False} for r in ('livingwood_rod', 'dreamwood_rod', 'dreamwood_staff_rod', 'blood_rod', 'blood_staff_rod')])
tag(f'data/{T}/tags/item/wand_caps.json', [f'{NS}:alchemical_cap'])
# Unobtainable until their source mods (Ars Magica 2, Equivalent Exchange) exist for 1.21.1; registered for id
# stability. FmCreativeTab.HIDDEN keeps the same list out of the creative tab. The alchemical cap is not listed: with
# Neo Vitae it has a recipe (gen_neovitae_data.py), and FmCreativeTab hides it only when Neo Vitae is absent.
tag('data/c/tags/item/hidden_from_recipe_viewers.json',
    [{'id': f'{NS}:{i}', 'required': False} for i in ('vinteum_cap', 'witchwood_rod', 'witchwood_staff_rod', 'equivalent_rod')])
tag(f'data/{T}/tags/item/taint_tools.json', [f'{NS}:taint_shovel', f'{NS}:taint_pickaxe'])
# E1 (docs/design/fm-port-finish-decisions.md): emerald ore gives emerald fragments in the infernal furnace, TC4's
# no-bellows odds (O/ForbiddenRecipes.java:613).
w(f'data/{T}/data_maps/item/infernal_bonus.json', {'replace': False, 'values': {
    '#c:ores/emerald': [{'items': f'{NS}:emerald_fragment', 'count': 1, 'chance': 0.25}]}})
w(f'data/{T}/data_maps/item/warp.json', {'values': {f'{NS}:wrath_cage': {'amount': 5}, f'{NS}:taint_sapling': {'amount': 1}}})

# ------------------------------------------------------------------ lang
for code, entries in lang.items():
    p = f'{ROOT}/assets/{NS}/lang/{code}.json'
    if code in ORIG_LANGS:   # a value equal to the English one is an untranslated line: leave it to the fallback
        entries = OrderedDict((k, v) for k, v in entries.items() if v != lang['en_us'].get(k, en.get(k)))
    cur = json.load(open(p, encoding='utf-8')) if os.path.exists(p) else {}
    cur.update(entries)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(cur, f, indent=2, ensure_ascii=False)
        f.write('\n')

print(f'generated {len(written)} files, {len(lang["en_us"])} lang keys')
