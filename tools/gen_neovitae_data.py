"""Generates Forbidden Magic's Blood Magic family for Thaumaturge on Neo Vitae: the blood rod and staff core, the
alchemical cap's recipe, Bloody and Bound Scribing Tools, the Eldritch Blood Orb, the Rapier of the Strix, the Sword of
the Dragonslayer, the Blood Seal and Dragonwrack effects, the Ritual of Sanity's text, and the seven research entries
(models, art, recipes, lang). Run from the repo root, after gen_thaumaturge_data.py and gen_botania_data.py:

    python tools/gen_neovitae_data.py

Translated from Forbidden Magic 0.575's compat/BloodMagic.java (WTFPL) for Neo Vitae 1.1.54 (MIT). Everything is
optional: recipes and research carry a `neovitae` mod_loaded condition and the items are registered only with Neo Vitae
(integration/neovitae). Scaling as gen_botania_data.py: infusion essentia x2, arcane vis = sum of costs, crystals
cost / 10, note aspects ceil(n / 2) clamped 2..6.

Blood Magic 1.7.10 to Neo Vitae: LP is EV; altar tier n is Neo Vitae tier n-1; imbued slate is Tabula Animata; the
elemental reagents aether, terrae, aquasalus, incendium, sanctus (dawn), tennebrae (dusk) and magicales are the air,
earth, water, fire, deus, tenebrae and arcane inscription (scribe) tools; the demon blood shard is the weak blood shard;
the bucket of life is the bucket of Essentia Vitae; the binding registry is a Neo Vitae binding array.
"""
import json, math, os, shutil, subprocess, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_art import REDRAWN
ROOT = 'src/main/resources'
NS = 'forbiddenmagic'
T = 'thaumaturge'
NV = 'neovitae'
ORIG = 'tools/original/en_US.lang'
ART = '../../reference/src/Forbidden_Magic-1.7.10-0.575/assets/forbidden/textures'
PRIMALS = ['aer', 'terra', 'ignis', 'aqua', 'ordo', 'perditio']
COND = [{'type': 'neoforge:mod_loaded', 'modid': NV}]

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
def nv(i): return it(f'{NV}:{i}')
def tt(i): return it(f'{T}:{i}')
def own(i): return it(f'{NS}:{i}')
def gate(key): return {'entry': f'{NS}:{key}'}

def infusion(name, research, aspects, catalyst, components, instability, result):
    w(f'data/{NS}/recipe/infusion/{name}.json', {
        'neoforge:conditions': COND, 'type': f'{T}:infusion',
        'aspects': [{'aspect': f'{T}:{a}', 'amount': n * 2} for a, n in aspects],
        'catalyst': catalyst, 'components': components, 'instability': instability,
        'research': gate(research), 'result': {'count': 1, 'id': f'{NS}:{result}'}})
    return f'{NS}:infusion/{name}'

# ---------------------------------------------------------------- recipes (BloodMagic.java:61-249)
SCRIBES = {'aether': 'air', 'terrae': 'earth', 'aquasalus': 'water', 'incendium': 'fire', 'sanctus': 'deus',
           'tennebrae': 'tenebrae', 'magicales': 'arcane'}
def scribe(orig): return nv(f'{SCRIBES[orig]}_scribe_tool')
SLATE = nv('tabula_animata')   # the imbued slate

# ROD_blood: life 32, magic 12, water 16 around a Magus orb, instability 2; the result is the inert rod, which an altar finishes.
r_rod = infusion('blood_inert_rod', 'rod_blood', [('victus', 32), ('praecantatio', 12), ('aqua', 16)], nv('blood_orb_master'),
                 [scribe('magicales'), SLATE, SLATE, scribe('tennebrae'), scribe('sanctus'), scribe('aquasalus'),
                  scribe('incendium'), scribe('terrae'), scribe('aether')], 2, 'blood_inert_rod')
w(f'data/{NS}/recipe/ara_vitae/blood_rod.json', {      # registerAltarRecipe(rod, inert, tier 4, 20000 LP, 15, 20)
    'neoforge:conditions': COND, 'type': f'{NV}:ara_vitae_recipe', 'bloodNeeded': 20000, 'craftSpeed': 15, 'drainSpeed': 20,
    'input': own('blood_inert_rod'), 'minTier': 3, 'output': {'count': 1, 'id': f'{NS}:blood_rod'}})
