# Panel filtering

GUIKit draws directly by default. For small tilted or scaled panels, start with `SSAA_2X`. Import `dev.aika.guil.guikit.render.RenderQuality` and override this method on `MinecraftScreen`, `MinecraftContainerScreen` or `MinecraftHud`, including `WorldHud` and `EntityHud`.

```java
@Override
protected RenderQuality renderQuality() {
    return RenderQuality.SSAA_2X;
}
```

For embedded content, pass the quality to `new MinecraftUi(minecraft, theme, RenderQuality.SSAA_2X)`. Screens select the quality when the UI mounts. HUDs select it each visible frame.

- `NONE` keeps the original pixel edges and avoids offscreen buffers.
- `LINEAR` renders at native resolution and filters the panel when applying billboard tilt. Flat panels at native size may look unchanged.
- `SSAA_2X` renders at twice the physical resolution on each axis, including the tilt, then averages four samples per output pixel.
- `SSAA_4X` renders at four times the resolution on each axis and reduces in two steps. It costs more GPU time and memory. Small pixel fonts can look softer with filtering.

## Panel boundaries

Use a plain, full-viewport root and put each panel in a direct child. Keep text, icons and other drawing inside that child's bounds. GUIKit captures the visible rectangle with a two-unit margin for shadows. Content that paints farther outside the panel can be cut off. Layout, hit testing and input stay in logical GUI coordinates. Vanilla container slots and tooltips drawn separately from the panel retain their usual rendering.

GUIKit reuses render targets with a maximum of 2048 physical pixels on either axis. A panel that exceeds the limit after scaling draws directly. On clients with deferred GUI rendering, panels at the same quality share an atlas for the frame. A panel also draws directly if it cannot fit in the remaining space. Higher GUI scales and higher sampling rates leave room for fewer panels.

Use `NONE` for custom painters that require the main framebuffer, native picture-in-picture renderers or screen-wide effects. See [MobHealthHud](../examples/fabric/src/main/java/example/MobHealthHud.java) for a complete example.

## Player faces and heads

`MinecraftWidgets.playerFace` returns a flat face with the outer skin layer. `MinecraftWidgets.playerHead` returns a controller for one rotatable head. Add its `node()` to the layout and keep the controller to change angles or lighting later.

```java
var face = MinecraftWidgets.playerFace(player, 16);
var head = MinecraftWidgets.playerHead(player, 64)
    .yaw(30).pitch(15).draggable(true)
    .ambient(0.65).diffuse(0.35).lightDirection(-1, 1, 1);
return Ui.row(face, head.node());
```

Both factories accept an `AbstractClientPlayer` or a `UUID` and a positive size in logical pixels. UUID lookup checks the current connection first. For unknown players, 1.21.11 and later use Minecraft's asynchronous profile cache with a default skin while loading. Earlier targets display the default skin for that UUID until the player is known to the client.

Heads start facing forward. Positive yaw turns right and positive pitch looks down, in degrees. Dragging one widget width turns the head 180°. Choose one interaction at a time. `followMouse(true)` tracks the cursor on screens and keeps the last angle when no pointer is available. `autoRotate(45)` turns 45° per second and `autoRotate(0)` stops it. Enabling one mode replaces the previous mode.

The head uses orthographic projection and CPU shading. The example shows the default light, with positive X pointing right, Y up and Z toward the viewer. Supply a nonzero direction and intensities in `[0, 1]`. Use `lighting(false)` for the original skin colors or `hat(false)` to hide the outer layer. The projected faces use ordinary GUI texture draws and work with all four panel quality settings.

See [WaypointScreen](../examples/fabric/src/main/java/example/WaypointScreen.java) for a draggable preview and [OffhandScreen](../examples/fabric/src/main/java/example/OffhandScreen.java) for a flat icon.
