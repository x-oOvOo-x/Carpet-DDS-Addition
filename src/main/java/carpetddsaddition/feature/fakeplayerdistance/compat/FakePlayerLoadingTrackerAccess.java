/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

/** Runs a source update through the original Vanilla ChunkTracker queue. */
public interface FakePlayerLoadingTrackerAccess {
    void dds$refreshSource(long sourceChunk, int sourceLevel);
    /** Native player-loading threshold, not the displayed server setting. */
    int dds$viewThreshold();
    /** Native value before CDA's temporary player-only graph expansion. */
    int dds$baseViewThreshold();
    /** Updates Vanilla's own ticket threshold; true if it changed. */
    boolean dds$setEffectiveThreshold(int threshold);
    /** Read-only queueLevels entry in Vanilla's private player-ticket tracker. */
    int dds$queueLevel(long chunk);
    /** Read-only toUpdate membership; true before its next runAllUpdates pass. */
    boolean dds$hasPendingUpdate(long chunk);
}