# ROD_blood_staff: shaped arcane, 26 of each primal.
w(f'data/{NS}/recipe/arcane_workbench/blood_staff_rod.json', {
    'neoforge:conditions': COND, 'type': f'{T}:arcane_workbench_shaped', 'pattern': ['  D', ' B ', 'B  '],
    'key': {'B': own('blood_rod'), 'D': nv('weak_blood_shard')},
    'vis': 156, 'crystals': [{'aspect': f'{T}:{a}', 'amount': 3} for a in PRIMALS],
    'research': gate('rod_blood_staff'), 'result': {'count': 1, 'id': f'{NS}:blood_staff_rod'}})
r_staff = f'{NS}:arcane_workbench/blood_staff_rod'
# CAP_alchemical: a gold cap and three magicales (arcane inscription tools), life 12 water 6, instability 3.
r_cap = infusion('alchemical_cap', 'cap_alchemical', [('victus', 12), ('aqua', 6)], tt('wand_cap_gold'),
                 [scribe('magicales')] * 3, 3, 'alchemical_cap')
# BLOODWELL: shapeless arcane, water 10 earth 10: feather, bucket of life, glass bottle, weak orb.
w(f'data/{NS}/recipe/arcane_workbench/bloodwell.json', {
    'neoforge:conditions': COND, 'type': f'{T}:arcane_workbench_shapeless',
    'ingredients': [it('minecraft:feather'), nv('essentia_vitae_bucket'), it('minecraft:glass_bottle'), nv('blood_orb_weak')],
    'vis': 20, 'crystals': [{'aspect': f'{T}:aqua', 'amount': 1}, {'aspect': f'{T}:terra', 'amount': 1}],
    'research': gate('bloodwell'), 'result': {'count': 1, 'id': f'{NS}:bloodwell'}})
r_well = f'{NS}:arcane_workbench/bloodwell'
# Boundwell: BindingRegistry.registerRecipe(boundwell, crystalwell) is a Neo Vitae binding array.
w(f'data/{NS}/recipe/array/boundwell.json', {
    'neoforge:conditions': COND, 'type': f'{NV}:array', 'addedinput': own('crystalwell'), 'baseinput': nv('reagent_binding'),
    'output': {'count': 1, 'id': f'{NS}:boundwell'}, 'texture': f'{NV}:textures/models/alchemyarrays/bindingarray.png'})
# BLOODRAPIER: void sword, life 18 hunger 32 weapon 8, instability 8.
r_rapier = infusion('blood_rapier', 'bloodrapier', [('victus', 18), ('desiderium', 32), ('aversio', 8)], tt('void_sword'),
                    [tt('taint_tendril'), own('wrath_shard'), own('gluttony_shard'), it('minecraft:feather'), tt('amber')], 8,
                    'blood_rapier')
# ELDRITCHORB: a Divinus orb, life 64 eldritch 48 darkness 32 void 64, instability 2. The pearl comes back worn,
# as Thaumaturge returns it from every infusion (the original handed an extra one back).
orb_parts = [tt('primordial_pearl'), tt('eldritch_eye'), tt('essentia_crystal'), tt('ingot_void'), tt('ingot_void'),
             it('minecraft:nether_star'), tt('ingot_void'), tt('ingot_void'), tt('essentia_crystal'), tt('eldritch_eye')]
r_orb = infusion('eldritch_blood_orb', 'eldritchorb', [('victus', 64), ('alienis', 48), ('tenebrae', 32), ('vacuos', 64)],
                 nv('blood_orb_transcendent'), orb_parts, 2, 'eldritch_blood_orb')

# ---------------------------------------------------------------- research (BloodMagic.java: original positions and parents)
CAT = f'{NS}:forbidden'
L = {}
def note(pairs): return [{'aspect': f'{T}:{a}', 'amount': min(6, max(2, math.ceil(n / 2)))} for a, n in pairs]
def entry(key, orig, col, row, icon, parents, notes, recipes, extra=None, warp=0, complexity=2, stub=False, meta=None):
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
    obj = {'neoforge:conditions': COND, 'category': CAT, 'name': f'research.{NS}.{key}.title', 'parents': parents,
           'column': col, 'row': row, 'icons': [icon], 'stages': stages, 'complexity': complexity}
    if notes:
        obj['note_aspects'] = note(notes)
    if meta:
        obj['meta'] = meta
    w(f'data/{NS}/thaumaturge/research_entry/{key}.json', obj)

