package dev.aika.guil.guikit.theme;

import dev.aika.guil.ui.Checkbox;
import dev.aika.guil.ui.IndicatorLayout;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.Slider;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiTheme;

import static dev.aika.guil.guikit.theme.TerminalDraw.*;

/** A compact, light terminal theme drawn entirely in logical pixels. */
public final class TerminalTheme {
    /** Default outline for invalid number fields. */
    public static final int ERROR_COLOR = 0xFFB02618;
    private static final int MUTED = 0xFF68687F, BUTTON = 0xFFB6C1D6, PAPER = 0xFFEDF0FA;

    public static final UiTheme INSTANCE = UiTheme.builder()
        .textColor(INK).textShadow(false).disabledTextColor(MUTED).placeholderColor(MUTED)
        .focusOutlineColor(BLUE).controlFocusedBorder(BLUE).controlBorder(INK)
        .invalidBorderColor(ERROR_COLOR)
        .dropdownHighlightedTextColor(DARK)
        .controlBackground(DARK).accentColor(LIGHT)
        .buttonBackground(BUTTON).buttonHoverBackground(LIGHT)
        .buttonPressedBackground(0xFF93C2E8).buttonDisabledBackground(0xFFCACBD6)
        .scrollbarTrack(DARK).scrollbarThumb(0xFFADCCED)
        .metrics(m -> m.dropdownArrowWidth(VanillaDraw.DROPDOWN_ARROW_WIDTH).dropdownArrowLayout(IndicatorLayout.END)
            .dropdownMenuInset(1)
            .tabGap(0).tabContentGap(0).tabPadding(5, 10).tabIconSize(11).tabIconGap(4).tabArrowWidth(17))
        .panelPainter(ctx -> panel(ctx.canvas(), ctx.bounds()))
        .buttonPainter(TerminalTheme::button)
        .checkboxPainter(TerminalTheme::checkbox)
        .sliderPainter(TerminalTheme::slider)
        .textFieldSurfacePainter(TerminalTheme::editor)
        .textAreaPainter(TerminalTheme::editor)
        .dropdownButtonPainter(TerminalTheme::dropdownButton)
        .dropdownArrowPainter(ctx -> VanillaDraw.dropdownArrow(ctx, MUTED, WHITE))
        .dropdownMenuPainter(ctx -> panel(ctx.canvas(), ctx.bounds()))
        .dropdownOptionPainter(TerminalTheme::option)
        .tabPainter(TerminalTheme::tab)
        .tabArrowPainter(TerminalTheme::tabArrow)
        .scrollbarPainter(TerminalTheme::scrollbar)
        .build();

    private TerminalTheme() {}

    /** Draw a recessed frame over a meter, including any adjacent percentage label. */
    public static void paintProgressFrame(PaintCanvas canvas, UiRect bounds) {
        if (bounds.width() < 5 || bounds.height() < 5) return;
        rim(canvas, bounds, WELL, WHITE);
        outline(canvas, inset(bounds, 1), INK);
    }

    /** Paint an 18×18 recess with a one-pixel rim around a vanilla 16×16 slot. */
    public static void paintSlot(PaintCanvas canvas, int left, int top) {
        rim(canvas, new UiRect(left, top, left + 18, top + 18), INK, WHITE);
        canvas.fillRect(left + 1, top + 1, left + 17, top + 17, WELL);
    }

    private static int face(PaintContext ctx) {
        UiTheme t = ctx.theme();
        if (ctx.disabled()) return t.buttonDisabledBackground();
        if (ctx.pressed()) return t.buttonPressedBackground();
        return ctx.hovered() ? t.buttonHoverBackground() : t.buttonBackground();
    }

    private static void focus(PaintContext ctx, UiRect r) {
        if (ctx.focusVisible()) {
            VanillaDraw.dottedOutline(ctx.canvas(), r, ctx.theme().focusOutlineColor());
        }
    }

    private static void button(PaintContext ctx) {
        bevel(ctx.canvas(), ctx.bounds(), face(ctx), ctx.pressed());
        focus(ctx, inset(ctx.bounds(), 3));
    }

    private static void dropdownButton(PaintContext ctx) {
        bevel(ctx.canvas(), ctx.bounds(), face(ctx), ctx.pressed());
        VanillaDraw.dropdownFocus(ctx, ctx.theme().focusOutlineColor());
    }

    private static void editor(PaintContext ctx) {
        bevel(ctx.canvas(), ctx.bounds(), ctx.disabled() ? FACE : PAPER, true);
        focus(ctx, inset(ctx.bounds(), 2));
    }

    private static void checkbox(PaintContext ctx) {
        var checkbox = (Checkbox) ctx.node();
        var box = checkbox.indicatorBounds().intersect(ctx.bounds());
        var canvas = ctx.canvas();
        bevel(canvas, box, checkbox.checked() && !ctx.disabled() ? LIGHT : face(ctx), true);
        if (checkbox.checked() && box.width() >= 10 && box.height() >= 10) {
            int x = box.left() + box.width() / 2, y = box.top() + box.height() / 2;
            int color = ctx.disabled() ? MUTED : DARK;
            for (int i = -3; i <= 3; i++) {
                int top = y + 1 - Math.abs(i + 1);
                canvas.fillRect(x + i, top, x + i + 1, top + 2, color);
            }
        }
        focus(ctx, inset(box, 2));
    }

