# Authored root menu entrance and exit

Actual SIS root CMenu/CButton stack callbacks: four positional/height steps with the text suppressed and the completion flag cleared on callback five. At 240×320 the first button moves from the middle (top 160) toward its resting top 90, while the last moves toward 210. Earlier use of a different 15-update animation helper was not evidence for the root route.

Follow the Android safe-area row positions, preserve the current backdrop and all menu targets, and animate only the root rows. The first rendered position is shown as a thin row rather than a full-height overlapping precallback frame. Wait approximately 234 ms from a settled root tap before invoking the destination, preserving the animated exit. A first completed press is retained; duplicates do not enqueue. Pause freezes the animation clock and cancels a half press without dropping a completed tap.

Actual signed APK DEX executed the native phase comparison (24 samples), full startup logo timeout and shortcuts, New, Continue, Select, Options, hardware Back and rapid pointer actions at 240×320 and 1088×2432. Lifecycle probes paused at entrance, middle and end exit and verified exactly-once navigation. Other subpages do not acquire new entry/exit animations in this commit.
