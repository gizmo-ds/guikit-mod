package example;

import dev.aika.guil.Align;
import dev.aika.guil.guikit.hud.WorldHud;
import dev.aika.guil.guikit.widget.MinecraftText;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.State;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** A fixed-position world waypoint with a settings panel backed by {@link WaypointScreen}. */
final class WaypointHud extends WorldHud {
    private State<WaypointScreen.Settings> settings;
    private Vec3 position;
    private UiNode marker;

    @Override
    protected Element createContent() {
        return scope -> {
            settings = scope.state(WaypointScreen.settings());
            var minecraft = Minecraft.getInstance();
            var eye = minecraft.player.getEyePosition();
            position = eye.add(minecraft.player.getLookAngle().scale(12)).add(0, 2, 0);
            scope.onDispose(() -> {
                settings = null;
                position = null;
                marker = null;
            });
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
            var label = Ui.hostText(settings, current -> new MinecraftText(minecraft.font,
                    Component.literal(current.name())))
                .wrap(true)
                .style(s -> s.maxWidth(144).padding(5, 8).textColor(0xFFFFFFFF).textShadow(true)
                    .backgroundColor(0xD0182029).border(1).borderColor(0xCC8FA5BD));
            var tip = Ui.custom(context -> {
                var canvas = context.canvas();
                int x = context.bounds().left() + context.bounds().width() / 2;
                int y = context.bounds().top();
                canvas.fillRect(x - 2, y, x + 3, y + 1, 0xFFF2C14E);
                canvas.fillRect(x - 1, y + 1, x + 2, y + 2, 0xFFF2C14E);
                canvas.fillRect(x, y + 2, x + 1, y + 3, 0xFFF2C14E);
            }).style(s -> s.size(5, 3));
            marker = Ui.column(label, tip)
                .style(s -> s.absolute().left(0).top(0).alignItems(Align.CENTER).gap(4));
            return Ui.column(panel, marker).style(s -> s.fill());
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
        var point = project(position);
        if (point == null || point.distance() > current.range()) {
            place(marker, null, 1);
            return;
        }
        place(marker, point, point.scale(12, 0.65));
    }
}
