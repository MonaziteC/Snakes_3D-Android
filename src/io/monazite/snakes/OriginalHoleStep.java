package io.monazite.snakes;

/** S60 aperture-only next-step kernel; deliberately not connected to Game yet.
 * Original E32 42c40–42ca8 checks the committed current grid coordinate and
 * compares its face with the head record four micro-steps earlier. A complete
 * cell step is four micro-steps (42b3c, 42ba0). Opcode 8192 (42d20, 3931c,
 * 3952c–39574) then replaces the proposed horizontal movement with an
 * equal-X/Z step on the other face. The renderer's mask is mirrored by
 * CLevel 3bf6c–3bfcc, so caller supplies an already symmetric aperture bit.
 *
 * This isolated kernel does not choose a heading, normalize coordinates,
 * handle explicit vertical commands, collisions, or infer missing history
 * after spawn/resume. A caller without verified previous-step state must not
 * fabricate a previous coordinate.
 */
final class OriginalHoleStep {
  private OriginalHoleStep() {}

  static int chooseStep(int current, int previousCommitted,
                        int horizontalTarget, int area, boolean currentAperture) {
    if (area <= 0 || area > Integer.MAX_VALUE / 2
        || current < 0 || current >= area * 2
        || previousCommitted < 0 || previousCommitted >= area * 2
        || horizontalTarget < 0 || horizontalTarget >= area * 2
        || horizontalTarget / area != current / area) {
      throw new IllegalArgumentException("expected valid grid positions and an in-plane candidate");
    }
    if (!currentAperture || previousCommitted / area != current / area) {
      return horizontalTarget;
    }
    return current < area ? current + area : current - area;
  }
}
