# SIS briefing camera

Native state 13 uses fixed screen focus (120,200 at 240×320), fixed projection scale of 35000, tilt -392 Q12 and +32/4096 turn per authored callback. Floor translation depends on the DAT geometry, not the rotated silhouette. The old Android post-processing recomputed a visible-geometry fit every frame, moving the optical axis and changing magnification.

The briefing-only implementation uses the native camera matrix and fixed viewport framing from a full-turn safe map envelope. It preserves natural perspective and safe-area accommodation, not original-screen pixel sizes. It does not change selection or active-level controls, text, touch, or camera. V2 is deliberately rejected for cropping a moving prop in intro13 (before L21) at 1088×2432.

Native ARM camera gate: 5 representative square/hex introductions, 640 steps, all 10,240 fixed-point matrix words identical. V3 desktop geometry gate: 15 actual scripted intros × 2 output sizes (240×320, 1088×2432) × 129 phases, none clipped; real-menu tap advances once. A separate 257-phase sample covers key maps and the L21 prop. No mobile frame-rate or pixel-exact S60-size claim.
