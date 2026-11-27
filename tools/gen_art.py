"""Art and item models for the items whose original textures descended from Thaumcraft 4 art (All Rights Reserved).

Run from the module root, AFTER gen_botania_data.py and gen_neovitae_data.py (they write the first model JSON of the
rods; this script rewrites it):   python -I tools/gen_art.py

How each group is solved (nothing of the host's or vanilla's art is copied; models reference it by resource location):
  * Wand rods and staff rods: layer0 = Thaumaturge's neutral bone rod (thaumaturge:item/wand_rod_bone, staff_rod_bone),
    tinted by client/FmItemTints; layer1 = our own vein/gem overlay (drawn here, positioned with the host rod's outline
    read at generation time only). Inert rods: tint only.
  * Wand caps: thaumaturge:item/wand_cap_silver (animated, host mcmeta) or wand_cap_iron, tinted.
  * Inkwells: thaumaturge:item/scribing_tools + our own ink overlay.  Mob crystal: thaumaturge:item/essentia_crystal, tinted.
  * Held-wand rod textures (dreamwood, infernal): TtWands points at the host's silverwood / blaze rod textures.
  * Sin shards (no host equivalent): Primal Magick (MIT) essence shards, halved to 16x16 and recoloured; credited in NOTICE.
  * Blink Focus: thaumaturge:item/focus_1 tinted with the catalog's blink colour (0x909090, the original's grey orb)
    + the inherited Forbidden Magic ornament (WTFPL). Its spell-part icon is a 32x32 glyph drawn here (blink_glyph).
  * Arcane cake side: drawn from scratch here.
"""
import json, os, struct, zlib

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'forbiddenmagic')
ROOT = os.path.join(RES, 'textures')
WS = os.path.join(HERE, '..', '..', '..', 'reference')
PM = os.path.join(WS, 'primalmagick', 'common', 'src', 'main', 'resources', 'assets', 'primalmagick', 'textures', 'item')
HOST = os.path.join(WS, 'unpacked', 'thaumaturge', 'assets', 'thaumaturge', 'textures', 'item')

# Textures that no longer ship (their models reference the host); the copying generators skip these.
REDRAWN = [
    'item/alchemical_cap', 'item/elementium_cap', 'item/elementium_inert_cap', 'item/terrasteel_cap', 'item/vinteum_cap',
    'item/blood_inert_rod', 'item/blood_rod', 'item/blood_staff_rod',
    'item/dreamwood_inert_rod', 'item/dreamwood_rod', 'item/dreamwood_staff_rod',
    'item/livingwood_inert_rod', 'item/livingwood_rod',
    'item/infernal_rod', 'item/profane_rod', 'item/tainted_rod',
    'item/witchwood_rod', 'item/witchwood_staff_rod',
    'item/bloodwell', 'item/boundwell', 'item/crystalwell', 'item/primewell',
    'item/emptycrystal', 'item/mobcrystal', 'item/blink_focus',
    'model/wand_rod_dreamwood', 'model/wand_rod_infernal',
]


# ---------------------------------------------------------------- PNG io
def write_png(path, wid, hei, px):
    raw = b''.join(b'\x00' + b''.join(struct.pack('BBBB', *px[y * wid + x]) for x in range(wid)) for y in range(hei))
    def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', wid, hei, 8, 6, 0, 0, 0))
                + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))

