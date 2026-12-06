package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerSimulationSourcePlannerTest {
    private static FakePlayerSimulationSourcePlanner.Contributor fake(int radius) {
        return new FakePlayerSimulationSourcePlanner.Contributor(true, radius);
    }
    private static FakePlayerSimulationSourcePlanner.Contributor human() {
        return new FakePlayerSimulationSourcePlanner.Contributor(false, FakePlayerDistanceProfile.INHERIT);
    }

    @Test void absentPlayersProduceNoSimulationTicket() {
        assertEquals(OptionalInt.empty(),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of()));
    }

    @Test void fakeShrinksButCannotExpandTheNativeSimulationRadius() {
        assertEquals(OptionalInt.of(29),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(2))));
        assertEquals(OptionalInt.of(26),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(11))));
        assertEquals(OptionalInt.of(26),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, false, List.of(fake(2))));
        assertEquals(OptionalInt.of(26),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true,
                        List.of(fake(FakePlayerDistanceProfile.INHERIT))));
    }

    @Test void allColocatedPlayersAreAggregatedByLargestEffectiveRadius() {
        assertEquals(OptionalInt.of(27),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(2), fake(4))));
        assertEquals(OptionalInt.of(27),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(4), fake(2))));
        assertEquals(OptionalInt.of(26),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(2), human())));
        assertEquals(OptionalInt.of(26),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(human(), fake(2))));
    }

    @Test void lastStrongestPlayerRemovalAndServerChangeRecalculate() {
        assertEquals(OptionalInt.of(27),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(2), fake(4))));
        assertEquals(OptionalInt.of(29),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(2))));
        assertEquals(OptionalInt.of(23),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 8, true, List.of(human(), fake(2))));
        assertEquals(OptionalInt.of(29),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 8, true, List.of(fake(2))));
        assertEquals(OptionalInt.of(23),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 8, false, List.of(fake(2))));
    }

    @Test void validatesBoundsAndUsesNativeLevelFloor() {
        assertThrows(IllegalArgumentException.class, () -> fake(-2));
        assertThrows(IllegalArgumentException.class, () -> fake(33));
        assertThrows(IllegalArgumentException.class, () ->
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, -1, true, List.of(human())));
        assertEquals(0, FakePlayerSimulationSourcePlanner.ticketLevel(31, 32));
        assertEquals(38, FakePlayerSimulationSourcePlanner.ticketLevel(40, 2));
        assertEquals(OptionalInt.of(38),
                FakePlayerSimulationSourcePlanner.desiredTicketLevel(40, 5, true, List.of(fake(2))));
        assertThrows(IllegalArgumentException.class,
                () -> FakePlayerSimulationSourcePlanner.ticketLevel(-1, 2));
    }
    @Test void zeroRadiusKeepsEntityTickingSourceAndDoesNotOverrideStrongerPlayers() {
        assertEquals(OptionalInt.of(31), FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(0))));
        assertEquals(OptionalInt.of(30), FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(1))));
        assertEquals(OptionalInt.of(26), FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(0), human())));
        assertEquals(OptionalInt.of(30), FakePlayerSimulationSourcePlanner.desiredTicketLevel(31, 5, true, List.of(fake(0), fake(1))));
    }
}
