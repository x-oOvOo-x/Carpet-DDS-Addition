/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Read-only, server-session-local ticket diagnostics. A query arms a chunk;
 * only subsequent native operations are recorded. Oldest watched chunks and
 * oldest events are evicted to keep memory bounded.
 */
public final class FakePlayerTicketMutationJournal {
    private static final int MAX_WATCHED_CHUNKS = 32;
    private static final int MAX_EVENTS_PER_CHUNK = 8;

    private final Map<Long, Deque<String>> watched = new LinkedHashMap<Long, Deque<String>>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Deque<String>> entry) {
            return size() > MAX_WATCHED_CHUNKS;
        }
    };

    public String last(long chunk) {
        Deque<String> events = watch(chunk);
        return events.isEmpty() ? "WATCHING" : events.getLast();
    }

    /** Oldest to newest; WATCHING means no mutation since this watch was armed. */
    public String history(long chunk) {
        Deque<String> events = watch(chunk);
        return events.isEmpty() ? "WATCHING" : String.join(" | ", events);
    }

    /** True only after a probe/history query has armed this chunk. No LRU mutation. */
    public boolean isWatched(long chunk) { return watched.containsKey(chunk); }

    public void record(long chunk, String operation) {
        Deque<String> events = watched.get(chunk);
        if (events == null) return;
        if (events.size() == MAX_EVENTS_PER_CHUNK) events.removeFirst();
        events.addLast(operation);
    }

    private Deque<String> watch(long chunk) {
        return watched.computeIfAbsent(chunk, ignored -> new ArrayDeque<>(MAX_EVENTS_PER_CHUNK));
    }
}
