package dev.aika.guil.guikit.internal;

import dev.aika.guil.ui.UiRect;

/** Shelf packing in logical pixels. Submitted slots cannot move until the GUI pass consumes them. */
final class SurfaceLayout {
    final int width, height;
    private int x, y, rowHeight;

    SurfaceLayout(int width, int height) {
        this.width = width;
        this.height = height;
    }

    UiRect reserve(int w, int h) {
        if (w > width || h > height) return null;
        boolean wrap = x + w > width;
        int top = wrap ? y + rowHeight : y;
        if (top + h > height) return null;
        int left = wrap ? 0 : x;
        x = left + w;
        y = top;
        rowHeight = wrap ? h : Math.max(rowHeight, h);
        return new UiRect(left, top, x, y + h);
    }

    void reset() { x = y = rowHeight = 0; }
}
