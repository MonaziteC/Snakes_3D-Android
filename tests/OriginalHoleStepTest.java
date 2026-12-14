package io.monazite.snakes;

import java.io.DataInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Focused fixture for the original Level 17 strip of paired apertures. */
final class OriginalHoleStepTest {
  private static void check(boolean condition, String detail) {
    if (!condition) throw new AssertionError(detail);
  }

  public static void main(String[] args) throws Exception {
    try (DataInputStream in = new DataInputStream(
        Files.newInputStream(Path.of("assets", "maps", "level-17")))) {
      int width = in.readUnsignedShort();
      check(width == 64, "Level 17 changed size");
      int area = width * width;
      in.skipNBytes(54);
      byte[] map = in.readNBytes(2 * area);
      check(map.length == 2 * area, "truncated Level 17");
      int regular = 7 * width + 3, aperture = 8 * width + 3;
      int next = 9 * width + 3;
      // 8 is stored tile7; floor with no modifier has raw zero.
      check(map[regular] == 0 && map[area + regular] == 0, "source is regular ground");
      check(map[aperture] == 8 && map[area + aperture] == 8, "expected paired aperture");
      check(map[next] == 8 && map[area + next] == 8, "expected adjacent aperture");

      int approach = OriginalHoleStep.chooseStep(area + regular, area + regular - width,
          area + aperture, area, false);
      check(approach == area + aperture, "approach must remain on face 1");
      int crossed = OriginalHoleStep.chooseStep(approach, area + regular,
          area + next, area, true);
      check(crossed == aperture, "touching the aperture permits a same-cell vertical step");
      int escape = OriginalHoleStep.chooseStep(crossed, approach, regular, area, true);
      check(escape == regular, "previous face differs: honor the supplied lateral candidate");
      int reverseCross = OriginalHoleStep.chooseStep(aperture, regular, next, area, true);
      check(reverseCross == area + aperture, "vertical step is symmetric on both faces");
      int tunnel = OriginalHoleStep.chooseStep(area + regular, regular, area + aperture, area,
          false, true);
      check(tunnel == regular, "explicit Tunnel request overrides aperture and face-history guards");
      check(OriginalHoleStep.chooseStep(tunnel, area + regular, aperture, area, false)
          == aperture, "cleared Tunnel request does not repeat");
      for (int dirs : new int[]{4, 6}) {
        for (int heading = 0; heading < dirs; heading++) {
          int h = OriginalHoleStep.onDestinationFace(heading, 1, 0, dirs);
          check(h == (heading + dirs / 2) % dirs, "preserve raw heading at the opposite face");
          check(OriginalHoleStep.onDestinationFace(h, 0, 1, dirs) == heading,
              "face-frame conversion must be reversible");
          check(OriginalHoleStep.onDestinationFace(h, 0, 0, dirs) == h,
              "no heading remap on a same-face step");
        }
      }
    }
  }
}
