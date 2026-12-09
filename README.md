# Advancement HUD Tracker (Minecraft Java 26.4 / Fabric)

A client-side Fabric mod that pins one advancement and displays its live criteria progress on the HUD. This 26.4 update is based on the confirmed working 26.3 v1.4.0 project.

## What it does

- Adds a **Pin selected** button to the screen currently used for advancements.
- Click an advancement node first, then click **Pin selected**. The button pins the advancement selected in the open screen; clicking it again while that same advancement is pinned unpins it.
- Reads `ClientAdvancements` every client tick (20 checks per second at normal tick speed). It does not scrape advancement tooltips or depend on displayed text.
- Counts criterion IDs from the advancement requirement groups and per-player progress, showing `completed / total criteria`.
- Sorts the remaining criteria alphabetically, displays only the configured number, and removes a criterion from the HUD on the next client tick after Minecraft reports it complete.
- Saves the pinned advancement and settings in `config/advancement_hud_tracker.json`.
- Client-side only. No server-side mod is required.

### Advancements Reloaded compatibility

Advancements Reloaded replaces Minecraft's vanilla advancement screen with `codes.atomys.advr.screens.AdvancementReloadedScreen`. The mod uses Fabric's `ScreenEvents.AFTER_INIT` callback and adds the pin button to the replacement screen after it has initialized. The button is attached to any screen class whose hierarchy identifies it as an advancement screen, including the Advancements Reloaded screen and subclasses. The selected node is read through Advancements Reloaded's `getSelectedWidget()` and the selected widget's `holder()` method using reflection, so Advancements Reloaded is not a compile-time dependency.

The compatibility bridge is included inside `AdvancementHudClient.java` rather than in a separate Java file. The screen is recognized by walking its class hierarchy instead of requiring one exact runtime class name. The source package namespace is `dev.turbobee202.advancementhud`.

## Requirements

- Minecraft Java Edition **26.4**
- Java / JDK **25**
- Fabric Loader **0.20.1 or newer**
- Fabric API **0.169.2+26.4 or newer**
- Cloth Config API for Fabric **26.3.161+fabric or newer** (required for the config screen). The Maven dependency version used by Gradle is `26.3.161` (without the `+fabric` platform suffix).
- Mod Menu **a build compatible with Minecraft 26.4** (optional; provides the Mods menu and config gear icon). At update time, the newest listed preview is **22.0.0-beta.2 for 26.4-rc-1**.
- Advancements Reloaded **0.15.1+fabric-26.3** (optional, but this is the targeted companion UI)

**Compatibility scope for this update:** Cloth Config remains at the exact existing `26.3.161` dependency, and the Advancements Reloaded version hint and reflection integration are unchanged. This update does not port either companion mod. Confirm that the companion JARs you install are usable on Minecraft 26.4; the old Advancements Reloaded 26.3 build is not being upgraded by this project.

## Build (including the no-install option)

This source tree targets Minecraft 26.4, Fabric Loom `1.19-SNAPSHOT`, Java 25, and Gradle 9.8.2.

### Option A — build online with GitHub (nothing to install on your PC)

The project includes `.github/workflows/build.yml`. GitHub's cloud runner installs Java and Gradle, builds the mod, and uploads the finished JAR as a downloadable workflow artifact. You only need a GitHub account and a web browser; you do not need to install Java, Gradle, an IDE, or command-line tools on your computer.

1. Extract this ZIP on your computer.
2. On GitHub, create a new repository (it can be private).
3. Open the extracted project folder. Upload the project files **and the hidden `.github` folder** to the repository using **Add file → Upload files**. Make sure `.github/workflows/build.yml` is included; on Windows, enable **View → Show → Hidden items** in File Explorer if `.github` is hidden.
4. Commit the uploaded files. The workflow starts automatically after the commit.
5. Open the repository's **Actions** tab and select **Build Advancement HUD Tracker**. Open the newest successful run.
6. Under **Artifacts**, download `advancement-hud-tracker-26.4` and extract it. The JAR inside is `advancement-hud-tracker-1.5.0.jar`.
7. Put the JAR in your `.minecraft/mods` folder alongside Fabric API and Cloth Config. Install a Mod Menu build compatible with Minecraft 26.4 as well to open the in-game config screen. The existing Advancements Reloaded companion version/integration is intentionally unchanged from the 26.3 project.

GitHub Actions does the compiling on its servers. The downloaded artifact is the compiled mod; it is not the source ZIP.

### Option B — build locally

Use JDK 25 and Gradle 9.8.2 or newer, then run:

```powershell
gradle build
```

Gradle needs internet access for the Fabric/Minecraft dependencies. The compiled mod JAR will be in `build/libs/advancement-hud-tracker-1.5.0.jar`.

**Build status:** This source update has not been compiled or runtime-tested in this environment. Use the included GitHub Actions workflow to compile it in the cloud, then test it in-game with your exact Fabric and Advancements Reloaded versions.

## Build artifact verification

The GitHub Actions workflow runs a clean build and verifies the generated JAR before uploading it. It checks the embedded Fabric mod version, the Cloth Config dependency, the Mod Menu entrypoint, and both config-screen integration classes. If any check fails, the workflow fails instead of packaging an older JAR under a 1.5.0 filename.

## Configuration

