#!/usr/bin/env bash
set -euo pipefail
mkdir -p build/emulator-frames
adb install -r build/Snakes-0.12.apk
adb shell wm size 720x1600
adb shell wm density 320
adb logcat -c
adb shell am force-stop io.monazite.snakes
capture(){
  local level="$1" mode="$2" ticks="$3" name="$4"
  echo "Capturing $name ($level / camera $mode / ticks $ticks)"
  adb shell am start -W -f 0x20000000 -n io.monazite.snakes/.Main --es probe_name "$name" --es probe_level "$level" --ei probe_camera "$mode" --ei probe_ticks "$ticks"
  if [[ "$ticks" -ge 0 ]]; then
    marker="ready name=$name camera=$mode ticks=$ticks"
    ready=0
    for attempt in $(seq 1 60); do
      if adb logcat -d -s SnakesProbe:I | grep -F "$marker" >/dev/null; then ready=1; break; fi
      sleep 1
    done
    [[ "$ready" == 1 ]] || { echo "GL probe frame not ready: $marker" >&2; exit 1; }
    adb logcat -d -s SnakesProbe:I | grep -F "$marker"
    sleep 1
  else
    sleep 3
  fi
  adb shell pidof io.monazite.snakes
  adb exec-out screencap -p > "build/emulator-frames/$name.png"
}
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
