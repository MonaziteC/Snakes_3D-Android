#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cp arm_direction.py "$tmp/"
python3 "$tmp/arm_direction.py"
javac -d "$tmp" OriginalCutsceneInput.java OriginalCutsceneSteering.java OriginalCutsceneInputTest.java OriginalCutsceneSteeringTest.java
java -ea -cp "$tmp" io.monazite.snakes.OriginalCutsceneInputTest
java -ea -cp "$tmp" io.monazite.snakes.OriginalCutsceneSteeringTest "$tmp/arm-direction-reference.csv"
