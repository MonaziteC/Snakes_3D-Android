#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Android SDK root}"
: "${SNAKES_DEBUG_KEY:?path to the installed target APK signing keystore}"
: "${SNAKES_DEBUG_PASS:?target keystore password}"
sdk="$ANDROID_HOME"
tools="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
out="$(mktemp -d "${TMPDIR:-/tmp}/snakes-death-test.XXXXXX")"
trap 'rm -rf "$out"' EXIT
mkdir -p "$out/classes" "$out/dex"
"$tools/aapt2" link -I "$jar" --manifest AndroidManifest.xml -o "$out/base.apk"
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -cp "$jar" -d "$out/classes" src/DeathInstrumentation.java
"$tools/d8" --min-api 26 --lib "$jar" --output "$out/dex" $(find "$out/classes" -name '*.class')
(cd "$out/dex" && zip -q "$out/base.apk" classes.dex)
"$tools/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
"$tools/apksigner" sign --ks "$SNAKES_DEBUG_KEY" --ks-key-alias "${SNAKES_DEBUG_ALIAS:-androiddebugkey}" \
  --ks-pass env:SNAKES_DEBUG_PASS --out "$PWD/Snakes-Death-Instrumentation.apk" "$out/aligned.apk"
"$tools/apksigner" verify --verbose "$PWD/Snakes-Death-Instrumentation.apk"
