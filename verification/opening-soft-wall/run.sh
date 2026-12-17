#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
jar=${ANDROID_JAR:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-../sdk}}/platforms/android-35/android.jar}
test -f "$jar"
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
find src -name '*.java' | LC_ALL=C sort > "$stage/sources"
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -cp "$jar" -d "$stage/classes" @"$stage/sources"
java -m jdk.compiler/com.sun.tools.javac.Main -cp "$jar:$stage/classes" -d "$stage/classes" verification/opening-soft-wall/OpeningSoftWallTest.java
java -ea -Xmx256m -cp "$jar:$stage/classes" io.monazite.snakes.OpeningSoftWallTest
