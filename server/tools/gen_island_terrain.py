"""Builds server/datapacks/CCH-Island-Terrain from CCH-Season-Terrain.

Islands 500-1000 blocks wide, one per 2200-block cell (Lithostitched cellular), wide ocean between,
a lake in the middle of each island plus scattered inland lakes, rivers about 2.2x as often as the
season terrain, the spawn island (radius ~315, 600-800 wide) with the fresh spawn lake at 0,0.
Run:  python3 server/tools/gen_island_terrain.py   (then check with tools/island_layout.py)
"""
import json, os, copy, shutil
HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, '..', 'datapacks', 'CCH-Season-Terrain')
B = os.path.join(HERE, '..', 'datapacks', 'CCH-Island-Terrain')
shutil.rmtree(B, ignore_errors=True)
shutil.copytree(SRC, B)
DF = B + '/data/cch/worldgen/density_function/'
# depth knobs (offset units; about 1 block per 0.01 near sea level)
SPAWN_LAKE_RADIUS = 42.0    # spawn lake: water edge ~50 from 0,0 (the bank adds ~8; plus +-8 shore noise)
SPAWN_LAKE_EXTRA = -0.14    # extra depth in the middle of the spawn lake (on top of RIVER_BED): about 20 deep
SPAWN_ISLAND_RADIUS = 315.0  # spawn island ~600-800 wide (radius 315 + coastline wobble; measured 640-800)
RIVER_BED = -0.55           # season terrain: -0.58 (rivers 7-11 deep)
RIVER_LAKE_EXTRA = -0.03    # season terrain: -0.08 (lakes along rivers ~17 deep)
LAKE_EXTRA = -0.06          # island lakes, extra depth toward the middle
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, 'w'), indent=2); open(path, 'a').write('\n')
def add(a, b): return {"type": "minecraft:add", "argument1": a, "argument2": b}
def mul(a, b): return {"type": "minecraft:mul", "argument1": a, "argument2": b}
def mn(a, b): return {"type": "minecraft:min", "argument1": a, "argument2": b}
def mx(a, b): return {"type": "minecraft:max", "argument1": a, "argument2": b}
def clamp(x, lo, hi): return {"type": "minecraft:clamp", "min": lo, "max": hi, "input": x}
def cache(x): return {"type": "minecraft:flat_cache", "argument": {"type": "minecraft:cache_2d", "argument": x}}
def spline(coord, pts): return {"type": "minecraft:spline", "spline": {"coordinate": coord, "points": [{"location": l, "value": v, "derivative": 0.0} for l, v in pts]}}
def noise(n, s): return {"type": "minecraft:noise", "noise": n, "xz_scale": s, "y_scale": 0.0}

# ---------- islands: one per 2200-block cell (Lithostitched cellular) ----------
# Kept cheap on purpose: structure placement samples biomes outside the chunk cache, so every cellular
# lookup here runs thousands of times per chunk. Only two cellular lookups remain (islands, lakes); sizes come from plain noise.
ISL = dict(grid_dimensions={"horizontal": 2200, "vertical": 0}, jitter=0.35, salt=71013,
           condition={"function": "cch:spawn_lake_distance", "range": {"min_inclusive": 1450.0, "max_inclusive": 1.0e9}, "fallback_value": 100000.0})
def cell(rt, **kw):
    d = {"type": "lithostitched:cellular", "return_type": rt}; d.update(copy.deepcopy(kw)); return d
w(B + '/data/cch/worldgen/noise/island_size.json', {"firstOctave": -11, "amplitudes": [1.0]})
w(B + '/data/cch/worldgen/noise/lake_size.json', {"firstOctave": -8, "amplitudes": [1.0]})
w(DF + 'island/d1.json', cache(cell('distance_1', **ISL)))
# coastline wobble from the Continents mod's island noise (bays, peninsulas)
w(DF + 'island/coast.json', cache(noise('continents:island_noise', 0.45)))
# radius 250..500 (islands 500..1000 wide), from a very slow noise so each island gets its own size
w(DF + 'island/radius.json', cache(clamp(add(375.0, mul(260.0, noise('cch:island_size', 1.0))), 250.0, 500.0)))
# score in blocks: > 0 is land
own = add(add('cch:island/radius', mul(-1.0, 'cch:island/d1')), mul(55.0, 'cch:island/coast'))
spawn_island = add(add(SPAWN_ISLAND_RADIUS, mul(-1.0, 'cch:spawn_lake_distance')), mul(40.0, 'cch:island/coast'))
w(DF + 'island/score.json', cache(mx(own, spawn_island)))

