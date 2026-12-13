package dev.aika.guil.guikit.theme;

import dev.aika.guil.ui.Checkbox;
import dev.aika.guil.ui.IndicatorLayout;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.ProgressBar;
import dev.aika.guil.ui.Slider;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiTheme;

import static dev.aika.guil.guikit.theme.TerminalDraw.*;

/** Compact light and dark terminal themes drawn entirely in logical pixels. */
public final class TerminalTheme {
    /** Default outline for invalid number fields in the light terminal theme. */
    public static final int ERROR_COLOR = LIGHT_PALETTE.error();
    /** Default outline for invalid number fields in {@link #DARK}. */
    public static final int DARK_ERROR_COLOR = DARK_PALETTE.error();

    /** Light terminal theme with cool slate panels and sky-blue highlights. */
    public static final UiTheme INSTANCE = build(LIGHT_PALETTE);
    /** Dark terminal theme with deep indigo-slate panels and ice-blue highlights. */
    public static final UiTheme DARK = build(DARK_PALETTE);

    private TerminalTheme() {}

    /** Draw a recessed frame over a meter, including any adjacent percentage label. */
    public static void paintProgressFrame(PaintCanvas canvas, UiRect bounds) {
        paintProgressFrame(canvas, bounds, INSTANCE);
    }

    /** Draw a recessed progress frame matching either {@link #INSTANCE} or {@link #DARK}. */
    public static void paintProgressFrame(PaintCanvas canvas, UiRect bounds, UiTheme theme) {
        if (bounds.width() < 5 || bounds.height() < 5) return;
        var p = palette(theme);
        rim(canvas, bounds, p.well(), p.highlight());
        outline(canvas, inset(bounds, 1), p.border());
    }

    /** Paint a recessed dark readout box matching a terminal progress meter. */
    public static void paintReadout(PaintCanvas canvas, UiRect bounds, UiTheme theme) {
        if (bounds.isEmpty()) return;
        var p = palette(theme);
        if (bounds.width() < 5 || bounds.height() < 5) {
            fill(canvas, bounds, p.track());
            return;
        }
        paintProgressFrame(canvas, bounds, theme);
        fill(canvas, inset(bounds, 2), p.track());
    }

    /** Paint an 18×18 recess with a one-pixel rim around a vanilla 16×16 slot. */
    public static void paintSlot(PaintCanvas canvas, int left, int top) {
        paintSlot(canvas, left, top, INSTANCE);
    }

    /** Paint an 18×18 recessed slot matching either {@link #INSTANCE} or {@link #DARK}. */
    public static void paintSlot(PaintCanvas canvas, int left, int top, UiTheme theme) {
        var p = palette(theme);
        rim(canvas, new UiRect(left, top, left + 18, top + 18), p.border(), p.highlight());
        canvas.fillRect(left + 1, top + 1, left + 17, top + 17, p.well());
    }

    /** Paint a terminal tab page whose top border opens seamlessly beneath the active tab. */
    public static void paintTabPage(PaintContext ctx) {
        var b = ctx.bounds();
        if (b.isEmpty()) return;
        var p = palette(ctx.theme());
        var c = ctx.canvas();
        if (b.width() < 3 || b.height() < 3) {
            fill(c, b, p.border());
            return;
        }
        int x = b.left(), y = b.top(), right = b.right(), bottom = b.bottom();
        int openLeft = x + 1, openRight = x + 1;
        boolean tabsDisabled = false;
        Tabs tabs = findTabs(ctx.node());
        if (tabs != null) {
            tabsDisabled = tabs.disabled();
            var headers = tabs.children().get(0).children();
            int index = tabs.selectedIndex();
            if (index >= 0 && index < headers.size()) {
                var active = headers.get(index).visibleBounds();
                if (!active.isEmpty() && active.bottom() == y) {
                    openLeft = Math.max(x + 1, active.left() + 1);
                    openRight = Math.min(right - 1, active.right() - 1);
                }
            }
        }
        int paper = tabsDisabled ? p.face() : p.paper();
        // Top border split cleanly around the active tab opening; left, right and bottom stay solid.
        if (openRight > openLeft) {
            c.fillRect(x, y, openLeft, y + 1, p.border());
            c.fillRect(openLeft, y, openRight, y + 1, paper);
            c.fillRect(openRight, y, right, y + 1, p.border());
        } else {
            c.fillRect(x, y, right, y + 1, p.border());
        }
        c.fillRect(x, bottom - 1, right, bottom, p.border());
        c.fillRect(x, y + 1, x + 1, bottom - 1, p.border());
        c.fillRect(right - 1, y + 1, right, bottom - 1, p.border());
        c.fillRect(x + 1, y + 1, right - 1, bottom - 1, paper);
    }

