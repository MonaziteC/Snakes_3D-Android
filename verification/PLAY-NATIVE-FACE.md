# Native camera face basis

- `35b80` native world placement gives Q12 body Y=-4096 (face0) or +4096
  (face1). `41ec8` at `41f1c..41f30` gives horizontal pitch 2048/0.
  `41ef0..41f0c` gives vertical-up pitch1024 and vertical-down pitch3072.
  `447b0` and `44b44` consume physical body +124/+128/+132 and +140..148
  plus the current ring deltas. Android previously supplied Y=0 and pitch=0
  for both faces and overrode the old Scene-side flip with the native matrix;
  the renderer preserved input gait but put the underside in the wrong
  camera coordinate frame.
- Android now gives native settled endpoints. On a represented face change it
  interpolates Y and the matching signed half-turn over its existing
  previous-body-cell -> target fraction, avoiding an arbitrary UI-only
  angle or a second gesture inversion. It does not implement every original
  88-byte ring transition (`42870..429a4`) or its exact timing.
- Active map plane stays at Y=0; model heights extend outward on the active
  side, and snake ring origins use the corresponding original plane-relative
  Y. Known source original floor/wall and color geometry has not been
  replaced. The inactive-face stacking and selective LEVEL preview remain
  Android adaptations; no claim that all flips or views are device-identical.
- `ScreenTurnTest`: level03,28,07,20 actual Game turns and next cells across
  four modes/species, and quarter-step face endpoints. Original 1ac6 fails
  at level28/mode0; patched fixture passes. These are CPU source tests, not
  Android gesture instrumentation or FPS.
