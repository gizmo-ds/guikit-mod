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

## World coordinates

Extend `WorldHud` for markers tied to a position in the current level. Register it like any other HUD. Each call to `place` aligns the bottom center of a node with the projected point.

```java
import dev.aika.guil.guikit.hud.WorldHud;
import dev.aika.guil.ui.Element;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiNode;
import net.minecraft.world.phys.Vec3;

final class CampHud extends WorldHud {
    private final Vec3 camp = new Vec3(12.5, 70, -8.5);
    private UiNode label;

    @Override
    protected Element createContent() {
        return scope -> {
            label = Ui.text("Camp").style(s -> s.absolute().left(0).top(0));
            scope.onDispose(() -> label = null);
            return Ui.column(label).style(s -> s.fill());
        };
    }

    @Override
    protected void update() {
        place(label, camp);
    }
}
```

For distance scaling or a range limit, replace `place(label, camp)` with the following lines.

```java
var point = project(camp);
if (point == null || point.distance() > 128) {
    place(label, null, 1);
} else {
    place(label, point, point.scale(12, 0.65));
}
```

`project` returns a `ScreenPoint` in logical GUI pixels measured from the top left, or `null` when the camera is unavailable or the point is outside the view frustum. Distance is measured from the camera in blocks. Here the label stays at full size up to 12 blocks, then shrinks to a minimum of 65%. A null point hides it until the next placement.

Use one absolutely positioned child of the full-screen root per marker. Update its content before calling `place` on every visible frame. Placement sets the node's base visual, so apply custom animations to its children. Markers draw over terrain, including through walls. On 26.x the camera includes view bobbing and hurt tilt but excludes portal and nausea distortion.

### Marker tilt

Override `billboard()` in a `WorldHud` or `EntityHud` to tilt the entire marker as you turn. Only positioned markers tilt. Other nodes, such as a fixed status panel, stay flat.

- `Billboard.SCREEN` keeps the default flat appearance.
- `Billboard.CAMERA` narrows and tilts markers towards the sides of the view and reduces their height near the top and bottom.
- `Billboard.CYLINDRICAL` uses only horizontal position and preserves height.

Both tilt modes use a screen-space affine approximation. Opposite edges stay parallel and the bottom center stays anchored. Layout and `visibleBounds()` retain their untilted coordinates. Minecraft clips to the enclosing rectangle, so tightly clipped content can extend slightly beyond a slanted edge.

For smoother edges on tilted text and bars, enable [panel filtering](rendering.md) as in the example below.

## Entity markers

Extend `EntityHud` to follow a type of entity. This example gives each nearby mob its own health bar. Register it once with `new HealthBars().register()` in your client initializer.

```java
import dev.aika.guil.guikit.hud.EntityHud;
import dev.aika.guil.guikit.render.RenderQuality;
import dev.aika.guil.guikit.theme.VanillaTheme;
import dev.aika.guil.ui.Ui;
import dev.aika.guil.ui.UiScope;
import net.minecraft.world.entity.Mob;

final class HealthBars extends EntityHud<Mob> {
    HealthBars() {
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
        var bar = Ui.progressBar().fillColor(0xFF63D471);
        bar.theme(VanillaTheme.SOLID_BARS);
        return new Marker(bar, () -> bar.value(mob.getHealth() / mob.getMaxHealth()));
    }
}
```

The default theme draws the resource pack's experience bar. Set `bar.theme(VanillaTheme.SOLID_BARS)` to use `fillColor` instead.

The range is measured in blocks from the camera to the marker. GUIKit interpolates movement at the entity's render time and anchors the marker's bottom center 0.25 blocks above the bounding box. Override `offset(entity)` to change the gap or `scale(entity, point)` to change the default distance scaling (full size through 12 blocks, minimum 65%).

The camera entity, spectators, dead entities and entities invisible to the local player are skipped. Use `shouldShow(entity)` to narrow the selection further. By default a ray from the camera to the entity's eyes checks block visual shapes and ignores fluids. Override `showThroughWalls(entity)` to return `true` to skip this check. This single ray can hide a partially visible mob.

Return a fresh node from `createMarker`. The callback runs before layout on the first frame and each subsequent visible frame. Use `new Marker(node)` for static content. Each marker has its own `UiScope`. When an entity leaves the view, falls out of range, becomes hidden or disappears, its marker is detached and `scope.onDispose(...)` runs. Returning to view creates a fresh marker. F1 pauses the entire layer, so visibility is checked again when the HUD resumes.

### Portraits and status icons

The [Fabric example](../examples/fabric/src/main/java/example/MobHealthHud.java) uses `MinecraftWidgets.texture` to draw the front of a creeper, zombie, husk, skeleton or wither skeleton's head beside the health bar. Each uses an 8×8 region at (8, 8), with texture dimensions specific to the model. Other mobs keep the name and bar without an empty portrait slot. For a different model, supply its own region or a dedicated portrait texture.

`MinecraftWidgets.effectIcon(instance.getEffect(), 18)` draws a status icon at vanilla size in logical GUI pixels. It resolves the sprite from the current resource pack. The caller controls visibility, ordering and duration. The example checks `showIcon()`, shows up to six harmful effects at half size, and hides the row when none remain.

Vanilla does not send every mob's active effects to nearby players. The example reads only effects known to the client. If your mod needs a complete list, synchronize that data from your server and pass the resulting effect types to the same widget.
