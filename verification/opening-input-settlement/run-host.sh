#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
jar="$sdk/platforms/android-35/android.jar"
if [[ ! -f $jar ]]; then
    echo 'Set ANDROID_HOME to an SDK with android-35 installed.' >&2
    exit 1
fi

out=$(mktemp -d)
trap 'rm -rf -- "$out"' EXIT
compile() { java -m jdk.compiler/com.sun.tools.javac.Main "$@"; }
find src -name '*.java' | LC_ALL=C sort > "$out/sources"
compile -encoding UTF-8 -source 8 -target 8 -cp "$jar" -d "$out" @"$out/sources"

classpath="$out:$jar"
classes=(
    OpeningHudFrameTest OpeningClockRiseTest OpeningClockDialSweepTest
    TouchControlsTest SideTapPolicyTest FinishedTouchCancelTest RapidSecondTurnTest
    KeyboardInputTest
)
compile -encoding UTF-8 -cp "$classpath" -d "$out" \
    tests/sis-opening/{OpeningHudFrameTest,OpeningClockRiseTest,OpeningClockDialSweepTest}.java \
    tests/{OriginalOpeningOverlayTest,OriginalTurnRouteTraceTest,TouchControlsTest,SideTapPolicyTest,FinishedTouchCancelTest,RapidSecondTurnTest}.java \
    verification/keyboard/KeyboardInputTest.java
for class in "${classes[@]}"; do
    java -Djava.awt.headless=true -ea -cp "$classpath" "io.monazite.snakes.$class"
done
python3 verification/ui-text/check-pixel-text.py
ANDROID_JAR="$jar" bash verification/settlement-wall-burst/run.sh
