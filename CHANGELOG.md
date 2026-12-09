# Changelog

## 1.5.0 (Minecraft 26.4)
- Updated the Minecraft target to 26.4.
- Updated Fabric API to 0.169.2+26.4.
- Updated Fabric metadata and GitHub Actions artifact verification for Minecraft 26.4.
- Preserved all Java source, HUD behavior, config format, Cloth Config 26.3.161 dependency, and Advancements Reloaded compatibility bridge/version hint from v1.4.0.
- Build/runtime verification still needs to be completed by the included GitHub Actions workflow and in-game testing.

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
