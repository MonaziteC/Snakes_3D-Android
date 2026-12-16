# Preview25: choose one of three touch modes

Options → Controls → Control mode, available also from Pause. The new preference uses stable integer values, default Tap; selecting saves locally, clears existing turns/holds, and does not restart the stage. Main and research are not changed.

- Swipe: horizontal short drag turns. Side double tap generates a sharp turn, a single side tap does not steer. Long vertical swipes boost/brake; center double tap uses item.
- Tap (default): legacy wide side lanes turn immediately on DOWN. Same-side taps enqueue ordinary turns, no double-tap delay or special handler. Horizontal swipes do not steer. Long vertical swipe boosts/brakes; unconsumed provisional turn is dropped when it becomes a vertical action. Start from center for speed changes without an initial side turn. Center double tap uses item.
- Virtual buttons: eleven translucent buttons in two safe-area rows: turns, sharp turns, boost/brake, look left/right, item, camera, pause. Score/progress remain above, status is raised above pad. Direction/hold actions respond on DOWN; item, camera and pause confirm on UP in their rect. No free-touch gestures in this mode and pad not drawn during cinematics. Z is not assigned.

Signed DEX desktop regressions: actual settings chooser from master menu and pause, default/persistence in two sizes and languages; six normal Select/Continue gesture paths covering square, hex and curve; virtual pad in both grid types and sizes (nonoverlap, insets, DOWN/UP/CANCEL); ten cinematic paths and 84 unchanged campaign/practice completions. No physical phone test.

Build: unified `build.sh` with pinned SDK 35. Version 0.13-recovery-preview25 (47), same package and test signer. APK SHA-256 `66a0bb4925079e19b2ccaa62e4c78f7bab9e38b35d83a6b06d74ba688bab6410`; DEX `1a6c40b808a7f5d2781a519ecf6d411f6f21f9af206182d588c975c2a6363ced`.
