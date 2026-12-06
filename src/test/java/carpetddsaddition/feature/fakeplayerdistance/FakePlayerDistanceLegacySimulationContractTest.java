package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceLegacySimulationContractTest {
    private static String source(String name) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(name));
    }

    @Test void weightedSourceRespectsServerCapAndOtherTicketTypes() {
        assertEquals(23, FakePlayerSimulationSourcePlanner.weightedNativeSourceLevel(33, 23, 33, 8, 8));
        assertEquals(28, FakePlayerSimulationSourcePlanner.weightedNativeSourceLevel(33, 23, 33, 8, 3));
        assertEquals(20, FakePlayerSimulationSourcePlanner.weightedNativeSourceLevel(33, 23, 20, 8, 3));
        assertEquals(33, FakePlayerSimulationSourcePlanner.weightedNativeSourceLevel(33, 31, 33, 8, 2));
        assertThrows(IllegalArgumentException.class, () ->
                FakePlayerSimulationSourcePlanner.weightedNativeSourceLevel(33, 23, 33, 8, 9));
    }

    @Test void legacyNativeTicketTransitionsMatchRequestedSimulation() {
        int base = FakePlayerSimulationSourcePlanner.ticketLevel(31, 8);
        int small = FakePlayerSimulationSourcePlanner.ticketLevel(31, 3);
        int large = FakePlayerSimulationSourcePlanner.ticketLevel(31, 7);
        assertEquals(23, base);
        assertEquals(28, small);
        assertEquals(24, large);
        int none = FakePlayerSimulationTicketReconciler.NO_LEVEL;
        var shrink = FakePlayerSimulationTicketReconciler.reconcile(true, base, small, none, java.util.List.of(base));
        assertEquals(java.util.List.of(base), shrink.levelsToRemove());
        assertEquals(small, shrink.levelToAdd());
        assertTrue(small + 2 <= 32);
        assertTrue(small + 6 > 32);
        var expand = FakePlayerSimulationTicketReconciler.reconcile(true, base, large, small, java.util.List.of(small));
        assertEquals(java.util.List.of(small), expand.levelsToRemove());
        assertEquals(large, expand.levelToAdd());
        assertTrue(large + 6 <= 32);
        var restore = FakePlayerSimulationTicketReconciler.reconcile(true, base, base, large, java.util.List.of(base, large));
        assertEquals(java.util.List.of(large), restore.levelsToRemove());
        assertEquals(none, restore.levelToAdd());
        var leave = FakePlayerSimulationTicketReconciler.reconcile(false, base, base, small, java.util.List.of(small));
        assertEquals(java.util.List.of(small), leave.levelsToRemove());
        assertEquals(none, leave.nextRecordedLevel());
    }

    @Test void legacyProbeReadsNativeTickingState() throws Exception {
        String command = source("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java");
        assertTrue(command.contains("inBlockTickingRange(targetKey)"));
        assertTrue(command.contains("inEntityTickingRange(targetKey)"));
    }

    @Test void simulationHooksStayOnVanillasExistingTicketGraph() throws Exception {
        String p = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        String a = source(p + "DistanceManagerLegacySimulationMixin.java");
        String b = source(p + "TickingTrackerLegacySimulationMixin.java");
        assertTrue(a.contains("MC >= 12104 && MC < 12105"));
        assertTrue(a.contains("tickingTicketsTracker"));
        assertTrue(a.contains("dds$refreshAllSimulationSources"));
        String compat = source("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java");
        assertTrue(compat.contains("MC >= 12104 && MC <= 260300"));
        assertTrue(compat.contains("dds$refreshSimulationSource(source)"));
        assertTrue(compat.contains("dds$refreshAllSimulationSources()"));
        assertTrue(source("src/main/rules/rules.json")
                .substring(source("src/main/rules/rules.json").indexOf("\"name\": \"fakePlayerChunkDistanceControl\""))
                .contains("\"minMc\": 12111"));
        assertTrue(b.contains("TicketType.PLAYER"));
        assertTrue(b.contains("FakePlayerSimulationTicketReconciler.reconcile("));
        assertTrue(b.contains("pos.equals(((LegacySimulationTicketKeyAccessor) (Object) ticket).dds$getKey())"));
        assertTrue(b.contains("tracker.addTicket(TicketType.PLAYER, pos, decision.levelToAdd(), pos)"));
        assertTrue(b.contains("tracker.removeTicket(TicketType.PLAYER, pos, level, pos)"));
        assertFalse(b.contains("getLevelFromSource(J)I"));
        assertTrue(b.contains("sources.addAll(dds$managedLevels.keySet())"));
        assertTrue(b.contains("dds$managedLevels.put(chunk, decision.levelToAdd())"));
        assertTrue(a.contains("dds$restoreManagedSources()"));
        assertTrue(a.contains("dds$previousSimulationDistance != simulationDistance"));
        assertFalse(b.contains("player.isSpectator()"));
        assertTrue(source("src/main/resources/carpet-dds-addition.mixins.json")
                .contains("feature.fakeplayerdistance.TickingTrackerLegacySimulationMixin"));
    }
}
