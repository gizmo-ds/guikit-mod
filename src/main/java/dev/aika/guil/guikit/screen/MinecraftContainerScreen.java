package dev.aika.guil.guikit.screen;

import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.guikit.theme.VanillaTheme;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiRect;
import dev.aika.guil.ui.UiRuntime;
import dev.aika.guil.ui.UiTheme;
//? if <26.1 {
//import net.minecraft.client.gui.GuiGraphics;
//?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=1.21.11 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** A GUIL background and overlays around vanilla's slots, carried stack and item tooltips. */
public abstract class MinecraftContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private final Map<Slot, SlotBinding> bindings = new IdentityHashMap<>();
    private MinecraftUi ui;
    private ContainerPanels panels;
    private int capturedButtons;
    private boolean suppressHover;

    protected MinecraftContainerScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    protected MinecraftContainerScreen(T menu, Inventory inventory, Component title, int imageWidth, int imageHeight) {
        //? if >=26.1 {
        super(menu, inventory, title, imageWidth, imageHeight);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.inventoryLabelY = imageHeight - 94;
        *///?}
    }

    /** Called once per mount. The root covers the whole screen, including the area outside the menu. */
    protected abstract Element createContent(int width, int height);

    /** Filtering for bounded direct children of the viewport. */
    protected RenderQuality renderQuality() { return RenderQuality.NONE; }

    protected UiTheme theme() {
        return VanillaTheme.INSTANCE;
    }

    protected final UiRuntime runtime() {
        return ui == null ? null : ui.runtime();
    }

    @Override
    protected void init() {
        super.init();
        if (ui == null) ui = new MinecraftUi(minecraft, theme(), renderQuality());
        ui.init(() -> createContent(width, height), width, height);
        if (panels == null) panels = new ContainerPanels(runtime());
    }

    /** Register after super.init(). Visible panels count as inside the container, even beyond its image. */
    protected final void registerPanel(UiNode panel) {
        if (panels == null) throw new IllegalStateException("Register panels after super.init()");
        panels.register(panel);
    }

    protected final void unregisterPanel(UiNode panel) {
        if (panels != null) panels.unregister(panel);
    }

    /** Immutable snapshot in screen coordinates for recipe viewer exclusion areas. */
    public final List<UiRect> getExclusionRects() {
        return panels == null ? List.of() : panels.exclusions();
    }

    /**
     * Center a menu slot in the visible portion of a mounted root node. Bind after super.init().
     * The slot stays offscreen while fewer than 16 × 16 pixels are visible or the node is detached.
     */
    protected final void bindSlot(Slot slot, UiNode node) {
        if (runtime() == null) throw new IllegalStateException("Bind slots after super.init()");
        if (slot == null || slot.index < 0 || slot.index >= menu.slots.size() || menu.getSlot(slot.index) != slot) {
            throw new IllegalArgumentException("Slot must belong to this menu");
        }
        if (!ContainerPanels.isLive(node, runtime())) {
            throw new IllegalArgumentException("Slot node must belong to the mounted root tree");
        }
        bindings.computeIfAbsent(slot, SlotBinding::new).bind(node);
    }

    /** Restore the coordinates the slot had before its first binding. */
    protected final void unbindSlot(Slot slot) {
        SlotBinding binding = bindings.remove(slot);
        if (binding != null) binding.restore();
    }

    private void positionSlots() {
        for (SlotBinding binding : bindings.values()) binding.position(runtime(), leftPos, topPos);
    }

    private boolean passToContainer() {
        // Vanilla looks up the clicked slot before calling hasClickedOutside.
        if (!bindings.isEmpty()) {
            runtime().layout();
            positionSlots();
        }
        return false;
    }

    @Override
    //? if <1.21.11 {
    /*protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
        if (!super.hasClickedOutside(x, y, left, top, button)) return false;
    *///?} else {
    protected boolean hasClickedOutside(double x, double y, int left, int top) {
        if (!super.hasClickedOutside(x, y, left, top)) return false;
    //?}
        if (panels == null) return true;
        runtime().layout();
        for (SlotBinding binding : bindings.values()) {
            if (binding.contains(x, y, left, top)) return false;
        }
        return !panels.contains(x, y);
    }

    //? if <26.1 {
    /*@Override
    protected final void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // The root paints the container background before vanilla renders the slots.
    }

    //? if >=1.21.1 && <1.21.11 {
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Screen.render calls this after the GUIL root. Draw it once, before the root, instead.
    }
    //?}

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <1.21.1 {
        renderBackground(graphics);
        //?} else if <1.21.11 {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        //?}
        ui.render(graphics, mouseX, mouseY, () -> {
            positionSlots();
            suppressHover = runtime().capturesPointerAt(mouseX, mouseY);
            try {
                super.render(graphics, mouseX, mouseY, partialTick);
                if (!suppressHover) renderTooltip(graphics, mouseX, mouseY);
            } finally {
                suppressHover = false;
            }
        });
    }
    *///?} else {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        ui.render(graphics, mouseX, mouseY, () -> {
            positionSlots();
            suppressHover = runtime().capturesPointerAt(mouseX, mouseY);
            try {
                super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            } finally {
                suppressHover = false;
            }
        });
    }
    //?}

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return !suppressHover && super.isHovering(x, y, width, height, mouseX, mouseY);
    }

    // A drag and release belong to the handler that took the press, even outside the window.
    private boolean press(double x, double y, int button) {
        int mask = 1 << button;
        capturedButtons &= ~mask;
        MinecraftUi current = ui;
        if (current == null || !current.mouseClicked(x, y, button)) return passToContainer();
        if (current == ui) capturedButtons |= mask;
        return true;
    }

    private boolean release(double x, double y, int button) {
        int mask = 1 << button;
        if ((capturedButtons & mask) == 0) return passToContainer();
        capturedButtons &= ~mask;
        ui.mouseReleased(x, y, button);
        return true;
    }

    private boolean drag(double x, double y, int button, double dx, double dy) {
        if ((capturedButtons & (1 << button)) == 0) return passToContainer();
        ui.mouseDragged(x, y, button, dx, dy);
        return true;
    }

    //? if <1.21.11 {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return press(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }
    *///?} else {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return press(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }
    //?}

    //? if <1.21.11 {
    /*@Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return release(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
    }
    *///?} else {
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return release(event.x(), event.y(), event.button()) || super.mouseReleased(event);
    }
    //?}

    //? if <1.21.11 {
    /*@Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return drag(mouseX, mouseY, button, dragX, dragY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }
    *///?} else {
    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return drag(event.x(), event.y(), event.button(), dragX, dragY) || super.mouseDragged(event, dragX, dragY);
    }
    //?}

    //? if <1.21.1 {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return (ui != null && ui.mouseScrolled(mouseX, mouseY, delta))
                || super.mouseScrolled(mouseX, mouseY, delta);
    }
    *///?} else {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return (ui != null && ui.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
                || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
    //?}

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (ui == null || !ui.mouseMoved(mouseX, mouseY)) {
            super.mouseMoved(mouseX, mouseY);
        }
    }

    //? if <1.21.11 {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return (ui != null && ui.keyPressed(keyCode, modifiers))
                || super.keyPressed(keyCode, scanCode, modifiers);
    }
    *///?} else if <26.3 {
    /*@Override
    public boolean keyPressed(KeyEvent event) {
        return (ui != null && ui.keyPressed(event.key(), event.modifiers()))
                || super.keyPressed(event);
    }
    *///?} else {
    @Override
    public boolean keyPressed(KeyEvent event) {
        return (ui != null && ui.keyPressed(event.key(), event.shortcutKey(), event.modifiers()))
                || super.keyPressed(event);
    }
    //?}

    //? if <1.21.11 {
    /*@Override
    public boolean charTyped(char character, int modifiers) {
        return (ui != null && ui.charTyped(character))
                || super.charTyped(character, modifiers);
    }
    *///?} else {
    @Override
    public boolean charTyped(CharacterEvent event) {
        return (ui != null && ui.charTyped(event.codepoint()))
                || super.charTyped(event);
    }
    //?}

    @Override
    public void removed() {
        bindings.values().forEach(SlotBinding::restore);
        bindings.clear();
        panels = null;
        capturedButtons = 0;
        MinecraftUi previous = ui;
        ui = null;
        try {
            if (previous != null) previous.close();
        } finally {
            super.removed();
        }
    }
}
