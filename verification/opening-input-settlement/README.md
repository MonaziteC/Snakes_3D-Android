# Opening, keyboard, settlement and text regression

Run `ANDROID_HOME=/path/to/sdk bash verification/opening-input-settlement/run-host.sh`
with JDK 21, Python 3 and Android SDK 35. This does not assemble or sign an APK.

The runner compiles all Android Java code and checks the bonus clock's nine frames,
normal and respawn clock behavior, quick successive turns, hardware key mappings,
tap-on-down, text alignment and the actual outline pass during post-win wall hits.
The keyboard test reproduces engine input boundaries, not Android Bluetooth/DeX
latency. The glyph check is coordinate-level, not device screenshot validation.

Separate opening render trace (desktop): six maps (L01, L03, L20, L26, Bonus 01,
Bonus 06), campaign and level select. 60 sampled opening frames had edge fade
enabled; the 12 first-play render hashes matched the pre-change results.

The legacy `test.sh` has stale source/test references at the unmodified
`46634df` baseline. The focused runner does not rely on that script.
