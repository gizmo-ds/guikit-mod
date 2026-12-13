package dev.aika.guil.guikit.hud;

import dev.aika.guil.Size;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiTheme;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldHudTest {
    private UiNode marker;
    private ScreenPoint point;
    private double scale = 0.5;
    private int paints;

    private final WorldHud hud = new WorldHud() {

        @Override protected UiTheme theme() { return UiTheme.DEFAULT; }

        @Override
        protected Element createContent() {
            return scope -> {
                marker = Ui.custom(context -> paints++).style(s -> s.absolute().right(5).bottom(8).size(24, 12));
                return Ui.column(marker).style(s -> s.fill());
            };
        }

        @Override protected void update() { place(marker, point, scale); }
    };

    private void frame(int width) {
        var canvas = new PaintCanvas() {
            public boolean supportsTransforms() { return true; }
            public void fillRect(int left, int top, int right, int bottom, int color) { }
            public void drawText(String text, int x, int y, int color, boolean shadow) { }
            public void pushClip(int left, int top, int right, int bottom) { }
            public void popClip() { }
        };
        MinecraftHud.renderAll(canvas, width, 100, theme -> () -> text -> new Size(text.length(), 8));
    }

    @Test
    void bottomCenterStaysAnchoredAcrossResizeAndContentChanges() {
        try (hud) {
            hud.register();
            point = new ScreenPoint(60, 40, 10);
            frame(120);
            assertEquals(new UiRect(54, 34, 66, 40), marker.visibleBounds());
            marker.style(s -> s.size(40, 16));
            frame(240);
            assertEquals(new UiRect(50, 32, 70, 40), marker.visibleBounds());
        }
    }

    @Test
    void changingScaleKeepsTheBottomCenterAtTheProjectedPoint() {
        try (hud) {
            hud.register();
            point = new ScreenPoint(60, 40, 10);
            scale = 1;
            frame(120);
            assertEquals(new UiRect(48, 28, 72, 40), marker.visibleBounds());
            scale = 0.75;
            frame(120);
            assertEquals(new UiRect(51, 31, 69, 40), marker.visibleBounds());
            scale = 1.5;
            frame(120);
            assertEquals(new UiRect(42, 22, 78, 40), marker.visibleBounds());
        }
    }

    @Test
    void hiddenMarkersSkipPaintingAndCanReappearWithoutRemounting() {
        try (hud) {
            hud.register();
            assertTrue(MinecraftHud.hasWorldLayers());
            frame(120);
            assertEquals(0, paints);
            var original = marker;
            point = new ScreenPoint(2, 40, 10);
            frame(120);
            assertEquals(new UiRect(0, 34, 8, 40), marker.visibleBounds());
            point = null;
            frame(120);
            assertEquals(1, paints);
            assertSame(original, marker);
        }
        assertFalse(MinecraftHud.hasWorldLayers());
    }
}
