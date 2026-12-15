package io.monazite.snakes;

import io.monazite.snakes.OriginalCamera;
import io.monazite.snakes.OriginalCameraTarget;

/* loaded from: classes.dex */
public final class OriginalIntroCamera {
    public int[] final48;
    public final OriginalCamera.State camera = new OriginalCamera.State();
    public final OriginalIntro intro = new OriginalIntro();
    public final int[] matrixC8 = OriginalCameraTarget.initialize(this.camera);
    public int framebufferMode = 1;

    public void begin(int i, int i2, int i3, OriginalCameraTarget.Body body, OriginalCameraTarget.Terrain terrain) {
        OriginalCameraTarget.reset(this.camera, true, i);
        this.final48 = OriginalCameraTarget.completeView(this.camera, true, i, true, i2, i3, body, terrain, this.matrixC8);
        this.camera.view.f1b4 = this.intro.offset();
    }

    public void advance(int i, boolean z, int i2, int i3, OriginalCameraTarget.Body body, OriginalCameraTarget.Terrain terrain) {
        if (!this.intro.active()) {
            throw new IllegalStateException("intro completed");
        }
        this.intro.advanceOneUpdate();
        this.camera.view.f1b4 = this.intro.lastCameraOffset();
        this.final48 = OriginalCameraTarget.completeView(this.camera, true, i, z, i2, i3, body, terrain, this.matrixC8);
        this.camera.view.f1b4 = this.intro.offset();
        if (this.intro.framebufferModeWrite() != -1) {
            this.framebufferMode = this.intro.framebufferModeWrite();
        }
    }
}
