package example;

import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;

public final class ExampleReiPlugin implements REIClientPlugin {
    @Override
    public void registerExclusionZones(ExclusionZones zones) {
        zones.register(OffhandScreen.class, (OffhandScreen screen) -> screen.getExclusionRects().stream()
            .map(r -> new Rectangle(r.left(), r.top(), r.width(), r.height()))
            .toList());
    }
}