def read_png(path):
    data = open(path, 'rb').read()
    pos = 8; idat = b''; pal = trns = b''
    while pos < len(data):
        n, = struct.unpack('>I', data[pos:pos + 4]); t = data[pos + 4:pos + 8]; d = data[pos + 8:pos + 8 + n]; pos += 12 + n
        if t == b'IHDR': wid, hei, bd, ct, _, _, il = struct.unpack('>IIBBBBB', d)
        elif t == b'PLTE': pal = d
        elif t == b'tRNS': trns = d
        elif t == b'IDAT': idat += d
    ch = {6: 4, 2: 3, 0: 1, 4: 2, 3: 1}[ct]; assert bd == 8 and il == 0, path
    raw = zlib.decompress(idat); stride = wid * ch; rows = []; prev = bytearray(stride); p = 0
    for y in range(hei):
        f = raw[p]; line = bytearray(raw[p + 1:p + 1 + stride]); p += 1 + stride
        for i in range(stride):
            a = line[i - ch] if i >= ch else 0; b = prev[i]; c = prev[i - ch] if i >= ch else 0
            if f == 1: line[i] = (line[i] + a) & 255
            elif f == 2: line[i] = (line[i] + b) & 255
            elif f == 3: line[i] = (line[i] + (a + b) // 2) & 255
            elif f == 4:
                pa = abs(b - c); pb = abs(a - c); pc = abs(a + b - 2 * c)
                line[i] = (line[i] + (a if pa <= pb and pa <= pc else (b if pb <= pc else c))) & 255
        rows.append(line); prev = line
    px = []
    for line in rows:
        for x in range(wid):
            if ct == 6: px.append(tuple(line[x * 4:x * 4 + 4]))
            elif ct == 2: px.append(tuple(line[x * 3:x * 3 + 3]) + (255,))
            elif ct == 0: g = line[x]; px.append((g, g, g, 255))
            elif ct == 4: g = line[x * 2]; px.append((g, g, g, line[x * 2 + 1]))
            else:
                i = line[x]; a = trns[i] if i < len(trns) else 255
                px.append((pal[i * 3], pal[i * 3 + 1], pal[i * 3 + 2], a))
    return wid, hei, px

def save(name, wid, hei, px): write_png(os.path.join(ROOT, name + '.png'), wid, hei, px)

def drop(name):
    p = os.path.join(ROOT, name + '.png')
    if os.path.exists(p): os.remove(p)


# ---------------------------------------------------------------- helpers
CLEAR = (0, 0, 0, 0)
def blank(w=16, h=16): return [CLEAR] * (w * h)
def rgb(c): return (c[0], c[1], c[2], 255)
def lum(c): return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
def mix(a, b, t): return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))
def noise(x, y, s=0): return ((x * 73856093) ^ (y * 19349663) ^ (s * 83492791)) % 1000 / 1000.0

def ramp(cols, t):
    t = max(0.0, min(1.0, t)) * (len(cols) - 1)
    i = min(int(t), len(cols) - 2)
    return mix(cols[i], cols[i + 1], t - i)

def recolour(src_px, cols):
    ls = [lum(p) for p in src_px if p[3] > 0]; lo, hi = min(ls), max(ls)
    return [p if p[3] == 0 else rgb(ramp(cols, (lum(p) - lo) / (hi - lo) if hi > lo else 0.5)) for p in src_px]

