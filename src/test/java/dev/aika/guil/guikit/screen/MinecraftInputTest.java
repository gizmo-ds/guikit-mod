package dev.aika.guil.guikit.screen;

import dev.aika.guil.ui.KeyModifiers;
import dev.aika.guil.ui.UiKey;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MinecraftInputTest {
    // Use native event values so the tests also run without a Minecraft client on the test classpath.
    @Test
    void normalizesNativePointerButtons() {
        //? if >=26.3 {
        assertEquals(0, MinecraftInput.mapMouseButton(1)); // SDL left
        assertEquals(1, MinecraftInput.mapMouseButton(3)); // SDL right
        //?} else {
        /*assertEquals(0, MinecraftInput.mapMouseButton(0)); // GLFW left
        assertEquals(1, MinecraftInput.mapMouseButton(1)); // GLFW right
        *///?}
        assertEquals(2, MinecraftInput.mapMouseButton(2));
    }

    @Test
    void usesTheLayoutForShortcutsAndPhysicalKeysForNavigation() {
        //? if >=26.3 {
        assertEquals(UiKey.C, MinecraftInput.mapKey(4, 'c')); // SDL scancode A, layout C
        assertEquals(UiKey.ESCAPE, MinecraftInput.mapKey(41, 27));
        assertEquals(KeyModifiers.CONTROL, MinecraftInput.mapModifiers(0x40)); // left Ctrl
        assertEquals(KeyModifiers.CONTROL, MinecraftInput.mapModifiers(0x80)); // right Ctrl
        //?} else {
        /*assertEquals(UiKey.C, MinecraftInput.mapKey('C', 'C'));
        assertEquals(UiKey.ESCAPE, MinecraftInput.mapKey(256, 0));
        assertEquals(KeyModifiers.CONTROL, MinecraftInput.mapModifiers(2));
        *///?}
    }
}