With Cloth Config and Mod Menu installed, open **Mods → Advancement HUD Tracker → Configure** to edit settings in-game. The screen has General, HUD Content, Position and Layout, Appearance, and Pin Button categories. Press Save to write the changes.

The config file is still created on first launch and can also be edited manually:

```text
.minecraft/config/advancement_hud_tracker.json
```

Changes made in-game are applied immediately where possible and saved to this file. When editing it manually, close Minecraft first and relaunch afterward. Missing settings are restored to defaults automatically; invalid config files are preserved as `.broken` before defaults are regenerated.

| Setting | Purpose |
|---|---|
| `pinnedAdvancement` | Saved namespaced ID of the pinned advancement; normally changed by the screen button. |
| `hudEnabled` | Master HUD on/off switch. |
| `showPinButton` | Show or hide the advancement-screen pin button. |
| `hideHudWhenInMenus` | Hide the tracker while any screen is open. |
| `hideWhenComplete` | Hide the panel when every criterion is complete. |
| `showTitle` | Show the advancement title. |
| `showProgressText` | Show the completed/total criteria text. |
| `showProgressBar` | Show the progress bar. |
| `showRemainingCriteria` | Show the criteria list. |
| `hideCompletedCriteria` | Remove completed criteria from the list (default `true`). |
| `sortCriteriaAlphabetically` | Sort criteria A–Z, case-insensitively. |
| `showCompletedMessage` | Show a message when the advancement is fully complete. |
| `maxCriteriaLines` | Maximum list entries; `0` means unlimited. Overflow is summarized with `moreCriteriaFormat`. |
| `completedMessage` | Text shown when all criteria are complete. |
| `moreCriteriaFormat` | Format for hidden entries; `%d` is replaced with the number hidden. |
| `anchor` | One of `TOP_LEFT`, `TOP_CENTER`, `TOP_RIGHT`, `CENTER_LEFT`, `CENTER`, `CENTER_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_CENTER`, `BOTTOM_RIGHT`. |
| `offsetX`, `offsetY` | Pixel offsets from the selected anchor. |
| `hudScale` | HUD scale from `0.5` to `3.0`. |
| `maxWidth` | Maximum panel width in HUD-local GUI units (it is multiplied by `hudScale` when drawn). |
| `padding`, `lineSpacing` | Panel padding and row spacing. |
| `backgroundEnabled`, `backgroundColor`, `backgroundOpacity` | Panel background toggle, RGB color, and opacity. |
| `borderEnabled`, `borderColor` | Panel border toggle and color. |
| `titleColor`, `progressColor`, `criteriaColor` | Main HUD text colors. |
| `completedCriteriaColor`, `completedMessageColor` | Completed-list and complete-message colors. |
| `progressBarBackgroundColor` | Empty portion of the progress bar. |
| `textShadow` | Text shadow toggle. |
| `bullet`, `completedPrefix` | Prefixes for remaining and completed criteria when completed criteria are configured to remain visible. |
| `pinButtonWidth`, `pinButtonHeight`, `pinButtonMarginX`, `pinButtonMarginY`, `pinButtonLabel` | Pin button dimensions, position offsets from the upper-right header, and label. |

Colors accept `#RRGGBB`; background opacity is controlled separately. Border and text colors can also accept `#AARRGGBB`.

## Notes on progress

The progress number is the count of criterion names Minecraft reports as completed, divided by the number of unique criterion IDs in the advancement requirement groups. This is a **criteria count**, not the number of requirement groups. Some advancements use OR-groups in their requirements, so `x/y criteria` can differ from vanilla's completion logic or progress-bar fraction. The tracker intentionally counts each named criterion individually because that is what the HUD list displays.

### GitHub Actions artifact filename

The workflow verifies the standard JAR produced by non-remapping Fabric Loom in `build/libs/`, checks its embedded mod version and config integration, then stages it under a stable artifact name. This avoids accidentally packaging an older or incorrectly named JAR.


## Version 1.3.4 shareable build

The Java source package namespace is `dev.turbobee202` throughout the source tree, Fabric metadata, Mixin metadata, and Gradle Maven group. The Advancements Reloaded reflection bridge now lives inside `AdvancementHudClient.java`, so the entrypoint no longer depends on a second source file being uploaded to GitHub.

## v1.3.4 troubleshooting notes

- The HUD renderer is registered with `HudElementRegistry.addLast` so it is not tied to the visibility condition of the chat HUD layer.
- The pin button is attached from Fabric `ScreenEvents.AFTER_INIT` to advancement screens detected through their class hierarchy.
- Advancements Reloaded selection is read through a defensive reflection bridge to tolerate screen/widget API naming changes.
- Obsolete vanilla advancement-screen mixins have been removed.

## In-game configuration (1.5.0)

The mod exposes its existing `config/advancement_hud_tracker.json` settings through a Cloth Config screen. Install the same **Cloth Config API for Fabric 26.3** dependency retained from v1.4.0 and a **Mod Menu build compatible with Minecraft 26.4** alongside Fabric API. Then open **Mods → Advancement HUD Tracker → Configure** (the gear icon).

Settings are grouped into General, HUD Content, Position and Layout, Appearance, and Pin Button. Saving writes the same JSON config file used by previous versions, so existing settings and pinned advancements are preserved. Mod Menu is optional; without it, the mod continues to use the JSON config file.
