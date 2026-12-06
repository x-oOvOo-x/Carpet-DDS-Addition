package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** Pins the 1.21.5–1.21.11 captured-outer field workaround without changing 26.2. */
final class FakePlayerDistanceOuterOwnerMixinContractTest {
    private static String source(String name) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(name));
    }

    @Test void bothInnerMixinOwnersUseConstructorArgumentOn12105Through12111() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        String ticket = source(prefix + "PlayerTicketTrackerLoadingMixin.java");
        String fixed = source(prefix + "FixedPlayerDistanceChunkTrackerLoadingMixin.java");
        for (String code : new String[]{ticket, fixed}) {
            assertTrue(code.contains("//#if MC >= 12105 && MC <= 12111"));
            assertTrue(code.contains("@Unique private DistanceManager dds$owner;"));
            assertTrue(code.contains("DistanceManager owner, int maxDistance, CallbackInfo ci"));
            assertTrue(code.contains("dds$owner = owner;"));
            assertTrue(code.contains("@Shadow(remap = false) @Final private DistanceManager this$0;"),
                    "MC 26.2 verified path must remain unchanged");
        }
        assertTrue(ticket.contains("((FakePlayerLoadingGraphAccess) dds$owner).dds$bindLoadingTracker(this)"));
        assertTrue(ticket.contains("((FakePlayerLoadingGraphAccess) dds$owner).dds$refreshAllSources()"));
        assertTrue(fixed.contains("private FakePlayerLoadingGraphAccess dds$loadingGraph()"));
        assertTrue(fixed.contains("return (FakePlayerLoadingGraphAccess) dds$owner;"),
                "MC 1.21.5–1.21.11 must access the owner captured from the constructor");
        assertTrue(fixed.contains("return (FakePlayerLoadingGraphAccess) this$0;"),
                "MC 26.x must retain the verified captured-outer field");
        assertTrue(fixed.contains("return graph.dds$sourceLevel(chunk);"),
                "The player-only source hook must still delegate to the native loading graph");
        assertTrue(fixed.contains("return graph.dds$vanillaSourceLevel(chunk);"),
                "Fail-safe must still use the baseline-preserving fallback");
        assertFalse(ticket.contains("this$0 = null"));
        assertFalse(fixed.contains("this$0 = null"));
    }
}
