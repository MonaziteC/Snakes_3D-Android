#!/usr/bin/env bash
set -euo pipefail
mkdir -p build/emulator-frames
adb install -r build/Snakes-0.12.apk
adb shell wm size 720x1600
adb shell wm density 320
adb logcat -c
capture(){
  local level="$1" mode="$2" ticks="$3" name="$4"
  adb shell am force-stop io.monazite.snakes
  adb shell am start -W -n io.monazite.snakes/.Main --es probe_level "$level" --ei probe_camera "$mode" --ei probe_ticks "$ticks"
  sleep 3
  adb shell pidof io.monazite.snakes
  adb exec-out screencap -p > "build/emulator-frames/$name.png"
}
# Fixed phase controls; frame at 100 enters decay but has no captured prior frame
# from the same camera in this separate process. Live sequence below supplies history.
for tick in 99 100 132 133; do capture level-01 0 "$tick" "level01-intro-$tick"; done
capture level-03 0 30 opening-wireframe
capture level-03 0 110 opening-transition
for mode in 0 1 2 3 4; do capture level-03 "$mode" 133 "level03-camera$mode"; done
capture level-17 0 133 curved-level17
capture level-03 0 -1 live-level03
sleep 8
adb shell input keyevent 66
adb shell input keyevent 22
sleep 1
adb exec-out screencap -p > build/emulator-frames/level03-moving.png
adb logcat -d -v brief > build/emulator-frames/logcat.txt
if grep -E 'FATAL EXCEPTION|Fatal signal' build/emulator-frames/logcat.txt | grep -q .; then
  grep -A 20 -E 'FATAL EXCEPTION|Fatal signal' build/emulator-frames/logcat.txt || true
  exit 1
fi
# Save actual screenshots as the private release's companion evidence.
python3 -m venv build/visual-venv
build/visual-venv/bin/pip -q install pillow
build/visual-venv/bin/python tools/emulator_visual_check.py
(cd build/emulator-frames && zip -q ../emulator-frames.zip *.png logcat.txt metrics.json)
