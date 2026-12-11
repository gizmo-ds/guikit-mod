package dev.aika.guil.guikit.screen;

import dev.aika.guil.guikit.mixin.SlotAccessor;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;
import net.minecraft.world.inventory.Slot;

/** Keeps a slot's original menu coordinates across layout passes and rebindings. */
final class SlotBinding {
    private static final int SIZE = 16;
    private static final int OFFSCREEN = -10_000;
    private final Slot slot;
    private final int originalX;
    private final int originalY;
    private UiNode node;

    SlotBinding(Slot slot) {
        this.slot = slot;
        originalX = slot.x;
        originalY = slot.y;
    }

    void bind(UiNode node) {
        this.node = node;
    }

    void position(UiRuntime runtime, int left, int top) {
        if (!ContainerPanels.isLive(node, runtime)) node = null;
        UiRect bounds = node == null ? UiRect.EMPTY : node.visibleBounds();
        if (bounds.width() < SIZE || bounds.height() < SIZE) {
            move(OFFSCREEN, OFFSCREEN);
        } else {
            move(bounds.left() + (bounds.width() - SIZE) / 2 - left,
                    bounds.top() + (bounds.height() - SIZE) / 2 - top);
        }
    }

    boolean contains(double x, double y, int left, int top) {
        // Vanilla hit tests include a one-pixel rim around a slot.
        double dx = x - left - slot.x;
        double dy = y - top - slot.y;
        return node != null && (node.visibleBounds().contains(x, y)
                || (dx >= -1 && dx < SIZE + 1 && dy >= -1 && dy < SIZE + 1));
    }

    void restore() {
        move(originalX, originalY);
    }

    private void move(int x, int y) {
        SlotAccessor accessor = (SlotAccessor) slot;
        accessor.guikit$setX(x);
        accessor.guikit$setY(y);
    }
}
