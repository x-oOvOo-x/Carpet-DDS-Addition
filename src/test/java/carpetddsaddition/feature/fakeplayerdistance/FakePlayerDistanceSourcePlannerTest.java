package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceSourcePlannerTest {
    @Test void noEligiblePlayersMeansNoSourceNotANewTicket() {
        assertEquals(OptionalInt.empty(),
                FakePlayerDistanceSourcePlanner.minimumLevel(10, Collections.emptyList()));
        assertFalse(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, Collections.emptyList(), 10, Collections.emptyList()));
    }

    @Test void sharedChunkUsesLargestEligibleRadiusNotLastWriter() {
        assertEquals(OptionalInt.of(0),
                FakePlayerDistanceSourcePlanner.minimumLevel(10, Arrays.asList(2, 10, 4)));
        assertEquals(OptionalInt.of(4),
                FakePlayerDistanceSourcePlanner.minimumLevel(10, Arrays.asList(2, 6, 4)));
        assertEquals(OptionalInt.of(8),
                FakePlayerDistanceSourcePlanner.minimumLevel(10, Arrays.asList(2, 2)));
        assertEquals(OptionalInt.of(0),
                FakePlayerDistanceSourcePlanner.minimumLevel(10, Arrays.asList(10, 2, 4)));
    }

    @Test void shrinkingFakeMustNotReduceCoLocatedRealPlayerContribution() {
        // Real player inherits the server 10-chunk source. The fake shrinks
        // 8 -> 2 without changing the source chunk or replacing that source.
        assertFalse(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, Arrays.asList(10, 8), 10, Arrays.asList(10, 2)));
        // Shrinking only the weaker contributor must not change the graph.
        assertFalse(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, Arrays.asList(6, 4), 10, Arrays.asList(6, 2)));
        // Shrinking the strongest contributor must re-evaluate it, even
        // while another player is still present in the same chunk.
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, Arrays.asList(2, 6), 10, Arrays.asList(2, 4)));
    }

    @Test void removingOneOfSeveralPlayersMustReevaluateTheAggregateSource() {
        // Vanilla's 26.2 removePlayer only enqueues when the chunk is empty.
        // That is insufficient when the departing player provided the
        // strongest weighted source and another eligible player remains.
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, Arrays.asList(8, 3), 10, List.of(3)));
        assertFalse(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, Arrays.asList(8, 3), 10, List.of(8)));
        assertEquals(OptionalInt.of(7),
                FakePlayerDistanceSourcePlanner.minimumLevel(10, List.of(3)));
    }

    @Test void sameChunkRadiusChangesNeedGraphReevaluation() {
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, List.of(8), 10, List.of(2)));
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, List.of(2), 10, List.of(8)));
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, List.of(2), 10, Collections.emptyList()));
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, Collections.emptyList(), 10, List.of(2)));
    }

    @Test void serverLimitChangedRecalculatesEffectiveLevelsButNotTheTicketSystem() {
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(
                10, List.of(2), 16, List.of(2)));
        assertEquals(OptionalInt.of(14),
                FakePlayerDistanceSourcePlanner.minimumLevel(16, List.of(2)));
        assertEquals(OptionalInt.of(0),
                FakePlayerDistanceSourcePlanner.minimumLevel(16, List.of(16)));
    }

    @Test void callerMustValidateVersionAndVanillaEligibility() {
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceSourcePlanner.minimumLevel(10, List.of(11)));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceSourcePlanner.minimumLevel(-1, List.of(2)));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerDistanceSourcePlanner.minimumLevel(-1, Collections.emptyList()));
        assertThrows(NullPointerException.class,
                () -> FakePlayerDistanceSourcePlanner.minimumLevel(10, null));
    }

    @Test void sourceMinimumReproducesDirectCoverageForColocatedPlayers() {
        for (int serverRadius = 2; serverRadius <= FakePlayerDistanceProfile.MAX_DISTANCE; serverRadius++) {
            for (int r1 = 2; r1 <= serverRadius; r1++) {
                for (int r2 = 2; r2 <= serverRadius; r2++) {
                    int sourceLevel = FakePlayerDistanceSourcePlanner.minimumLevel(
                            serverRadius, Arrays.asList(r1, r2)).orElseThrow();
                    for (int ring = 0; ring <= serverRadius + 1; ring++) {
                        assertEquals(ring <= Math.max(r1, r2),
                                sourceLevel + ring <= serverRadius,
                                "R=" + serverRadius + " radii=" + r1 + "," + r2 + " ring=" + ring);
                    }
                }
            }
        }
    }
    @Test void centerOnlyIsNotAnAbsentSource() {
        assertEquals(OptionalInt.of(10), FakePlayerDistanceSourcePlanner.minimumLevel(10, List.of(0)));
        assertEquals(OptionalInt.of(9), FakePlayerDistanceSourcePlanner.minimumLevel(10, List.of(0, 1)));
        assertEquals(OptionalInt.of(0), FakePlayerDistanceSourcePlanner.minimumLevel(10, List.of(0, 10)));
        assertTrue(FakePlayerDistanceSourcePlanner.sourceChanged(10, List.of(0), 10, List.of()));
    }
}
