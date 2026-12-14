#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
: "${ANDROID_HOME:?Set ANDROID_HOME to an Android SDK with android-35}"
jar="$ANDROID_HOME/platforms/android-35/android.jar"
test -f "$jar"
mkdir -p build
out=$(mktemp -d "$PWD/build/rib-host.XXXXXX")
trap 'rm -rf -- "$out"' EXIT
mapfile -t source_files < <(find src -name '*.java' -print | sort)
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -cp "$jar" -d "$out" "${source_files[@]}" \
  tests/OriginalFlipProjectionTest.java tests/sis-wall-presentation/*.java
for class in RingContinuityAudit OriginalFlipProjectionTest WallHeadGeometryTraceTest CombinedWallPresentationTest; do
  java -ea -cp "$out:$jar" "io.monazite.snakes.$class"
done
