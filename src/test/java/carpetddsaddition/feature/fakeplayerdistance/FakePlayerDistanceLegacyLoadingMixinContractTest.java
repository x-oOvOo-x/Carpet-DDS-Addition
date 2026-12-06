package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceLegacyLoadingMixinContractTest {
    private static String read(String path) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(path));
    }

    @Test void legacyAdapterUsesTheOriginalPlayerTicketGraph() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        String manager = read(prefix + "DistanceManagerLegacyLoadingMixin.java");
        String tracker = read(prefix + "PlayerTicketTrackerLegacyLoadingMixin.java");
        String fixed = read(prefix + "FixedPlayerDistanceChunkTrackerLegacyLoadingMixin.java");
        assertTrue(manager.contains("MC >= 12104 && MC < 12105"));
        assertTrue(manager.contains("TicketType.PLAYER"));
        assertTrue(manager.contains("playersPerChunk"));
        assertTrue(manager.contains("dds$refreshAllSources()"));
        assertFalse(manager.contains("TicketStorage"));
        assertFalse(manager.contains("\n//$ "));
        assertFalse(tracker.contains("\n//$ "));
        assertFalse(fixed.contains("\n//$ "));
        String marker = "/" + "/" + "$" + "$";
        assertTrue(fixed.lines().filter(line -> line.startsWith(marker))
                .allMatch(line -> line.length() == marker.length()
                        || Character.isWhitespace(line.charAt(marker.length()))));
        assertTrue(tracker.contains("updateViewDistance(int distance)"));
        assertTrue(tracker.contains("ChunkTracker) (Object) this).update(chunk, sourceLevel, false"));
        assertTrue(tracker.contains("((FakePlayerLoadingGraphAccess) dds$owner).dds$bindLoadingTracker(this)"));
        assertTrue(fixed.contains("instanceof FakePlayerLoadingTrackerAccess"));
        assertTrue(fixed.contains("((FakePlayerLoadingGraphAccess) dds$owner)"));
        assertFalse(fixed.contains("naturalSpawnChunkCounter"));
    }

    @Test void ownerBindingUsesTheConstructorParameterBeforePlayerJoin() throws Exception {
        String tracker = read("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerTicketTrackerLegacyLoadingMixin.java");
        assertTrue(tracker.contains("@Unique private DistanceManager dds$owner;"));
        assertTrue(tracker.contains("dds$attach(DistanceManager owner, int maxDistance, CallbackInfo ci)"));
        assertTrue(tracker.contains("dds$bindLoadingTracker(this)"));
    }
}
