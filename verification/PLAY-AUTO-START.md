# Auto start after the native opening boundary (Android policy)

The native ordinary intro advances through `29474`, `298c4` and its phase
exit `294a8..29538`. In the existing reconstruction `OriginalIntroCamera`
keeps the last produced matrix, toggles framebuffer mode2 at tick100 and rolls
back to mode1 on completion tick133. This patch does not skip any intro phase,
turn it into a tap-only card, or change its duration; it only releases the
Android-only wait flag after that existing completion signal.

The release is once per `Game.reset` / new level. Both campaign and practice
construct RuntimeCamera via `Main.open`; a same-Game reset, when reached,
also becomes eligible without adding a fabricated second standard intro.
Pause/resume does not reset the gate. Background frames and opted-in debug
input/visual probes do not release it. Full native respawn presentation,
special intro variants, level cards, and world producer synchronization are
separate gates; this patch does not claim them.
