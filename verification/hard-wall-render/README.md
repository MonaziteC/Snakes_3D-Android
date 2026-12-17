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
