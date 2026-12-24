package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** All six scoped nodes passed native runtime acceptance. */
final class FakePlayerDistanceModernRuntimeGateTest {
    private static String source(String path) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(path));
    }

    @Test void native263HookIsCompiledAndAdvertisedAfterRuntimeAcceptance() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/";
        for (String path : new String[]{
                "mixin/feature/fakeplayerdistance/DistanceManagerLoadingMixin.java",
                "mixin/feature/fakeplayerdistance/DistanceManagerSimulationMixin.java",
                "mixin/feature/fakeplayerdistance/PlayerTicketTrackerLoadingMixin.java",
                "mixin/feature/fakeplayerdistance/FixedPlayerDistanceChunkTrackerLoadingMixin.java",
                "mixin/feature/fakeplayerdistance/TicketStoragePlayerLoadingTraceMixin.java",
                "mixin/feature/fakeplayerdistance/ChunkMapMixin.java",
                "mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java",
                "feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java"}) {
            String guard = path.endsWith("PlayerCommandDistanceMixin.java")
                    || path.endsWith("FakePlayerDistanceCompat.java")
                    ? "MC >= 12104 && MC <= 260401"
                    : "MC >= 12105 && MC <= 260401";
            assertTrue(source(prefix + path).contains(guard),
                    "Candidate native source guard missing " + path);
        }
        assertTrue(source(prefix + "feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java")
                .contains("FakePlayerDistanceCapabilities.forMinecraft(260300)"));
        String distanceCompat = source(prefix + "feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java");
        int candidate26_4 = distanceCompat.indexOf("//#if MC >= 260400");
        int verified26_3 = distanceCompat.indexOf("//#elseif MC >= 260300");
        assertTrue(candidate26_4 >= 0 && verified26_3 > candidate26_4,
                "26.4 must not inherit the 26.3 native capability branch");
        assertTrue(distanceCompat.contains("FakePlayerDistanceCapabilities.forMinecraft(260400)"));
        FakePlayerDistanceCapabilities caps = FakePlayerDistanceCapabilities.forMinecraft(260300);
        assertTrue(caps.trackingHookAvailable());
        assertTrue(caps.serverControlAvailable(), "26.3 native runtime acceptance completed");
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(260102).serverControlAvailable());
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(260102).editorAvailable());
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(12111).serverControlAvailable());
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(12111).editorAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(12110).serverControlAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(12110).trackingHookAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(12109).serverControlAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(12108).serverControlAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(12108).trackingHookAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(12105).serverControlAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(12105).trackingHookAvailable());
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(12111).trackingHookAvailable());
        assertTrue(caps.clientProtocolImplemented());
        assertTrue(caps.editorAvailable());

        FakePlayerDistanceCapabilities accepted = FakePlayerDistanceCapabilities.forMinecraft(260400);
        assertTrue(accepted.persistentProfiles());
        assertTrue(accepted.simulationSettingExists());
        assertTrue(accepted.trackingHookAvailable());
        assertTrue(accepted.loadingContributionImplemented());
        assertTrue(accepted.simulationContributionImplemented());
        assertTrue(accepted.clientProtocolImplemented());
        assertTrue(accepted.serverControlAvailable());
        assertTrue(accepted.nativeRuntimeVerified());
        assertTrue(accepted.editorAvailable());
        FakePlayerDistanceCapabilities accepted2641 = FakePlayerDistanceCapabilities.forMinecraft(260401);
        assertTrue(accepted2641.clientProtocolImplemented());
        assertTrue(accepted2641.nativeRuntimeVerified());
        assertTrue(accepted2641.serverControlAvailable());
        assertTrue(accepted2641.editorAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(260500).serverControlAvailable());
        assertFalse(FakePlayerDistanceCapabilities.forMinecraft(260500).editorAvailable());
    }

    @Test void prior262ServerCapabilityAllowsNegotiatedClientNetwork() {
        var caps = FakePlayerDistanceCapabilities.forMinecraft(260200);
        assertTrue(caps.serverControlAvailable());
        assertTrue(caps.editorAvailable());
    }
}
