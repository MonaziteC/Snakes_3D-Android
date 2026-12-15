# Snakes 3D Preview14

Version 0.13-recovery-preview14 (code 36), preview app io.monazite.snakes.scenepreview, same signer as Preview13. Built locally with SDK/Build Tools 35, minimum API 26; no CI. Use `SN_SRC=$PWD SN_ROOT=<local-sdk-and-signing-root> SN_OUT=<out> bash build-preview14-local.sh` and the pinned manifest from this tree. No signing files are stored in git.

Includes the short-snake camera fix, fixed SIS briefing framing, and epilogue recap/credits. The separately investigated missing snake tail stripe and wireframe tile details are not part of this build.

Validation on the signed APK's extracted DEX: all 30 desktop normal-menu briefing cases (15 pages, two viewports) had no clipping; L26 real wall test passes on Select and Continue; all 11 recap, credits, timing and lifecycle gates pass. A Preview13 assets CRC/length comparison confirms no change to game assets. This is not physical phone frame-rate testing.

- APK SHA-256: f4ba4a9ad13aa6c80e6df2a5e86baa7d3a7805ab329860166e3a6d58eb02c456
- DEX SHA-256: 322b07e1090f5bd317fc0d0b970660d8414d288c3059c01e4903950b137d5e92