# ---------- lakes: one in the middle of each island, plus scattered inland lakes ----------
LK = dict(grid_dimensions={"horizontal": 520, "vertical": 0}, jitter=0.9, salt=71029)
w(DF + 'lake/d1.json', cache(cell('distance_1', **LK)))
w(DF + 'lake/edge.json', cache(noise('cch:shore', 2.0)))
lake_r = clamp(add(45.0, mul(40.0, noise('cch:lake_size', 1.0))), 28.0, 64.0)   # radius 28..64
center_r = clamp(add(42.0, mul(40.0, noise('cch:lake_size', 0.7))), 28.0, 58.0)
inside = mx(add(lake_r, mul(-1.0, 'cch:lake/d1')), add(center_r, mul(-1.0, 'cch:island/d1')))
inside = add(inside, mul(8.0, 'cch:lake/edge'))
w(DF + 'lake/inside.json', cache(inside))
# only well inland: fades out between 170 and 110 blocks from the coast, so no lake breaks into the sea
inland = clamp(mul(1.0 / 60.0, add('cch:island/score', -110.0)), 0.0, 1.0)
raw_bank = clamp(mul(-0.04, 'cch:lake/inside'), 0.0, 1.0)            # 0 inside, 1 at 25 blocks out
w(DF + 'lake/bank.json', cache(mx(raw_bank, add(1.0, mul(-1.0, inland)))))
w(DF + 'lake/core.json', cache(mul(inland, clamp(mul(0.035, 'cch:lake/inside'), 0.0, 1.0))))

# ---------- continents from the island score ----------
cont = spline('cch:island/score', [(-700.0, -1.0), (-260.0, -0.62), (-130.0, -0.46), (-45.0, -0.26), (0.0, -0.13),
                                    (30.0, -0.05), (120.0, 0.1), (300.0, 0.35), (480.0, 0.55)])
old = json.load(open(B + '/data/minecraft/worldgen/density_function/overworld/continents.json'))
# The spawn lake is NOT carved through continentalness any more (that made it an ocean biome): continents stay land,
# the lake is dug through the offset below and gets the river biome, so a future salt-water mod sees it as fresh.
w(B + '/data/minecraft/worldgen/density_function/overworld/continents.json', cache(cont))

# ---------- base_offset: +6 lift only on land, not on the sea ----------
bo = json.load(open(DF + 'base_offset.json'))
lift = spline('cch:island/score', [(-120.0, 0.0), (0.0, 0.11)])
bo['argument']['argument']['argument1'] = lift
w(DF + 'base_offset.json', bo)

# ---------- rivers: about 2.2x more often (1-2 per island), same width ----------
ru = json.load(open(DF + 'river_u.json'))
inner = ru['argument']['argument']['argument1']
inner['argument1'] = 36.0
inner['argument2']['argument']['xz_scale'] = 0.55
w(DF + 'river_u.json', ru)

# ---------- spawn lake: radius ~50, about 30 deep, river biome ----------
# own distance with a small shore wobble (+-8); spawn_lake_distance has +-25, too much for a 50-block lake
def axis(a): return {"type": "lithostitched:axis", "axis": a}
w(DF + 'spawn_lake/dist.json', cache(add({"type": "lithostitched:sqrt", "argument": add(mul(axis('x'), axis('x')), mul(axis('z'), axis('z')))},
                                         mul(8.0, noise('cch:shore', 1.0)))))
w(DF + 'spawn_lake/bank.json', cache(clamp(mul(1.0 / 20.0, add('cch:spawn_lake/dist', -SPAWN_LAKE_RADIUS)), 0.0, 1.0)))
w(DF + 'spawn_lake/core.json', cache(clamp(mul(1.0 / 25.0, add(SPAWN_LAKE_RADIUS, mul(-1.0, 'cch:spawn_lake/dist'))), 0.0, 1.0)))
rg = json.load(open(B + '/data/minecraft/worldgen/density_function/overworld/ridges.json'))
# weirdness 0 = river valley: the lake and its shore get the river biome
rg['argument'] = mul(rg['argument'], clamp(mul(1.0 / 25.0, add('cch:spawn_lake/dist', -(SPAWN_LAKE_RADIUS + 12.0))), 0.0, 1.0))
w(B + '/data/minecraft/worldgen/density_function/overworld/ridges.json', rg)

# ---------- offset: rivers + lakes ----------
bed = add(add(add(RIVER_BED, mul(RIVER_LAKE_EXTRA, 'cch:river_lake_boost')), mul(LAKE_EXTRA, 'cch:lake/core')),
          mul(SPAWN_LAKE_EXTRA, 'cch:spawn_lake/core'))
