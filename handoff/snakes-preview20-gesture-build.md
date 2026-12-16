# Preview20: Optional gesture controls

Version 0.13-recovery-preview20, code 42, application ID io.monazite.snakes.scenepreview. Same signing identity as Preview19. Baseline 886da55be64b2e15d66daecc51f51868f5d15582 includes the SIS SNAKES-letter reset on same-level retry.

Select Options → Controls → Touch mode. Classic remains the default and existing controls are preserved. In Gestures, horizontal swipes turn once, a longer upward/downward swipe boosts/brakes, double-tapping the side thirds turns sharply, and double-tapping the middle third uses the held power-up. The camera and pause remain on screen. Vertical gestures use the existing hold actions and fuel rules; even a fast gesture gets three world ticks. After a longer hold, release ends the input. Hex sharp turns use 120 degrees; square sharp turns queue two consecutive 90-degree turns, not an immediate reversal.

Desktop signed DEX: executed real HUD touch events after both Continue and Select on square and hex terrain, and tested the setting in English and Chinese at two resolutions from the main and pause menus, including persistence and switching back. Also ran 12 menu regressions and six same-level retry trajectories. No phone test.

Build: `SN_SRC=$PWD SN_ROOT=<local-sdk-and-signing-root> SN_OUT=<output> bash build-preview20-local.sh`. No CI or public release.
- APK SHA-256: 47de91c94bc9293b7a082e898bee0863bbfc65a007f4b6d0fe7039855e37e190
- DEX SHA-256: 8b66dc6170a375ec825cba274316d9bd6dd9ba4e136a8c1f769cfa241232e3e7
