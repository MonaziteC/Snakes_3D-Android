# Preview 31: Snake Seeker detached tail

Baseline: Preview 30 (`c43ec81d2711b27a07fc69ad71e81a14346e648b`).
No input, hunter AI, collision threshold, score, or item-drop changes.

## Original S60v3 evidence

Offsets are ARM code-relative. `45ea4–45eac` calls the truncation route at
`44c38` with r2=0, disabling the optional `0x1d000` pickups. A successful
nonlethal truncation copies old positions and orientations into a separate
buffer (`44ca4–44d20`). The render path beginning at `3fcac` takes its
cross-section positions and orientations from that buffer and submits a
continuous mesh (`4024c`, `402b4`, `402d8`, `405cc`, `40618`).
Its local scale starts at 4096, loses 512 per world update, and switches
off on update 8 (`4199c–419c8`). This is not flying debris, opacity fade,
or eight display frames. Minimum-length fatal contact takes the separate
death route (`44c8c`). No original device video was used for this analysis.

## Port

Capture old chart stations before the live body is shortened. Render the
frozen joined tail and its edges through the terrain/camera projection
separately from the live snake's render interpolation. Legacy movement
reconstructs missing quarter-stations from its committed tile legs.
Use the world tick for lifetime; drawing does not age the effect.
Minimum-length fatal contact and shield removal do not spawn it.
