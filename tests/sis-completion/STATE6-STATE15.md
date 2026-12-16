# S60 stage completion clock (proof fixture, not a production state)

- Normal open state2 compares snake+3128 with CLevel+728 (DAT target), 26bb0–26c1c queues audio category 19, sets snake+3148 and +2880 via 46520, changes state6. Timed bonus state15 path at 26914–269d4 uses original clock/complete flags, not normal target. Separate game completion state9 is not modeled.
- 2994c state6/15 subphases: phase0 yaw+8 and widget-managed closed check; first ordinary row 29ab0 sets widget10 +56=30 and +52/+50=0, 22008 closes after its next17 updates, and 29adc observes it gone in the following callback (48 ordinary). Bonus instead watches existing widget9 state; the fixture needs that visibility supplied, it does not assume ordinary duration.
- Phase1/phase2 16 each, yaw+16 each, palette mode1/2. Phase3 yaw+24 and advances actual40 callbacks via early counter double increment. 207d0 reads native remaining time and skips phase4 when zero/clock-expired; otherwise phase4 is41, yaw+24. Phase5 yaw+16 and88 callbacks; palette mode3 at original counter80.
- 29a58–29a80 computes category Time Bonus: ten times nonnegative native limit minus elapsed per 20640. First phrase resource IDs 211/212/213/214 (level complete / bonus complete / time bonus / total score). Phase5 final aggregates score/bonus, increases stage index and enters state12. State12 28e8c..28ff4 activates dispatch for next stage by encoded type; not an input-wait menu. Android's existing explicit Continue should not be silently auto-clicked as part of this research.
- 2383 directly swings Main into COMPLETE and disables fixed callbacks when Game.done; this fixture verifies clock/award but does not attempt runtime choreography, effect selections, decoded S60 audio bank mapping or exact snake path.
- Local Java8 result SIS_COMPLETION_CLOCK_L03_B01_PASS: actual Level 3 ordinary and Bonus 1 packed assets, single award in existing Game, native time-remainder skip, and externally held bonus overlay. No APK or CI.

## Confirm during settlement

S60 key-down 0x35/0xa4/0xa7 (0x3082c–0x30854) arms the repeat
latch; the state 6/15 callback loops via 0x29f58. Phase 0 and 1 clear
the latch on entry (0x299cc and 0x29b3c). Phase 2 can reach the stage
score checkpoint at native phase 3 counter 17 (0x29cdc; Java phaseTicks
9). With a time bonus, the next checkpoint is the phase 4→5 boundary
(0x29de8); when time is exhausted, that confirm reaches the total score
without a phase 4 stop. The total
score checkpoint is phase 5 counter 49 (0x29e74; Java phaseTicks
41). A later confirm can finish the remaining phase 5 callbacks.
Android maps a completed, stationary tap to the native confirm window
at touch-down and discards releases that cross a checkpoint. All score,
time-bonus, camera and world callbacks still run; opening/death skip and
the ordinary natural timeout are unchanged.
