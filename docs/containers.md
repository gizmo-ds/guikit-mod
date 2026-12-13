# Container screens

Extend `MinecraftContainerScreen<T>` with the menu already synchronized by Minecraft. The screen paints the GUIL root, lets vanilla draw the inventory, then paints GUIL overlays. Vanilla still handles pickup, drag distribution, shift-clicks and stack tooltips.

The [Fabric example](../examples/fabric/src/main/java/example/OffhandScreen.java) moves the player's offhand slot to a side panel. It uses the default inventory dimensions. For a custom menu, pass the image width and height after the title in `super(...)`.

## Layout and input

- Build the full-screen tree in `createContent`. Keep references to the panel and a non-interactive node for the slot. The tree survives resize.
- In `init()`, call `super.init()` first. Use `registerPanel(panel)` for any area extending beyond the menu image. Clicking its visible area while carrying a stack then counts as an inside click. Repeated registration is safe.
- Call `bindSlot(menu.getSlot(index), anchor)` to center a vanilla slot in the visible part of its anchor. Allow at least 16 × 16 logical pixels. A hidden, clipped-too-small or detached anchor parks the slot offscreen. Bind a replacement explicitly if the node is removed.
- To frame a slot in the terminal theme, use an 18 × 18 anchor and call `TerminalTheme.paintSlot(ctx.canvas(), ctx.bounds().left(), ctx.bounds().top())` in its custom painter. The one-pixel rim leaves the center for Minecraft to draw the item.
- Call `unbindSlot(slot)` to restore its original coordinates, for example when the panel no longer fits. `unregisterPanel(panel)` stops tracking a panel. If you override `removed()`, call `super.removed()` to restore all bound slots and dispose the tree.

## Recipe viewers

`getExclusionRects()` returns an immutable snapshot of visible registered panels in GUI coordinates. Query it inside the viewer callback so resize, clipping and visibility changes take effect. Do not scale the results or add the menu offset. Register the panel around a moved slot if the viewer needs to avoid it.

GUIKit has no recipe viewer dependency. Add the matching viewer API to your mod's compile classpath and register the relevant plugin in your own mod. These Fabric examples use a concrete screen class so each plugin handles only its own mod's screens.

### JEI and REI on 26.3

The [runnable example](../examples/fabric/README.md#optional-recipe-viewers) declares both entrypoints in [fabric.mod.json](../examples/fabric/src/main/resources/fabric.mod.json). Each viewer loads its own plugin when installed.

- [ExampleJeiPlugin](../examples/fabric/src/main/java/example/ExampleJeiPlugin.java) uses `jei_mod_plugin` and returns `Rect2i` values from `IGuiContainerHandler.getGuiExtraAreas`.
- [ExampleReiPlugin](../examples/fabric/src/main/java/example/ExampleReiPlugin.java) uses `rei_client` and registers a `Rectangle` provider with `ExclusionZones`.

### EMI on 1.20.1

Use the `emi` entrypoint with an `EmiPlugin` and `dev.emi.emi.api.widget.Bounds`. Replace `MyScreen` with your concrete `MinecraftContainerScreen` subclass. EMI matches the exact screen class for this callback.

```java
@Override
public void register(EmiRegistry registry) {
    registry.addExclusionArea(MyScreen.class, (screen, bounds) -> {
        for (var r : screen.getExclusionRects()) {
            bounds.accept(new Bounds(r.left(), r.top(), r.width(), r.height()));
        }
    });
}
```
