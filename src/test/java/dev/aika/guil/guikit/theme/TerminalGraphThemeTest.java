package dev.aika.guil.guikit.theme;

import dev.aika.guil.Size;
import dev.aika.guil.graph.Graph;
import dev.aika.guil.graph.GraphEditor;
import dev.aika.guil.graph.GraphPaintContext;
import dev.aika.guil.graph.GraphTheme;
import dev.aika.guil.graph.NodeType;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiTheme;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TerminalGraphThemeTest {
    private record Fill(UiRect bounds, int color) {}
    private record Stroke(double width, int color) {}

    private final GraphTheme theme = TerminalGraphTheme.create();
    private final List<Fill> fills = new ArrayList<>();
    private final List<Stroke> strokes = new ArrayList<>();
    private final PaintCanvas canvas = new PaintCanvas() {
        public void fillRect(int l, int t, int r, int b, int color) {
            fills.add(new Fill(new UiRect(l, t, r, b), color));
        }
        public void strokePolyline(double[] xy, int count, double width, int color) {
            assertEquals(4, count);
            assertEquals(xy[1], xy[3]);
            assertEquals(xy[2], xy[4]);
            assertEquals(xy[5], xy[7]);
            strokes.add(new Stroke(width, color));
        }
        public void drawText(String text, int x, int y, int color, boolean shadow) {}
        public void pushClip(int l, int t, int r, int b) {}
        public void popClip() {}
    };

    @Test
    void focusedGraphToggleOnlyDrawsDotsForVisibleFocus() {
        var graph = new Graph();
        var node = graph.node(graph.add(NodeType.builder("Source").build(), 0, 0));
        var bounds = new UiRect(0, 0, 22, 22);
        for (boolean visible : List.of(false, true)) {
            fills.clear();
            var ctx = new GraphPaintContext(canvas, bounds, bounds, false, true, false, false,
                0, 0, 0, TerminalTheme.INSTANCE, 1, visible);
            theme.togglePainter().paint(ctx, node, false);
            assertEquals(visible, fills.contains(new Fill(new UiRect(5, 5, 6, 6), TerminalDraw.BLUE)));
        }
    }

    @Test
    void clippedGridStaysAlignedToTheWorldAtFractionalZoom() {
        var bounds = new UiRect(10, 20, 220, 140);
        var visible = new UiRect(32, 33, 147, 120);
        var ctx = new GraphPaintContext(canvas, bounds, visible, false, false, false, false,
            0, 0, 0, UiTheme.DEFAULT, 1, false);
        theme.canvasPainter().paint(ctx, new GraphTheme.Viewport(-7.25, 9, 1.2));
        assertEquals(new Fill(visible, TerminalDraw.DARK), fills.get(0));
        var lines = fills.stream().skip(1).map(Fill::bounds).toList();
        assertTrue(lines.stream().allMatch(r -> r.equals(r.intersect(visible))));
        assertEquals(List.of(32, 60, 89, 118), lines.stream().filter(r -> r.width() == 1).map(UiRect::left).toList());
        assertEquals(List.of(58, 87, 115), lines.stream().filter(r -> r.height() == 1).map(UiRect::top).toList());

        var initial = List.copyOf(fills);
        fills.clear();
        // Translating by one major grid interval must also preserve the line colors.
        double period = 4 * 24 * 1.2;
        theme.canvasPainter().paint(ctx, new GraphTheme.Viewport(-7.25 - period, 9 + period, 1.2));
        assertEquals(initial, fills);
    }

    @Test
    void connectingFillsTypedSocketsAndDrawsAnOutlinedWireWithoutReplacingIcons() {
        var graph = new Graph();
        var port = new NodeType.PortType("value", 0xFFE56952);
        var icons = new ArrayList<String>();
        var custom = new NodeType.PortType("custom", 0xFF63D471, ctx -> icons.add("port"));
        long a = graph.add(NodeType.builder("Source").icon(ctx -> icons.add("node"))
            .output("out", port).output("icon", custom).build(), 8, 8);
        long b = graph.add(NodeType.builder("Target").input("in", port).build(), 300, 64);
        var editor = GraphEditor.builder(graph).theme(theme).build();
        try (var ui = new UiRuntime(editor, () -> text -> new Size(6 * text.length(), 9), 540, 180)) {
            ui.render(canvas);
            assertEquals(List.of("node", "port"), icons);
            assertEquals(2, fills.stream().filter(f -> f.color() == port.color()).count());
            assertEquals(2, emptySockets());
            assertTrue(strokes.isEmpty());

            fills.clear();
            assertTrue(graph.connect(graph.node(a).port("out"), graph.node(b).port("in")));
            ui.render(canvas);
            assertEquals(0, emptySockets());
            assertEquals(2, fills.stream().filter(f -> f.color() == port.color()).count());
            assertEquals(List.of(new Stroke(4, theme.wire().outlineColor()), new Stroke(2, port.color())), strokes);
        }
    }

    private long emptySockets() {
        return fills.stream().filter(f -> f.color() == TerminalDraw.DARK
            && f.bounds().width() == 4 && f.bounds().height() == 4).count();
    }

    @Test
    void darkGraphThemePaintsDeepGridAndDarkNodeCards() {
        var darkTheme = TerminalGraphTheme.dark();
        var graph = new Graph();
        var port = new NodeType.PortType("value", 0xFFE56952);
        graph.add(NodeType.builder("Source").output("out", port).build(), 8, 8);
        var editor = GraphEditor.builder(graph).theme(darkTheme).build();
        try (var ui = new UiRuntime(editor, () -> text -> new Size(6 * text.length(), 9), 260, 140)) {
            ui.theme(TerminalTheme.DARK);
            ui.render(canvas);
            assertEquals(new Fill(new UiRect(0, 0, 260, 140), 0xFF181A26), fills.get(0));
            assertTrue(fills.stream().anyMatch(f -> f.color() == TerminalDraw.DARK_PALETTE.face()));
            assertTrue(fills.stream().anyMatch(f -> f.color() == TerminalDraw.DARK_PALETTE.track()
                && f.bounds().width() == 4 && f.bounds().height() == 4));
        }
    }
}
