package dev.aika.guil.guikit.theme;

import dev.aika.guil.Size;
import dev.aika.guil.graph.Graph;
import dev.aika.guil.graph.GraphEditor;
import dev.aika.guil.graph.NodeType;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VanillaGraphThemeTest {
    @Test
    void themedSocketsAndOutlinedWiresFollowTheGraph() {
        var graph = new Graph();
        var port = new NodeType.PortType("number", 0xFFFF5050);
        long a = graph.add(NodeType.builder("Source").output("out", port).build(), 8, 8);
        long b = graph.add(NodeType.builder("Target").input("in", port).build(), 300, 64);
        var out = graph.node(a).port("out");
        var in = graph.node(b).port("in");
        // Replace only the native texture pass so the test also runs without a Minecraft client.
        var theme = VanillaGraphTheme.create().toBuilder().canvasPainter((ctx, view) -> {}).build();
        var editor = GraphEditor.builder(graph).theme(theme).build();
        var strokes = new ArrayList<Integer>();
        var canvas = new PaintCanvas() {
            int emptySockets;

            public void fillRect(int l, int t, int r, int b, int color) {
                if (color == theme.labelColor() && r - l == 4 && b - t == 4) emptySockets++;
            }
            public void strokePolyline(double[] xy, int count, double width, int color) {
                assertEquals(4, count);
                assertEquals(xy[1], xy[3]);
                assertEquals(xy[2], xy[4]);
                assertEquals(xy[5], xy[7]);
                strokes.add(color);
            }
            public void drawText(String text, int x, int y, int color, boolean shadow) {}
            public void pushClip(int l, int t, int r, int b) {}
            public void popClip() {}
        };
        try (var ui = new UiRuntime(editor, () -> text -> new Size(6 * text.length(), 9), 540, 180)) {
            ui.render(canvas);
            assertEquals(2, canvas.emptySockets);
            canvas.emptySockets = 0;
            assertTrue(graph.connect(out, in));
            ui.render(canvas);
            assertEquals(0, canvas.emptySockets);
            assertEquals(List.of(0xFF000000, port.color()), strokes);
        }
    }
}
