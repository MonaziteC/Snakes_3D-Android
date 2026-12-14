# 0.7 research checkpoint — original framebuffer and view composition

Sole implementation authority: supplied S60v3 SIS. N-Gage recording is a visual check only. Decompressed E32 payload SHA256 unchanged (see PORT-0.6-intro.md). Addresses below are decompressed payload offsets.

## Original framebuffer (new)

`ddec..df88` allocates two 131072-byte lookup tables (gfx+26c and +270). Each index is `(factor << 12) | rgb444`. The first table multiplies each channel by `floor(factor*4096/15)` and shifts right 12, saturating at 15; the second adds factor per channel with saturation. For factor 14, Q12 coefficient = 3822, so e.g. 0xfff -> 0xddd (not 0xeee). No rounding to nearest. `22a74..22ad4` uses index `0xe000 | rgb444`; `22ad8..22b38` uses the additive table with factor 1. `1979c` calls `229bc` BEFORE drawing subsequent objects, so the phase-2 mode change at update 100 causes retained-frame decay, not global post-draw surface alpha. Native word layout has four-bit channels at bits 20, 12, 4; mode 2 writes the result without the high byte. Mode 1 black clear clears blocks of 32 bytes, with a separate bytewise white-clear branch; mode 0 leaves the buffer intact.

`OriginalFrameBuffer` implements these operations exactly for valid inputs and rejects unrecovered modes 4/5. The entire two-table loop was replayed with a narrow vectorized ARM instruction interpreter, using the imported positive division as integer quotient. All 131072 entries match algebra and Java. This does not execute full renderer or prove exact visual output. Original drawing primitives and level special-flag color/edge behavior still need integration.

## View matrix (new)

`61f4..63a4` rotates in Z/Y/X order with base and transient offsets. `4fb8` calls `6e2fc`, whose operand order is **B times A** and whose four-product sum is accumulated in signed 64 bits then shifted right 12 once. `63a8..6760` constructs view at gfx+108 and final matrix at gfx+48. With T translations and R rotations:

- R = Rx(f17c+f1b0) Ry(f180+f1b4) Rz(f184+f1b8), evaluated sequentially using the original Q12 shifts.
- M = Tz(f178) Tz(f1a8) R T(f168,f16c,f170), with the exact grouping preserved in Java.
- Secondary rotation R2 = Rx(f190) Ry(f194) Rz(f198); the X rotation is gated by f17c != 0 (not f190).
- view108 = T(f1a0+f1c0,f1a4,0) R2 M.
- final48 = existing matrix at gfx+c8 times view108. The original helper 52fc call at 6734 also computes a local vector; its result is not fed into the final matrix multiplication. It is not ported here.

`OriginalView` takes raw fields, not guessed semantic camera angles. It preserves intermediate rounding and actual branch gates. `3ca0` shortest-angle delta also recovered, with ±2048 both allowed. 512 synthetic field sets were compared against independent NumPy reference outputs; the final matrix product for each was also executed using the original 6e2fc machine words (8192 output elements matched). Whole-camera state selection and projection initialization are NOT yet verified by ARM execution.

## Next unresolved dependencies

`24ee0` selects camera mode 0/6/7/10; `26c30` initializes fields and `256e0` dispatches a second state. Mode 6 and 7 use angle delta at 3ca0 and a coefficient loaded from 25444 (float bit pattern 44b33333); exact conversion and all mode-specific field updates still need tracing. Original camera mode is read from level+11c24 when engine+fc is set; do not equate it with DAT terrain mode. Need decode mapping, camera target selection and movement, screen-size-specific projection, renderer special level flag/line drawing, and update-to-display scheduling before claiming exact intro. No runtime wiring or Android APK/device test this checkpoint; runtime remains 0.5. Original 42-level regression passes.

## Reproduce

`python3 tools/intro_audit.py`, `python3 tools/view_audit.py` (NumPy), `bash test.sh`. Audit produces LUT binary, matrix CSV, verifies original opcodes; see view-audit-0.7.txt and view-test-0.7.txt. Machine-word excerpts in view-arm-0.7.txt. No empirical camera fit used.
