package dev.turbobee202.advancementhud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AdvancementHudRenderer {
    private AdvancementHudRenderer() {
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        TrackerConfig config = TrackerConfig.INSTANCE;
        Minecraft client = Minecraft.getInstance();
        AdvancementTracker.Snapshot snapshot = AdvancementTracker.getSnapshot();

        if (!config.hudEnabled || snapshot == null || client.player == null) return;
        if (client.gui != null && client.gui.hud.isHidden()) return;
        if (config.hideHudWhenInMenus && client.gui.screen() != null) return;
        if (config.hideWhenComplete && snapshot.isComplete()) return;

        List<Row> rows = buildRows(snapshot, config);
        if (rows.isEmpty() && !config.showProgressBar) return;

        float scale = config.hudScale;
        Font font = client.font;
        int guiWidth = Math.max(1, Math.round(graphics.guiWidth() / scale));
        int guiHeight = Math.max(1, Math.round(graphics.guiHeight() / scale));
        int textMaxWidth = Math.max(20, Math.min(config.maxWidth - config.padding * 2, guiWidth - config.padding * 2));

        int contentWidth = 0;
        for (Row row : rows) {
            if (!row.progressBar) {
                row.text = ellipsize(font, row.text, textMaxWidth);
                contentWidth = Math.max(contentWidth, font.width(row.text));
            }
        }
        int boxWidth = Math.min(config.maxWidth, contentWidth + config.padding * 2);
        boxWidth = Math.max(boxWidth, Math.min(config.maxWidth, config.padding * 2 + 36));
        boxWidth = Math.min(boxWidth, guiWidth);

        int rowHeight = font.lineHeight + config.lineSpacing;
        int contentHeight = 0;
        boolean hasBar = rows.stream().anyMatch(row -> row.progressBar);
        for (Row row : rows) {
            contentHeight += row.progressBar ? 6 + config.lineSpacing : rowHeight;
        }
        int boxHeight = config.padding * 2 + Math.max(0, contentHeight - config.lineSpacing);

        graphics.pose().pushMatrix();
        graphics.pose().scale(scale, scale);

        int x = horizontalPosition(config.anchor, guiWidth, boxWidth, config.offsetX);
        int y = verticalPosition(config.anchor, guiHeight, boxHeight, config.offsetY);
        x = Math.max(0, Math.min(guiWidth - boxWidth, x));
        y = Math.max(0, Math.min(guiHeight - boxHeight, y));

        if (config.backgroundEnabled) {
            graphics.fill(x, y, x + boxWidth, y + boxHeight, withOpacity(parseColor(config.backgroundColor, 0x00101010), config.backgroundOpacity));
        }
        if (config.borderEnabled) {
            graphics.outline(x, y, boxWidth, boxHeight, parseColor(config.borderColor, 0xFF606060));
        }

        int cursorY = y + config.padding;
        for (Row row : rows) {
            if (row.progressBar) {
                int barX = x + config.padding;
                int barWidth = Math.max(12, boxWidth - config.padding * 2);
                int barY = cursorY + 1;
                graphics.fill(barX, barY, barX + barWidth, barY + 4, parseColor(config.progressBarBackgroundColor, 0xFF404040));
                if (snapshot.total() > 0) {
                    int fillWidth = Math.round(barWidth * (snapshot.completed() / (float) snapshot.total()));
                    if (fillWidth > 0) {
                        graphics.fill(barX, barY, barX + fillWidth, barY + 4, parseColor(config.progressColor, 0xFF55FF55));
                    }
                }
                cursorY += 6 + config.lineSpacing;
            } else {
                graphics.text(font, row.text, x + config.padding, cursorY, parseColor(row.color, 0xFFFFFFFF), config.textShadow);
                cursorY += rowHeight;
            }
        }

        graphics.pose().popMatrix();
    }

    private static List<Row> buildRows(AdvancementTracker.Snapshot snapshot, TrackerConfig config) {
        List<Row> rows = new ArrayList<>();
        if (config.showTitle && !snapshot.title().isBlank()) {
            rows.add(new Row(snapshot.title(), config.titleColor, false));
        }
        if (config.showProgressText && !snapshot.unavailable()) {
            rows.add(new Row(snapshot.completed() + "/" + snapshot.total() + " criteria", config.progressColor, false));
        }
        if (config.showProgressBar && !snapshot.unavailable()) {
            rows.add(new Row("", config.progressColor, true));
        }

        if (config.showRemainingCriteria && !snapshot.unavailable()) {
            List<String> displayCriteria = new ArrayList<>();
            List<Boolean> isCompleted = new ArrayList<>();
            if (!config.hideCompletedCriteria) {
                List<String> combined = new ArrayList<>(snapshot.remainingCriteria());
                combined.addAll(snapshot.completedCriteria());
                if (config.sortCriteriaAlphabetically) {
                    combined.sort(String.CASE_INSENSITIVE_ORDER.thenComparing(java.util.Comparator.naturalOrder()));
                }
                for (String criterion : combined) {
                    displayCriteria.add(criterion);
                    isCompleted.add(snapshot.completedCriteria().contains(criterion));
                }
            } else {
                displayCriteria.addAll(snapshot.remainingCriteria());
                for (int i = 0; i < displayCriteria.size(); i++) isCompleted.add(false);
            }

            if (displayCriteria.isEmpty()) {
                if (snapshot.isComplete() && config.showCompletedMessage) {
                    rows.add(new Row(config.completedMessage, config.completedMessageColor, false));
                }
            } else {
                int count = config.maxCriteriaLines == 0 ? displayCriteria.size() : Math.min(config.maxCriteriaLines, displayCriteria.size());
                for (int i = 0; i < count; i++) {
                    boolean done = isCompleted.get(i);
                    String prefix = done ? config.completedPrefix : config.bullet;
                    rows.add(new Row(prefix + displayCriteria.get(i), done ? config.completedCriteriaColor : config.criteriaColor, false));
                }
                int hidden = displayCriteria.size() - count;
                if (hidden > 0) {
                    String more;
                    try {
                        more = String.format(Locale.ROOT, config.moreCriteriaFormat, hidden);
                    } catch (RuntimeException ignored) {
                        more = "… and " + hidden + " more";
                    }
                    rows.add(new Row(more, config.completedCriteriaColor, false));
                }
            }
        }
        return rows;
    }

    private static int horizontalPosition(String anchor, int screenWidth, int boxWidth, int offset) {
        return switch (anchor) {
            case "TOP_CENTER", "CENTER", "BOTTOM_CENTER" -> (screenWidth - boxWidth) / 2 + offset;
            case "TOP_RIGHT", "CENTER_RIGHT", "BOTTOM_RIGHT" -> screenWidth - boxWidth - offset;
            default -> offset;
        };
    }

    private static int verticalPosition(String anchor, int screenHeight, int boxHeight, int offset) {
        return switch (anchor) {
            case "CENTER_LEFT", "CENTER", "CENTER_RIGHT" -> (screenHeight - boxHeight) / 2 + offset;
            case "BOTTOM_LEFT", "BOTTOM_CENTER", "BOTTOM_RIGHT" -> screenHeight - boxHeight - offset;
            default -> offset;
        };
    }

    private static String ellipsize(Font font, String input, int maxWidth) {
        if (font.width(input) <= maxWidth) return input;
        String value = input;
        while (!value.isEmpty() && font.width(value + "…") > maxWidth) {
            value = value.substring(0, value.length() - 1);
        }
        return value.isEmpty() ? "…" : value + "…";
    }

    private static int parseColor(String value, int fallback) {
        if (value == null) return fallback;
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        try {
            long parsed = Long.parseLong(hex, 16);
            if (hex.length() == 8) return (int) parsed;
            if (hex.length() == 6) return 0xFF000000 | (int) parsed;
        } catch (NumberFormatException ignored) {
            // Use the configured default when an invalid hex color is encountered.
        }
        return fallback;
    }

    private static int withOpacity(int color, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * 255.0f)));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static final class Row {
        private String text;
        private final String color;
        private final boolean progressBar;

        private Row(String text, String color, boolean progressBar) {
            this.text = text;
            this.color = color;
            this.progressBar = progressBar;
        }
    }
}
