# L33 hard-wall retry replay

Run `python3 verification/hard-wall-render/check.py` on the fixed source. To reproduce
the old exception, copy this directory to the Preview44 source checkout and run
the same script with `--expect-crash`.

The runner extracts the production `Main.begin/open` and round scheduler, reads the
actual L33 map/script/DAT, then drives one left input after the real level opening.
The Android graphics/audio/persistence bindings are headless stubs, but the camera and
`Scene.onDrawFrame` use the actual stage data and production geometry code.

The zero-based callback 194 must either reproduce the old exception before draw or
enter normal death with the prior valid head cell and frozen impact pose. On fixed
code, one life is debited, the attempt reloads once, and play resumes at callback
472. All three camera choices are exercised. This does not test physical Android GL.

## Opening soft-wall visibility

Run `python3 verification/hard-wall-render/check.py --opening-soft-wall`.
It draws the real 42 playable stage openings in both Story and Select and drives
L35 through one scheduled same-stage death/retry in each mode. The L35 wall must
clear once and its model must be emitted on each active render sample, without
touching the terrain wire buffer. Only temporarily hiding existing wall effects
for a second draw distinguishes their submitted mesh from the scenery.

On the movement-only revision, add `--old-renderer`: walls are cleared and
bursts queued but no opening burst is rendered. On the baseline before either
change use `--old-motion`: no wall clear, burst queue entry, or debris mesh.
All report the geometry digest for opening frames without an active wall
effect. Android API bindings remain mocked, including the GPU and UI.

Preview46 submitted 18 wall vertices in L35 but the wireframe dispatcher used
the active face ID as the debris anchor cell. All first-impact vertices were
behind the opening camera. The opening fixture now also checks that the added
triangles reach the actual clip volume, and verifies the remainder of the world
buffer is unchanged when the burst is hidden. A 1080×2340 Mesa GLES2 readback of
the same Java output found zero changed pixels across 75 samples before the
anchor correction and visible fragments in 35 samples after it.
