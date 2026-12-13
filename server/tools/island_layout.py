"""Fast top-down preview of CCH-Island-Terrain's island layout for the world border area.
Island centres are exact (same math as Lithostitched's cellular function); sizes are drawn at the mean radius 375
(the real radius comes from noise, 250-500, plus coastline wobble).
Reimplements Lithostitched's cellular function (WorldgenRandom.setLargeFeatureWithSalt + nextIntBetweenInclusive + nextFloat)."""
import sys, math
import struct, zlib

MASK = (1 << 48) - 1

def jhash(s):
    h = 0
    for ch in s:
        h = (31 * h + ord(ch)) & 0xFFFFFFFF
    return h - (1 << 32) if h >= 1 << 31 else h

class JRandom:
    def __init__(self, seed): self.s = (seed ^ 0x5DEECE66D) & MASK
    def next(self, bits):
        self.s = (self.s * 0x5DEECE66D + 0xB) & MASK
        r = self.s >> (48 - bits)
        return r - (1 << bits) if r >= 1 << (bits - 1) else r
    def nextInt(self, n):
        if n & -n == n:
            return (n * (self.next(31) & 0x7FFFFFFF)) >> 31
        while True:
            bits = self.next(31) & 0x7FFFFFFF
            val = bits % n
            if bits - val + (n - 1) < (1 << 31):
                return val
    def nextFloat(self): return (self.next(24) & 0xFFFFFF) * 5.9604645e-8

def to_long(v):
    v &= (1 << 64) - 1
    return v - (1 << 64) if v >= 1 << 63 else v

def cell_point(seed, cx, cz, salt, H, jitter):
    r = JRandom(to_long(cx * 341873128712 + cz * 132897987541 + seed + salt))
    hi = int(H * jitter)
    px = cx * H + r.nextInt(hi + 1)
    pz = cz * H + r.nextInt(hi + 1)
    return px, pz, r.nextFloat()

seed = jhash(sys.argv[1]) if len(sys.argv) > 1 else jhash("CelesteCreateHellSeason")
H, J, SALT = 2200, 0.35, 71013
EXT = 5000
pts = {}
for cx in range(-4, 4):
    for cz in range(-4, 4):
        px, pz, v = cell_point(seed, cx, cz, SALT, H, J)
        pts[(cx, cz)] = (px, pz, v, math.hypot(px, pz) >= 1450)
islands = [(px, pz, 375) for (px, pz, v, ok) in pts.values() if ok and abs(px) < EXT + 600 and abs(pz) < EXT + 600]
print('seed', seed)
for px, pz, R in sorted(islands, key=lambda t: math.hypot(t[0], t[1])):
    if abs(px) <= EXT and abs(pz) <= EXT:
        print(f'island centre {px:6d},{pz:6d}  dist from spawn {math.hypot(px,pz):5.0f}')
# raster: 1 pixel = 20 blocks
step = 20
N = 2 * EXT // step
rows = []
for j in range(N):
    z = -EXT + (j + 0.5) * step
    row = bytearray()
    for i in range(N):
        x = -EXT + (i + 0.5) * step
        cx, cz = math.floor(x / H), math.floor(z / H)
        best = []
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                p = pts.get((cx + dx, cz + dz))
                if p: best.append((math.hypot(p[0] - x, p[1] - z), p))
        best.sort(key=lambda t: t[0])
        (d1, p1), (d2, _) = best[0], best[1]
        sc = 375 - d1 if p1[3] else -200
        sc = max(sc, 460 - math.hypot(x, z))
        col = (20, 60, 140)
        if sc > 0: col = (90, 150, 60)
        if math.hypot(x, z) < 120: col = (60, 120, 220)
        if abs(abs(x) - 1500) < step / 2 and abs(z) <= 1500 or abs(abs(z) - 1500) < step / 2 and abs(x) <= 1500: col = (255, 230, 0)
        row += bytes(col)
    rows.append(row)
raw = b''.join(b'\x00' + bytes(r) for r in rows)
def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
png = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', N, N, 8, 2, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
open(sys.argv[2] if len(sys.argv) > 2 else 'island_layout.png', 'wb').write(png)
land = sum(1 for r in rows for k in range(0, len(r), 3) if r[k] == 90)
cs = [(a, b) for a, b, _ in islands] + [(0, 0)]
print('closest island centres', round(min(math.hypot(a[0]-b[0], a[1]-b[1]) for i, a in enumerate(cs) for b in cs[i+1:])), 'blocks apart')
print('saved', N, 'px; land fraction', round(land / (N * N), 3), '; yellow box = pregen +-1500')
