# Opening whole-frame RGB444 experiment

Test-only, 240×320 pixels. A real level-03 Game advances to opening ticks 80, 115, and 132. The CPU raster supplies Android-independent title/clock glyph masks and a conspicuous stand-in world under the title. It is not a screenshot, native font comparison, nor an Android timing measurement. All masks land in the same persistent target: prior full-frame prepass, current world, current overlay, then whole-frame post palette. Java AWT is a fixture dependency only.

The test repeats the same logic tick through all 16 initial palette submissions (a deliberately paused logic timeline), checks that the overlap obeys world-before-text and both layers receive the post transform, then verifies uncovered old clock pixels decay again on a duplicate tick in mode 2. The initial timing stress does not suggest the native fade restarts at tick 80.

For eventual GL: on entry reset factor to zero; draw history source A into target B after prepass (or clear B), submit world and opening HUD into B on the GL producer thread, then postprocess B into A and present A. Never sample from an active attached texture. Maintain both 240×320 reference FBOs only within native opening and present through existing CanvasFit adapter; measure physical Android visual framing separately. Use opaque nibble indices in integer/RGBA8 highp targets, nearest sampling, and exact floor using precomputed Q12 factors. Use a small uploaded glyph atlas/quad command list, not recurrent framebuffer CPU reads. The Android HUD currently renders clock/title in a separate View; do not integrate until those draw commands can be recorded once in a single frame snapshot with world and avoid a second native opening HUD draw. GL acquisition, native glyph pixels and mobile timings remain unverified.

`OpeningFramebufferRasterTest` uses the same already-built Java game fixtures and runs under `-Djava.awt.headless=true`. No APK change.

Verified headless result: 174 text/clock pixels, overlap `(125,65)`, factors 7/8 CRC `b671cfb4/f96e2dbe`, clock residue `(80,161)` `fff→ddd→ccc` on two same-tick draws.
