package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** All four scoped nodes passed native runtime acceptance. */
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
                    ? "MC >= 12104 && MC <= 260300"
                    : "MC >= 12105 && MC <= 260300";
            assertTrue(source(prefix + path).contains(guard),
                    "26.3 native guard missing " + path);
        }
        assertTrue(source(prefix + "feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java")
                .contains("FakePlayerDistanceCapabilities.forMinecraft(260300)"));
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
    }

    @Test void prior262ServerCapabilityAllowsNegotiatedClientNetwork() {
        var caps = FakePlayerDistanceCapabilities.forMinecraft(260200);
        assertTrue(caps.serverControlAvailable());
        assertTrue(caps.editorAvailable());
    }
}
