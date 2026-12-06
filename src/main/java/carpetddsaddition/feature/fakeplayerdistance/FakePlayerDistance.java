/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceSavedData;
import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
import net.minecraft.server.MinecraftServer;

import java.util.Objects;
import java.util.UUID;

/**
 * Server-side authority for per-fake profile reads/writes.
 *
 * <p>Persisted overrides do not by themselves change Vanilla player chunk
 * contributions. Runtime contribution and refresh hooks must use resolve()
 * and are tracked separately under CDA #158.</p>
 */
public final class FakePlayerDistance {
    private FakePlayerDistance() {}

    public static void ensureLoaded(MinecraftServer server) {
        FakePlayerDistanceSavedData.ensureLoaded(Objects.requireNonNull(server, "server"));
    }

    public static FakePlayerDistanceProfile profile(UUID id) {
        return FakePlayerDistanceStore.profile(id);
    }

    /** Must run on the Minecraft server thread after ensureLoaded(). */
    public static boolean update(MinecraftServer server, UUID id, FakePlayerDistanceProfile profile, String lastKnownName) {
        if (FakePlayerDistanceFailSafe.isFaulted()) return false;
        try {
            ensureLoaded(server);
            boolean changed = FakePlayerDistanceStore.put(id, profile, lastKnownName);
            if (changed) {
                FakePlayerDistanceSavedData.markDirty();
                FakePlayerDistanceCompat.refresh(server, id);
            }
            return changed && !FakePlayerDistanceFailSafe.isFaulted();
        } catch (RuntimeException error) {
            FakePlayerDistanceFailSafe.onFailure("profile-update", error);
            return false;
        }
    }

    /** The effective distance never exceeds the current server limit. */
    public static FakePlayerDistanceResolver.Result resolve(
            boolean carpetFake, UUID id, int serverLoading, int serverSimulation, boolean simulationSupported) {
        return FakePlayerDistanceResolver.resolve(FakePlayerDistanceFailSafe.controlEnabled(),
                carpetFake, profile(id), serverLoading, serverSimulation, simulationSupported);
    }
}
