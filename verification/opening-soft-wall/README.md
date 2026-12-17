# Quiet soft-wall impacts during moving opening scenes

In the original S60v3 dispatcher, opening states 5 and 14 share entry
`29474`; normal and bonus settlement states 6 and 15 share entry
`2994c`. Opening writes actor quiet flags at `296f4–29704` and runs the
ordinary collision world update at `298f4` and `294cc`. Settlement
phase 2 enables the same flags at `29c44–29c54`, before executing the
next world tick. The soft-wall branch `42e14–42e60` bypasses impact
audio and length loss when the flag is set but still calls the wall
effect at `42e68`. Its body `3a7c0–3a970` removes the hit tile's wall
bit and activates a resource-15 explosion on that tile.

A controlled ARM replay with the real wall-clear/particle-activation
instructions (geometric/model service substitutes) produced flags
`0x20100 → 0x100`, effect active, resource 15, damage 0 and no audio call
at the L35 coordinates. It does not claim a full original frame replay.
The unmodified Android L35 DAT-derived board naturally reaches soft wall
cell 7766, face 1 at x=22,z=57, at the 21st opening callback. The port
previously moved through without clearing because the non-collecting
opening bypassed the live impact branch.

The shared fix clears the hit face only, enqueues the existing soft-wall
explosion, and uses the already established HUD effect clock. It leaves
normal live impact behavior and normal settlement intact, and does not
turn formerly static legacy opening levels into moving actors. Bonus
settlement phases 0–1 retain their existing impact behavior.

Run with `verification/opening-soft-wall/run.sh` (Android 35 JAR via the
SDK environment or `ANDROID_JAR`). The host fixture checks the real L35
Continue and Select opening, real same-level retry with a fresh wall,
opposite-face and hard-wall controls, unchanged motion and timer compared
with an empty cell, effect expiry, and synthetic walls around real native
bonus opening/settlement actors. It is not a handset render test.
