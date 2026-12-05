# Changelog

## 1.4.0
- Corrected Cloth Config Maven version to `26.3.161`; the `+fabric` suffix is part of the Modrinth release label, not the Maven artifact version.
- Added a Cloth Config in-game settings screen accessible from Mod Menu.
- Exposed HUD visibility, content, layout, appearance, and pin-button settings.
- Kept the existing JSON config file and its saved values compatible.
- Added Cloth Config for Fabric 26.3 as a dependency; Mod Menu remains optional.
- Corrected dependency configurations for Minecraft 26.3 non-remapping Fabric Loom (`implementation` / `compileOnly`).

## 1.3.4
- Register the HUD element with `HudElementRegistry.addLast`.
- Detect advancement screens by walking the screen class hierarchy rather than requiring one exact class name.
- Read selected advancement widgets using method and field fallbacks.
- Remove obsolete vanilla advancement-screen mixins.
