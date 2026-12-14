# 0.3 source-only verification

Input SIS byte-identical to user's original upload. `sha256sum -c verification/original.sha256` passed. Original assets unmodified. The prior APK audit and screenshots pertain to 0.2 only.

## Binary evidence

Decoded E32 payload SHA-256: b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02. Offsets below are decoded payload offsets, not SIS offsets.

- `0x35b80` CLevel coordinate constructor copies input coordinates and sets the surface Y to -4096 / +4096 depending on face (Q12). The renderer maps the currently active surface to zero, the opposite to -2 grid units, and reverses outward heights. Double-sided candidate selection is based on `_u.spt` or explicit side-0 records, not a decoded original mode flag.
- `0x46704–0x46b38` CPickup constructor: straight-line ARM dataflow evaluated by `tools/pickup_mesh.py`, checking payload hash, constructor helper at `0x6f500`, instruction classes, 14 vertices, 24 faces and 36 two-incidence edges. Ordinary pickup style-to-geometry mapping and animation are provisional.
- DAT mode byte preserved: {2:38, 3:18, 7:4}. Meanings and curve transform still unknown; these values are not treated as curvature flags.
- Energy channel profile and inter-face animation are approximations pending recovery of original draw routines. No claim of original curve rendering.

## Tests

GeometryTest: 60 boards; 26 reverse-face candidates; exact pickup mesh topology; two-face coordinate tests.
PortTest, Smoke, Reach, Drive: passed. 60 start neighbors checked; 60 boards; 1140 points, 611 paths, 8551 simulated collections; 1097/1097 reachable points; 42/42 main/bonus independent scripted runs reached settlement. See route-test-0.3.txt. These tests use pure Java Game, not Android/OpenGL. No Android SDK or actual device verification in this session. Rendering/UI compilation and behavior not established.
