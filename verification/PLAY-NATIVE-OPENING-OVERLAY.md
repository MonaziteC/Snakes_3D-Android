# Normal opening overlay

S60 E32 decoded payload b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02 (offsets below). The model only covers normal state 5, not bonus state 14.

- 2d220–2d260 and 2d5a0–2d700: no title before local P1 tick 16; title/level name RGB444 from 0 to 15 during 16–31, then fixed white. Title resource 0x70cd, name from .lsc.
- 2d704–2d798, 2d928–2d9c4: the two instructions use resource 0x70d0 and 0x70d1; fade in 32–47. The native P2 overlay takes shades 15−t for t=0..15, then removes text.
- 2d79c–2d928: source value is zero until 64 then full base value. Existing 93×4 evolver-bar resources are the two ptrs at +48 and +52 set by 2379c/237d0. The Android overlay uses their empty/full endpoints; it does not reproduce the intermediate native RGB444 sprite blitter.
- 2d9c4–2dc08: t48 enables the time layer, with 0 until t80 and actual level limit thereafter (same level+732 passed to timer in 29638–29640). P2 t0..15 repeats the limit and text fades; from t16 onward clock/bar move toward their PLAY anchors under 2dff8–2e10c. No 3/2/1 countdown.
- 22c20/22c38 define the 240×320 coordinates; Android applies the same CanvasFit as the world. Standard Android text, numeric sprites and color multiplication approximate the original bitmap-font/renderer; this change does not claim final pixel parity, does not include life icons in opening, and does not change actor materials, clock stepping, input, bonus staging or pause.
- The deterministic fixture drives actual L01 (60s) and L03 (70s) native opening state, then a remaining-life L03 respawn, asserting each layer's gate and no input before automatic PLAY. Device screenshot comparison remains separate.