    private static void slider(PaintContext ctx) {
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        var thumb = ((Slider) ctx.node()).thumbBounds().intersect(b);
        int middle = b.top() + b.height() / 2;
        var track = new UiRect(b.left(), middle - 3, b.right(), middle + 3).intersect(b);
        bevel(canvas, track, DARK, true);
        int end = thumb.left() + thumb.width() / 2;
        fill(canvas, inset(track, 2).intersect(new UiRect(b.left(), b.top(), end, b.bottom())),
            ctx.disabled() ? MUTED : ctx.theme().accentColor());
        if (b.height() >= 16 && b.width() >= 50) {
            for (int i = 0; i <= 10; i++) {
                int x = b.left() + 4 + Math.round((b.width() - 8) * i / 10f);
                canvas.fillRect(x, middle + 4, x + 1, middle + (i % 5 == 0 ? 7 : 6), MUTED);
            }
        }
        bevel(canvas, thumb, face(ctx), ctx.pressed());
        if (thumb.width() >= 6 && thumb.height() > 6) {
            canvas.fillRect(end - 1, thumb.top() + 3, end, thumb.bottom() - 3, MUTED);
            canvas.fillRect(end, thumb.top() + 3, end + 1, thumb.bottom() - 3, WHITE);
        }
        focus(ctx, b);
    }

    private static void tabArrow(PaintContext ctx, boolean left) {
        var b = ctx.bounds();
        bevel(ctx.canvas(), b, ctx.hovered() ? LIGHT : FACE, ctx.pressed());
        if (b.width() < 8 || b.height() < 11) return;
        int direction = left ? -1 : 1;
        for (int i = -3; i <= 3; i++) {
            int x = b.left() + b.width() / 2 + direction * (2 - Math.abs(i)) - 1;
            int y = b.top() + b.height() / 2 + i;
            ctx.canvas().fillRect(x, y, x + 2, y + 1, ctx.disabled() ? WELL : INK);
        }
    }

    private static void tab(PaintContext ctx, int index, boolean selected) {
        var b = ctx.bounds();
        var canvas = ctx.canvas();
        if (selected) {
            if (b.width() < 3 || b.height() < 5) {
                fill(canvas, b, INK);
                return;
            }
            canvas.fillRect(b.left(), b.top(), b.right(), b.top() + 1, INK);
            canvas.fillRect(b.left(), b.top() + 1, b.left() + 1, b.bottom(), INK);
            canvas.fillRect(b.right() - 1, b.top() + 1, b.right(), b.bottom(), INK);
            canvas.fillRect(b.left() + 1, b.top() + 1, b.right() - 1, b.top() + 3, ctx.disabled() ? WELL : 0xFF619ED5);
            canvas.fillRect(b.left() + 1, b.top() + 3, b.right() - 1, b.bottom(), ctx.disabled() ? FACE : PAPER);
            if (ctx.theme().metrics().tabContentGap() > 0) canvas.fillRect(b.left(), b.bottom() - 1, b.right(), b.bottom(), INK);
            focus(ctx, new UiRect(b.left() + 3, b.top() + 4, b.right() - 3, b.bottom() - 2));
        } else {
            int color = ctx.disabled() || ctx.hovered() || ctx.pressed() ? face(ctx) : 0xFFB4B6CC;
            bevel(canvas, new UiRect(b.left(), b.top() + 2, b.right(), b.bottom()), color, ctx.pressed());
        }
    }

    private static void option(PaintContext ctx, int index, boolean selected, boolean highlighted) {
        var row = ctx.bounds();
        var canvas = ctx.canvas();
        fill(canvas, row, highlighted ? LIGHT : selected ? 0xFFC3DCF4 : PAPER);
        if (ctx.hovered()) outline(canvas, row, BLUE);
        // The menu owns focus. An uncommitted highlight is its keyboard navigation target.
        if (highlighted && (!selected || ctx.focusVisible())) {
            VanillaDraw.dottedOutline(canvas, inset(row, 1), ctx.theme().focusOutlineColor());
        }
        if (selected && row.width() > 4 && row.height() > 4) {
            canvas.fillRect(row.left() + 2, row.top() + 2, row.left() + 4, row.bottom() - 2, BLUE);
        }
    }

    private static void scrollbar(PaintContext ctx, boolean vertical, UiRect track, UiRect thumb) {
        var c = ctx.canvas();
        fill(c, track, ctx.theme().scrollbarTrack());
        int color = thumb.contains(ctx.mouseX(), ctx.mouseY()) ? LIGHT : ctx.theme().scrollbarThumb();
        bevel(c, thumb, color, false);
        int length = vertical ? thumb.height() : thumb.width();
        if (length < 10 || Math.min(thumb.width(), thumb.height()) < 3) return;
        for (int i = -2; i <= 2; i += 2) {
            int x = thumb.left() + thumb.width() / 2 + i, y = thumb.top() + thumb.height() / 2 + i;
            if (vertical) c.fillRect(thumb.left() + 1, y, thumb.right() - 1, y + 1, BLUE);
            else c.fillRect(x, thumb.top() + 1, x + 1, thumb.bottom() - 1, BLUE);
        }
    }
}
