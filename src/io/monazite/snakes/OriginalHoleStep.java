package io.monazite.snakes;

/** S60 aperture-only next-step kernel; deliberately not connected to Game yet.
 * Original E32 42c40–42ca8 checks the committed current grid coordinate and
 * compares its face with the head record four micro-steps earlier. A complete
 * cell step is four micro-steps (42b3c, 42ba0). Opcode 8192 (42d20, 3931c,
 * 3952c–39574) then replaces the proposed horizontal movement with an
 * equal-X/Z step on the other face. Activate with Tunnel (41490–414a8)
 * sets the same latch without doing any immediate movement; 42d00–42d20
 * consumes that latch at the next committed cell step. The renderer's mask is mirrored by
 * CLevel 3bf6c–3bfcc, so caller supplies an already symmetric aperture bit.
 *
 * This isolated kernel does not choose a heading, normalize coordinates,
 * own latch lifetime, handle collisions, or infer missing history
 * after spawn/resume. A caller without verified previous-step state must not
 * fabricate a previous coordinate.
 */
final class OriginalHoleStep {
  private OriginalHoleStep() {}

  static int chooseStep(int current, int previousCommitted,
                        int horizontalTarget, int area, boolean currentAperture) {
    return chooseStep(current, previousCommitted, horizontalTarget, area, currentAperture, false);
  }

  static int chooseStep(int current, int previousCommitted,
                        int horizontalTarget, int area, boolean currentAperture, boolean tunnelQueued) {
    if (area <= 0 || area > Integer.MAX_VALUE / 2
        || current < 0 || current >= area * 2
        || previousCommitted < 0 || previousCommitted >= area * 2
        || horizontalTarget < 0 || horizontalTarget >= area * 2
        || horizontalTarget / area != current / area) {
      throw new IllegalArgumentException("expected valid grid positions and an in-plane candidate");
    }
    if (!tunnelQueued && (!currentAperture || previousCommitted / area != current / area)) {
      return horizontalTarget;
    }
    return current < area ? current + area : current - area;
  }
  /** Change only the port's frame of reference, keeping the original raw
   * heading. The input source-face turn, if any, must already be resolved. */
  static int onDestinationFace(int sourceWorldHeading, int sourceFace, int destinationFace, int dirs) {
    if ((dirs != 4 && dirs != 6) || sourceWorldHeading < 0 || sourceWorldHeading >= dirs
        || sourceFace < 0 || sourceFace > 1 || destinationFace < 0 || destinationFace > 1) {
      throw new IllegalArgumentException("expected square or hex heading and valid faces");
    }
    return (sourceWorldHeading + (sourceFace == destinationFace ? 0 : dirs / 2)) % dirs;
  }
}
