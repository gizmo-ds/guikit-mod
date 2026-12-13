package dev.aika.guil.guikit.widget;

import dev.aika.guil.Size;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.TextMeasurer;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiHost;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerHeadTest {
    private long time;

    @Test
    void rotationUsesFrameTimeAndTrackingRespectsTheViewportOffset() {
        var head = new PlayerHead(48, (context, projection, yaw, pitch, hat) -> assertFalse(hat))
            .hat(false).yaw(30).autoRotate(42);
        var host = new UiHost() {
            public TextMeasurer textMeasurer() { return text -> new Size(0, 8); }
            public long nanoTime() { return time; }
        };
        var canvas = new PaintCanvas() {
            public void fillRect(int left, int top, int right, int bottom, int color) { }
            public void drawText(String text, int x, int y, int color, boolean shadow) { }
            public void pushClip(int left, int top, int right, int bottom) { }
            public void popClip() { }
        };
        try (var ui = new UiRuntime(scope -> Ui.column(head.node()), host, 10, 20, 96, 96)) {
            ui.render(canvas);
            time += 500_000_000;
            ui.render(canvas);
            assertEquals(51, head.yaw());
            head.followMouse(true);
            ui.render(canvas, 82, 44);
            assertEquals(45, head.yaw(), 1e-6);
            assertEquals(0, head.pitch(), 1e-6);
            ui.render(canvas, 34, 92);
            time += 500_000_000;
            ui.render(canvas);
            assertEquals(0, head.yaw(), 1e-6);
            assertEquals(45, head.pitch(), 1e-6);
        }
    }

    @Test
    void draggingUsesLocalCoordinatesAndOtherModesReleaseTheButton() {
        var head = new PlayerHead(40, (context, projection, yaw, pitch, hat) -> fail("Unexpected paint"))
            .yaw(10).pitch(20).draggable(true);
        try (var ui = new UiRuntime(scope -> Ui.column(head.node()), () -> text -> new Size(0, 8), 80, 80)) {
            assertFalse(ui.mouseDown(10, 10, 1));
            assertTrue(ui.mouseDown(10, 10, 0));
            assertTrue(ui.mouseDrag(30, 90, 0, 20, 80));
            assertTrue(ui.mouseUp(30, 90, 0));
            assertEquals(100, head.yaw());
            assertEquals(90, head.pitch());
            head.autoRotate(-30);
            assertFalse(ui.mouseDown(10, 10, 0));
            head.draggable(true).followMouse(true);
            assertFalse(ui.mouseDown(10, 10, 0));
        }
    }
}
