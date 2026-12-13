package dev.aika.guil.guikit.theme;

import dev.aika.guil.ui.Checkbox;
import dev.aika.guil.ui.IndicatorLayout;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.ProgressBar;
import dev.aika.guil.ui.Slider;
import dev.aika.guil.ui.Tabs;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiTheme;

import static dev.aika.guil.guikit.theme.VanillaDraw.*;

/** A classic Minecraft container-stone theme drawn in crisp logical pixels. */
public final class VanillaTheme {
    /** Default outline for invalid number fields. */
    public static final int ERROR_COLOR = 0xFFD42C2C;

    private static final int TAB_ACTIVE = 0xFFDCDCDC;
    private static final int TAB_IDLE = 0xFFA4A4A4;
    private static final int TAB_IDLE_HOVER = 0xFFC2CCD8;
    private static final int TAB_IDLE_SEAM = 0xFF8C8C8C;
    private static final int OPTION_SELECTED = 0xFFB8B8B8;
    private static final int XP_TRACK = 0xFF232B20;
    private static final int XP_NOTCH = 0x55142010;
    private static final int DISABLED_BORDER = 0xFF7A7A7A;

    /** Use on a progress bar to keep GUIL's solid track and per-bar fillColor. */
    public static final UiTheme SOLID_BARS = UiTheme.DEFAULT.toBuilder()
        .textColor(TEXT)
        .inputTextColor(INPUT_TEXT)
        .textShadow(false)
        .disabledTextColor(MUTED)
        .placeholderColor(0xFF888888)
        .accentColor(FOCUS)
        .dropdownHighlightedTextColor(INPUT)
        .controlBackground(INPUT)
        .controlBorder(WELL)
        .controlFocusedBorder(FOCUS)
        .focusOutlineColor(FOCUS)
        .invalidBorderColor(ERROR_COLOR)
        .buttonBackground(FACE)
        .buttonHoverBackground(HOVER)
        .buttonPressedBackground(PRESS)
        .buttonDisabledBackground(DISABLED)
        .scrollbarTrack(WELL)
        .scrollbarThumb(FACE)
        .metrics(m -> m.scrollbarThickness(6)
            .dropdownArrowWidth(DROPDOWN_ARROW_WIDTH).dropdownArrowLayout(IndicatorLayout.END)
            .dropdownMenuInset(1)
            .tabGap(0).tabContentGap(0).tabPadding(6, 10).tabIconSize(0).tabArrowWidth(16))
        .buttonPainter(VanillaTheme::paintButton)
        .checkboxPainter(VanillaTheme::paintCheckbox)
        .sliderPainter(VanillaTheme::paintSlider)
        .textFieldSurfacePainter(VanillaTheme::paintTextField)
        .textAreaPainter(VanillaTheme::paintTextField)
        .dropdownButtonPainter(VanillaTheme::paintDropdownButton)
        .dropdownArrowPainter(ctx -> dropdownArrow(ctx, ctx.disabled() ? MUTED : SHADE,
            ctx.disabled() || ctx.pressed() ? PANEL : WHITE))
        .dropdownMenuPainter(VanillaTheme::paintMenu)
        .dropdownOptionPainter(VanillaTheme::paintOption)
        .tabPainter(VanillaTheme::paintTab)
        .tabArrowPainter(VanillaTheme::paintTabArrow)
        .scrollbarPainter(VanillaTheme::paintScrollbar)
        .panelPainter(VanillaTheme::paintPanel)
        .build();

    /** The default Minecraft theme styles progress bars as segmented experience meters. */
    public static final UiTheme INSTANCE = SOLID_BARS.toBuilder()
        .progressBarPainter(VanillaTheme::paintProgress)
        .build();

    private VanillaTheme() {}

    /** Paint a classic 18×18 recessed inventory slot around a 16×16 item area. */
    public static void paintSlot(PaintCanvas canvas, int left, int top) {
        well(canvas, new UiRect(left, top, left + 18, top + 18), WELL);
    }

    /** Paint a recessed stone inset area for tab pages, lists or grouped controls. */
    public static void paintWell(PaintCanvas canvas, UiRect bounds) {
        well(canvas, bounds, 0xFFB8B8B8);
    }

    /** Paint a recessed dark readout box matching a vanilla progress meter. */
    public static void paintReadout(PaintCanvas canvas, UiRect bounds) {
        well(canvas, bounds, INPUT);
    }

    /** Paint a recessed tab page container matching {@link #INSTANCE}. */
    public static void paintTabPage(PaintContext ctx) {
        paintWell(ctx.canvas(), ctx.bounds());
    }

    /** Paint a selectable list row with zebra striping, hover tint and a green selection marker. */
    public static void paintListRow(PaintContext ctx, int index, boolean selected) {
        listRow(ctx, index, selected, 0xFFD4E6CC, HOVER, 0xFFC4C4C4, XP_MID);
    }

