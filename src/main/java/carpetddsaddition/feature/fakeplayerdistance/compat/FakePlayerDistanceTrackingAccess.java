/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

import net.minecraft.server.level.ServerPlayer;

/**
 * Duck-interface access to Vanilla's tracked-distance refresh.
 * Must live outside the Mixin package: plain application types in that
 * reserved package are rejected by the Mixin class loader.
 */
public interface FakePlayerDistanceTrackingAccess {
    void dds$refreshTrackedDistance(ServerPlayer player);
    /** Read-only world-specific Vanilla ChunkMap view distance. */
    int dds$nativeServerViewDistance();
}
