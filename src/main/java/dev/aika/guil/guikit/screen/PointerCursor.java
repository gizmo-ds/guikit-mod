package dev.aika.guil.guikit.screen;

import dev.aika.guil.ui.CursorShape;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRuntime;

/** Native cursor overrides for GUIL screen nodes. Configure on the UI thread. */
public enum PointerCursor {
    DEFAULT(CursorShape.DEFAULT), HAND(CursorShape.POINTER), TEXT(CursorShape.TEXT),
    DISABLED(CursorShape.DISABLED), MOVE(CursorShape.GRABBING),
    RESIZE_EW(CursorShape.RESIZE_EW), RESIZE_NS(CursorShape.RESIZE_NS);

    private final CursorShape shape;

    PointerCursor(CursorShape shape) {
        this.shape = shape;
    }

    /** Set the same shape for hover and an active onDrag gesture. */
    public static void set(UiNode node, PointerCursor cursor) {
        set(node, cursor, cursor);
    }

    /** The drag shape follows the node that owns the gesture, even outside its bounds. */
    public static void set(UiNode node, PointerCursor hover, PointerCursor drag) {
        node.cursor(hover.shape).dragCursor(drag.shape);
    }

    /** Restore automatic control detection. */
    public static void clear(UiNode node) {
        node.cursor(null).dragCursor(null);
    }

    static PointerCursor at(UiRuntime ui, int x, int y) {
        return switch (ui.cursorAt(x, y)) {
            case DEFAULT -> DEFAULT;
            case POINTER, GRAB -> HAND;
            case GRABBING -> MOVE;
            case TEXT -> TEXT;
            case DISABLED -> DISABLED;
            case RESIZE_EW -> RESIZE_EW;
            case RESIZE_NS -> RESIZE_NS;
        };
    }
}
