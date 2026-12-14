# Direct touch recovery (unreleased)

PLAY owns the Android pointer stream at Activity.dispatchTouchEvent, converts screen coordinates into overlay coordinates, and retains routing through UP/CANCEL; menus keep their normal dispatch. This does not establish that the old surface intercepted touches. There are no virtual play keys. The lower status HUD is not routed as a gesture, and its Pause control is unchanged. The complete HUD-free interactive space does not shrink to the original fitted camera rectangle.

Tap the left or right middle of the screen; it steers on DOWN (one turn, no repeat on UP). Top: hold a side to look, tap center for Camera. Bottom of the play area above the status HUD: hold left to slow/right to boost or tap center for a power-up. Hex hard-turn: hold middle-center, touch a side with a second finger. The Ready card can start without steering.

Android gate: after opening, launch a disposable non-frozen debug fixture, get POINTS left/right from SnakesProbeInput, inject actual adb input and require ROUTE window→down-playfield with corresponding SnakesProbe turns/heading. Check four- and six-sided grids, both faces and soft cancellation. Debug probe_multitouch 1–6 exercises Activity dispatch with two distinct pointers, momentary outer steering, and no duplicate UP. Debug events do not replace ADB/window manager or device taps. No CI or release.
