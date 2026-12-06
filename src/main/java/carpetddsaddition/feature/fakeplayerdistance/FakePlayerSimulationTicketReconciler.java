/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Decision policy for the native shared PLAYER_SIMULATION source ticket.
 * TicketStorage deduplicates tickets by type and level, so same-level
 * contributions from unrelated mods cannot be uniquely attributed.
 */
public final class FakePlayerSimulationTicketReconciler {
    public static final int NO_LEVEL = Integer.MIN_VALUE;

    private FakePlayerSimulationTicketReconciler() {}

    public static final class Decision {
        private final List<Integer> levelsToRemove;
        private final int levelToAdd;
        private final int nextRecordedLevel;
        private final boolean blockedByUnknown;

        private Decision(List<Integer> levelsToRemove, int levelToAdd,
                         int nextRecordedLevel, boolean blockedByUnknown) {
            this.levelsToRemove = Collections.unmodifiableList(new ArrayList<>(levelsToRemove));
            this.levelToAdd = levelToAdd;
            this.nextRecordedLevel = nextRecordedLevel;
            this.blockedByUnknown = blockedByUnknown;
        }

        public List<Integer> levelsToRemove() { return levelsToRemove; }
        public int levelToAdd() { return levelToAdd; }
        public int nextRecordedLevel() { return nextRecordedLevel; }
        public boolean blockedByUnknown() { return blockedByUnknown; }
    }

    public static Decision reconcile(boolean occupied, int baseline, int desired, int recorded,
                                     Iterable<Integer> presentLevels) {
        if (baseline < 0 || desired < 0) throw new IllegalArgumentException("negative ticket level");
        Objects.requireNonNull(presentLevels, "presentLevels");
        List<Integer> levels = new ArrayList<>();
        for (Integer level : presentLevels) levels.add(Objects.requireNonNull(level, "ticket level"));

        if (!occupied) {
            // Vanilla already tried to remove its baseline on last departure.
            // Release only our previously managed distinct custom level.
            List<Integer> remove = recorded != NO_LEVEL && recorded != baseline
                    && levels.contains(recorded) ? Collections.singletonList(recorded)
                    : Collections.emptyList();
            return new Decision(remove, NO_LEVEL, NO_LEVEL, false);
        }

        for (int level : levels) {
            if (level != baseline && level != recorded)
                return new Decision(Collections.emptyList(), NO_LEVEL, recorded, true);
        }
        // Never create an independent player source without Vanilla's first
        // baseline ticket, unless it is already recorded as ours.
        if (recorded == NO_LEVEL && !levels.contains(baseline))
            return new Decision(Collections.emptyList(), NO_LEVEL, NO_LEVEL, true);

        List<Integer> remove = new ArrayList<>();
        for (int level : levels) {
            if (level != desired) remove.add(level);
        }
        return new Decision(remove, levels.contains(desired) ? NO_LEVEL : desired, desired, false);
    }
}
