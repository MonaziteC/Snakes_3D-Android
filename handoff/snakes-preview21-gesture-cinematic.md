# Preview21: unified touch, cinematic tap, full-window death fade

- Baseline: Preview20 `b8d6b238f391a124e53b3f7cff195afc59931667`. Version 0.13-recovery-preview21 (43), same application ID and test signing key.
- The only touch scheme now combines left/right side taps with horizontal flicks, long vertical boost/brake, side double-tap sharp turn, and center double-tap item. Side tap waits 161 ms from release (160 ms double-tap window); directional swipe remains immediate. Opposite side taps preserve order. The old preference is ignored. Camera/pause and keyboard remain.
- The bottom safe-inset HUD scrim was composited *after* the death GL flash; it is now omitted through the native palette cutscene, but returns in ordinary play. Keep the navigation surface transparent and disable system contrast scrim; safe insets still position controls, and system gestures are not intercepted.
- SIS S60v3 key path 0x307cc–30a74: down on 5 (0x35) or confirm (0xa4/0xa7) sets the repeat latch at +0xC09C for native states 5/14 opening, 6/15 settlement and 10 death. Release does not arm it. Opening repeats to a checkpoint (tick 80 or end); death advances a 16-tick phase; settlement has phase/checkpoint guards. Briefing state 13 advances separately. See `verification/preview21/sis-key-check.py` for ARM handler fixture.
- Android convenience: a short tap fast-forwards the current opening, death sequence, retry opening, or settlement to its end, not the next segment. It runs normal fixed world callbacks (no forcing score/lives/checkpoint, no active play tick), suppresses fast-forwarded one-shot sounds, then resumes the real world clock. An ongoing bonus injury before settlement is not a death cutscene. Drags, cancel and taps ending in a different phase do not skip or leak into turns. Existing briefing/epilogue behavior and visible pause button unchanged.

## Build and evidence

```sh
SN_SRC=/path/to/this/checkout SN_ROOT=/path/to/android-toolchain-and-test-key \
SN_OUT=/path/to/output bash build-preview21-local.sh
```

Local SDK / Build Tools 35, Java 8 source level, min API 26. No CI. APK SHA-256 `577b7cde2e2a6671e9e0590dbb9d8047d3bff84f39174dc31c8a70ae89ebb208`; packaged DEX SHA-256 `1d2ac6c3022535cde776e357ee7f6d60881936f17dd7dc34fe52f9c30b0751fe`.

Signed-DEX desktop regression: 6 gesture paths, 10 cinematic paths including normal/bonus, 4 inset tests (72/126 simulated px x Continue/Select), 6 death letter-reset paths, and 84 natural normal-menu completion routes with unchanged results vs Preview20. The inset gate records the actual HUD extension draw (not a screenshot from an Android device). Android system compositor and physical input latency were not device-tested.
