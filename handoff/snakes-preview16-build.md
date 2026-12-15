# Preview16 signed build

Version 0.13-recovery-preview16 (38), io.monazite.snakes.scenepreview. SDK/Build Tools 35, min API 26; same development signer; cloud-local build, no CI. Build: SN_SRC=$PWD SN_ROOT=<local-sdk-and-signing-root> SN_OUT=<out> bash build-preview16-local.sh.

Adds root-menu entrance/exit, adapted background scrolling, Options/Select focus colors, and shared two-focus D-pad semantics for Level Select, while retaining the four touch zones. Submenu entrance/exit transitions and special wireframe pieces are not implemented in this build.

Gate on the signed APK DEX: native root motion trace (24 samples), splash and actual menu pointer/navigation at two sizes, rapid click and exact-once across background/foreground, actual Options Skip Logo interaction, real keyboard and touch Level Select including arrows, wrap and epilogue, and 11 epilogue/elapsed/lifecycle checks. The test harness advances the real menu clock prior to assertions; it does not replace game classes. No claims of phone device testing.

- APK SHA-256: 29f7402f3561b697d993315a9778551d6de39fe045455d1ba7b61524b5ce6697
- DEX SHA-256: 76f1b7007ece3fd3fc5a01278888ae305bb485fa63d3f688b1289c10ceb66ea2
