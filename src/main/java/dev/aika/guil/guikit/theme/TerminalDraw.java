package dev.aika.guil.guikit.theme;

import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiRect;

/** Shared pixel edges for terminal controls and blueprint nodes. */
final class TerminalDraw {
    static final int INK = 0xFF413F54, FACE = 0xFFD9D9E6, WELL = 0xFFADB0C4, DARK = 0xFF303247;
    static final int BLUE = 0xFF3F6599, LIGHT = 0xFFA7DAFF, WHITE = 0xFFF2F2F2;
    private static final int SHADE = 0xFF757D99;

    private TerminalDraw() {}

    static UiRect inset(UiRect r, int n) {
        return new UiRect(r.left() + n, r.top() + n, r.right() - n, r.bottom() - n);
    }

    static void fill(PaintCanvas c, UiRect r, int color) {
        if (!r.isEmpty()) c.fillRect(r.left(), r.top(), r.right(), r.bottom(), color);
    }

    static void outline(PaintCanvas c, UiRect r, int color) {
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

    static void bevel(PaintCanvas c, UiRect r, int face, boolean inset) {
        outline(c, r, INK);
        UiRect inner = inset(r, 1);
        if (inner.width() < 3 || inner.height() < 3) {
            fill(c, inner, face);
            return;
        }
        rim(c, inner, inset ? SHADE : WHITE, inset ? WHITE : SHADE);
        fill(c, inset(inner, 1), face);
    }

    // Keep the faces disjoint so fading a control does not compound its opacity.
    static void rim(PaintCanvas c, UiRect r, int leading, int trailing) {
        int x = r.left(), y = r.top(), right = r.right(), bottom = r.bottom();
        c.fillRect(x, y, right - 1, y + 1, leading);
        c.fillRect(x, y + 1, x + 1, bottom - 1, leading);
        c.fillRect(right - 1, y, right, bottom - 1, trailing);
        c.fillRect(x, bottom - 1, right, bottom, trailing);
    }

    static void panel(PaintCanvas c, UiRect r) {
        bevel(c, r, FACE, false);
        if (r.width() > 4 && r.height() > 5) {
            c.fillRect(r.left() + 2, r.bottom() - 3, r.right() - 2, r.bottom() - 2, WELL);
        }
    }
}
