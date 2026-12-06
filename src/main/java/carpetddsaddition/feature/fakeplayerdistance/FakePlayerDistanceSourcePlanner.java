/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import java.util.Objects;
import java.util.OptionalInt;

/**
 * Reference calculation for a Vanilla player-loading source chunk.
 *
 * Input radii belong to eligible players in the SAME source chunk and world;
 * the caller must apply Vanilla's spectator/ignorePlayer eligibility first.
 * No state, ticket mutation or new loading source is created.
 */
public final class FakePlayerDistanceSourcePlanner {
    private FakePlayerDistanceSourcePlanner() {}

    /**
     * Return the strongest source contribution (lowest graph level), or empty
     * if no eligible player contributes. The eventual engine adapter must map
     * empty to its actual "no source" sentinel after verifying target bytecode.
     */
    public static OptionalInt minimumLevel(int serverRadius, Iterable<Integer> effectiveRadii) {
        Objects.requireNonNull(effectiveRadii, "effectiveRadii");
        if (serverRadius < 0) throw new IllegalArgumentException("serverRadius must be nonnegative");
        int level = Integer.MAX_VALUE;
        for (Integer radius : effectiveRadii) {
            int offset = FakePlayerDistanceCoverage.sourceLevel(
                    serverRadius, Objects.requireNonNull(radius, "radius"));
            level = Math.min(level, offset);
        }
        return level == Integer.MAX_VALUE ? OptionalInt.empty() : OptionalInt.of(level);
    }

    /**
     * An in-place distance edit can require a source-graph update even if no
     * player enters or leaves the chunk. This is only the decision oracle; the
     * Vanilla update/checkEdge invocation remains to be verified.
     */
    public static boolean sourceChanged(int oldServerRadius, Iterable<Integer> oldRadii,
                                        int newServerRadius, Iterable<Integer> newRadii) {
        return !minimumLevel(oldServerRadius, oldRadii)
                .equals(minimumLevel(newServerRadius, newRadii));
    }
}