NAMES = ("Neo Vitae renames Blood Magic's Life Points Essentia Vitae (EV): the numbers are the same. Blood altar tiers are one "
         "lower here, and the Blood Altar is the Ara Vitae.")
entry('bloodmagic', 'BLOODMAGIC', -1, -1, f'{NV}:blood_orb_weak', [], [], [], stub=True, meta=['round', 'autounlock'],
      extra=NAMES)
entry('rod_blood', 'ROD_blood', -1, -3, f'{NS}:blood_rod', [f'{T}:rod_silverwood', f'{T}:infusion', f'{NS}:bloodmagic'],
      [('victus', 5), ('aqua', 4), ('aversio', 3)], [r_rod], warp=2,
      extra="The inert rod is finished at an Ara Vitae of at least tier 3 (the fourth), given 20,000 EV. The wand fills from "
            "its owner's soul network at 5 EV for every hundredth of a vis (4 with an alchemical cap), one vis of each "
            "primal every five seconds, and binds itself to whoever carries it first.")
entry('rod_blood_staff', 'ROD_blood_staff', -3, -2, f'{NS}:blood_staff_rod', [f'{T}:rod_silverwood', f'{NS}:rod_blood'],
      [('victus', 8), ('aqua', 7), ('aversio', 6)], [r_staff], meta=['spiky'],
      extra="The core is made from a blood rod and a weak blood shard.")
entry('cap_alchemical', 'CAP_alchemical', -3, -3, f'{NS}:alchemical_cap', [f'{NS}:rod_blood', f'{T}:cap_gold'],
      [('victus', 4), ('instrumentum', 1), ('aqua', 3)], [r_cap], complexity=2,
      extra="With the default setting a hundredth of a vis costs 4 EV with this cap, not 5.")
entry('bloodwell', 'BLOODWELL', 1, -1, f'{NS}:bloodwell', [f'{NS}:bloodmagic'],
      [('victus', 5), ('cognitio', 4), ('sensus', 3)], [r_well], complexity=1,
      extra="Bound Scribing Tools, made from crystal scribing tools in a binding array, pay 10,000 EV when spent and then "
            "give four to seven points of every primal aspect. They are not part of this research.")
entry('bloodrapier', 'BLOODRAPIER', 1, -2, f'{NS}:blood_rapier', [f'{NS}:bloodmagic', f'{T}:infusion', f'{T}:base_eldritch'],
      [('victus', 16), ('desiderium', 12), ('aversio', 12), ('praecantatio', 12)], [r_rapier], warp=2, complexity=3,
      extra="It takes a quarter of the victim's network (at least 4,000 EV) and gives them Blood Seal for a minute: while it "
            "lasts their network can only fall.")
entry('eldritchorb', 'ELDRITCHORB', 1, -3, f'{NS}:eldritch_blood_orb',
      [f'{NS}:bloodmagic', f'{T}:infusion', f'{T}:primordial_pearl', f'{T}:base_eldritch'],
      [('victus', 24), ('vacuos', 32), ('vitreus', 24), ('alienis', 12)], [r_orb], warp=3, complexity=3, meta=['spiky'],
      extra="It is a tier 6 orb, one above the Divinus orb. The primordial pearl is worn, not used up.")

