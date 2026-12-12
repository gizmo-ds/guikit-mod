package dev.aika.guil.guikit.screen;

import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.guikit.theme.VanillaTheme;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiTheme;
//? if <26.1 {
//import net.minecraft.client.gui.GuiGraphics;
//?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.11 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;

/**
 * Base screen that mounts a GUIL tree and keeps it across resizes.
 * Vanilla's ESC handling stays active whenever the UI does not consume the key.
 */
public abstract class MinecraftScreen extends Screen {
    private MinecraftUi ui;

    protected MinecraftScreen(Component title) {
        super(title);
    }

    /** Builds the content on the initial mount; resizes reuse the mounted tree. */
    protected abstract Element createContent(int width, int height);

    /** Filtering for bounded direct children of the viewport. */
    protected RenderQuality renderQuality() { return RenderQuality.NONE; }

    protected UiTheme theme() {
        return VanillaTheme.INSTANCE;
    }

    protected final MinecraftUi ui() {
        return this.ui;
    }

    protected final UiRuntime runtime() {
        return this.ui == null ? null : this.ui.runtime();
    }

    @Override
    protected void init() {
        if (this.ui == null) {
            this.ui = new MinecraftUi(this.minecraft, this.theme(), renderQuality());
        }
        this.ui.init(() -> this.createContent(this.width, this.height), this.width, this.height);
    }

    //? if <1.21.1 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.ui != null) {
            this.ui.render(graphics, mouseX, mouseY);
        }
    }
    *///?} else if <26.1 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.ui != null) {
            this.ui.render(graphics, mouseX, mouseY);
        }
    }
    *///?} else {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        if (this.ui != null) {
            this.ui.render(graphics, mouseX, mouseY);
        }
    }
    //?}

    //? if <1.21.11 {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return (this.ui != null && this.ui.mouseClicked(mouseX, mouseY, button))
                || super.mouseClicked(mouseX, mouseY, button);
    }
    *///?} else {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return (this.ui != null && this.ui.mouseClicked(event.x(), event.y(), event.button()))
                || super.mouseClicked(event, doubleClick);
    }
    //?}

    //? if <1.21.11 {
    /*@Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return (this.ui != null && this.ui.mouseReleased(mouseX, mouseY, button))
                || super.mouseReleased(mouseX, mouseY, button);
    }
    *///?} else {
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return (this.ui != null && this.ui.mouseReleased(event.x(), event.y(), event.button()))
                || super.mouseReleased(event);
    }
    //?}

    //? if <1.21.11 {
    /*@Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return (this.ui != null && this.ui.mouseDragged(mouseX, mouseY, button, dragX, dragY))
                || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }
    *///?} else {
    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return (this.ui != null && this.ui.mouseDragged(event.x(), event.y(), event.button(), dragX, dragY))
                || super.mouseDragged(event, dragX, dragY);
    }
    //?}

    //? if <1.21.1 {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return (this.ui != null && this.ui.mouseScrolled(mouseX, mouseY, delta))
                || super.mouseScrolled(mouseX, mouseY, delta);
    }
    *///?} else {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return (this.ui != null && this.ui.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
                || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
    //?}

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (this.ui == null || !this.ui.mouseMoved(mouseX, mouseY)) {
            super.mouseMoved(mouseX, mouseY);
        }
    }

    //? if <1.21.11 {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return (this.ui != null && this.ui.keyPressed(keyCode, modifiers))
                || super.keyPressed(keyCode, scanCode, modifiers);
    }
    *///?} else if <26.3 {
    /*@Override
    public boolean keyPressed(KeyEvent event) {
        return (this.ui != null && this.ui.keyPressed(event.key(), event.modifiers()))
                || super.keyPressed(event);
    }
    *///?} else {
    @Override
    public boolean keyPressed(KeyEvent event) {
        return (this.ui != null && this.ui.keyPressed(event.key(), event.shortcutKey(), event.modifiers()))
                || super.keyPressed(event);
    }
    //?}

    //? if <1.21.11 {
    /*@Override
    public boolean charTyped(char character, int modifiers) {
        return (this.ui != null && this.ui.charTyped(character))
                || super.charTyped(character, modifiers);
    }
    *///?} else {
    @Override
    public boolean charTyped(CharacterEvent event) {
        return (this.ui != null && this.ui.charTyped(event.codepoint()))
                || super.charTyped(event);
    }
    //?}

    @Override
    public void removed() {
        MinecraftUi previous = this.ui;
        this.ui = null;
        try {
            if (previous != null) previous.close();
        } finally {
            super.removed();
        }
    }
}
