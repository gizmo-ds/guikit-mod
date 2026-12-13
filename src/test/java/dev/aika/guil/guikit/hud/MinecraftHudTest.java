package dev.aika.guil.guikit.hud;

import dev.aika.guil.Size;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.PaintCanvas;
import dev.aika.guil.ui.State;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiTheme;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinecraftHudTest {
    private final List<String> painted = new ArrayList<>();
    private final PaintCanvas canvas = new PaintCanvas() {
        public void fillRect(int left, int top, int right, int bottom, int color) { }
        public void drawText(String text, int x, int y, int color, boolean shadow) { painted.add(text); }
        public void pushClip(int left, int top, int right, int bottom) { }
        public void popClip() { }
    };

    private void frame(int width) {
        painted.clear();
        MinecraftHud.renderAll(canvas, width, 100, theme -> () -> text -> new Size(text.length(), 8));
    }

    private static class Counter extends MinecraftHud {
        final String name;
        State<Integer> frames;
        boolean visible = true;
        int disposed;
        Runnable onDispose = () -> { };

        Counter(String name) { this.name = name; }

        @Override protected UiTheme theme() { return UiTheme.DEFAULT; }
        @Override protected boolean isVisible() { return visible; }
        @Override protected void update() { frames.set(frames.get() + 1); }

        @Override
        protected Element createContent() {
            return scope -> {
                frames = scope.state(0);
                scope.onDispose(() -> disposed++);
                scope.onDispose(onDispose);
                return Ui.text(frames, n -> name + n);
            };
        }
    }

    @Test
    void hiddenFramesSkipMountAndUpdatesWhileResizingPreservesState() {
        try (var hud = new Counter("a")) {
            hud.register();
            hud.register();
            hud.visible = false;
            frame(120);
            assertNull(hud.runtime());
            hud.visible = true;
            frame(120);
            assertEquals(List.of("a1"), painted);
            var mounted = hud.runtime();
            hud.visible = false;
            frame(150);
            assertTrue(painted.isEmpty());
            hud.visible = true;
            frame(150);
            assertSame(mounted, hud.runtime());
            assertEquals(150, mounted.viewport().width());
            assertEquals(List.of("a2"), painted);
        }
    }

    @Test
    void resourceReloadRemeasuresStaticTextWithoutReplacingTheTree() {
        int[] textWidth = {16};
        try (var hud = new Counter("label") {
            @Override protected Element createContent() {
                return scope -> Ui.row(Ui.text(name)).style(s -> s.fill());
            }
            @Override protected void update() { }
        }) {
            hud.register();
            MinecraftHud.renderAll(canvas, 100, 100, theme -> () -> text -> new Size(textWidth[0], 8));
            var label = hud.runtime().root().children().get(0);
            assertEquals(16, label.bounds().width());
            textWidth[0] = 32;
            MinecraftHud.invalidateTextMetrics();
            frame(100);
            assertEquals(32, label.bounds().width());
        }
    }

    @Test
    void levelChangeDisposesTreesButPreservesRegistrationOrder() {
        try (var a = new Counter("a"); var b = new Counter("b")) {
            a.register();
            b.register();
            frame(100);
            MinecraftHud.reset();
            MinecraftHud.reset();
            assertEquals(1, a.disposed);
            assertEquals(1, b.disposed);
            assertNull(a.runtime());
            frame(100);
            assertEquals(List.of("a1", "b1"), painted);
        }
        assertFalse(MinecraftHud.hasLayers());
    }

    @Test
    void resetDisposesEveryLayerBeforeRethrowingTheFirstFailure() {
        var first = new IllegalStateException("first");
        var second = new AssertionError("second");
        try (var a = new Counter("a"); var b = new Counter("b"); var c = new Counter("c")) {
            a.onDispose = () -> { throw first; };
            b.onDispose = () -> { throw second; };
            a.register();
            b.register();
            c.register();
            frame(100);

            assertSame(first, assertThrows(IllegalStateException.class, MinecraftHud::reset));
            assertEquals(List.of(second), List.of(first.getSuppressed()));
            assertEquals(1, a.disposed);
            assertEquals(1, b.disposed);
            assertEquals(1, c.disposed);
            a.onDispose = b.onDispose = () -> { };
            frame(100);
            assertEquals(List.of("a1", "b1", "c1"), painted);
        }
    }

    @Test
    void closeDuringUpdateSkipsPaintingAndDoesNotSkipTheNextLayer() {
        try (var first = new Counter("first") {
            @Override protected void update() { close(); }
        }; var next = new Counter("next")) {
            first.register();
            next.register();
            frame(100);
            frame(100);
            assertEquals(List.of("next2"), painted);
            assertEquals(1, first.disposed);
        }
    }
}
