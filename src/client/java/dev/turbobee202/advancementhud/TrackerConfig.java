package dev.turbobee202.advancementhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public final class TrackerConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("Advancement HUD Tracker");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = Path.of("config", "advancement_hud_tracker.json");

    public static TrackerConfig INSTANCE = new TrackerConfig();

    // Saved advancement ID. Empty means that nothing is pinned.
    public String pinnedAdvancement = "";

    // General visibility.
    public boolean hudEnabled = true;
    public boolean showPinButton = true;
    public boolean hideHudWhenInMenus = true;
    public boolean hideWhenComplete = false;

    // Content.
    public boolean showTitle = true;
    public boolean showProgressText = true;
    public boolean showProgressBar = true;
    public boolean showRemainingCriteria = true;
    public boolean hideCompletedCriteria = true;
    public boolean sortCriteriaAlphabetically = true;
    public boolean showCompletedMessage = true;
    public int maxCriteriaLines = 8; // 0 = unlimited
    public String completedMessage = "All criteria complete!";
    public String moreCriteriaFormat = "… and %d more";

    // Layout. Anchors: TOP_LEFT, TOP_CENTER, TOP_RIGHT, CENTER_LEFT,
    // CENTER, CENTER_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT.
    public String anchor = "TOP_LEFT";
    public int offsetX = 12;
    public int offsetY = 12;
    public float hudScale = 1.0f;
    public int maxWidth = 300;
    public int padding = 8;
    public int lineSpacing = 2;

    // Appearance. Colors accept #RRGGBB or #AARRGGBB; background alpha is controlled separately.
    public boolean backgroundEnabled = true;
    public String backgroundColor = "#101010";
    public float backgroundOpacity = 0.72f;
    public boolean borderEnabled = true;
    public String borderColor = "#606060";
    public String titleColor = "#FFFFFF";
    public String progressColor = "#55FF55";
    public String criteriaColor = "#E0E0E0";
    public String completedCriteriaColor = "#777777";
    public String completedMessageColor = "#55FF55";
    public String progressBarBackgroundColor = "#404040";
    public boolean textShadow = true;
    public String bullet = "• ";
    public String completedPrefix = "✓ ";

    // Advancement-screen button placement.
    public int pinButtonWidth = 122;
    public int pinButtonHeight = 20;
    public int pinButtonMarginX = 8;
    public int pinButtonMarginY = 8;
    public String pinButtonLabel = "Pin selected";

    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (!Files.exists(FILE)) {
                INSTANCE = new TrackerConfig();
                save();
                return;
            }

            JsonObject defaults = JsonParser.parseString(GSON.toJson(new TrackerConfig())).getAsJsonObject();
            try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (parsed != null && parsed.isJsonObject()) {
                    for (var entry : parsed.getAsJsonObject().entrySet()) {
                        defaults.add(entry.getKey(), entry.getValue());
                    }
                }
            }
            TrackerConfig loaded = GSON.fromJson(defaults, TrackerConfig.class);
            INSTANCE = loaded == null ? new TrackerConfig() : loaded;
            INSTANCE.sanitize();
            save(); // Writes newly introduced defaults into older config files.
        } catch (Exception exception) {
            LOGGER.error("Could not read config; restoring defaults.", exception);
            try {
                if (Files.exists(FILE)) {
                    Files.move(FILE, FILE.resolveSibling(FILE.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException moveError) {
                LOGGER.warn("Could not preserve the broken config file.", moveError);
            }
            INSTANCE = new TrackerConfig();
            save();
        }
    }

    public static void save() {
        INSTANCE.sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException exception) {
            LOGGER.error("Could not save config to {}", FILE, exception);
        }
    }

    public void sanitize() {
        if (pinnedAdvancement == null) pinnedAdvancement = "";
        if (anchor == null || !anchor.matches("(?i)(TOP_LEFT|TOP_CENTER|TOP_RIGHT|CENTER_LEFT|CENTER|CENTER_RIGHT|BOTTOM_LEFT|BOTTOM_CENTER|BOTTOM_RIGHT)")) {
            anchor = "TOP_LEFT";
        }
        anchor = anchor.toUpperCase(Locale.ROOT);
        maxCriteriaLines = clamp(maxCriteriaLines, 0, 100);
        maxWidth = clamp(maxWidth, 100, 900);
        padding = clamp(padding, 0, 40);
        lineSpacing = clamp(lineSpacing, 0, 20);
        hudScale = clamp(hudScale, 0.5f, 3.0f);
        backgroundOpacity = clamp(backgroundOpacity, 0.0f, 1.0f);
        pinButtonWidth = clamp(pinButtonWidth, 80, 260);
        pinButtonHeight = clamp(pinButtonHeight, 16, 40);
        pinButtonMarginX = clamp(pinButtonMarginX, 0, 100);
        pinButtonMarginY = clamp(pinButtonMarginY, 0, 100);
        if (completedMessage == null) completedMessage = "All criteria complete!";
        if (moreCriteriaFormat == null) moreCriteriaFormat = "… and %d more";
        if (bullet == null) bullet = "• ";
        if (completedPrefix == null) completedPrefix = "✓ ";
        if (pinButtonLabel == null || pinButtonLabel.isBlank() || pinButtonLabel.equalsIgnoreCase("Pin hovered") || pinButtonLabel.equalsIgnoreCase("Pin clicked")) pinButtonLabel = "Pin selected";
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
