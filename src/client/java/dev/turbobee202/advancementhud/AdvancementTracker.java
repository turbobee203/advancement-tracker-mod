package dev.turbobee202.advancementhud;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class AdvancementTracker {
    private static Snapshot snapshot;

    private AdvancementTracker() {
    }

    public static void pin(AdvancementHolder holder) {
        TrackerConfig.INSTANCE.pinnedAdvancement = holder.id().toString();
        TrackerConfig.save();
        refresh(Minecraft.getInstance());
    }

    public static void unpin() {
        TrackerConfig.INSTANCE.pinnedAdvancement = "";
        TrackerConfig.save();
        snapshot = null;
    }

    public static boolean isPinned(AdvancementHolder holder) {
        return holder != null && holder.id().toString().equals(TrackerConfig.INSTANCE.pinnedAdvancement);
    }

    public static void toggle(AdvancementHolder holder) {
        if (isPinned(holder)) {
            unpin();
        } else {
            pin(holder);
        }
    }

    public static Snapshot getSnapshot() {
        return snapshot;
    }

    public static void tick(Minecraft client) {
        refresh(client);
    }

    private static void refresh(Minecraft client) {
        String idText = TrackerConfig.INSTANCE.pinnedAdvancement;
        if (idText == null || idText.isBlank() || client.player == null || client.getConnection() == null) {
            snapshot = null;
            return;
        }

        Identifier id = Identifier.tryParse(idText);
        if (id == null) {
            snapshot = null;
            return;
        }

        ClientAdvancements advancements = client.getConnection().getAdvancements();
        AdvancementHolder holder = advancements.get(id);
        if (holder == null) {
            snapshot = Snapshot.unavailable(idText);
            return;
        }

        Advancement definition = holder.value();
        AdvancementProgress progress = advancements.progress().get(holder);

        // On the client, Advancement.criteria() is intentionally empty because
        // criterion trigger definitions are not sent over the network. The
        // requirement groups do contain every criterion ID, and the progress
        // packet tells us which IDs have been completed.
        Set<String> allCriteria = new LinkedHashSet<>();
        for (List<String> requirementGroup : definition.requirements().requirements()) {
            allCriteria.addAll(requirementGroup);
        }

        Set<String> completed = new LinkedHashSet<>();
        if (progress != null) {
            for (String criterion : progress.getCompletedCriteria()) {
                completed.add(criterion);
                allCriteria.add(criterion);
            }
            for (String criterion : progress.getRemainingCriteria()) {
                allCriteria.add(criterion);
            }
        }

        List<String> remainingCriteria = new ArrayList<>();
        List<String> completedCriteria = new ArrayList<>();
        for (String criterion : allCriteria) {
            if (completed.contains(criterion)) {
                completedCriteria.add(criterion);
            } else {
                remainingCriteria.add(criterion);
            }
        }

        Comparator<String> alphabetical = String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder());
        if (TrackerConfig.INSTANCE.sortCriteriaAlphabetically) {
            remainingCriteria.sort(alphabetical);
            completedCriteria.sort(alphabetical);
        }

        int total = allCriteria.size();
        int finished = completedCriteria.size();
        boolean done = progress != null && progress.isDone();
        String title = Advancement.name(holder).getString();

        snapshot = new Snapshot(
                idText,
                title,
                finished,
                total,
                List.copyOf(remainingCriteria),
                List.copyOf(completedCriteria),
                done,
                false
        );
    }

    public record Snapshot(
            String id,
            String title,
            int completed,
            int total,
            List<String> remainingCriteria,
            List<String> completedCriteria,
            boolean done,
            boolean unavailable
    ) {
        public boolean isComplete() {
            return done || (total > 0 && completed >= total);
        }

        public static Snapshot unavailable(String id) {
            return new Snapshot(id, "Advancement unavailable", 0, 0, List.of(), List.of(), false, true);
        }
    }
}
