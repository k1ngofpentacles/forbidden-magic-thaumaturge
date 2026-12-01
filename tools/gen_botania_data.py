"""Generates Forbidden Magic's Botania content for Thaumaturge: the livingwood and dreamwood rods, the dreamwood staff
and the manasteel, elementium and terrasteel caps (recipes, research, models, art, lang). Run from the repo root,
after gen_thaumaturge_data.py:

    python tools/gen_botania_data.py

Translated from ForbiddenBotany (Forbidden Magic 0.575, 1.7.10, WTFPL) for Botania Revived. Everything here is
optional: recipes and research carry a `botania` mod_loaded condition and the items are only registered with Botania
(FmItems, TtWands). Scaling as gen_thaumaturge_data.py: infusion essentia x2, arcane vis = sum of costs with crystals
cost / 10, note aspects ceil(n / 2) clamped 2..6. Mana pool steps become botania:mana_infusion recipes; research
pages only list Thaumaturge recipes, so the text tells you about the pool.

Also writes the wand naming keys (wand.thaumaturge.rod/cap.*) for every Forbidden Magic rod and cap, which Thaumaturge
uses to name assembled wands.
"""
import json, math, os, shutil, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_art import REDRAWN
ROOT = 'src/main/resources'
NS = 'forbiddenmagic'
T = 'thaumaturge'
B = 'botania'
ORIG = 'tools/original/en_US.lang'          # Forbidden Magic 0.575's lang file (WTFPL)
ART = '../../reference/src/Forbidden_Magic-1.7.10-0.575/assets/forbidden/textures'   # original art (WTFPL)
PRIMALS = ['aer', 'terra', 'ignis', 'aqua', 'ordo', 'perditio']
COND = [{'type': 'neoforge:mod_loaded', 'modid': B}]

old = {}
for line in open(ORIG, encoding='utf-8'):
    if '=' in line and not line.startswith('#'):
        k, v = line.rstrip('\n').split('=', 1)
        old[k.strip()] = v

def w(path, obj):
    p = os.path.join(ROOT, path); os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False); f.write('\n')
def it(i): return {'item': i}
def bot(i): return it(f'{B}:{i}')
def gate(key): return {'entry': f'{NS}:{key}'}
RUNES = [bot(f'rune_{r}') for r in ('water', 'fire', 'earth', 'air', 'spring', 'summer', 'autumn', 'winter')]

def infusion(name, research, aspects, catalyst, components, instability, result):
    w(f'data/{NS}/recipe/infusion/{name}.json', {
        'neoforge:conditions': COND, 'type': f'{T}:infusion',
        'aspects': [{'aspect': f'{T}:{a}', 'amount': n * 2} for a, n in aspects],
        'catalyst': catalyst, 'components': components, 'instability': instability,
        'research': gate(research), 'result': {'count': 1, 'id': f'{NS}:{result}'}})
    return f'{NS}:infusion/{name}'

def arcane(name, research, pattern, key, primal_cost):
    w(f'data/{NS}/recipe/arcane_workbench/{name}.json', {
        'neoforge:conditions': COND, 'type': f'{T}:arcane_workbench_shaped', 'pattern': pattern, 'key': key,
        'vis': primal_cost * 6, 'crystals': [{'aspect': f'{T}:{a}', 'amount': math.ceil(primal_cost / 10)} for a in PRIMALS],
        'research': gate(research), 'result': {'count': 1, 'id': f'{NS}:{name}'}})
    return f'{NS}:arcane_workbench/{name}'

def mana_pool(name, source, mana):
    w(f'data/{NS}/recipe/mana_infusion/{name}.json', {
        'neoforge:conditions': COND, 'type': f'{B}:mana_infusion', 'input': it(f'{NS}:{source}'), 'mana': mana,
        'output': {'count': 1, 'id': f'{NS}:{name}'}})

