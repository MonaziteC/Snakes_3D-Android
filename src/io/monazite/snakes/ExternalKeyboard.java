package io.monazite.snakes;

import android.hardware.input.InputManager;
import android.os.Build;
import android.os.Handler;
import android.view.InputDevice;
import android.view.KeyEvent;
import java.util.HashMap;
import java.util.Iterator;

/** Tracks real external keyboards separately from Android virtual input and touch pointers. */
final class ExternalKeyboard implements InputManager.InputDeviceListener {
    private final InputManager manager;
    private final Main activity;
    private final HashMap<Long,Integer> held = new HashMap<>();
    private int nextOwner = -2;
    private boolean listening;

    ExternalKeyboard(InputManager manager, Main activity) {
        this.manager = manager;
        this.activity = activity;
    }

    private boolean attached(int id) {
        if (Build.VERSION.SDK_INT < 29 || manager == null) return false;
        InputDevice d = manager.getInputDevice(id);
        return d != null && d.isEnabled() && !d.isVirtual() && d.isExternal()
                && d.supportsSource(InputDevice.SOURCE_KEYBOARD)
                && d.getKeyboardType() == InputDevice.KEYBOARD_TYPE_ALPHABETIC;
    }

    boolean available() {
        if (!listening) return false;
        for (int id : manager.getInputDeviceIds()) {
            if (attached(id)) return true;
        }
        return false;
    }

    boolean accepts(KeyEvent event) {
        return listening && (event.getFlags() & KeyEvent.FLAG_SOFT_KEYBOARD) == 0 && event.isFromSource(InputDevice.SOURCE_KEYBOARD)
                && attached(event.getDeviceId());
    }

    void start(Handler handler) {
        if (manager != null && !listening && Build.VERSION.SDK_INT >= 29) {
            manager.registerInputDeviceListener(this, handler);
            listening = true;
            activity.keyboardDevicesChanged();
        }
    }

    void stop() {
        if (listening) manager.unregisterInputDeviceListener(this);
        listening = false;
        releaseDevice(null);
    }

    private static long token(KeyEvent ev) {
        return ((long) ev.getDeviceId() << 32) | (ev.getKeyCode() & 0xffffffffL);
    }

    int pressOwner(KeyEvent event) {
        long token = token(event);
        Integer owner = held.get(token);
        if (owner != null) return owner;
        int allocated = nextOwner--;
        held.put(token, allocated);
        return allocated;
    }

    boolean release(KeyEvent event) {
        Integer owner = held.remove(token(event));
        if (owner == null) return false;
        activity.releaseInput(owner);
        return true;
    }

    void reset() {
        held.clear();
        nextOwner = -2;
    }

    private void releaseDevice(Integer id) {
        for (Iterator<java.util.Map.Entry<Long,Integer>> it = held.entrySet().iterator(); it.hasNext();) {
            java.util.Map.Entry<Long,Integer> entry = it.next();
            if (id == null || (int)(entry.getKey() >> 32) == id) {
                activity.releaseInput(entry.getValue());
                it.remove();
            }
        }
    }

    @Override public void onInputDeviceAdded(int id) { activity.keyboardDevicesChanged(); }
    @Override public void onInputDeviceChanged(int id) {
        if (!attached(id)) releaseDevice(id);
        activity.keyboardDevicesChanged();
    }
    @Override public void onInputDeviceRemoved(int id) {
        releaseDevice(id);
        activity.keyboardDevicesChanged();
    }

    static int directionKey(int key) {
        switch (key) {
            case KeyEvent.KEYCODE_W: return KeyEvent.KEYCODE_DPAD_UP;
            case KeyEvent.KEYCODE_S: return KeyEvent.KEYCODE_DPAD_DOWN;
            case KeyEvent.KEYCODE_A: return KeyEvent.KEYCODE_DPAD_LEFT;
            case KeyEvent.KEYCODE_D: return KeyEvent.KEYCODE_DPAD_RIGHT;
            default: return key;
        }
    }

    static boolean confirmKey(int key) {
        return key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                || key == KeyEvent.KEYCODE_NUMPAD_ENTER || key == KeyEvent.KEYCODE_SPACE;
    }

    static TouchControls.Action playAction(int key, boolean shift) {
        switch (directionKey(key)) {
            case KeyEvent.KEYCODE_DPAD_UP: return TouchControls.Action.BOOST;
            case KeyEvent.KEYCODE_DPAD_DOWN: return TouchControls.Action.SLOW;
            case KeyEvent.KEYCODE_DPAD_LEFT: return shift ? TouchControls.Action.HARD_LEFT : TouchControls.Action.LEFT;
            case KeyEvent.KEYCODE_DPAD_RIGHT: return shift ? TouchControls.Action.HARD_RIGHT : TouchControls.Action.RIGHT;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_SPACE: return TouchControls.Action.ACTIVATE;
            case KeyEvent.KEYCODE_C: return TouchControls.Action.CAMERA;
            case KeyEvent.KEYCODE_Q: return TouchControls.Action.LOOK_LEFT;
            case KeyEvent.KEYCODE_E: return TouchControls.Action.LOOK_RIGHT;
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER: return TouchControls.Action.START;
            case KeyEvent.KEYCODE_ESCAPE:
            case KeyEvent.KEYCODE_P: return TouchControls.Action.PAUSE;
            default: return null;
        }
    }
}
