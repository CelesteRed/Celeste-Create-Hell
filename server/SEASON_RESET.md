# New season world: big spawn lake, rare rivers, rare sky islands

Season 2 (December 2026) changes are summarised in `BALANCE_CHANGES.md` section 21.

## Terrain (`datapacks/CCH-Season-Terrain`)
| File | Change |
|---|---|
| `cch:spawn_lake_distance` + `minecraft:overworld/continents` + `cch:base_offset` | The world is all land, except **one deep lake at 0,0**: radius ~120 blocks with a natural shoreline, 60 deep in the middle (floor at Y 2, deep ocean biome). It's an exact circle from Lithostitched's `axis`/`sqrt` density functions, so it doesn't depend on the seed. |
| `minecraft:overworld/ridges` + `minecraft:overworld/offset` + `cch:river_*` | **Rare rivers.** Weirdness never enters the river band, except along the zero line of the very-low-frequency noise `cch:river` (roughly one river every 1000 blocks). There `cch:river_u` pulls weirdness to 0 (river valley + river biome) and `offset` cuts the ground to Y ~54, so the channel fills with sea-level water. Where `cch:river_lakes` is high the channel is up to 4× wider and ~10 blocks deeper: **small lakes** along the river. Rivers never raise terrain (`min`), so the spawn lake stays deep. Width: `river_u`'s 80 (higher = narrower). |
| `cch:base_offset` | Land sits ~6 blocks higher, so nothing but the lake and rivers is below sea level: no swamp or lowland standing water. Swamps and mangroves still generate (slime chunks, mangrove saplings), on dry ground. |
| `minecraft:noise_settings/overworld` | Vanilla surface terrain plus Skylands' sky islands above y=120. Aquifers never flood: caves are dry (deep lava stays). |
| `skylands_over_the_sea:islands/layer1..3/noise` | The low island layer is off (it would hit hills). The two high layers are rarer: about 2.4% of the sky each instead of 10%. |
| `minecraft:placed_feature/spring_water` | Water springs only generate at y 130–300, on sky-island cliffs. |
| `minecraft:placed_feature/lush_caves_clay` | Off: lush caves no longer get clay pools full of water. |
| `minecraft:placed_feature/sulfur_pool` | Sulfur Caves (Vanilla Backport) water pools cut from 256 to 32 placement tries per chunk, so potent sulfur still shows up, rarely. |

**Ocean blocks on land fixed:** biomes now follow the same land/lake shape as the terrain. Ocean biomes exist only in the spawn lake, so kelp, seagrass, shipwrecks and ocean ruins can't appear on land.

Season 2 test (same seed, ±700 pregenerated): lake radius 116–131 (mean 121), 60 deep; two rivers ~1200 blocks apart, 15–36 blocks wide and 7–11 deep, one small lake 76 wide and 17 deep; river biome present. `season-terrain-preview.png` is that test world (1 px = 2 blocks, ±700).

Season 1 test (2000×2000, every height), before the bigger lake and rivers:
- The spawn lake holds ~78,000 water blocks.
- Everything else together holds ~21,000. That's fewer than 1 block per 190 columns, almost all of it buried in caves: dripstone caves, Alex's Caves' Abyssal Chasm, the few remaining sulfur pools, and structure water like wells. Before the cave fixes it was ~25,000.
- No ocean or river biome anywhere but the lake.
- Surface fluid covered 0.18% of the area.

`ZZ-CCH-Reforged-Balance` is named so it loads after `CCH4.2` in a fresh world. Datapacks found in a new world are enabled in alphabetical order, and the fixes must load after the packs they fix.

## Other dimensions
| Dimension | How you get in | Water | Border |
|---|---|---|---|
| **Bumblezone** (`the_bumblezone:the_bumblezone`) | A **Bumble Portal Pearl** thrown at an Overworld bee nest/hive; throw another anywhere inside to leave | No sugar-water sea (sea level 0); only small sugar-water falls. Honey is the resource. | ChunkyBorder ±250 (1:4 scale = overworld ±1000) |
| **Otherside** (`deeperdarker:otherside`) | Ancient City portal lit with a Heart of the Deep, which now needs Shulker Shells + Dragon's Breath (after the Ender Dragon) | No water pools; the dimension's fluid is sculk grime | ChunkyBorder ±1000 |
| Nether, End | unchanged | — | follows the overworld border |

`season-reset.sh` adds both ChunkyBorders and pregenerates both dimensions.

Optional lock: `/function bumble_portal:lock` closes the Bumblezone (thrown pearls are returned) and `/function bumble_portal:unlock` opens it. For the Otherside, don't hand out Hearts of the Deep; there's no other way in.

