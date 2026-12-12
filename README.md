# Gizmo's UI Kit

GUIKit is a client-side Minecraft mod for building screens and HUDs with [GUIL](https://github.com/gizmo-ds/guil) on Fabric, Forge and NeoForge. Install the GUIKit JAR for your Minecraft version and loader alongside the mods that use it.

Extend `MinecraftScreen` to build a screen, or embed `MinecraftUi` in an existing one. For inventories, [MinecraftContainerScreen](docs/containers.md) binds vanilla slots to GUIL nodes and exposes side panels to recipe viewer plugins.

Register a [MinecraftHud](docs/hud.md) for in-game information. Use [WorldHud](docs/hud.md#world-coordinates) for fixed locations and [EntityHud](docs/hud.md#entity-markers) for markers that follow entities. The [Fabric example](examples/fabric) includes a waypoint, mob health bars, a Mod Menu settings screen and a responsive offhand panel.

Screens and HUDs can opt into [panel filtering and supersampling](docs/rendering.md) for smoother edges.
