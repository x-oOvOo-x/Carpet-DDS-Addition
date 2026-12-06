package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** Source wiring tests; real Mixin and asynchronous ticket acceptance remains mandatory. */
final class FakePlayerDistanceFallbackHookContractTest {
    private static String source(String name) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(name));
    }

    @Test void loadingAndSimulationHooksShareTheFaultLatch() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        for (String name : new String[] {
                "DistanceManagerLoadingMixin.java", "FixedPlayerDistanceChunkTrackerLoadingMixin.java",
                "DistanceManagerSimulationMixin.java", "ChunkMapMixin.java"}) {
            String s = source(prefix + name);
            assertTrue(s.contains("FakePlayerDistanceFailSafe.controlEnabled()"), name);
            assertTrue(s.contains("FakePlayerDistanceFailSafe.onFailure("), name);
        }
    }

    @Test void rollbackScansAllWorldsAndUnoccupiedSimulationLedger() throws Exception {
        String simulation = source("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/DistanceManagerSimulationMixin.java");
        assertTrue(simulation.contains("sources.addAll(dds$sourceLevels.keySet())"));
        String bridge = source("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java");
        assertTrue(bridge.contains("server.getAllLevels()"));
        assertTrue(bridge.contains("dds$refreshAllSources()"));
        assertTrue(bridge.contains("dds$refreshAllSimulationSources()"));
        assertTrue(bridge.contains("dds$refreshTrackedDistance(player)"));
        assertTrue(bridge.contains("java.util.List<RuntimeException> failures"),
                "Rollback must continue through other worlds after one recoverable failure");
        assertTrue(bridge.contains("first.addSuppressed(failures.get(i))"));
        assertTrue(bridge.contains("throw first;"));
        String loading = source("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/DistanceManagerLoadingMixin.java");
        assertTrue(loading.contains("Cannot restore player loading graph: Vanilla tracker is not bound"));
    }

    @Test void interruptedSimulationRecoveryRestoresNativeBaselineWithoutErasingForeignTickets() throws Exception {
        String simulation = source("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/DistanceManagerSimulationMixin.java");
        assertTrue(simulation.contains("occupied && FakePlayerDistanceFailSafe.isFaulted() && !levels.contains(baseline)"));
        assertTrue(simulation.contains("ticketStorage.addTicket(chunk, new Ticket(TicketType.PLAYER_SIMULATION, baseline))"));
        assertTrue(simulation.contains("decision.blockedByUnknown() && FakePlayerDistanceFailSafe.status()"));
        assertTrue(simulation.contains("throw new IllegalStateException(\"Cannot safely restore shared simulation Ticket"));
    }

    @Test void faultKeepsSavedProfilesAndStopsAutomaticRetry() throws Exception {
        String controller = source("src/main/java/carpetddsaddition/feature/fakeplayerdistance/FakePlayerDistanceFailSafe.java");
        assertTrue(controller.contains("status != Status.PENDING"));
        assertTrue(controller.contains("status = Status.RECOVERING"));
        assertFalse(controller.contains("FakePlayerDistanceStore.clear"));
    }
}
