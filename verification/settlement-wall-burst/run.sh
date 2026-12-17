#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
jar=${ANDROID_JAR:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-../sdk}}/platforms/android-35/android.jar}
test -f "$jar"
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
find src -name '*.java' | LC_ALL=C sort > "$stage/sources"
# The historical driver's autonomous-turn helper is still used; its standalone
# entry point uses the earlier name of the completion-stage predicate.
sed 's/hasFollowingOrdinary/hasFollowingStage/' tests/sis-completion/DriveOrdinaryCompletion.java > "$stage/DriveOrdinaryCompletion.java"
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -cp "$jar" -d "$stage/classes" @"$stage/sources"
java -m jdk.compiler/com.sun.tools.javac.Main -cp "$jar:$stage/classes" -d "$stage/classes" "$stage/DriveOrdinaryCompletion.java" verification/settlement-wall-burst/SettlementWallBurstTest.java
java -ea -Xmx256m -cp "$jar:$stage/classes" io.monazite.snakes.SettlementWallBurstTest
