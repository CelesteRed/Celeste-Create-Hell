#!/usr/bin/env python3
"""Turns the Hardcore server's welcome island (hardcore:welcome, Minecraft 26.3 region files) into a 1.21.1
structure file for Celeste Create Hell: src/main/resources/data/celeste/structure/welcome_island.nbt.

Usage: make_welcome_island.py <dir with the welcome dimension's r.*.mca files>
Blocks that don't exist in 1.21.1 are swapped for close look-alikes, shelves become slabs, and the
limbo-themed signs get Celeste Create Hell text. Only the main island is kept (x -26..36), not the far path.
Needs /tmp/nbt.py (region reader).
"""
import gzip, io, json, os, struct, sys
sys.path.insert(0, '/tmp')
import nbt  # noqa: E402

BOX = ((-26, 36), (-128, -60), (-16, 16))
DATA_VERSION = 3955  # 1.21.1
SWAP = {
    'minecraft:pale_oak_wood': 'minecraft:stripped_birch_wood',
    'minecraft:pale_oak_leaves': 'minecraft:birch_leaves',
    'minecraft:pale_oak_fence': 'minecraft:birch_fence',
    'minecraft:pale_oak_sign': 'minecraft:birch_sign',
    'minecraft:pale_oak_wall_sign': 'minecraft:birch_wall_sign',
    'minecraft:pale_oak_hanging_sign': 'minecraft:birch_hanging_sign',
    'minecraft:iron_chain': 'minecraft:chain',
    'minecraft:oxidized_copper_lantern': 'minecraft:soul_lantern',
    'minecraft:dark_oak_shelf': 'minecraft:dark_oak_slab',
    'minecraft:spruce_shelf': 'minecraft:spruce_slab',
    # carved pumpkins run the golem check while the island is placed (it crashed with More Useful Copper)
    'minecraft:carved_pumpkin': 'minecraft:pumpkin',
}
SHELVES = {'minecraft:dark_oak_shelf', 'minecraft:spruce_shelf'}
SIGNS = {  # (x, y, z) -> four lines
    (6, -100, 10): ["Welcome to", "Celeste", "Create Hell", ""],
    (5, -100, 11): ["Jump off the", "island to", "enter the", "world!"],
    (16, -99, 8): ["Not your origin?", "Type /reroll", "3 rerolls in", "your first 72h"],
    (17, -99, 8): ["Hello I Am:", "Joe", "", ""],
    (-8, -95, -6): ["welcome island", "by", "", "CelesteRed"],
}
AIR = {'minecraft:air', 'minecraft:void_air', 'minecraft:cave_air'}


def state_of(p):
    if isinstance(p, str):
        return p, {}
    name = p.get('Name') or p.get('id') or p.get('')
    props = p.get('Properties') or p.get('properties') or {}
    return name, dict(props)


def convert(name, props):
    if name in SHELVES:
        return SWAP[name], {'type': 'top', 'waterlogged': 'false'}
    return SWAP.get(name, name), props


# ---- minimal NBT writer ----
def w_str(s):
    b = s.encode('utf-8'); return struct.pack('>H', len(b)) + b

def tag_payload(t, v):
    if t == 1: return struct.pack('>b', v)
    if t == 3: return struct.pack('>i', v)
    if t == 8: return w_str(v)
    if t == 9:
        et, items = v
        return struct.pack('>bi', et, len(items)) + b''.join(tag_payload(et, i) for i in items)
    if t == 10:
        out = b''
        for k, (tt, vv) in v.items():
            out += struct.pack('>b', tt) + w_str(k) + tag_payload(tt, vv)
        return out + b'\x00'
    raise ValueError(t)

def C(d): return (10, d)
def I(v): return (3, v)
def S(v): return (8, v)
def B(v): return (1, v)
def L(et, items): return (9, (et, items))


def sign_nbt(lines, sign_id):
    msgs = [json.dumps({"text": t}) for t in lines]
    face = {'messages': L(8, msgs), 'color': S('black'), 'has_glowing_text': B(0)}
    back = {'messages': L(8, [json.dumps({"text": ""})] * 4), 'color': S('black'), 'has_glowing_text': B(0)}
    return {'id': S(sign_id), 'front_text': C(face), 'back_text': C(back), 'is_waxed': B(1)}


def main():
    src = sys.argv[1]
    blocks = {}
    for fn in os.listdir(src):
        if not fn.endswith('.mca'):
            continue
        for _, _, c in nbt.region_chunks(os.path.join(src, fn)):
            X0, Z0 = c['xPos'] * 16, c['zPos'] * 16
            for sec in c.get('sections', []):
                pal, idx = nbt.section_blocks(sec)
                if not pal:
                    continue
                idx = idx if idx is not None else [0] * 4096
                for i, pi in enumerate(idx):
                    name, props = state_of(pal[pi])
                    if name in AIR:
                        continue
                    x, z, y = X0 + (i & 15), Z0 + ((i >> 4) & 15), sec['Y'] * 16 + (i >> 8)
                    if not (BOX[0][0] <= x <= BOX[0][1] and BOX[1][0] <= y <= BOX[1][1] and BOX[2][0] <= z <= BOX[2][1]):
                        continue
                    blocks[(x, y, z)] = convert(name, props)
    mn = [min(p[k] for p in blocks) for k in range(3)]
    mx = [max(p[k] for p in blocks) for k in range(3)]
    palette, pindex, out = [], {}, []
    for pos, (name, props) in sorted(blocks.items()):
        key = (name, tuple(sorted(props.items())))
        if key not in pindex:
            pindex[key] = len(palette)
            entry = {'Name': S(name)}
            if props:
                entry['Properties'] = C({k: S(str(v)) for k, v in sorted(props.items())})
            palette.append(entry)
        b = {'pos': L(3, [pos[0] - mn[0], pos[1] - mn[1], pos[2] - mn[2]]), 'state': I(pindex[key])}
        if 'sign' in name:
            lines = SIGNS.get(pos, ["", "", "", ""])
            b['nbt'] = C(sign_nbt(lines, 'minecraft:hanging_sign' if 'hanging' in name else 'minecraft:sign'))
        out.append(C(b))
    root = {
        'DataVersion': I(DATA_VERSION),
        'size': L(3, [mx[k] - mn[k] + 1 for k in range(3)]),
        'palette': L(10, [e for e in palette]),
        'blocks': L(10, [b[1] for b in out]),
        'entities': L(0, []),
    }
    raw = struct.pack('>b', 10) + w_str('') + tag_payload(10, root)
    dst = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'data', 'celeste', 'structure', 'welcome_island.nbt')
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with gzip.open(dst, 'wb') as f:
        f.write(raw)
    print(f'{len(out)} blocks, {len(palette)} states, origin {mn}, size {[mx[k] - mn[k] + 1 for k in range(3)]} -> {os.path.normpath(dst)}')
    print('signs placed:', [p for p in blocks if 'sign' in blocks[p][0]])


if __name__ == '__main__':
    main()
