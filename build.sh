#!/usr/bin/env bash
set -euo pipefail
cd "${SN_SRC:-$(dirname "$0")}"
out=${SN_OUT:-"$PWD/build"}
mkdir -p "$out"
out=$(cd "$out" && pwd)
res="$out/resources.zip"
assets="$PWD/assets"
version=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml)
[[ $version =~ ^[[:alnum:]_.+-]+$ ]] || { echo "Invalid versionName" >&2; exit 1; }
apk_name="Snakes-$version.apk"

link_flags=()
if [[ -n ${SN_ROOT:-} ]]; then
  sdk="$SN_ROOT/sdk-pinned"
  key="$SN_ROOT/recovery-0.13-viewport-fix/debug.jks"
  [[ -f $key ]] || { echo "Missing Preview signing key" >&2; exit 1; }
else
  sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-../sdk}}
  key=debug.jks
  link_flags=(--debug-mode)
  # Keep the existing workflow's artifact path until the workflow is migrated.
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then apk_name=Snakes-0.12.apk; fi
fi
bt="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
[[ -x $bt/aapt2 && -f $jar ]] || { echo "Android SDK 35 required" >&2; exit 1; }

mkdir -p "$out"/{classes,dex}
"$bt/aapt2" compile --dir res -o "$res"
find src -name '*.java' | LC_ALL=C sort > "$out/sources"
export JAVA_TOOL_OPTIONS='-Xmx400m -XX:ActiveProcessorCount=2'
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -cp "$jar" -d "$out/classes" @"$out/sources"
find "$out/classes" -name '*.class' | LC_ALL=C sort > "$out/inputs"
"$bt/d8" --min-api 26 --lib "$jar" --output "$out/dex" @"$out/inputs"
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml "${link_flags[@]}" -A "$assets" -0 wav -o "$out/base.apk" "$res"
(cd "$out/dex" && zip -q ../base.apk classes.dex)
"$bt/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
apk="$out/$apk_name"
if [[ -z ${SN_ROOT:-} && ! -f $key ]]; then
  keytool -genkeypair -keystore "$key" -alias androiddebugkey -storepass android -keypass android \
    -dname "CN=Snakes local debug" -keyalg RSA -keysize 2048 -validity 10000
fi
"$bt/apksigner" sign --ks "$key" --ks-pass pass:android --key-pass pass:android --out "$apk" "$out/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs "$apk" > "$out/sign.log"
grep -E 'v2 scheme.*true|v3 scheme.*true|certificate SHA-256' "$out/sign.log"
if [[ -n ${SN_ROOT:-} ]]; then
  grep -q '44306941084487f873d36e09f6d4cbc2a07e0acb616aa0c90679b0e5d30e9fc0' "$out/sign.log"
fi
"$bt/aapt2" dump badging "$apk" > "$out/manifest.log"
head -n4 "$out/manifest.log"
unzip -p "$apk" classes.dex > "$out/apk.dex"
cmp "$out/apk.dex" "$out/dex/classes.dex"
(cd "$out" && sha256sum "$apk_name" dex/classes.dex > sha256.log && cat sha256.log)
