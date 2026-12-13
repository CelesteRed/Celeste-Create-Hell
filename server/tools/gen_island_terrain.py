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
SPAWN_LAKE_RADIUS = 120.0   # spawn lake radius (plus shore noise)
SPAWN_LAKE_EXTRA = -0.22    # extra depth in the middle of the spawn lake (on top of RIVER_BED): about 30 deep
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

# ---------- spawn lake: radius ~120 (shore noise from spawn_lake_distance), about 30 deep, river biome ----------
w(DF + 'spawn_lake/bank.json', cache(clamp(mul(1.0 / 20.0, add('cch:spawn_lake_distance', -SPAWN_LAKE_RADIUS)), 0.0, 1.0)))
w(DF + 'spawn_lake/core.json', cache(clamp(mul(1.0 / 45.0, add(SPAWN_LAKE_RADIUS, mul(-1.0, 'cch:spawn_lake_distance'))), 0.0, 1.0)))
rg = json.load(open(B + '/data/minecraft/worldgen/density_function/overworld/ridges.json'))
# weirdness 0 = river valley: the lake and its shore get the river biome
rg['argument'] = mul(rg['argument'], clamp(mul(1.0 / 25.0, add('cch:spawn_lake_distance', -(SPAWN_LAKE_RADIUS + 12.0))), 0.0, 1.0))
w(B + '/data/minecraft/worldgen/density_function/overworld/ridges.json', rg)

# ---------- offset: rivers + lakes ----------
bed = add(add(add(RIVER_BED, mul(RIVER_LAKE_EXTRA, 'cch:river_lake_boost')), mul(LAKE_EXTRA, 'cch:lake/core')),
          mul(SPAWN_LAKE_EXTRA, 'cch:spawn_lake/core'))
bank = mn(mn('cch:river_bank', 'cch:lake/bank'), 'cch:spawn_lake/bank')
off = mn('cch:base_offset', add(bed, mul(bank, add('cch:base_offset', mul(-1.0, bed)))))
w(B + '/data/minecraft/worldgen/density_function/overworld/offset.json', cache(off))

pm = json.load(open(B + '/pack.mcmeta'))
pm['pack']['description'] = "Celeste Create Hell island terrain: 500-1000 wide islands with lakes and rivers, wide ocean between, fresh spawn lake at 0,0"
w(B + '/pack.mcmeta', pm)
print('ok')
