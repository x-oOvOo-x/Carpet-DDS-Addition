package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistancePersistenceContractTest {
    private static String source() throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceSavedData.java"));
    }

    @Test void supportedSaveDataGenerationsUseTheirActualFactories() throws Exception {
        String content = source();
        assertTrue(content.contains("DataFixTypes.SAVED_DATA_COMMAND_STORAGE"));
        assertTrue(content.contains("SavedDataType<FakePlayerDistanceSavedData>"));
        assertTrue(content.contains("HolderLookup.Provider registries"));
        assertTrue(content.contains("computeIfAbsent(TYPE)"));
        assertTrue(content.contains("computeIfAbsent(factory(), DATA_NAME)"));
        assertFalse(content.contains("loadWithRegistries, null"));
        // 1.20.2–1.20.4 must use the loader compiled for that generation.
        String factory12002 = content.substring(
                content.indexOf("//#if MC >= 12002 && MC < 12005"),
                content.indexOf("//#if MC >= 11904 && MC < 12002"));
        assertTrue(factory12002.contains("FakePlayerDistanceSavedData::readLegacy"));
        assertFalse(factory12002.contains("FakePlayerDistanceSavedData::loadLegacy"));
        assertTrue(content.contains("//#if MC >= 11904 && MC < 12105"));
        assertTrue(content.contains("FakePlayerDistanceSavedData readLegacy(CompoundTag tag)"));
    }

    @Test void carpetEarlyLoadedCallbackCannotReadUncreatedOverworld() throws Exception {
        Path root = root();
        assertNotNull(root);
        String persistence = source();
        String lifecycle = Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/fakeplayerdistance/FakePlayerDistanceLifecycle.java"));

        // Carpet may dispatch onServerLoaded from MinecraftServer.loadLevel
        // before the level collection and Overworld are initialized.
        assertFalse(lifecycle.contains("void onServerLoaded(MinecraftServer server)"));
        assertTrue(lifecycle.contains("void onTick(MinecraftServer server)"));
        String compat = Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceCompat.java"));
        assertTrue(lifecycle.contains("FakePlayerDistanceCompat.isOverworldReady(server)"));
        assertFalse(lifecycle.contains("//#if MC"));
        assertFalse(lifecycle.contains("//$$"));
        assertTrue(compat.contains("server.overworld() != null"));
        assertTrue(compat.contains("server.getLevel(DimensionType.OVERWORLD) != null"));

        // The store must NOT bind an unready server, otherwise later calls
        // either retain stale world state or never attempt a real reload.
        String modern = persistence.substring(persistence.indexOf("//$$ if (boundServer == server"),
                persistence.indexOf("//#if MC >= 12105", persistence.indexOf("public static void ensureLoaded")));
        assertTrue(modern.indexOf("if (overworld == null) return;")
                < modern.indexOf("boundServer = server;"));
        assertTrue(modern.indexOf("if (overworld == null) return;")
                < modern.indexOf("FakePlayerDistanceStore.clearForWorldChange();"));

        String legacy = persistence.substring(persistence.indexOf("if (legacyBoundServer != server)"),
                persistence.indexOf("FakePlayerDistanceLegacyFile.load(worldPath", persistence.indexOf("if (legacyBoundServer != server)")));
        assertTrue(legacy.indexOf("if (server.getLevel(DimensionType.OVERWORLD) == null) return;")
                < legacy.indexOf("Path worldPath"));
    }

    private static Path root() {
        Path p = Path.of("").toAbsolutePath();
        while (p != null && !Files.exists(p.resolve("settings.json"))) p = p.getParent();
        return p;
    }

    private static String read(String path) throws Exception {
        Path root = root();
        assertNotNull(root);
        return Files.readString(root.resolve(path));
    }

    @Test void persistedRuleCapabilitiesAreRebroadcastAfterWorldReady() throws Exception {
        String lifecycle = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/FakePlayerDistanceLifecycle.java");
        int load = lifecycle.indexOf("FakePlayerDistance.ensureLoaded(server);");
        int refresh = lifecycle.indexOf("DdsServerNetwork.refreshCapabilities(server);");
        assertTrue(load >= 0 && refresh > load);
        assertTrue(lifecycle.contains("if (capabilitiesRefreshedServer != server)"));
        assertTrue(lifecycle.contains("capabilitiesRefreshedServer = server;"));
        assertTrue(lifecycle.contains("capabilitiesRefreshedServer = null;"));
        String network = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/network/FakePlayerDistanceServerNetwork.java");
        assertTrue(network.contains("DDSRules.fakePlayerChunkDistanceControl()"));
        String runtime = read("src/main/java/carpetddsaddition/core/bootstrap/DdsRuntimeBootstrap.java");
        assertTrue(runtime.contains("DdsServerNetwork.refreshCapabilities(change.server())"));
    }

    @Test void canonicalPreprocessMain11502KeepsLegacyCodeUncommented() throws Exception {
        String content = source();
        // settings.json declares 1.15.2 as preprocessMainProject; active code
        // must remain literal Java for reversible 1.15.2 -> 26.3 -> 1.15.2.
        assertTrue(content.contains("import net.minecraft.world.level.dimension.DimensionType;"));
        assertFalse(content.contains("//$$ import net.minecraft.world.level.dimension.DimensionType;"));
        assertTrue(content.contains("    private static final String LEGACY_FILE"));
        assertFalse(content.contains("    //$$ private static final String LEGACY_FILE"));
        assertTrue(content.contains("        if (legacyBoundServer != server) {"));
        assertFalse(content.contains("        //$$ if (legacyBoundServer != server) {"));
        assertTrue(content.contains("        if (legacyPath != null) FakePlayerDistanceLegacyFile.save("));
        assertFalse(content.contains("        //$$ if (legacyPath != null) FakePlayerDistanceLegacyFile.save("));
    }

    @Test void oldestVersionsUseWorldOwnedStorageAndNeverServerWorkingDirectory() throws Exception {
        String content = source();
        assertTrue(content.contains("MC < 11601"));
        assertTrue(content.contains("server.getLevel(DimensionType.OVERWORLD).getLevelStorage()"));
        assertTrue(content.contains(".getFolder().toPath().resolve(\"data\").resolve(LEGACY_FILE)"));
        assertTrue(content.contains("FakePlayerDistanceLegacyFile.load(worldPath, LEGACY_SIMULATION)"));
        // Resolve and load the current world's file before binding its
        // server/path; a failed or early load must not retain stale state.
        int legacyLoad = content.indexOf("FakePlayerDistanceLegacyFile.load(worldPath, LEGACY_SIMULATION)");
        int pathBind = content.indexOf("legacyPath = worldPath;", legacyLoad);
        int serverBind = content.indexOf("legacyBoundServer = server;", legacyLoad);
        assertTrue(legacyLoad >= 0 && legacyLoad < pathBind && pathBind < serverBind);
        assertTrue(content.contains("FakePlayerDistanceLegacyFile.save("));
        assertFalse(content.contains("server.getFile(\"data"));
    }

    @Test void malformedEntriesAreHandledAsInheritedWithoutPreventingOtherRows() throws Exception {
        String content = source();
        assertTrue(content.contains("validatedDistance"));
        assertTrue(content.contains("FakePlayerDistanceProfile.INHERIT"));
        assertTrue(content.contains("FakePlayerDistanceStore.replaceFromLoad(loaded)"));
        assertTrue(content.contains("UUID.fromString(id)"));
        assertTrue(content.contains("DATA_VERSION = 1"));
    }
}
