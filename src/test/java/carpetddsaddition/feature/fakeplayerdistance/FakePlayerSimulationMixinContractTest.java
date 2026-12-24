package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerSimulationMixinContractTest {
    private static String content(String name) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(name));
    }

    @Test void nativeSimulationHookIsBoundedToReviewedModernNodesAndDoesNotTouchPortal() throws Exception {
        String mixin = content("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/DistanceManagerSimulationMixin.java");
        String config = content("src/main/resources/carpet-dds-addition.mixins.json");
        assertTrue(mixin.contains("//#if MC >= 12105 && MC <= 260401"));
        assertTrue(mixin.contains("implements FakePlayerSimulationTicketAccess"));
        assertTrue(mixin.contains("if (!FakePlayerDistanceCompat.supportedVersion()) return;"));
        assertTrue(mixin.contains("playersPerChunk.get(chunk)"));
        assertTrue(mixin.contains("ticketStorage.getTickets(chunk)"));
        assertTrue(mixin.contains("TicketType.PLAYER_SIMULATION"));
        assertTrue(mixin.contains("FakePlayerSimulationTicketReconciler.reconcile("));
        assertTrue(mixin.contains("ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING),"),
                "Use native entity-ticking status level instead of a hard-coded version constant");
        assertTrue(mixin.contains("decision.nextRecordedLevel()"));
        assertTrue(mixin.contains("!DDSRules.fakePlayerChunkDistanceControl()"),
                "Rule OFF must not reconcile Vanilla tickets without a managed ledger");
        assertTrue(mixin.contains("recorded == FakePlayerSimulationTicketReconciler.NO_LEVEL"),
                "Unmanaged Vanilla sources must remain untouched");
        assertTrue(mixin.contains("desired == baseline) return"),
                "Native-only player sources should not become CDA-managed");
        assertTrue(mixin.contains("decision.nextRecordedLevel() == baseline"),
                "Returning to Vanilla must release the ledger ownership marker");
        assertTrue(mixin.contains("dds$sourceLevels.remove(chunk)"));
        assertTrue(mixin.contains("dds$simulationDistanceBeforeUpdate == simulationDistance) return;"));
        assertTrue(mixin.contains("@Inject(method = \"updateSimulationDistance(I)V\", at = @At(\"HEAD\"))"));
        assertTrue(mixin.contains("@Inject(method = \"addPlayer("));
        assertTrue(mixin.contains("@Inject(method = \"removePlayer("));
        assertTrue(mixin.contains("@Inject(method = \"updateSimulationDistance(I)V\""));
        assertFalse(mixin.contains("TicketType.PORTAL"));
        assertFalse(mixin.contains("TicketType.FORCED"));
        assertTrue(config.contains("feature.fakeplayerdistance.DistanceManagerSimulationMixin"));
        for (String line : mixin.split("\\R")) {
            assertFalse(line.trim().startsWith("//$") && !line.trim().startsWith("//$$"),
                    "Bad preprocessor marker: " + line);
        }
    }

    @Test void simulationIsAdvertisedOnlyForAcceptedNodes() throws Exception {
        String bridge = content("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java");
        assertTrue(bridge.contains("long source = chunkKey(player.chunkPosition());"));
        assertTrue(bridge.contains("dds$refreshSimulationSource(source)"));
        String command = content("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java");
        assertTrue(command.contains("Commands.literal(\"simulation\")"));
        assertTrue(command.contains("withSimulationDistance(requested)"));
        assertTrue(command.contains("changed.simulation.experimental"));
        String messages = content("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java");
        assertTrue(messages.contains("status.simulation.experimental"));
        for (int mc : new int[]{12111, 260102, 260200, 260300, 260400, 260401}) {
            FakePlayerDistanceCapabilities caps = FakePlayerDistanceCapabilities.forMinecraft(mc);
            assertTrue(caps.loadingContributionImplemented());
            assertTrue(caps.simulationContributionImplemented());
            assertTrue(caps.serverControlAvailable());
            assertTrue(caps.clientProtocolImplemented());
            assertTrue(caps.editorAvailable());
        }
        var deferred = FakePlayerDistanceCapabilities.forMinecraft(12110);
        assertFalse(deferred.simulationContributionImplemented());
        assertFalse(deferred.editorAvailable());
    }
}
