# Preview18: ordinary settlement fixes

Version 0.13-recovery-preview18, version code 40; application ID io.monazite.snakes.scenepreview. Same signature as Preview17. No CI, demo, main-branch or saved-campaign migration changes.

- [Soft-wall collision](snakes-settlement-soft-wall.md) and [channel lighting](snakes-settlement-channel-colors.md).
- Final signed DEX: [84 natural normal-menu wins](../verification/preview18-settlement/normal-menu-settlement.tsv), 120 ordinary soft-wall hits across 21 maps and both faces, no length/life loss; 37 early audible, 83 late silent. Bonus collision telemetry unchanged. Six white-tile material traces (three levels, both entry modes) and 12 prior menu/navigation checks passed. Desktop DEX / EGL, not physical Android.
- Local Android SDK / Build Tools 35, min API 26, Java 8 source compatibility: `SN_SRC=$PWD SN_ROOT=<local-sdk-and-signing-root> SN_OUT=<output> bash build-preview18-local.sh`.
- APK SHA-256: 8a5eb25a80cf32e6b3aefddbe32987a29ac3a02d693fc9c670a7f29cc252b5d1
- DEX SHA-256: 6034f66ec323ad9832b8bac94a5fd69fbadd956713d1e00a6c313af8c8c71bb3
