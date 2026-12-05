package dev.turbobee202.advancementhud;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;

/** Builds the in-game settings screen over the mod's existing JSON config. */
public final class AdvancementHudConfigScreen {
    private AdvancementHudConfigScreen() {
    }

    public static Screen create(Screen parent) {
        TrackerConfig config = TrackerConfig.INSTANCE;

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Advancement HUD Tracker Settings"))
                .setSavingRunnable(TrackerConfig::save);

        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
        addBoolean(general, entries, "Enable HUD", "Turns the advancement tracker HUD on or off.",
                config.hudEnabled, true, value -> config.hudEnabled = value);
        addBoolean(general, entries, "Show pin button", "Shows the pin button on supported advancement screens.",
                config.showPinButton, true, value -> config.showPinButton = value);
        addBoolean(general, entries, "Hide HUD in menus", "Hides the tracker while a screen or menu is open.",
                config.hideHudWhenInMenus, true, value -> config.hideHudWhenInMenus = value);
        addBoolean(general, entries, "Hide HUD when complete", "Hides the tracker after every criterion is completed.",
                config.hideWhenComplete, false, value -> config.hideWhenComplete = value);

        ConfigCategory content = builder.getOrCreateCategory(Component.literal("HUD Content"));
        addBoolean(content, entries, "Show advancement title", "Displays the name of the pinned advancement.",
                config.showTitle, true, value -> config.showTitle = value);
        addBoolean(content, entries, "Show progress text", "Displays the completed criteria count, such as 4/10.",
                config.showProgressText, true, value -> config.showProgressText = value);
        addBoolean(content, entries, "Show progress bar", "Displays a bar representing advancement progress.",
                config.showProgressBar, true, value -> config.showProgressBar = value);
        addBoolean(content, entries, "Show remaining criteria", "Lists the criteria for the pinned advancement.",
                config.showRemainingCriteria, true, value -> config.showRemainingCriteria = value);
        addBoolean(content, entries, "Hide completed criteria", "Removes completed criteria from the list.",
                config.hideCompletedCriteria, true, value -> config.hideCompletedCriteria = value);
        addBoolean(content, entries, "Sort criteria alphabetically", "Sorts the displayed criteria from A to Z.",
                config.sortCriteriaAlphabetically, true, value -> config.sortCriteriaAlphabetically = value);
        addBoolean(content, entries, "Show completion message", "Displays a message when all criteria are complete.",
                config.showCompletedMessage, true, value -> config.showCompletedMessage = value);
        addInt(content, entries, "Maximum criteria lines", "Maximum number of criteria lines. Set to 0 to show every criterion.",
                config.maxCriteriaLines, 8, 0, 100, value -> config.maxCriteriaLines = value);
        addString(content, entries, "Completion message", "Text shown when the advancement is complete.",
                config.completedMessage, "All criteria complete!", value -> config.completedMessage = value);
        addString(content, entries, "More criteria format", "Format for the hidden-criteria count. Use %d where the number should appear.",
                config.moreCriteriaFormat, "… and %d more", value -> config.moreCriteriaFormat = value);
        addString(content, entries, "Criteria bullet", "Prefix added before each remaining criterion.",
                config.bullet, "• ", value -> config.bullet = value);
        addString(content, entries, "Completed prefix", "Prefix added before completed criteria when they are shown.",
                config.completedPrefix, "✓ ", value -> config.completedPrefix = value);

        ConfigCategory layout = builder.getOrCreateCategory(Component.literal("Position and Layout"));
        addAnchor(layout, entries, config);
        addInt(layout, entries, "Horizontal offset", "Moves the HUD horizontally from its selected anchor.",
                config.offsetX, 12, -1000, 1000, value -> config.offsetX = value);
        addInt(layout, entries, "Vertical offset", "Moves the HUD vertically from its selected anchor.",
                config.offsetY, 12, -1000, 1000, value -> config.offsetY = value);
        addFloat(layout, entries, "HUD scale", "Scales the entire tracker. Allowed range: 0.5x to 3.0x.",
                config.hudScale, 1.0f, 0.5f, 3.0f, value -> config.hudScale = value);
        addInt(layout, entries, "Maximum width", "Maximum width of the HUD panel in pixels.",
                config.maxWidth, 300, 100, 900, value -> config.maxWidth = value);
        addInt(layout, entries, "Panel padding", "Space between the panel edge and its contents.",
                config.padding, 8, 0, 40, value -> config.padding = value);
        addInt(layout, entries, "Line spacing", "Extra vertical space between HUD rows.",
                config.lineSpacing, 2, 0, 20, value -> config.lineSpacing = value);

        ConfigCategory appearance = builder.getOrCreateCategory(Component.literal("Appearance"));
        addBoolean(appearance, entries, "Enable background", "Draws a background behind the HUD.",
                config.backgroundEnabled, true, value -> config.backgroundEnabled = value);
        addString(appearance, entries, "Background color", "Hex color in #RRGGBB or #AARRGGBB format.",
                config.backgroundColor, "#101010", value -> config.backgroundColor = value);
        addFloat(appearance, entries, "Background opacity", "Background opacity from fully transparent (0) to opaque (1).",
                config.backgroundOpacity, 0.72f, 0.0f, 1.0f, value -> config.backgroundOpacity = value);
        addBoolean(appearance, entries, "Enable border", "Draws an outline around the HUD panel.",
                config.borderEnabled, true, value -> config.borderEnabled = value);
        addString(appearance, entries, "Border color", "Hex color in #RRGGBB or #AARRGGBB format.",
                config.borderColor, "#606060", value -> config.borderColor = value);
        addString(appearance, entries, "Title color", "Hex color for the advancement title.",
                config.titleColor, "#FFFFFF", value -> config.titleColor = value);
        addString(appearance, entries, "Progress color", "Hex color for the progress text and filled progress bar.",
                config.progressColor, "#55FF55", value -> config.progressColor = value);
        addString(appearance, entries, "Remaining criteria color", "Hex color for incomplete criteria.",
                config.criteriaColor, "#E0E0E0", value -> config.criteriaColor = value);
        addString(appearance, entries, "Completed criteria color", "Hex color for completed criteria and the extra-criteria line.",
                config.completedCriteriaColor, "#777777", value -> config.completedCriteriaColor = value);
        addString(appearance, entries, "Completion message color", "Hex color for the completion message.",
                config.completedMessageColor, "#55FF55", value -> config.completedMessageColor = value);
        addString(appearance, entries, "Progress bar background color", "Hex color for the unfilled part of the progress bar.",
                config.progressBarBackgroundColor, "#404040", value -> config.progressBarBackgroundColor = value);
        addBoolean(appearance, entries, "Text shadow", "Draws a shadow behind HUD text for readability.",
                config.textShadow, true, value -> config.textShadow = value);

        ConfigCategory pinButton = builder.getOrCreateCategory(Component.literal("Pin Button"));
        addString(pinButton, entries, "Button label", "Text displayed on the advancement-screen pin button.",
                config.pinButtonLabel, "Pin selected", value -> config.pinButtonLabel = value);
        addInt(pinButton, entries, "Button width", "Width of the pin button in pixels.",
                config.pinButtonWidth, 122, 80, 260, value -> config.pinButtonWidth = value);
        addInt(pinButton, entries, "Button height", "Height of the pin button in pixels.",
                config.pinButtonHeight, 20, 16, 40, value -> config.pinButtonHeight = value);
        addInt(pinButton, entries, "Horizontal margin", "Horizontal spacing between the pin button and the screen edge.",
                config.pinButtonMarginX, 8, 0, 100, value -> config.pinButtonMarginX = value);
        addInt(pinButton, entries, "Vertical margin", "Vertical spacing between the pin button and the top of the screen.",
                config.pinButtonMarginY, 8, 0, 100, value -> config.pinButtonMarginY = value);

        return builder.build();
    }

