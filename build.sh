#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:-../sdk}
bt="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
mkdir -p build/{classes,dex,deps}
svgjar=build/deps/androidsvg-1.4.jar
if ! test -s "$svgjar"; then
  curl -fL --retry 3 --output "$svgjar.tmp" https://repo.maven.apache.org/maven2/com/caverock/androidsvg/1.4/androidsvg-1.4.jar
  mv "$svgjar.tmp" "$svgjar"
fi
rm -rf build/packaged-assets
mkdir -p build/packaged-assets
cp -a assets/. build/packaged-assets/
cp -a design/snakes-vector/frames/. build/packaged-assets/
"$bt/aapt2" compile --dir res -o build/resources.zip
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml --debug-mode -A build/packaged-assets -0 wav -o build/base.apk build/resources.zip
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -cp "$jar:$svgjar" -d build/classes $(find src -name '*.java')
"$bt/d8" --min-api 26 --lib "$jar" --output build/dex "$svgjar" $(find build/classes -name '*.class')
(cd build/dex && zip -q ../base.apk classes.dex)
"$bt/zipalign" -f 4 build/base.apk build/aligned.apk
if ! test -f debug.jks; then
 keytool -genkeypair -keystore debug.jks -alias androiddebugkey -storepass android -keypass android -dname "CN=Snakes local debug" -keyalg RSA -keysize 2048 -validity 10000
fi
"$bt/apksigner" sign --ks debug.jks --ks-pass pass:android --out build/Snakes-0.12.apk build/aligned.apk
"$bt/apksigner" verify --verbose build/Snakes-0.12.apk
