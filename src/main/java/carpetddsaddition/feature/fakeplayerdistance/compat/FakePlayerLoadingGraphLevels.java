/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

/** Read-only propagated level of Vanilla's fixed player-distance graph. */
public interface FakePlayerLoadingGraphLevels {
    int dds$graphLevel(long chunk);
}