    private static void addBoolean(ConfigCategory category, ConfigEntryBuilder entries,
                                   String name, String tooltip, boolean current, boolean defaultValue,
                                   Consumer<Boolean> save) {
        category.addEntry(entries.startBooleanToggle(label(name), current)
                .setDefaultValue(defaultValue)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addInt(ConfigCategory category, ConfigEntryBuilder entries,
                               String name, String tooltip, int current, int defaultValue,
                               int min, int max, Consumer<Integer> save) {
        category.addEntry(entries.startIntField(label(name), current)
                .setDefaultValue(defaultValue)
                .setMin(min)
                .setMax(max)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addFloat(ConfigCategory category, ConfigEntryBuilder entries,
                                 String name, String tooltip, float current, float defaultValue,
                                 float min, float max, Consumer<Float> save) {
        category.addEntry(entries.startFloatField(label(name), current)
                .setDefaultValue(defaultValue)
                .setMin(min)
                .setMax(max)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addString(ConfigCategory category, ConfigEntryBuilder entries,
                                  String name, String tooltip, String current, String defaultValue,
                                  Consumer<String> save) {
        category.addEntry(entries.startStrField(label(name), current == null ? defaultValue : current)
                .setDefaultValue(defaultValue)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addAnchor(ConfigCategory category, ConfigEntryBuilder entries, TrackerConfig config) {
        Anchor current;
        try {
            current = Anchor.valueOf(config.anchor.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException ignored) {
            current = Anchor.TOP_LEFT;
        }

        category.addEntry(entries.startEnumSelector(label("HUD anchor"), Anchor.class, current)
                .setDefaultValue(Anchor.TOP_LEFT)
                .setTooltip(help("Choose which screen corner or edge the HUD is positioned against."))
                .setSaveConsumer(value -> config.anchor = value.name())
                .build());
    }

    private static Component label(String value) {
        return Component.literal(value);
    }

    private static Component[] help(String value) {
        return new Component[]{Component.literal(value)};
    }

    private enum Anchor {
        TOP_LEFT,
        TOP_CENTER,
        TOP_RIGHT,
        CENTER_LEFT,
        CENTER,
        CENTER_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_CENTER,
        BOTTOM_RIGHT
    }
}
