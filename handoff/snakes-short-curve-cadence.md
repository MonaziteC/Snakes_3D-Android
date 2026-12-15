# Curved short-snake cadence regression after Preview13

User report: during level 26 after a hard-wall hit shortens the snake, motion appears to lose frames. On Preview13 the authored actor owns this scene in both normal-menu modes, but the legacy curved fraction path becomes eligible at short length. It blocks the native render pose interpolation while its own fraction is ignored for native head projection. Keep the legacy branch when native actor ownership is absent.

Normal-menu replays at 1088×2432, requesting 120 Hz through desktop GLES, over 18 runs:
- L26 Select and Continue (three repeats each): straight into a real front-face hard wall with touch inputs t202 L, t225 R, t350 L and collision t469 at (39,7). Snake shrinks from 4 cells to 1. Same-world-tick repeated camera matrices 4/4→0/4 during the strike and 27/79→0/79 in callbacks +4 through +20.
- No-hit L26 short-snake control: matrix repeats 53/56→0/56. Actual hard-wall L17 (curved with an audited higher-priority actor) and L13 (flat) retained 248/248 frame hashes for camera, snake and draw counts.
- All 44 captured world samples per A/B route match, including Q, length, positions, committed events, and hit effects. No extra collision geometry. Desktop GPU and submission timing cannot establish physical Android display frame rate.
