# S60v3 draw-distance test (not a release)

The shared gameplay terrain renderer now measures homogeneous camera W, not distance
in tiles from the snake. RuntimeCamera.world has already applied the cell geometry;
RuntimeCamera.matrices imports row 3 of the native Q12 camera/projection chain into
GL's row W. Canvas fitting affects X and Y, not W. The base clip limits recovered
from native 6084 and 6124 are 3072 and 37376 (Q12); 6a18 accepts both boundary values.
For perspective floor/line primitives a far flag rejects the primitive, rather
than extending the horizon by wrapping extra board copies. A straddling near
edge is interpolated in the Android triangle/line backend.

The original coarse pass 35c28 / 1f564 transforms terrain-node corners and rejects
by common clip flags. The Android broad phase is an equivalent-purpose conservative
row span, not a port of the native quadtree. It follows each actual column,
including the rotated X axis and wall height on deformation mode 7, separately
for odd/even hex rows. Supported gameplay terrain modes 2, 3, 7 have linear Z
translation per column. Spans only select candidates: map holes, faces, the
surface meshes and material dispatch are still evaluated by Scene.

Colors on ordinary terrain use the recovered default 6920 RGB444 ramp (39961,
26869). Native 37964/3798c and 379c0 render the two fogged ordinary materials;
379d8/379f0 disable fog for special emissive tile batches; 37a14/37a28 enable it
again for walls; occupied-cell rims have a fixed material. The original native
software rasterizer, mid-run camera-specific fog variants and an exact per-frame
SIS reference were not reproduced. No change to map select or top-down mode 0:
those cameras do not use normal perspective W.

## Check locally

From the checkout (JDK, Python + Pillow, Mesa EGL/GLES2; no device required):

    PIXEL_OUT=/tmp/sd-normal python verification/terrain-distance/check.py --boundaries
    PIXEL_OUT=/tmp/sd-all python verification/terrain-distance/check.py --exhaustive
    python verification/terrain-distance/readback.py /tmp/sd-normal
    python verification/terrain-distance/readback.py /tmp/sd-all
    for img in /tmp/sd-normal/*.png; do cmp "$img" "/tmp/sd-all/$(basename "$img")" || exit 1; done

Uses the actual stage lifecycle and Scene.onDrawFrame mesh production with host
Android bindings, then replays those buffers and the production shaders on Mesa
GLES2. Does not claim a phone benchmark or hardware test. On 1.0.4 base, both
opening and live frames for stages 01,16,20,24,26,35 and bonus_01 matched the
exhaustive candidate reference pixel-for-pixel (14 images at 1080 × 2340).

## Modern aspect test (preview 2)

The 3:4 reference stays on the original depth profile. A tall viewport adds
60% of the vertical fraction beyond that framing to the near–far span, capped
at 21:9. This is a measured framing choice, not a parameter claimed to come from
the SIS; it roughly restores the old flat forward view on 19.5:9 without the
old square radius or distant duplicates of objects. The fog samples the same
scaled depth span as the far clip; shaded regular materials retain the native
ramp, and the primary emissive palettes are still unchanged.

| Rendered portrait viewport | Far W |
| --- | ---: |
| 3:4 (original), or wider | 9.125 |
| 10:16 tablet | 9.962 |
| 9:16 handset | 10.381 |
| 9:19.5 handset | 11.058 |
| 9:20 handset | 11.135 |
| 9:21 handset or narrower | 11.279 |

The rule uses the actual GL drawing surface dimensions, not DPI or the device's
advertised panel dimensions. Wide tablet/Fold canvases use more of the
horizontal field while retaining original forward W. No new orientation is
enabled. Only true mode-2 wrapping maps may extend **background floor** beyond
the nearest tile chart, and only outside 3:4. This secondary render uses the
wrapped physical tile index for the base color and holes, and never emits
additional walls, emissive marks, occupied-cell rims, items or snakes. The
candidate window is calculated from actual clip planes, not a square search
radius. Bounded and curved maps still use only physical cells.

At 1080 × 2340 on the same L01 live replay, the first center-band ground
pixel at intensity ≥16 moved from y733 in preview 1 to y678 in preview 2
(1.0.4: y682). Scene submitted 7,632 → 10,740 triangle vertices on that
frame (1.0.4: 11,670); these are geometry counts, not FPS or phone results.
L20 live frame matches preview 1 pixels. L26 live center range was unchanged,
while its opening render gained depth. No real-device benchmarks were run.

Replay viewport sizes via SCENE_WIDTH and SCENE_HEIGHT, optional comma-separated
SCENE_LEVELS, and SCENE_MOTION=1 for continuous play/wrap and turn samples.
`--native-aspect` preserves the preview 1 range and nearest chart while keeping
the same actual viewport and simulation. `--exhaustive` checks the reference
path across the whole candidate floor, including the periodic fallback. Four
stages (01, 20, 26, bonus_01), eight still images per viewport at 3:4, 9:16,
9:19.5, 9:20, 9:21, 9:10 foldable, 10:16 tablet, 4:3 and 16:10 (72 images)
matched exhaustive GLES readback pixel-for-pixel. Another 36 motion/opening
images at 9:19.5 covered a real wrap in L01 and turns/motion in L20/L26 and
matched exhaustive readback.
