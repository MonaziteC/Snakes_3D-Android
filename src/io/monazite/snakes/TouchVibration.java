package io.monazite.snakes;

/** Persisted preference plus hardware-independent selection policy. */
enum TouchVibration {
    OFF(0, 0), LIGHT(1, 64), NORMAL(2, 0), STRONG(3, 255);

    static final String KEY = "touchVibration";
    final int stored;
    final int amplitude;

    TouchVibration(int stored, int amplitude) {
        this.stored = stored;
        this.amplitude = amplitude;
    }

    static TouchVibration fromStored(int val) {
        switch (val) {
            case 0: return OFF;
            case 1: return LIGHT;
            case 3: return STRONG;
            default: return NORMAL;
        }
    }

    TouchVibration next() { return fromStored((stored + 1) & 3); }
}
