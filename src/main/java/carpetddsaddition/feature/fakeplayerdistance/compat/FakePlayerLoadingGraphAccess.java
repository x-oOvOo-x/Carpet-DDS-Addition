/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

/** Narrow integration with the existing Vanilla player-loading graph. */
public interface FakePlayerLoadingGraphAccess {
    int dds$sourceLevel(long sourceChunk);
    /** Native-radius fallback while the working graph threshold may still be expanded. */
    int dds$vanillaSourceLevel(long sourceChunk);
    void dds$bindLoadingTracker(FakePlayerLoadingTrackerAccess tracker);
    void dds$refreshSource(long sourceChunk);
    /** Called after the native player ticket threshold changes. */
    void dds$refreshAllSources();
    /** Read-only Vanilla PLAYER_LOADING ticket snapshot at a packed Chunk position. */
    boolean dds$hasPlayerLoadingTicket(long chunk);
    /** Bounded read-only snapshot of tickets held at precisely this Chunk. */
    String dds$nativeTicketSnapshot(long chunk);
    /** Current Vanilla player graph level at the target chunk, or -1 if unbound. */
    int dds$playerGraphLevel(long chunk);
    /** Current Vanilla PlayerTicketTracker threshold, or -1 if unbound. */
    int dds$playerGraphThreshold();
    /** Baseline Vanilla player ticket threshold independent of CDA expansion. */
    int dds$playerBaseThreshold();
    /** Vanilla dispatcher queue priority recorded for a target Chunk (34 if absent). */
    int dds$playerQueueLevel(long chunk);
    /** Whether this target is queued for the next PlayerTicketTracker update pass. */
    boolean dds$playerPendingLevelUpdate(long chunk);
    /** Last native PLAYER_LOADING add/remove observed for this chunk in this server session. */
    String dds$lastPlayerTicketMutation(long chunk);
    /** Last eight observed native operations (read-only; shared tickets). */
    String dds$playerTicketMutationHistory(long chunk);
}