# ---------------------------------------------------------------- recipes (ForbiddenBotany)
# ROD_livingwood: livingwood log + mana diamond, mana rune and the eight elemental/seasonal runes; magic 16, tree 32,
# life 16, senses 8, plant 8 (tree and plant are both herba here); instability 3. Then 10000 mana in a pool.
ROD = [('praecantatio', 16), ('herba', 40), ('victus', 16), ('sensus', 8)]
COMPONENTS = [bot('mana_diamond'), bot('rune_mana')] + RUNES
r_living = infusion('livingwood_inert_rod', 'rod_livingwood', ROD, bot('livingwood_log'), COMPONENTS, 3, 'livingwood_inert_rod')
mana_pool('livingwood_rod', 'livingwood_inert_rod', 10000)
# CAP_manasteel: NNN / N N manasteel nuggets, 6 of each primal; then 1000 mana.
r_manasteel = arcane('manasteel_inert_cap', 'cap_manasteel', ['NNN', 'N N'], {'N': bot('manasteel_nugget')}, 6)
mana_pool('manasteel_cap', 'manasteel_inert_cap', 1000)
# ROD_dreamwood: as livingwood, from a dreamwood log; then 10000 mana. The staff core: two dreamwood rods and pixie
# dust on a diagonal, 26 of each primal.
r_dream = infusion('dreamwood_inert_rod', 'rod_dreamwood', ROD, bot('dreamwood_log'), COMPONENTS, 3, 'dreamwood_inert_rod')
mana_pool('dreamwood_rod', 'dreamwood_inert_rod', 10000)
r_staff = arcane('dreamwood_staff_rod', 'rod_dreamwood', ['  D', ' B ', 'B  '],
                 {'B': it(f'{NS}:dreamwood_rod'), 'D': bot('pixie_dust')}, 26)
# CAP_elementium: NNN / N N elementium nuggets (27 of each primal), then infused with life essence and the four
# elemental runes; earth, fire, water, air 18; instability 1.
r_elem_inert = arcane('elementium_inert_cap', 'cap_elementium', ['NNN', 'N N'], {'N': bot('elementium_nugget')}, 27)
r_elem = infusion('elementium_cap', 'cap_elementium', [('terra', 18), ('ignis', 18), ('aqua', 18), ('aer', 18)],
                  it(f'{NS}:elementium_inert_cap'), [bot('life_essence')] + RUNES[:4], 1, 'elementium_cap')
# CAP_terrasteel: an ordinary crafting recipe, NNN / N N terrasteel nuggets.
w(f'data/{NS}/recipe/terrasteel_cap.json', {
    'neoforge:conditions': COND, 'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['NNN', 'N N'],
    'key': {'N': bot('terrasteel_nugget')}, 'result': {'count': 1, 'id': f'{NS}:terrasteel_cap'}})

# ---------------------------------------------------------------- research (original positions and parents)
CAT = f'{NS}:forbidden'
L = {}
def note(pairs): return [{'aspect': f'{T}:{a}', 'amount': min(6, max(2, math.ceil(n / 2)))} for a, n in pairs]
def entry(key, orig, col, row, icon, parents, notes, recipes, extra=None, warp=0, complexity=2, stub=False, meta=None, cond=None):
    texts = [old[f'forbidden.research_page.{orig}.1']] + ([extra] if extra else [])
    L[f'research.{NS}.{key}.title'] = old[f'forbidden.research_name.{orig}']
    if stub:
        stages = [{'text': f'research.{NS}.{key}.stage_0'}]
        L[f'research.{NS}.{key}.stage_0'] = '<BR><BR>'.join(texts)
    else:
        stages = [{'text': f'research.{NS}.{key}.stage_0',
                   'required_knowledge': [{'type': 'theory', 'category': CAT, 'amount': 1 if complexity < 3 else 2}]},
                  {'text': f'research.{NS}.{key}.stage_1'}]
        L[f'research.{NS}.{key}.stage_0'] = f"<i>{old[f'forbidden.research_text.{orig}']}</i><BR><BR>" + texts[0]
        L[f'research.{NS}.{key}.stage_1'] = '<BR><BR>'.join(texts[1:]) or texts[0]
    if recipes:
        stages[-1]['recipes'] = recipes
    if warp:
        stages[-1]['warp'] = warp
    obj = {'neoforge:conditions': cond or COND, 'category': CAT, 'name': f'research.{NS}.{key}.title', 'parents': parents,
           'column': col, 'row': row, 'icons': [icon], 'stages': stages, 'complexity': complexity}
    if notes:
        obj['note_aspects'] = note(notes)
    if meta:
        obj['meta'] = meta
    w(f'data/{NS}/thaumaturge/research_entry/{key}.json', obj)

# SCHOOLS (ForbiddenResearch.java:157-164): stub at (-1, 1), parent of BOTANY and BLOODMAGIC. It lives here because the
# Botania generator runs first; the OR condition (Botania or Neo Vitae) is one list, so one file expresses it.
SCHOOLS_COND = [{'type': 'neoforge:or', 'values': [{'type': 'neoforge:mod_loaded', 'modid': B},
                                                   {'type': 'neoforge:mod_loaded', 'modid': 'neovitae'}]}]
