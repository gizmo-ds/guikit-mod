package example;

import dev.aika.guil.Align;
import dev.aika.guil.guikit.hud.EntityHud;
import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.TextHorizontalAlign;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiScope;
import net.minecraft.world.entity.Mob;

/** A compact name and live health indicator for nearby mobs. */
final class MobHealthHud extends EntityHud<Mob> {
    MobHealthHud() {
        super(Mob.class, 24);
    }

    @Override
    protected Billboard billboard() {
        return Billboard.CAMERA;
    }

    @Override
    protected RenderQuality renderQuality() {
        return RenderQuality.SSAA_2X;
    }

    @Override
    protected Marker createMarker(Mob mob, UiScope scope) {
        var name = MinecraftWidgets.text(mob.getName()).wrap(true).align(TextHorizontalAlign.CENTER)
            .style(s -> s.maxWidth(88).maxHeight(18).clip().alignSelf(Align.STRETCH)
                .textColor(0xFFFFFFFF).textShadow(true));
        var health = Ui.progressBar().fillColor(0xFF63D471)
            .style(s -> s.minWidth(0).width(58).height(4).alignSelf(Align.STRETCH));
        var content = Ui.column(name, health)
            .style(s -> s.minWidth(70).gap(2).padding(3, 4).backgroundColor(0xD0182029)
                .border(1).borderColor(0xCC8FA5BD));
        return new Marker(content, () -> health.value(mob.getHealth() / mob.getMaxHealth()));
    }
}
