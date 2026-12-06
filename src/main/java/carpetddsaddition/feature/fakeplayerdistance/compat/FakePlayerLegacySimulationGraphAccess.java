package carpetddsaddition.feature.fakeplayerdistance.compat;

/** Updates the existing Vanilla TickingTracker sources on MC 1.21.4. */
public interface FakePlayerLegacySimulationGraphAccess {
    void dds$bindOwner(FakePlayerLegacySimulationOwnerAccess owner);
    void dds$refreshSource(long chunk);
    void dds$refreshAllSources();
    void dds$restoreManagedSources();
}
