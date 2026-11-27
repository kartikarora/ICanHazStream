#!/usr/bin/env bash
set -euo pipefail

echo "=== 1. List Compose Previews in :core:ui ==="
android preview list --module :core:ui

echo ""
echo "=== 2. Render @Preview headlessly to PNG ==="
android preview render \
  --preview "me.kartikarora.icanhazstream.ui.components.MovieCardPreview" \
  --output ./build/preview_movie_card.png

echo ""
echo "=== 3. Boot fast headless simulator & capture screenshot ==="
android emulator start pixel_9_pro --headless --snapshot quickboot
android emulator screenshot --output ./build/current_screen.png

echo ""
echo "=== 4. Host-offloaded LeakCanary heap analysis ==="
android profiler leakcanary analyze \
  --package me.kartikarora.icanhazstream \
  --dump-heap