## Island terrain (`datapacks/CCH-Island-Terrain`, `TERRAIN=island`)
An alternative overworld for an ocean SMP, built from `CCH-Season-Terrain` by `tools/gen_island_terrain.py` (edit the generator, not the JSON).
- **Islands 500–1000 blocks wide**, one per 2200-block cell (Lithostitched `cellular`), at least ~1500 blocks between island centres, so there is wide ocean between them. Coastlines use the Continents mod's `island_noise`. About 9–10% of the world is land.
- **Spawn island** about **600–800 blocks wide** (radius ~315 plus coastline noise) around 0,0, with the spawn lake in the middle: **radius ~50, about 20 deep** (floor ~Y 40).
- **Spawn lake and rivers are river biomes, never ocean.** The lake is dug through `offset` (not continentalness) and `ridges` is pulled to 0 over it, so a later Salty Sea install sees it as fresh water. Only the sea between islands is an ocean biome.
- **Spawn island climates:** each quadrant gets its own climate (temperature/vegetation pulled toward a corner value, 40% of the normal noise kept so each corner still mixes): **NW cold** (snowy plains, snowy taiga, taiga), **NE temperate** (taiga, birch, forest), **SW jungle** (bamboo jungle, dark forest, jungle), **SE hot** (desert, savanna, plains). Full strength 150+ blocks from the axes; fades back to normal climate 500–800 blocks from 0,0.
- **Sky islands:** about **0.14% of the sky** (Skylands layers 2 and 3 at threshold −0.97). Was 1.41% at −0.75 and 2.7% at −0.65 (measured over ±1500). Above y 120 the climate is read as inland land with a faster climate noise, so sky islands get land biomes (taiga, plains, forest, grove, savanna, snowy, flower forest...). Before, every sky island over the sea was an ocean biome: bare grass or snow, no trees.
- **Ocean monuments:** 1/10 as many. AmpXtreme sets their spacing to 16 chunks (4× vanilla); the pack keeps that and adds `frequency 0.1` (`structure_set/ocean_monuments`). Same seed, ±1000: 40 → 3.
- **Lakes:** one in the middle of every island plus scattered inland lakes (radius 28–64), kept at least ~110 blocks from the coast.
- **Rivers** about 2.2× as often as the season terrain (1–2 per island), **5–10 deep** (median 4, 90% under 10 including the banks).
- **World spawn:** vanilla puts it on a steep hill. After the reset run `setworldspawn` on flat dry ground by the lake shore (seed `CelesteCreateHellSeason`: `setworldspawn 98 83 -32`, flat grass ~100 blocks east of the lake; the lake sits in a valley with hills up to Y 125); the welcome island drops players there.
- `tools/island_layout.py <seed>` prints the island centres inside the border and draws a quick map, without starting a server.
- `season-reset.sh` keeps only one terrain pack: `TERRAIN=season` (default) or `TERRAIN=island`.
- Test (same seed, ±1000, December 13 evening): spawn lake water out to r ≈ 52 (connected area 8,579 columns), 20–22 deep in the middle, river biome; quadrant biomes as listed above; sky islands 1.19% of columns; 3 monuments. The live reset (23:25) gave the same numbers (6 monuments within ±1500). Live reset December 14 01:00 with sky threshold −0.97: sky islands 0.14% of ±1500 (was 1.41%); everything else unchanged.
- Earlier test (same seed, ±420 pregenerated, after the spawn-island shrink): spawn island 674–763 wide across 8 directions; spawn lake median 31 deep (floor Y 26–31), every lake column a `minecraft:river` biome; no ocean-biome water anywhere on the island (river water 6,075 columns, other fresh pools 2,031). Hybrid Aquatic's `deep_coral_reef` (no `#c:is_ocean` tag) shows up in the sea, so Salty Sea must list it by name.

## Ores (`datapacks/CCH-Ores` + `config/reducedores-common.toml`)
AmpXtreme (for the 2096-tall world) spreads vanilla ore over the full height; `CCH-Ores` restores the vanilla heights and adds a thin diamond band (Y 0–16). Gold is rare in the overworld and common in the Nether (`BALANCE_CHANGES.md` §22). Reduced Ores: 0.7× size, 0.5× frequency; coal, copper and Nether gold excluded. Copy `server/config/reducedores-common.toml` to the server's `config/`.

## Border
- `season-reset.sh` sets the border to `BORDER` (default **10000**, ±5000) and pregenerates `PREGEN` (default ±1000) around 0,0.
- Live island world (December 14): border widened to **20000** (±10000) with `worldborder set 20000`, and the whole border pregenerated with Chunky (`chunky radius 10000`). The ±1500 overworld was 284 MB, so ±10000 is roughly 12–13 GB, plus BlueMap tiles. Chunky's `continueOnRestart` is on, so a restart resumes the task.
- Season 1 opened at 200 and grew to 2000 with `/worldborder set 2000 604800`; run `BORDER=200 ...` to do that again.

## What `season-reset.sh` does on wings1
Everything is staged in `/home/celeste/` (`season-reset.sh`, `season-datapacks.tar`, `season-staging/` with the Bumblezone and Deeper and Darker jars and the tuned Bumblezone config). Nothing touches the live world until the script runs.
1. Stops the server through Wings.
2. Moves the old world to `/home/celeste/backups/` (not deleted).
3. Creates `world/datapacks/` with all datapacks from this folder, and copies the old `world/serverconfig/` (claims settings).
4. Deletes the files listed in `$STAGING/remove.txt` (paths relative to the server folder, globs allowed), then installs the staged mods and config (`STAGING` defaults to `/home/celeste/season-staging`).
5. Starts the server and carries over the old world's gamerules:
   - `waterSourceConversion false`
   - `playersSleepingPercentage 30`
   - `spawnRadius 0`
   - `spawnChunkRadius 0`
   - `doSeasonCycle true`
6. Sets the border (`BORDER`) at 0,0 and pregenerates ±`PREGEN` with Chunky (±1000 takes about 7–15 minutes).
7. Adds the Bumblezone (±250) and Otherside (±1000) ChunkyBorders and pregenerates both. That takes about 3 minutes at 70–100 chunks/s.

Run it: `sudo BORDER=10000 PREGEN=1500 STAGING=/home/celeste/season-staging-<date> bash /home/celeste/season-reset.sh`. Push the matching pack version first, so players' clients get the same mods.
