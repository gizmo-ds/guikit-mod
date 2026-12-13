package dev.aika.guil.guikit.theme;

import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiRect;

/** Shared pixel edges and light/dark palettes for terminal controls and blueprint nodes. */
final class TerminalDraw {
    static final int INK = 0xFF413F54, FACE = 0xFFD9D9E6, WELL = 0xFFADB0C4, DARK = 0xFF303247;
    static final int BLUE = 0xFF3F6599, LIGHT = 0xFFA7DAFF, WHITE = 0xFFF2F2F2;
    private static final int SHADE = 0xFF757D99;

    record Palette(
        int border, int text, int muted, int face, int well, int paper, int track,
        int highlight, int shade, int accent, int focus,
        int button, int buttonHover, int buttonPressed, int buttonDisabled,
        int tabAccent, int tabIdle, int optionSelected, int optionHighlighted, int optionHighlightedText,
        int checkMark, int scrollThumb, int scrollThumbHover, int scrollGrip, int progressTick, int error
    ) {}

    static final Palette LIGHT_PALETTE = new Palette(
        INK, INK, 0xFF68687F, FACE, WELL, 0xFFEDF0FA, DARK,
        WHITE, SHADE, LIGHT, BLUE,
        0xFFB6C1D6, LIGHT, 0xFF93C2E8, 0xFFCACBD6,
        0xFF619ED5, 0xFFB4B6CC, 0xFFC3DCF4, LIGHT, DARK,
        DARK, 0xFFADCCED, LIGHT, BLUE, 0x80657899, 0xFFB02618
    );

    static final Palette DARK_PALETTE = new Palette(
        0xFF151722, 0xFFE4E8F5, 0xFF888EA8, 0xFF2D3044, 0xFF222536, 0xFF232637, 0xFF1B1D2B,
        0xFF4F5572, 0xFF1D2030, 0xFF5BA8E8, 0xFF7BC4FF,
        0xFF3C425C, 0xFF4C6387, 0xFF334A6B, 0xFF2A2D3E,
        0xFF5CA4E6, 0xFF25283A, 0xFF2E3D59, 0xFF3A5880, 0xFFFFFFFF,
        0xFF151722, 0xFF4E6588, 0xFF6B92C4, 0xFF1B1D2B, 0x608BA4C8, 0xFFE05248
    );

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
        bevel(c, r, face, inset, LIGHT_PALETTE);
    }

    static void bevel(PaintCanvas c, UiRect r, int face, boolean inset, Palette p) {
        outline(c, r, p.border());
        UiRect inner = inset(r, 1);
        if (inner.width() < 3 || inner.height() < 3) {
            fill(c, inner, face);
            return;
        }
        rim(c, inner, inset ? p.shade() : p.highlight(), inset ? p.highlight() : p.shade());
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
        panel(c, r, LIGHT_PALETTE);
    }

    static void panel(PaintCanvas c, UiRect r, Palette p) {
        bevel(c, r, p.face(), false, p);
        if (r.width() > 4 && r.height() > 5) {
            c.fillRect(r.left() + 2, r.bottom() - 3, r.right() - 2, r.bottom() - 2, p.well());
        }
    }
}