    private static void paintDropdownButton(PaintContext ctx) {
        paintButtonSurface(ctx);
        dropdownFocus(ctx, TEXT);
    }

    private static void paintButton(PaintContext ctx) {
        paintButtonSurface(ctx);
        if (ctx.focusVisible()) dottedOutline(ctx.canvas(), inset(ctx.bounds(), 3), TEXT);
    }

    private static void paintButtonSurface(PaintContext ctx) {
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        if (ctx.disabled()) {
            outline(canvas, b, DISABLED_BORDER);
            fill(canvas, inset(b, 1), ctx.theme().buttonDisabledBackground());
            return;
        }
        if (ctx.pressed()) {
            bevel(canvas, b, ctx.theme().buttonPressedBackground(), true, BORDER);
        } else if (ctx.hovered()) {
            bevel(canvas, b, ctx.theme().buttonHoverBackground(), false, SLOT_DARK, WHITE, HOVER_SHADE);
        } else {
            bevel(canvas, b, ctx.theme().buttonBackground(), false, SLOT_DARK);
        }
    }

    private static void paintTextField(PaintContext ctx) {
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        int fillColor = ctx.disabled() ? INPUT_DISABLED : INPUT;
        if (b.width() < 5 || b.height() < 5) {
            outline(canvas, b, SLOT_DARK);
            fill(canvas, inset(b, 1), fillColor);
            return;
        }
        rim(canvas, b, SLOT_DARK, WHITE, WELL);
        var inner = inset(b, 1);
        outline(canvas, inner, BORDER);
        fill(canvas, inset(inner, 1), fillColor);
        if (ctx.focusVisible()) dottedOutline(canvas, inset(inner, 1), 0xFFA8A8A8);
    }

    private static void paintCheckbox(PaintContext ctx) {
        if (!(ctx.node() instanceof Checkbox checkbox)) return;
        var box = checkbox.indicatorBounds().intersect(ctx.bounds());
        if (box.isEmpty()) return;
        var canvas = ctx.canvas();
        boolean checked = checkbox.checked();
        boolean disabled = ctx.disabled();
        int border = disabled ? DISABLED_BORDER
            : ctx.pressed() ? BORDER
            : SLOT_DARK;
        int face = disabled ? DISABLED
            : checked ? XP_MID
            : ctx.pressed() ? PRESS
            : ctx.hovered() ? HOVER
            : FACE;
        int leading = disabled ? DISABLED_BORDER : SHADE;
        int trailing = disabled ? PANEL : WHITE;
        bevel(canvas, box, face, true, border, leading, trailing);
        if (checked && box.width() >= 10 && box.height() >= 10) {
            int cx = box.left() + box.width() / 2;
            int cy = box.top() + box.height() / 2;
            int checkColor = disabled ? MUTED : WHITE;
            for (int i = -3; i <= 3; i++) {
                int top = cy + 1 - Math.abs(i + 1);
                canvas.fillRect(cx + i, top, cx + i + 1, top + 2, checkColor);
            }
        }
        if (ctx.focusVisible()) {
            dottedOutline(canvas, inset(box, 2), checked ? XP_DARK : TEXT);
        }
    }

    private static void paintSlider(PaintContext ctx) {
        if (!(ctx.node() instanceof Slider slider)) return;
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        if (b.isEmpty()) return;
        var thumb = slider.thumbBounds().intersect(b);
        int midY = b.top() + b.height() / 2;
        var track = new UiRect(b.left(), midY - 3, b.right(), midY + 3).intersect(b);

        well(canvas, track, WELL);
        int center = thumb.left() + thumb.width() / 2;
        var filled = inset(track, 1).intersect(new UiRect(b.left(), b.top(), center, b.bottom()));
        if (!filled.isEmpty()) {
            if (ctx.disabled()) {
                fill(canvas, filled, MUTED);
            } else if (filled.height() >= 3) {
                canvas.fillRect(filled.left(), filled.top(), filled.right(), filled.top() + 1, XP_LIGHT);
                canvas.fillRect(filled.left(), filled.top() + 1, filled.right(), filled.bottom() - 1, XP_MID);
                canvas.fillRect(filled.left(), filled.bottom() - 1, filled.right(), filled.bottom(), XP_DARK);
            } else {
                fill(canvas, filled, XP_MID);
            }
        }
        if (b.height() >= 16 && b.width() >= 50) {
            for (int i = 0; i <= 10; i++) {
                int x = b.left() + 4 + Math.round((b.width() - 8) * i / 10f);
                canvas.fillRect(x, midY + 4, x + 1, midY + (i % 5 == 0 ? 7 : 6), MUTED);
            }
        }

        if (ctx.disabled()) {
            outline(canvas, thumb, DISABLED_BORDER);
            fill(canvas, inset(thumb, 1), DISABLED);
        } else if (ctx.pressed()) {
            bevel(canvas, thumb, PRESS, true, BORDER);
        } else if (ctx.hovered()) {
            bevel(canvas, thumb, HOVER, false, SLOT_DARK, WHITE, HOVER_SHADE);
        } else {
            bevel(canvas, thumb, FACE, false, SLOT_DARK);
        }
        if (thumb.width() >= 6 && thumb.height() > 6) {
            int grip = thumb.left() + thumb.width() / 2;
            canvas.fillRect(grip - 1, thumb.top() + 3, grip, thumb.bottom() - 3, ctx.disabled() ? MUTED : SHADE);
            canvas.fillRect(grip, thumb.top() + 3, grip + 1, thumb.bottom() - 3, ctx.disabled() ? PANEL : WHITE);
        }
        if (ctx.focusVisible()) dottedOutline(canvas, b, TEXT);
    }