bank = mn(mn('cch:river_bank', 'cch:lake/bank'), 'cch:spawn_lake/bank')
off = mn('cch:base_offset', add(bed, mul(bank, add('cch:base_offset', mul(-1.0, bed)))))
w(B + '/data/minecraft/worldgen/density_function/overworld/offset.json', cache(off))

# ---------- spawn island climate: a different climate in each quadrant ----------
# Corner targets (temperature, vegetation); the original noise is kept at 40% so every quadrant still mixes biomes.
#   NW cold (taiga, snowy taiga, snowy plains)    NE temperate wet (forest, birch, dark forest, meadow)
#   SW warm wet (jungle, swamp, mangrove)         SE hot dry (desert, savanna, badlands)
# Full strength past 150 blocks from the axes, fades back to normal climate 500..800 blocks from 0,0.
QUAD = {'temperature': {'nw': -0.55, 'ne': 0.0, 'sw': 0.4, 'se': 0.75},
        'vegetation':  {'nw': 0.0, 'ne': 0.25, 'sw': 0.55, 'se': -0.6}}
sx = clamp(mul(1.0 / 150.0, axis('x')), -1.0, 1.0)
sz = clamp(mul(1.0 / 150.0, axis('z')), -1.0, 1.0)   # +z is south
blend = cache(clamp(mul(1.0 / 300.0, add(800.0, mul(-1.0, 'cch:spawn_lake_distance'))), 0.0, 1.0))
w(DF + 'spawn_island/blend.json', blend)
ns = json.load(open(B + '/data/minecraft/worldgen/noise_settings/overworld.json'))
for k, c in QUAD.items():
    c0 = (c['nw'] + c['ne'] + c['sw'] + c['se']) / 4
    c1 = (c['ne'] + c['se'] - c['nw'] - c['sw']) / 4
    c2 = (c['sw'] + c['se'] - c['nw'] - c['ne']) / 4
    c3 = (c['nw'] + c['se'] - c['ne'] - c['sw']) / 4
    target = add(add(c0, mul(c1, sx)), add(mul(c2, sz), mul(c3, mul(sx, sz))))
    w(DF + f'spawn_island/{k}_target.json', cache(target))
    orig = ns['noise_router'][k]
    # orig + blend * (target + 0.4*orig - orig)
    ns['noise_router'][k] = add(orig, mul(f'cch:spawn_island/blend', add(f'cch:spawn_island/{k}_target', mul(-0.6, orig))))
# ---------- sky islands: land biomes with more variety ----------
# Our 2D continentalness made every sky island over the sea an ocean biome (bare grass or snow, no trees).
# Above y 120 the climate is read as mid-inland land (like the Skylands mod's own router), and temperature/vegetation
# get a faster noise on top, so neighbouring sky islands differ (forest, savanna, jungle, cherry, taiga...).
SKY_Y = 120
def above_sky(when_sky, otherwise):
    return {"type": "minecraft:range_choice", "input": "minecraft:y", "min_inclusive": SKY_Y, "max_exclusive": 1024,
            "when_in_range": when_sky, "when_out_of_range": otherwise}
r = ns['noise_router']
r['continents'] = above_sky(mx(r['continents'], 0.2), r['continents'])
r['temperature'] = above_sky(add(r['temperature'], mul(0.45, noise('minecraft:temperature', 2.0))), r['temperature'])
r['vegetation'] = above_sky(add(r['vegetation'], mul(0.6, noise('minecraft:vegetation', 2.0))), r['vegetation'])
w(B + '/data/minecraft/worldgen/noise_settings/overworld.json', ns)

# ---------- sky islands: fewer (layer 2 and 3 threshold -0.65 -> -0.75: about 1.1% of the sky each instead of 2.4%) ----------
SKY_THRESHOLD = -0.75
for layer in ('layer2', 'layer3'):
    lp = B + f'/data/skylands_over_the_sea/worldgen/density_function/islands/{layer}/noise.json'
    ld = json.load(open(lp)); ld['argument']['argument']['argument1'] = SKY_THRESHOLD; w(lp, ld)

# ---------- ocean monuments: 1/10 of the AMPXtreme rate (it sets spacing 16; vanilla is 32) ----------
w(B + '/data/minecraft/worldgen/structure_set/ocean_monuments.json', {
    "placement": {"type": "minecraft:random_spread", "salt": 10387313, "separation": 5, "spacing": 16,
                  "spread_type": "triangular", "frequency": 0.1},
    "structures": [{"structure": "minecraft:monument", "weight": 1}]})

pm = json.load(open(B + '/pack.mcmeta'))
pm['pack']['description'] = "Celeste Create Hell island terrain: 500-1000 wide islands with lakes and rivers, wide ocean between, fresh spawn lake at 0,0"
w(B + '/pack.mcmeta', pm)
print('ok')
