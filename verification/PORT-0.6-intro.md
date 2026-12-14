# Opening sequence — SIS reverse-engineering checkpoint

Original E32 payload SHA256: `b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02`. Addresses are decompressed payload offsets (runtime code-base bias 0x8000). N-Gage video is visual reference only.

## Recovered normal update path

States 5 and 14 dispatch to 0x29474. State 14 has additional initialization at 0x295a0; terminal-level state 8 and the internal repeat/skip path are not implemented. For ordinary initialization with zero counter:

| Instruction offsets | Effect |
|---|---|
| 296e8,2970c | gfx+1b4 = 1536 |
| 296f0 | level+1265c = 1 |
| 298c4–298fc | counter++, offset=(offset+20)&4095; update camera |
| 29904–29910 | at counter 80 clear engine+c09c |
| 29914–29938 | at counter >=100 write gfx+2ac=2, +2b0=0, +2b4=1; enter phase 2, counter=0 |
| 294a8–294e8 | offset=(offset+17)&4095; update camera; counter++ |
| 294ec–2956c | at counter 33 write gfx+2ac=1, +2b0=0, +2b4=1; clear level flag; reset offset and enter game state 2 |

4096 angle units per turn. Initial offset 135 degrees; phase boundary 3536 units; last pre-reset offset 4080 units. These are relative Y-axis rotation terms, not absolute camera azimuth or position. The 133 updates are not necessarily 133 displayed frames; 29944 can loop inside a single dispatch. No wall-time claim.

At 62cc–62f4 the graphics matrix adds base gfx+180 and intro gfx+1b4, constructs the 4824 Y rotation and composes it with existing rotation using 4fb8. The original quarter-wave lookup at 3a98, quadrant signs, integer truncation and original 257 entries are transcribed into OriginalIntro.java and IntroTrigTable.java. Input table bytes are extracted from 740c8 and 74088 (literal pointers at 4518/451c). This is a partial engine component, not a full view matrix.

## Rendering evidence and remaining work

The level flag at +1265c is tested at 35d18–35d24, and leads to a color override (0x888) in level renderer paths around 3609c and 36eb4. This is an intermediate palette value, not proof of the final line color. The framebuffer mode-2 path 22a74–22ad4 indexes the original color table with 0xe000 OR RGB444. Mode change at update 100 is verified; LUT generation and final wireframe/filled compositing remain unresolved. Text fades around 2d248 and 2d5a8 are not evidence of surface alpha fades. Do not replace with a generic white-to-color linear interpolation.

Camera base calculation at 24ee0 has multiple modes, target selection and smoothing. Projection/translation/rotation order, per-mode initial values and timebase still need recovery. OriginalIntro is intentionally not wired to Scene or Main until the base view matrix and rendering transitions are recovered. Android runtime stays 0.5. No APK or device rendering test performed.

## Reproduction

`python3 tools/intro_audit.py` decompresses the original E32Image, checks hash and instruction words, checks Java table against original bytes, and generates independent Python reference CSVs. `bash test.sh` compares all 134 state snapshots and 4096 angle outputs against the reference, then runs existing game regressions. This verifies the transcription against the extracted constants and reference implementation, not against executing the complete ARM engine. See intro-arm-0.6.txt and intro-test-0.6.txt.
