#!/usr/bin/env bash
set -euo pipefail
: "${SN_SRC:?immutable staged checkout}" "${SN_ROOT:?research root}" "${SN_OUT:?build output}"
mkdir -p "$SN_OUT"/{classes,dex}
cd "$SN_SRC"
sdk="$SN_ROOT/sdk-pinned"
bt="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
res="$SN_OUT/resources.zip"
assets="$SN_SRC/assets"
key="$SN_ROOT/recovery-0.13-viewport-fix/debug.jks"
out="$SN_OUT"
"$bt/aapt2" compile --dir "$SN_SRC/res" -o "$res"
find src -name '*.java' | LC_ALL=C sort > "$out/sources"
export JAVA_TOOL_OPTIONS='-Xmx400m -XX:ActiveProcessorCount=2'
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -cp "$jar" -d "$out/classes" @"$out/sources"
find "$out/classes" -name '*.class' | LC_ALL=C sort > "$out/inputs"
"$bt/d8" --min-api 26 --lib "$jar" --output "$out/dex" @"$out/inputs"
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest-preview18.xml -A "$assets" -0 wav -o "$out/base.apk" "$res"
(cd "$out/dex" && zip -q ../base.apk classes.dex)
"$bt/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
apk="$out/Snakes-0.13-Recovery-Preview18.apk"
"$bt/apksigner" sign --ks "$key" --ks-pass pass:android --key-pass pass:android --out "$apk" "$out/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs "$apk" > "$out/sign.log"
grep -E 'v2 scheme.*true|v3 scheme.*true|certificate SHA-256' "$out/sign.log"
grep -q '44306941084487f873d36e09f6d4cbc2a07e0acb616aa0c90679b0e5d30e9fc0' "$out/sign.log"
"$bt/aapt2" dump badging "$apk" > "$out/manifest.log"
head -n4 "$out/manifest.log"
unzip -p "$apk" classes.dex > "$out/apk.dex"
cmp "$out/apk.dex" "$out/dex/classes.dex"
(cd "$out" && sha256sum Snakes-0.13-Recovery-Preview18.apk dex/classes.dex > sha256.log && cat sha256.log)
