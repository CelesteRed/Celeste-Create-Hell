<p align="center">
  <img src="assets/icon.png" alt="Celeste Create Hell" width="160">
</p>

<h1 align="center">Celeste Create Hell</h1>

<p align="center">A brutal Create modpack for Minecraft 1.21.1 (NeoForge). Hard machines, hard survival, harsh weather.</p>

<p align="center">
  <a href="https://modrinth.com/modpack/celeste-create-hell">Modrinth</a> ·
  <a href="https://github.com/CelesteRed/Celeste-Create-Hell/releases/latest">Latest release</a>
</p>

## How to install

You need the [Modrinth App](https://modrinth.com/app).

**Option 1: from Modrinth (easiest)**
1. Open the Modrinth App and search for **Celeste Create Hell**, or open the [Modrinth page](https://modrinth.com/modpack/celeste-create-hell).
2. Click **Install**.
3. Press **Play**.

**Option 2: from GitHub**
1. Download the newest `Celeste-Create-Hell-<version>.mrpack` from [Releases](https://github.com/CelesteRed/Celeste-Create-Hell/releases/latest).
2. In the Modrinth App, click **+** (Create an instance), choose **Import from file**, and pick the `.mrpack` file.
3. Press **Play**.

**Tips**
- Give Minecraft at least **8 GB** of memory: instance **Settings → Java and memory**. Less than 6 GB causes low FPS and stutter, and the game shows a reminder at launch.
- **Low FPS?** Since 8.6.0 the pack has no weather or particle mods, so rain, snow and storms look like vanilla. Setting **Video Settings → Particles** to *Decreased* or *Minimal* helps more.
- The first launch downloads the latest files and can take a few minutes. A small Celeste Create Hell window shows the progress.
- After that, the pack **updates itself every time you launch**. You never need to reinstall to get updates.
- Your own extra mods, worlds and settings are never touched by updates.

### Joining the server

Add the server address you were given under **Multiplayer → Add Server**. Your pack version has to match the server's, and auto-update keeps it matched for you.

### Something went wrong?

- **"Updater error" on launch:** press **OK**. The game starts on the previous version and updates next time. This usually means an update was pushed a few minutes ago.
- **Crash or missing mods:** close the game and launch again so the updater can finish. If it still fails, send your `logs/latest.log` to Celeste.

---

## Technical details (for pack maintainers)

To build a new `.mrpack`: `python3 tools/build_mrpack.py` (or `--modrinth` for the Modrinth upload) → `dist/`. An old `.mrpack` still works, because unsup brings it up to date on first launch.


Players' installs **update themselves from this repo every time they launch**, so a fix pushed here reaches everyone on their next launch, with no new Modrinth upload and no reinstall.

### How auto-updating works

```
Modrinth App starts the game
  └─ Relauncher (mod) reads config/relauncher/config.cfg and restarts Java with -javaagent:unsup.jar
       ├─ celeste-early-fixes runs first: repairs the restart arguments and adds per-machine tweaks
       └─ restarted Java: unsup syncs the instance with pack/ on GitHub (usually a few seconds),
          then Minecraft loads the updated mods
```

| Piece | What it does |
|---|---|
| `pack/` | The modpack in packwiz format (managed with `tools/pack_tool.py`; packwiz itself isn't needed). unsup reads `pack/pack.toml` from the `main` branch. |
| `launcher/unsup.jar`, `launcher/unsup.ini` | The updater ([unsup](https://modrinth.com/mod/unsup) 1.2.8, from Modrinth) and its settings: pack address, Celeste colours and icon, `behavior=semi`. They sit in each player's instance folder. They are **not** part of `pack/`, so a bad push can never break the updater's own settings. |
| `pack/config/relauncher/config.cfg` | Tells [Relauncher](https://modrinth.com/mod/relauncher) to restart Java with unsup attached. The Modrinth App can't set Java arguments from a modpack, so this is what makes unsup run. |
| `client-fixes/` | Source of `celeste-client-fixes`, our client-only mod that frees memory after loading (`client-fixes/build.sh`). The built jar lives in `pack/mods/`. |
| `early-fixes/` | Source of `celeste-early-fixes`, our own small jar (see below). The built jar lives in `pack/mods/`. |
| `tools/build_mrpack.py` | Builds the `.mrpack` new players import. |

`behavior=semi` means updates install without asking. unsup only asks the player when an update would overwrite a file they edited themselves. Files that aren't part of the pack (a player's own extra mods, worlds, options.txt) are never touched. unsup only deletes files it installed.

### Making a quick fix

Run from the repo root:

```sh
python3 tools/pack_tool.py add <slug> <version-id> [both|client|server]   # add or update a Modrinth mod
rm pack/mods/<mod>.pw.toml                                                 # remove a mod (leave its config files, see below)
# editing a config: just edit the file under pack/config/
python3 tools/pack_tool.py refresh       # ALWAYS run before committing: rebuilds index.toml hashes
```

Then bump `version` in `pack/pack.toml`, commit and push to `main`. Players get it on their next launch.

GitHub caches each raw file for up to 5 minutes. Someone who launches in the first few minutes after a push can get a mix of old and new files, and see an "Updater error". Pressing **OK** starts the game on the previous version, and the next launch picks up the update. So wait ~5 minutes after pushing before you test.

Rules that keep players safe:
- **Never push without `python3 tools/pack_tool.py refresh`.** A stale `index.toml` makes unsup fail the update.
- **Be careful with `config/relauncher/config.cfg`, `relauncher.pw.toml` and `celeste-early-fixes-*.jar`.** They run *before* unsup. If a change there stops the restart, unsup never runs, so it can't download the fix. Test those on your own instance first.
- Mark mods that must not be on players' PCs with `side = "server"` in their `.pw.toml`, and client-only mods with `side = "client"`.
- **When you remove a mod, leave its config files in `pack/config/`.** Many mods rewrite their config while the game runs. If the pack then deletes the file, unsup sees a file "the player changed" and stops the launch to ask about it. A leftover config without its mod does nothing.
- **Don't add a config file the mod already generated on players' PCs** (for example a `*-common.toml` that wasn't in the pack before). unsup asks every player about it ("created by you and in this update"). Put server settings in `server/config/` and on the server instead.

### celeste-early-fixes

A tiny jar in `pack/mods/`. It isn't a normal mod: it hooks into the launch before Minecraft loads.

1. **Sodium + NVIDIA restart fix.** On NVIDIA cards Sodium overwrites the process command line, so the graphics driver doesn't apply its Minecraft profile. Relauncher reads that same command line to restart the game, so the restarted game would get garbage arguments. The jar puts the real command line back after the early loading window has made its OpenGL context and before Relauncher reads it. The restarted game applies Sodium's workaround again by itself.
2. **Restarts the game through Relauncher itself**, with Relauncher's config arguments (the unsup javaagent) plus per-machine tweaks. It runs from ModLauncher's `onLoad`, which always comes before Relauncher's own restart. It deliberately doesn't register as a Relauncher SPI provider: Relauncher would load it through a `URLClassLoader`, which on Windows locks the jar for the whole session (the original process stays alive while the restarted game runs), so unsup could never update it. The per-machine tweaks:
   - Switches to **Generational ZGC** (less stutter) on machines with 8+ CPU threads, 16 GB+ RAM and 12 GB+ given to Minecraft (ZGC needs about a third more memory for the same game, so with 8 GB it filled the heap right after joining), and turns on string deduplication. It never overrides a collector the player set; two collectors would stop Java from starting.
   - On **laptops with integrated + dedicated graphics**, sets Windows' per-app GPU choice for Minecraft's Java to "high performance". It only does this when both kinds of GPU are present and the player hasn't already chosen one in *Settings > Display > Graphics*.
   - Logs a warning when the memory slider is too high (over 75% of RAM) or too low (under 6 GB).
   - One-time key binding fixes for existing players, before Minecraft reads `options.txt` (each runs once and only if the key is still on the old value): Voice Chat's Hide Icons moved off H, which is Ragdoll. In 1.0.11, once per instance, every key binding is set to the pack's set (CelesteRed's binds, `keybinds-2026-12.txt` in the jar); later updates never change a player's keys again. New installs get the same set through `config/defaultoptions/keybindings.txt`.
   - On Windows, shows a pop-up when Minecraft has under 6 GB on a PC with 12 GB+ RAM, saying how to raise the memory slider. It's a separate PowerShell process, so it never delays the launch, and it shows at most once a week per memory setting (`memoryWarning=false` turns it off).
   - It doesn't change memory (`-Xmx`): Relauncher puts extra arguments before the launcher's, so the launcher's value always wins.
3. **Puts back missing pack files.** unsup only downloads files that changed between pack versions; it never checks that files it installed earlier are still there. Updating an instance in the Modrinth App (for example from the full `.mrpack` to the Modrinth-listed one) deletes every file the old `.mrpack` brought along, including the GitHub-only mods, while unsup's state still lists them, so the server then refuses the player with a mod mismatch. Before the restart, the jar removes every file that's missing on disk from `.unsup-state.json` (saving the old one as `.unsup-state.json.bak`) and clears its index hash. unsup then downloads those files again in the same launch.

Players can turn parts 1 and 2 off in `config/celeste-early-fixes.properties`. The jar catches every error and falls back to launching normally.

Rebuild after changing the source (needs JDK 17+), then refresh the pack:

```powershell
powershell -ExecutionPolicy Bypass -File early-fixes\build.ps1
python3 tools/pack_tool.py refresh
```

Bump `$Version` in `build.ps1` for each release, so the jar's file name changes and unsup swaps it.

### Server

The pack also lists server-only mods (`side = "server"`). The server can sync from the same pack: put `unsup.jar` and an `unsup.ini` (same `source=`, but `force_env=server` and no `[branding]`) in the server folder, then add `-javaagent:unsup.jar` to the Pterodactyl startup command. That isn't set up yet.

### Official server

The live server runs on wings1 (Pterodactyl server `235d0353`). Its "hellish" balance lives in three places:

- `config/create-server.toml` and the other `*-server.toml` / `*-common.toml` files. `pack/config/` holds the same copies, so singleplayer matches the server.
- World datapacks in `world/datapacks/`; copies are in `server/datapacks/`:
  - `CCH4.2.zip`: Create Rebalanced
  - `CAR3.0.zip`: Create Aero Rebalanced
  - `CGunsmithCCHRebalance1.0.zip`: no mass bullet crafting
  - `LetsDoVineryRebalanced2.0.zip`, `NoMoreTemplateCrafting.zip`, `QuickFixes`, `HarderAuroRecipes1.2.zip`, `HigherHeights`
  - `CCH-Season-Terrain` (spawn lake, rivers, sky islands) and `CCH-Ores` (ore heights); see `server/SEASON_RESET.md`
  - `ZZ-CCH-Reforged-Balance/`: fixes recipes in the packs above that broke on 1.21.1, and balances the new mods' content
  - `CCH-Salty-Sea/`: Salty Sea pack settings (salt water counts as not-water for Celeste Server Fixes, brine isn't water, Create Food can't make salt from fresh water); see `server/BALANCE_CHANGES.md` section 31
- Server-only mods: antixray, reducedores, reducedloot, Xaero's map server utils, CPM, plus the `side = "server"` mods in `pack/mods/`.
- Teams and claims: FTB Teams is the only team system and FTB Chunks does the chunk claims, which belong to the team. Aeronautics Claims (ship claims) checks FTB teams and takes its slots from FTB Chunks. Claim rules are in `config/ftbchunks-world.snbt` (`pack/config/` has the same settings for singleplayer). Celeste Server Fixes adds the protection FTB Chunks lacks (Create machines, fire, mobs and more; `claimGuard` in `config/celeste_server_fixes.json`). The server's `config/ftbchunks-world.snbt` and `config/aeroclaims-server.toml` are copied in `server/config/`. The copy of `aeroclaims-server.toml` in `pack/config/` is older and stays as it is, because clients rewrite it. Open Parties and Claims is gone; its config files stay behind and do nothing (see `server/BALANCE_CHANGES.md` section 38).

### Notes

- Every mod, resource pack, shader and datapack in `pack/` is downloaded from Modrinth. The exceptions are `celeste-early-fixes` and Salty Sea (our own jars; Salty Sea's source is [CelesteRed/Salty-Sea](https://github.com/CelesteRed/Salty-Sea)) and a few openly licensed mods that are not on Modrinth (Lumen Rigs and Neon Glowsticks from GitHub; Sable Trees, MrCrayfish's Furniture Mod: Refurbished and its library Framework, Create: Aero Missiles and its library Create: PetroPower, Create: Ship Glue and AllTheLeaks from CurseForge, all MIT except Framework (LGPL-2.1)), plus Living Wind from CurseForge, which is all rights reserved but its owner allows it in modpacks. Those are bundled in the full `.mrpack` and left out of the Modrinth one; unsup downloads them on first launch. The only other bundled files are configs, the emotes in `emotes/`, and the shader settings `.txt` files.
- FTB Teams, FTB Chunks, FTB Library, FTB Chunks Claims for Xaero's Maps and Create: Simulated Missiles are all rights reserved, and Create: AeroWarptics is CC BY-NC-SA. They're only on CurseForge, so they aren't bundled: their `.pw.toml` files point at CurseForge's CDN (`mediafilez.forgecdn.net`). They aren't in either `.mrpack`; unsup downloads them on first launch.
- `python3 tools/build_curseforge.py [--jar-dir <instance>/mods]` builds a CurseForge App import zip (`dist/…-curseforge.zip`): the CurseForge-hosted mods go in `manifest.json`, every Modrinth download is bundled under `overrides/`, plus unsup like the `.mrpack`.
- `datapacks/` holds two world datapacks (Higher Heights, No More Template Crafting). `moonlight-global-datapacks/` holds No Void Structures, which Moonlight loads into every world. It replaces the "mod" version of No Void Structures, which only existed because the Modrinth App wraps datapacks as mods.
- Server-only mods that aren't on Modrinth (Duplicationless and Fluidium from CurseForge, plus Starsoul's own server mods) aren't in the pack. Add them to the server by hand.
