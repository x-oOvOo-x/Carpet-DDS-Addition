package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceProfileTest {
    @Test
    void inheritedProfileHasNoOverrides() {
        FakePlayerDistanceProfile profile = FakePlayerDistanceProfile.inherited();
        assertEquals(FakePlayerDistanceProfile.INHERIT, profile.loadingDistance());
        assertEquals(FakePlayerDistanceProfile.INHERIT, profile.simulationDistance());
        assertFalse(profile.hasLoadingOverride());
        assertFalse(profile.hasSimulationOverride());
        assertTrue(profile.isInherited());
    }

    @Test
    void updatesOneDistanceWithoutChangingTheOther() {
        FakePlayerDistanceProfile profile = FakePlayerDistanceProfile.inherited()
                .withLoadingDistance(6)
                .withSimulationDistance(4);
        assertEquals(6, profile.loadingDistance());
        assertEquals(4, profile.simulationDistance());
        assertEquals(6, profile.withSimulationDistance(8).loadingDistance());
        assertEquals(8, profile.withSimulationDistance(8).simulationDistance());
        assertEquals(4, profile.withLoadingDistance(3).simulationDistance());
    }

    @Test
    void resetRestoresBothFieldsToInheritance() {
        FakePlayerDistanceProfile profile = new FakePlayerDistanceProfile(6, 4);
        assertEquals(FakePlayerDistanceProfile.inherited(), profile.reset());
        assertTrue(profile.reset().isInherited());
    }

    @Test
    void rejectsValuesOutsideOverrideRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new FakePlayerDistanceProfile(-2, FakePlayerDistanceProfile.INHERIT));
        assertThrows(IllegalArgumentException.class,
                () -> new FakePlayerDistanceProfile(33, FakePlayerDistanceProfile.INHERIT));
        assertThrows(IllegalArgumentException.class,
                () -> new FakePlayerDistanceProfile(FakePlayerDistanceProfile.INHERIT, -2));
    }

    @Test
    void supportsValueEqualityForPersistenceAndChangeDetection() {
        assertEquals(new FakePlayerDistanceProfile(6, 4), new FakePlayerDistanceProfile(6, 4));
        assertEquals(new FakePlayerDistanceProfile(6, 4).hashCode(),
                new FakePlayerDistanceProfile(6, 4).hashCode());
        assertNotEquals(new FakePlayerDistanceProfile(6, 4), new FakePlayerDistanceProfile(6, 5));
    }
    @Test void zeroAndOneAreExplicitIndependentOverrides() {
        for (int radius : new int[]{0, 1}) {
            var profile = new FakePlayerDistanceProfile(radius, radius);
            assertTrue(profile.hasLoadingOverride());
            assertTrue(profile.hasSimulationOverride());
            assertFalse(profile.isInherited());
            assertEquals(radius, profile.withSimulationDistance(-1).loadingDistance());
            assertEquals(radius, profile.withLoadingDistance(-1).simulationDistance());
        }
    }
}
