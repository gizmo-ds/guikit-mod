package example;

import dev.aika.guil.Align;
import dev.aika.guil.guikit.screen.MinecraftContainerScreen;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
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

    OffhandScreen(AbstractClientPlayer player) {
        super(player.inventoryMenu, player.getInventory(), Component.translatable("container.crafting"));
        this.player = player;
    }

    @Override
    protected Element createContent(int width, int height) {
        return scope -> {
            background = MinecraftWidgets.texture(INVENTORY_LOCATION, imageWidth, imageHeight, 0, 0, 256, 256);
            anchor = MinecraftWidgets.texture(INVENTORY_LOCATION, 18, 18, 76, 61, 256, 256);
            var label = MinecraftWidgets.text(Component.translatable("guikit_example.offhand"));
            var header = Ui.row(MinecraftWidgets.playerFace(player, 8), label)
                .style(s -> s.alignItems(Align.CENTER).gap(4));
            panel = Ui.column(header, anchor).panelBackground(true)
                .style(s -> s.absolute().width(PANEL_WIDTH).padding(8).gap(6).center());
            return Ui.column(background, panel).style(s -> s.fill());
        };
    }

    @Override
    protected void init() {
        super.init();
        // Match vanilla's integer centering even when the viewport has an odd width.
        background.style(s -> s.absolute().left(leftPos).top(topPos));
        int x = leftPos + imageWidth + 6;
        boolean hasRoom = x + PANEL_WIDTH <= width;
        panel.style(s -> s.left(x).top(topPos));
        panel.visible(hasRoom);
        registerPanel(panel);
        var offhand = menu.getSlot(InventoryMenu.SHIELD_SLOT);
        if (hasRoom) bindSlot(offhand, anchor);
        else unbindSlot(offhand);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, 97, 6, 0xFF404040, false);
        if (panel.visible()) {
            graphics.fill(76, 61, 94, 79, 0xFFC6C6C6);
            graphics.text(font, "→", 81, 66, 0xFF404040, false);
        }
        // The entity preview takes screen coordinates even inside the translated label pass.
        InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, leftPos + 26, topPos + 8,
            leftPos + 75, topPos + 78, 30, 0.0625F, mouseX, mouseY, minecraft.player);
    }
}
