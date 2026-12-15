package io.monazite.snakes;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Exported shell: delegates to the private game, never copies the caller's Intent. */
public final class GameLauncher extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        startActivity(new Intent(this, Main.class)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        finish();
    }
}
