#!/usr/bin/env bash
# Restore the Preview10 handoff + both accepted turn candidates + the flat display fix.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
repo=$(cd "$here/../.." && pwd)
archive=$repo/handoff/2026-12-15-recovery
target=${1:?supply a new build directory}
mkdir -- "$target"
cd "$target"
verify_sources() {
    local actual
    actual=$(find src -name '*.java' | LC_ALL=C sort | xargs sha256sum | sha256sum | cut -d' ' -f1)
    echo "$actual  $1"
    if [[ $actual != "$2" ]]; then echo "Unexpected source manifest for $1" >&2; exit 1; fi
}
apply_delta() { patch --batch --forward --fuzz=0 --no-backup-if-mismatch -p1 < "$1"; }
zip=$archive/Snakes-0.13-Recovery-Preview9-source.zip
echo "a90f7f5df4fa0432586e5a579c06ac0419338310c26ff8be4f6c6d6164967d55  $zip" | sha256sum -c -
unzip -q "$zip" 'src/*.java' AndroidManifest-preview9.xml
apply_delta "$archive/preview9-normal-sameface-hex-turn.patch"
apply_delta "$archive/preview9-legacy-bounded-leg.patch"
apply_delta "$repo/recovery/preview9-followup-20261215/astra3-snakes-flat-q12-preview9-normal-flat-q12-turn.patch"
verify_sources Preview10 bb24ac9abbf289eb4f4e03048deb568d5599cb8aa418293c9dff29f4c1e0f73e
apply_delta "$here/astra3-snakes-preview10-committed-sameface-turn-display.patch"
apply_delta "$here/astra3-snakes-preview10-steady-roll-after-committed-turn.patch"
verify_sources c192226-combination cfd95bb566db8b64f27dc86e6e3b73886a694ac0028bea6b59b891414a7c54e5
apply_delta "$here/flat-hex-turn-frames.patch"
verify_sources flat-turns 1157c9a0ba11295264f74cdbd3740c24ac1f177e66428d5935df78398a8c47c6
apply_delta "$here/curved-edge-frames.patch"
verify_sources curved-edge 1f0c83a37a1c1f8c965277dcf941efffb76afea26e2ebe9b71adbf756c12eab9
apply_delta "$here/campaign-frames.patch"
verify_sources campaign-frames 54295f2d148ef2dcb0afd36e44d86c7a2f854bfdddcbbc0971a8232a3069a802
apply_delta "$here/sis-visuals.patch"
verify_sources sis-visuals 6a3b4c89fcf5d0e978a2849c09df1ed31ade7de102dd4f8cc119cc0abbdeb65d
apply_delta "$here/horizon-hud.patch"
verify_sources horizon-hud 4d3144331b363e03f026022af022483396e4ca2c09e4c483117795012eb77f82
apply_delta "$here/draw-distance.patch"
verify_sources draw-distance 6ba3227b54a2867c660b4f1f4d738c3190de2f2318618cd4a70dd990826ed221
apply_delta "$here/play-fixes.patch"
verify_sources play-fixes 18f9198e0b85afdaf4122d9b91d3171c1090077877c39db8a7743d832aae0ba4
apply_delta "$here/results-hud.patch"
verify_sources results-hud b727420de41e90e4738c1a08778363b5f63243114e31122f2f464b43c7db323d
apply_delta "$here/briefing.patch"
verify_sources briefing bc0d6f39a313a523ddc29dea3c467cc799271cf9fb34d3be55954ff8420a4a35
sed -e 's/versionCode="23"/versionCode="24"/' -e 's/0.13-recovery-preview9/0.13-recovery-preview10/' AndroidManifest-preview9.xml > AndroidManifest.xml
cp -RL "$repo/assets" "$repo/res" .
if [[ ${2:-} == --test ]]; then
    jar="${ANDROID_HOME:?set ANDROID_HOME}/platforms/android-35/android.jar"
    mkdir classes host
    find src -name '*.java' | LC_ALL=C sort > sources
    java -XX:ActiveProcessorCount=4 -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -cp "$jar" -d classes @sources
    java -XX:ActiveProcessorCount=4 -m jdk.compiler/com.sun.tools.javac.Main -cp "classes:$jar" -d host "$here/TurnReplay.java" "$here/FlipReplay.java" "$here/CampaignFrames.java" "$here/VisualTest.java" "$here/HorizonTest.java" "$here/FinishTest.java" "$here/ResultsTest.java" "$here/BriefingTest.java"
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.TurnReplay
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.FlipReplay
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.CampaignFrames
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.VisualTest
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.HorizonTest
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.FinishTest
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.ResultsTest
    java -Xmx512m -Dverify=true -cp "host:classes:$jar" io.monazite.snakes.BriefingTest
fi
