package example;

import dev.aika.guil.Align;
import dev.aika.guil.guikit.screen.MinecraftContainerScreen;
import dev.aika.guil.guikit.theme.TerminalTheme;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.Button;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.PaintContext;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;

/** Move the player's existing offhand slot into a side panel when there is room. */
final class OffhandScreen extends MinecraftContainerScreen<InventoryMenu> {
    private static final int PANEL_WIDTH = 72;
    private final AbstractClientPlayer player;
    private UiNode background;
    private UiNode panel;
    private UiNode anchor;
    private Button move;
    private boolean left;

    OffhandScreen(AbstractClientPlayer player) {
        super(player.inventoryMenu, player.getInventory(), Component.translatable("container.crafting"));
        this.player = player;
    }

    @Override
    protected UiTheme theme() {
        return ControlsScreen.selectedTheme();
    }

    @Override
    protected Element createContent(int width, int height) {
        return scope -> {
            if (isTerminal()) {
                background = Ui.custom(this::inventory).panelBackground(true).style(s -> s.size(imageWidth, imageHeight));
                anchor = Ui.custom(ctx -> TerminalTheme.paintSlot(ctx.canvas(), ctx.bounds().left(), ctx.bounds().top(), theme()))
                    .style(s -> s.size(18, 18));
            } else {
                background = MinecraftWidgets.texture(INVENTORY_LOCATION, imageWidth, imageHeight, 0, 0, 256, 256);
                anchor = MinecraftWidgets.texture(INVENTORY_LOCATION, 18, 18, 76, 61, 256, 256);
            }
            var label = MinecraftWidgets.text(Component.translatable("guikit_example.offhand"));
            var header = Ui.row(MinecraftWidgets.playerFace(player, 8), label)
                .style(s -> s.alignItems(Align.CENTER).gap(4));
            move = Ui.button("").style(s -> s.size(20, 18).padding(0)).onClick(() -> {
                left = !left;
                positionPanel();
            });
            panel = Ui.column(header, anchor, move).panelBackground(true)
                .style(s -> s.absolute().width(PANEL_WIDTH).padding(8).gap(6).center());
            return Ui.column(background, panel).style(s -> s.fill());
        };
    }

    @Override
    protected void init() {
        super.init();
        // Match vanilla's integer centering even when the viewport has an odd width.
        background.style(s -> s.absolute().left(leftPos).top(topPos));
        registerPanel(panel);
        positionPanel();
    }

    private void positionPanel() {
        // At odd widths the right margin can be one pixel wider. Keep both directions usable.
        boolean hasRoom = leftPos >= PANEL_WIDTH + 6;
        int x = left ? leftPos - PANEL_WIDTH - 6 : leftPos + imageWidth + 6;
        move.label(left ? "→" : "←").hostTooltip(MinecraftWidgets.tooltip(Component.translatable(
            left ? "guikit_example.offhand.right" : "guikit_example.offhand.left")));
        panel.style(s -> s.left(x).top(topPos));
        panel.visible(hasRoom);
        var offhand = menu.getSlot(InventoryMenu.SHIELD_SLOT);
        if (hasRoom) bindSlot(offhand, anchor);
        else unbindSlot(offhand);
    }

    private void inventory(PaintContext ctx) {
        int x = ctx.bounds().left(), y = ctx.bounds().top();
        ctx.canvas().fillRect(x + 26, y + 7, x + 75, y + 79, ctx.theme().controlBackground());
        for (var slot : menu.slots) {
            // The side panel already paints its own slot, which may still have last frame's coordinates.
            if (slot.index == InventoryMenu.SHIELD_SLOT && panel.visible()) continue;
            TerminalTheme.paintSlot(ctx.canvas(), x + slot.x - 1, y + slot.y - 1, theme());
        }
        ctx.canvas().drawText("→", x + 139, y + 32, ctx.theme().textColor());
    }

    private boolean isTerminal() {
        return theme() == TerminalTheme.INSTANCE || theme() == TerminalTheme.DARK;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int labelColor = theme() == TerminalTheme.DARK ? theme().textColor() : 0xFF404040;
        graphics.text(font, title, 97, 6, labelColor, false);
        if (panel.visible()) {
            if (!isTerminal()) graphics.fill(76, 61, 94, 79, 0xFFC6C6C6);
            graphics.text(font, left ? "←" : "→", 81, 66, labelColor, false);
        }
        // The entity preview takes screen coordinates even inside the translated label pass.
        InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, leftPos + 26, topPos + 8,
            leftPos + 75, topPos + 78, 30, 0.0625F, mouseX, mouseY, minecraft.player);
    }
}
