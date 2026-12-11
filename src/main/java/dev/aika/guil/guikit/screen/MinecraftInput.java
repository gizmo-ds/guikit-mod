package dev.aika.guil.guikit.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.aika.guil.ui.KeyModifiers;
import dev.aika.guil.ui.UiKey;
//? if <26.3 {
//import org.lwjgl.glfw.GLFW;
//?}

/** Translates platform input values into GUIL's normalized keys, modifiers and mouse buttons. */
final class MinecraftInput {
    private MinecraftInput() {
    }

    /** Keys shared by every supported version use the common {@code InputConstants.KEY_*} map. */
    static UiKey mapKey(int key, int shortcutKey) {
        UiKey mapped = switch (key) {
            case InputConstants.KEY_TAB -> UiKey.TAB;
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> UiKey.ENTER;
            case InputConstants.KEY_SPACE -> UiKey.SPACE;
            case InputConstants.KEY_ESCAPE -> UiKey.ESCAPE;
            case InputConstants.KEY_BACKSPACE -> UiKey.BACKSPACE;
            case InputConstants.KEY_DELETE -> UiKey.DELETE;
            case InputConstants.KEY_LEFT -> UiKey.LEFT;
            case InputConstants.KEY_RIGHT -> UiKey.RIGHT;
            case InputConstants.KEY_UP -> UiKey.UP;
            case InputConstants.KEY_DOWN -> UiKey.DOWN;
            case InputConstants.KEY_HOME -> UiKey.HOME;
            case InputConstants.KEY_END -> UiKey.END;
            case InputConstants.KEY_PAGEUP -> UiKey.PAGE_UP;
            case InputConstants.KEY_PAGEDOWN -> UiKey.PAGE_DOWN;
            default -> null;
        };
        if (mapped != null) {
            return mapped;
        }
        //? if >=26.3 {
        // 26.3 reports SDL scancodes in key(); letters must follow the layout-aware shortcut key.
        return switch (shortcutKey) {
            case InputConstants.KEYCODE_A -> UiKey.A;
            case InputConstants.KEYCODE_C -> UiKey.C;
            case InputConstants.KEYCODE_V -> UiKey.V;
            case InputConstants.KEYCODE_X -> UiKey.X;
            default -> null;
        };
        //?} else {
        /*return switch (key) {
            case InputConstants.KEY_A -> UiKey.A;
            case InputConstants.KEY_C -> UiKey.C;
            case InputConstants.KEY_V -> UiKey.V;
            case InputConstants.KEY_X -> UiKey.X;
            default -> null;
        };
        *///?}
    }

    static int mapModifiers(int modifiers) {
        int mapped = 0;
        //? if >=26.3 {
        if ((modifiers & InputConstants.MOD_SHIFT) != 0) {
            mapped |= KeyModifiers.SHIFT;
        }
        if ((modifiers & InputConstants.MOD_CONTROL) != 0) {
            mapped |= KeyModifiers.CONTROL;
        }
        if ((modifiers & InputConstants.MOD_ALT) != 0) {
            mapped |= KeyModifiers.ALT;
        }
        if ((modifiers & InputConstants.MOD_SUPER) != 0) {
            mapped |= KeyModifiers.META;
        }
        //?} else {
        /*if ((modifiers & GLFW.GLFW_MOD_SHIFT) != 0) {
            mapped |= KeyModifiers.SHIFT;
        }
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            mapped |= KeyModifiers.CONTROL;
        }
        if ((modifiers & GLFW.GLFW_MOD_ALT) != 0) {
            mapped |= KeyModifiers.ALT;
        }
        if ((modifiers & GLFW.GLFW_MOD_SUPER) != 0) {
            mapped |= KeyModifiers.META;
        }
        *///?}
        return mapped;
    }

    /** 26.3 uses SDL button numbers (1 = left, 2 = middle, 3 = right); older versions are GLFW-style. */
    static int mapMouseButton(int button) {
        //? if >=26.3 {
        return switch (button) {
            case InputConstants.MOUSE_BUTTON_LEFT -> 0;
            case InputConstants.MOUSE_BUTTON_RIGHT -> 1;
            case InputConstants.MOUSE_BUTTON_MIDDLE -> 2;
            default -> button > 0 ? button - 1 : button;
        };
        //?} else {
        //return button;
        //?}
    }
}
