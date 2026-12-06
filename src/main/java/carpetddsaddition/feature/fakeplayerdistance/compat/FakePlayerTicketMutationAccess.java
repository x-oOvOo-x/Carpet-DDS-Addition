/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

/** Session-local diagnostic watch; first read arms the Chunk for later ticket operations. */
public interface FakePlayerTicketMutationAccess {
    String dds$lastPlayerTicketMutation(long chunk);
    /** Oldest-to-newest bounded history since this target was first watched. */
    String dds$playerTicketMutationHistory(long chunk);
}
