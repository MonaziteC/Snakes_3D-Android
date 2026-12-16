package io.monazite.snakes;

/** Stable preference values; absent or invalid values always use classic taps. */
enum TouchMode {
    SWIPE(1), TAP(0), BUTTONS(2);

    static final String KEY = "touchControlMode";
    final int stored;
    TouchMode(int stored) { this.stored = stored; }

    static TouchMode fromStored(int value) {
        return value == SWIPE.stored ? SWIPE : value == BUTTONS.stored ? BUTTONS : TAP;
    }
}
