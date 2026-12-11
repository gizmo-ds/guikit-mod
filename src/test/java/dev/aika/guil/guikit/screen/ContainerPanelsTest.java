package dev.aika.guil.guikit.screen;

import dev.aika.guil.Size;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiOverlay;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContainerPanelsTest {
    // The runtime sits at (10, 15) so screen coordinates differ from layout-local ones.
    private static UiRuntime mount(int width, int height, UiNode... children) {
        return new UiRuntime(scope -> Ui.row(children).clip().style(style -> style.size(width, height)),
                () -> text -> new Size(text.length(), 8), 10, 15, 100, 100);
    }

    private static UiNode panel() {
        return Ui.column().style(style -> style.size(25, 20).flexShrink(0));
    }

    @Test
    void registersOnceAndUnregisters() {
        UiNode panel = panel();
        try (UiRuntime runtime = mount(40, 30, panel)) {
            ContainerPanels panels = new ContainerPanels(runtime);
            panels.register(panel);
            panels.register(panel);
            assertEquals(List.of(new UiRect(10, 15, 35, 35)), panels.exclusions());

            panels.unregister(panel);
            assertEquals(List.of(), panels.exclusions());
            panels.unregister(panel); // Unregistered nodes are ignored.
            assertEquals(List.of(), panels.exclusions());
        }
    }

    @Test
    void tracksMovedAndHiddenPanels() {
        UiNode panel = panel();
        try (UiRuntime runtime = mount(40, 30, panel)) {
            ContainerPanels panels = new ContainerPanels(runtime);
            panels.register(panel);

            runtime.root().style(style -> style.padding(5));
            List<UiRect> moved = panels.exclusions();
            assertEquals(1, moved.size());
            assertEquals(15, moved.get(0).left());
            assertEquals(20, moved.get(0).top());
            assertTrue(panels.contains(20, 25));

            panel.visible(false);
            assertEquals(List.of(), panels.exclusions());
            assertFalse(panels.contains(20, 25));

            panel.visible(true);
            assertEquals(moved, panels.exclusions());
        }
    }

    @Test
    void prunesPanelsThatLeftTheTree() {
        UiNode panel = panel();
        try (UiRuntime runtime = mount(40, 30, panel)) {
            ContainerPanels panels = new ContainerPanels(runtime);
            panels.register(panel);
            assertEquals(1, panels.exclusions().size());

            runtime.root().remove(panel);
            assertEquals(List.of(), panels.exclusions());

            // Re-adding does not restore the registration; the node must be registered again.
            runtime.root().add(panel);
            assertEquals(List.of(), panels.exclusions());

            panels.register(panel);
            assertEquals(List.of(new UiRect(10, 15, 35, 35)), panels.exclusions());
        }
    }

    @Test
    void returnsAnImmutableSnapshot() {
        UiNode first = panel();
        UiNode second = panel();
        try (UiRuntime runtime = mount(60, 30, first, second)) {
            ContainerPanels panels = new ContainerPanels(runtime);
            panels.register(first);
            List<UiRect> snapshot = panels.exclusions();
            assertEquals(List.of(new UiRect(10, 15, 35, 35)), snapshot);
            assertThrows(UnsupportedOperationException.class, () -> snapshot.add(new UiRect(0, 0, 1, 1)));
            assertThrows(UnsupportedOperationException.class, () -> snapshot.remove(0));

            panels.register(second);
            assertEquals(1, snapshot.size());
            assertEquals(2, panels.exclusions().size());
        }
    }

    @Test
    void containsUsesHalfOpenBounds() {
        UiNode panel = panel();
        try (UiRuntime runtime = mount(40, 30, panel)) {
            ContainerPanels panels = new ContainerPanels(runtime);
            panels.register(panel);
            runtime.layout();

            assertTrue(panels.contains(10, 15));
            assertTrue(panels.contains(34.9, 34.9));
            assertFalse(panels.contains(35, 20));
            assertFalse(panels.contains(20, 35));
            assertFalse(panels.contains(9.9, 20));
            assertFalse(panels.contains(20, 14.9));
        }
    }

    @Test
    void ignoresEmptyAreas() {
        UiNode empty = Ui.column().style(style -> style.size(0, 0));
        try (UiRuntime runtime = mount(40, 30, empty)) {
            ContainerPanels panels = new ContainerPanels(runtime);
            panels.register(empty);
            assertEquals(List.of(), panels.exclusions());
            assertFalse(panels.contains(10, 15));
        }
    }

    @Test
    void rejectsNodesOutsideTheRootTree() {
        UiNode panel = panel();
        UiNode detached = Ui.column();
        UiNode foreign = Ui.column().style(style -> style.size(10, 10));
        try (UiRuntime runtime = mount(40, 30, panel); UiRuntime other = mount(40, 30, foreign)) {
            ContainerPanels panels = new ContainerPanels(runtime);
            assertTrue(ContainerPanels.isLive(panel, runtime));
            assertTrue(ContainerPanels.isLive(runtime.root(), runtime));
            assertFalse(ContainerPanels.isLive(detached, runtime));
            assertFalse(ContainerPanels.isLive(foreign, runtime));
            assertFalse(ContainerPanels.isLive(panel, null));
            assertFalse(ContainerPanels.isLive(null, runtime));

            assertThrows(IllegalArgumentException.class, () -> panels.register(detached));
            assertThrows(IllegalArgumentException.class, () -> panels.register(foreign));
            assertThrows(NullPointerException.class, () -> panels.register(null));

            UiOverlay overlay = runtime.showOverlay(Ui.column(), 0, 0);
            try {
                assertFalse(ContainerPanels.isLive(overlay.root(), runtime));
                assertThrows(IllegalArgumentException.class, () -> panels.register(overlay.root()));
            } finally {
                overlay.close();
            }
            assertEquals(List.of(), panels.exclusions());
        }
    }
}
