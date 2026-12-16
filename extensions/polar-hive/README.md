# H01 — POLAR HIVE / 极巢回路

Standalone Android test variant based on Preview23 `bed35d221d98d131e476cb4e98822a3464555980`. Only the Polar Hive build appends H01 after the Epilogue in Select. No campaign checkpoint or scores are written by playing H01; the original campaign still finishes at Epilogue. Android package `io.monazite.snakes.polarhive`, version `0.13-polar-hive-preview1` (code 1). Installs with its own app data.

[Original design](https://chatgpt.com/c/6b200cf4-2d0c-83e8-8324-485d10b362c1?messageId=9250914a-aca7-4407-9d4e-0a3e85e9970a) · [Concept map](https://chatgpt.com/c/6b200cf4-2d0c-83e8-8324-485d10b362c1?messageId=84c72ed2-e2f7-429e-8665-25cb1330668f)

- 48×48 single-face flat hex map, mode 2, start speed parameter 50, 150 seconds; native-textured blue channels, not the diagram's phase legend colors. Authoring geometry is reconstructed from the concept image. A/B/C/D have 6/6/4/2 routes; route lengths follow the pictured lattice. Original-map format is Android-only; the 54-byte DAT provides camera metadata, not a launchable SIS level.
- Initially A1–A3. Two channels open remaining A, B1–B3 and fuel. Four open remaining B, the core gates, shield and two seekers. Eight open C and 1,500-point center reward, biasing seekers inward. Twelve unlock D1/D2. Finish with at least 22,000 earned points and at least one complete crown channel. The ordinary channel reward is 450 before multiplier.
- Uses native-style 133-update moving opening with progress bar and dial, and 249-update ordinary finish with movement, palette transition, sound, time bonus and score transfer. Both clips retain tap-to-skip. The normal app layout, touch settings and base assets/order are unchanged.

## Build and verify

Asset reproduction: `python3 extensions/polar-hive/generate.py /tmp/polar-map`. Compare generated map and camera header with this extension's assets. Geometry verification: `python3 extensions/polar-hive/verify.py extensions/polar-hive/assets/maps/level-38`.

```sh
SN_SRC=/path/to/checkout SN_ROOT=/path/to/toolchain-and-key SN_OUT=/path/to/output bash build-polar-hive-local.sh
```

SDK/Build Tools 35, Java 8, min API 26. Signed test APK SHA-256 `65da47b98d952c525687ac7a470d47511f1a25e53d2cabbc3c2a2bf1ecac1232`; APK DEX SHA-256 `f79a4bbfe8309225f1182e646c33e735132c7309e08e15c89e4462d01e532762`. Signed DEX desktop replay opened from Select, collected legitimate routes and finished on all three lives at 67,335 + 1,230 = 68,565. No phone installation or difficulty playtest.
