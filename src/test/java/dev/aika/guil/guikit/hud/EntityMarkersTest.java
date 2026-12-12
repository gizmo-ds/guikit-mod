package dev.aika.guil.guikit.hud;

import dev.aika.guil.Size;
import dev.aika.guil.ui.TextNode;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityMarkersTest {
    private record Target(int id) { }

    private final List<Target> disposed = new ArrayList<>();
    private EntityMarkers<Target> markers;

    private UiRuntime mount() {
        return new UiRuntime(scope -> {
            markers = new EntityMarkers<>((target, local) -> {
                var frames = local.state(0);
                local.onDispose(() -> disposed.add(target));
                var text = Ui.text(frames, Object::toString);
                return new EntityHud.Marker(text, () -> frames.set(frames.get() + 1));
            });
            return markers.root;
        }, () -> text -> new Size(text.length(), 8), 100, 100);
    }

    private void frame(UiRuntime runtime, Target... targets) {
        for (var target : targets) markers.show(target, new ScreenPoint(target.id(), 50, 10), 1);
        markers.finishFrame(runtime);
    }

    private TextNode label(int index) {
        return (TextNode) markers.root.children().get(index).children().get(0);
    }

    @Test
    void eachMarkerRefreshesOnItsFirstFrameAndSurvivesReordering() {
        var first = new Target(10);
        var second = new Target(20);
        try (var runtime = mount()) {
            frame(runtime, first);
            var retained = label(0);
            assertEquals("1", retained.text());
            frame(runtime, second, first);
            assertSame(retained, label(0));
            assertEquals("2", retained.text());
            assertEquals("1", label(1).text());
            frame(runtime, second);
            assertEquals(List.of(first), disposed);
            assertEquals("2", label(0).text());
        }
        assertEquals(List.of(first, second), disposed);
    }

    @Test
    void reusedIdsCannotInheritThePreviousEntityState() {
        var original = new Target(1);
        var replacement = new Target(1);
        try (var runtime = mount()) {
            frame(runtime, original);
            var old = label(0);
            frame(runtime, replacement);
            assertSame(original, disposed.get(0));
            assertNotSame(old, label(0));
            assertEquals("1", label(0).text());
        }
        assertSame(replacement, disposed.get(1));
    }

    @Test
    void failedMarkerMountDisposesItsScopeAndCanBeRetried() {
        var target = new Target(10);
        markers = new EntityMarkers<>((entity, local) -> {
            local.onDispose(() -> disposed.add(entity));
            if (disposed.isEmpty()) throw new IllegalStateException("first mount");
            return new EntityHud.Marker(Ui.text("retry"));
        });
        try (var runtime = new UiRuntime(scope -> markers.root, () -> text -> new Size(text.length(), 8), 100, 100)) {
            assertThrows(IllegalStateException.class, () -> frame(runtime, target));
            assertEquals(List.of(target), disposed);
            assertEquals(List.of(), markers.root.children());
            frame(runtime, target);
            assertEquals("retry", label(0).text());
        }
        assertEquals(List.of(target, target), disposed);
    }

    @Test
    void losingVisibilityDisposesOnceAndReappearanceStartsFresh() {
        var target = new Target(1);
        try (var runtime = mount()) {
            frame(runtime, target);
            frame(runtime);
            frame(runtime);
            assertEquals(List.of(target), disposed);
            assertEquals(List.of(), markers.root.children());
            frame(runtime, target);
            assertEquals("1", label(0).text());
        }
        assertEquals(List.of(target, target), disposed);
    }
}
