package io.monazite.snakes;

import java.util.Iterator;
import java.util.LinkedHashMap;

/* loaded from: classes.dex */
final class TouchControls {
    static final long SIDE_HOLD_MS = 160;
    static final float SPEED_CORNER_WIDTH = 0.14f;
    private final LinkedHashMap<Integer, Action> held = new LinkedHashMap<>();

    enum Action {
        LEFT,
        RIGHT,
        HARD_LEFT,
        HARD_RIGHT,
        HARD,
        BOOST,
        SLOW,
        LOOK_LEFT,
        LOOK_RIGHT,
        ACTIVATE,
        CAMERA,
        START,
        PAUSE,
        Z_LEFT,
        Z_RIGHT
    }

    TouchControls() {
    }

    static int keyOwner(int i) {
        return (-1) - i;
    }

    boolean press(int i, Action action) {
        if (this.held.containsKey(Integer.valueOf(i))) {
            return false;
        }
        this.held.put(Integer.valueOf(i), action);
        return true;
    }

    boolean release(int i) {
        return this.held.remove(Integer.valueOf(i)) != null;
    }

    void clear() {
        this.held.clear();
    }

    void releaseTouch() {
        Iterator<Integer> it = this.held.keySet().iterator();
        while (it.hasNext()) {
            if (it.next().intValue() >= 0) {
                it.remove();
            }
        }
    }

    boolean hard() {
        return this.held.containsValue(Action.HARD);
    }

    int turnStep(int i) {
        return (i == 6 && hard()) ? 2 : 1;
    }

    Action snapshotTurn(Action action, int i, boolean z) {
        if (i == 6 && (z || hard())) {
            return action == Action.LEFT ? Action.HARD_LEFT : action == Action.RIGHT ? Action.HARD_RIGHT : action;
        }
        return action;
    }

    static int nextCameraSelection(int i) {
        switch (i) {
            case 0:
                return 2;
            case 6:
                return 3;
            case 7:
                return 4;
            default:
                return 1;
        }
    }

    static boolean heldAction(Action action) {
        return action == Action.BOOST || action == Action.SLOW || action == Action.LOOK_LEFT || action == Action.LOOK_RIGHT || action == Action.HARD;
    }

    Action speed() {
        return priority(Action.BOOST, Action.SLOW);
    }

    Action look() {
        return priority(Action.LOOK_RIGHT, Action.LOOK_LEFT);
    }

    private Action priority(Action action, Action action2) {
        if (this.held.containsValue(action)) {
            return action;
        }
        if (this.held.containsValue(action2)) {
            return action2;
        }
        return null;
    }

    static int worldHeading(int i, int i2, int i3, int i4) {
        if (i3 != 1) {
            i2 = -i2;
        }
        return Math.floorMod(i + i2, i4);
    }

    static final class Field {
        final float h;
        final float w;
        final float x;
        final float y;

        Field(float f, float f2, float f3, float f4) {
            this.x = f;
            this.y = f2;
            this.w = f3;
            this.h = f4;
        }
    }

    static Field field(float f, float f2, float f3) {
        if (f <= 0.0f || f2 <= 0.0f || f3 <= 0.0f) {
            return null;
        }
        return new Field(0.0f, 0.0f, f, Math.min(f2, f3));
    }

    static Action gesture(float f, float f2, float f3, float f4, float f5, int i, boolean z) {
        Field field = field(f3, f4, f5);
        if (field == null) {
            return null;
        }
        float f6 = (f - field.x) / field.w;
        float f7 = (f2 - field.y) / field.h;
        if (f6 < 0.0f || f6 >= 1.0f || f7 < 0.0f || f7 >= 1.0f) {
            return null;
        }
        if (f7 < 0.24f) {
            return f6 < 0.34f ? Action.LOOK_LEFT : f6 >= 0.66f ? Action.LOOK_RIGHT : Action.CAMERA;
        }
        if (f7 >= 0.8f) {
            return f6 < SPEED_CORNER_WIDTH ? Action.SLOW : f6 >= 0.86f ? Action.BOOST : f6 < 0.34f ? Action.LEFT : f6 >= 0.66f ? Action.RIGHT : Action.ACTIVATE;
        }
        if (f6 < 0.42f) {
            return Action.LEFT;
        }
        if (f6 >= 0.58f) {
            return Action.RIGHT;
        }
        if (z && i != 6) {
            return Action.START;
        }
        if (i == 6) {
            return Action.HARD;
        }
        return null;
    }

    static boolean delayedSideHold(Action action) {
        return action == Action.SLOW || action == Action.BOOST || action == Action.LOOK_LEFT || action == Action.LOOK_RIGHT;
    }

    static Action sideTap(Action action) {
        switch (action.ordinal()) {
            case 7:
                return Action.LEFT;
            case 8:
                return Action.RIGHT;
            default:
                return null;
        }
    }

    static boolean shortSideRelease(long j, boolean z, boolean z2, boolean z3) {
        return j >= 0 && j < SIDE_HOLD_MS && !z && !z2 && z3;
    }

    static int moveFocus(float[] fArr, float[] fArr2, int i, int i2, int i3) {
        if (fArr.length == 0) {
            return -1;
        }
        if (i < 0 || i >= fArr.length) {
            return 0;
        }
        float f = Float.POSITIVE_INFINITY;
        int i4 = i;
        for (int i5 = 0; i5 < fArr.length; i5++) {
            float f2 = fArr[i5] - fArr[i];
            float f3 = fArr2[i5] - fArr2[i];
            float f4 = i2;
            float f5 = i3;
            float f6 = (f2 * f4) + (f3 * f5);
            if (f6 > 0.0f) {
                float fAbs = f6 + (Math.abs((f2 * f5) - (f3 * f4)) * 3.0f);
                if (fAbs < f) {
                    i4 = i5;
                    f = fAbs;
                }
            }
        }
        return i4;
    }
}
