#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

echo "=== 1. Android Security Skill Audit (Merged Manifests) ==="
grep -rnE 'android:exported="true"|usesCleartextTraffic|allowBackup' \
  "$ROOT_DIR"/app/src/main/AndroidManifest.xml \
  "$ROOT_DIR"/feature/*/src/main/AndroidManifest.xml 2>/dev/null || true

echo ""
echo "=== 2. Play Policy Automation Check (targetSdk & Permissions) ==="
grep -rn '<uses-permission' \
  "$ROOT_DIR"/app/src/main/AndroidManifest.xml \
  "$ROOT_DIR"/feature/*/src/main/AndroidManifest.xml 2>/dev/null || echo "No extra permissions declared."

echo ""
echo "=== 3. Runtime Defence: Play Integrity Gate Test ==="
echo "Run: ./gradlew :feature:explore:testDebugUnitTest --tests \"*PlayIntegrityToolGateTest*\""
