package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceHookContractTest {
    private static String read(String path) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(path));
    }

    @Test void onlyFakePlayersCanReachTheOverriddenTrackingDistance() throws Exception {
        String hook = read("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/ChunkMapMixin.java");
        assertTrue(hook.contains("instanceof EntityPlayerMPFake"));
        assertTrue(hook.contains("FakePlayerDistanceFailSafe.controlEnabled()"),
                "The tracking hook must respect both the Carpet rule and latched runtime faults");
        assertTrue(hook.contains("FakePlayerDistanceFailSafe.onFailure(\"tracking-view\", error)"),
                "A recoverable tracking-view fault must latch the server fail-safe");
        assertTrue(hook.contains("return vanilla;"),
                "The hook must preserve Vanilla's original distance when disabled or faulted");
        assertTrue(hook.contains("if (!profile.hasLoadingOverride()) return vanilla;"));
        assertTrue(hook.contains("serverViewDistance"));
        assertFalse(hook.contains("addTicket("));
        // Minecraft 26.x ServerPlayer has no direct getServer() method.
        assertFalse(hook.contains("player.getServer()"));
        assertTrue(hook.contains("FakePlayerDistanceCompat.serverOf(player)"));
    }

    @Test void refreshUsesVanillaTrackingInsteadOfCustomTickets() throws Exception {
        String bridge = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java");
        assertTrue(bridge.contains("dds$refreshTrackedDistance(player)"));
        assertTrue(bridge.contains("instanceof EntityPlayerMPFake"));
        assertFalse(bridge.contains("addTicket("));
        assertFalse(bridge.contains("forceload"));
        assertTrue(bridge.contains("FakePlayerDistanceTrackingAccess"));
        assertFalse(bridge.contains("mixin.feature.fakeplayerdistance.ChunkMapRefresh"));
    }

    @Test void ordinaryTrackingDuckInterfaceMustNotLiveInMixinPackage() throws Exception {
        String bridge = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceTrackingAccess.java");
        assertTrue(bridge.contains("interface FakePlayerDistanceTrackingAccess"));
        assertTrue(bridge.contains("package carpetddsaddition.feature.fakeplayerdistance.compat;"));
    }

    @Test void preprocessorCommentSeparatorsRemainReversible() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        for (String file : new String[]{"ChunkMapMixin.java", "PlayerCommandDistanceMixin.java"}) {
            String source = read(prefix + file);
            for (String line : source.split("\\R")) {
                assertNotEquals("//", line.trim(), file + " has a non-reversible preprocessor separator");
            }
            assertTrue(source.contains("//$$ //"), file + " must retain round-trip-safe separators");
        }
    }

    @Test void serverLevelAccessorsAreSplitAtActualVersionBoundaries() throws Exception {
        String bridge = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java");
        assertTrue(bridge.contains("//#if MC >= 12106"));
        assertTrue(bridge.contains("return player.level();"));
        assertTrue(bridge.contains("//#elseif MC >= 12000"));
        assertTrue(bridge.contains("return player.serverLevel();"));
        assertTrue(bridge.contains("return player.getLevel();"));
        assertTrue(bridge.contains("return levelOf(player).getServer();"));
        assertFalse(bridge.contains("return player.getServer();"));
    }
}
