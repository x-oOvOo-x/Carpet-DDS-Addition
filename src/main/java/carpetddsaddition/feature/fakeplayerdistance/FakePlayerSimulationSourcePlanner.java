/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import java.util.Objects;
import java.util.OptionalInt;

/** The strongest Vanilla PLAYER_SIMULATION contribution at one source Chunk. */
public final class FakePlayerSimulationSourcePlanner {
    private FakePlayerSimulationSourcePlanner() {}

    public static final class Contributor {
        private final boolean fake;
        private final int override;

        public Contributor(boolean fake, int override) {
            if (override != FakePlayerDistanceProfile.INHERIT
                    && (override < FakePlayerDistanceProfile.MIN_DISTANCE
                        || override > FakePlayerDistanceProfile.MAX_DISTANCE))
                throw new IllegalArgumentException("Invalid simulation override: " + override);
            this.fake = fake;
            this.override = override;
        }

        public int effectiveRadius(int serverRadius, boolean ruleEnabled) {
            return fake && ruleEnabled && override != FakePlayerDistanceProfile.INHERIT
                    ? Math.min(serverRadius, override) : serverRadius;
        }
    }

    /** Reweights an existing native PLAYER ticket without mutating ticket ownership. */
    public static int weightedNativeSourceLevel(int noSource, int playerLevel, int otherLevel,
                                                int serverRadius, int effectiveRadius) {
        if (noSource < 0 || playerLevel < 0 || otherLevel < 0 || serverRadius < 0
                || effectiveRadius < 0 || effectiveRadius > serverRadius)
            throw new IllegalArgumentException("Invalid legacy source level");
        return Math.min(otherLevel, Math.min(noSource,
                playerLevel + serverRadius - effectiveRadius));
    }

    /** Empty indicates that no player occupies this source Chunk. */
    public static OptionalInt desiredRadius(int serverRadius, boolean ruleEnabled,
                                            Iterable<Contributor> players) {
        if (serverRadius < 0) throw new IllegalArgumentException("negative server radius");
        Objects.requireNonNull(players, "players");
        int maximum = -1;
        for (Contributor player : players)
            maximum = Math.max(maximum, Objects.requireNonNull(player).effectiveRadius(serverRadius, ruleEnabled));
        return maximum < 0 ? OptionalInt.empty() : OptionalInt.of(maximum);
    }

    /** Use the actual ENTITY_TICKING level supplied by the target Minecraft version. */
    public static int ticketLevel(int nativeEntityTickingLevel, int radius) {
        if (nativeEntityTickingLevel < 0 || radius < 0)
            throw new IllegalArgumentException("negative native level or radius");
        return Math.max(0, nativeEntityTickingLevel - radius);
    }

    public static OptionalInt desiredTicketLevel(int nativeEntityTickingLevel, int serverRadius,
                                                 boolean ruleEnabled, Iterable<Contributor> players) {
        OptionalInt radius = desiredRadius(serverRadius, ruleEnabled, players);
        return radius.isPresent()
                ? OptionalInt.of(ticketLevel(nativeEntityTickingLevel, radius.getAsInt()))
                : OptionalInt.empty();
    }
}
