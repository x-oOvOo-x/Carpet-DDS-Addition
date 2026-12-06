/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

/** 26.2-only experimental reconciliation of a world's native player simulation source. */
public interface FakePlayerSimulationTicketAccess {
    void dds$refreshSimulationSource(long chunk);
    void dds$refreshAllSimulationSources();
}