    private static void paintProgress(PaintContext ctx) {
        if (!(ctx.node() instanceof ProgressBar bar) || ctx.visibleBounds().isEmpty()) return;
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        Integer custom = bar.fillColor();
        well(canvas, b, custom == null ? XP_TRACK : INPUT);
        var inner = inset(b, 1);
        if (inner.isEmpty()) return;

        int fillWidth = (int) Math.round(inner.width() * bar.progress());
        if (fillWidth > 0) {
            var filled = new UiRect(inner.left(), inner.top(), inner.left() + fillWidth, inner.bottom());
            if (custom != null) {
                fill(canvas, filled, custom);
            } else if (filled.height() >= 4) {
                canvas.fillRect(filled.left(), filled.top(), filled.right(), filled.top() + 1, XP_LIGHT);
                canvas.fillRect(filled.left(), filled.top() + 1, filled.right(), filled.bottom() - 1, XP_MID);
                canvas.fillRect(filled.left(), filled.bottom() - 1, filled.right(), filled.bottom(), XP_DARK);
            } else {
                fill(canvas, filled, XP_MID);
            }
        }
        if (custom == null && inner.width() >= 40 && inner.height() >= 4) {
            for (int i = 1; i < 10; i++) {
                int x = inner.left() + inner.width() * i / 10;
                canvas.fillRect(x, inner.top(), x + 1, inner.bottom(), XP_NOTCH);
            }
        }
    }

    private static void paintTab(PaintContext ctx, int index, boolean selected) {
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        if (b.isEmpty()) return;
        boolean disabled = ctx.disabled();

        if (selected) {
            int edge = disabled ? DISABLED_BORDER : BORDER;
            if (b.width() < 5 || b.height() < 5) {
                outline(canvas, b, edge);
                fill(canvas, inset(b, 1), disabled ? DISABLED : TAB_ACTIVE);
                return;
            }
            int x = b.left(), y = b.top(), right = b.right(), bottom = b.bottom();
            int bodyBottom = ctx.theme().metrics().tabContentGap() == 0 ? bottom : bottom - 1;
            // Stepped top corners like classic creative inventory tabs
            canvas.fillRect(x + 1, y, right - 1, y + 1, edge);
            canvas.fillRect(x, y + 1, x + 1, bottom, edge);
            canvas.fillRect(right - 1, y + 1, right, bottom, edge);
            if (bodyBottom < bottom) canvas.fillRect(x + 1, bottom - 1, right - 1, bottom, edge);
            // Crisp green top accent strip + white/shade inner rim
            int accent = disabled ? WELL : XP_MID;
            canvas.fillRect(x + 1, y + 1, right - 1, y + 2, disabled ? PANEL : XP_LIGHT);
            canvas.fillRect(x + 1, y + 2, right - 1, y + 3, accent);
            if (bodyBottom > y + 3) {
                canvas.fillRect(x + 1, y + 3, x + 2, bodyBottom, WHITE);
                canvas.fillRect(right - 2, y + 3, right - 1, bodyBottom, SHADE);
                canvas.fillRect(x + 2, y + 3, right - 2, bodyBottom, disabled ? DISABLED : TAB_ACTIVE);
            }
            if (ctx.focusVisible()) {
                dottedOutline(canvas, new UiRect(x + 3, y + 4, right - 3, bodyBottom - 1), TEXT);
            }
        } else {
            int drop = b.height() > 6 ? 3 : b.height() > 4 ? 2 : 0;
            var r = new UiRect(b.left(), b.top() + drop, b.right(), b.bottom());
            int border = disabled ? DISABLED_BORDER : BORDER;
            int face = disabled ? DISABLED
                : ctx.pressed() ? PRESS
                : ctx.hovered() ? TAB_IDLE_HOVER
                : TAB_IDLE;
            if (r.width() < 4 || r.height() < 3) {
                fill(canvas, r, face);
                return;
            }
            int active = ctx.node() instanceof Tabs tabs ? tabs.selectedIndex() : -1;
            boolean joined = ctx.theme().metrics().tabGap() == 0;
            boolean drawLeft = !joined || index == 0;
            boolean drawRight = !joined || index != active - 1;
            int x = r.left(), y = r.top(), right = r.right(), bottom = r.bottom();
            int innerLeft = drawLeft ? x + 1 : x;
            int innerRight = drawRight ? right - 1 : right;
            int seamColor = joined ? (disabled ? 0xFFA2A2A2 : TAB_IDLE_SEAM) : border;
            // Share a single 1px black divider starting 1px below the top edge for a stepped notch between idle tabs.
            canvas.fillRect(innerLeft, y, innerRight, y + 1, border);
            if (drawLeft) canvas.fillRect(x, y + 1, x + 1, bottom, border);
            if (drawRight) canvas.fillRect(right - 1, y + 1, right, bottom, border);
            if (innerRight > innerLeft) {
                canvas.fillRect(innerLeft, bottom - 1, innerRight, bottom, seamColor);
                if (bottom - 1 > y + 1) {
                    canvas.fillRect(innerLeft, y + 1, innerRight, bottom - 1, face);
                }
            }
        }
    }

