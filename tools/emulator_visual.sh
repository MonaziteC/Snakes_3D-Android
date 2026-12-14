#!/usr/bin/env bash
set -euo pipefail
mkdir -p build/emulator-frames
adb install -r build/Snakes-0.12.apk
adb shell wm size 720x1600
adb shell wm density 320
adb logcat -c

probe_log(){ adb logcat -d -v raw -s SnakesProbe:I '*:S'; }
input_log(){ adb logcat -d -v raw -s SnakesProbeInput:I '*:S'; }
tap_zone(){
  local case_id="$1" zone="$2" log point ax ay
  for ((i=0; i<48; i++)); do
    log="$(input_log)"
    point="$(awk -v wanted="case=$case_id" -v zone="$zone" '$1=="POINTS"&&$2==wanted{for(i=3;i<=NF;i++)if($i~("^"zone"=")){split($i,p,"=");point=p[2]}} END{print point}' <<<"$log")"
    if [[ "$point" == *,* ]]; then
      IFS=, read -r ax ay <<<"$point"
      echo "ADB touch case=$case_id zone=$zone x=$ax y=$ay"
      adb shell input tap "$ax" "$ay"
      return
    fi
    sleep .25
  done
  printf 'No focus/coordinate frame for case %s\n%s\n' "$case_id" "$log" >&2
  return 1
}
wait_frame(){
  local pattern="$1" log
  for ((i=0; i<48; i++)); do
    log="$(probe_log)"
    if grep -Eq "$pattern" <<<"$log"; then return 0; fi
    sleep .25
  done
  printf 'No rendered frame matching %s\n%s\n' "$pattern" "$log" >&2
  return 1
}
start(){
  local level="$1" mode="$2" ticks="$3" case_id="$4" hold_opening="${5:-true}"
  adb shell am force-stop io.monazite.snakes
  adb shell am start -W -n io.monazite.snakes/.Main --es probe_level "$level" --ei probe_camera "$mode" --ei probe_ticks "$ticks" --ei probe_case "$case_id" --ez probe_wait "$hold_opening"
}
snap(){ adb exec-out screencap -p > "build/emulator-frames/$1.png"; }
capture(){
  local level="$1" mode="$2" ticks="$3" name="$4" case_id="$5"
  start "$level" "$mode" "$ticks" "$case_id"
  wait_frame "^case=$case_id "
  adb shell pidof io.monazite.snakes
  snap "$name"
}
case_id=14
for tick in 99 100 132 133; do
  ((case_id+=1))
  capture level-01 0 "$tick" "level01-intro-$tick" "$case_id"
done
capture level-03 0 30 opening-wireframe 1
capture level-03 0 110 opening-transition 2
for mode in 0 1 2 3 4; do capture level-03 "$mode" 133 "level03-camera$mode" "$((mode+3))"; done
capture level-17 0 133 curved-level17 8
capture level-07 3 133 map-hex07 20
capture level-17 3 133 map-curve17 21
capture level-20 3 133 map-curve-hex20 22
capture level-36_boss6 3 133 map-boss36-holes 23
capture level-01 1 133 object-energy01 24
capture level-23 3 133 object-channel23 25
capture level-03 1 133 object-walls03 26
capture_select(){
  local level="$1" case_id="$2" filename="$3"
  adb shell am force-stop io.monazite.snakes
  adb shell am start -W -n io.monazite.snakes/.Main --es probe_level "$level" --ez probe_select true --ei probe_case "$case_id"
  wait_frame "^case=$case_id .* screen=4 "
  snap "$filename"
}
capture_select bonus_06 27 select-bonus06
capture_select level-35 28 select-level35
capture_select level-36_boss6 29 select-boss36
capture_select level-01 30 select-square01
capture_select level-20 31 select-curved20
# This live run uses normal auto start, never sends a tap or key.
start level-03 0 -1 46 false
wait_frame '^case=46 camera=[0-9]+ opening=1 '
wait_frame '^case=46 camera=[0-9]+ opening=0 wait=0 .* turns=0 '
snap live-level03-auto-start
start level-03 0 -1 9
wait_frame '^case=9 camera=[0-9]+ opening=0 wait=1 '
snap live-level03
# The actual right-turn binding both releases the wait state and queues the turn.
# Enter would allow unrelated straight-line movement to pass the test.
tap_zone 9 right
wait_frame '^case=9 camera=[0-9]+ opening=0 wait=0 .* queue=0 .* turns=1 turn=-1 '
# Allow one display refresh to capture the application after consumption.
sleep .15
snap level03-moving
# Same production Activity entry point, unmodified maps. Each chosen first turn
# targets an open cell. Cover both starting faces, square/hex and other views.
check_turn(){
  local case_id="$1" level="$2" mode="$3" turn="$4"; shift 4
  start "$level" "$mode" -1 "$case_id"
  wait_frame "^case=$case_id camera=[0-9]+ opening=0 wait=1 "
  if [[ "$1" == "zone" ]]; then tap_zone "$case_id" "$2"; else adb shell input "$@"; fi
  wait_frame "^case=$case_id camera=[0-9]+ opening=0 wait=0 .* queue=0 .* turns=1 turn=$turn "
}
check_turn 10 level-28 3 1 zone left
check_turn 11 level-07 4 -1 zone right
check_turn 12 level-20 3 1 tap 120 540
# Android key path also uses the shared relative-action dispatch.
check_turn 13 level-07 4 -2 keycombination -t 120 59 22
start level-03 1 -1 14
wait_frame '^case=14 camera=0 opening=0 wait=1 '
tap_zone 14 camera
wait_frame '^case=14 camera=6 opening=0 wait=1 '
# A fixed tick has no prior texture. This real opening must use its history.
start level-01 1 -1 19
wait_frame '^case=19 camera=[0-9]+ opening=1 .* fbmode=2 history=1$'
wait_frame '^case=19 camera=[0-9]+ opening=0 .* fbmode=1 history=0$'
for scenario in 1 2 3 4; do
  level=level-03
  if [[ "$scenario" == 1 ]]; then level=level-07; fi
  adb shell am force-stop io.monazite.snakes
  adb shell am start -W -n io.monazite.snakes/.Main --es probe_level "$level" --ei probe_multitouch "$scenario"
  found=
  for ((i=0; i<48; i++)); do
    if grep -Fq "PASS scenario=$scenario entry=hud_dispatch" <<<"$(adb logcat -d -v raw -s SnakesProbeInput:I '*:S')"; then
      found=1; break
    fi
    sleep .25
  done
  [[ "$found" == 1 ]] || { adb logcat -d -v brief -s SnakesProbeInput:I AndroidRuntime:E; exit 1; }
done
adb logcat -d -v raw -s SnakesProbeInput:I '*:S' > build/emulator-frames/multitouch.txt
probe_log > build/emulator-frames/state.txt
adb logcat -d -v brief > build/emulator-frames/logcat.txt
if grep -E 'FATAL EXCEPTION|Fatal signal' build/emulator-frames/logcat.txt; then exit 1; fi

python3 -m venv build/visual-venv
build/visual-venv/bin/pip -q install pillow
build/visual-venv/bin/python tools/emulator_visual_check.py
(cd build/emulator-frames && zip -q ../emulator-frames.zip *.png logcat.txt metrics.json state.txt multitouch.txt)
