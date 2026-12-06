/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Current world's UUID-keyed fake-player overrides. The persisted profile is
 * deliberately separate from the lifetime of any online fake entity.
 *
 * <p>Callers must mutate from the Minecraft server thread. Persisted data is
 * loaded by the feature compatibility layer before any fake contribution is
 * added. Replacing world data never triggers a write.</p>
 */
public final class FakePlayerDistanceStore {
    public static final class Entry {
        private final FakePlayerDistanceProfile profile;
        private final String lastKnownName;

        public Entry(FakePlayerDistanceProfile profile, String lastKnownName) {
            this.profile = Objects.requireNonNull(profile, "profile");
            this.lastKnownName = normalizeName(lastKnownName);
        }

        public FakePlayerDistanceProfile profile() { return profile; }
        public String lastKnownName() { return lastKnownName; }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Entry)) return false;
            Entry that = (Entry) other;
            return profile.equals(that.profile) && lastKnownName.equals(that.lastKnownName);
        }

        @Override public int hashCode() { return Objects.hash(profile, lastKnownName); }
    }

    private static final Map<UUID, Entry> ENTRIES = new LinkedHashMap<>();

    private FakePlayerDistanceStore() {}

    public static synchronized Entry find(UUID id) {
        return ENTRIES.get(Objects.requireNonNull(id, "id"));
    }

    public static synchronized FakePlayerDistanceProfile profile(UUID id) {
        Entry entry = find(id);
        return entry == null ? FakePlayerDistanceProfile.inherited() : entry.profile();
    }

    /**
     * Returns whether the persisted state changed. Both inherited values
     * remove the record entirely; an absent record also means INHERIT.
     */
    public static synchronized boolean put(UUID id, FakePlayerDistanceProfile profile, String lastKnownName) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(profile, "profile");
        Entry old = ENTRIES.get(id);
        if (profile.isInherited()) {
            ENTRIES.remove(id);
            return old != null;
        }
        Entry next = new Entry(profile, lastKnownName);
        if (next.equals(old)) return false;
        ENTRIES.put(id, next);
        return true;
    }

    public static synchronized Map<UUID, Entry> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(ENTRIES));
    }

    public static synchronized void replaceFromLoad(Map<UUID, Entry> entries) {
        Objects.requireNonNull(entries, "entries");
        ENTRIES.clear();
        for (Map.Entry<UUID, Entry> entry : entries.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null
                    && !entry.getValue().profile().isInherited()) {
                ENTRIES.put(entry.getKey(), entry.getValue());
            }
        }
    }

    public static synchronized void clearForWorldChange() { ENTRIES.clear(); }

    private static String normalizeName(String name) {
        if (name == null) return "";
        String trimmed = name.trim();
        return trimmed.length() > 64 ? trimmed.substring(0, 64) : trimmed;
    }
}
