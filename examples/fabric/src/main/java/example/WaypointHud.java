package example;

import dev.aika.guil.Align;
import dev.aika.guil.guikit.hud.MinecraftHud;
import dev.aika.guil.guikit.widget.MinecraftText;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.State;
import dev.aika.guil.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A small waypoint label using only the settings saved by {@link WaypointScreen}. */
final class WaypointHud extends MinecraftHud {
    private State<WaypointScreen.Settings> settings;

    @Override
    protected Element createContent() {
        return scope -> {
            settings = scope.state(WaypointScreen.settings());
            scope.onDispose(() -> settings = null);
            var minecraft = Minecraft.getInstance();
            var name = Ui.hostText(settings, current -> new MinecraftText(minecraft.font,
                    Component.literal(current.name())))
                .wrap(true)
                .style(s -> s.maxWidth(144).maxHeight(18).clip().textColor(0xFFFFFFFF).textShadow(true));
            var range = Ui.hostText(settings, current -> new MinecraftText(minecraft.font,
                    Component.translatable("guikit_example.hud_range", (int) current.range())))
                .style(s -> s.textColor(0xFFB9C7D5).textShadow(true));
            var labels = Ui.column(name, range).style(s -> s.gap(3));
            var compass = MinecraftWidgets.item(new ItemStack(Items.COMPASS)).style(s -> s.padding(1));
            var panel = Ui.row(compass, labels)
                .style(s -> s.absolute().left(8).top(8).alignItems(Align.CENTER).gap(7)
                    .padding(7, 9).backgroundColor(0xB0182029).border(1).borderColor(0x705F7185));
            return Ui.column(panel).style(s -> s.fill());
        };
    }

    @Override
    protected boolean isVisible() {
        return WaypointScreen.settings().visible();
    }

    @Override
    protected void update() {
        var current = WaypointScreen.settings();
        if (settings.get() != current) settings.set(current);
    }
}
