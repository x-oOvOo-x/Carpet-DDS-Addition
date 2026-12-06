package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceStateTest {
    @AfterEach void clear() { FakePlayerDistanceStore.clearForWorldChange(); }

    @Test void independentUuidOverridesAndInheritance() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        assertTrue(FakePlayerDistanceStore.put(a, new FakePlayerDistanceProfile(4, 6), " bot "));
        assertTrue(FakePlayerDistanceStore.put(b, new FakePlayerDistanceProfile(8, -1), "second"));
        assertEquals(4, FakePlayerDistanceStore.profile(a).loadingDistance());
        assertEquals(8, FakePlayerDistanceStore.profile(b).loadingDistance());
        assertEquals("bot", FakePlayerDistanceStore.find(a).lastKnownName());
        assertFalse(FakePlayerDistanceStore.put(a, new FakePlayerDistanceProfile(4, 6), "bot"));
        assertTrue(FakePlayerDistanceStore.put(a, FakePlayerDistanceProfile.inherited(), "bot"));
        assertTrue(FakePlayerDistanceStore.profile(a).isInherited());
        assertNull(FakePlayerDistanceStore.find(a));
        assertEquals(8, FakePlayerDistanceStore.profile(b).loadingDistance());
    }

    @Test void loadingWorldReplacesOldProfilesAndPrunesInheritedEntries() {
        UUID oldId = UUID.randomUUID(), newId = UUID.randomUUID();
        FakePlayerDistanceStore.put(oldId, new FakePlayerDistanceProfile(2, 2), "old");
        FakePlayerDistanceStore.replaceFromLoad(Collections.singletonMap(newId,
                new FakePlayerDistanceStore.Entry(new FakePlayerDistanceProfile(5, -1), "new")));
        assertTrue(FakePlayerDistanceStore.profile(oldId).isInherited());
        Map<UUID, FakePlayerDistanceStore.Entry> snapshot = FakePlayerDistanceStore.snapshot();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        assertEquals(5, FakePlayerDistanceStore.profile(newId).loadingDistance());
        FakePlayerDistanceStore.replaceFromLoad(Collections.singletonMap(newId,
                new FakePlayerDistanceStore.Entry(FakePlayerDistanceProfile.inherited(), "new")));
        assertTrue(FakePlayerDistanceStore.snapshot().isEmpty());
    }

    @Test void storedOverridesAreCappedByServerWithoutChangingConfiguredValue() {
        FakePlayerDistanceResolver.Result capped = FakePlayerDistanceResolver.resolve(
                true, true, new FakePlayerDistanceProfile(12, 7), 8, 5, true);
        assertEquals(12, capped.loadingConfigured());
        assertEquals(8, capped.loadingEffective());
        assertEquals(5, capped.simulationEffective());
        assertTrue(capped.loadingFromSaved());
        assertTrue(capped.simulationFromSaved());
        FakePlayerDistanceResolver.Result raised = FakePlayerDistanceResolver.resolve(
                true, true, new FakePlayerDistanceProfile(12, 7), 16, 10, true);
        assertEquals(12, raised.loadingEffective());
        assertEquals(7, raised.simulationEffective());
    }

    @Test void disablingTheRuleOrHandlingARealPlayerRetainsTheProfileButUsesServer() {
        FakePlayerDistanceProfile stored = new FakePlayerDistanceProfile(2, 3);
        for (boolean enabled : new boolean[]{true, false}) {
            FakePlayerDistanceResolver.Result result = FakePlayerDistanceResolver.resolve(
                    enabled, false, stored, 10, 9, true);
            assertEquals(10, result.loadingEffective());
            assertEquals(9, result.simulationEffective());
            assertFalse(result.loadingFromSaved());
            assertEquals(2, result.loadingConfigured());
        }
        FakePlayerDistanceResolver.Result off = FakePlayerDistanceResolver.resolve(
                false, true, stored, 10, 9, true);
        assertEquals(10, off.loadingEffective());
        assertFalse(off.simulationFromSaved());
    }

    @Test void inheritedValuesTrackCurrentServerAndLegacyVersionsHideSimulation() {
        FakePlayerDistanceProfile profile = new FakePlayerDistanceProfile(-1, 4);
        FakePlayerDistanceResolver.Result current = FakePlayerDistanceResolver.resolve(
                true, true, profile, 12, 8, true);
        assertEquals(12, current.loadingEffective());
        assertEquals(4, current.simulationEffective());
        assertFalse(current.loadingFromSaved());
        FakePlayerDistanceResolver.Result old = FakePlayerDistanceResolver.resolve(
                true, true, profile, 12, 8, false);
        assertFalse(old.simulationSupported());
        assertEquals(FakePlayerDistanceProfile.INHERIT, old.simulationEffective());
        assertFalse(old.simulationFromSaved());
    }
    @Test void zeroRemainsExplicitThroughStoreAndResolver() {
        UUID id = UUID.randomUUID();
        var profile = new FakePlayerDistanceProfile(0, 0);
        assertTrue(FakePlayerDistanceStore.put(id, profile, "bot"));
        assertEquals(profile, FakePlayerDistanceStore.profile(id));
        var result = FakePlayerDistanceResolver.resolve(true, true, profile, 12, 5, true);
        assertEquals(0, result.loadingEffective());
        assertEquals(0, result.simulationEffective());
        assertTrue(result.loadingFromSaved());
        assertTrue(result.simulationFromSaved());
        assertEquals(12, FakePlayerDistanceResolver.resolve(false, true, profile, 12, 5, true).loadingEffective());
    }
}
