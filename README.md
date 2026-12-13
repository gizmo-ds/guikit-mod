# Gizmo's UI Kit

GUIKit is a client-side Minecraft mod for building screens and HUDs with [GUIL](https://github.com/gizmo-ds/guil) on Fabric, Forge and NeoForge. Install the GUIKit JAR for your Minecraft version and loader alongside the mods that use it.

Extend `MinecraftScreen` to build a screen, or embed `MinecraftUi` in an existing one. For inventories, [MinecraftContainerScreen](docs/containers.md) binds vanilla slots to GUIL nodes and exposes side panels to recipe viewer plugins.

Screens use `VanillaTheme` by default. Return `TerminalTheme.INSTANCE` for light terminal panels or `TerminalTheme.DARK` for the dark variant. Both terminal themes use drawing primitives and need no extra textures or mods.

Use `dev.aika.guil.guikit.screen.PointerCursor` to customize native screen cursors. `PointerCursor.set(node, PointerCursor.HAND, PointerCursor.MOVE)` shows a hand on hover and a four-way arrow during `onDrag`, even outside the node. Use `PointerCursor.set(node, shape)` for one shape or `PointerCursor.clear(node)` to restore automatic detection. Older clients use a hand for movement.

Build a [blueprint editor](docs/blueprints.md) with GUIL's `GraphEditor` and either `VanillaGraphTheme` or `TerminalGraphTheme`. Your mod defines the nodes and decides what their connections do.

Register a [MinecraftHud](docs/hud.md) for in-game information. Use [WorldHud](docs/hud.md#world-coordinates) for fixed locations and [EntityHud](docs/hud.md#entity-markers) for markers that follow entities. The [Fabric example](examples/fabric) includes a waypoint, mob health bars, a Mod Menu component showcase with live theme switching and a responsive offhand panel.

Screens and HUDs can opt into [panel filtering and supersampling](docs/rendering.md) for smoother edges.
