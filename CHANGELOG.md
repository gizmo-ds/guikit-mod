# Changelog

All notable changes to GUIKit are documented here.

This changelog follows [Keep a Changelog 1.1.0](https://keepachangelog.com/zh-CN/1.1.0/).
Version numbers use the [Semantic Versioning 2.0.0](https://semver.org/spec/v2.0.0.html) format.

[Unreleased]: https://github.com/gizmo-ds/guikit-mod/commits/main/

## [Unreleased]

### Added

- Added client-only GUIKit builds for Fabric, Forge, and NeoForge.
- Bundled GUIL 0.3.0-SNAPSHOT and exposed `MinecraftScreen` and `MinecraftUi` for standalone and embedded interfaces.
- Added a vanilla theme, Minecraft text, items, textures and tooltips.
- Added a standalone Fabric example with a Mod Menu settings screen and optional JEI and REI plugins.
- Added `MinecraftContainerScreen` with native slot bindings, panel exclusion rectangles and a responsive offhand example.
- Added `MinecraftHud` for in-game overlays and a waypoint HUD linked to the Fabric example's settings.
- Added `WorldHud` and `ScreenPoint` for world markers with frustum clipping and distance scaling.
- Added `EntityHud` for markers that follow entities, with block occlusion checks and a mob health bar example.
- Added optional screen-space tilt for world and entity markers, demonstrated by the mob health bars.
- Added optional bilinear filtering and 2× or 4× supersampling for screen and HUD panels.
- Added `MinecraftWidgets.effectIcon` for resource-pack-aware status icons and demonstrated portraits and debuffs in the Fabric health bar example.
- Added `MinecraftWidgets.playerFace` and `playerHead` for flat player icons and rotatable heads with configurable CPU lighting.
