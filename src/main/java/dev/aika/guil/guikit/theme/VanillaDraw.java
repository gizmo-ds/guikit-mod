package dev.aika.guil.guikit.theme;

import dev.aika.guil.ui.IndicatorButton;
import dev.aika.guil.ui.IndicatorLayout;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.UiRect;

/** Shared pixel geometry and palette for classic vanilla container controls and blueprint cards. */
final class VanillaDraw {
    static final int BORDER = 0xFF000000, WHITE = 0xFFFFFFFF, PANEL = 0xFFC6C6C6;
    static final int FACE = 0xFFD6D6D6, HOVER = 0xFFE3E8F4, PRESS = 0xFFA4A4A4, DISABLED = 0xFFB4B4B4;
    static final int WELL = 0xFF8B8B8B, SHADE = 0xFF555555, SLOT_DARK = 0xFF373737;
    static final int TEXT = 0xFF404040, MUTED = 0xFF727272;
    static final int INPUT = 0xFF1E1E1E, INPUT_DISABLED = 0xFF3A3A3A, INPUT_TEXT = 0xFFFFFFFF;
    static final int FOCUS = 0xFF3B66A8, HOVER_SHADE = 0xFF7B90B3;
    static final int XP_LIGHT = 0xFF9DF553, XP_MID = 0xFF5EA832, XP_DARK = 0xFF3A7818;

    private VanillaDraw() {}

    static UiRect inset(UiRect r, int n) {
        return new UiRect(r.left() + n, r.top() + n, r.right() - n, r.bottom() - n);
    }

    static void fill(PaintCanvas c, UiRect r, int color) {
        if (!r.isEmpty()) c.fillRect(r.left(), r.top(), r.right(), r.bottom(), color);
    }

    static void outline(PaintCanvas c, UiRect r, int color) {
        if (r.isEmpty()) return;
        if (r.width() < 3 || r.height() < 3) {
            fill(c, r, color);
            return;
        }
        int x = r.left(), y = r.top(), right = r.right(), bottom = r.bottom();
        c.fillRect(x, y, right, y + 1, color);
        c.fillRect(x, bottom - 1, right, bottom, color);
        c.fillRect(x, y + 1, x + 1, bottom - 1, color);
        c.fillRect(right - 1, y + 1, right, bottom - 1, color);
    }

    static final int DROPDOWN_ARROW_WIDTH = 19;

    static void dropdownFocus(PaintContext ctx, int color) {
        if (!ctx.focusVisible()) return;
        var ring = inset(ctx.bounds(), 3);
        var slot = ((IndicatorButton) ctx.node()).indicatorBounds();
        if (!slot.isEmpty() && ctx.theme().metrics().dropdownArrowLayout() == IndicatorLayout.END) {
            ring = new UiRect(ring.left(), ring.top(), slot.left() - 2, ring.bottom());
        }
        dottedOutline(ctx.canvas(), ring, color);
    }

    /** Paint the separator and center the triangle in the rest of the clipped slot. */
    static void dropdownArrow(PaintContext ctx, int dark, int light) {
        var b = ctx.bounds();
        if (b.width() < 9 || b.height() < 4) return;
        var c = ctx.canvas();
        c.fillRect(b.left(), b.top(), b.left() + 1, b.bottom(), dark);
        c.fillRect(b.left() + 1, b.top(), b.left() + 2, b.bottom(), light);
        int x = b.left() + 2 + (b.width() - 2) / 2, y = b.top() + b.height() / 2 - 2;
        for (int i = 0; i < 4; i++) {
            c.fillRect(x - 3 + i, y + i, x + 4 - i, y + i + 1, ctx.textColor());
        }
    }

    /** Paint a flat list row with zebra striping, hover/selection tint, accent bar and focus ring. */
    static void listRow(PaintContext ctx, int index, boolean selected,
                        int selectedBg, int hoverBg, int zebraBg, int accent) {
        var b = ctx.bounds();
        if (b.isEmpty()) return;
        var c = ctx.canvas();
        boolean focused = ctx.focusVisible();
        int tint = selected ? selectedBg
            : ctx.hovered() || focused ? hoverBg
            : (index & 1) == 1 ? zebraBg : 0;
        if (focused) outline(c, b, ctx.theme().focusOutlineColor());
        var inner = focused ? inset(b, 1) : b;
        if (inner.isEmpty()) return;
        int barWidth = selected ? Math.min(focused ? 2 : 3, inner.width()) : 0;
        if (barWidth > 0) {
            c.fillRect(inner.left(), inner.top(), inner.left() + barWidth, inner.bottom(), accent);
        }
        if (tint != 0 && inner.left() + barWidth < inner.right()) {
            c.fillRect(inner.left() + barWidth, inner.top(), inner.right(), inner.bottom(), tint);
        }
    }

