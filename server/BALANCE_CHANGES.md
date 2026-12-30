# Celeste Create Hell: balance changes (2026-11-23)

Your original "hellish" setup is still in place and unchanged:
- `config/create-server.toml`: water wheel 2 SU, steam engine 512 SU, shafts 4 SU, cogwheels 6 SU, minimum 16 windmill sails, and so on.
- `CCH4.2`, `CAR3.0`, `CGunsmithCCHRebalance`, `LetsDoVineryRebalanced`, `NoMoreTemplateCrafting`, `QuickFixes`.
- `reducedores` (ores half size, half as often) and `reducedloot` (70% loot chance).

New datapack `world/datapacks/CCH-Reforged-Balance` loads after all of them. Each change below lists the old value and the new value.

## 1. Repairs to your existing datapacks
These recipes were silently failing to load on 1.21.1. Each one was already broken before today; the server logged the errors on every start.

| Recipe | Problem | Fix |
|---|---|---|
| CCH4.2 `create:large_cogwheel`, `large_cogwheel_from_little` | Old result format (`"item"` instead of `"id"`). The expensive 8-plank recipes never loaded, so large cogwheels had **no recipe at all**. | Same recipes (shaft or cogwheel + 8 planks), 1.21.1 format |
| LetsDoVineryRebalanced: apple wine, solaris wine, stal wine | Typo: `minecraft:golden_apples` (the item is `golden_apple`) | Typo fixed; recipes unchanged otherwise |
| CGunsmithCCHRebalance: rocket | One deploying step had 4 TNT, but deployers take 1 item per step | 4 deploying steps with 1 TNT each (same total cost) |
| NoMoreTemplateCrafting: 19 smithing template recipes | Old key format | Same recipes (bedrock = still uncraftable in survival), 1.21.1 format |

## 2. Power sources from the new mods, scaled to CCH's power levels
CCH halves the steam engine (1024 → 512) and makes water wheels nearly useless. The new mods' engines were still at full Create strength, which would let players skip the steam stage.

| Mod | Source | Before | After |
|---|---|---|---|
| Create: Diesel Generators | Diesel engine (normal / modular / huge) | 6144 / 8192 / 16384 SU | **1536 / 2048 / 4096** |
| | Biodiesel and gasoline engines | 4096 / 6144 / 12288 | **1024 / 1536 / 3072** |
| | Ethanol engines | 2048 / 3072 / 6144 | **512 / 768 / 1536** |
| | Plant oil engines | 2048 / 2560 / 4096 | **512 / 640 / 1024** |
| Create: Dreams n' Desires | Stirling engine | 1024 SU | **512** (same as the steam engine) |
| | Cog crank / large cog crank | 8 SU | **6** (same as the hand crank) |
| Create: Connected | Crank wheel / large crank wheel | 8 SU | **6** |

Diesel stays the strongest power source, since it needs a full oil drilling, distilling and fuel chain, but no longer at four times a steam engine. (Datapack: `data/createdieselgenerators/createdieselgenerators/fuel_type/*.json`)

## 3. Closing stress loopholes
CCH charges for every shaft (4), cogwheel (6), gearbox (1) and gearshift (4). The new mods added versions of these parts that cost 0 stress, so players could route power through them to avoid CCH's costs.

| Mod | Part | Before | After |
|---|---|---|---|
| Create: Connected | Brass gearbox, six-way gearbox | 0 | **1** (same as gearbox) |
| | Parallel gearbox, encased chain cogwheel | 0 | **2** (same as encased chain drive) |
| | Inverted gearshift | 0 | **4** (same as gearshift) |
| | Shear pin | 0 | **4** (same as shaft) |
| Create: Dreams n' Desires | Omni gearbox | 0 | **1** |
| | Inverse gearshift | 0 | **4** |
| | Omni speed controller | 0 | **8** (same as rotation speed controller) |

## 4. Making cheap, overpowered items cost more
| Mod | Setting | Before | After | Why |
|---|---|---|---|---|
| Create Cobblestone | Output per second per RPM | 2.5 | **0.1** | At 256 RPM it made 640 stone per second for free, which ended the need for drills and quarries. Now about 26 per second at 256 RPM. |
| | Stress per RPM | 8 | **16** | A real power cost |
| Create: Enchantment Industry | Enchanted book printing cost | ×1 | **×3** | Copying max-level books was the cheapest way to get every enchant |
| | Super enchanting / super forging cost | ×1 | **×2** | Going past max enchantment levels should be an endgame project |
| | Ignore enchantment compatibility | true | **false** | Stops "god gear" with normally incompatible enchantments (all protections together, Mending + Infinity, and so on) |
| | XP from deployer kills | ×1 | **×0.5** | Automatic mob-grinder XP was too fast |

## 5. Mod changes on the server
- **Kept (so cannons, radars and radios in the world don't disappear):** Create Big Cannons, Ritchie's Projectile Lib, CBC Equally Opposite, Create Radars, Simple Radio (+ Lexiconfig), Create Aeronautics Compat. These are now in the client pack too, so players can join.
- **Kept server-only:** Anti-Xray, Reduced Ores, Reduced Loot, Xaero's Map Server Utils, Custom Player Models.
- **Removed:** Fast Noise (crashes with Anti-Xray), duplicate Sable/Aeronautics/etc. jars left over from this morning's update attempt, Sound Physics (client-only), the old Miku Plushie (replaced by the new Miku Plushies; old plushie blocks placed in the world are gone), Vivecraft Compat and VR Swing Sprint (Modrinth lists them as client-only), Distant Horizons (it's disabled in the client pack too).

## Backups
- Full server backup from before any change: `/home/celeste/backups/cch-before-update-2026-11-23.tar.zst` on wings1 (world, mods, configs; 7.5 GB).
- The old mods folder: `/home/celeste/backups/old-mods-2026-11-23/`.

To undo a balance change, edit `world/datapacks/CCH-Reforged-Balance` or the named config file, then run `/reload` (datapacks) or restart (configs).

## 6. Finite water (season change, 2026-11-23)
Flowing Fluids was already on, so water was finite *except* in Ocean, River and Swamp biomes, which acted as infinite sources and refilled instantly. Rivers also ran water wheels for free with no flow.

