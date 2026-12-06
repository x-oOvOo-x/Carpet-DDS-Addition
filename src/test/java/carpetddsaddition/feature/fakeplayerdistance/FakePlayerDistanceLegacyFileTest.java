package carpetddsaddition.feature.fakeplayerdistance;

import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceLegacyFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceLegacyFileTest {
    @TempDir Path world;

    @Test void worldLocalUuidProfilesSurviveRestartWithIndependentFields() {
        UUID id = UUID.randomUUID();
        Path path = world.resolve("world_a/data/fake.properties");
        Map<UUID, FakePlayerDistanceStore.Entry> data = new LinkedHashMap<>();
        data.put(id, new FakePlayerDistanceStore.Entry(new FakePlayerDistanceProfile(4, 7), "bot"));

        FakePlayerDistanceLegacyFile.save(path, data, true);
        Map<UUID, FakePlayerDistanceStore.Entry> restored = FakePlayerDistanceLegacyFile.load(path, true);
        assertEquals(1, restored.size());
        assertEquals(4, restored.get(id).profile().loadingDistance());
        assertEquals(7, restored.get(id).profile().simulationDistance());
        assertEquals("bot", restored.get(id).lastKnownName());
        assertTrue(FakePlayerDistanceLegacyFile.load(world.resolve("world_b/data/fake.properties"), true).isEmpty());
        assertEquals(data, restored);

        // Old versions must not persist a simulation setting that does not exist.
        FakePlayerDistanceLegacyFile.save(path, data, false);
        restored = FakePlayerDistanceLegacyFile.load(path, false);
        assertEquals(FakePlayerDistanceProfile.INHERIT, restored.get(id).profile().simulationDistance());
        assertEquals(4, restored.get(id).profile().loadingDistance());
    }

    @Test void corruptedEntriesInheritWithoutBlockingValidProfiles() throws Exception {
        UUID valid = UUID.randomUUID(), invalid = UUID.randomUUID();
        Path path = world.resolve("data/fake.properties");
        Files.createDirectories(path.getParent());
        Files.writeString(path, "schemaVersion=1\n"
                + valid + ".loading=5\n" + valid + ".simulation=oops\n"
                + invalid + ".loading=999\n" + invalid + ".simulation=3\n"
                + "not-a-uuid.loading=2\n", StandardCharsets.UTF_8);
        Map<UUID, FakePlayerDistanceStore.Entry> restored = FakePlayerDistanceLegacyFile.load(path, true);
        assertEquals(2, restored.size());
        assertEquals(5, restored.get(valid).profile().loadingDistance());
        assertEquals(FakePlayerDistanceProfile.INHERIT, restored.get(valid).profile().simulationDistance());
        assertEquals(FakePlayerDistanceProfile.INHERIT, restored.get(invalid).profile().loadingDistance());
        assertEquals(3, restored.get(invalid).profile().simulationDistance());

        Files.writeString(path, "schemaVersion=999\n" + valid + ".loading=2\n", StandardCharsets.UTF_8);
        assertTrue(FakePlayerDistanceLegacyFile.load(path, true).isEmpty());
    }

    @Test void removingOverridesWritesEmptyVersionedStoreAndNoTempFiles() throws Exception {
        Path path = world.resolve("data/fake.properties");
        UUID id = UUID.randomUUID();
        Map<UUID, FakePlayerDistanceStore.Entry> entries = new LinkedHashMap<>();
        entries.put(id, new FakePlayerDistanceStore.Entry(new FakePlayerDistanceProfile(2, -1), "temp"));
        FakePlayerDistanceLegacyFile.save(path, entries, false);
        assertEquals(1, FakePlayerDistanceLegacyFile.load(path, false).size());

        FakePlayerDistanceLegacyFile.save(path, Map.of(), false);
        assertTrue(FakePlayerDistanceLegacyFile.load(path, false).isEmpty());
        try (Stream<Path> children = Files.list(path.getParent())) {
            assertEquals(1, children.count());
        }
    }
    @Test void rejectedOversizedWriteKeepsPreviouslyCommittedData() throws Exception {
        Path path = world.resolve("data/fake.properties");
        UUID original = UUID.randomUUID();
        Map<UUID, FakePlayerDistanceStore.Entry> small = new LinkedHashMap<>();
        small.put(original, new FakePlayerDistanceStore.Entry(new FakePlayerDistanceProfile(4, -1), "existing"));
        FakePlayerDistanceLegacyFile.save(path, small, false);
        byte[] baseline = Files.readAllBytes(path);

        Map<UUID, FakePlayerDistanceStore.Entry> oversized = new LinkedHashMap<>();
        for (int i = 1; i <= 10001; i++) {
            oversized.put(new UUID(0, i),
                    new FakePlayerDistanceStore.Entry(new FakePlayerDistanceProfile(4, -1), "example"));
        }
        FakePlayerDistanceLegacyFile.save(path, oversized, false);
        assertArrayEquals(baseline, Files.readAllBytes(path));
        assertEquals(1, FakePlayerDistanceLegacyFile.load(path, false).size());
    }

    @Test void explicitZeroAndOneSurvivePersistence() {
        UUID id = UUID.randomUUID();
        Path path = world.resolve("zero/data/fake.properties");
        var entries = Map.of(id, new FakePlayerDistanceStore.Entry(new FakePlayerDistanceProfile(0, 1), "bot"));
        FakePlayerDistanceLegacyFile.save(path, entries, true);
        assertEquals(entries, FakePlayerDistanceLegacyFile.load(path, true));
    }
}
