package example;

import net.fabricmc.api.ClientModInitializer;

public final class ExampleClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new WaypointHud().register();
        new MobHealthHud().register();
    }
}