entry('schools', 'SCHOOLS', -1, 1, 'minecraft:enchanting_table', [], [], [], stub=True, meta=['round', 'autounlock'],
      cond=SCHOOLS_COND)
entry('botany', 'BOTANY', -3, 3, f'{B}:lexicon', [f'{NS}:schools'], [], [], stub=True, meta=['round', 'autounlock'])
entry('rod_livingwood', 'ROD_livingwood', -1, 3, f'{NS}:livingwood_rod',
      [f'{NS}:botany', f'{T}:rod_silverwood', f'{T}:infusion'], [('herba', 14), ('praecantatio', 4)], [r_living],
      extra="The infusion leaves you a dormant rod, which wakes when you toss it into a mana pool holding 10,000 mana. "
            "The finished wand drinks from the mana you carry only while you keep it ready at hand. It pays eight mana for "
            "every hundredth of a vis, and takes one vis of each primal every two seconds.",
      warp=2)
entry('cap_manasteel', 'CAP_manasteel', 1, 2, f'{NS}:manasteel_cap', [f'{NS}:rod_livingwood'],
      [('auram', 6), ('praecantatio', 4), ('metallum', 4)], [r_manasteel],
      extra="The inert caps wake in a mana pool for 1,000 mana. On a mana-drinking wand they lower the price to six mana.")
entry('rod_dreamwood', 'ROD_dreamwood_staff', 1, 3, f'{NS}:dreamwood_staff_rod',
      [f'{NS}:rod_livingwood', f'{T}:rod_silverwood'], [('herba', 16), ('praecantatio', 8), ('alienis', 6)], [r_dream, r_staff],
      extra="You infuse the dreamwood rod as you did the livingwood one and wake it in a mana pool with 10,000 mana. "
            "Two of them, bound with pixie dust, make a staff core of 250 vis.")
entry('cap_elementium', 'CAP_elementium', 3, 3, f'{NS}:elementium_cap', [f'{NS}:rod_dreamwood'],
      [('ignis', 8), ('praecantatio', 12), ('aqua', 8), ('aer', 8), ('terra', 8)], [r_elem_inert, r_elem], complexity=3,
      extra="You have found that elementium, like manasteel, lowers the price of a mana-drinking wand to six mana for "
            "every hundredth of a vis.")
entry('cap_terrasteel', 'CAP_terrasteel', 3, 2, f'{NS}:terrasteel_cap', [f'{NS}:cap_manasteel'],
      [('potentia', 1), ('metallum', 1)], [], complexity=1,
      extra="You need no infusion for this one: terrasteel nuggets, laid in the shape of a cap at an ordinary crafting "
            "table, are enough.")

# ---------------------------------------------------------------- the flowers (ForbiddenBotany.java:244-303)
# Euclidaisy, Whisperweed, Tainthistle; code in integration/botania/BotaniaFlowers. The Bloodthorn is not ported: its
# original recipe is a Blood Magic altar recipe (LP network) and the Blood Magic family is undecided.
FLOWERS = ('euclidaisy', 'whisperweed', 'tainthistle')
FLOWER_KIND = {'euclidaisy': 'functional', 'whisperweed': 'functional', 'tainthistle': 'generating'}

# EUCLIDAISY: infusion (instability 8; aura 8, eldritch 10, magic 8) around a pink mystical flower with Salis Mundus,
# a mana pearl, redstone root, two pink petals and the sloth and greed runes.
r_euclid = infusion('euclidaisy', 'euclidaisy', [('auram', 8), ('alienis', 10), ('praecantatio', 8)],
                    bot('pink_mystical_flower'),
                    [it(f'{T}:salis_mundus'), bot('mana_pearl'), bot('redstone_root'), bot('pink_petal'), bot('pink_petal'),
                     bot('rune_sloth'), bot('rune_greed')], 8, 'euclidaisy')
# TAINTHISTLE: infusion (instability 4; taint 8, hunger 4, air 4, water 4) around a taint tendril with three purple
# petals and the gluttony and mana runes.
r_thistle = infusion('tainthistle', 'tainthistle', [('vitium', 8), ('desiderium', 4), ('aer', 4), ('aqua', 4)],
                     it(f'{T}:taint_tendril'),
                     [bot('purple_petal')] * 3 + [bot('rune_gluttony'), bot('rune_mana')], 4, 'tainthistle')
