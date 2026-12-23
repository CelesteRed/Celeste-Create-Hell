#!/usr/bin/env bash
# Builds celeste-client-fixes.jar (client-only NeoForge 1.21.1 mod). Run from WSL; uses the Windows JDK.
# Needs the Modrinth App's 1.21.1 NeoForge client libraries, and a NeoForge server install for the other library jars.
set -euo pipefail
VERSION=1.0.0
ROOT="$(cd "$(dirname "$0")" && pwd)"
SERVER="${SERVER:-/mnt/c/CelesteTest/server}"
META="${META:-/mnt/c/Users/celes/AppData/Roaming/ModrinthApp/meta/libraries}"
JDK="${JDK:-/mnt/c/Program Files/Eclipse Adoptium/jdk-21.0.10.7-hotspot/bin}"
first() { ls "$@" | head -1; }
JARS=(
  "$(first "$META"/net/neoforged/neoforge/21.1.*/neoforge-*-client.jar)"
  "$(first "$META"/net/neoforged/neoforge/21.1.*/neoforge-*-universal.jar)"
  "$(first "$META"/net/minecraft/client/1.21.1-*/client-*-srg.jar)"
  "$(first "$SERVER"/libraries/net/fabricmc/sponge-mixin/*/sponge-mixin-*.jar)"
  "$(first "$SERVER"/libraries/net/neoforged/bus/*/bus-*.jar)"
  "$(first "$SERVER"/libraries/net/neoforged/mergetool/*/mergetool-*-api.jar)"
  "$(first "$SERVER"/mods/create-1.21.1-*.jar)"
  "$(first "$SERVER"/mods/worldedit-mod-*.jar)"
)
while IFS= read -r j; do JARS+=("$j"); done < <(find "$SERVER/libraries/net/neoforged/fancymodloader" "$SERVER/libraries/org/slf4j" "$SERVER/libraries/org/ow2/asm" "$SERVER/libraries/com/mojang" "$SERVER/libraries/it/unimi" -name '*.jar')
w() { wslpath -w "$1"; }
CP=""; for j in "${JARS[@]}"; do CP+="$(w "$j");"; done
OUT="$ROOT/build"; rm -rf "$OUT"; mkdir -p "$OUT/classes"
SRC=(); while IFS= read -r s; do SRC+=("$(w "$s")"); done < <(find "$ROOT/src/main/java" -name '*.java')
"$JDK/javac.exe" --release 21 -encoding UTF-8 -proc:none -Xlint:-options -cp "$CP" -d "$(w "$OUT/classes")" "${SRC[@]}"
cp -r "$ROOT/src/main/resources/." "$OUT/classes/"
"$JDK/jar.exe" --create --file "$(w "$OUT/celeste-client-fixes-$VERSION.jar")" -C "$(w "$OUT/classes")" .
echo "built $OUT/celeste-client-fixes-$VERSION.jar"