# ---------------------------------------------------------------- items: models, art, names
ITEMS = {  # item -> (original icon, model parent)
    'bloodwell': ('bloodwell', 'generated'), 'boundwell': ('boundwell', 'generated'),
    'eldritch_blood_orb': ('divineorb', 'generated'), 'blood_rapier': ('blood_rapier', 'handheld'),
    'dragonslayer': ('dragonslayer', 'handheld'), 'blood_rod': ('wand_rod_blood', 'generated'),
    'blood_inert_rod': ('wand_rod_blood_inert', 'generated'), 'blood_staff_rod': ('wand_rod_blood_staff', 'generated'),
}
os.makedirs(f'{ROOT}/assets/{NS}/textures/item', exist_ok=True)
os.makedirs(f'{ROOT}/assets/{NS}/textures/model', exist_ok=True)
os.makedirs(f'{ROOT}/assets/{NS}/textures/mob_effect', exist_ok=True)
for item, (icon, parent) in ITEMS.items():
    w(f'assets/{NS}/models/item/{item}.json', {'parent': f'minecraft:item/{parent}', 'textures': {'layer0': f'{NS}:item/{item}'}})
    if os.path.isdir(ART):
        if f"item/{item}" not in REDRAWN: shutil.copyfile(f"{ART}/items/{icon}.png", f"{ROOT}/assets/{NS}/textures/item/{item}.png")
        if os.path.exists(f'{ART}/items/{icon}.png.mcmeta'):
            shutil.copyfile(f'{ART}/items/{icon}.png.mcmeta', f'{ROOT}/assets/{NS}/textures/item/{item}.png.mcmeta')
if os.path.isdir(ART):
    shutil.copyfile(f'{ART}/models/wand_rod_blood.png', f'{ROOT}/assets/{NS}/textures/model/wand_rod_blood.png')
    # The potion icons are 18x18 cells of misc/potions.png: (4,0) blood seal and (4,1) dragonwrack, on the grid from y=198.
    for name, y in (('blood_seal', 198), ('dragonwrack', 216)):
        subprocess.run(['powershell', '-ExecutionPolicy', 'Bypass', '-File', '../../tools/img.ps1', 'crop',
                        f'{ART}/misc/potions.png', f'{ROOT}/assets/{NS}/textures/mob_effect/{name}.png', '72', str(y), '18', '18'],
                       check=True, stdout=subprocess.DEVNULL)

# Neo Vitae orb stats (BloodOrb: tier, fluidCapacity, animaCapacity, fillRate): tier 6, the original's 80,000,000 LP.
w(f'data/{NV}/data_maps/item/blood_orb_stats.json', {'values': {f'{NS}:eldritch_blood_orb': {
    'tier': 6, 'fluidCapacity': 28000, 'animaCapacity': 80000000, 'fillRate': 25}}})

# Damage types (death messages) and the tags that make them ignore armour, as the original's absolute damage did.
for dt in ('blooderp', 'dragonslayer', 'dragonwrack'):
    w(f'data/{NS}/damage_type/{dt}.json', {'neoforge:conditions': COND, 'message_id': dt, 'scaling': 'never', 'exhaustion': 0.0})
for tg in ('bypasses_armor', 'bypasses_cooldown', 'bypasses_effects', 'bypasses_enchantments', 'bypasses_resistance', 'bypasses_shield'):
    w(f'data/minecraft/tags/damage_type/{tg}.json', {'replace': False, 'values': [
        {'id': f'{NS}:{dt}', 'required': False} for dt in ('blooderp', 'dragonslayer', 'dragonwrack')]})

L.update({
    f'item.{NS}.bloodwell': old['item.Bloodwell.name'], f'item.{NS}.boundwell': old['item.Boundwell.name'],
    f'item.{NS}.eldritch_blood_orb': old['item.EldritchOrb.name'], f'item.{NS}.blood_rapier': old['item.BloodRapier.name'],
    f'item.{NS}.dragonslayer': old['item.Sword_Dragonslayer.name'], f'item.{NS}.blood_rod': old['item.WandCores.blood.name'],
    f'item.{NS}.blood_inert_rod': old['item.WandCores.blood_inert.name'],
    f'item.{NS}.blood_staff_rod': old['item.WandCores.blood_staff.name'],
    f'effect.{NS}.blood_seal': old['potion.blood_seal'], f'effect.{NS}.dragonwrack': old['potion.dragonwrack'],
    'death.attack.blooderp': old['death.attack.blooderp'], 'death.attack.dragonslayer': old['death.attack.dragonslayer'],
    'death.attack.dragonwrack': old['death.attack.dragonwrack'],
    'tooltip.forbiddenmagic.currentowner': 'Current owner: %s', 'tooltip.forbiddenmagic.divineorb': old['tooltip.divineorb'],
    'ritual.forbiddenmagic.sanity': 'Plea of Delayed Insanity',
    'ritual.forbiddenmagic.sanity.desc': 'Grants Warp Ward to every player in range, 15,000 EV each per 30 seconds.',
    'ritual.forbiddenmagic.sanity.info': 'Grants Warp Ward to every player in range, 15,000 EV each per 30 seconds. '
                                          'Now and then it leaves a little temporary warp behind.',
    'ritual.forbiddenmagic.sanity.sanityRange.info': 'The area whose players are warded.',
})

