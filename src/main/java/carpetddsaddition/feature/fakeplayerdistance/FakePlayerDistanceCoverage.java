/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

/**
 * Stateless reference for a player's requested chunk coverage. This is NOT a
 * ticket manager and never adds, removes or caches Vanilla tickets.
 *
 * The caller must pass only Vanilla-eligible player contributors in the same
 * dimension. Portal, forced and other non-player tickets remain independent.
 */
public final class FakePlayerDistanceCoverage {
    public enum Change { NONE, ADD, REMOVE }

    public static final class Player {
        private final int chunkX, chunkZ, radius;

        public Player(int chunkX, int chunkZ, int radius) {
            if (radius < 0) throw new IllegalArgumentException("radius must be nonnegative");
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.radius = radius;
        }

        boolean covers(int x, int z) {
            return Math.abs((long) x - chunkX) <= radius
                    && Math.abs((long) z - chunkZ) <= radius;
        }
    }

    private FakePlayerDistanceCoverage() {}

    /**
     * Candidate input for Vanilla's existing distance graph: a smaller
     * effective radius starts farther from the source, while normal players
     * keep source level zero. No ticket is added or updated by this method.
     *
     * A future hook must first verify its graph threshold and re-scheduling
     * behavior for all affected Minecraft versions.
     */
    public static int sourceLevel(int serverRadius, int effectiveRadius) {
        if (serverRadius < 0 || effectiveRadius < 0 || effectiveRadius > serverRadius) {
            throw new IllegalArgumentException("expected 0 <= effectiveRadius <= serverRadius");
        }
        return serverRadius - effectiveRadius;
    }

    /**
     * 26.2 native PLAYER_LOADING graph may have a smaller threshold than
     * PlayerList's view distance. Never offset against a different limit:
     * doing so can eject the fake's own center ticket.
     *
     * A requested radius above the native threshold inherits that threshold.
     * This cannot expand Vanilla's graph beyond its existing upper bound.
     */
    public static int offsetForNativeTicketGraph(int nativeThreshold, int requestedRadius) {
        if (nativeThreshold < 0 || requestedRadius < 0)
            throw new IllegalArgumentException("ticket threshold and radius must be nonnegative");
        return nativeThreshold - Math.min(nativeThreshold, requestedRadius);
    }

    /**
     * Expand only the existing Vanilla player-ticket graph's working threshold
     * when a fake explicitly needs a larger (server-capped) radius.
     * Baseline players retain their own radius via compensated source levels.
     * Callers pass online, Vanilla-eligible fake overrides only.
     */
    public static int expandedGraphThreshold(int currentThreshold, int serverView, int requestedRadius) {
        if (currentThreshold < 0 || serverView < 0 || requestedRadius < 0)
            throw new IllegalArgumentException("distances must be nonnegative");
        return Math.max(currentThreshold, Math.min(serverView, requestedRadius));
    }

    public static boolean needsPlayerTicket(Iterable<Player> players, int chunkX, int chunkZ) {
        for (Player player : players) {
            if (player.covers(chunkX, chunkZ)) return true;
        }
        return false;
    }

    /** Computes the desired transition for one chunk, not a ticket mutation. */
    public static Change diff(Iterable<Player> before, Iterable<Player> after, int x, int z) {
        boolean wasNeeded = needsPlayerTicket(before, x, z);
        boolean needed = needsPlayerTicket(after, x, z);
        if (wasNeeded == needed) return Change.NONE;
        return needed ? Change.ADD : Change.REMOVE;
    }
}
