# 0.4 source-only verification

## Recovered ARM behavior

Offsets refer to the decoded E32 payload, SHA-256 b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02. See `curve-path-arm-0.4.txt` for disassembly and `curve-path-audit-0.4.txt` for reproducible binary checks (`python3 tools/curve_path_audit.py`).

- DAT mode byte flows into CLevel +752 and matrix dispatch 0x341c0. Mode 2 (38 maps) uses identity matrices, mode 3 (18 maps) uses per-column translation; mode 7 (4 maps: level-17, level-20, level-26, bonus_03) has a distinct deformation branch 0x34c14.
- The mode-7 steady branch 0x34f84–0x350f4 uses angular extent -1024 Q12 turn units (quarter turn), integer division by board width, Q12 radius using constant 25739, and Z-axis rotation/translation composition. Startup stores 4096 at +768 (0x3591c), which is clamped by the matrix builder. Fields +760/+764/+768/+772 show runtime deformation machinery; its intermediate transforms and triggering scripts have not been reconstructed.
- Scene applies a continuous head-local tangent projection derived from the recovered steady-state parameters to floor, walls, objects, snake and its normal-offset heights. Opposite-side separation is corrected from 2 to 1 cell (8192 Q12 world units, two world units per cell in this matrix branch). Per-vertex interpolation, camera projection, seam handling, and tilt are Android adaptations, not instruction-exact ports. The original logical collision/topology rules are not independently verified by the geometry test. The current runtime uses steady bend only.
- TLevelPath 0x31ffc–0x322d0 restores base cell colors, distinguishes endpoint 0x100000 and intermediate 0x200000 flags, sets RGB444 0x008 and updates an 8-entry ring. The white input literal at 0x327ac is 0xfff, vector addition helper 0x6f248 and clamp helper 0x6f098 confirm the RGB444 ramp: ddf bbf 99f 77f 55d 33b 119 008. Replaced invented white strips with per-cell blue/white trail lighting. Original rate, trigger mesh scale/placement, secondary color buffer, floor mesh cross-section and material rendering remain unverified. Current pulse ping-pongs at an estimated rate of 8 cells/s and endpoint trigger objects are retained for usability.

## Verification

`bash test.sh` passed: 60 boards, four mode-7 boards, closed original pickup mesh, curve parameter/normal-offset and RGB ramp unit tests, 1097/1097 reachable points, 42/42 main and bonus independent scripted settlements. This is simulation of the port, not original-vs-port replay. `sha256sum -c verification/original.sha256` passed. No Android SDK present: no 0.4 APK, no actual device/OpenGL compilation or visual verification. Historical 0.2 screenshots and APK reports are not 0.4 evidence. No GitHub upload.
