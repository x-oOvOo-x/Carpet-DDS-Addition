/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

/**
 * Immutable per-fake-player distance overrides.
 *
 * <p>An override of {@link #INHERIT} means the corresponding value comes from
 * the server. This type deliberately does not calculate effective values or
 * touch Minecraft's chunk system; those operations belong to the runtime
 * compatibility layer.</p>
 */
public final class FakePlayerDistanceProfile {
    public static final int INHERIT = -1;
    public static final int MIN_DISTANCE = 0;
    public static final int MAX_DISTANCE = 32;

    private final int loadingDistance;
    private final int simulationDistance;

    public FakePlayerDistanceProfile(int loadingDistance, int simulationDistance) {
        validate(loadingDistance, "loadingDistance");
        validate(simulationDistance, "simulationDistance");
        this.loadingDistance = loadingDistance;
        this.simulationDistance = simulationDistance;
    }

    public static FakePlayerDistanceProfile inherited() {
        return new FakePlayerDistanceProfile(INHERIT, INHERIT);
    }

    public int loadingDistance() { return loadingDistance; }
    public int simulationDistance() { return simulationDistance; }
    public boolean hasLoadingOverride() { return loadingDistance != INHERIT; }
    public boolean hasSimulationOverride() { return simulationDistance != INHERIT; }
    public boolean isInherited() { return !hasLoadingOverride() && !hasSimulationOverride(); }

    public FakePlayerDistanceProfile withLoadingDistance(int value) {
        return new FakePlayerDistanceProfile(value, simulationDistance);
    }

    public FakePlayerDistanceProfile withSimulationDistance(int value) {
        return new FakePlayerDistanceProfile(loadingDistance, value);
    }

    public FakePlayerDistanceProfile reset() { return inherited(); }

    private static void validate(int value, String name) {
        if (value != INHERIT && (value < MIN_DISTANCE || value > MAX_DISTANCE)) {
            throw new IllegalArgumentException(name + " must be INHERIT (-1) or between "
                    + MIN_DISTANCE + " and " + MAX_DISTANCE + ": " + value);
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof FakePlayerDistanceProfile)) return false;
        FakePlayerDistanceProfile that = (FakePlayerDistanceProfile) other;
        return loadingDistance == that.loadingDistance
                && simulationDistance == that.simulationDistance;
    }

    @Override
    public int hashCode() { return 31 * loadingDistance + simulationDistance; }

    @Override
    public String toString() {
        return "FakePlayerDistanceProfile{loading=" + loadingDistance
                + ", simulation=" + simulationDistance + '}';
    }
}
