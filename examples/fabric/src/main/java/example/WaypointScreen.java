package example;

import dev.aika.guil.Align;
import dev.aika.guil.Justify;
import dev.aika.guil.guikit.screen.MinecraftScreen;
import dev.aika.guil.guikit.widget.MinecraftText;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiState;
import dev.aika.guil.ui.UiTheme;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A session-only settings example. Escape and Cancel discard the draft. */
final class WaypointScreen extends MinecraftScreen {
    record Settings(String name, boolean visible, double range) {}

    private static Settings saved = new Settings("Home", true, 128);
    private final Screen parent;

    static Settings settings() {
        return saved;
    }

    WaypointScreen(Screen parent) {
        super(Component.translatable("guikit_example.title"));
        this.parent = parent;
    }

    @Override
    protected UiTheme theme() {
        return ControlsScreen.selectedTheme();
    }

    @Override
    protected Element createContent(int width, int height) {
        return scope -> {
            var name = scope.state(saved.name());
            var visible = scope.state(saved.visible());
            var range = scope.state(saved.range());
            var title = Ui.row(compass(), MinecraftWidgets.text(getTitle()))
                .style(s -> s.alignItems(Align.CENTER).gap(6));
            var labels = Ui.column(title, MinecraftWidgets.text(Component.translatable("guikit_example.name")))
                .style(s -> s.gap(10));
            var header = Ui.row(labels, playerPreview(35))
                .style(s -> s.justifyContent(Justify.SPACE_BETWEEN).alignItems(Align.CENTER));
            var inputs = Ui.column(
                header,
                Ui.textField(name).maxLength(24).placeholder(Component.translatable("guikit_example.hint").getString()),
                Ui.checkbox(new MinecraftText(font, Component.translatable("guikit_example.visible"))).checked(visible),
                Ui.hostText(range, value -> new MinecraftText(font,
                    Component.translatable("guikit_example.range", value.intValue()))),
                Ui.slider(16, 512, range).step(16).disabled(scope.derived(visible, shown -> !shown))
            ).style(s -> s.gap(6));
            var invalid = scope.derived(name, String::isBlank);
            Runnable save = () -> saved = new Settings(name.get().strip(), visible.get(), range.get());
            var done = Ui.button(new MinecraftText(font, CommonComponents.GUI_DONE))
                .disabled(invalid)
                .onClick(() -> {
                    save.run();
                    onClose();
                });
            var cancel = Ui.button(new MinecraftText(font, CommonComponents.GUI_CANCEL)).onClick(this::onClose);
            var actions = Ui.row(done, cancel).style(s -> s.gap(4));
            for (var button : actions.children()) button.style(s -> s.height(20).padding(0, 4).flexGrow(1));
            var panel = Ui.column(inputs, actions).panelBackground(true)
                .style(s -> s.width(232).padding(12).gap(10));
            var player = minecraft.player;
            if (player != null && player.containerMenu == player.inventoryMenu && !player.isSpectator() && !player.isCreative()) {
                var label = Component.translatable("guikit_example.open_inventory");
                panel.add(Ui.button(new MinecraftText(font, label)).disabled(invalid).onClick(() -> {
                    save.run();
                    minecraft.gui.setScreen(new OffhandScreen(player));
                }).style(s -> s.height(20)));
            }
            return Ui.column(panel).style(s -> s.fill().center());
        };
    }

    private UiNode playerPreview(int size) {
        var player = minecraft.player;
        var head = player == null
            ? MinecraftWidgets.playerHead(minecraft.getUser().getProfileId(), size)
            : MinecraftWidgets.playerHead(player, size);
        return head.yaw(30).pitch(15).draggable(true).node()
            .style(s -> s.backgroundColor(0xFF1E1E1E).border(1).borderColor(0xFF373737))
            .visualWhen(UiState.HOVERED, v -> v.backgroundColor(0xFF2B3442))
            .hostTooltip(MinecraftWidgets.tooltip(Component.translatable("guikit_example.rotate_head")));
    }

    private UiNode compass() {
        // On the title screen the server has not supplied the item components yet.
        if (minecraft.level != null) return MinecraftWidgets.item(new ItemStack(Items.COMPASS));
        var texture = Identifier.withDefaultNamespace("textures/item/compass_16.png");
        return MinecraftWidgets.texture(texture, 16, 16, 0, 0, 16, 16)
            .hostTooltip(MinecraftWidgets.tooltip(Component.translatable("item.minecraft.compass")));
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
