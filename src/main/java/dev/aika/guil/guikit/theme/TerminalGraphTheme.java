package dev.aika.guil.guikit.theme;

import dev.aika.guil.graph.Graph;
import dev.aika.guil.graph.GraphMetrics;
import dev.aika.guil.graph.GraphPaintContext;
import dev.aika.guil.graph.GraphTheme;
import dev.aika.guil.graph.NodeType;
import dev.aika.guil.graph.WirePath;
import dev.aika.guil.graph.WireStyle;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiRect;

import static dev.aika.guil.guikit.theme.TerminalDraw.*;

/** Compact terminal cards on a dark, world-aligned grid. */
public final class TerminalGraphTheme {
    private static final int GRID = 0xFF393B51, MAJOR_GRID = 0xFF45485F;
    private static final int HEADER = 0xFFC4D8F0, PARAMETERS = 0xFFEDF0FA;
    private static final int WIRE_OUTLINE = 0xFF191A29;

    private TerminalGraphTheme() {}

    /** Pair with TerminalTheme.INSTANCE for embedded editors and menus. */
    public static GraphTheme create() {
        return GraphTheme.builder()
            .metrics(GraphMetrics.builder().borderWidth(3).headerHeight(22).headerPaddingY(3)
                .toggleWidth(22).rowGap(2).portPaddingY(3).parameterPaddingY(4).build())
            .canvasPainter(TerminalGraphTheme::canvas)
            .nodePainter((ctx, node, collapsed) -> panel(ctx.canvas(), ctx.bounds()))
            .headerPainter(TerminalGraphTheme::header)
            .togglePainter(TerminalGraphTheme::toggle)
            .parametersPainter((ctx, node, collapsed) -> bevel(ctx.canvas(), ctx.bounds(), PARAMETERS, true))
            .portPainter(TerminalGraphTheme::port)
            .titleColor(DARK).labelColor(INK).textShadow(false)
            .wire(WireStyle.builder().path(WirePath.ORTHOGONAL).outline(1, WIRE_OUTLINE).build())
            .build();
    }

    private static void canvas(GraphPaintContext ctx, GraphTheme.Viewport view) {
        var c = ctx.canvas();
        var r = ctx.visibleBounds();
        if (r.isEmpty()) return;
        fill(c, r, DARK);
        double step = Math.max(1, 24 * view.zoom());
        grid(c, r, ctx.bounds().left() + view.panX(), step, true);
        grid(c, r, ctx.bounds().top() + view.panY(), step, false);
    }

    private static void grid(PaintCanvas c, UiRect r, double origin, double step, boolean vertical) {
        int start = vertical ? r.left() : r.top();
        int end = vertical ? r.right() : r.bottom();
        // Start at the preceding major line. Round only the final positions at fractional zoom.
        double first = start + (origin - start) % (4 * step);
        if (first > start) first -= 4 * step;
        for (int i = 0; first + i * step < end; i++) {
            int p = (int) Math.round(first + i * step);
            if (p < start || p >= end) continue;
            int color = i % 4 == 0 ? MAJOR_GRID : GRID;
            if (vertical) c.fillRect(p, r.top(), p + 1, r.bottom(), color);
            else c.fillRect(r.left(), p, r.right(), p + 1, color);
        }
    }

    private static void header(GraphPaintContext ctx, Graph.Node node, boolean collapsed) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        c.fillRect(r.left(), r.top(), r.right(), r.bottom() - 1, ctx.hovered() ? LIGHT : HEADER);
        c.fillRect(r.left(), r.bottom() - 1, r.right(), r.bottom(), BLUE);
        c.fillRect(r.left(), r.top(), r.left() + 3, r.bottom() - 1, node.type().color());
    }

    private static void toggle(GraphPaintContext ctx, Graph.Node node, boolean collapsed) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        int x = r.left() + r.width() / 2, y = r.top() + r.height() / 2;
        var button = new UiRect(x - 8, y - 8, x + 8, y + 8);
        bevel(c, button, ctx.pressed() ? WELL : ctx.hovered() ? LIGHT : FACE, ctx.pressed());
        if (ctx.hovered()) outline(c, button, BLUE);
        if (ctx.focusVisible()) {
            VanillaDraw.dottedOutline(c, inset(button, 2), ctx.theme().focusOutlineColor());
        }
        c.fillRect(x - 4, y - 1, x + 4, y + 1, DARK);
        if (collapsed) c.fillRect(x - 1, y - 4, x + 1, y + 4, DARK);
    }

    private static void port(GraphPaintContext ctx, NodeType.Port port, boolean connected) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        int x = r.left() + r.width() / 2, y = r.top() + r.height() / 2;
        if (ctx.hovered()) {
            fill(c, r, LIGHT);
            outline(c, r, BLUE);
        }
        bevel(c, new UiRect(x - 6, y - 6, x + 6, y + 6), port.type().color(), !connected);
        if (!connected) c.fillRect(x - 2, y - 2, x + 2, y + 2, DARK);
    }
}
