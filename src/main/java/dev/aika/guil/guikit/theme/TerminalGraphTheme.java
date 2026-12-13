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

/** Compact light and dark terminal cards on a world-aligned grid. */
public final class TerminalGraphTheme {
    private record GraphPalette(
        Palette ui, int canvas, int grid, int majorGrid,
        int header, int headerHover, int headerLine,
        int parameters, int title, int label, int wireOutline,
        int toggleSymbol, int portHover, int portEmpty
    ) {}

    private static final GraphPalette LIGHT_GRAPH = new GraphPalette(
        LIGHT_PALETTE, DARK, 0xFF393B51, 0xFF45485F,
        0xFFC4D8F0, LIGHT, BLUE,
        0xFFEDF0FA, DARK, INK, 0xFF191A29,
        DARK, LIGHT, DARK
    );

    private static final GraphPalette DARK_GRAPH = new GraphPalette(
        DARK_PALETTE, 0xFF181A26, 0xFF212436, 0xFF2B3048,
        0xFF343E59, 0xFF425478, 0xFF5BA8E8,
        0xFF232637, 0xFFF0F4FF, 0xFFE4E8F5, 0xFF0E1019,
        0xFFE4E8F5, 0xFF3A5275, 0xFF1B1D2B
    );

    private TerminalGraphTheme() {}

    /** Pair with {@link TerminalTheme#INSTANCE} for embedded editors and menus. */
    public static GraphTheme create() {
        return create(LIGHT_GRAPH);
    }

    /** Pair with {@link TerminalTheme#DARK} for dark terminal cards on a deeper grid. */
    public static GraphTheme dark() {
        return create(DARK_GRAPH);
    }

    private static GraphTheme create(GraphPalette g) {
        return GraphTheme.builder()
            .metrics(GraphMetrics.builder().borderWidth(3).headerHeight(22).headerPaddingY(3)
                .toggleWidth(22).rowGap(2).portPaddingY(3).parameterPaddingY(4).build())
            .canvasPainter((ctx, view) -> canvas(ctx, view, g))
            .nodePainter((ctx, node, collapsed) -> panel(ctx.canvas(), ctx.bounds(), g.ui()))
            .headerPainter((ctx, node, collapsed) -> header(ctx, node, g))
            .togglePainter((ctx, node, collapsed) -> toggle(ctx, collapsed, g))
            .parametersPainter((ctx, node, collapsed) -> bevel(ctx.canvas(), ctx.bounds(), g.parameters(), true, g.ui()))
            .portPainter((ctx, port, connected) -> port(ctx, port, connected, g))
            .titleColor(g.title()).labelColor(g.label()).textShadow(false)
            .wire(WireStyle.builder().path(WirePath.ORTHOGONAL).outline(1, g.wireOutline()).build())
            .build();
    }

    private static void canvas(GraphPaintContext ctx, GraphTheme.Viewport view, GraphPalette g) {
        var c = ctx.canvas();
        var r = ctx.visibleBounds();
        if (r.isEmpty()) return;
        fill(c, r, g.canvas());
        double step = Math.max(1, 24 * view.zoom());
        grid(c, r, ctx.bounds().left() + view.panX(), step, true, g);
        grid(c, r, ctx.bounds().top() + view.panY(), step, false, g);
    }

    private static void grid(PaintCanvas c, UiRect r, double origin, double step, boolean vertical, GraphPalette g) {
        int start = vertical ? r.left() : r.top();
        int end = vertical ? r.right() : r.bottom();
        // Start at the preceding major line. Round only the final positions at fractional zoom.
        double first = start + (origin - start) % (4 * step);
        if (first > start) first -= 4 * step;
        for (int i = 0; first + i * step < end; i++) {
            int p = (int) Math.round(first + i * step);
            if (p < start || p >= end) continue;
            int color = i % 4 == 0 ? g.majorGrid() : g.grid();
            if (vertical) c.fillRect(p, r.top(), p + 1, r.bottom(), color);
            else c.fillRect(r.left(), p, r.right(), p + 1, color);
        }
    }

    private static void header(GraphPaintContext ctx, Graph.Node node, GraphPalette g) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        c.fillRect(r.left(), r.top(), r.right(), r.bottom() - 1, ctx.hovered() ? g.headerHover() : g.header());
        c.fillRect(r.left(), r.bottom() - 1, r.right(), r.bottom(), g.headerLine());
        c.fillRect(r.left(), r.top(), r.left() + 3, r.bottom() - 1, node.type().color());
    }

    private static void toggle(GraphPaintContext ctx, boolean collapsed, GraphPalette g) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        int x = r.left() + r.width() / 2, y = r.top() + r.height() / 2;
        var button = new UiRect(x - 8, y - 8, x + 8, y + 8);
        var ui = g.ui();
        bevel(c, button, ctx.pressed() ? ui.well() : ctx.hovered() ? ui.buttonHover() : ui.face(), ctx.pressed(), ui);
        if (ctx.hovered()) outline(c, button, ui.focus());
        if (ctx.focusVisible()) {
            VanillaDraw.dottedOutline(c, inset(button, 2), ctx.theme().focusOutlineColor());
        }
        c.fillRect(x - 4, y - 1, x + 4, y + 1, g.toggleSymbol());
        if (collapsed) c.fillRect(x - 1, y - 4, x + 1, y + 4, g.toggleSymbol());
    }

    private static void port(GraphPaintContext ctx, NodeType.Port port, boolean connected, GraphPalette g) {
        var c = ctx.canvas();
        var r = ctx.bounds();
        int x = r.left() + r.width() / 2, y = r.top() + r.height() / 2;
        if (ctx.hovered()) {
            fill(c, r, g.portHover());
            outline(c, r, g.ui().focus());
        }
        bevel(c, new UiRect(x - 6, y - 6, x + 6, y + 6), port.type().color(), !connected, g.ui());
        if (!connected) c.fillRect(x - 2, y - 2, x + 2, y + 2, g.portEmpty());
    }
}