# ---------------------------------------------------------------- the Bloodthorn (needs Botania and Neo Vitae)
# integration/botania/BloodthornFlower. No research entry: the original had only a lexicon page. The red mystical flower
# (Botania flower 14) steeped at an Ara Vitae: tier 4 (Neo Vitae 3), 15,000 EV, craft 25, drain 50.
BCOND = COND + [{'type': 'neoforge:mod_loaded', 'modid': 'botania'}]
B = 'botania'
w(f'data/{NS}/recipe/ara_vitae/bloodthorn.json', {
    'neoforge:conditions': BCOND, 'type': f'{NV}:ara_vitae_recipe', 'bloodNeeded': 15000, 'craftSpeed': 25, 'drainSpeed': 50,
    'input': it(f'{B}:red_mystical_flower'), 'minTier': 3, 'output': {'count': 1, 'id': f'{NS}:bloodthorn'}})
w(f'data/{NS}/recipe/floating_bloodthorn.json', {
    'neoforge:conditions': BCOND, 'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': f'{B}:floating_flower',
    'ingredients': [{'tag': f'{B}:floating_flowers'}, own('bloodthorn')], 'result': {'count': 1, 'id': f'{NS}:floating_bloodthorn'}})
for prefix in ('', 'floating_', 'potted_'):
    w(f'assets/{NS}/blockstates/{prefix}bloodthorn.json', {'variants': {'': {'model': f'{NS}:block/{prefix}bloodthorn'}}})
    pools = [{'rolls': 1.0, 'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
              'entries': [{'type': 'minecraft:item', 'name': f'{NS}:{prefix}bloodthorn' if prefix != 'potted_' else 'minecraft:flower_pot'}]}]
    if prefix == 'potted_':
        pools.append({'rolls': 1.0, 'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
                      'entries': [{'type': 'minecraft:item', 'name': f'{NS}:bloodthorn'}]})
    w(f'data/{NS}/loot_table/blocks/{prefix}bloodthorn.json', {
        'neoforge:conditions': BCOND, 'type': 'minecraft:block', 'random_sequence': f'{NS}:blocks/{prefix}bloodthorn', 'pools': pools})
w(f'assets/{NS}/models/block/bloodthorn.json', {'parent': f'{B}:block/shapes/cross', 'textures': {'cross': f'{NS}:block/bloodthorn'}})
floating_model = {'parent': 'minecraft:block/block', 'flower': {'parent': f'{NS}:block/bloodthorn'}, 'loader': f'{B}:floating_flower'}
w(f'assets/{NS}/models/block/floating_bloodthorn.json', floating_model)
w(f'assets/{NS}/models/block/potted_bloodthorn.json', {'parent': 'minecraft:block/flower_pot_cross', 'textures': {'plant': f'{NS}:block/bloodthorn'}})
w(f'assets/{NS}/models/item/bloodthorn.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:block/bloodthorn'}})
w(f'assets/{NS}/models/item/floating_bloodthorn.json', floating_model)
if os.path.isdir(ART):
    os.makedirs(f'{ROOT}/assets/{NS}/textures/block', exist_ok=True)
    shutil.copyfile(f'{ART}/blocks/bloodthorn.png', f'{ROOT}/assets/{NS}/textures/block/bloodthorn.png')
# Botania tags and flower pots list the Bloodthorn as an optional entry: see gen_botania_data.py
name = old['tile.botania:flower.bloodthorn.name']
L.update({f'block.{NS}.bloodthorn': name, f'block.{NS}.floating_bloodthorn': f'Floating {name}', f'block.{NS}.potted_bloodthorn': f'Potted {name}'})

p = f'{ROOT}/assets/{NS}/lang/en_us.json'
cur = json.load(open(p, encoding='utf-8'))
cur.update(L)
with open(p, 'w', encoding='utf-8') as f:
    json.dump(cur, f, indent=2, ensure_ascii=False); f.write('\n')
print(f'neovitae content generated, {len(L)} lang keys')