# WHISPERWEED: shapeless arcane crafting, 10 of each primal. The knowledge fragment is Thaumaturge's Illuminating Curiosity.
w(f'data/{NS}/recipe/arcane_workbench/whisperweed.json', {
    'neoforge:conditions': COND, 'type': f'{T}:arcane_workbench_shapeless',
    'ingredients': [it('minecraft:short_grass'), bot('mana_diamond'), bot('redstone_root'), it(f'{T}:curio_knowledge'),
                    bot('gray_petal'), bot('purple_petal'), bot('rune_envy'), it(f'{T}:amber')],
    'vis': 60, 'crystals': [{'aspect': f'{T}:{a}', 'amount': 1} for a in PRIMALS],
    'research': gate('whisperweed'), 'result': {'count': 1, 'id': f'{NS}:whisperweed'}})
r_whisper = f'{NS}:arcane_workbench/whisperweed'
# A floating flower is made the way every Botania flower is: any floating flower plus the flower.
for f in FLOWERS:
    w(f'data/{NS}/recipe/floating_{f}.json', {
        'neoforge:conditions': COND, 'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': f'{B}:floating_flower',
        'ingredients': [{'tag': f'{B}:floating_flowers'}, it(f'{NS}:{f}')], 'result': {'count': 1, 'id': f'{NS}:floating_{f}'}})

# ---------------------------------------------------------------- the flowers: blocks, models, loot, tags
for f in FLOWERS:
    for prefix in ('', 'floating_', 'potted_'):
        w(f'assets/{NS}/blockstates/{prefix}{f}.json', {'variants': {'': {'model': f'{NS}:block/{prefix}{f}'}}})
        w(f'data/{NS}/loot_table/blocks/{prefix}{f}.json', {
            'type': 'minecraft:block', 'random_sequence': f'{NS}:blocks/{prefix}{f}',
            'pools': [{'rolls': 1.0, 'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
                       'entries': [{'type': 'minecraft:item', 'name': f'{NS}:{prefix}{f}'}]}
                      ] if prefix != 'potted_' else [
                {'rolls': 1.0, 'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
                 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:flower_pot'}]},
                {'rolls': 1.0, 'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
                 'entries': [{'type': 'minecraft:item', 'name': f'{NS}:{f}'}]}]})
    w(f'assets/{NS}/models/block/{f}.json', {'parent': f'{B}:block/shapes/cross', 'textures': {'cross': f'{NS}:block/{f}'}})
    floating_model = {'parent': 'minecraft:block/block', 'flower': {'parent': f'{NS}:block/{f}'}, 'loader': f'{B}:floating_flower'}
    w(f'assets/{NS}/models/block/floating_{f}.json', floating_model)
    w(f'assets/{NS}/models/block/potted_{f}.json', {'parent': 'minecraft:block/flower_pot_cross', 'textures': {'plant': f'{NS}:block/{f}'}})
    w(f'assets/{NS}/models/item/{f}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:block/{f}'}})
    w(f'assets/{NS}/models/item/floating_{f}.json', floating_model)
    if os.path.isdir(ART):
        os.makedirs(f'{ROOT}/assets/{NS}/textures/block', exist_ok=True)
        shutil.copyfile(f'{ART}/blocks/{f}.png', f'{ROOT}/assets/{NS}/textures/block/{f}.png')

def opt(ids): return {'replace': False, 'values': [{'id': i, 'required': False} for i in ids]}
for kind in ('functional', 'generating'):
    fl = [f for f in FLOWERS if FLOWER_KIND[f] == kind] + (['bloodthorn'] if kind == 'functional' else [])   # Bloodthorn: gen_neovitae_data.py, optional entries
    for domain in ('block', 'item'):
        w(f'data/{B}/tags/{domain}/{kind}_special_flowers.json', opt([f'{NS}:{f}' for f in fl]))
        w(f'data/{B}/tags/{domain}/{kind}_floating_flowers.json', opt([f'{NS}:floating_{f}' for f in fl]))
w('data/minecraft/tags/block/flower_pots.json', opt([f'{NS}:potted_{f}' for f in FLOWERS + ('bloodthorn',)]))

# ---------------------------------------------------------------- research (original positions and parents)
entry('euclidaisy', 'EUCLIDAISY', -3, 5, f'{NS}:euclidaisy', [f'{NS}:botany', f'{T}:infusion'],
      [('herba', 8), ('praecantatio', 4), ('auram', 12)], [r_euclid],
      extra="It fills from a mana pool within ten blocks and needs 9,000 mana. Every twenty seconds a full flower spends it "
            "and drops a wisp essence, or two essentia crystals of the aspect without Thaumic Horizons: Auram four times in ten, otherwise any aspect at all.")
