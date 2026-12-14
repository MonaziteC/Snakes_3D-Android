# 0.9 — Original camera and deforming terrain computation chain

Authority: original S60v3 SIS E32 decoded payload, SHA256 b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02. Addresses below are payload offsets. No trajectory parameters fitted from N-Gage video.

## Recovered chain
- 341c0: produces width+3 column matrices (columns -1 through width+1) for the three terrain modes actually found in the 60 DAT files. Mode 2 identity; mode 3 X translation (column-center)<<13. Mode 7 updates bend and decrements remaining, clears the active flag at zero. At bend=0 use flat translation; 0<bend<512 blends flat and -512 extent matrices with weights 4096-8*bend and 8*bend (each product truncated separately); bend>=512 uses negative bend clamped to -1024. Exact signed integer radius calculation uses 25739, signed division, and Q12 matrix composition. These are actual generated matrices, not circular interpolation fitted visually. The trigger that sets the increment/count is not yet traced; synthetic cases supply those fields.
- 447b0: interpolate body position and angles with body+c80 Q12 weight; apply two rotations (including body+160 yaw offset), depth translation from 33028 and local column matrix from 331c4, transform homogeneous origin. 33028/331c4 handle wrap, boundary and interpolation conditions. 44b44 returns interpolated first two angles plus negated terrain tilt from 3a974. Mode 7 tilt uses fixed 1024/width, even during matrix deformation. Mode 6 tilt uses the real inverse tangent table's 3c00(1024)=159. Body field producer and actual update schedule still unresolved.
- 24ee0: now exercises real getters in the audit, not modeled camera inputs; secondary dispatches 0/1/2/6 and default outside 0..8 transcribed, including mode 10's -327 angle offset and the original Q12 angle tracking. 63a8 generates the final matrix. C8 is in/out, with writes to indices 5,10,14 when applicable. Dispatches 3,4,5,7,8 depend on additional object/level state and throw instead of using fake behavior in Java. These branches have not been proved unreachable in actual levels.
- dfb8..e124: constructor initializes C8 and view108, original f178 and g18c both 16793, C8[14]=999, C8[5]=-4096, C8[10]=0. 306f8 user cycle: 0->6->7->10->0, other mode values remain; clears +fc, sets +fd. This is a selected constructor slice, not the whole graphics constructor.
- Corrected 0.6/0.7 trig: at 3b4c..3b60 the interpolation toward lower index includes a direction sign. Both previous Java and prior Python reference missed it; corrected fixtures and reference. Direct 8192 actual 3b78 calls (4096 each sine/cosine) match the corrected result, including the original table wrapping behavior. Do not replace with floating point sin/cos.

## Validation
Bounded ARM interpreter in tools/camera_audit.py, actual original instructions for the functions under test. External imported numeric conversion, comparison, division modeled. Struct inputs, frame flags, matrices, timing and body fields are synthetic fixtures, not a recording of original engine states. No full Symbian emulator or device rendering. All three DAT terrain modes and all four normal camera modes covered.
- 480 target getter pairs, 7 outputs per pair.
- 52 terrain generation calls, 27664 matrix words, plus deformation state checks.
- 216 full normal camera calls (terrain generation, optional reset, camera, final matrix); 14040 field/matrix words match.
- 8192 direct trig calls; 12 view-cycle inputs; 34 constructor field/matrix words.
- Existing tests retained; original resource hashes and 42 main/bonus simulated completion tests.

## Reproduce
From Snakes/ run:
```
python3 tools/intro_audit.py
python3 tools/view_audit.py
python3 tools/camera_audit.py
python3 tools/camera_target_audit.py
python3 tools/terrain_matrix_audit.py
python3 tools/camera_chain_audit.py
python3 tools/camera_lifecycle_audit.py
bash test.sh
sha256sum -c verification/original.sha256
```
CSV outputs, logs, and selected ARM disassembly are included. Prior 0.8 documentation describes the then-current state and is superseded by this record.

## Remaining limitations
Normal camera math chain is recovered, but not the complete game camera subsystem. Special object-target dispatches 3/4/5/7/8, actual body field evolution, deformation event triggers, complete flag and frame timing lifecycle, original screen projection/rasterization and intro wireframe renderer remain to be traced and compared. No claim of exact visible trajectory or pixel equality. Java research modules remain separate from Android runtime (0.5); no SDK build or APK in this checkpoint. This avoids silently mixing verified original fixed-point math with guessed Android state conversion.
