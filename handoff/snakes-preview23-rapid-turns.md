# Preview23: rapid left/right turns

Preview22 `5d3d5d8e67ca12df27589e698192610afdc6c04e` had two independent losses: a side tap invalidated by an overlapping second thumb, and a third mixed-direction touch replacing a second accepted turn that was awaiting a cell boundary. Ordinary taps now keep independent pointer state; the sharp-turn and item double-taps still require a single pointer. HUD button priority is preserved, and the Preview22 tap zones, swipe logic and no timer on ordinary taps remain.

The touch queue accepts up to four queued turns, in order. At capacity a new command is rejected without overwriting an older one; a square-grid sharp turn either appends the whole two-step turn or none. Touch lifecycle/owner cancellation and native consume-face turn sign are preserved. Keyboard/script semantics and the native one-latch-per-cell/forced-transition rules are unchanged.

Final signed DEX desktop gates: six normal-menu routes (L01 square, L09 hex, L20 curved hex × Continue/Select), overlapping fingers and four consecutive touch inputs consumed in order. L20 test crosses a forced surface transition, so its fourth admitted turn is ignored by the existing terrain rule, not overwritten. Idle keyboard/script, cancel and sharp-turn tests, six ordinary gesture routes, ten cinematic routes and 84 natural completion results pass; no physical phone test.

Version 0.13-recovery-preview23, code 45. SDK/Build Tools 35. After consolidation, build via `SN_SRC=/path/to/checkout SN_ROOT=/path/to/toolchain-and-key SN_OUT=/path/to/output bash build.sh`. Same test signer. Original Preview23 APK SHA-256 `2f93e431a5521f76fd52a3e8871e9f12f4c55d0d36e8862f6710c51b615b9503`; DEX SHA-256 `035e518e3b9b1c1b2645d2918ef5701d773f63d93e96680165e02b27ecbd3809`.
