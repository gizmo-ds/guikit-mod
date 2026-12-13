package dev.aika.guil.guikit.screen;

//? if >=1.21.11 {
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
//?}
import dev.aika.guil.guikit.internal.MinecraftCanvas;
import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.UiKey;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiTheme;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
//import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.Minecraft;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Mounts a GUIL element tree and forwards Minecraft input and frame events to it.
 *
 * <p>Input arguments are the platform-native values from vanilla events; they are normalized to
 * GUIL's 0 = primary, 1 = secondary, 2 = middle button and layout-aware shortcuts before dispatch.</p>
 */
public final class MinecraftUi implements AutoCloseable {
    private final Minecraft minecraft;
    private final UiTheme theme;
    private final CodePointInput codePointInput = new CodePointInput();
    private final RenderQuality quality;
    //? if <1.21.11 {
    //private final LegacyCursor cursor = new LegacyCursor();
    //?}
    private UiRuntime runtime;

    public MinecraftUi(Minecraft minecraft, UiTheme theme) {
        this(minecraft, theme, RenderQuality.NONE);
    }

    public MinecraftUi(Minecraft minecraft, UiTheme theme, RenderQuality quality) {
        this.quality = Objects.requireNonNull(quality);
        this.minecraft = Objects.requireNonNull(minecraft, "minecraft");
        this.theme = Objects.requireNonNull(theme, "theme");
    }

    /** Mounts the content once, then reuses the tree and only resizes it on later calls. */
    public void init(Supplier<? extends Element> content, int width, int height) {
        Objects.requireNonNull(content, "content");
        UiRuntime current = this.runtime;
        if (current == null) {
            Element root = Objects.requireNonNull(content.get(), "content must not return null");
            var host = new MinecraftUiHost(this.minecraft, this.theme);
            this.runtime = new UiRuntime(root, host, width, height);
            this.codePointInput.clear();
        } else {
            current.resize(width, height);
            current.invalidateTextMetrics();
        }
    }

    public UiRuntime runtime() {
        return this.runtime;
    }

    //? if >=26.1 {
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    //?} else {
    //public void render(GuiGraphics graphics, int mouseX, int mouseY) {
    //?}
        this.render(graphics, mouseX, mouseY, null);
    }

    //? if >=26.1 {
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Runnable paintBehindOverlays) {
    //?} else {
    //public void render(GuiGraphics graphics, int mouseX, int mouseY, Runnable paintBehindOverlays) {
    //?}
        UiRuntime current = this.runtime;
        if (current == null) return;
        var canvas = new MinecraftCanvas(graphics, this.minecraft.font);
        canvas.quality(quality);
        if (!current.theme().textShadow()) canvas.textOffsetY(1);
        current.render(canvas, mouseX, mouseY, paintBehindOverlays);
        PointerCursor pointer = PointerCursor.at(current, mouseX, mouseY);
        //? if >=1.21.11 {
        switch (pointer) {
            case HAND -> graphics.requestCursor(CursorTypes.POINTING_HAND);
            case MOVE -> graphics.requestCursor(CursorTypes.RESIZE_ALL == CursorType.DEFAULT
                ? CursorTypes.POINTING_HAND : CursorTypes.RESIZE_ALL);
            case RESIZE_EW -> graphics.requestCursor(CursorTypes.RESIZE_EW == CursorType.DEFAULT
                ? CursorTypes.POINTING_HAND : CursorTypes.RESIZE_EW);
            case RESIZE_NS -> graphics.requestCursor(CursorTypes.RESIZE_NS == CursorType.DEFAULT
                ? CursorTypes.POINTING_HAND : CursorTypes.RESIZE_NS);
            case TEXT -> graphics.requestCursor(CursorTypes.IBEAM);
            case DISABLED -> graphics.requestCursor(CursorTypes.NOT_ALLOWED);
            case DEFAULT -> {} // Leave other widgets' cursor requests intact.
        }
        //?} else {
        //this.cursor.update(this.minecraft.getWindow().getWindow(), pointer);
        //?}
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        UiRuntime current = this.runtime;
        return current != null && current.mouseDown(mouseX, mouseY, MinecraftInput.mapMouseButton(button));
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        UiRuntime current = this.runtime;
        return current != null && current.mouseUp(mouseX, mouseY, MinecraftInput.mapMouseButton(button));
    }

    public boolean mouseMoved(double mouseX, double mouseY) {
        UiRuntime current = this.runtime;
        return current != null && current.mouseMove(mouseX, mouseY);
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        UiRuntime current = this.runtime;
        return current != null && current.mouseDrag(mouseX, mouseY, MinecraftInput.mapMouseButton(button), dragX, dragY);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return this.mouseScrolled(mouseX, mouseY, 0.0, delta);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        UiRuntime current = this.runtime;
        return current != null && current.mouseScroll(mouseX, mouseY, scrollX, scrollY);
    }

    /** Uses the same value as the physical and shortcut key, for platforms without separate key codes. */
    public boolean keyPressed(int key, int modifiers) {
        return this.keyPressed(key, key, modifiers);
    }

    /**
     * @param key         platform key code (GLFW key on 1.21.x, SDL scancode on 26.3+)
     * @param shortcutKey layout-aware key code used for A/C/V/X shortcuts on 26.3+
     */
    public boolean keyPressed(int key, int shortcutKey, int modifiers) {
        UiRuntime current = this.runtime;
        if (current == null) {
            return false;
        }
        UiKey mapped = MinecraftInput.mapKey(key, shortcutKey);
        if (mapped != null) {
            if (current.keyDown(mapped, MinecraftInput.mapModifiers(modifiers))) return true;
            if (mapped == UiKey.ESCAPE) {
                return false;
            }
        }
        return capturesUnhandledKeys(current);
    }

    /** Accepts one UTF-16 code unit; surrogate pairs are assembled by {@link CodePointInput}. */
    public boolean charTyped(char character) {
        UiRuntime current = this.runtime;
        if (current == null) {
            return false;
        }
        int codePoint = this.codePointInput.feed(character);
        if (codePoint < 0) {
            if (capturesUnhandledKeys(current)) {
                return true;
            }
            this.codePointInput.clear();
            return false;
        }
        return current.charTyped(codePoint);
    }

    /** Accepts one complete Unicode code point, as produced by 1.21.11+ character events. */
    public boolean charTyped(int codePoint) {
        UiRuntime current = this.runtime;
        if (current == null) {
            return false;
        }
        this.codePointInput.clear();
        return current.charTyped(codePoint);
    }

    @Override
    public void close() {
        UiRuntime current = this.runtime;
        this.runtime = null;
        try {
            if (current != null) {
                current.close();
            }
        } finally {
            this.codePointInput.clear();
            //? if <1.21.11 {
            //this.cursor.close(this.minecraft.getWindow().getWindow());
            //?}
        }
    }

    private static boolean capturesUnhandledKeys(UiRuntime current) {
        return current.capturesKeyboard() || current.capturesTextInput();
    }
}
