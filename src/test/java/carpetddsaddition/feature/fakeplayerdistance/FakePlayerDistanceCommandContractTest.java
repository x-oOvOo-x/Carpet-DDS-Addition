package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceCommandContractTest {
    private static Path root() {
        Path p = Path.of("").toAbsolutePath();
        while (p != null && !Files.exists(p.resolve("settings.json"))) p = p.getParent();
        return p;
    }
    @Test void simulationSetterIsVersionGatedAndDraftOnly() throws Exception {
        Path root = root(); assertNotNull(root);
        String src = Files.readString(root.resolve("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java"));
        assertTrue(src.contains("cantManipulate(context)"));
        assertTrue(src.contains("instanceof EntityPlayerMPFake"));
        assertTrue(src.contains("FakePlayerDistance.update("));
        assertTrue(src.contains("Commands.literal(\"loading\")"));
        // Modern source-ported nodes have the command; all four scoped nodes have
        // completed user native runtime acceptance.
        // This raw-source contract runs for every version, including 1.21.11.
        int simulation = src.indexOf("Commands.literal(\"simulation\")");
        assertTrue(simulation >= 0);
        int guard = src.lastIndexOf("//#if MC >= 12104 && MC <= 260300", simulation);
        assertTrue(guard >= 0);
        assertTrue(simulation < src.indexOf("//#endif", guard));
        assertTrue(src.contains("changed.simulation.experimental"));
        assertTrue(src.contains("//#if MC >= 12111 && MC <= 260300"));
        assertTrue(src.contains("changed.simulation.verified"));
        assertTrue(src.contains("changed.loading.verified"));
        assertTrue(src.contains("Commands.literal(\"capabilities\")"));
        assertTrue(src.contains("FakePlayerDistanceMessages.sendCapabilities(context.getSource())"));
        assertFalse(src.contains("player.getServer()"));
        assertTrue(src.contains("FakePlayerDistanceCompat.serverOf(player)"));
    }
    @Test void accepted12111And2612ProbeReadBothNativeGraphs() throws Exception {
        Path project = root(); assertNotNull(project);
        String src = Files.readString(project.resolve("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java"));
        int start = src.indexOf("//#if MC == 12111 || MC == 260102");
        assertTrue(start >= 0);
        String probe = src.substring(start, src.indexOf("//#endif", start));
        assertTrue(probe.contains("manager.getChunkLevel(targetKey, false)"));
        assertTrue(probe.contains("manager.getChunkLevel(targetKey, true)"));
        assertTrue(probe.contains("manager.inBlockTickingRange(targetKey)"));
        assertTrue(probe.contains("manager.inEntityTickingRange(targetKey)"));
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(260102).editorAvailable());
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(12111).editorAvailable());
        for (String language : new String[]{"en_us", "zh_cn"}) {
            String json = Files.readString(project.resolve("src/main/resources/assets/carpet-dds-addition/lang/" + language + ".json"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.nativeGraphs"));
        }
    }

    @Test void unsupportedVersionsCannotExposeAnInactiveRule() throws Exception {
        Path project = root(); assertNotNull(project);
        String spec = Files.readString(project.resolve("src/main/rules/rules.json"));
        int start = spec.indexOf("\"name\": \"fakePlayerChunkDistanceControl\"");
        assertTrue(start >= 0);
        assertTrue(spec.substring(start).contains("\"minMc\": 12111"));
        assertTrue(spec.substring(start).contains("\"maxMc\": 260300"));
    }

    @Test void feedbackLocalizationIsBundledForVanillaClients() throws Exception {
        Path root = root(); assertNotNull(root);
        String service = Files.readString(root.resolve("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java"));
        assertTrue(service.contains("getResourceAsStream"));
        assertTrue(service.contains("Messenger.m(source"));
        for (String language : new String[]{"en_us", "zh_cn"}) {
            String json = Files.readString(root.resolve("src/main/resources/assets/carpet-dds-addition/lang/" + language + ".json"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.status.loading"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.changed.loading"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.capabilities.status"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.label.yes"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.label.no"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.status.loading.experimental"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.changed.loading.experimental"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.status.loading.verified"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.status.simulation.verified"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.changed.loading.verified"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.changed.simulation.verified"));
            // Tracking-only and source-ported nodes retain experimental
            // diagnostics until their own native runtime acceptance.
            assertTrue(json.contains("PLAYER_LOADING"));
        }
    }
}
