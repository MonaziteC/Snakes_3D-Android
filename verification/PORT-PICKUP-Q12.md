# Original CPickup animation, native update units

Analyzed the unpacked E32 payload, not timing from a different N-Gage build.
Offsets are unpacked payload addresses. Original effect dispatch is not
enabled in the Android scene by this change.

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
- Unknown: the production event that sets CPickup+53, actual clock mapping
  between native updates and Android frames, and original transient CLevel
  shading/collision synchronization. A static Java fixture exercises the
  recovered model and does not put the unverified branch into normal gameplay.
