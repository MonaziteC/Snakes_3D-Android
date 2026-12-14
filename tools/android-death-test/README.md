# Local Android death/respawn test (not linked into the game)
Use an Android emulator or disposable test install. No production activity intent accepts this test: Android registers the separate instrumentation APK only while it is installed. The test may write the disposable install's level checkpoint because it opens the actual campaign Activity; do not run this on a user's real save.

Build with Android SDK platform 35 / build-tools 35.0.0 and JDK 21. Set ANDROID_HOME, SNAKES_DEBUG_KEY, SNAKES_DEBUG_PASS and optionally SNAKES_DEBUG_ALIAS in the private shell, using the same key as the candidate game APK. Then run:

    bash tools/android-death-test/build.sh
    adb install -r path/to/candidate.apk
    adb install -r tools/android-death-test/Snakes-Death-Instrumentation.apk
    adb shell am instrument -w -e wait_ms 180000 io.monazite.snakes.deathtest/.DeathInstrumentation

Require the explicit SNAKES_ANDROID_DEATH_PASS marker. The harness launches the real Activity and places its snake immediately before an actual hard wall in the supplied level-03 map; the live fixed scheduler and collision logic cause the result. It does not fake Game.die or fast-forward the app. It distinguishes nonfatal collision, one-life debit and automatic replay of the original restart, and final-life outcome. It does not assess CExplosion geometry or renderer parity.

For image diagnosis add -e screens true. Seven separate PNGs are saved under /sdcard/Android/data/io.monazite.snakes/files/instrumentation/ inside the disposable device. SnakesDeathTest logs complete state immediately before and after each screenshot. A state change while a slow emulator captures a PNG does not prove which exact original frame is pictured. A missing screenshot, timeout, startup error or PNG write setback emits SNAKES_ANDROID_DEATH_FAIL and AndroidRuntime/ SnakesDeathTest diagnostics; do not count a capture-only run as functional success.
