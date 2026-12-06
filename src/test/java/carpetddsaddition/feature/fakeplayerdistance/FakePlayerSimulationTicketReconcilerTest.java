package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerSimulationTicketReconcilerTest {
    private static final int NONE = FakePlayerSimulationTicketReconciler.NO_LEVEL;

    private static FakePlayerSimulationTicketReconciler.Decision decide(
            boolean occupied, int baseline, int desired, int recorded, Integer... levels) {
        return FakePlayerSimulationTicketReconciler.reconcile(
                occupied, baseline, desired, recorded, Arrays.asList(levels));
    }

    @Test void initialNativeBaselineIsReplacedWithCustomLevel() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(true, 26, 29, NONE, 26);
        assertEquals(List.of(26), d.levelsToRemove());
        assertEquals(29, d.levelToAdd());
        assertEquals(29, d.nextRecordedLevel());
        assertFalse(d.blockedByUnknown());
    }

    @Test void realPlayerCanRestoreStrongestSharedSource() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(true, 26, 26, 29, 26, 29);
        assertEquals(List.of(29), d.levelsToRemove());
        assertEquals(NONE, d.levelToAdd());
        assertEquals(26, d.nextRecordedLevel());
    }

    @Test void unknownOccupiedLevelBlocksMutationWithoutLosingLedger() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(true, 26, 29, 29, 26, 29, 20);
        assertTrue(d.blockedByUnknown());
        assertTrue(d.levelsToRemove().isEmpty());
        assertEquals(NONE, d.levelToAdd());
        assertEquals(29, d.nextRecordedLevel());
    }

    @Test void lastPlayerLeavingCleansKnownTicketEvenBesideUnknownLevel() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(false, 26, 29, 29, 29, 20);
        assertEquals(List.of(29), d.levelsToRemove());
        assertEquals(NONE, d.levelToAdd());
        assertEquals(NONE, d.nextRecordedLevel());
    }

    @Test void emptySourceDropsLedgerEvenWhenNativeTicketAlreadyVanished() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(false, 26, 29, 29, 20);
        assertEquals(Collections.emptyList(), d.levelsToRemove());
        assertEquals(NONE, d.nextRecordedLevel());
    }

    @Test void sourceReconcilesAgainAfterUnknownLevelIsRemoved() {
        assertTrue(decide(true, 26, 29, 29, 26, 29, 20).blockedByUnknown());
        FakePlayerSimulationTicketReconciler.Decision d = decide(true, 26, 29, 29, 26, 29);
        assertFalse(d.blockedByUnknown());
        assertEquals(List.of(26), d.levelsToRemove());
        assertEquals(NONE, d.levelToAdd());
        assertEquals(29, d.nextRecordedLevel());
    }

    @Test void sameDistanceUpdateMustNotRebaseLiveCustomLevel() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(true, 26, 29, 29, 29);
        assertFalse(d.blockedByUnknown());
        assertTrue(d.levelsToRemove().isEmpty());
        assertEquals(29, d.nextRecordedLevel());
    }

    @Test void missingInitialVanillaBaselineFailsClosed() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(true, 26, 29, NONE, 20);
        assertTrue(d.blockedByUnknown());
        assertEquals(NONE, d.nextRecordedLevel());
    }

    @Test void emptySourceMustNotErasePotentialSharedVanillaBaseline() {
        FakePlayerSimulationTicketReconciler.Decision d = decide(false, 26, 29, 26, 26);
        assertTrue(d.levelsToRemove().isEmpty());
        assertEquals(NONE, d.nextRecordedLevel());
    }
}
