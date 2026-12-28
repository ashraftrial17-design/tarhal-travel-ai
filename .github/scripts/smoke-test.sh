#!/usr/bin/env bash
# Install the debug APK on a running emulator, launch it and fail on a crash.
set -euo pipefail
APK="$1"
PKG=com.tirhal.ai
mkdir -p smoke
adb install -r "$APK"
adb logcat -c
adb shell am start -W -n "$PKG/.MainActivity"
sleep 20
adb logcat -d > smoke/logcat.txt
adb exec-out screencap -p > smoke/screen.png
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml smoke/ui.xml
echo "--- Visible text:"
grep -oE '(text|content-desc)="[^"]+"' smoke/ui.xml | head -40 || true
if grep -A20 'FATAL EXCEPTION' smoke/logcat.txt; then echo "App crashed"; exit 1; fi
adb shell pidof "$PKG" || { echo "App process is not running"; exit 1; }
echo "Smoke test passed"
