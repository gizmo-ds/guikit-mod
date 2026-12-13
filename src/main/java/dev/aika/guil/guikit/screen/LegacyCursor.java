//? if <1.21.11 {
/*package dev.aika.guil.guikit.screen;

import org.lwjgl.glfw.GLFW;

// Older clients have no per-frame cursor requests. Own native handles only while mounted.
final class LegacyCursor {
    private static final long UNAVAILABLE = -1;
    private final long[] handles = new long[PointerCursor.values().length];
    private long current;

    private long handle(PointerCursor cursor, int shape) {
        int index = cursor.ordinal();
        if (handles[index] == 0) {
            long created = GLFW.glfwCreateStandardCursor(shape);
            handles[index] = created == 0 ? UNAVAILABLE : created;
        }
        return handles[index] == UNAVAILABLE ? 0 : handles[index];
    }

    void update(long window, PointerCursor cursor) {
        long next = switch (cursor) {
            case TEXT -> handle(cursor, GLFW.GLFW_IBEAM_CURSOR);
            case HAND, MOVE -> handle(PointerCursor.HAND, GLFW.GLFW_HAND_CURSOR);
            case RESIZE_EW, RESIZE_NS -> {
                long resize = handle(cursor, cursor == PointerCursor.RESIZE_EW
                    ? GLFW.GLFW_HRESIZE_CURSOR : GLFW.GLFW_VRESIZE_CURSOR);
                yield resize != 0 ? resize : handle(PointerCursor.HAND, GLFW.GLFW_HAND_CURSOR);
            }
            case DEFAULT, DISABLED -> 0;
        };
        if (next != current) {
            GLFW.glfwSetCursor(window, next);
            current = next;
        }
    }

    void close(long window) {
        update(window, PointerCursor.DEFAULT);
        for (int i = 0; i < handles.length; i++) {
            if (handles[i] != 0 && handles[i] != UNAVAILABLE) GLFW.glfwDestroyCursor(handles[i]);
            handles[i] = 0;
        }
    }
}
*///?}
