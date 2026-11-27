#!/usr/bin/env bash
set -euo pipefail

MODE="${1:---spoof}"

case "$MODE" in
  --spoof)
    echo "=== Sending SPOOFED caller intent (invalid-token) ==="
    adb shell am start -S -n me.kartikarora.icanhazstream/.MainActivity \
      --es agent_action clear_watchlist \
      --es caller_package com.evil.spoof \
      --es integrity_token invalid-token
    ;;
  --verified)
    echo "=== Sending VERIFIED caller intent (verified-gemini-token) ==="
    adb shell am start -S -n me.kartikarora.icanhazstream/.MainActivity \
      --es agent_action clear_watchlist \
      --es caller_package com.google.android.apps.bard \
      --es integrity_token verified-gemini-token
    ;;
  *)
    echo "Usage: $0 [--spoof | --verified]"
    exit 1
    ;;
esac
