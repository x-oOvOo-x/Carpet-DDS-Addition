package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.util.List;

import static carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceCoverage.Change.*;
import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceCoverageTest {
    private static FakePlayerDistanceCoverage.Player player(int x, int z, int radius) {
        return new FakePlayerDistanceCoverage.Player(x, z, radius);
    }

    @Test void edgesAreInclusiveAndCoordinateArithmeticCannotOverflow() {
        var center = List.of(player(0, 0, 2));
        assertTrue(FakePlayerDistanceCoverage.needsPlayerTicket(center, 2, -2));
        assertFalse(FakePlayerDistanceCoverage.needsPlayerTicket(center, 3, -2));
        assertFalse(FakePlayerDistanceCoverage.needsPlayerTicket(
                List.of(player(Integer.MIN_VALUE, Integer.MIN_VALUE, 32)),
                Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> player(0, 0, -1));
    }

    @Test void shrinkingOneFakeCannotRemoveChunkStillCoveredByOtherFake() {
        var oldPlayers = List.of(player(0, 0, 8), player(2, 0, 5));
        var newPlayers = List.of(player(0, 0, 2), player(2, 0, 5));
        assertEquals(NONE, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, 6, 0));
        assertEquals(REMOVE, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, -6, 0));
        assertEquals(NONE, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, 2, 0));
    }

    @Test void realPlayerRemainsAnIndependentVanillaContributor() {
        var oldPlayers = List.of(player(0, 0, 10), player(1, 0, 10));
        var newPlayers = List.of(player(0, 0, 2), player(1, 0, 10));
        assertEquals(NONE, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, 8, 0));
        assertEquals(REMOVE, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, -10, 0));
    }

    @Test void removalAndResummonHaveNoGhostPlayerCoverage() {
        var oldPlayers = List.of(player(0, 0, 3));
        assertEquals(REMOVE, FakePlayerDistanceCoverage.diff(oldPlayers, List.of(), 2, 2));
        assertEquals(NONE, FakePlayerDistanceCoverage.diff(oldPlayers, List.of(), 4, 4));
        assertEquals(ADD, FakePlayerDistanceCoverage.diff(List.of(), oldPlayers, 2, 2));
    }

    @Test void movementRefreshesBothEdgesOfNativeCoverage() {
        var oldPlayers = List.of(player(0, 0, 2));
        var newPlayers = List.of(player(1, 0, 2));
        assertEquals(REMOVE, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, -2, 0));
        assertEquals(ADD, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, 3, 0));
        assertEquals(NONE, FakePlayerDistanceCoverage.diff(oldPlayers, newPlayers, 1, 1));
    }

    @Test void ruleOffAndServerCapChangesAreExplicitInputsNotCachedState() {
        var reduced = List.of(player(0, 0, 2));
        var inherited = List.of(player(0, 0, 10));
        assertEquals(ADD, FakePlayerDistanceCoverage.diff(reduced, inherited, 9, 0));
        assertEquals(REMOVE, FakePlayerDistanceCoverage.diff(inherited, reduced, 9, 0));
        assertEquals(NONE, FakePlayerDistanceCoverage.diff(reduced, reduced, 2, 0));
    }

    @Test void weightedVanillaSourceLevelMatchesOverlappingCoverageOracle() {
        // Source level offset is equivalent to a smaller radius when
        // the Vanilla distance graph propagates one level per chunk ring.
        int serverRadius = 10;
        int[][] sources = {{0, 0, 2}, {0, 0, 6}, {5, -3, 4}, {-7, 2, 10}};
        var players = List.of(player(0, 0, 2), player(0, 0, 6),
                player(5, -3, 4), player(-7, 2, 10));
        for (int x = -20; x <= 20; x++) {
            for (int z = -20; z <= 20; z++) {
                int level = Integer.MAX_VALUE;
                for (int[] p : sources) {
                    int offset = FakePlayerDistanceCoverage.sourceLevel(serverRadius, p[2]);
                    int ring = Math.max(Math.abs(x - p[0]), Math.abs(z - p[1]));
                    level = Math.min(level, offset + ring);
                }
                assertEquals(FakePlayerDistanceCoverage.needsPlayerTicket(players, x, z),
                        level <= serverRadius, "coverage at " + x + "," + z);
            }
        }
        assertEquals(0, FakePlayerDistanceCoverage.sourceLevel(10, 10));
        assertEquals(8, FakePlayerDistanceCoverage.sourceLevel(10, 2));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceCoverage.sourceLevel(10, 11));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceCoverage.sourceLevel(-1, 0));
    }

    @Test void nativePlayerLoadingGraphUsesItsOwnThresholdNotPlayerListView() {
        // 26.2 runtime: PlayerList/ChunkMap view 12, native graph threshold 5,
        // then threshold 8 after increasing simulation 5 -> 8.
        assertEquals(0, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(5, 11));
        assertEquals(3, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(5, 2));
        assertEquals(0, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(8, 11));
        assertEquals(6, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(8, 2));
        assertEquals(1, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(3, 2));
        assertEquals(0, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(0, 2));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceCoverage.offsetForNativeTicketGraph(-1, 2));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceCoverage.offsetForNativeTicketGraph(5, -1));
        for (int nativeLimit = 2; nativeLimit <= 32; nativeLimit++) {
            for (int requested = 2; requested <= 32; requested++) {
                int sourceLevel = FakePlayerDistanceCoverage.offsetForNativeTicketGraph(nativeLimit, requested);
                for (int ring = 0; ring <= nativeLimit + 1; ring++) {
                    assertEquals(ring <= Math.min(nativeLimit, requested),
                            sourceLevel + ring <= nativeLimit,
                            "native limit=" + nativeLimit + ", requested=" + requested + ", ring=" + ring);
                }
            }
        }
    }

    @Test void expandedVanillaGraphPreservesRealPlayerRadiusAndAddsOnlyFakeOverride() {
        assertEquals(11, FakePlayerDistanceCoverage.expandedGraphThreshold(5, 12, 11));
        assertEquals(5, FakePlayerDistanceCoverage.expandedGraphThreshold(5, 12, 2));
        assertEquals(12, FakePlayerDistanceCoverage.expandedGraphThreshold(5, 12, 30));
        assertEquals(8, FakePlayerDistanceCoverage.expandedGraphThreshold(8, 12, 2));

        int expanded = FakePlayerDistanceCoverage.expandedGraphThreshold(5, 12, 11);
        int realSource = FakePlayerDistanceCoverage.offsetForNativeTicketGraph(expanded, 5);
        int fakeSource = FakePlayerDistanceCoverage.offsetForNativeTicketGraph(expanded, 11);
        assertEquals(6, realSource);
        assertEquals(0, fakeSource);
        assertTrue(fakeSource + 11 <= expanded);
        assertFalse(fakeSource + 12 <= expanded);
        assertTrue(realSource + 5 <= expanded);
        assertFalse(realSource + 6 <= expanded);

        // The fake leaves; the working threshold falls back to native 5.
        assertEquals(5, FakePlayerDistanceCoverage.expandedGraphThreshold(5, 12, 2));
        assertEquals(3, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(5, 2));

        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceCoverage.expandedGraphThreshold(-1, 12, 11));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceCoverage.expandedGraphThreshold(5, -1, 11));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceCoverage.expandedGraphThreshold(5, 12, -1));
    }

    @Test void expandedNativeGraphMatchesPerContributorCoverageAcrossLimits() {
        for (int baseline = 2; baseline <= 32; baseline++) {
            for (int serverView = 2; serverView <= 32; serverView++) {
                for (int requested = 2; requested <= 32; requested++) {
                    int targetFake = Math.min(serverView, requested);
                    int expanded = FakePlayerDistanceCoverage.expandedGraphThreshold(
                            baseline, serverView, requested);
                    int realOffset = FakePlayerDistanceCoverage.offsetForNativeTicketGraph(expanded, baseline);
                    int fakeOffset = FakePlayerDistanceCoverage.offsetForNativeTicketGraph(expanded, targetFake);
                    for (int ring = 0; ring <= expanded + 1; ring++) {
                        assertEquals(ring <= baseline, realOffset + ring <= expanded,
                                "real baseline=" + baseline + ", view=" + serverView + ", request=" + requested);
                        assertEquals(ring <= targetFake, fakeOffset + ring <= expanded,
                                "fake baseline=" + baseline + ", view=" + serverView + ", request=" + requested);
                    }
                }
            }
        }
    }

    @Test void dynamicServerViewCapReconcilesTheExpandedGraphEvenWithUnchangedNativeBaseline() {
        // Reported 26.2 integrated world: baseline stays 5 while
        // PlayerList/ChunkMap view changes 12 -> 6 -> 12. Configured 16 persists.
        int nativeBaseline = 5;
        int savedLoading = 16;
        for (int view : new int[]{12, 6, 12}) {
            int effective = Math.min(view, savedLoading);
            int workingThreshold = FakePlayerDistanceCoverage.expandedGraphThreshold(
                    nativeBaseline, view, savedLoading);
            int fakeSource = FakePlayerDistanceCoverage.offsetForNativeTicketGraph(
                    workingThreshold, effective);
            int ordinarySource = FakePlayerDistanceCoverage.offsetForNativeTicketGraph(
                    workingThreshold, nativeBaseline);

            assertEquals(view, workingThreshold);
            assertEquals(0, fakeSource);
            assertTrue(fakeSource + effective <= workingThreshold);
            assertFalse(fakeSource + effective + 1 <= workingThreshold);

            // Ordinary players must retain their baseline, not inherit the
            // temporarily expanded working threshold.
            assertEquals(workingThreshold - nativeBaseline, ordinarySource);
            assertTrue(ordinarySource + nativeBaseline <= workingThreshold);
            assertFalse(ordinarySource + nativeBaseline + 1 <= workingThreshold);
        }
    }

    @Test void additionalTicketTypesMustNotBeInferredFromPlayerCoverage() {
        // A false result means no PLAYER_LOADING coverage. It does not say the
        // chunk is unloaded: portal/forced/other Vanilla tickets can hold it.
        assertFalse(FakePlayerDistanceCoverage.needsPlayerTicket(List.of(), 0, 0));
    }
    @Test void zeroRadiusRetainsOnlyItsNominalCenterAndPreservesOverlap() {
        var zero = List.of(player(0, 0, 0));
        assertTrue(FakePlayerDistanceCoverage.needsPlayerTicket(zero, 0, 0));
        assertFalse(FakePlayerDistanceCoverage.needsPlayerTicket(zero, 1, 0));
        assertEquals(5, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(5, 0));
        assertEquals(4, FakePlayerDistanceCoverage.offsetForNativeTicketGraph(5, 1));
        var moved = List.of(player(1, 0, 0));
        assertEquals(REMOVE, FakePlayerDistanceCoverage.diff(zero, moved, 0, 0));
        assertEquals(ADD, FakePlayerDistanceCoverage.diff(zero, moved, 1, 0));
        var shared = List.of(player(0, 0, 0), player(1, 0, 5));
        assertTrue(FakePlayerDistanceCoverage.needsPlayerTicket(shared, -1, 0));
    }
}
