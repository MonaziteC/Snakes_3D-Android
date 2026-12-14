# Original CPickup animation, native update units

Analyzed the unpacked E32 payload, not timing from a different N-Gage build.
Offsets are unpacked payload addresses. The normal scripted spawn ramp is
enabled by this change; fragment dispatch is not.

- 0x47b34–0x47b44 sets +56 scale 0 and +716 spawn flag 1 on configuration.
  0x47574–0x47598 increments Q12 scale 512/update, caps at 4096 after eight
  updates, then clears +716. 0x4759c–0x47618 also handles dependent CLevel
  transient rendering; not ported here.
- For the procedural large pickup 0x12000, 0x471fc checks +53, and 0x47498–0x47504
  uses the regular 14 vertices and 24 indexed triangles when it is clear.
  0x47208–0x47494 instead draws **24 separate triangles** from those same
  indexed vertices. The count 3 at 0x47250 and 0x4727c is the number of vertices
  per triangle. It is not three separate models.
- 0x46b48–0x46cf4 initializes a local pivot translation **N** as arithmetic
  Q12 shift of negated coordinate sum × 0x15555, plus starting translation
  and translation velocity both **−N** per triangle. The divisor approximation
  is not Java's signed `sum/3`. For the first triangle N=(0,682,2047).
- 0x47324 builds uniform scale (0x4a94); 0x4736c builds a fixed-point Z-axis
  rotation (0x495c). Transform order (0x4fb8/0x6e2fc) is
  local model `T(current) × Rz(angle) × S(scale) × T(N)`, before existing
  world/board matrix. The rendered angle and translation advance at
  0x476f0–0x4774c. The explosion age increments to 16, scale drops by 512
  from update 9, and the next native update sets +52 hidden at 0x47758.
- Scripted energy route factory 0x31e14 sees animation-bypass flag 0 at call
  0x32974. The immediate CPickup update at 0x31fc0 makes the first visible
  scale 512. For pool drops, 0x38a08 receives r3=1 at 0x38d38, 0x38e30 and
  0x3d3ac. At 0x38c7c–0x38c98 r3 is restored and scale is set to 4096 before
  the mandatory update. The port does not scale ordinary pool Drops.
- Native CLevel updates through 0x37fc4 from both game path 0x267f4 and
  opening camera path 0x29448; the CPickup update is reached from that
  function's normal branch via 0x383ec→0x381bc–0x381c4. Clock source
  0x00fac loads 46874 µs from 0x15e8. Android accumulates the same fixed
  step in PLAY, including opening and start-wait, independent of collision
  ticks; screenshot probes advance the same clock. Pause/menu do not age it.
- Fragment flag +53 does have a non-zero write at 0x3828c: the obstacle
  branch checks CLevel world mode +2900==3 and cell flag 0x20000 at
  0x38258–0x38268. Do not treat this as a general pickup-collection event.
  Complete dispatch ownership and CLevel effect shading/collision
  synchronization have not yet been ported. Fragment state remains tested
  only, outside normal gameplay.
