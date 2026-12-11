#!/usr/bin/env bash
# .Neo-Client installer for macOS / Linux: copies the .Neo-Client folder into <minecraft>/versions
# Usage: ./install.sh [path-to-minecraft-dir]
# Default dir: macOS ~/Library/Application Support/minecraft, Linux ~/.minecraft
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# Release zip: "$HERE/.Neo-Client/.Neo-Client.json". Repository checkout, or the zip
# extracted straight into versions/.Neo-Client: "$HERE/.Neo-Client.json".
if [ -f "$HERE/.Neo-Client/.Neo-Client.json" ]; then
  SRC="$HERE/.Neo-Client/.Neo-Client.json"
else
  SRC="$HERE/.Neo-Client.json"
fi

if [ "${1:-}" != "" ]; then
  MC="$1"
elif [ "$(uname -s)" = "Darwin" ]; then
  MC="$HOME/Library/Application Support/minecraft"
else
  MC="$HOME/.minecraft"
fi

[ -d "$MC" ] || { echo "minecraft dir not found: $MC (pass it as the first argument)" >&2; exit 1; }
[ -f "$SRC" ] || { echo "missing: $HERE/.Neo-Client/.Neo-Client.json" >&2; exit 1; }

# pgrep -x compares only the first 15 characters of the process name, so match the command line instead
if pgrep -f "minecraft-launcher" >/dev/null 2>&1 || pgrep -f "Minecraft Launcher" >/dev/null 2>&1; then
  echo "Minecraft Launcher seems to be running. Close it completely and run again." >&2
  exit 1
fi

DEST="$MC/versions/.Neo-Client/.Neo-Client.json"
mkdir -p "$MC/versions/.Neo-Client"
# When this script already sits in versions/.Neo-Client, the JSON is in place: nothing to copy
if [ "$(cd "$(dirname "$SRC")" && pwd -P)/.Neo-Client.json" != "$(cd "$MC/versions/.Neo-Client" && pwd -P)/.Neo-Client.json" ]; then
  cp "$SRC" "$DEST"
fi
echo "OK: $MC/versions/.Neo-Client/.Neo-Client.json"
