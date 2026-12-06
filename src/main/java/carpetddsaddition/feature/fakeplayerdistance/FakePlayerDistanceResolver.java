/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

/**
 * Version-neutral configured/effective distance semantics. This class does
 * not create tickets, move players, or mutate global server distances.
 */
public final class FakePlayerDistanceResolver {
    public static final class Result {
        private final int loadingConfigured, loadingEffective;
        private final int simulationConfigured, simulationEffective;
        private final boolean loadingSaved, simulationSaved, simulationSupported;

        private Result(FakePlayerDistanceProfile profile, int loadingEffective, int simulationEffective,
                       boolean loadingSaved, boolean simulationSaved, boolean simulationSupported) {
            loadingConfigured = profile.loadingDistance();
            simulationConfigured = profile.simulationDistance();
            this.loadingEffective = loadingEffective;
            this.simulationEffective = simulationEffective;
            this.loadingSaved = loadingSaved;
            this.simulationSaved = simulationSaved;
            this.simulationSupported = simulationSupported;
        }

        public int loadingConfigured() { return loadingConfigured; }
        public int loadingEffective() { return loadingEffective; }
        public boolean loadingFromSaved() { return loadingSaved; }
        public boolean simulationSupported() { return simulationSupported; }
        public int simulationConfigured() { return simulationConfigured; }
        public int simulationEffective() { return simulationEffective; }
        public boolean simulationFromSaved() { return simulationSaved; }
    }

    private FakePlayerDistanceResolver() {}

    public static Result resolve(boolean ruleEnabled, boolean carpetFake,
                                 FakePlayerDistanceProfile savedProfile, int serverLoading,
                                 int serverSimulation, boolean simulationSupported) {
        if (serverLoading < 0 || (simulationSupported && serverSimulation < 0)) {
            throw new IllegalArgumentException("Server distance must not be negative");
        }
        FakePlayerDistanceProfile profile = savedProfile == null
                ? FakePlayerDistanceProfile.inherited() : savedProfile;
        boolean enabled = ruleEnabled && carpetFake;
        boolean useLoading = enabled && profile.hasLoadingOverride();
        boolean useSimulation = enabled && simulationSupported && profile.hasSimulationOverride();
        int effectiveLoading = useLoading ? Math.min(profile.loadingDistance(), serverLoading) : serverLoading;
        int effectiveSimulation = !simulationSupported ? FakePlayerDistanceProfile.INHERIT
                : useSimulation ? Math.min(profile.simulationDistance(), serverSimulation) : serverSimulation;
        return new Result(profile, effectiveLoading, effectiveSimulation,
                useLoading, useSimulation, simulationSupported);
    }
}
