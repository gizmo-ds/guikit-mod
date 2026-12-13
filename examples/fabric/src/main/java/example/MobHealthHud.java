package example;

import dev.aika.guil.Align;
import dev.aika.guil.guikit.hud.EntityHud;
import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.guikit.theme.VanillaTheme;
import dev.aika.guil.guikit.widget.MinecraftWidgets;
import dev.aika.guil.ui.TextHorizontalAlign;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import dev.aika.guil.ui.UiScope;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;

import java.util.List;

/** A live health indicator with optional portraits and client-known debuffs. */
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
        health.theme(VanillaTheme.SOLID_BARS);
        var effects = scope.state(List.<Holder<MobEffect>>of());
        var icons = Ui.row().style(s -> s.gap(1).alignSelf(Align.CENTER))
            .visible(scope.derived(effects, list -> !list.isEmpty()))
            .bindChildren(effects, list -> list.stream().map(effect -> MinecraftWidgets.effectIcon(effect, 9)).toList());
        var details = Ui.column(name, health, icons).style(s -> s.gap(2));
        var content = Ui.row().style(s -> s.alignItems(Align.CENTER).minWidth(70).gap(4).padding(3, 4).backgroundColor(0xD0182029)
                .border(1).borderColor(0xCC8FA5BD));
        var portrait = portrait(mob);
        if (portrait != null) content.add(portrait);
        content.add(details);
        return new Marker(content, () -> {
            health.value(mob.getHealth() / mob.getMaxHealth());
            var active = mob.getActiveEffects();
            effects.set(active.isEmpty() ? List.of() : active.stream()
                .filter(MobEffectInstance::showIcon).map(MobEffectInstance::getEffect)
                .filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL)
                .limit(6).toList());
        });
    }

    // These models share an 8x8 front face at (8, 8). Other models can have different UVs.
    private static UiNode portrait(Mob mob) {
        var type = mob.getType();
        if (type == EntityTypes.ZOMBIE) return face("zombie/zombie", 64);
        if (type == EntityTypes.HUSK) return face("zombie/husk", 64);
        if (type == EntityTypes.SKELETON) return face("skeleton/skeleton", 32);
        if (type == EntityTypes.WITHER_SKELETON) return face("skeleton/wither_skeleton", 32);
        if (type == EntityTypes.CREEPER) return face("creeper/creeper", 32);
        return null;
    }

    private static UiNode face(String path, int height) {
        var texture = Identifier.withDefaultNamespace("textures/entity/" + path + ".png");
        return MinecraftWidgets.texture(texture, 16, 16, 8, 8, 8, 8, 64, height);
    }
}
