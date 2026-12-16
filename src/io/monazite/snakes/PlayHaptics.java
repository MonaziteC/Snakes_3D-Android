package io.monazite.snakes;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.View;

/** Keep platform feedback for Normal and devices without amplitude control. */
final class PlayHaptics {
    private final Vibrator vibrator;
    private final boolean amplitudeControl;
    private static final VibrationEffect LIGHT =
            VibrationEffect.createOneShot(12, TouchVibration.LIGHT.amplitude);
    private static final VibrationEffect STRONG =
            VibrationEffect.createOneShot(12, TouchVibration.STRONG.amplitude);
    private static final AudioAttributes TOUCH_AUDIO = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();

    PlayHaptics(Context context) {
        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager manager = context.getSystemService(VibratorManager.class);
            vibrator = manager == null ? null : manager.getDefaultVibrator();
        } else {
            vibrator = context.getSystemService(Vibrator.class);
        }
        amplitudeControl = vibrator != null && vibrator.hasVibrator() && vibrator.hasAmplitudeControl();
    }

    void tick(View view, TouchVibration strength) {
        if (strength == TouchVibration.OFF || !view.isHapticFeedbackEnabled()) return;
        if (strength == TouchVibration.NORMAL || !amplitudeControl) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            return;
        }
        // A raw motor request doesn't use View's system touch-feedback gate.
        if (Settings.System.getInt(view.getContext().getContentResolver(),
                Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) return;
        VibrationEffect effect = strength == TouchVibration.LIGHT ? LIGHT : STRONG;
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                vibrator.vibrate(effect, Api33.TOUCH);
            } else {
                vibrator.vibrate(effect, TOUCH_AUDIO);
            }
        } catch (SecurityException ignored) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
    }

    private static final class Api33 {
        static final VibrationAttributes TOUCH = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH);
    }
}
