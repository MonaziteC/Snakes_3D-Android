# Ordinary terrain material (square and hex)

- Old Android 0.12 rendered a single .405 half-width bright tile. The db552a0
  build made that single bright tile full width, omitting the original second
  material and causing equal-color neighbor cells to look like long stripes.
- Original SIS square 37684..378d8 and hex 36a64..36d1c both batch two coplanar
  polygons. Center/column/depth transforms are shared. Bright regular panel
  uses scale 2662/4096 from literal 36670 and the regular branch, full dark
  substrate uses unscaled rim. Native shades substrate at half per RGB444
  channel (37758..37888 and 36b38..36ca4). The common submit draws bright
  first, then sets gfx+596 to -4096 for the dark draw (3798c..379c0).
- This patch decomposes the two opaque coplanar polygons into a dark ring and
  a bright inset, emitted through the same CLevel cell transform and a single
  GLES depth-bias-free path. Raw map true holes still emit neither.
- Transient nonzero 0x0f000000 native flags instead select 2867/4096 and boosted
  color for this ordinary material. Android does not yet reproduce those
  flags, so does not guess from color alone. Route pieces and wall/speed
  dispatches have separate source paths and are not changed here.
- Geometry regression samples rows z0/z1, columns x7..11, face1 of actual
  level03: adjacent colors are literally identical within each row
  (00BB22/009944), but CPU material tests verify a dark band on both sides
  of each physical shared edge. Existing actual level36 one-sided hole
  assertion verifies neither original layer is emitted for that cell.
