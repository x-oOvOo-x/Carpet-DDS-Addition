/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceStore;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;

/**
 * World-local fallback for 1.16.5–1.18.2, which do not use CDA's modern
 * SavedData adapter. No tickets or transient player state are persisted.
 * Only call from the server thread.
 */
public final class FakePlayerDistanceLegacyFile {
    private static final String SCHEMA = "schemaVersion";
    private static final String VERSION = "1";
    private static final int MAX_BYTES = 1024 * 1024;
    private static final int MAX_ENTRIES = 10000;

    private FakePlayerDistanceLegacyFile() {}

    public static Map<UUID, FakePlayerDistanceStore.Entry> load(Path path, boolean simulationSupported) {
        Map<UUID, FakePlayerDistanceStore.Entry> loaded = new LinkedHashMap<>();
        if (!Files.exists(path)) return loaded;
        try {
            if (Files.size(path) > MAX_BYTES) throw new IOException("Profile file exceeds size limit");
            Properties data = new Properties();
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                data.load(reader);
            }
            if (!VERSION.equals(data.getProperty(SCHEMA))) {
                System.err.println("[CDA FakePlayerDistance] Unsupported legacy profile schema: " + path);
                return loaded;
            }
            Set<UUID> ids = new LinkedHashSet<>();
            for (String key : data.stringPropertyNames()) {
                if (!key.endsWith(".loading") && !key.endsWith(".simulation")) continue;
                String id = key.substring(0, key.lastIndexOf('.'));
                try {
                    ids.add(UUID.fromString(id));
                } catch (IllegalArgumentException badId) {
                    System.err.println("[CDA FakePlayerDistance] Ignoring invalid fake UUID: " + id);
                }
                if (ids.size() > MAX_ENTRIES) throw new IOException("Too many fake profiles");
            }
            for (UUID id : ids) {
                String prefix = id.toString();
                int loading = parseDistance(data.getProperty(prefix + ".loading"), prefix);
                int simulation = simulationSupported
                        ? parseDistance(data.getProperty(prefix + ".simulation"), prefix)
                        : FakePlayerDistanceProfile.INHERIT;
                FakePlayerDistanceProfile profile = new FakePlayerDistanceProfile(loading, simulation);
                if (!profile.isInherited()) {
                    loaded.put(id, new FakePlayerDistanceStore.Entry(profile, data.getProperty(prefix + ".name")));
                }
            }
        } catch (IOException | IllegalArgumentException failure) {
            System.err.println("[CDA FakePlayerDistance] Failed to load legacy profiles from " + path + ": " + failure);
            loaded.clear();
        }
        return loaded;
    }

    public static void save(Path path, Map<UUID, FakePlayerDistanceStore.Entry> entries,
                            boolean simulationSupported) {
        Path temp = null;
        try {
            if (entries.size() > MAX_ENTRIES) throw new IOException("Too many fake profiles to persist");
            Files.createDirectories(path.getParent());
            temp = Files.createTempFile(path.getParent(), "fakeplayer-distance-", ".tmp");
            Properties data = new Properties();
            data.setProperty(SCHEMA, VERSION);
            for (Map.Entry<UUID, FakePlayerDistanceStore.Entry> entry : entries.entrySet()) {
                String prefix = entry.getKey().toString();
                FakePlayerDistanceProfile profile = entry.getValue().profile();
                data.setProperty(prefix + ".loading", Integer.toString(profile.loadingDistance()));
                if (simulationSupported) {
                    data.setProperty(prefix + ".simulation", Integer.toString(profile.simulationDistance()));
                }
                data.setProperty(prefix + ".name", entry.getValue().lastKnownName());
            }
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                data.store(writer, "Carpet DDS Addition fake player distances");
            }
            if (Files.size(temp) > MAX_BYTES) throw new IOException("Profile data exceeds size limit");
            try {
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException failure) {
            System.err.println("[CDA FakePlayerDistance] Failed to persist legacy profiles: " + failure);
        } finally {
            if (temp != null) {
                try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
            }
        }
    }

    private static int parseDistance(String raw, String id) {
        if (raw == null) return FakePlayerDistanceProfile.INHERIT;
        try {
            int value = Integer.parseInt(raw);
            if (value == FakePlayerDistanceProfile.INHERIT ||
                    (value >= FakePlayerDistanceProfile.MIN_DISTANCE && value <= FakePlayerDistanceProfile.MAX_DISTANCE)) {
                return value;
            }
        } catch (NumberFormatException invalid) {
            // Invalid data always inherits rather than loading an unexpected ticket level.
        }
        System.err.println("[CDA FakePlayerDistance] Invalid distance for " + id + "; using INHERIT");
        return FakePlayerDistanceProfile.INHERIT;
    }
}
