#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MANIFEST="$ROOT_DIR/app/src/main/AndroidManifest.xml"

case "${1:-}" in
  --plant)
    if ! grep -q 'android:usesCleartextTraffic="true"' "$MANIFEST"; then
      python3 -c '
from pathlib import Path
p = Path("'"$MANIFEST"'")
text = p.read_text()
target = "android:allowBackup=\"true\""
replacement = "android:allowBackup=\"true\"\n        android:usesCleartextTraffic=\"true\""
assert target in text, "Target not found in AndroidManifest.xml"
p.write_text(text.replace(target, replacement, 1))
'
    fi
    echo "=== Planted cleartext traffic vulnerability ==="
    git -C "$ROOT_DIR" diff app/src/main/AndroidManifest.xml
    ;;
  --audit)
    "$ROOT_DIR/scripts/demo-security.sh"
    ;;
  --revert)
    git -C "$ROOT_DIR" checkout -- app/src/main/AndroidManifest.xml
    echo "=== Reverted app/src/main/AndroidManifest.xml ==="
    git -C "$ROOT_DIR" status --short app/src/main/AndroidManifest.xml
    ;;
  *)
    echo "Usage: $0 [--plant | --audit | --revert]"
    exit 1
    ;;
esac
