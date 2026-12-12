package dev.aika.guil.guikit.internal;

import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.ui.UiRect;

/** Cropped output in GUI units. Keep a transparent gutter for filtering and text shadows. */
record SurfaceArea(int left, int top, int width, int height, int scale, int samples) {
    static final int LIMIT = 2048;

    static SurfaceArea of(UiRect bounds, MarkerTilt tilt, int scale, RenderQuality quality) {
        if (quality == RenderQuality.NONE || scale < 1 || bounds.isEmpty()) return null;
        if (tilt != null && quality != RenderQuality.LINEAR) {
            bounds = tilt.clip(bounds.left(), bounds.top(), bounds.right(), bounds.bottom());
        }
        int limit = LIMIT / scale / quality.samples();
        if (bounds.width() > limit - 4 || bounds.height() > limit - 4) return null;
        return new SurfaceArea(bounds.left() - 2, bounds.top() - 2, bounds.width() + 4, bounds.height() + 4,
            scale, quality.samples());
    }
}
