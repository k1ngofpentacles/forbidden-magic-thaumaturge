"""Draws Forbidden Magic's own Corpus aspect icon (original art, MIT; nothing from Thaumcraft's flesh icon).

A greyscale ham on the bone with marbled grain, 32x32, soft dark rim and a bright centre like the sin aspect
icons next to it (the game tints it with the aspect colour). Run from the repo root:

    python3 tools/gen_corpus_icon.py
"""
import math, struct, zlib

SIZE, SS = 32, 4
OUT = 'src/main/resources/assets/forbiddenmagic/textures/aspects/corpus.png'


def meat(x, y):
    """The meat: an ellipse tilted toward the bone with a notch bitten out of the rim."""
    a = math.radians(38)
    dx, dy = x - 13.2, y - 13.0
    u = dx * math.cos(a) + dy * math.sin(a)
    v = -dx * math.sin(a) + dy * math.cos(a)
    inside = (u / 11.6) ** 2 + (v / 8.6) ** 2 <= 1.0
    # a slightly pinched waist toward the bone end
    if u > 7.0:
        inside = inside and abs(v) < 8.6 - (u - 7.0) * 1.4
    return inside


def seg_dist(px, py, ax, ay, bx, by):
    abx, aby = bx - ax, by - ay
    t = max(0.0, min(1.0, ((px - ax) * abx + (py - ay) * aby) / (abx * abx + aby * aby)))
    return math.hypot(px - (ax + t * abx), py - (ay + t * aby))


def bone(x, y):
    if seg_dist(x, y, 19.5, 19.5, 26.0, 26.0) <= 1.75:
        return True
    return math.hypot(x - 26.6, y - 29.0) <= 2.7 or math.hypot(x - 29.0, y - 26.6) <= 2.7


def solid(x, y):
    return meat(x, y) or bone(x, y)


def grain(x, y):
    """Marbling: three wavy darker streaks across the meat, none in the bone."""
    if not meat(x, y):
        return 0.0
    a = math.radians(38)
    dx, dy = x - 13.2, y - 13.0
    u = dx * math.cos(a) + dy * math.sin(a)
    v = -dx * math.sin(a) + dy * math.cos(a)
    d = 9.0
    for c in (-4.2, 0.4, 4.6):
        w = c + 1.1 * math.sin(u * 0.55 + c)
        d = min(d, abs(v - w))
    return 1.0 if d < 0.65 and -8.0 < u < 7.0 else 0.0


def sample(fn):
    """Per-pixel coverage of fn over a SS x SS grid."""
    cov = [[0.0] * SIZE for _ in range(SIZE)]
    for py in range(SIZE):
        for px in range(SIZE):
            n = 0
            for sy in range(SS):
                for sx in range(SS):
                    if fn(px + (sx + 0.5) / SS, py + (sy + 0.5) / SS):
                        n += 1
            cov[py][px] = n / (SS * SS)
    return cov


def eroded(x, y):
    """Solid with a one-pixel margin all round: the bright interior."""
    for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1), (0.7, 0.7), (-0.7, 0.7), (0.7, -0.7), (-0.7, -0.7)):
        if not solid(x + ox, y + oy):
            return False
    return True


def main():
    cov = sample(solid)
    inner = sample(eroded)
    gr = sample(grain)
    rows = []
    for y in range(SIZE):
        row = bytearray()
        for x in range(SIZE):
            a = cov[y][x]
            if a <= 0:
                row += bytes((0, 0, 0, 0))
                continue
            i = min(1.0, inner[y][x] / a)
            g = 56 + (255 - 56) * i
            g *= 1.0 - 0.34 * gr[y][x] * i
            v = int(round(g))
            row += bytes((v, v, v, int(round(255 * min(1.0, a * 1.15)))))
        rows.append(bytes(row))
    raw = b''.join(b'\x00' + r for r in rows)

    def chunk(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)

    png = (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', SIZE, SIZE, 8, 6, 0, 0, 0))
           + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))
    with open(OUT, 'wb') as f:
        f.write(png)
    print('wrote', OUT)


if __name__ == '__main__':
    main()