    /** Alternating 1px dotted inner focus ring with checkerboard parity so corners stay crisp. */
    static void dottedOutline(PaintCanvas c, UiRect r, int color) {
        if (r.width() < 3 || r.height() < 3) return;
        int x = r.left(), y = r.top(), right = r.right(), bottom = r.bottom();
        for (int px = x; px < right; px++) {
            if (((px + y) & 1) == 0) c.fillRect(px, y, px + 1, y + 1, color);
            if (((px + bottom - 1) & 1) == 0) c.fillRect(px, bottom - 1, px + 1, bottom, color);
        }
        for (int py = y + 1; py < bottom - 1; py++) {
            if (((x + py) & 1) == 0) c.fillRect(x, py, x + 1, py + 1, color);
            if (((right - 1 + py) & 1) == 0) c.fillRect(right - 1, py, right, py + 1, color);
        }
    }

    // Disjoint 1px inner bevel with neutral top-right and bottom-left corner transitions.
    static void rim(PaintCanvas c, UiRect r, int leading, int trailing, int corner) {
        if (r.width() < 2 || r.height() < 2) {
            fill(c, r, leading);
            return;
        }
        int x = r.left(), y = r.top(), right = r.right(), bottom = r.bottom();
        c.fillRect(x, y, right - 1, y + 1, leading);
        c.fillRect(right - 1, y, right, y + 1, corner);
        if (r.height() > 2) {
            c.fillRect(x, y + 1, x + 1, bottom - 1, leading);
            c.fillRect(right - 1, y + 1, right, bottom - 1, trailing);
        }
        c.fillRect(x, bottom - 1, x + 1, bottom, corner);
        c.fillRect(x + 1, bottom - 1, right, bottom, trailing);
    }

    static void well(PaintCanvas c, UiRect r, int fillColor) {
        if (r.width() < 3 || r.height() < 3) {
            fill(c, r, fillColor);
            return;
        }
        rim(c, r, SLOT_DARK, WHITE, WELL);
        fill(c, inset(r, 1), fillColor);
    }

    static void bevel(PaintCanvas c, UiRect r, int face, boolean pressed, int border) {
        bevel(c, r, face, pressed, border, pressed ? SHADE : WHITE, pressed ? WHITE : SHADE);
    }

    static void bevel(PaintCanvas c, UiRect r, int face, boolean pressed, int border, int leading, int trailing) {
        outline(c, r, border);
        UiRect inner = inset(r, 1);
        if (inner.width() < 3 || inner.height() < 3) {
            fill(c, inner, face);
            return;
        }
        int corner = pressed ? PANEL : face;
        rim(c, inner, leading, trailing, corner);
        fill(c, inset(inner, 1), face);
    }

    /** Classic vanilla inventory/container panel with stepped pixel corners and 2px bevels. */
    static void panel(PaintCanvas c, UiRect r) {
        if (r.isEmpty()) return;
        if (r.width() < 7 || r.height() < 7) {
            bevel(c, r, PANEL, false, BORDER);
            return;
        }
        int x = r.left(), y = r.top(), right = r.right(), bottom = r.bottom();
        // Top row (outer border)
        c.fillRect(x + 2, y, right - 2, y + 1, BORDER);
        // Second row
        c.fillRect(x + 1, y + 1, x + 2, y + 2, BORDER);
        c.fillRect(x + 2, y + 1, right - 3, y + 2, WHITE);
        c.fillRect(right - 3, y + 1, right - 2, y + 2, PANEL);
        c.fillRect(right - 2, y + 1, right - 1, y + 2, BORDER);
        // Third row
        c.fillRect(x, y + 2, x + 1, y + 3, BORDER);
        c.fillRect(x + 1, y + 2, right - 3, y + 3, WHITE);
        c.fillRect(right - 3, y + 2, right - 2, y + 3, PANEL);
        c.fillRect(right - 2, y + 2, right - 1, y + 3, SHADE);
        c.fillRect(right - 1, y + 2, right, y + 3, BORDER);
        // Middle span
        c.fillRect(x, y + 3, x + 1, bottom - 3, BORDER);
        c.fillRect(x + 1, y + 3, x + 3, bottom - 3, WHITE);
        c.fillRect(x + 3, y + 3, right - 3, bottom - 3, PANEL);
        c.fillRect(right - 3, y + 3, right - 1, bottom - 3, SHADE);
        c.fillRect(right - 1, y + 3, right, bottom - 3, BORDER);
        // Third row from bottom
        c.fillRect(x, bottom - 3, x + 1, bottom - 2, BORDER);
        c.fillRect(x + 1, bottom - 3, x + 2, bottom - 2, WHITE);
        c.fillRect(x + 2, bottom - 3, x + 3, bottom - 2, PANEL);
        c.fillRect(x + 3, bottom - 3, right - 1, bottom - 2, SHADE);
        c.fillRect(right - 1, bottom - 3, right, bottom - 2, BORDER);
        // Second row from bottom
        c.fillRect(x + 1, bottom - 2, x + 2, bottom - 1, BORDER);
        c.fillRect(x + 2, bottom - 2, x + 3, bottom - 1, PANEL);
        c.fillRect(x + 3, bottom - 2, right - 2, bottom - 1, SHADE);
        c.fillRect(right - 2, bottom - 2, right - 1, bottom - 1, BORDER);
        // Bottom row (outer border)
        c.fillRect(x + 2, bottom - 1, right - 2, bottom, BORDER);
    }
}
