package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceSpawnContractTest {
    private static String read(String path) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(path));
    }

    @Test void commandOnlyQueuesAfterAcceptedSpawnAndActualJoinConfirms() throws Exception {
        String command = read("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java");
        String tracker = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceSpawnFeedback.java");
        String carpet = read("src/main/java/carpetddsaddition/CarpetDDSAddition.java");
        assertTrue(command.contains("@Inject(method = \"spawn\""));
        assertTrue(command.contains("@Inject(method = \"spawn\", at = @At(\"HEAD\"))"));
        assertTrue(command.contains("@Inject(method = \"spawn\", at = @At(\"RETURN\"))"));
        assertTrue(command.contains("if (cir.getReturnValue() != 1)"));
        assertTrue(command.contains("FakePlayerDistanceSpawnFeedback.cancel("));
        assertTrue(command.contains("FakePlayerDistanceSpawnFeedback.begin("));
        assertFalse(command.contains("FakePlayerDistanceMessages.sendStatus(context.getSource(), player, true)"));
        assertTrue(carpet.contains("FakePlayerDistanceSpawnFeedback.onPlayerJoined(player)"));
        assertTrue(tracker.contains("player instanceof EntityPlayerMPFake"));
        assertTrue(tracker.contains("((EntityPlayerMPFake) player).isAShadow"));
        assertTrue(tracker.contains("PENDING.remove("));
        assertTrue(tracker.contains("MAX_PENDING = 128"));
        assertTrue(tracker.contains("EXPIRY_NANOS"));
        assertTrue(tracker.contains("onServerClosed(MinecraftServer server)"));
        assertTrue(tracker.contains("FakePlayerDistanceMessages.sendStatus(request.source, player, true)"));
    }

    @Test void spawnDistanceStatusIsRuleGatedAndDoesNotDuplicateVanillaJoinMessage() throws Exception {
        String tracker = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceSpawnFeedback.java");
        String messages = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java");
        assertTrue(tracker.contains("if (!DDSRules.fakePlayerChunkDistanceControl()) return;"));
        assertTrue(tracker.indexOf("if (!DDSRules.fakePlayerChunkDistanceControl()) return;")
                < tracker.indexOf("PENDING.put("));
        assertTrue(tracker.lastIndexOf("if (!DDSRules.fakePlayerChunkDistanceControl()) return;")
                > tracker.indexOf("PENDING.remove(player.getName()"));
        assertFalse(messages.contains("if (spawned) send(source, \"carpetddsaddition.fakeplayerdistance.spawn.confirmed\""));
    }

    @Test void simulationStateDoesNotClaimUnimplementedTickContribution() throws Exception {
        String messages = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java");
        // Only the four scoped nodes may report verified native simulation. The 1.21.4+
        // source adapters report experimental values until their own runtime acceptance;
        // earlier versions report pending.
        int start = messages.indexOf("String simulationConfigured");
        int verifiedGuard = messages.indexOf("//#if MC >= 12111 && MC <= 260300", start);
        int verified = messages.indexOf("status.simulation.verified", verifiedGuard);
        int verifiedEffective = messages.indexOf("result.simulationEffective()", verified);
        int experimentalGuard = messages.indexOf("//#elseif MC >= 12104", verified);
        int experimental = messages.indexOf("status.simulation.experimental", experimentalGuard);
        int experimentalEffective = messages.indexOf("result.simulationEffective()", experimental);
        int alternative = messages.indexOf("//#else", experimentalEffective);
        int pending = messages.indexOf("status.simulation.pending", alternative);
        int endGuard = messages.indexOf("//#endif", pending);

        assertTrue(start >= 0 && verifiedGuard > start);
        assertTrue(verified > verifiedGuard && verifiedEffective > verified && verifiedEffective < experimentalGuard);
        assertTrue(experimentalGuard > verified && experimental > experimentalGuard);
        assertTrue(experimentalEffective > experimental && experimentalEffective < alternative);
        assertTrue(alternative > experimental && pending > alternative && endGuard > pending);
        assertTrue(messages.contains("FakePlayerDistance.resolve("));
    }
}
