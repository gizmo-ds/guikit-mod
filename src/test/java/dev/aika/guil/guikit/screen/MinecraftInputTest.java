package dev.aika.guil.guikit.screen;

import dev.aika.guil.ui.KeyModifiers;
import dev.aika.guil.ui.UiKey;
import org.junit.jupiter.api.Test;

import static com.mojang.blaze3d.platform.InputConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MinecraftInputTest {
    @Test
    void normalizesNativePointerButtons() {
        assertEquals(0, MinecraftInput.mapMouseButton(MOUSE_BUTTON_LEFT));
        assertEquals(1, MinecraftInput.mapMouseButton(MOUSE_BUTTON_RIGHT));
        assertEquals(2, MinecraftInput.mapMouseButton(MOUSE_BUTTON_MIDDLE));
    }

    @Test
    void usesTheLayoutForShortcutsAndPhysicalKeysForNavigation() {
        //? if >=26.3 {
        assertEquals(UiKey.C, MinecraftInput.mapKey(KEY_A, KEYCODE_C));
        //?} else {
        //assertEquals(UiKey.C, MinecraftInput.mapKey(KEY_C, KEY_C));
        //?}
        assertEquals(UiKey.ESCAPE, MinecraftInput.mapKey(KEY_ESCAPE, 0));
        assertEquals(KeyModifiers.CONTROL, MinecraftInput.mapModifiers(MOD_CONTROL));
    }
}
