# Play renderer work audit (a8da002d, db552a0, f959541)

Source counts, not Android CPU/GPU timings.

- Level03: 16×16, mode 2, plain square terrain, face 1, no holes/double
  board. PLAY's radius-14 candidate box is reduced to the unique 16² periodic
  chart; the full-map SELECT code is keyed to `screen == SELECT`.
- Before actors and route decorations: a8da002d draws 512 floor triangles plus
  18 generic 10-triangle walls (692); db552a0 draws 512 floors, 8 soft walls
  at 4 triangles and 10 hard walls at 10 (644). This count cannot explain
  a real slowdown from a8da to uncorrected db by itself.
- Recovery f959541 intentionally restores native-looking opaque material
  separation, adding 8 triangles on each of 199 ordinary square cells:
  2236 triangles / 160992 client-array bytes, before actors. Keep the material
  and its dark bands. This change projects unique positions once (8 vs 30
  vertex occurrences on square, 12 vs 48 on hex), then emits the original
  order and colors. Source regression checks all XY-coordinate indices, raw
  projected float bits for level03 flat and level20 curved, and original
  RGB444 dark-band values for adjacent actual level03 tiles. For those 199 square cells that's 5970→1592 projections.
- Prior Scene built CPU geometry, copied both client arrays, submitted GLES
  draws, and did intro framebuffer copy while holding the same host monitor as
  HUD touch/key events and game step. The Scene still builds a coherent snapshot
  under that monitor. Its direct-buffer allocations, buffer upload, uniform upload,
  GL draw, scissor disable, framebuffer history copy, and probe output occur
  after release. Draw/capture order is unchanged. Geometry/UI cannot reuse
  GL-thread-owned arrays mid-frame.
- 0.1 sources were not in this Git checkout: archived conversation mentions
  old `ccdf17b` and scratch source zip. It does confirm 0.1 used GLES,
  but does not supply reproducible per-frame 0.1 timings. Current measured FPS,
  GC time, UI monitor waits, and GPU time require same-phone measurement.
