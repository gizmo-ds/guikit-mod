# Changelog

All notable changes to GUIKit are documented here.

This changelog follows [Keep a Changelog 1.1.0](https://keepachangelog.com/zh-CN/1.1.0/).
Version numbers use the [Semantic Versioning 2.0.0](https://semver.org/spec/v2.0.0.html) format.

[Unreleased]: https://github.com/gizmo-ds/guikit-mod/commits/main/

## [Unreleased]

### Added

- Added client-only GUIKit builds for Fabric, Forge, and NeoForge.
- Bundled GUIL 0.4.0, including `guil-graph`, and exposed `MinecraftScreen` and `MinecraftUi` for standalone and embedded interfaces.
- Added a vanilla theme, Minecraft text, items, textures and tooltips.
- Buttons, checkboxes and tab headers show a pointing hand on hover. Text editors use an I-beam and slider thumbs use horizontal resize arrows where available.
- Added `PointerCursor` overrides for hover and drag gestures. Draggable player heads and blueprint node titles switch from a hand to a move cursor during dragging.
- The vanilla theme now includes tabs, scrollbars, dropdown menus and experience-style progress bars. Use `VanillaTheme.SOLID_BARS` for custom fill colors.
- Added a standalone Fabric example with a Mod Menu component showcase with live theme switching and optional JEI and REI plugins.
- Added `MinecraftContainerScreen` with native slot bindings, panel exclusion rectangles and a responsive offhand example.
- Added `MinecraftHud` for in-game overlays and a waypoint HUD linked to the Fabric example's settings.
- Added `WorldHud` and `ScreenPoint` for world markers with frustum clipping and distance scaling.
- Added `EntityHud` for markers that follow entities, with block occlusion checks and a mob health bar example.
- Added optional screen-space tilt for world and entity markers, demonstrated by the mob health bars.
- Added optional bilinear filtering and 2× or 4× supersampling for screen and HUD panels.
- Added `MinecraftWidgets.effectIcon` for resource-pack-aware status icons and demonstrated portraits and debuffs in the Fabric health bar example.
- Added `MinecraftWidgets.playerFace` and `playerHead` for flat player icons and rotatable heads with configurable CPU lighting.
- Added `VanillaGraphTheme` for blueprint editors with a stone canvas, inventory-style nodes and outlined right-angle connections.
- Added `TerminalTheme` and `TerminalGraphTheme` for light controls, inventory slots and blueprint nodes. The Fabric example supports live theme switching and a movable offhand panel.
- Terminal tabs size to their labels and icons. GUIL shows navigation arrows when the strip overflows.

### Changed

- Both themes now handle tab spacing, dropdown arrows and invalid number field borders automatically. Remove calls to `layoutTabs` and `layoutDropdown`, pass icon painters to `Tabs.Tab` and keep dropdown labels free of arrow glyphs.
- Custom canvases must implement `drawText(String, int, int, int, boolean)` and honor the shadow flag. Input handlers now receive modifier masks, Unicode code points, release hit state and nullable drop targets.
