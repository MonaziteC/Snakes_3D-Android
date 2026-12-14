undefined
For only the source-proven moving-life sprite scene, use -e overlay true against the visual overlay candidate. This captures state10 phase3 alone rather than spending capture time on the other images. A screenshot whose before/after observations leave phase3 is explicitly inconclusive and fails the requested capture gate.

For a phase4-only target, use -e overlay_phase 4. The capture records exact state10 before/after, and fails if it does not stay in phase4. Evaluate a phase4 image against the sparse 240×320 layer with its actual tick, not against a scaled solid sprite. P2 requires an actual world destination and is not optically emulated by the tester.
