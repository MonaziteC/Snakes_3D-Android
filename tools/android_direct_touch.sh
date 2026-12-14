#!/usr/bin/env bash
set -euo pipefail
# ADB input through the Android input dispatcher (not only an in-app event).
# Run only on a disposable debug install/device; this force-stops the app.
app=io.monazite.snakes
adb get-state >/dev/null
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
  local level="$1" mode="$2" ticks="$3" case_id="$4"
  adb shell am force-stop io.monazite.snakes
  adb shell am start -W -n io.monazite.snakes/.Main --es probe_level "$level" --ei probe_camera "$mode" --ei probe_ticks "$ticks" --ei probe_case "$case_id"
}

check_touch(){
  local case_id="$1" level="$2" mode="$3" zone="$4" turn="$5" action
  action="${zone^^}"
  start "$level" "$mode" -1 "$case_id"
  wait_frame "^case=$case_id camera=[0-9]+ opening=0 wait=0 "
  tap_zone "$case_id" "$zone"
  wait_frame "^case=$case_id camera=[0-9]+ opening=0 wait=0 .* queue=0 .* turns=1 turn=$turn "
  input_log | grep -F "ROUTE case=$case_id window "
  input_log | grep -E "ROUTE case=$case_id down-playfield .* action=$action "
}
check_touch 109 level-03 0 right -1
check_touch 110 level-28 3 left 1
check_touch 111 level-07 4 right -1
check_touch 112 level-20 3 left 1
echo 'DIRECT_ANDROID_INPUT_OK'
