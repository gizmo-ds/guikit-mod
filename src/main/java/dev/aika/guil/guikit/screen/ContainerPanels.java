package dev.aika.guil.guikit.screen;

import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tracks panels mounted in a runtime's root tree so recipe viewers can exclude their area.
 * Only nodes that stay in the root tree count: overlay content and nodes of another runtime
 * never become part of the container, and panels that leave the tree are forgotten.
 */
final class ContainerPanels {
    private final UiRuntime runtime;
    private final List<UiNode> panels = new ArrayList<>();

    /** Binds the tracker to the tree mounted by {@code runtime}. */
    ContainerPanels(UiRuntime runtime) {
        this.runtime = Objects.requireNonNull(runtime, "runtime");
    }

    /** Registers a panel once. The node must already be mounted in the runtime's root tree. */
    void register(UiNode panel) {
        Objects.requireNonNull(panel, "panel");
        if (!isLive(panel, runtime)) {
            throw new IllegalArgumentException("Panel must be mounted in the runtime's root tree");
        }
        if (!panels.contains(panel)) panels.add(panel);
    }

    /** Stops tracking a panel. Unknown nodes are ignored. */
    void unregister(UiNode panel) {
        panels.remove(panel);
    }

    /**
     * Lays out, forgets panels that left the tree, and returns an immutable snapshot of the
     * remaining visible areas in screen coordinates. Hidden or empty panels contribute nothing.
     */
    List<UiRect> exclusions() {
        runtime.layout();
        panels.removeIf(panel -> !isLive(panel, runtime));
        return panels.stream().map(UiNode::visibleBounds).filter(bounds -> !bounds.isEmpty()).toList();
    }

    /** Hit tests the registered visible areas. The caller has already laid out. */
    boolean contains(double x, double y) {
        for (UiNode panel : panels) {
            if (isLive(panel, runtime) && panel.visibleBounds().contains(x, y)) return true;
        }
        return false;
    }

    /**
     * Whether {@code node} is mounted in {@code runtime}'s root tree, as opposed to a detached
     * tree, an overlay layer or another runtime's tree.
     */
    static boolean isLive(UiNode node, UiRuntime runtime) {
        if (node == null || runtime == null) return false;
        UiNode root = runtime.root();
        for (UiNode current = node; current != null; current = current.parent()) {
            if (current == root) return true;
        }
        return false;
    }
}
