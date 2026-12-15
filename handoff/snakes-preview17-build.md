# Preview17 signed build

Version 0.13-recovery-preview17 (39), io.monazite.snakes.scenepreview, min API 26, SDK/Build Tools 35. Same development certificate as Preview16. Local cloud build: SN_SRC=$PWD SN_ROOT=<local-sdk-and-signing-root> SN_OUT=<out> bash build-preview17-local.sh. No CI or signing material is stored in this checkout.

This build adds the confirmed submenu transition paths between the root, Play, Options, Sound and Level Select. Entering gameplay from the selector remains immediate. Help, credits, data, and pause-menu transitions were not changed. The actual signed DEX passed 12 desktop routes/conditions across two viewport sizes and two draw cadences. See the associated native and Android audit note. This is not a physical-device validation.

- APK SHA-256: a4855b863174f376ac27013d3b3a44164f9a47ad7f96284077e781657bc8bcac
- DEX SHA-256: 842e2f3282fc105a710f1f1829ef14afdd0d2b8447678a0e88c55627efbffe01
