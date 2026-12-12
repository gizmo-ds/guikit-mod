# GUIKit on Fabric 26.3

This standalone mod consumes the GUIKit JAR from the local Maven repository. With JDK 25, run these commands from the GUIKit repository root.

```sh
./gradlew :26.3-fabric:publishGuikitPublicationToLocalBuildRepository
./gradlew -p examples/fabric runClient
```

Open **Mods → GUIKit Example → Configure**. Edit the waypoint name, toggle its visibility and adjust its range. **Done** saves changes for this session. **Cancel** or Escape discards them.

In a world, the [waypoint HUD](src/main/java/example/WaypointHud.java) shows a compass, the saved name and the selected range in the upper left. When first shown in each level, it places a marker 12 blocks along your line of sight and 2 blocks up. Turn or walk away to see the marker stay in place and shrink with distance. The range slider controls how far away you can see it.

Press F1 to hide the HUD or disable **Show waypoint** to hide both the panel and marker. See [world coordinates](../../docs/hud.md#world-coordinates) for the API.

Look at a nearby animal or monster to see its name and health bar. Turn slowly to move it across the center of the screen and see the [tilt](../../docs/hud.md#marker-tilt) change direction. [MobHealthHud](src/main/java/example/MobHealthHud.java) follows mobs within 24 blocks independently of the waypoint settings. Step behind a solid wall to test [entity marker](../../docs/hud.md#entity-markers) occlusion.

The health bars use [2× supersampling](../../docs/rendering.md). Change `renderQuality()` in `MobHealthHud` to return `RenderQuality.NONE` to compare the slanted edges.

[WaypointScreen](src/main/java/example/WaypointScreen.java) builds the controls once and binds them to GUIL state. [ExampleModMenu](src/main/java/example/ExampleModMenu.java) registers the screen. The example declares `guikit` as a required client mod in [fabric.mod.json](src/main/resources/fabric.mod.json). GUIKit bundles GUIL, so consumers only need the matching GUIKit artifact.

## Moving a vanilla inventory slot

In a survival world, open the same settings screen from the pause menu and choose **Save and open inventory**. The offhand slot moves to the right of the inventory when there is room. Narrow the window or increase the GUI scale to move it back. Escape returns to the game.

[OffhandScreen](src/main/java/example/OffhandScreen.java) uses the player's existing menu. It registers the panel after `super.init()` and binds the offhand slot to a texture node. See [container screens](../../docs/containers.md) for details.

## Optional recipe viewers

The example runs without a recipe viewer by default. To try one, choose either command and reopen the inventory through the settings screen.

```sh
./gradlew -p examples/fabric -Pviewer=jei runClient
./gradlew -p examples/fabric -Pviewer=rei runClient
```

The item list should leave the offhand panel clear. [ExampleJeiPlugin](src/main/java/example/ExampleJeiPlugin.java) and [ExampleReiPlugin](src/main/java/example/ExampleReiPlugin.java) query the current panel bounds on each callback. When the panel disappears, the viewer can use the space again.

## Embedding in an existing screen

For a screen that already has a base class, keep one `MinecraftUi` instance for the screen's lifetime. Create it with `new MinecraftUi(minecraft, VanillaTheme.INSTANCE)` in `init()`. Call `ui.init(() -> createContent(width, height), width, height)` on every initialization. The supplier runs once per mount, so resizing preserves edits and focus.

In `extractRenderState`, call `ui.render(graphics, mouseX, mouseY)`. Forward mouse, scroll, keyboard and character events to `ui` first and fall back to the screen's own handlers for unconsumed events. On 26.3, pass `event.button()` unchanged and use `ui.keyPressed(event.key(), event.shortcutKey(), event.modifiers())` for layout-aware shortcuts. Call `ui.close()` in `removed()`.
