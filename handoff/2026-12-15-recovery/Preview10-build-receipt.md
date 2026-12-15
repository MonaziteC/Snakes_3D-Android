# Snakes 3D 0.13-recovery-preview10 (Android code 24)

This test build is Preview9 (commit 89a43ae8a51987fa1dc5a759420fb12a756a2fbb) plus three verified common-engine turn presentation patches only. No isolated camera experiment, no demo. Preserve Preview9 resource/assets and signing identity.

Restore sources: unzip Snakes-0.13-Recovery-Preview9-source.zip in this directory to a new directory. From the extracted root, apply, in this order:
1. preview9-normal-sameface-hex-turn.patch (dbffe98c7458f9a2fe48beebb7bde9e12500a2fb1f0b8fa6121413e14ba20ff0)
2. preview9-legacy-bounded-leg.patch (501fccc98ab834ac5c690e4c054168338b2c96f8ccfab42a799468f2031fbca4)
3. ../../recovery/preview9-followup-20261215/astra3-snakes-flat-q12-preview9-normal-flat-q12-turn.patch (c024111dcbce789f7f512cdf6c0127a4f9936baab7938475e514f9cea95292a4)

Supply absolute patch paths if your extraction directory is elsewhere. This reassembly was verified against the APK's staged sources (diff -qr). The ordered Java source manifest checksum (from src, with paths prefixed src/) is bb24ac9abbf289eb4f4e03048deb568d5599cb8aa418293c9dff29f4c1e0f73e.

Build using the API35 / Java8 / D8(min26) steps in Preview9 BUILD.md. Set AndroidManifest versionName to 0.13-recovery-preview10 and versionCode to 24; package ID remains io.monazite.snakes.scenepreview. Reuse Preview9's exact resource set and same signer for an upgrade (signing material is not part of the repository).

APK SHA-256: 51b2461c1573d6fb9f5ccd9c4cef9f2e102783adc1db15933bcdbd673da12646
DEX SHA-256: 5db8737fddcb645fef72eb1e34b64d1f86d7f0ac58479c3d8170d8df0f52a8ff

Verification: signed v2/v3; exact tested DEX; normal game/menu coverage includes L13/L16/L20/L21 turns and periodic seams; L15 opening progress/clock/digits each visibly differ from transparent control in desktop GLES; L01 natural win and transition to L02 with 600 points. No physical handset frame rate claim.