| Setting (`config/flowing_fluids.json`) | Before | After | Effect |
|---|---|---|---|
| `oceanRiverSwampRefillChance` | 1.0 | **0.0** | Oceans, rivers and swamps no longer refill themselves. Water you take is gone; only rain refills it, slowly (`rainRefillChance` stays 0.01). |
| `infiniteWaterBiomeDrainSurfaceChance` | 0.5 | **1.0** | Taking water from those biomes always lowers the water level |
| `infiniteWaterBiomeNonConsumeChance` | 0.0 | 0.0 | (unchanged: taking water always uses it up) |
| `create_waterWheelMode` | REQUIRE_FLOW_OR_RIVER | **REQUIRE_FLOW** | Water wheels need actually flowing water everywhere; no free river power |
| `create_infinitePipes` | false | false | (unchanged: Create pipes move water, they don't create it) |

Also set on the world: `/gamerule waterSourceConversion false`, so vanilla's "two sources make a third" is off too (`lavaSourceConversion` was already false).

Create's own settings were already finite and are unchanged: hose pulleys never treat a lake as infinite (`hosePulleyBlockThreshold = -1`), and `bottomlessFluidMode = DENY_ALL`.

Note: a huge pump setup draining an ocean will lag the server while the water moves. This is a known Flowing Fluids limitation.

## 7. Removed Create Dupe Fix (server-only)
It calls `Thread.getStackTrace()` every time any block checks whether it can survive (flowers, grass, torches, ...). That made world generation crawl at under 1 chunk per second, and it slows every block update on the live server. Removed from the server and the pack.

## 8. New dimensions: The Bumblezone and the Otherside (pack 1.0.9)
Added from Modrinth (client and server): **The Bumblezone** 7.20.0 (needs Resourceful Lib, already in the pack) and **Deeper and Darker** 1.4.1 (adds the Otherside dimension).

Checked and not added:
- **Twilight Forest:** not on Modrinth for 1.21.1; only an unofficial port is.
- **The Undergarden:** its caves are flooded with normal water up to y=32.
- **The Aether:** fits, but kept to two dimensions for now.

### Bumblezone: `datapacks/Bumblezone-Factory-Balance` (standalone, publishable)
The full table is in that folder's README. In short:

| What | Before | After |
|---|---|---|
| Entering and leaving | Ender Pearl at any bee nest/hive; fall out of the world to leave | Only with a **Bumble Portal Pearl** (see below) |
| Super Candle | Crafting table | **Heated compacting**: 2 carvable wax + string + 250 mB honey |
| Incense Candle | Super Candle + Royal Jelly + ≤5 potions, effects ≤ level V; or crafted straight from string + wax | Super Candle + Royal Jelly + **Precision Mechanism** + ≤**3** potions, effects ≤ level **II**; the string + wax recipe is removed |
| Incense Candle Resistance cap | Resistance V | Resistance II |
| Bee Queen Royal Jelly trades | Nether Stars, Totems, Enchanted Golden Apples, Dragon Egg/Head/Breath, End Crystals, Beacons | Golden Apples, XP bottles, Golden Carrots, Glow Ink, Name Tags, Ender Chests, Turtle Eggs, 2 Sculk Catalysts |
| Pollinated Field suspicious blocks | 3.4% Enchanted Golden Apple | Golden Apple |

Config `config/the_bumblezone/general.toml` (in the pack, so clients match):

| Setting | Before | After | Effect |
|---|---|---|---|
| `crystallineFlowerExtraTierCost` | 0 | **1** | Every enchantment costs one more Crystalline Flower tier |
| `crystallineFlowerEnchantingPowerAllowedPerTier` | 8 | **6** | High-level and rare enchantments show up only at higher flower tiers |

### Otherside: Heart of the Deep needs the End (`ZZ-CCH-Reforged-Balance`)

| What | Before | After |
|---|---|---|
| Warden drop | Always drops a Heart of the Deep | **No longer drops it** (`deeperdarker:loot_modifiers/warden_heart_from_warden` gets a 0% condition). It still drops 1–3 Warden Carapace. |
| Heart of the Deep | Warden drop only | **Create Mechanical Crafting** (`cch:deeperdarker/heart_of_the_deep`): 1 Warden Carapace + 2 **Shulker Shells** + 1 **Dragon's Breath** + 6 Echo Shards |

The Heart is the only thing that lights the Otherside portal, and that portal only exists inside Ancient Cities. Shulker Shells come from End Cities, which you can only reach through the gateway that opens after the Ender Dragon dies. Dragon's Breath comes from the dragon fight.

### Water stays rare in both (`datapacks/CCH-Season-Terrain`)

| File | Before | After |
|---|---|---|
| `the_bumblezone:worldgen/noise_settings/bz_noise_settings` | `sea_level` 40, `default_fluid` sugar water | `sea_level` **0**, `default_fluid` **air** |
| `deeperdarker:worldgen/placed_feature/blooming_pool` | 2 water pools per layer per chunk (Blooming Caverns) | **0** |
| `deeperdarker:worldgen/placed_feature/blooming_water_edge` | 13 waterlogged patches per chunk | **0** |

Why `sea_level` 0 in the Bumblezone: its cave feature hardcodes sugar water below sea level. Sugar water is in the `#minecraft:water` tag, so it hydrates farmland, splashes in Create fans and counts as water everywhere. The Bumblezone's own honey (honey blocks, honey crystals, small honey fluid pools, brood) is untouched and is the dimension's resource.

Create can't create fluid from Bumblezone fluids either. Bumblezone adds them to Create's "bottomless" tag, but Create's `bottomlessFluidMode = DENY_ALL` ignores that tag.

### Borders (ChunkyBorder, saved in `config/chunkyborder/borders.json`)
The overworld border also applies to every other dimension at the same size, and vanilla can't save a separate border per dimension. So the dimensions get extra ChunkyBorder limits:

| Dimension | Border | Why |
|---|---|---|
| Bumblezone | square ±250 around 0,0 | Bumblezone is 1:4 scale, so this matches the overworld's ±1000 |
| Otherside | square ±1000 around 0,0 | 1:1 scale; it also grows with the overworld border from 200 |

Server operators bypass ChunkyBorder (permission `chunkyborder.bypass.move`). Tested: a normal player who walks or teleports past ±250 in the Bumblezone or ±1000 in the Otherside is put back just inside.

## 9. Bumble Portal Pearl and "sugar water is not water" (pack 1.0.11, released as 8.0.0)

### Getting in and out of the Bumblezone
| What | Before (1.0.9) | After |
|---|---|---|
| Entering | Ender Pearl at a hive sitting on Brass Casing | **Bumble Portal Pearl** thrown at any Overworld bee nest or beehive. Normal pearls do nothing special. |
| Leaving | Fall out of the bottom or top of the dimension | **Bumble Portal Pearl** thrown anywhere in the Bumblezone. You land on the Overworld surface at ×4, inside the world border. |
| Bumble Portal Pearl recipe | — | Create sequenced assembly: beehive or bee nest → deploy Ender Pearl → fill 500 mB honey → deploy Brass Ingot → press = **2 pearls** (one round trip) |
| `config/the_bumblezone/dimension.toml` `enableEntranceTeleportation` | true | **false** |
| `config/the_bumblezone/dimension.toml` `enableExitTeleportation` | true | **false** |

How it works: the datapack watches for thrown ender pearls carrying `custom_data {bumble_portal:1b}`. When one lands, vanilla has already moved the thrower to the impact point. The datapack then checks for a hive within 1 block (Overworld) or that the thrower is in the Bumblezone, and moves them with `spreadplayers`, which only picks safe floors. If no safe spot is found, the pearl is returned.

The Brass Casing requirement from 1.0.9 is gone; brass is now part of the pearl recipe instead.

Tested on the local server:
- A normal pearl on a hive does nothing.
- A Bumble pearl on a beehive or bee nest enters.
- A Bumble pearl thrown in the Bumblezone exits at ×4.
- With a 200-wide Overworld border, exiting from Bumblezone x=200 landed at x=81 (clamped inside the border).
- A Bumble pearl on plain ground is just a normal pearl.
- While locked, the pearl is returned.

### Sugar water is never water
| Where | Before | After |
|---|---|---|
| `#minecraft:water` | Included sugar water (Bumblezone adds it): it hydrated farmland, counted in Create recipes that take water, and made cobblestone or obsidian with lava in Create pipes | Removed (NeoForge tag `remove`, in `Bumblezone-Factory-Balance`) |
| `#create:fan_processing_catalysts/splashing` | Sugar water washed items in fans | Removed |
| `#create:bottomless/allow` | Sugar water and honey listed | Removed (Create's `DENY_ALL` already ignored it) |
| Create water wheels | Spin for any flowing fluid except lava, including sugar water | Sugar water gives no flow. New server-only mod **Celeste Server Fixes** (`server-fixes/`): a mixin on `WaterWheelBlockEntity.getFlowVectorAtPosition`, plus Flowing Fluids' flow memory, for fluids in `#celeste:not_water` |

Tested in-game:
- `#minecraft:water` and the fan-splashing tag now match water but not sugar water.
- With Flowing Fluids switched off for the test, a wheel next to flowing water spun at 8 RPM while the same wheel next to flowing sugar water stayed at 0. Flowing Fluids was turned back on and its config is unchanged.

Side effect: you can't fish in sugar water.

## 10. Fan washing uses up water; no waterlogged catalysts; dripstone and faucets (Celeste Server Fixes 1.1.0)
All of this is in the server-only mod **Celeste Server Fixes** (`server-fixes/`); players don't need it. Settings are in `config/celeste_server_fixes.json` (restart to apply).

| What | Before | After |
|---|---|---|
| Waterlogged blocks as fan washing catalysts | A waterlogged block (slab, iron bars, trapdoor...), kelp, seagrass or a bubble column in a fan current washed items forever without using water | **Doesn't count.** Only a real water block washes. Other fluids held inside blocks don't count either. |
| Water in a running fan's air current | Never used up | **Evaporates.** `fanWaterLifetimeSeconds` = **300**: a full water block in the current loses 1/8 every 37.5 s and is gone after 5 minutes of the fan blowing on it. A pool loses water at each block the current passes through, and Flowing Fluids levels the rest out. |
| Create Connected *Fan Splashing Catalyst* | Filled once (1 bucket), washed forever | After 300 s in a running current it turns back into an **Empty Fan Catalyst**; refill it with a bucket or a spout. |
| Dreams & Desires *Splashing Sail* | Crafted once (1 water bucket per sail), washed forever | After 300 s in a running current it turns back into a **Sail Frame**. |
| Dripstone filling a cauldron | Never used up the water or lava above it: infinite water and lava | **Uses up the source.** Water: each drip has a 1 in 3 chance to remove the source (on average one source per full cauldron, the same as a bucket). Lava: every fill removes the source. `dripstoneConsumesSource` turns this off. |

How long washing takes for reference: this pack's Create config has `fanProcessingTime = 1500` (75 s per item group), so one water block washes about 4 groups before it's gone.

Faucets: Supplementaries' Faucet and Let's Do Bakery's kitchen-sink faucet (both could make infinite water) were in the old Fabric pack. **Neither mod is in this pack.** I also searched every server and pack mod for faucet, tap, sink or spigot blocks and found none.

Tested on the local server:
- Fan with a water block in front: the water dropped one level per step and was gone at the configured time.
- A blaze downstream of real water took splashing damage and died in 6 s. A blaze downstream of waterlogged iron bars took none.
- Dripstone under an enclosed water source filled a cauldron, and the source was used up within the first few drips (random 1-in-3).

## 11. Removed Figura, Cosmetica and Emotecraft (8.0.0)
These are being replaced by our own mod, Cosmiq.

| Removed | Where it was | Also removed |
|---|---|---|
| Figura | client only | — |
| Cosmetica | client only | `config/cosmetica/` |
| Emotecraft | client + server | Emote Tweaks (needs Emotecraft), the `emotes/` folder (31 emotes), `config/emotecraft*.json`, the stale `config/pop_up_emotes-*.toml` |

Players' installs drop these on their next launch, because unsup removes files that left the pack. The server jars are in `/home/celeste/backups/removed-emotecraft-2026-11-24_0309/`; the server stops loading them at its next restart.

## 12. Tough As Nails temperatures in the new dimensions
Tough As Nails sets each biome's temperature from its tags. A biome with no tag falls back to the biome's base temperature, and both new dimensions fell back badly:

| Dimension | Base temperature | Before | After (`ZZ-CCH-Reforged-Balance`) |
|---|---|---|---|
| Bumblezone (all 9 biomes, `#the_bumblezone:the_bumblezone`) | 1.85 | **Hot**: players overheat | **Warm** (`toughasnails:warm_biomes`): a warm hive, not dangerous alone |
| Otherside (Overcast Columns 0.6, Echoing Forest 0.3, Deeplands −0.5, Blooming Caverns −0.3) | mostly below 0.15 | **Icy** in Deeplands and Blooming Caverns: players freeze | **Cold** (`toughasnails:cold_biomes`), the same as vanilla's Deep Dark |

Checked on the local server with `execute if biome`: Bumblezone biomes are warm and not hot, and Otherside biomes are cold.

## 13. Origins (ported from the Fabric Celeste Create Hell)
The old Fabric pack ran Apace's Origins 1.10 (1.20.1) with six add-ons. Apace's Origins has no NeoForge 1.21.1 build, and the unofficial "Origins (Forge)" port stopped before 1.21. So the port uses **Overgrown's Origins** + **Overgrown's Apoli**. It's a NeoForge 1.21.1 reimplementation that reads the same `origins:` data-pack format, so old origin packs load unchanged.

| Old add-on (Fabric 1.20.1) | Status in 8.0.0 | How |
|---|---|---|
| Origins (base) | ✅ Ported | Overgrown's Origins. The old roster was Arachnid, Avian, Blazeborn, Elytrian, Feline, Merling and Shulk, with Human, Enderian and Phantom turned off (`ZZ-CCH-Origins` keeps it that way) |
| Origins: Classes (14 classes) | ✅ Ported | Overgrown's Origins: Classes: the same 14 classes with the same ids (`origins-classes:*`), as a second layer |
| Mob Origins (11 mob origins) | ⚠️ Partly | The mod is Fabric 1.20.x only with ~30 Java power types, so it can't be ported as-is. Overgrown's ships **Buzzborne** (bee) and **Slimekin** (slime), which cover Mob Origins' Bee and Slime |
| Origins: Rockeater | ❌ Removed (14) | Ported at first, then removed on request; Pehkui went with it |
| Origins: Dietary Delights | ✅ Ported | Its 1.21.x data pack (CC0), in `datapacks/`: modded foods count for carnivore/vegetarian diets |
| Create: Origins | ✅ Ported (data part) | `ZZ-CCH-Origins`: Merling's swim bonus is off while wearing diving boots; only **full netherite** diving gear protects Blazeborn and Enderian from water |
| Origins: Sapling | ❌ Not included | The 1.20 data pack loads, but 5 of its powers need the Apugli add-on (regeneration field, bee immunity, sounds) and its block/entity tags and function use pre-1.21 folder names. It's All Rights Reserved, so we can't ship a fixed copy |

Power tweaks carried over from the old `origins_server.json` (in `ZZ-CCH-Origins`):

| Origin | Removed power |
|---|---|
| Feline | Nine Lives |
| Shulk | Shulker Inventory, Strong Arms, Strong Arms break speed |
| Arachnid | Carnivore, Fragile |
| Blazeborn | Nether Spawn |

Tested on the local server:
- 29 origins and 2 layers loaded (12 base origins, 14 classes, Rockeater, plus the inactive Sapling test); the live server loads 28 without Sapling.
- `/origin set` worked on both layers, and Feline has no Nine Lives while Fall Immunity still applies.
- Rockeater shrinks the player to half height through Pehkui, and switching to another origin resets the size.
- Shulk has no Shulker Inventory and keeps Natural Armor.

Choosing an origin: Overgrown's Origins opens the origin and class screens for players who have none yet (not checked by eye in the test). Operators can use `/origin gui <player>` to reopen them, or `/origin set <player> <layer> <origin>`.

## 14. Classes come with defects: specialize and trade
Every class is still good at its own trade, but now it's **bad at everyone else's**. Each class carries the "outsider" defect of the other 12 classes, so a Miner chops wood badly, a Farmer mines slowly, and so on. Players have to specialize and trade with other classes to get things done. The defects appear in each class's power list on the class selection screen.

| Trade | Defect for everyone who is **not** this class | Power |
|---|---|---|
| Miner | **Unpracticed Miner**: breaks pickaxe blocks (stone, ores…) 50% slower | `cch:outsider/miner` |
| Lumberjack | **Clumsy with an Axe**: chops logs 50% slower; a log crafts into 2 planks (normally 4) | `cch:outsider/lumberjack` |
| Farmer | **Black Thumb**: bone meal does nothing on crops; wheat, carrots, potatoes and beetroots never drop bonus items (no Fortune, no random extras) | `cch:outsider/farmer` |
| Rancher | **No Way with Livestock**: can't breed cows, mooshrooms, sheep, pigs, chickens, rabbits or goats | `cch:outsider/rancher` |
| Beastmaster | **Wild Things Distrust You**: can't tame or break in wolves, cats, parrots, horses, donkeys, mules or llamas | `cch:outsider/beastmaster` |
| Blacksmith | **Amateur Smith**: anvil repairs need 50% more material; combining items repairs less | `cch:outsider/blacksmith` |
| Cook | **Bland Cooking**: food fills you up 30% less (saturation) | `cch:outsider/cook` |
| Cleric | **Untrained Alchemist**: can't use brewing stands; enchanting tables roll weaker (−5 enchantability) | `cch:outsider/cleric` |
| Merchant | **Poor Haggler**: Wandering Traders won't trade with you | `cch:outsider/merchant` |
| Archer | **Shaky Aim**: projectiles spread three times as much | `cch:outsider/archer` |
| Warrior | **Untrained Fighter**: 15% less melee damage | `cch:outsider/warrior` |
| Explorer | **Out of Shape**: sprinting makes you 50% hungrier | `cch:outsider/explorer` |
| Rogue | **Conspicuous**: mobs notice you from 25% farther away | `cch:outsider/rogue` |

Also changed:
- **Nitwit is gone** from the class list. It had no perks, so with these defects it would only be a trap.
- **Villager trading is untouched.** Only Wandering Traders are Merchant-only.
- **Create machines aren't affected.** Drills, saws, harvesters and deployers don't have a class, so automation works the same for everyone. Building a factory is the shared way around the defects.

Tuning lives in `datapacks/ZZ-CCH-Origins/data/cch/powers/outsider/*.json`. Change a number and run `/reload`.

Tested on the local server:
- All 234 powers and 27 origins loaded with no errors.
- On a test player, a Miner gets every outsider defect except the Miner one, and a Farmer has the Miner defect but not the Farmer one.
- Attack damage drops by 15% for non-Warriors.

## 15. Classes, round 2: 8 classes, food quality, amateur potions
Removed classes: **Beastmaster, Warrior, Explorer, Rogue, Merchant**, along with their perks and defects. Everyone can tame and ride animals again, deals normal melee damage, sprints normally, and can trade with Wandering Traders.

**Classes now:** Blacksmith, Cleric, Cook, Farmer, Rancher, Miner, Archer, Lumberjack. Each carries the defects of the other seven.

### Cook: food quality and ownership
Every food item carries a quality, and it applies to **whoever eats it** (the `cch:food_quality` power, which every class has):

| Food | Hunger and saturation when eaten | How it's marked |
|---|---|---|
| **Cooked by a Cook** | 100% | Gold "Cooked by a Cook" lore line |
| **Factory-made** (Create) | 75% (was 85%) | Gray "Factory-made" lore line |
| Everything else (made by a non-Cook, raw, found) | 50% (was 70%) | none |

How food becomes "Cooked by a Cook":
- **Crafting**: a Cook crafts it (crafting grid).
- **Furnace / Smoker / Blast Furnace**: the station belongs to the **last player who opened it**. If that's a Cook, everything it smelts is Cook food. That covers a Cook loading it by hand, and also a hopper-fed station that a Cook opened last.
- **Campfire**: the **last player who put food on it** decides.

"Factory-made" food comes from Create: basin mixing and compacting, presses, deployers, spouts, sequenced assembly (all Create processing recipes), encased-fan smoking and blasting, and Mechanical Crafters.

Marked food only stacks with food that has the same mark. The mark is stored in `custom_data.cch_food` (`cook` / `machine`).

### Cleric: amateur potions
Everyone can use brewing stands. A brewing stand belongs to the **last player who opened it**. If that's not a Cleric, the potions it brews come out **Amateur**: every effect at level I, half the normal duration, named "Potion of … (Amateur)". They have no base potion, so they can't be upgraded with glowstone or redstone. Clerics brew normal potions, and their own perk still extends them. Non-Clerics also keep the −5 enchantability defect.

### Archer
Non-Archers: projectiles spread 3× as much (as before), plus every bow shot costs 2 extra durability.

All of this is server-side: the food marks, potion weakening and station ownership are in **Celeste Server Fixes 1.2.0**, and the class powers are in `ZZ-CCH-Origins`.

Tested on the local server:
- A Cook-owned furnace gave "Cooked by a Cook" cooked beef; a furnace with no Cook owner gave plain cooked beef.
- A Cook-loaded campfire dropped stamped cooked chicken.
- Fan-smoked beef on a depot came out "Factory-made".
- A non-Cleric brewing stand turned awkward potion + sugar into "Potion of Swiftness (Amateur)" (Speed I, 1:30 instead of 3:00). A Cleric's stand made a normal Potion of Swiftness.

## 16. Pack 8.0.1: mod cleanup and fixes
| Change | Why |
|---|---|
| Removed Figura, Cosmetica, Emotecraft, Emote Tweaks (and Emote Tweaks' bundled Zigy's Multiloader Utils) | Replaced by Cosmiq. Celeste Early Fixes 1.0.6 now deletes these jars from players' mods folders before the game loads, because unsup only removes files it installed itself (so .mrpack imports kept them, and Emote Tweaks blocked joining). |
| Removed Default Server Listings + Matthiesen Core | Replaced by a `servers.dat` in the .mrpack with Survival (`hell.skull.wtf`) and Creative (`create.skull.wtf`). It's only written on first install, so a player's own list is never touched. |
| Added Ksyxis | Faster singleplayer world loading (skips spawn-chunk loading). |
| Pehkui kept | Slimekin's split power resizes the player with it (it was briefly removed with Rockeater). |
| Create Dupe Fix back on both servers (server-only) | Prevents Create duplication glitches. The world is already pregenerated, so its slow world generation no longer matters. |
| Celeste Server Fixes 1.2.1 | Fixes a server crash: Flowing Fluids tried to drain water from Alex's Caves sulfur buds, which claim to hold water but have no water slot. |
| Aeronautics Camera Sync config shipped already reset | No "Config Reset" pop-up on first launch. |
| Removed Draggable Lists | Broke clicking in the server list: clicking a server selected the one below it. Early Fixes 1.0.6 deletes it from players' installs. |
| Main menu (FancyMenu 3.9.1) | Join Server button lines up exactly with the vanilla buttons. |

## 17. Enchanting rework (Penchant), harder Create Enchantment Industry, Hands-On Delight, food spoilage
New mods (client + server): **Penchant** 0.3.7, **Hands-On Delight** 1.8.0 (+ **Diegesis** library), **Spoiled** 6.3.0. Server-side rules are in **Celeste Server Fixes 1.3.0**.

### Penchant: enchantments level up through use
Every enchantment starts at **level I** and levels up as you use the item (mining, fighting, taking hits). Hold Left Ctrl to see the progress bars. Penchant modules that are on (built-in data packs):

| Module | Effect |
|---|---|
| Table Rework | Pick individual enchantments at the table; each costs XP, needs enough bookshelves, and 1 lapis. Rare ones unlock by putting enchanted books in nearby chiseled bookshelves. A grindstone near the table moves enchantments off items onto books. |
| Bookshelf Placement | Chiseled bookshelves and lecterns count; shelves can sit anywhere in a 7×4×7 area around the table. |
| Durability Rework | **Mending no longer works.** Unbreaking goes to V, and V makes the item unbreakable. |
| Loot Rework | Common / Uncommon / Rare / Unique enchantment tiers with fixed sources (for example Silk Touch and Fortune only from mineshaft/dungeon loot). |
| Guaranteed Drops | Penchant default. |
| **No Anvil Books** | **Off.** It blocks books on everything; we use our own rule instead (below). |

**Enchanted books only go onto armor.** In an anvil, an enchanted book can be applied to armor (and combined with other books) but not to tools or weapons. Those get their enchantments from the table and level them up by use.

### Create Enchantment Industry: no bypasses
| Setting / behaviour | Before | After |
|---|---|---|
| Blaze Forger "apply book" onto tools/weapons | allowed | **blocked** (armor still allowed), same rule as the anvil |
| Printer copying enchanted books (`enableEnchantedBookPrinting`) | on | **off** (would duplicate rare loot-only books) |
| Book printing cost (`printingEnchantedBookCostMultiplier`) | 3.0 | 6.0 |
| Blaze Enchanter max level (`blazeEnchanterMaxEnchantLevel` / `MaxSuperEnchantLevel`) | 30 / 60 | **15 / 30** |
| Going past max enchantment level (`blazeEnchanterMaxLevelExtension`, `blazeForgerMaxLevelExtension`) | +1 | **0** |
| Blaze Enchanter XP cost (normal / super / direct / template) | ×1 / ×2 / ×1 / ×1 | **×3 / ×6 / ×3 / ×3** |
| Classic Blaze Enchanter cost coefficients | 1.0 / 1.0 | **3.0 / 3.0** |
| Blaze Forger XP cost (normal / super / merge / apply / extract) | ×1 / ×2 / ×1 / ×1 / ×1 | **×2 / ×4 / ×2 / ×2 / ×2** |
| Deployers repairing items with XP (`deployerMendItem`) | on | **off** (mending is gone with Penchant) |

### Hands-On Delight: cooking is a skill
Farmer's Delight stations open in the world: you stir the pot and chop on the board yourself. Stirring well earns stars, and each star adds servings.
- **A failed dish gives nothing.** If the stirring earns **zero stars**, the ingredients are used up and no meal comes out (normally you'd still get one serving).
- **Cook quality:** meals a **Cook** serves out of a Hands-On cooking pot are "Cooked by a Cook" (100% hunger). Everyone else's are plain (50%), and Create-made food is 75%. So Cook food stays the best food in the game.

### Spoiled: food rots after 7 days
| Setting (`config/spoiled-common.toml`) | Before | After |
|---|---|---|
| `spoilEverything` | false (vanilla food only) | **true**: all food, including modded |
| `spoilRate` × `defaultSpoilTime` | 30 s × 40 = 20 minutes | **6048 s × 100 = 604,800 s = 7 days** |
| `defaultSpoilItem` | Rotten Flesh (edible) | **Rotten Tomato** (can't be eaten) |
| Shulker boxes stop spoiling (`containerModifier`, `itemContainerModifier`) | yes | **no**: nowhere stops spoiling |
| `spoilBlacklist` (never spoil) | rotten flesh, enchanted golden apple | rotten flesh, golden apple, enchanted golden apple, golden carrot, honey bottle, rotten tomato |

Spoiling advances while the food is in a loaded inventory or container, so the 7 days are counted while the server runs and the chunk is loaded.

### 8.1.0 follow-up: food quality
| Food | Before | After |
|---|---|---|
| Cooked by a Cook | 100% | 100% |
| Factory-made (Create) | 85% | **75%** |
| Everything else (non-Cook, raw, found) | 70% | **50%** |

## 18. 8.2.0: dangerous weather, longer seasons, lighting, admin tools
New mods:
- **Client + server:** Hoarfrost: Snow & Blizzards 1.4.0, Petrichor: Rain & Storms 1.7.0, Living Wind 1.3.2, Lumen Rigs 1.4.0, Neon Glowsticks 1.2.1, Veil 4.5.2, Hands-On Let's Do 1.2.0.
- **Client only:** Hands-On Vanilla 1.2.6.
- **Server only:** Inventory Backups 3.2.0, InvSee 1.2.3, GriefLogger 1.2.10.
- Hoarfrost, Petrichor, Lumen Rigs, Neon Glowsticks and Living Wind aren't on Modrinth. Their jars (MIT, from GitHub) are bundled in the full pack and fetched by unsup for the Modrinth version.

### Weather is dangerous
| Rule | Before | After |
|---|---|---|
| Standing under open sky in falling snow | nothing (only Tough As Nails cooling) | **You freeze**: frost overlay after ~7 s, then 1 freeze damage every 2 s (leather armor does not stop it). Thunder-blizzards freeze twice as fast and deal 2 damage every 2 s. |
| What protects you | – | Shelter (a roof over your head), or a **full set of wool armor** (`#toughasnails:heating_armor`). Leather armor doesn't count. |
| Petrichor extra lightning in thunderstorms | 1.5 / min within 96 blocks | **4 / min within 48 blocks**, aimed at the tallest spot nearby |
| Hoarfrost blizzard weights (light / normal / heavy) | 2 / 1 / 0 | **3 / 3 / 1** |

### No cheesing temperature
Tough As Nails let you fix your temperature with items. These tags are now empty, so armor (and shelter) is the only way:
| Tag | Before | After |
|---|---|---|
| `heating_held_items` | lava bucket | none |
| `cooling_held_items` | powder snow bucket | none |
| `heating_consumed_items` | Charc-Os | none |
| `cooling_consumed_items` | ice cream | none |

Wool armor keeps you warm; leaf armor keeps you cool. Nearby heat sources (campfires, lava) and the Thermoregulator still work, so a proper shelter is still a good way to stay warm.

### Seasons
| Setting | Before | After |
|---|---|---|
| Serene Seasons `sub_season_duration` (one "month") | 8 in-game days | **14 in-game days** (a year = 168 in-game days) |

### Graphics
- Sodium + Iris remain the renderer. Embeddium/Oculus were never in the pack. Celeste Early Fixes **1.0.7** now deletes any leftover `embeddium-`/`oculus-` jars before load.
- Veil 4.5.2 is installed standalone (previously only 4.3.2 bundled inside Sable) for Lumen Rigs' per-pixel lighting.

### Deaths and admin tools
- **Deaths:** Sable Player Ragdoll and Ragdoll Reactions play the body; Gravestone (+ the Sable compatibility patch) and You're in Grave Danger keep your items.
- **Inventory Backups:** records every inventory and ender chest change. It saves on death, join, quit and while playing, keeps 30 days, and lets you roll back.
- **InvSee:** ops can open any player's inventory or ender chest, even offline (`/invsee <player>`, `/endersee <player>`).
- **GriefLogger:** logs block placing/breaking and container access for inspecting and rollback.

### Thin air (Celeste Server Fixes 1.5.0)
**Replaced in section 20:** Thick Air now handles this; server-fixes 1.6.0 no longer has a thin air rule.

The Thin Air mod has no 1.21.1 version, so this is our own server-side rule built on Create's diving gear.
| Place | Before | After |
|---|---|---|
| Overworld below Y 0 (measured at your eyes) | normal air | **no air** |
| The Nether | normal air | **no air** |
| Deeper and Darker (Otherside) | normal air | **no air** |
| The Bumblezone, the End, Overworld above Y 0 | normal air | normal air |

- In thin air you lose breath like underwater: the bubble bar empties in about 15 s, then you take 2 drowning damage per second.
- A **Create diving helmet plus a backtank with air** lets you breathe. The backtank loses 1 air per second (a copper backtank's 900 air lasts 15 minutes). Fill backtanks with a Create air compressor setup as usual.

## 19. Tide 2 fishing (Tide 2.1.1 + Tide Extra Compatibility 2.3.0)

The Tide fishing overhaul is added (client + server). Tide Extra Compatibility only adds fish data for other mods (Alex's Caves, Alex's Mobs, Critters and Companions, LMD) and has no items.

Nerfs (approved by the owner):

| Item / feature | Before | After |
|---|---|---|
| Chasm Eel bedrock breaking | on (`enableBedrockBreakingItems: true`) | off (`pack/config/tide/tide_server.json`) |
| Enchanted Pocket Watch time freeze | blocked only on Ender Dragon, Wither, Elder Guardian, Warden | also blocked on every `#c:bosses` mob (`tide:ignores_pocket_watch` tag) |
| Fish → resource recipes: Gilded Minnow → 2 raw gold, Iron Tetra → 2 raw iron, Lapis Lanternfish → 2 lapis, Crystal Shrimp → 4 amethyst, Enderfin → ender pearl, Endergazer → Eye of Ender, Elytrout → phantom membrane | craftable | removed |
| Fishing crates: Elytra (End crate, weight 7) and enchanted books (all crates) | in the loot | removed (enchanted tools in deep/underground crates stay) |
| Voidseeker | eating it teleports you to your respawn point | plain food (Celeste Server Fixes 1.5.1, `TideVoidseekerMixin`) |
| Starlight Bow (60% chance not to use ammo) | craftable | recipe removed |
| Void Hook (fish in the void) | craftable | recipe removed; lava fishing stays |
| Dragonfin Boots (double jump) | kept | kept |

Recipe and loot overrides live in `server/datapacks/ZZ-CCH-Reforged-Balance/data/tide/`.

## 20. Thick Air replaces Rising Toxicity and our thin air rule (Thick Air 1.1.2, Celeste Server Fixes 1.6.0)

Rising Toxicity (toxic fog) is removed. The Thick Air mod (client + server) now decides where you can breathe. Config: `pack/config/thick_air-common.toml`.

| Place | Before | After |
|---|---|---|
| Toxic fog | Rising Toxicity fog | **removed** |
| Overworld below Y 0 | no air (server-fixes) | **no air** (red) |
| Overworld Y 0 to 255 | normal air | normal air (green) |
| Overworld Y 256 and up | normal air | **thin air** (yellow) |
| The Nether | no air (server-fixes) | **no air** (red) |
| The End | normal air | **no air** (red) |
| Deeper and Darker (Otherside) | no air (server-fixes) | **no air** (red) |
| The Bumblezone | normal air | normal air |

What lets you breathe:

| Protection | Thin air (yellow) | No air (red) |
|---|---|---|
| Create diving helmet + backtank with air (drains 1 air per second) | yes | yes |
| Water Breathing potion | yes | yes |
| Air Bladder / Reinforced Air Bladder | **can't be crafted** (recipes disabled, §22) | |
| Respirator | yes | **no** (removed from `thick_air:heavy_breathing_equipment`) |

- The respirator override lives in `server/datapacks/ZZ-CCH-Reforged-Balance/data/thick_air/tags/item/heavy_breathing_equipment.json`.
- Celeste Server Fixes 1.6.0 removes its own thin air rule (`ThinAirRules`) so air is not drained twice.

## 21. Season 2 world (December 2026): findable ores, bigger spawn lake, rare rivers

### Ores
The old world had almost no rare ore: AmpXtreme spreads vanilla ore over the whole 2096-block-tall world (mostly into the sky), HarkenOre then cut iron, gold and diamonds, and Reduced Ores halved size and frequency again. New datapack `CCH-Ores` puts the vanilla ore heights back; HarkenOre is removed; Reduced Ores is set to 0.7× size, 0.5× frequency (`server/config/reducedores-common.toml`), and no longer touches coal and copper.

Measured on the new seed (ore blocks per 10,000 stone/deepslate; vanilla 1.20.4 for comparison):

| Ore | Vanilla | Old world | New world |
|---|---|---|---|
| Diamond | 7.4 | 0.13 | **2.5** (about 1/3 vanilla; ~7.5 diamond ore per chunk, 0.65 of them at Y 0–15) |
| Iron | 24.6 | 1.5 | **6.7** |
| Gold | 7.9 | 0.3 | **3.3** |
| Redstone | 10.9 | 6.5 | 4.2 |
| Lapis | 7.2 | 7.7 | 2.6 |
| Coal | 26.9 | 26.9 | 45.9 |
| Copper | 30.0 | 27.6 | 42.3 |

- **Shallow band:** `CCH-Ores` adds a few small diamond veins at Y 0–16 (above the unbreathable air), rarer than the deep ones. (The gold band at Y 0–32 was removed in §22.)
- Zinc, lead, platinum and other mod ores keep Reduced Ores' reduction (now 0.7× size instead of 0.5×).
- Big iron/copper ore veins stay off (Reduced Ores).

### Terrain (`CCH-Season-Terrain`)
| What | Before | After |
|---|---|---|
| Spawn lake at 0,0 | ~40 block radius, shallow ocean | **~120 block radius, 60 deep** (floor at Y 2, deep ocean) |
| Rivers | none | **rare rivers**, roughly one every 1000 blocks, 15–35 blocks wide, 7–11 deep, widening into **small lakes** (up to ~75 wide, ~17 deep) along the way |

## 22. Server update (December 2026): gold moves to the Nether, no Air Bladders

### Gold (`CCH-Ores` + `config/reducedores-common.toml`)
Overworld gold is rare; the Nether is where you mine it.

| Where | Before | After |
|---|---|---|
| Overworld gold, Y -64 to 32 (`ore_gold`) | 4 veins per chunk | 1 vein in 3 chunks |
| Overworld gold, Y -64 to -48 (`ore_gold_lower`) | 0–1 per chunk (vanilla) | 1 vein in 4 chunks |
| Overworld gold band, Y 0–32 (`cch:shallow_gold`) | 1 vein in 2 chunks | **removed** |
| Badlands surface gold (`ore_gold_extra`) | 50 per chunk | 6 per chunk |
| Nether gold ore (`ore_gold_nether` / `ore_gold_deltas`) | 20 / 40 per chunk (Amplified Nether), halved and shrunk by Reduced Ores | **50 / 80 per chunk, full size** (Reduced Ores skips `minecraft:nether_gold_ore` and `minecraft:gilded_blackstone`) |
| Nether gold pockets (`cch:nether_gold_pocket`, new) | none | 6 per chunk: size-14 pockets of nether gold ore in netherrack, gilded blackstone in blackstone |

Measured on the test server (same seed, 961 chunks around 0,0):

| | Before | After |
|---|---|---|
| Overworld gold ore per chunk | 9.4 | **0.85** (one small vein every ~5 chunks, almost all below Y 0) |
| Nether gold ore per chunk | (not measured; roughly 1/5 of the new amount by the numbers above) | 282 (about 2× vanilla density for the Nether's size) + 0.3 gilded blackstone |

Diamond and iron are unchanged (7.4 diamond and 19.3 iron ore per chunk, same as 8.4.0).

### Air Bladders
- `thick_air:air_bladder` and `thick_air:reinforced_air_bladder` recipes are disabled (`neoforge:false` condition) in `server/datapacks/ZZ-CCH-Reforged-Balance/data/thick_air/recipe/`. The server now loads 2 fewer recipes (20290 → 20288), and JEI no longer shows them.
- Breathing in no-air zones (below Y 0, the Nether, the End, the Otherside) now needs a Create diving helmet with a backtank, or Water Breathing potions.

### Pack 8.5.0
- The pack's `config/reducedores-common.toml` now matches the server's (0.7× size, 0.5× frequency, coal, copper and Nether gold excluded), so singleplayer worlds generate ores like the server.
- HarkenOre is removed from the pack's world datapacks (the server dropped it in §21).

## 23. Welcome island and random origins (Celeste Server Fixes 1.7.0)

### Welcome island
New players start in a **Welcome dimension** (`celeste:welcome`), a copy of the Hardcore server's welcome island: always noon, clear sky, no mobs, nobody gets hurt or hungry, adventure mode (no breaking or placing). Signs on the island explain the rules. **Jumping off the island** (falling below y -125) drops them onto dry ground at the world spawn in survival.
- The dimension, its sky and the island structure ship inside the server-fixes jar (`data/celeste/dimension*`, `worldgen/biome/welcome.json`, `structure/welcome_island.nbt`). The island is placed once, on the first server start, at the same coordinates as on the Hardcore server; `/welcome rebuild` places it again.
- The structure was converted from the Hardcore server's 26.3 region files with `server-fixes/tools/make_welcome_island.py`: pale oak became birch, shelves became slabs, carved pumpkins became pumpkins (the golem check crashed the server while placing), only the main island was kept, and the limbo signs got new text.
- Players who already played on the world before this update (any play time on this world) are never sent to the island and keep their origin.
- Admin commands (op): `/welcome goto` (visit), `/welcome rebuild`, `/welcome restart <player>` (start the welcome flow again for someone, as if they just joined).

### Random origins and rerolls
| Step | What happens |
|---|---|
| Join | The player is set to **Human** before Origins checks their layers, so the species screen never opens. The **class** screen still opens. |
| Land (jump off the island) | They get a **random origin** from the CCH list (Arachnid, Avian, Buzzborne, Elytrian, Feline, Merling, Slimekin), shown in chat, then "**You are a {Class} {Origin}**" (for example "You are a Cook Arachnid"). **Shulk and Blazeborn don't exist**: they're out of the roll (`originBlacklist`) and out of the origin layer. |
| `/reroll` | Asks what to reroll, with clickable `/reroll origin` and `/reroll class` and how many of each are left. |
| `/reroll origin` | A new random origin, no GUI. Never one they've already rolled (every roll is remembered), so 3 rerolls always give 3 new origins. **3 origin rerolls.** |
| `/reroll class` | Opens the class picker and they choose again. **3 class rerolls**, used when the picker opens. Once they've picked, chat says "You are a {Class} {Origin}". |
| Window | Both kinds only work in the first **72 hours** after the first join. Every reroll is announced with what's left and the time left. |
| Later logins | While the window is open and rerolls are left, a reminder with both counts and a clickable `/reroll`. When it closes, a one-time "your reroll window has closed" message with who they are. |

- `/reroll give <players> <count> [origin|class]` (op) hands out extra rerolls (origin if not given) and reopens the 72-hour window.
- Settings in `config/celeste_server_fixes.json`: `welcomeEnabled`, `welcomeSpawn`, `welcomeTriggerY`, `originLayer`, `joinOrigin`, `originChoices`, `originBlacklist` (Shulk, Blazeborn; never rolled even if listed in `originChoices`), `originRerolls` (3), `rerollHours` (72), `classLayer` (`origins-classes:class`), `classRerolls` (3).
- Server Fixes 1.8.0 added class rerolls, the "never an origin you've had" rule and the "You are a ..." line. Players who joined before it keep their origin rerolls and get 3 class rerolls if their 72-hour window is still open.
- Server Fixes 1.7.1 fixed rolls that never applied: 1.7.0 targeted `/origin set` with the player's UUID, which the players-only selector rejects, and hid the error. Now it uses the name, checks the result, logs failures, and a failed roll changes nothing (no message claiming a new origin, no reroll used).
- `ZZ-CCH-Origins` lists `origins:human` in the origin layer (and no longer lists Shulk or Blazeborn) (Origins' `/origin set` only accepts origins in the layer) and excludes it from Origins' own random pick.
- State per player is in `world/data/celeste_welcome.dat`.

## 24. Pack 8.5.5: physics tree felling, ragdolls get back up

### Sable Trees replaces Leaves Be Gone
Leaves Be Gone made a felled tree's whole canopy decay within a second, and every leaf block spawned its break particles at once: a lag spike per tree. **Sable Trees 0.8.2** (Snissac, MIT; CurseForge only, so the jar is bundled in `pack/mods`) makes trees fall as Sable physics bodies instead.
- **Chopping:** chip a notch on the side it should fall toward, then one more hit from any side. Better axes need fewer hits. Logs players placed are never treated as trees.
- **Fallen trees** stay as physics bodies (walk on them, they float) until chopped up, and rot away after **60 minutes** of loaded-chunk time (`bodyLifetimeMinutes`, default 720) so bodies don't pile up on the server.
- **Create saws** on standing trees work like plain Create (`sawStanding = "CREATE"`, default `FELL`), so saw tree farms keep producing items instead of physics bodies. A saw touching a fallen tree cuts one block at a time.
- Server config: `config/sabletrees-common.toml` (copy in `server/config/`).

### Ragdolls end on their own
`sable_player_ragdoll-server.toml`: `expireAfterSafetyTimeout = true` (200 ticks = 10 seconds). Before, a ragdoll only ended when the player dismounted or died. A creeper knocked luvsylve into a ragdoll 8 seconds after she joined; she didn't know how to get up, couldn't see herself, and drowned. Since Server Fixes 1.12.0 this only applies to being knocked down; pressing H keeps you down until you get up (section 37).

## 25. Tab list in the Hardcore style (December 2026)
The player list (TAB) now uses the Cosmiq Hardcore server's design, in its red (`#ff5c5c` → `#a30000`). Hardcore's tab is drawn by the TAB plugin on the Velocity proxy; CCH draws it with the **Tab List** mod (`tablist-neoforge-1.21.1-1.5`), config `config/tablist.toml` (copy in `server/config/`).
- **Header:** red gradient strikethrough bar, **CELESTE** in white bold, **☠ ᴄʀᴇᴀᴛᴇ ʜᴇʟʟ ☠** as a bold red gradient, then the stats in Hardcore's small caps (grey labels, red values, dark grey `|`): TPS (still green/yellow/red by health), MSPT, players online/max, ping, then RAM and uptime.
- **Footer:** "ᴊᴏɪɴ ᴛʜᴇ ᴅɪѕᴄᴏʀᴅ" and **discord.celeste.red** (Hardcore has "join for free shards" and `/discord`), then the gradient bar reversed.
- MSPT and ping used to alternate between two frames; everything is on one frame now.
- Player names are plain white. The old format printed a literal `#AFK` after every name (the mod only fills `#AFK` in the header/footer); AFK players still turn grey.
- Not reproducible with the mod: Hardcore's two-column layout ("this server" / "other servers"), LuckPerms rank prefixes, and group sorting.
- Applied live with `/tablist reload` (no restart). Backup of the old file: `config/tablist.toml.bak-20261213`.

## 26. Pack 8.5.7: clothing slots, no Zombie Awareness

### Tough As Nails clothing over armor (Tough As Nail Curios Compat 1.0.4)
Four extra Curios slots (head, chest, legs, feet) take Tough As Nails clothing (wool, leaf and the like). Clothing there still warms or cools you while your armor slots hold real armor. It only adds the temperature effect, not the clothing's armor points, and a piece worn in both places counts once. The clothing is drawn over your armor; each Curios slot's eye button hides it, and Cosmetic Armor still controls how the real armor looks.

### Zombie Awareness removed
It played a "spotted you" sound for every hostile mob (skeletons too) and let mobs notice players from much farther away. Mobs are back to vanilla detection. celeste-early-fixes 1.0.12 deletes the jar from installs that came from the Modrinth `.mrpack` (unsup only removes files it installed). The old server jar and config are backed up in `/root/removed-mods/` on wings1.

## 27. Pack 8.5.8: Improved Mobs (tougher mobs for veteran players)

Improved Mobs 1.16.1 (with TenshiLib 2.4.0) gives every player their own difficulty, and hostile mobs near them scale with it.

- **How difficulty grows:** +1 per hour online (+0.0334 every 2400 game ticks), capped at 100, so full strength takes about 100 hours. It only rises while you move (5-minute AFK timer), and sleeping through the night doesn't add a burst. New players start at 0, where mobs are plain vanilla.
- **Groups:** a mob uses the average difficulty of players within 256 blocks, so a new player next to a veteran meets mobs about halfway between.
- **Stats at difficulty 100** (scaled evenly from 0), set by the `CCH-Improved-Mobs` datapack: 3× health, 2× melee damage, 2× projectile damage, 1.5× explosion damage, 25% magic resistance, +0.03 movement speed (a zombie goes from 0.23 to 0.26). The mod's own defaults were much harsher (6× health, 4× damage at difficulty 250).
- **Hostile mobs only:** animals, villagers, horses, pets and other non-hostile mobs are never scaled (`#improvedmobs:non_hostile_mobs` in `config/improvedmobs/common.toml`).
- **Everything else is off:** block breaking, chest stealing, neutral mobs turning hostile, mobs summoning mounts, mobs using items or climbing ladders, extra armor and weapons on mobs.
- **Players see their difficulty** in the bottom-right corner (Xaero's minimap is top-left). Admins can check or change it with `/improvedmobs difficulty player <name> set|add <value>`.
- **Startup fix:** Improved Mobs sorts mobs into hostile and non-hostile while data loads, and at server startup that fails for every mob, so the non-hostile list would be empty and animals would scale too. `celeste-server-fixes` 1.8.1 runs one data reload right after startup (the same as `/reload`, about 10 seconds) when that list is empty, which builds it correctly.

## 28. Pack 8.6.0: weather and particle mods removed for FPS

Players had low FPS, worst in storms. The last client profile (spark, 10 minutes on the render thread, 13 December, before 8.5.1 lowered the weather quality) put these mods at about 38% of the render thread. Most of that was the client tick, not drawing.

| Mod | Render thread | What it did | Now |
|---|---|---|---|
| Hoarfrost: Snow & Blizzards 1.4.0 | 14.3% (its snow-cover scan alone 12.3%, even with no snow falling) | simulated snowflakes, snow cover, blizzards, snowdrifts | **removed** (client + server) |
| Petrichor: Rain & Storms 1.7.0 | 9.3% | rain simulation, splashes, puddles, mist, drips, custom lightning | **removed** (client + server) |
| Living Wind 1.3.2 | 5.5% | wind particles, wind streaks, blowing leaves; wind for Create windmills | **kept**, particles off |
| Subtle Effects 1.15.3 | 3.5% | fireflies, sparks, dust clouds and other ambient particles | **removed** (client + server) |
| ATMOSPHERICS 2.6.5 | 2.9% | per-biome fog and sky, mist and desert dust particles | **removed** |
| Particle Rain 4.0.4 | 1.0% | rain, snow, dust and fog particles | **removed** |
| Particle Effects 1.7.0 | 0.6% | textured potion-effect particles | **removed** |
| Explosive Enhancement 1.2.0 | (no explosions while profiling) | bigger explosion particles | **removed** |

- **Living Wind stays** because it has placeable blocks (wind vane, windmill, redstone variants; removing the mod would delete them from the world) and it drives Create windmill speed (`createWindmills` in `livingwind-common.toml`). `config/livingwind-client.toml` turns off its `ambientParticles`, `windStreaks` and `windLeaves`. It already stopped pushing existing particles in 8.5.1. Wind sounds stay.
- **Rain, snow and lightning are vanilla again.** Storms no longer bring Petrichor's extra lightning (4 strikes a minute within 48 blocks), and Hoarfrost's blizzard weights and snowdrifts are gone. Snow layers that drifts already built stay in the world.
- **Snow is still dangerous.** The freezing rule (§18) is in Celeste Server Fixes and only uses vanilla weather, so it doesn't change: falling snow freezes you under open sky without shelter or full wool armor, and thunderstorms in snowy land freeze twice as fast.
- None of the removed mods add blocks, items or entities, so nothing disappears from worlds. At startup the server only warns that Hoarfrost, Petrichor and Subtle Effects are missing from the world's mod list. It started with the same 1248 errors as before (all old datapack and recipe errors), and none of them are new.
- **Players' installs:** unsup deletes the jars it installed. celeste-early-fixes 1.0.13 deletes the ones that came from an `.mrpack` import (filename prefixes `hoarfrost-`, `petrichor-`, `particlerain-`, `atmospherics-`, `subtleeffects-`, `explosiveenhancement-`, `particleeffects-`) before mods load, so this happens on the first launch after the update.
- **Server:** the Hoarfrost, Petrichor and Subtle Effects jars and their configs are backed up in `/root/removed-mods/8.6.0-weather-particles/` on wings1. The other removed mods were client-only.
- **8.6.1 keeps the removed mods' config files** (`hoarfrost-*.toml`, `petrichor-*.toml`, `particlerain/config.json`). Particle Rain and Hoarfrost rewrite their configs while the game runs, so in 8.6.0 unsup asked players whether to delete a file "they had changed". Left in the pack, the files are unchanged and unsup doesn't touch them. Without their mods, nothing reads them.

## 29. Pack 8.6.5: wind pushes players, mobs and projectiles (Living Wind 1.5.1)

Living Wind 1.3.2 had no entity wind. **Living Wind 1.5.1** (CurseForge, 15 December 2026) adds it, plus balloons, kites, flags, pinwheels, an anemometer and a wind compass. The old blocks (wind vanes, windmills) are unchanged, so placed ones stay. The mod is all rights reserved now, so 8.6.5 downloaded it from CurseForge's CDN (`mods/living-wind.pw.toml`). The owner has since said it's fine to include in modpacks, so from **8.6.6** the jar itself is in `pack/mods/` (same file, same hash): players get it from this repo and the full `.mrpack` bundles it. celeste-early-fixes 1.0.14 deletes leftover 1.3.x jars (filename prefix `livingwind-neoforge-1.21.1-v1.3`), because two copies would stop the game from loading.

### Entity Wind (`config/livingwind-common.toml`, `[entityWind]`)
**Turned off on 18 December 2026** (`enabled = false`): wind no longer pushes players, mobs or projectiles. The other settings below are kept, so setting `enabled = true` again brings back exactly what 8.6.5 had. The server reloads this file while running and sends the switch to connected players with its regular wind sync, so changing it needs no restart. The file from before this change is backed up at `/root/removed-mods/livingwind-common.toml.pre-entitywind-off` on wings1.

| Setting | Value | What it means |
|---|---|---|
| `enabled` | **false** since 18 December (was true in 8.6.5; mod default false) | Master switch |
| `players` | true | Survival and adventure players. Not creative, spectator, or anyone riding something. |
| `playerGroundedWindMode` / `mobGroundedWindMode` | PUSH | Standing still, you slowly drift with the wind |
| `playerGroundedMultiplier` / `mobGroundedMultiplier` | 2.5 | On the ground the push is small: about 0.3 blocks a second in a storm (estimated from the mod's code, with ground friction) |
| `playerMultiplier` / `mobMultiplier` | 1.0 | Jumping, falling and gliding drift much more: about 5 blocks a second in a storm if you stay in the air long enough |
| `mobs` | true | Mobs, mostly while they're in the air |
| `projectiles` | true | Arrows, snowballs, thrown potions and the like curve with the wind. Some mods' scripted projectiles are exempt. |
| `boats`, `droppedItems` | **false** (mod default) | Parked boats would drift away, and dropped items would blow out of farms and away from hoppers |
| `checkShelter` | true | Only outdoors: something above your head and the wind stops |

- Everything uses the server's config: the server sends these settings to every client, so a player's own file only matters in singleplayer. The copy is in `server/config/livingwind-common.toml`, and the pack doesn't ship it. Every player already has a copy that Living Wind generated, so shipping one would make unsup stop the launch and ask about it ("created by you and in this update"). In singleplayer, entity wind stays off unless the player turns it on.
- Wind is stronger in storms (rain +0.24, thunder +0.44, gusts on top) and higher up (up to 1.35× at Y 192), so storms and mountaintops push hardest.
- **Server:** the old jar and config are backed up in `/root/removed-mods/8.6.5-livingwind-1.3.2/` on wings1. Write a mod's new config only once the new version is running (or while the server is stopped). The running 1.3.2 noticed the new file, reloaded it and dropped every key it didn't know, so 1.5.1 started with `entityWind.enabled = false`. Writing the file again with 1.5.1 running fixed it.
- **Airships count as outdoors.** Living Wind's shelter check only looks at the world's sky. An airship's roof is a Sable body, not part of the world, so players and mobs on an airship feel the wind even inside the cabin. Its sounds do use airship shelter (`sableSublevelShelter`).

### Does wind move Create Aeronautics contraptions?
That's a separate system from Entity Wind (`[aeronautics]`, on since 8.2.0; the server logs "Sable wind physics integration enabled (wind-catching contraptions only)"):
| Contraption | Pushed by wind? |
|---|---|
| Has Aeronautics **envelope** blocks (any colour, `#aeronautics:envelope`) or Living Wind **balloons** | **Yes.** Strength depends on how much envelope faces the wind, the wind strength and altitude, scaled by `forceMultiplier = 1.0`. |
| Only Create **windmill sails**, no envelope | No. Create Submarine (Create: High Seas) is installed, so Living Wind leaves sail physics to it and only feeds it the wind (`[highSeas]`). |
| Neither (plain contraptions, fallen Sable Trees, ragdolls) | No. `ordinaryContraptionsEnabled` would allow it, but Living Wind ignores that setting while Create Submarine is installed. |

### Client (`config/livingwind-client.toml`)
The 1.5.1 file keeps the 8.6.0 FPS settings: no ambient wind particles, wind streaks or blowing leaves, and no pushing of existing particles. Two new particle features are also off: seasonal particles and seasonal blowing snow. Wind sounds stay.

## 30. Pack 8.7.0: Cosmiq 0.6.0

- **Cosmiq 0.6.0** (`cosmiq-0.6.0-1.21.1-neoforge.jar`, Modrinth `Z8flCJAP`, version `3G3PlvtU`): cosmetics, emotes, outfits, friends and social features. Client only (`side = "client"`); the server doesn't get it.
- Its network channels are optional, so players with it can still join a server without it, and the server needs no changes.
- It's downloaded from Modrinth's CDN like every other Modrinth mod, so it's in both `.mrpack`s as a download, not bundled.

## 31. Pack 8.8.0: Salty Sea (the sea is salt water)

**Salty Sea 0.1.0** is our own mod (`pack/mods/salty-sea-1.21.1-0.1.0.jar`, MIT, source at [CelesteRed/Salty-Sea](https://github.com/CelesteRed/Salty-Sea)). It isn't on Modrinth yet, so the jar is bundled like `celeste-early-fixes`. It goes on **both** the server and every client: it adds a fluid, blocks and items, so a client without it can't join.

### What players notice
- **The sea is salt water**, slightly greener than fresh water. Swimming, drowning, boats, Aeronautics ships, fishing and ocean mobs work as in water. Merlings keep all their water powers in it.
  - "The sea" is the `#saltysea:salty` biome tag: vanilla and `#c:` oceans, deep oceans and beaches, plus Hybrid Aquatic's reefs, seagrass bed, red meadow and all five trenches (trench, lukewarm, warm, cold and frozen). Hybrid API tags none of the trenches as ocean, so Salty Sea lists them itself (8.8.1). Tide pools stay fresh: they are rock pools on the coast.
- **It's useless as water:** no water wheels, boilers, fan washing, recipes, farmland, sugar cane, concrete or cauldrons. Bottles, canteens and the Herbal Brews flask can't be filled from it.
- **All water below Y 0 is salt water**, including water poured or piped down there later.
- **Fresh water** is in lakes, rivers (the spawn lake is a river biome, so it stays fresh), springs above Y 0, rain cauldrons and ice.
- **Salt water waterlogs blocks like water:** kelp, seagrass, coral, sea pickles and every waterloggable block (stairs, slabs, fences, modded ones) in the sea hold salt water. A salt water bucket waterlogs a slab with salt water, bucketing it gives salt water back, breaking it leaves salt water. Kelp grows and coral lives in salt water.
- **Lava + salt water = obsidian**, and the salt water boils away. No cobblestone or stone.
- **Desalination:** a Create mixer over a heated basin turns 1000 mB salt water into **10 mB fresh water** + 1 salt (superheated is faster, same ratio). The **Evaporation Pan** (5 bricks in a U) makes salt only.
- **Salt** is a random existing salt item (Create: Food or Expanded Delight salt). **Salt-cured meat/fish** (food + salt in a crafting grid): half the saturation, spoils 3× slower, costs 1 thirst.

### Server
| File | What |
|---|---|
| `mods/salty-sea-1.21.1-0.1.0.jar` | The mod |
| `world/datapacks/CCH-Salty-Sea/` (copy in `server/datapacks/`) | Adds salt water to `#celeste:not_water` (Celeste Server Fixes then never treats it as water); removes Hybrid Aquatic brine from `#minecraft:water` (it counted as water before, same fix as sugar water in section 9); disables Create Food's `salt_from_mixing_water` and `salt_from_cooking`, which made salt from fresh water |
| `config/saltysea-common.toml` | Defaults. `freshZones` stays empty: on the island terrain a fresh zone around 0,0 would also keep the ring of sea around the spawn island fresh. |

- **Existing world:** `convertOnLoad = true` salts each chunk's sea, and all its water below Y 0, the moment the chunk is read from disk, before players see it. That runs on C2ME's chunk loading threads, not the main thread, and sends players nothing extra (test copy: about 2 ms per chunk, off-thread). Ponds, moats and farms above Y 0 that aren't connected to the open sea stay fresh.
  - **Untouched chunks** (players spent under a minute near them, by the chunk's `InhabitedTime`) get exactly the worldgen rule, the same sea as deleting and regenerating the chunk, without regenerating anything. Most of the ocean is like this.
  - **Visited chunks** get the careful rule, then the salty sea next to them spreads into their shallow coast on the main thread, at most 3 ms a tick (`millisPerTick`).
  - New chunks come out of worldgen salty and only get a sub-millisecond touch-up.
- **Whole map at once:** `/saltysea convert 1500 0 0` (op) loads every generated chunk in the radius, which salts it as above. It survives a restart. `/saltysea scan <radius>` counts fresh and salt water and fresh and salt waterlogged blocks; `/saltysea status` shows how much salting was done while loading and on the main thread.
- **Memory:** salt waterlogging adds a `salty` block state property to the 3,224 blocks that can hold water (259,925 extra block states). Measured on the test server: about 33 MB of heap.
- **Removing the mod** turns every salt water block into air. Run `/saltysea revert 1500 0 0` first.
- Before installing on the live server, the world was backed up (see the deploy notes in the commit).

### Tested on the local server (copy of the island world)
- Converting radius 400: 1,157,950 water blocks turned salty, no fresh water left below Y 0, rivers and the spawn lake still fresh, the sea at sea level salt everywhere except tiny walled-off pools.
- New chunks generate with salt-water oceans.
- Lava next to salt water → obsidian and air; fresh water with 3 salt neighbours turned salty; water poured at Y −19 turned salty.
- Client: joins with the mod, underwater fog and colour like water, humans drown and Merlings breathe in salt water, an empty bucket fills with salt water, a glass bottle stays empty, the Evaporation Pan works (Jade shows its rate and tank), cod, squid and tropical fish spawn in salt water.
- Salt waterlogging: after the update, chunks loaded off disk turned their kelp, seagrass and waterlogged blocks salty (5,908 salt-waterlogged against 116 fresh within 40 blocks of the test platform). Stairs placed into salt water came out salt-waterlogged, kelp placed in the sea held salt water, and draining a block forgot the salt. All 3,224 blocks work when asked about salty states; walls needed a fix and got one.

### 8.8.2: fishing, sea life, colour blending, swimming effects
- **Fishing in salt water works.** Tide's bobber only accepted `#minecraft:water` as its water, so in the sea it sank and nothing bit. It now floats, fish bite, and Tide's minigame runs. What you catch follows the water the bobber is in: salt water gives Tide's saltwater fish, fresh water its freshwater fish, whatever the biome (a trench gives sea fish, an island pond lake fish).
- **Mod sea life lives in salt water.** Their own spawn rules and AI checked for water themselves, so most modded sea creatures couldn't spawn in the salted sea: Hybrid Aquatic (fish, squid, crabs, minibosses, and its sea plants, clams, vents and buoys), Alex's Mobs (orcas, whales, sharks, lobsters), Alex's Caves (the Abyssal Chasm is below Y 0, so all salt water), Critters and Companions, and Tide fish. Hybrid Aquatic's freshwater floating plants (jungle lily pad, water hyacinth, water lettuce, cattails) stay fresh-water-only, like lily pads.
- **More water behaviour in salt water:** bubbles and bubble columns (magma, soul sand), bone meal on the sea floor, amethyst and sculk growing into flooded caves, axolotls, mob pathing in and out of the sea.
- **Salt and fresh water blend** where they meet, like biome colours (client config `blendRadius`, default 5×5).
- **Swimming in salt water stings** (`[swimming]` in `saltysea-common.toml`): air runs out **2× faster** with your head in it, and the salt burns your eyes (**blindness** while submerged) unless you wear a diving helmet (Create, Alex's Caves, Hybrid Aquatic), Deep Seas pressure goggles or a turtle shell (`#saltysea:protects_eyes`). Damage every second is available but **off** (`damagePerSecond = 0`). **Merlings are immune** (`merlingsAffected = false`). Respiration, Water Breathing and conduits still work.
- Still fresh-water-only on purpose: freezing, sponges, lily pads, bottles, cauldrons, farmland, concrete, Create.
- Tested on the local server: a Tide bobber floated in the sea, a fish bit and the minigame started; `/fishing test fish` listed only sea fish in salt water and only lake fish in a fresh pool in the same ocean biome; after clearing the area, Hybrid Aquatic, Tide and Alex's Mobs sea creatures respawned within two minutes; a Human lost air about 2× as fast and got blindness, a diving helmet stopped the blindness, a Merling got nothing, `damagePerSecond = 2` hurt and then went back to 0; magma under salt water made a salty bubble column; a salt/fresh pool showed a smooth colour gradient over about three blocks.

## 32. Pack 8.8.5: teams, furniture, missiles, warping, leak fixes

### New mods (client and server unless noted)
| Mod | Version | From | How it's in the pack |
|---|---|---|---|
| FTB Teams + FTB Library | 2101.1.12 / 2101.1.41 | CurseForge (all rights reserved) | `.pw.toml` pointing at CurseForge's CDN, not bundled |
| MrCrayfish's Furniture Mod: Refurbished + Framework | 1.0.22 / 0.13.11 | CurseForge (MIT / LGPL-2.1) | jars bundled in `pack/mods/` |
| Vista (cameras, TVs) | 1.21.1-7.0.0 | Modrinth | download |
| Create Nuclear | 2.0.2 | Modrinth | download |
| Create: Simulated Missiles | 0.2.1 | CurseForge (all rights reserved) | `.pw.toml` pointing at CurseForge's CDN |
| Create: Aero Missiles + Create: PetroPower (its required library) | 2.1.0 / 1.0.3 | CurseForge (MIT) | jars bundled |
| Create Aero Radars | 0.1.1 | Modrinth | download |
| Create: Ship Glue | 1.9.0 | CurseForge (MIT) | jar bundled |
| Create: AeroWarptics | 1.4.0 | CurseForge (CC BY-NC-SA 4.0) | `.pw.toml` pointing at CurseForge's CDN |
| AllTheLeaks (memory leak fixes) | 1.1.16 | CurseForge (MIT) | jar bundled |

- **Removed: Bobby.** It caches extra chunks to disk and RAM past the server's view distance, which costs FPS and memory, and it overlaps with a distant-terrain mod if we add one later.
- **Dynamic FPS was tried and dropped.** Version 3.11.4 (the 1.21.0 build) put the client into a broken mod state on launch: with it installed, Create's advancement registration failed (`unbound value: create:andesite_alloy`), the client fell back to vanilla resources only and crashed in WATUT's shader load. With it removed, the same client reaches the server. Not in 8.8.5.
- **Distant terrain:** Voxy is Fabric-only for 1.21.6+ and all rights reserved, so it can't run on this pack. Distant Horizons 3.4.1 has an official 1.21.1 NeoForge build (LGPL-3.0) but hasn't been tested next to Sodium 0.8.13, Iris, Flywheel and Sable, so it isn't in 8.8.5.

- **Create: Radars 0.4.9.4 → 5.1.3.** Both missile mods need Radars 5. Radars 5 rewrote targeting; its author warns that datalink connections from 4.9 can break, so relink monitors and pitch controllers if one stops working.
- **End-game recipes are a server datapack, not part of the pack download.** `datapacks/CCH-Endgame-Arsenal` makes missiles and AeroWarptics need Create Nuclear items and advanced parts (50 recipe overrides, validated statically and loaded on the test server with no recipe errors). It needs no pack update. See "Power" below for `CCH-Power-Limits`, which must be enabled after it.
- Vista logs an error with Iris installed (the pack has Iris): its TV and camera feeds can look wrong and cost more FPS, even with shaders off. The Vista author says only Iris can fix it.
- Sable has compatibility code for an older Vista; with Vista 7 it logs a missing mixin target and skips it. Viewfinders on Sable ships may point wrong.

### Teams and claims
FTB Teams is now the only team system. (Chunk claims moved from Open Parties and Claims to FTB Chunks in 8.9.0, see section 38.)
- **Open Parties and Claims** (`config/openpartiesandclaims-server.toml`): `primaryPartySystem = "ftb_teams"` (was `argonauts_guilds`, which isn't installed, so OPAC fell back to its own parties) and `[serverConfig.parties] enabled = false`. The server had no OPAC parties, so nothing was lost. Claims stay owned by players. FTB team members get full access to each other's claims (`fullAccess = "P"` in the default player config), and FTB allies count as allies. Claims on Xaero's maps show the owner's FTB team name.
- **Aeronautics Claims** (`config/aeroclaims-server.toml`): `partyProvider = "FTB_TEAMS"` (was `OPAC`). Its OPAC mode only knew OPAC's own parties.
- **Xaero's Minimap and World Map** find FTB Teams on the server by themselves (`Registered synced player tracker system: ftb_teams` in the log): team members and allies show on both maps. `everyone_tracks_everyone` stays `false`.
- Both config files are copied in `server/config/`. `pack/config/` keeps its old copies: clients rewrite those files, so changing them would make unsup ask every player about them.
- Players open teams with `/ftbteams` or the Teams button in the inventory. The Teams key has no default binding.

### Tested on the local server
- All new mods load on the server and a client joins with them. Furniture, Vista TVs and viewfinders place and render.
- OPAC registered `ftb_teams` as primary; Aeronautics Claims logged `Using FTB Teams for party permission checks`; the `FTB_TEAMS` value survived a restart.
- A player who wasn't in the claim owner's team couldn't break a block in the claim; the minimap showed the claim's owner.

### Power: no cheap or infinite energy (audited 2026-12-21)
Every new power source was read from the mods' bytecode and compared with CCH's levels: steam engine **512 SU**, best diesel engine **4,096 SU**. Most of it was far above that. All numbers below are from the jars; the PetroPower and reactor figures were not run in a full game (see "Limits").

| Source | What it was | What changed |
|---|---|---|
| **Create Nuclear reactor output** | **64,000 SU per RPM.** Even a 1 RPM reactor is 64,000 SU; a 5x5 tops out at 512,000 SU, a 9x9 at 8.2 million. Create's config can't reach it (the mod registers the number in code). | **Server Fixes 1.9.0** caps it at **1,024 SU per RPM** (`stressCapacityCap` in `config/celeste_server_fixes.json`): 5x5 = **8,192**, 7x7 = **32,768**, 9x9 = **131,072 SU**. Reactor cost and rod burn are unchanged. |
| PetroPower **Nuclear Steam Turbine** | 65,536 SU per block | Recipe disabled (and its **Reactor Core** and **Nuclear Fuel Rods**, which only feed it; a core with no turbine just overheats and explodes) |
| PetroPower **Modular Engine** | 11,520 to 77,760 SU, up to 19x diesel, and more fuel-efficient than diesel | Recipe disabled |
| PetroPower **Gas Turbine** | 28,672 (LPG) / 40,141 SU (kerosene), one precision mechanism and a blaze burner | Recipe disabled |
| PetroPower **Jet Kinetic Gearbox** | 20,000 SU per gearbox, no limit on gearboxes per jet | Recipe disabled |
| PetroPower **RTG** | 2,048 SU forever: **breaking it drops a brand-new plutonium pellet** whatever fuel was left | Recipe disabled, and the pellet's |
| PetroPower **Stirling Engine** | Up to 512 SU with no fuel from lava, magma, a campfire or an electric heater; heater + Stirling nets +128 SU forever | Recipe disabled |
| **Uranium** | Create Nuclear crushes **granite** into uranium powder (1 granite = 50% powder), so uranium came from stone. Uranium ore also generated about as often as diamond. | Granite crushing disabled. Ore now averages **1 vein per chunk instead of 4** (new chunks only). |
| Refurbished Furniture | Kitchen sink, basin, bath and toilet gave free water (breaks the finite-water rule and fed reactor coolant); the freezer turned a water bucket into ice | `dispenseWater = false` on all four; the freezer's water-to-ice recipe is disabled |

**Why 1,024 for the reactor and not 512.** The running cost of a reactor is mostly graphite rods (8 iron + 24 coal per rod, every 3 minutes), not uranium. At 512 SU per RPM a reactor would give less energy than burning that same coal in a steam engine, so nobody would ever build one. At 1,024 a 9x9 costs about 130 coal per 1,000 SU·h against about 88 for a steam engine: still hellish, but a real late-game project. If you want it tighter, change the number in the config and restart; it only ever lowers a value.

**Files**
- `datapacks/CCH-Power-Limits` (recipes, uranium ore): enable it **after** `CCH-Endgame-Arsenal`. A restart enables new packs on top of the list; otherwise `/datapack enable "file/CCH-Power-Limits" last`.
- Celeste Server Fixes **1.9.0** (`server-fixes/`): replaces 1.8.1 in `mods/`. The config key is added to `config/celeste_server_fixes.json` on first start.
- `config/refurbished_furniture.server.toml`: copy into the server's `config/`.
- `CCH-Endgame-Arsenal` lost its `cch:createpetrochem/uranium_ingot_from_yellowcake` recipe. It was meant to keep PetroPower's uranium chain reachable, but that chain is now disabled, and it would only have opened a granite route into it.
- Keep AeroWarptics' optional **Classic Recipes** pack (`mod/aerowarptics:datapacks/classic_recipes`) disabled: it restores the old cheap recipes.

**Checked and fine (they only use power):** Create Radars, Create Aero Radars, Create: Aero Missiles, Create: Simulated Missiles, Create: Ship Glue, Create: AeroWarptics (its "creative" drive has no recipe), Refurbished Furniture's electricity generator (no link to Create; `freeGeneratorPower` and `everythingIsPowered` are false), FTB Teams, Vista, AllTheLeaks.
**Not audited:** Create Crafts & Additions and Power Grid. Both were in the pack before 8.8.5.

**Tested on the local server**
- All 11 disabled recipes report `Unknown recipe`; a control recipe from each mod still exists. Both datapacks are enabled (Power-Limits last) with 0 recipe errors in the touched namespaces. The Arsenal validator still passes (0 errors, 0 warnings).
- The cap works through Create's real code path: with a test cap of 10 SU per RPM on the Creative Motor, its network capacity read **160 SU** at 16 RPM instead of 262,144.

**Limits**
- The **reactor output block itself wasn't driven end to end**: its speed comes from a reactor controller, so a real reactor (about 1,100 casings for a 5x5) wasn't built. The cap was proven on the same Create call the reactor uses, and its bytecode doesn't override it.
- **Goggles show the uncapped number.** Server Fixes is server-only, so a client's goggle tooltip on a capped generator still multiplies the original capacity (the test showed 262,144 su on a motor whose real network capacity was 160). The stressometer and the actual power are right. Showing the right number needs the same mixin on clients.
- The PetroPower and reactor numbers come from the jars, not from a running build. The 9x9 reactor's rod count is a search result, not tested. Changing a reactor's blueprint may reset rod timers (untested).
- Ore generation changes only apply to **newly generated chunks**; ore that already exists stays.
- Disabled PetroPower generators can still be spawned with commands or creative mode.

## 33. Pack 8.8.6: Merlings have no thirst and mine normally underwater

### Merlings don't get thirsty (Salty Sea, `[merlings] noThirst = true`)
- With Tough As Nails, a Merling has **no thirst bar** and never needs to drink. Hunger works as normal: it still drains, and health still regenerates on it.
- Server: Tough As Nails' per-tick thirst update and the exhaustion it adds are skipped for Merlings, and their thirst is held full. Client: the thirst bar isn't drawn, so the air bubbles sit right above the hunger bar. Salt-cured food no longer costs a Merling thirst.
- Anyone who stops being a Merling (a re-roll, `/origin set`) starts with a **full** thirst bar, even if they were thirsty before. Humans and every other origin are untouched.
- It needs the new Salty Sea jar on the **server and every client**. A client without it would still show the bar; a server without it would keep draining thirst that the new client can't show.
- Also fixed in the same jar: Salty Sea read a player's origin from data that Origins doesn't send to clients, so on a client nobody counted as a Merling. It now uses Origins' own `OriginView`, which reads the synced copy on the client.

### Merlings mine at normal speed underwater (`ZZ-CCH-Origins`, server-side datapack)
- **What was wrong:** a Merling mined exactly as slowly as a Human underwater, in fresh and salt water alike (about 11.5 s against 2.4 s on land for stone with a wooden pickaxe). Vanilla slows mining twice: ÷5 for having your head in water and ÷5 for not touching the ground. Merlings hover in water (`like_water`), so both apply, and Origins' Aqua Affinity only multiplied by 5 once (one `any_of` condition), so it cancelled only one.
- **Fix:** `origins:merling/aqua_affinity` now has two parts, each cancelling one penalty. `submerged`: ×5 with the head in water and no Aqua Affinity enchantment. `floating`: ×5 in water while off the ground. Salty Sea already counts salt water as `minecraft:water` for both checks, so the sea works the same as fresh water.
- **Measured** on the local server, stone with a wooden pickaxe, holding attack until the block broke:

| | Land | Fresh water | Salt water |
|---|---|---|---|
| Merling, before | 2.3-2.5 s | 11.5 s | 11.5 s |
| Merling, after | 2.3-2.5 s | 2.5-2.6 s | 2.5-2.6 s |
| Human (unchanged) | 2.5 s | 11.5 s | 11.5 s |

- Edge cases checked: a Merling wearing an Aqua Affinity helmet is not sped up twice (2.5 s); a Merling crouching on the floor, so on the ground and not hovering, also mines at 2.5 s.
- Only the datapack changes mining, so players don't need to update for that part.

### Tested on the local server
- A strong Thirst effect took a Human from thirst 20 to 0 in 9 s. The same effect left a Merling at thirst 20, hydration 2.0 and exhaustion 0 for 12 s.
- Same spot, same player: a Human shows the droplet row above the hunger bar, a Merling does not.
- A Merling healed from 12 to 17.5 HP in about 15 s, and food went 15, 12, 9, 7 under the Hunger effect while thirst stayed 20.
- A Human drained to thirst 7 and switched to Merling was at 20 within 2 s, and stayed 20 after switching back.

## 34. Merlings start in the ocean (Server Fixes 1.10.0, server-only)

- **What was wrong:** a new player jumps off the welcome island and `land()` puts them on dry land by the world spawn; only then do they roll an origin. A Merling suffocates outside water (`apoli:water_breathing` with `suffocate_outside_water`), so a Merling roll started with the air bar draining on a beach. A Merling who died with no bed respawned on land the same way.
- **Fix:** Server Fixes moves them to open ocean. After a roll or reroll gives someone an origin in `oceanSpawnOrigins` (default `origins:merling`), and when one of those origins respawns with no bed or respawn anchor, they are teleported to the nearest open, 3+ block deep ocean to the world spawn (scanned outward in 32-block rings out to `oceanSpawnRadius`, default 3200). Nothing happens if they are already swimming or no ocean is found (it logs `no open ocean`). A bed or respawn anchor wins, so a Merling who sets a land bed still respawns there.
- **Config (`config/celeste_server_fixes.json`):** `oceanSpawnEnabled`, `oceanSpawnOrigins`, `oceanSpawnRadius`. The file gets the new keys on first boot; existing values are kept.
- **Why not Origins' own `apoli:modify_player_spawn`:** it was tried first. It takes the nearest ocean *biome voxel*, and biomes are 3D in this world, so the nearest hit can be a sealed cave under dry land. It put the test Merling in a 2-block water pocket in solid rock, where they died, and it did the same on respawn. The new code checks the real surface instead: the top of the column must be source water (vanilla or Salty Sea's `c:salt_water`) three blocks deep.
- **Server only:** players need no update, so this does not change the pack version.

### Tested on the local server
- Full new-player flow with the roll pool set to Merling: island, jump off, land at the spawn on dry land (111.5, 83, -47.5), roll Merling, moved within 3 s to (275.5, 59.4, -235.5), in salt water over sand with kelp around. Air stayed at 300 and health at 20 for 16+ s.
- Merling dies with no bed: respawned in the ocean again (307, 61, -236, the nearest spot that wasn't blocked by their grave), air 300 after 8 s.
- Controls: a Merling with a real bed respawned at the bed on land and was not moved; a Human with no bed respawned at the world spawn and was not moved.

## 35. Merlings have Blubber: they never freeze (`ZZ-CCH-Origins`, server-side datapack)

- **What was wrong:** Tough As Nails drops body temperature one level for being wet and another at night, so a Merling living in cold water sat at "Icy" and took freezing damage.
- **Fix:** new power `cch:merling/blubber`, added to the Merling origin (`data/origins/origins/merling.json`, the seven stock powers are kept). It gives Tough As Nails' own **Ice Resistance** (15 s, refreshed every 5 s, no particles or icon), which resets the freeze counter every tick. That covers freezing damage, the slowdown, the frost overlay and powder snow.
- Body temperature itself still drops, so the temperature icon can still show blue. Heat is unchanged: a Merling can still overheat.
- **Server only:** players need no update, so this does not change the pack version.

### Tested on the local server
- Same water tank, frozen ocean biome, midnight: a Human reached full freeze after about 60 s and died after about 110 s. A Merling stayed at 20 HP with no freeze build-up for 150 s, 90 s of that at the coldest body temperature.
- A player who was already a Merling got Blubber from a `/reload`, without choosing the origin again. After `/effect clear` it was back within 7 s.

## 36. Pack 8.8.7: memory use with 8 GB

Players with 8 GB saw memory at 100% right after joining. Most of it was not a leak that grows: the game started too big, and our own launch tweak made it bigger. Same place on the local server, about a minute after joining, 8 GB given:

| Client | Live data after a full GC | Heap taken from the PC |
|---|---|---|
| 8.8.6 (Generational ZGC, switched on by Early Fixes) | 4.6 GB | 8.0 GB (all of it) |
| 8.8.6 with G1 | 3.2 GB | 5.3 GB |
| **8.8.7** | **2.7 GB** | **4.8 GB** |

- **Celeste Early Fixes 1.0.15:** ZGC now needs 12 GB given to Minecraft (was 8). ZGC can't use compressed object pointers, so the same game needs about a third more memory. Below 12 GB the game keeps Java's default collector (G1), whose pauses averaged about 45-60 ms here, so ZGC is still used where there is room for it. String deduplication is on for everyone it tunes.
- **Celeste Client Fixes 1.0.0 (new, client-only, `client-fixes/`):** frees data that is only needed while loading. `config/celeste-client-fixes.properties` has a switch for each of the first three.
  - Athena (bundled in The Bumblezone) kept every parsed block state JSON, 265 MB with ZGC. AllTheLeaks fixes this only below Athena 4.0.6, the version we have.
  - The finished `ModelBakery` (445 MB with ZGC): 68,524 unbaked models and the bake cache.
  - 114,000 of 135,000 mod annotation records (Mixin, JetBrains and similar) that no mod looks up.
  - Create's Schematicannon added its whole deferred block list to the client again on every update (Create issue 10907), which filled the memory during a big print.
  - WorldEdit's per-state tables, see below. This matters in singleplayer.
- **WorldEdit, server and singleplayer:** it built a table of neighbouring states for each of the pack's 781,604 block states. Celeste Server Fixes 1.11.0 and Client Fixes look the neighbour up in the map WorldEdit already has. Test server: **4.25 GB to 2.37 GB** live. Set, copy, rotate, paste and undo with block states work as before.
- **Lithium:** `mixin.world.game_events.dispatch=false` in `config/lithium.properties`, on the server only. Lithium 0.15.4 can keep unloaded chunks forever (Lithium issue 783, confirmed by its developer, no fixed release for 1.21.1). The local test did not show a clear difference with it.

### Cosmiq 0.6.1
- **Cosmiq 0.6.0 to 0.6.1** (`cosmiq-0.6.1-1.21.1-neoforge.jar`, Modrinth version `foXoiZQU`). Still client only, no new dependencies.
- Tested by letting a test client's own updater take it from 8.8.6 to 8.8.7: it replaced the old Cosmiq and Early Fixes jars, joined the local server, and chat rendered normally.
- **Known Cosmiq bug, not new:** opening the Wardrobe can crash the game on 1.21.1 (`"minecraft" is null` in `AutoIdleController.screenSample`, called from `WardrobeQuickMenuScreen.added()`). `added()` runs before the game sets the screen's `minecraft` field. 0.6.0 has the same code and the same crash. It needs a fix in Cosmiq.
- The launch that installs 8.8.7 still runs the old Early Fixes, so ZGC stays on until the next launch.

### Checked and not a leak
- Client: 8 trips to the Nether and back settled at +160 MB and stopped growing; visiting 16 new areas twice grew 7 MB between rounds.
- Server: C2ME leaves chunks loaded while nothing else happens; they unload once other chunks load, and the count did not grow with new areas.

### Tried and left out
- ModernFix `clear_mixin_classinfo` (about 200 MB of Mixin data): it fails in this pack, because it force-loads a class that needs ComputerCraft, and then frees nothing.
- ModernFix `dynamic_resources` could save more, but changes how every model loads. Not tested.
- Still there: about 690 MB (with ZGC) of opened mod jars and the jars inside them, held by the mod loader.

## 37. Crash and building fixes, no hammered sheets, ragdoll key stays down (Server Fixes 1.12.0, server-only)

### Server crash on Alex's Caves sulfur buds
- **What was wrong:** `Cannot get property waterlogged ... in Block{alexscaves:sulfur_bud_large}` stopped Survival on Nov 24, Nov 25 (twice) and Dec 29. Sulfur buds and uranium rods keep their water or acid in their own `liquid_logged` property, and Alex's Caves' code for taking it out still has the 1.20 method signature. In 1.21 nothing calls it, so vanilla's version ran and threw. Flowing Fluids hit it when it levelled a full bud with shallower water next to it. A dispenser with a bucket did the same.
- **Why 1.2.1 didn't stop it:** that guard only covered one of the two places where Flowing Fluids takes water out of a block. It also left the water in the bud. It is removed.
- **Fix:** Server Fixes 1.12.0 sends the 1.21 call to the block's own code (`AlexsCavesLiquidPickupMixin`), so the water or acid comes out properly.
- **Tested on the local server:** sulfur buds of every size, the cluster and the uranium rod, with fresh water, salt water and acid. Flowing Fluids lowering the level, a bucket or pump, and a dispenser all crashed on 1.11.0 and drain the block with the fix. Of 3,530 blocks that can hold liquid, no other block has this problem.
- **Not covered:** the mod is server-only. By the code, a player who uses a bucket on a wet sulfur bud can still crash their own game (not tested).

### Planks turning into pressure plates (`config/createfood-server.toml`)
- **What was wrong:** Create: Food 3.1.0's "display interactions" combine the held item with the clicked block using any 2x1 crafting recipe, whether or not the block is food. Planks on planks became a pressure plate, stone on stone a stone pressure plate. 147 blocks have such a recipe with themselves (wool to carpet, slabs to full blocks).
- **Fix:** `enable_display_interactions = false` on Survival and Creative. This also turns off adding ingredients to placed food, pouring drinks into or out of it, and dipping food in the large bowl.
- **Tested on the local server:** 56 of 56 plank clicks became plates with it on, 0 of 56 with it off. The running server picked up the edited file without a restart.
- Singleplayer still has it on: `pack/config/createfood-server.toml` has the mod's older layout, without this setting.

### Sheets only from pressing (`ZZ-CCH-Reforged-Balance`)
- Create Diesel Generators' hammer could turn ingots into sheets by hand. All six `createdieselgenerators:hammering` recipes are off: iron, copper, gold, brass, zinc and electrum. The hammer can still be crafted; used on an ingot it does nothing and the ingot is kept.
- All six sheets still have their pressing recipe.

### Ragdoll key stays down
- **What was wrong:** the 10 second safety timeout from section 24 also ended ragdolls that players started themselves with the key.
- **Fix:** `RagdollKeyStaysDownMixin` gives ragdolls started with the key the mod's own "never" end rule. They last until Shift, death or leaving the server. Being knocked down still ends after 10 seconds. Switch: `ragdollKeyStaysDown` in `config/celeste_server_fixes.json` (default true, restart to apply).
- **Tested on the local server with simulated players:** the key held for 1300 ticks (65 s) until Shift was pressed, then ended 1 tick later. With the switch off the key ended at 200 ticks, and a knockdown at 210. Leaving the server while down left no ragdoll behind.

## 38. Pack 8.9.0: FTB Chunks replaces Open Parties and Claims (needs Server Fixes 1.13.0)

- **Teams and claims are one system now.** A claimed chunk belongs to the FTB team of whoever claimed it, so everyone in the team can build there and share the limit. A player without a team has their own one-person team.
- **Old claims are not carried over** (62 chunks on Survival, 18 on Creative). Their data stays in the world folder unused.

| | Before (OPAC) | Now (FTB Chunks) |
|---|---|---|
| Claims | 100 per player | 100 per player, added up for the team |
| Force-loaded chunks | 1 per player, only while online | 1 per player, added up for the team, only while a member is online |
| Nether and End | no claims | no claims |
| Unused claims run out | after 21 days | after 21 days without anyone from the team |
| Allies | full access | may build and use blocks (each team can change this) |

**Also removed: Freecam** (client only; nothing else needs it). Early Fixes 1.0.16 deletes leftover `open-parties-and-claims-*.jar` and `freecam-*.jar` files at launch, because unsup only deletes files it installed itself.

### For players
- **M** opens Xaero's map as before. Claims show on it and on the minimap; right-click the map to claim, unclaim or force-load.
- **'** (apostrophe, the old OPAC menu key) opens FTB's claim manager. The inventory has buttons for the map, the claim manager and teams.
- FTB's own minimap, death waypoints and in-world waypoints are off, because Xaero's maps already do that. FTB's map, zoom in and zoom out keys have no default (M was taken).

### Settings
- `config/ftbchunks-world.snbt` on the server (copy in `server/config/`; `pack/config/` has the same for singleplayer). The copies are complete files as the mod writes them, so it doesn't rewrite them.
- `config/aeroclaims-server.toml`: `claimProvider = "FTB_CHUNKS"` (was `OPAC`). Slots moved to a ship come off the team's limit. `pack/config/` keeps its old copy, so in singleplayer ships can't take claim slots.
- **Admins:** `/ftbteams server create Spawn`, then `/ftbchunks admin claim_as Spawn#<code> <radius in blocks>` claims an area for the server. Press Tab after `claim_as` for the full name; plain `Spawn` isn't found. `/ftbchunks admin extra_claim_chunks <player> add <number>` raises a player's limit.

### Added protection (`claimGuard` in `config/celeste_server_fixes.json`, default true)
FTB Chunks itself stops players, explosions and pistons. On its own it let strangers' machines, fire and mobs into claims, which OPAC did not. Server Fixes 1.13.0 adds:
- Create drills, saws, harvesters, ploughs, rollers, moving contraptions, mechanical arms, open pipes, schematicannons and dispensers may only change a claim from inside a claim of the same team, or when the team made block editing public.
- Fire, pressure plates, hostile mobs breaking blocks, strangers hurting animals and villagers, and explosions hurting animals, item frames and armor stands.
- Create's settings screens, toolboxes, wrench menu, super glue and chests on contraptions.

Without FTB Chunks installed it does nothing.

### Tested on local servers
- About 55 checks with an owner, a team mate and a stranger, each one also run on unclaimed land to prove the setup does something. Open Parties and FTB Chunks with the guard gave the same result, except for two that are better now: a schematicannon outside can't print into a claim, and your own deployer works across your own border.
- The full pack without Open Parties starts, and claims are protected the same way there.
- Moving 5 claim slots to a ship takes 5 off the team's limit, and moving them back returns them.
- Client: claims show on Xaero's minimap and world map, claiming from the world map works, M opens Xaero's map and ' opens the claim manager.

### Same as before, not fixed
- Water still flows into claims (Flowing Fluids ignores both claim mods).
- Solid cannon shots still break some blocks in claims (11 of about 30 in the test, with either mod). HE shells don't.
- Not tested: trains and minecart contraptions driving into a claim, and rollers laying blocks.

## 39. Icy's Better Horses 2.1.8 -> 2.5.1 (pack 8.9.0, client and server)

**Everyone has to update together with the server.**

### What's new for players
- Donkeys, mules, wild horses and undead horses are now proper breeds with their own abilities, like the horses already were.
- Mounted bandits: half of all pillager patrols, and part of raids from the second wave. Kill the rider and you can tame the horse.
- A Wrangler villager with a house in newly generated villages. Old villages don't get one.
- Undead horses spawn at night and can be tamed.
- Stagecoach pulled by two horses: up to 126 storage slots and a bed that sets your spawn.
- Horseshoe enchantments, a new handbook, and a jump bonus from bonding of 10% per step instead of 15%.
- Fixes, such as whistled horses vanishing.

### What happens to animals that already exist
Vanilla donkeys, mules, skeleton horses and zombie horses turn into the new breeds the first time they load. **This can't be undone**, so keep a world backup from before the update.

Tested by making animals on 2.1.8 and opening the same world on 2.5.1:
- All kept their name, owner, tamed state and saddle. Horses kept breed, coat, speed and jump.
- The donkey and the mule kept everything in their chests (items move to the first slots).
- Same result in the full pack for a donkey and a mule. A called-in bandit patrol spawned and rode there without errors.
- Health was the only loss: 53 to 50 for the donkey and mule, 15 to 7 for the skeleton horse, 15 to 5 for the zombie horse. The donkey got slightly faster.

### Settings
- `config/icys-better-horses.json` keeps the old choices and gains the new options, all on their defaults.
- The mod replaces six vanilla enchantments (Depth Strider, Feather Falling, Frost Walker, Knockback, Respiration, Soul Speed) with copies that also fit horse gear. Values are vanilla, and nothing else in the pack changes these six.
- It no longer needs GeckoLib (other mods still do) or Modonomicon. **Nothing in the pack needs Modonomicon any more**; it is still installed.

## 40. Celeste Client Fixes 1.0.1: joining a world could fail (pack 8.9.0, client-only)

Since 8.8.7, Client Fixes frees unused mod annotation records about 5 seconds after loading. NeoForge reads the same records on another thread the first time a world or server is joined. If both happened at once, the join failed, and every later join failed too until the game was restarted. Found on a slow test run; it should be rare on a normal PC.

1.0.1 lets NeoForge finish reading first, and only cleans up on the title screen or well after a join. It frees the same amount of memory.

## 41. Salty Sea 0.1.1 (pack 8.9.0, client and server)

`salty-sea-1.21.1-0.1.1.jar` replaces 0.1.0 on the server and every client. Source: [CelesteRed/Salty-Sea](https://github.com/CelesteRed/Salty-Sea).

- **BlueMap shows salt water as normal water.** It only knew `minecraft:water`, so the sea looked empty and grey. Plants and blocks holding salt water count as waterlogged. **After the update, run `/bluemap force-update <map>` once**; areas already drawn keep the old look until then.
- **Kelp doesn't grow in salt water**, vanilla or Hybrid Aquatic, and bone meal does nothing there. It can still be placed block by block, and kelp that generated in the sea stays. Hybrid Aquatic's kelp used to grow into the partly full top layer of the sea, where Flowing Fluids levelled the water and broke it into an item, over and over. New setting: `[plants] kelpGrows = false` in `config/saltysea-common.toml` (added to the existing file by itself).
- **No flicker when placing plants and blocks in the sea.** Seagrass, kelp, slabs, stairs and sea pickles hold salt water from the first frame instead of flashing fresh water.
- **Blocks the server places in salt water reach players.** Before, grown kelp for example stayed invisible until the chunk was sent again.
- **Not changed:** Hybrid Aquatic's kelp still breaks into items over and over in *fresh* water that isn't completely full.
- Tested: 9 kelp in salt water dropped up to 40 item stacks before and none now, also with the full pack.
- Tested with the full 8.9.0 pack in singleplayer and joined to a server: seagrass and kelp placed in salt water held salt water in the same tick and stayed that way, and bone meal on the kelp did nothing. A leftover 0.1.0 jar next to 0.1.1 is harmless; the game picks the newer one.

## 42. Cosmiq 0.6.2 (pack 8.9.0, client-only)

- **Cosmiq 0.6.1 to 0.6.2** (`cosmiq-0.6.2-1.21.1-neoforge.jar`, Modrinth version `lHwlmQ2P`). Still client only, no new dependencies.
- It fixes the Wardrobe crash on 1.21.1 noted in section 36. Tested: the Wardrobe and the overlay open in singleplayer and on a server, without being signed in to Cosmiq.
- With telemetry on, Cosmiq now also sends error reports. Players can turn it off in Cosmiq's settings.
