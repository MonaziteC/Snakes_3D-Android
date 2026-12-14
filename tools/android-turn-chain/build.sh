#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")" && pwd)"
: "${ANDROID_HOME:?Set local Android SDK root}"
bt="$ANDROID_HOME/build-tools/${ANDROID_BUILD_TOOLS:-35.0.0}"
jar="$ANDROID_HOME/platforms/android-35/android.jar"
out="${1:-/tmp/Snakes-TurnChain-test.apk}"
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
mkdir "$work/classes" "$work/dex"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -cp "$jar" \
  -d "$work/classes" "$root/TurnChainInstrumentation.java"
find "$work/classes" -name '*.class' -print0 | xargs -0 "$bt/d8" --min-api 26 --lib "$jar" --output "$work/dex"
"$bt/aapt2" link -I "$jar" --manifest "$root/AndroidManifest.xml" -o "$work/base.apk"
(cd "$work/dex" && zip -q ../base.apk classes.dex)
"$bt/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"
if [[ -n "${SNAKES_TEST_KS:-}" ]]; then
  : "${SNAKES_TEST_KS_ALIAS:?Use the same signer as the target already installed}"
  : "${SNAKES_TEST_KS_PASSWORD:?Export the signing password, do not put secrets on the command line}"
  "$bt/apksigner" sign --ks "$SNAKES_TEST_KS" --ks-key-alias "$SNAKES_TEST_KS_ALIAS" \
    --ks-pass env:SNAKES_TEST_KS_PASSWORD --out "$out" "$work/aligned.apk"
  "$bt/apksigner" verify --verbose "$out"
else
  printf 'Unsigned test only; needs the same signing cert as the target before installing.\n'
  cp "$work/aligned.apk" "$out"
fi
printf 'Turn-chain instrumentation APK: %s\n' "$out"
