# 0.13 recovery preview (not stable 0.13)
Buildable Java recovery of accepted 13c7806 plus reintegrated, host-qualified fixes.
Not the original lost Git commit. Production main and develop are untouched.

## Build
1. Unzip Snakes-0.13-recovery-preview-source.zip into a scratch folder.
2. From the private repository at c242f29f64ade0ac0262d4cfdd737ffd91481ce6 copy the complete assets/ and res/ directories alongside src/ and AndroidManifest.xml. The resources are unchanged from that commit. Do not copy an old src/ or manifest.
3. With a JDK and Android SDK API 35 / Build Tools 35.0.0, run ANDROID_HOME=/path/to/android/sdk bash build.sh. This creates a local debug key when not present; do not commit the key. Signature and APK hash depend on the selected build key.
4. The standalone package is io.monazite.snakes.scenepreview. Its explicit launcher is ScenePreviewChooser. It cannot replace the accepted APK or production app and does not share their save data.

Paths under gates/ preserve the original witness sources, tests and logs. Some replay scripts require the accepted APK and previously archived reference tapes, and document the staging paths in their source. This archive does not include original SIS binaries, signing keys or an emulator.

Qualification: L07 original replay 550 active and 249 settlement, credits 450 once and advances to intro18. L26 1562 active, 7 side flips and 249 settlement; final 164305 and one load of L27. L01/03/20 original opening and surviving respawn retained. Terrain shared draw window and edge fade checked on 10 maps. L15–17 opt-in opening and body ring. There are eight native chooser routes, only enabled in the standalone preview. Successful APK compilation, manifest, DEX and v2/v3 signature checks are not Android emulator or phone interaction tests.

## Exact build witness
Source ZIP SHA-256: 7459d7632cedf2586d0e55bdee6cd3c5b556c944ff283453944b0bc7a9e156c9.
Local signed APK SHA-256: 7fd26b6b4bd7c38cc5525b25185393f2f66ba18527ff7b5888b65abd0e5da97e.
APK versionCode 15 / 0.13-recovery-preview. Held pending Android device-level regression; not an official release.
