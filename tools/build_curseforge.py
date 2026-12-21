#!/usr/bin/env python3
"""Build a CurseForge App import zip of the pack as it is right now.

Usage:  python3 tools/build_curseforge.py [--jar-dir DIR ...]
        -> dist/Celeste-Create-Hell-<version>-curseforge.zip

The CurseForge App can only download CurseForge files, so:
  - mods whose .pw.toml has [update.curseforge] go into manifest.json (the app downloads them),
  - every other download (Modrinth) is bundled under overrides/, checked against its sha512,
  - raw pack files, unsup.jar, unsup.ini and servers.dat go under overrides/ like in the .mrpack.
Server-only mods are left out. unsup keeps the instance in sync with pack/ on GitHub afterwards.
--jar-dir points at folders (for example a test instance's mods/) to copy matching jars from
instead of downloading them; downloads are cached in dist/.cache/.
"""
import hashlib
import json
import pathlib
import sys
import tomllib
import urllib.request
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
PACK = ROOT / "pack"
LAUNCHER = ROOT / "launcher"
DIST = ROOT / "dist"
CACHE = DIST / ".cache"
UA = {"User-Agent": "CelesteRed/Celeste-Create-Hell curseforge builder"}


def sha512(data):
    return hashlib.sha512(data).hexdigest()


def fetch(meta, jar_dirs):
    want = meta["download"]["hash"]
    if meta["download"].get("hash-format", "sha512") != "sha512":
        sys.exit(f"{meta['filename']}: only sha512 hashes are supported")
    for d in jar_dirs:
        p = d / meta["filename"]
        if p.is_file():
            data = p.read_bytes()
            if sha512(data) == want:
                return data
    cached = CACHE / want
    if cached.is_file():
        return cached.read_bytes()
    req = urllib.request.Request(meta["download"]["url"], headers=UA)
    with urllib.request.urlopen(req, timeout=300) as r:
        data = r.read()
    if sha512(data) != want:
        sys.exit(f"{meta['filename']}: sha512 mismatch from {meta['download']['url']}")
    CACHE.mkdir(parents=True, exist_ok=True)
    cached.write_bytes(data)
    return data


def main():
    args = sys.argv[1:]
    jar_dirs = [pathlib.Path(a) for i, a in enumerate(args) if i > 0 and args[i - 1] == "--jar-dir"]
    pack = tomllib.loads((PACK / "pack.toml").read_text("utf-8"))
    index = tomllib.loads((PACK / pack["index"]["file"]).read_text("utf-8"))
    version = pack["version"]
    loader = next(k for k in ("neoforge", "forge", "fabric", "quilt") if k in pack["versions"])

    files, bundled, raw = [], [], []
    for entry in index["files"]:
        rel = entry["file"]
        if not entry.get("metafile"):
            raw.append(rel)
            continue
        meta = tomllib.loads((PACK / rel).read_text("utf-8"))
        if meta.get("side", "both") == "server":
            continue
        cf = meta.get("update", {}).get("curseforge")
        if cf:
            files.append({"projectID": int(cf["project-id"]), "fileID": int(cf["file-id"]), "required": True})
        else:
            bundled.append((str(pathlib.PurePosixPath(rel).parent / meta["filename"]), meta))

    manifest = {
        "minecraft": {
            "version": pack["versions"]["minecraft"],
            "modLoaders": [{"id": f"{loader}-{pack['versions'][loader]}", "primary": True}],
        },
        "manifestType": "minecraftModpack",
        "manifestVersion": 1,
        "name": pack["name"],
        "version": version,
        "author": pack.get("author", ""),
        "files": sorted(files, key=lambda f: f["projectID"]),
        "overrides": "overrides",
    }

    DIST.mkdir(exist_ok=True)
    out = DIST / f"Celeste-Create-Hell-{version}-curseforge.zip"
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("manifest.json", json.dumps(manifest, indent=2))
        for path, meta in sorted(bundled):
            # jars are already compressed; storing them keeps the build fast
            z.writestr(zipfile.ZipInfo(f"overrides/{path}", date_time=(1980, 1, 1, 0, 0, 0)),
                       fetch(meta, jar_dirs), compress_type=zipfile.ZIP_STORED)
        for rel in raw:
            z.write(PACK / rel, f"overrides/{rel}")
        z.write(LAUNCHER / "unsup.jar", "overrides/unsup.jar")
        z.write(LAUNCHER / "unsup.ini", "overrides/unsup.ini")
        z.write(LAUNCHER / "servers.dat", "overrides/servers.dat")
    size = out.stat().st_size / 1e6
    print(f"Wrote {out} ({size:.0f} MB): {len(files)} CurseForge downloads in manifest.json, "
          f"{len(bundled)} bundled downloads, {len(raw) + 3} other override files")


if __name__ == "__main__":
    main()
