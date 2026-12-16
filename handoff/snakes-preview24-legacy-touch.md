# Preview24: classic tap timing plus swipes

Built on reorganized develop `d8a4058f0ba0c8176dd1fb4876397c5a18698976`, whose src/assets/res match Preview23. No main/research changes, no branch or README changes. Prior default classic touch registered side turns at ACTION_DOWN across the 42% bands of the main playing area, while Preview23 registered on ACTION_UP and had narrower bands. Real HUD probes reproduced six out of six registered at DOWN in Preview19; Preview23 missed four of six probe positions even at UP. Preview24 again matches all six at DOWN.

The old direct-turn regions produce a provisional turn immediately. A qualifying swipe can replace/retract only that contact's unfinished slot in place. Once a turn has been consumed, a horizontal swipe from the same contact never issues a second turn; use the center strip for swipe-only input. Up/down long swipes still boost/brake. Deep outer lower corners are the separate sharp-double zones; center double tap still uses the item. The four-slot queue, native forced transitions, camera and pause bindings remain. Ordinary taps never wait for a double tap.

Signed DEX host regression through both normal Select and Continue in L01/L09/L20: tap, opposing swipe before/after queue consumption, overlap and selective cancel, sharp corner double, center item and clean swipe. Ten cinematic cases and 84 natural completion results match Preview23. Actual phone feel not tested.

Build with the unified script: `SN_ROOT=/path/to/pinned-toolchain SN_OUT=/path/to/output bash build.sh`. Version 0.13-recovery-preview24 (46) with original app and test signer. APK SHA-256 `4fe19dd4811a046d782a03fe13277ab13d5c8624e95d5177e25e6c990e1a255b`, DEX SHA-256 `d33e0e6b166ce78e1943065d6764aba21829c0752c1c9ed26dfed789cbfd66d6`.