    /** Paint a selectable list row matching either {@link #INSTANCE} or {@link #DARK}. */
    public static void paintListRow(PaintContext ctx, int index, boolean selected) {
        boolean dark = ctx.theme() == DARK;
        var p = dark ? DARK_PALETTE : LIGHT_PALETTE;
        VanillaDraw.listRow(ctx, index, selected,
            dark ? 0xFF2E4769 : 0xFFBADCF9,
            dark ? 0xFF34415E : 0xFFE1EFFF,
            dark ? 0xFF282B3E : 0xFFE4E5F2,
            p.focus());
    }

    private static Tabs findTabs(UiNode node) {
        for (var cur = node; cur != null; cur = cur.parent()) {
            if (cur instanceof Tabs tabs) return tabs;
        }
        return null;
    }

    private static Palette palette(UiTheme theme) {
        return theme == DARK ? DARK_PALETTE : LIGHT_PALETTE;
    }

    private static UiTheme build(Palette p) {
        return UiTheme.builder()
            .textColor(p.text()).textShadow(false).disabledTextColor(p.muted()).placeholderColor(p.muted())
            .focusOutlineColor(p.focus()).controlFocusedBorder(p.focus()).controlBorder(p.border())
            .invalidBorderColor(p.error())
            .dropdownHighlightedTextColor(p.optionHighlightedText())
            .controlBackground(p.track()).accentColor(p.accent())
            .buttonBackground(p.button()).buttonHoverBackground(p.buttonHover())
            .buttonPressedBackground(p.buttonPressed()).buttonDisabledBackground(p.buttonDisabled())
            .scrollbarTrack(p.track()).scrollbarThumb(p.scrollThumb())
            .metrics(m -> m.dropdownArrowWidth(VanillaDraw.DROPDOWN_ARROW_WIDTH).dropdownArrowLayout(IndicatorLayout.END)
                .dropdownMenuInset(1)
                .tabGap(0).tabContentGap(0).tabPadding(5, 10).tabIconSize(11).tabIconGap(4).tabArrowWidth(17))
            .panelPainter(ctx -> panel(ctx.canvas(), ctx.bounds(), p))
            .buttonPainter(ctx -> button(ctx, p))
            .checkboxPainter(ctx -> checkbox(ctx, p))
            .sliderPainter(ctx -> slider(ctx, p))
            .textFieldSurfacePainter(ctx -> editor(ctx, p))
            .textAreaPainter(ctx -> editor(ctx, p))
            .progressBarPainter(ctx -> progress(ctx, p))
            .dropdownButtonPainter(ctx -> dropdownButton(ctx, p))
            .dropdownArrowPainter(ctx -> VanillaDraw.dropdownArrow(ctx, p.muted(), p.highlight()))
            .dropdownMenuPainter(ctx -> panel(ctx.canvas(), ctx.bounds(), p))
            .dropdownOptionPainter((ctx, index, selected, highlighted) -> option(ctx, selected, highlighted, p))
            .tabPainter((ctx, index, selected) -> tab(ctx, selected, p))
            .tabArrowPainter((ctx, left) -> tabArrow(ctx, left, p))
            .scrollbarPainter((ctx, vertical, track, thumb) -> scrollbar(ctx, vertical, track, thumb, p))
            .build();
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

    private static void button(PaintContext ctx, Palette p) {
        bevel(ctx.canvas(), ctx.bounds(), face(ctx), ctx.pressed(), p);
        focus(ctx, inset(ctx.bounds(), 3));
    }

    private static void dropdownButton(PaintContext ctx, Palette p) {
        bevel(ctx.canvas(), ctx.bounds(), face(ctx), ctx.pressed(), p);
        VanillaDraw.dropdownFocus(ctx, ctx.theme().focusOutlineColor());
    }

    private static void editor(PaintContext ctx, Palette p) {
        bevel(ctx.canvas(), ctx.bounds(), ctx.disabled() ? p.face() : p.paper(), true, p);
        focus(ctx, inset(ctx.bounds(), 2));
    }

    private static void checkbox(PaintContext ctx, Palette p) {
        var checkbox = (Checkbox) ctx.node();
        var box = checkbox.indicatorBounds().intersect(ctx.bounds());
        var canvas = ctx.canvas();
        bevel(canvas, box, checkbox.checked() && !ctx.disabled() ? p.accent() : face(ctx), true, p);
        if (checkbox.checked() && box.width() >= 10 && box.height() >= 10) {
            int x = box.left() + box.width() / 2, y = box.top() + box.height() / 2;
            int color = ctx.disabled() ? p.muted() : p.checkMark();
            for (int i = -3; i <= 3; i++) {
                int top = y + 1 - Math.abs(i + 1);
                canvas.fillRect(x + i, top, x + i + 1, top + 2, color);
            }
        }
        focus(ctx, inset(box, 2));
    }

    private static void slider(PaintContext ctx, Palette p) {
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        var thumb = ((Slider) ctx.node()).thumbBounds().intersect(b);
        int middle = b.top() + b.height() / 2;
        var track = new UiRect(b.left(), middle - 3, b.right(), middle + 3).intersect(b);
        bevel(canvas, track, p.track(), true, p);
        int end = thumb.left() + thumb.width() / 2;
        fill(canvas, inset(track, 2).intersect(new UiRect(b.left(), b.top(), end, b.bottom())),
            ctx.disabled() ? p.muted() : ctx.theme().accentColor());
        if (b.height() >= 16 && b.width() >= 50) {
            for (int i = 0; i <= 10; i++) {
                int x = b.left() + 4 + Math.round((b.width() - 8) * i / 10f);
                canvas.fillRect(x, middle + 4, x + 1, middle + (i % 5 == 0 ? 7 : 6), p.muted());
            }
        }
        bevel(canvas, thumb, face(ctx), ctx.pressed(), p);
        if (thumb.width() >= 6 && thumb.height() > 6) {
            canvas.fillRect(end - 1, thumb.top() + 3, end, thumb.bottom() - 3, p.muted());
            canvas.fillRect(end, thumb.top() + 3, end + 1, thumb.bottom() - 3, p.highlight());
        }
        focus(ctx, b);
    }

    private static void progress(PaintContext ctx, Palette p) {
        if (!(ctx.node() instanceof ProgressBar bar) || ctx.visibleBounds().isEmpty()) return;
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        Integer custom = bar.fillColor();
        int fillColor = custom != null ? custom : p.accent();
        boolean framed = b.width() >= 6 && b.height() >= 6;
        if (framed) paintProgressFrame(canvas, b, ctx.theme());
        var inner = framed ? inset(b, 2) : b;
        int width = (int) Math.round(inner.width() * bar.progress());
        if (width > 0) {
            canvas.fillRect(inner.left(), inner.top(), inner.left() + width, inner.bottom(), fillColor);
        }
        if (width < inner.width()) {
            canvas.fillRect(inner.left() + width, inner.top(), inner.right(), inner.bottom(), p.track());
        }
        if (custom == null && inner.width() >= 48 && inner.height() >= 4) {
            for (int i = 1; i < 16; i++) {
                int x = inner.left() + inner.width() * i / 16;
                canvas.fillRect(x, inner.top(), x + 1, inner.bottom(), p.progressTick());
            }
        }
    }

    private static void tabArrow(PaintContext ctx, boolean left, Palette p) {
        var b = ctx.bounds();
        bevel(ctx.canvas(), b, ctx.hovered() ? p.buttonHover() : p.face(), ctx.pressed(), p);
        if (b.width() < 8 || b.height() < 11) return;
        int direction = left ? -1 : 1;
        for (int i = -3; i <= 3; i++) {
            int x = b.left() + b.width() / 2 + direction * (2 - Math.abs(i)) - 1;
            int y = b.top() + b.height() / 2 + i;
            ctx.canvas().fillRect(x, y, x + 2, y + 1, ctx.disabled() ? p.muted() : p.text());
        }
    }

    private static void tab(PaintContext ctx, boolean selected, Palette p) {
        var b = ctx.bounds();
        var canvas = ctx.canvas();
        if (selected) {
            if (b.width() < 3 || b.height() < 5) {
                fill(canvas, b, p.border());
                return;
            }
            canvas.fillRect(b.left(), b.top(), b.right(), b.top() + 1, p.border());
            canvas.fillRect(b.left(), b.top() + 1, b.left() + 1, b.bottom(), p.border());
            canvas.fillRect(b.right() - 1, b.top() + 1, b.right(), b.bottom(), p.border());
            canvas.fillRect(b.left() + 1, b.top() + 1, b.right() - 1, b.top() + 3, ctx.disabled() ? p.well() : p.tabAccent());
            canvas.fillRect(b.left() + 1, b.top() + 3, b.right() - 1, b.bottom(), ctx.disabled() ? p.face() : p.paper());
            if (ctx.theme().metrics().tabContentGap() > 0) canvas.fillRect(b.left(), b.bottom() - 1, b.right(), b.bottom(), p.border());
            focus(ctx, new UiRect(b.left() + 3, b.top() + 4, b.right() - 3, b.bottom() - 2));
        } else {
            int color = ctx.disabled() || ctx.hovered() || ctx.pressed() ? face(ctx) : p.tabIdle();
            bevel(canvas, new UiRect(b.left(), b.top() + 2, b.right(), b.bottom()), color, ctx.pressed(), p);
        }
    }

    private static void option(PaintContext ctx, boolean selected, boolean highlighted, Palette p) {
        var row = ctx.bounds();
        var canvas = ctx.canvas();
        fill(canvas, row, highlighted ? p.optionHighlighted() : selected ? p.optionSelected() : p.paper());
        if (ctx.hovered()) outline(canvas, row, p.focus());
        // The menu owns focus. An uncommitted highlight is its keyboard navigation target.
        if (highlighted && (!selected || ctx.focusVisible())) {
            VanillaDraw.dottedOutline(canvas, inset(row, 1), ctx.theme().focusOutlineColor());
        }
        if (selected && row.width() > 4 && row.height() > 4) {
            canvas.fillRect(row.left() + 2, row.top() + 2, row.left() + 4, row.bottom() - 2, p.focus());
        }
    }

    private static void scrollbar(PaintContext ctx, boolean vertical, UiRect track, UiRect thumb, Palette p) {
        var c = ctx.canvas();
        fill(c, track, ctx.theme().scrollbarTrack());
        int color = thumb.contains(ctx.mouseX(), ctx.mouseY()) ? p.scrollThumbHover() : ctx.theme().scrollbarThumb();
        bevel(c, thumb, color, false, p);
        int length = vertical ? thumb.height() : thumb.width();
        if (length < 10 || Math.min(thumb.width(), thumb.height()) < 3) return;
        for (int i = -2; i <= 2; i += 2) {
            int x = thumb.left() + thumb.width() / 2 + i, y = thumb.top() + thumb.height() / 2 + i;
            if (vertical) c.fillRect(thumb.left() + 1, y, thumb.right() - 1, y + 1, p.scrollGrip());
            else c.fillRect(x, thumb.top() + 1, x + 1, thumb.bottom() - 1, p.scrollGrip());
        }
    }
}
