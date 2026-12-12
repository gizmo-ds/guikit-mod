# In-game HUDs

Extend `dev.aika.guil.guikit.hud.MinecraftHud` and register one instance from your client initializer. A HUD draws over the vanilla HUD, behind screens. It receives no mouse or keyboard input.

```java
import dev.aika.guil.guikit.hud.MinecraftHud;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.Ui;

final class StatusHud extends MinecraftHud {
    @Override
    protected Element createContent() {
        return scope -> {
            var label = Ui.text("Recording").style(s -> s.absolute().right(8).bottom(8));
            return Ui.column(label).style(s -> s.fill());
        };
    }
}
```

Call `new StatusHud().register()` once on the client thread. Keep the instance if you need to unregister it with `close()`. Registering the same instance twice has no effect. Layers paint in registration order.

## Updating content

- `createContent()` runs on the first visible frame in a level. Create world-dependent objects such as item stacks here. Use `scope.state(...)` for values that can change.
- `update()` runs before each visible frame. Update bound state here. `runtime().viewport()` gives the current size in logical GUI pixels. Resizing or changing GUI scale keeps the tree mounted.
- Override `isVisible()` for a setting or gameplay condition. Returning `false` or hiding the vanilla HUD with F1 skips updates and painting while retaining state.
- Changing levels or disconnecting disposes the tree and keeps the registration for the next level. Use `scope.onDispose(...)` to remove listeners and clear references to world data.

The [waypoint example](../examples/fabric/src/main/java/example/WaypointHud.java) reads settings saved by a separate screen. Its [client initializer](../examples/fabric/src/main/java/example/ExampleClient.java) registers the layer.
