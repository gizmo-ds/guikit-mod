# Gizmo's UI Kit

GUIKit is a client-side Minecraft mod for building screens and HUDs with [GUIL](https://github.com/gizmo-ds/guil) on Fabric, Forge and NeoForge. Install the GUIKit JAR for your Minecraft version and loader alongside the mods that use it.

Extend `MinecraftScreen` to build a screen, or embed `MinecraftUi` in an existing one. For inventories, [MinecraftContainerScreen](docs/containers.md) binds vanilla slots to GUIL nodes and exposes side panels to recipe viewer plugins.

Register a [MinecraftHud](docs/hud.md) to display in-game information or use [WorldHud](docs/hud.md#world-coordinates) to anchor markers to world coordinates. The [Fabric example](examples/fabric) includes a waypoint HUD, a Mod Menu settings screen and a responsive offhand panel.