    private static void paintTabArrow(PaintContext ctx, boolean left) {
        var canvas = ctx.canvas();
        var b = ctx.bounds();
        if (b.isEmpty()) return;
        if (ctx.disabled()) {
            outline(canvas, b, DISABLED_BORDER);
            fill(canvas, inset(b, 1), DISABLED);
        } else if (ctx.pressed()) {
            bevel(canvas, b, PRESS, true, BORDER);
        } else if (ctx.hovered()) {
            bevel(canvas, b, HOVER, false, SLOT_DARK, WHITE, HOVER_SHADE);
        } else {
            bevel(canvas, b, FACE, false, SLOT_DARK);
        }
        if (b.width() < 8 || b.height() < 11) return;
        int dir = left ? -1 : 1;
        int color = ctx.disabled() ? MUTED : TEXT;
        for (int i = -3; i <= 3; i++) {
            int x = b.left() + b.width() / 2 + dir * (2 - Math.abs(i)) - 1;
            int y = b.top() + b.height() / 2 + i;
            canvas.fillRect(x, y, x + 2, y + 1, color);
        }
    }

    private static void paintMenu(PaintContext ctx) {
        bevel(ctx.canvas(), ctx.bounds(), PANEL, false, BORDER);
    }

    private static void paintOption(PaintContext ctx, int index, boolean selected, boolean highlighted) {
        var row = ctx.bounds();
        if (row.isEmpty()) return;
        var canvas = ctx.canvas();

        if (highlighted) {
            outline(canvas, row, HOVER_SHADE);
            fill(canvas, inset(row, 1), HOVER);
        } else if (ctx.hovered()) {
            fill(canvas, row, HOVER);
        } else if (selected) {
            fill(canvas, row, OPTION_SELECTED);
        }
        if (selected && row.width() >= 5 && row.height() > 4) {
            canvas.fillRect(row.left() + 2, row.top() + 2, row.left() + 4, row.bottom() - 2, XP_MID);
        }
    }

    private static void paintScrollbar(PaintContext ctx, boolean vertical, UiRect track, UiRect thumb) {
        var canvas = ctx.canvas();
        well(canvas, track, ctx.theme().scrollbarTrack());
        if (thumb.isEmpty()) return;
        boolean hovered = thumb.contains(ctx.mouseX(), ctx.mouseY());
        bevel(canvas, thumb, hovered ? HOVER : ctx.theme().scrollbarThumb(), false,
            SLOT_DARK, WHITE, hovered ? HOVER_SHADE : SHADE);
        int length = vertical ? thumb.height() : thumb.width();
        int cross = vertical ? thumb.width() : thumb.height();
        if (length < 10 || cross < 4) return;
        int midX = thumb.left() + thumb.width() / 2;
        int midY = thumb.top() + thumb.height() / 2;
        for (int i = -2; i <= 2; i += 2) {
            if (vertical) {
                canvas.fillRect(thumb.left() + 1, midY + i, thumb.right() - 1, midY + i + 1, SHADE);
            } else {
                canvas.fillRect(midX + i, thumb.top() + 1, midX + i + 1, thumb.bottom() - 1, SHADE);
            }
        }
    }

    private static void paintPanel(PaintContext ctx) {
        panel(ctx.canvas(), ctx.bounds());
    }
}