def pm(name):
    path = os.path.join(PM, name + '.png')
    if not os.path.exists(path): return None
    w, h, px = read_png(path)
    out = []                                   # Primal's shards are 32x32: halve to 16x16 by 2x2 averaging
    for y in range(16):
        for x in range(16):
            q = [px[(2 * y + j) * 32 + 2 * x + i] for j in (0, 1) for i in (0, 1)]
            v = [p for p in q if p[3] >= 128]
            out.append(CLEAR if len(v) < 2 else tuple(sum(p[k] for p in v) // len(v) for k in range(3)) + (255,))
    return 16, 16, out

def host_mask(name):
    """Opaque pixel set of a host texture, read at generation time only (positions, never colours)."""
    path = os.path.join(HOST, name + '.png')
    if not os.path.exists(path): return None
    w, h, px = read_png(path)
    return {(i % w, i // w): px[i] for i in range(w * h) if px[i][3] > 0}


# ---------------------------------------------------------------- overlays (own drawing)
VEIN = {  # rod kind: (vein colour, second vein colour)
    'livingwood': ((84, 170, 60), (150, 215, 90)), 'dreamwood': ((232, 140, 205), (255, 205, 240)),
    'witchwood': ((250, 244, 255), (200, 180, 240)), 'blood': ((220, 24, 36), (255, 90, 90)),
    'infernal': ((255, 140, 30), (255, 220, 90)), 'profane': ((214, 108, 44), (255, 170, 80)),
    'tainted': ((200, 90, 240), (240, 160, 255)),
}
GEM = {'dreamwood': ((200, 90, 170), (240, 150, 215), (255, 225, 245)), 'witchwood': ((150, 130, 205), (210, 196, 245), (255, 255, 255)),
       'blood': ((30, 80, 200), (70, 140, 255), (190, 225, 255))}

def rod_overlay(kind, staff):
    mask = host_mask('staff_rod_bone' if staff else 'wand_rod_bone')
    if mask is None: return False
    a, b = VEIN[kind]
    c = blank()
    for (x, y) in sorted(mask):
        k = (x * 3 + y * 5 + (2 if staff else 0)) % 7
        if k == 0: c[y * 16 + x] = rgb(a)
        elif k == 3 and (x + y) % 2 == 0: c[y * 16 + x] = rgb(b)
    if staff and kind in GEM:                  # a gem set into the head of the staff
        hx, hy = min(mask, key=lambda p: (p[1], -p[0]))
        g = GEM[kind]
        for (dx, dy, k) in ((0, 0, 2), (-1, 0, 1), (0, 1, 1), (-1, 1, 0), (1, 0, 0)):
            x, y = hx + dx, hy + dy
            if 0 <= x < 16 and 0 <= y < 16: c[y * 16 + x] = rgb(g[k])
    save('item/overlay/rod_%s%s' % (kind, '_staff' if staff else ''), 16, 16, c)
    return True

INKS = {  # well: ink ramp (dark to light)
    'bloodwell': [(40, 0, 6), (110, 6, 20), (180, 18, 34), (236, 80, 80)],
    'boundwell': [(24, 0, 20), (84, 8, 56), (150, 20, 84), (214, 60, 130)],
    'crystalwell': [(4, 30, 44), (14, 110, 140), (50, 196, 226), (180, 244, 252)],
    'primewell': [(40, 12, 90), (96, 48, 176), (64, 176, 196), (208, 130, 236)],
}
def ink_overlay(name, ramp_cols):
    mask = host_mask('scribing_tools')
    if mask is None: return False
    c = blank()
    for (x, y), p in mask.items():             # the dark liquid of the bottle, on the host's lower-right
        if x >= 8 and y >= 7 and lum(p) < 90:
            t = 0.25 + 0.5 * noise(x, y, 5)
            if name == 'primewell': t = (x - 8) / 8.0 * 0.7 + 0.3 * noise(x, y, 2)
            c[y * 16 + x] = rgb(ramp(ramp_cols, t))
    top = sorted((p for p in mask if p[0] >= 8 and p[1] >= 7 and c[p[1] * 16 + p[0]][3]), key=lambda p: (p[1], p[0]))
    if top: c[top[0][1] * 16 + top[0][0]] = rgb(ramp_cols[3])                # a bright glint at the surface
    save('item/overlay/ink_' + name, 16, 16, c)
    return True


# ---------------------------------------------------------------- Primal Magick shards
SHARDS = {
    'despair_shard': ('essence_shard_void', [(4, 4, 8), (20, 20, 28), (44, 44, 56), (72, 72, 88), (112, 112, 132)]),
    'sloth_shard': ('essence_shard_moon', [(48, 48, 56), (88, 88, 98), (128, 128, 138), (168, 168, 178), (216, 216, 222)]),
    'greed_shard': ('essence_shard_sun', [(70, 38, 0), (150, 96, 0), (222, 162, 10), (255, 208, 44), (255, 246, 165)]),
}
IVORY = [(130, 110, 100), (190, 170, 160), (225, 210, 200), (245, 235, 225), (255, 250, 245)]
FLESH = [(70, 0, 8), (130, 10, 20), (190, 25, 35), (225, 60, 60), (250, 120, 110)]

def shards():
    if not os.path.isdir(PM): print('reference/primalmagick missing: shards left as they are'); return
    for name, (src, cols) in SHARDS.items():
        w, h, px = pm(src); save('item/' + name, 16, 16, recolour(px, cols))
    w, h, px = pm('essence_shard_hallowed')
    ivory_px = recolour(px, IVORY); flesh_px = recolour(px, FLESH)
    save('item/gluttony_shard', 16, 16, [flesh_px[i] if ((i % 16) + (i // 16)) // 2 % 2 == 0 else ivory_px[i] for i in range(256)])


# ---------------------------------------------------------------- own: blink spell glyph, arcane cake
def blink_glyph():
    """32 x 32 spell-part icon, white on clear: a faint hollow ring bottom left (where the caster stood), two dashes
    thickening along the diagonal (the jump), and a sharp four-point star top right (the landing). Ours, drawn here."""
    SS = 6; cx, cy, r, p = 21.5, 10.5, 10.2, 0.62
    def dash(x0, y0, x1, y1, thick):
        dx, dy = x1 - x0, y1 - y0; ll = dx * dx + dy * dy
        def inside(x, y):
            t = max(0.0, min(1.0, ((x - x0) * dx + (y - y0) * dy) / ll))
            return (x - x0 - t * dx) ** 2 + (y - y0 - t * dy) ** 2 <= (thick / 2.0) ** 2
        return inside
    d1, d2 = dash(10.6, 21.4, 12.2, 19.8, 2.2), dash(14.6, 17.4, 16.6, 15.4, 2.8)
    def star(x, y):
        dx, dy = abs(x - cx), abs(y - cy)
        return dx ** p + dy ** p <= r ** p or dx * dx + dy * dy <= 2.9 * 2.9
    def ring(x, y): return 2.0 ** 2 <= (x - 6.0) ** 2 + (y - 26.0) ** 2 <= 4.3 ** 2
    px = []
    for y in range(32):
        for x in range(32):
            hits = faint = 0
            for j in range(SS):
                for i in range(SS):
                    sx, sy = x + (i + 0.5) / SS, y + (j + 0.5) / SS
                    if star(sx, sy) or d1(sx, sy) or d2(sx, sy): hits += 1
                    elif ring(sx, sy): faint += 1
            al = (hits + faint) * 255 // (SS * SS)
            v = 255 if hits >= faint else 204
            px.append((v, v, v, al) if al else CLEAR)
    write_png(os.path.join(ROOT, 'foci', 'blink_focus.png'), 32, 32, px)

def cake_side():
    c = blank(); frost, frost2 = (240, 230, 255), (205, 184, 244)
    sponge, sponge2, fill, base = (104, 60, 178), (86, 46, 154), (214, 176, 255), (60, 30, 118)
    for y in range(8, 16):
        for x in range(16):
            if y == 8: col = frost
            elif y == 9: col = frost if ((x + 1) % 4) < 3 else frost2
            elif y == 10: col = frost2 if ((x + 1) % 4) < 2 else sponge
            elif y == 12: col = fill
            elif y == 15: col = base
            else: col = sponge if noise(x, y, 4) > 0.3 else sponge2
            if x in (0, 15): col = mix(col, (255, 255, 255), 0.18) if y < 12 else mix(col, (0, 0, 0), 0.15)
            c[y * 16 + x] = rgb(col)
    save('block/cake_side', 16, 16, c)


# ---------------------------------------------------------------- item models
def model(name, layers):
    path = os.path.join(RES, 'models', 'item', name + '.json')
    with open(path, 'w', encoding='utf-8') as f:
        json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer%d' % i: t for i, t in enumerate(layers)}}, f, indent=2)
        f.write('\n')

def models():
    for kind, items in {
        'livingwood': ['livingwood_rod'], 'dreamwood': ['dreamwood_rod'], 'witchwood': ['witchwood_rod'],
        'blood': ['blood_rod'], 'infernal': ['infernal_rod'], 'profane': ['profane_rod'], 'tainted': ['tainted_rod']}.items():
        for it in items: model(it, ['thaumaturge:item/wand_rod_bone', 'forbiddenmagic:item/overlay/rod_' + kind])
    for kind in ('dreamwood', 'witchwood', 'blood'):
        model(kind + '_staff_rod', ['thaumaturge:item/staff_rod_bone', 'forbiddenmagic:item/overlay/rod_%s_staff' % kind])
    for it in ('livingwood_inert_rod', 'dreamwood_inert_rod', 'blood_inert_rod'):
        model(it, ['thaumaturge:item/wand_rod_bone'])
    for it in ('alchemical_cap', 'vinteum_cap', 'elementium_cap'): model(it, ['thaumaturge:item/wand_cap_silver'])
    for it in ('elementium_inert_cap', 'terrasteel_cap'): model(it, ['thaumaturge:item/wand_cap_iron'])
    for it in INKS: model(it, ['thaumaturge:item/scribing_tools', 'forbiddenmagic:item/overlay/ink_' + it])
    model('mob_crystal_empty', ['thaumaturge:item/essentia_crystal'])
    model('mob_crystal_filled', ['thaumaturge:item/essentia_crystal'])
    model('blink_focus', ['thaumaturge:item/focus_1', 'forbiddenmagic:item/blink_focus_ornament'])


if __name__ == '__main__':
    ok = True
    for kind in VEIN:
        ok &= rod_overlay(kind, False)
        if kind in GEM: ok &= rod_overlay(kind, True)
    for name, cols in INKS.items(): ok &= ink_overlay(name, cols)
    if not ok:
        print('reference/unpacked/thaumaturge missing (run tools/decompile.ps1): overlays not regenerated')
    shards(); cake_side(); blink_glyph(); models()
    for name in REDRAWN:                       # old derived textures (and their animation files) no longer ship
        drop(name)
        meta = os.path.join(ROOT, name + '.png.mcmeta')
        if os.path.exists(meta): os.remove(meta)
    print('done')
