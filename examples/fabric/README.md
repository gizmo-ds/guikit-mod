# GUIKit on Fabric 26.3

This standalone mod consumes the GUIKit JAR from the local Maven repository. With JDK 25, run these commands from the GUIKit repository root.

```sh
./gradlew :26.3-fabric:publishGuikitPublicationToLocalBuildRepository
./gradlew -p examples/fabric runClient
```

Open **Mods → GUIKit Example → Configure**. Edit the waypoint name, toggle its visibility and adjust its range. **Done** saves changes for this session. **Cancel** or Escape discards them.

[WaypointScreen](src/main/java/example/WaypointScreen.java) builds the controls once and binds them to GUIL state. [ExampleModMenu](src/main/java/example/ExampleModMenu.java) registers the screen. The example declares `guikit` as a required client mod in [fabric.mod.json](src/main/resources/fabric.mod.json). GUIKit bundles GUIL, so consumers only need the matching GUIKit artifact.

## Embedding in an existing screen

For a screen that already has a base class, keep one `MinecraftUi` instance for the screen's lifetime. Create it with `new MinecraftUi(minecraft, VanillaTheme.INSTANCE)` in `init()`. Call `ui.init(() -> createContent(width, height), width, height)` on every initialization. The supplier runs once per mount, so resizing preserves edits and focus.

In `extractRenderState`, call `ui.render(graphics, mouseX, mouseY)`. Forward mouse, scroll, keyboard and character events to `ui` first and fall back to the screen's own handlers for unconsumed events. On 26.3, pass `event.button()` unchanged and use `ui.keyPressed(event.key(), event.shortcutKey(), event.modifiers())` for layout-aware shortcuts. Call `ui.close()` in `removed()`.