entry('whisperweed', 'WHISPERWEED', -4, 5, f'{NS}:whisperweed', [f'{NS}:botany'],
      [('herba', 8), ('cognitio', 10), ('sensus', 4)], [r_whisper], complexity=1,
      extra="It needs 6,000 mana and a player within three blocks. Every fifteen seconds it gives one to three points of "
            "aspect to one of them, mostly primal, and one time in five a few more and some temporary warp.")
entry('tainthistle', 'TAINTHISTLE', -2, 5, f'{NS}:tainthistle', [f'{NS}:botany', f'{T}:infusion'],
      [('herba', 8), ('vitium', 10), ('praecantatio', 4)], [r_thistle],
      extra="Every four seconds it drinks all flux goo and gas within four blocks and burns them for mana, thirty mana "
            "a second, with room for up to 200 seconds of fuel.")

# ---------------------------------------------------------------- items: models, art, names
ITEMS = {  # item -> original icon
    'livingwood_rod': 'wand_rod_livingwood', 'livingwood_inert_rod': 'wand_rod_livingwood_inert',
    'dreamwood_rod': 'wand_rod_dreamwood', 'dreamwood_inert_rod': 'wand_rod_dreamwood_inert',
    'dreamwood_staff_rod': 'wand_rod_dreamwood_staff',
}
for item, icon in ITEMS.items():
    w(f'assets/{NS}/models/item/{item}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/{item}'}})
    if os.path.isdir(ART):
        if f"item/{item}" not in REDRAWN: shutil.copyfile(f"{ART}/items/{icon}.png", f"{ROOT}/assets/{NS}/textures/item/{item}.png")
if os.path.isdir(ART):
    for rod in ('livingwood', 'dreamwood'):
        if f'model/wand_rod_{rod}' not in REDRAWN: shutil.copyfile(f'{ART}/models/wand_rod_{rod}.png', f'{ROOT}/assets/{NS}/textures/model/wand_rod_{rod}.png')
L.update({
    f'item.{NS}.livingwood_rod': old['item.WandCores.livingwood.name'],
    f'item.{NS}.livingwood_inert_rod': old['item.WandCores.livingwood_inert.name'],
    f'item.{NS}.dreamwood_rod': old['item.WandCores.dreamwood.name'],
    f'item.{NS}.dreamwood_inert_rod': old['item.WandCores.dreamwood_inert.name'],
    f'item.{NS}.dreamwood_staff_rod': old['item.WandCores.dreamwood_staff.name'],
})
for f in FLOWERS:
    name = old[f'tile.botania:flower.{f}.name']
    L[f'block.{NS}.{f}'] = name
    L[f'block.{NS}.floating_{f}'] = f'Floating {name}'
    L[f'block.{NS}.potted_{f}'] = f'Potted {name}'
# Assembled wands are named "<cap> <rod> Wand" from these keys (ItemWand.getName). Original part names where they exist.
RODS = {'tainted': 'Tainted', 'infernal': 'Infernal', 'profane': 'Profane', 'profaned': 'Profaned',
        'equivalent': 'Equivalent', 'neutronium': 'Neutronium', 'witchwood': 'Witchwood', 'blood': 'Blood',
        'livingwood': old['item.Wand.livingwood.rod'], 'dreamwood': old['item.Wand.dreamwood.rod']}
CAPS = {'alchemical': 'Alchemical', 'vinteum': 'Vinteum', 'orichalcum': 'Orichalcum',
        'manasteel': old['item.Wand.manasteel.cap'], 'elementium': old['item.Wand.elementium.cap'],
        'terrasteel': old['item.Wand.terrasteel.cap']}
for k in ('tainted', 'infernal', 'profane', 'profaned', 'equivalent', 'neutronium', 'witchwood', 'blood'):
    RODS[k] = old.get(f'item.Wand.{k}.rod', RODS[k])
for k in ('alchemical', 'vinteum', 'orichalcum'):
    CAPS[k] = old.get(f'item.Wand.{k}.cap', CAPS[k])
for k, v in RODS.items():
    L[f'wand.{T}.rod.{k}'] = v
for k, v in CAPS.items():
    L[f'wand.{T}.cap.{k}'] = v

p = f'{ROOT}/assets/{NS}/lang/en_us.json'
cur = json.load(open(p, encoding='utf-8'))
cur.update(L)
with open(p, 'w', encoding='utf-8') as f:
    json.dump(cur, f, indent=2, ensure_ascii=False); f.write('\n')
print(f'botania content generated, {len(L)} lang keys')
