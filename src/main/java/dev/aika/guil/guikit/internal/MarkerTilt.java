package dev.aika.guil.guikit.internal;

import dev.aika.guil.ui.UiRect;

/** A viewport-space affine transform about a projected marker's bottom center. */
public record MarkerTilt(double width, double slope, double height, double dx, double dy) {
    public static MarkerTilt at(double x, double y, UiRect viewport, boolean vertical) {
        double u = normalized(x - viewport.left(), viewport.width());
        double v = vertical ? normalized(y - viewport.top(), viewport.height()) : 0;
        // Bound the foreshortening and shear so small labels stay legible at the edges.
        double width = 1 - 0.20 * u * u;
        double slope = -0.16 * u;
        double height = 1 - 0.15 * v * v;
        return new MarkerTilt(width, slope, height, x * (1 - width), y * (1 - height) - slope * x);
    }

    private static double normalized(double coordinate, int size) {
        return size <= 0 ? 0 : Math.max(-1, Math.min(1, 2 * coordinate / size - 1));
    }

    /** Vanilla scissors are axis-aligned. Round outwards to include all four tilted corners. */
    public UiRect clip(int left, int top, int right, int bottom) {
        double a = slope * left + dy;
        double b = slope * right + dy;
        return new UiRect((int) Math.floor(width * left + dx), (int) Math.floor(height * top + Math.min(a, b)),
            (int) Math.ceil(width * right + dx), (int) Math.ceil(height * bottom + Math.max(a, b)));
    }
}
