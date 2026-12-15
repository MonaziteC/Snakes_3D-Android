package io.monazite.snakes;

/* loaded from: classes.dex */
final class StatusScrimCoverage {
    final float bottom;
    final float height;
    final float left;
    final float right;
    final float top;
    final float width;

    StatusScrimCoverage(GameViewport gameViewport) {
        this.width = gameViewport.pixelWidth;
        this.height = gameViewport.pixelHeight;
        this.left = gameViewport.left;
        this.right = Math.round(gameViewport.left + (gameViewport.width * gameViewport.unit));
        this.bottom = Math.round(gameViewport.top + (gameViewport.height * gameViewport.unit));
        this.top = this.bottom - (gameViewport.unit * 108.0f);
    }

    boolean hasExtension() {
        return this.left > 0.0f || this.right < this.width || this.bottom < this.height;
    }
}
