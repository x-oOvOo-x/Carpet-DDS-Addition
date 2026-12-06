/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import carpetddsaddition.core.lifecycle.DdsLifecycleComponent;
import carpetddsaddition.feature.fakeplayerdistance.network.FakePlayerDistanceServerNetwork;
import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceSavedData;
import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceSpawnFeedback;
import carpetddsaddition.network.DdsServerNetwork;
import net.minecraft.server.MinecraftServer;

/**
 * Binds saved UUID profiles to each loaded world. Runtime player-contribution
 * hooks will be registered separately, after version-specific method audits.
 */
public final class FakePlayerDistanceLifecycle implements DdsLifecycleComponent {
    public static final FakePlayerDistanceLifecycle INSTANCE = new FakePlayerDistanceLifecycle();

    private MinecraftServer capabilitiesRefreshedServer;

    private FakePlayerDistanceLifecycle() {}

    /**
     * Carpet fires onServerLoaded during loadLevel, before the Overworld may
     * exist. The first server tick is the earliest safe eager-load point.
     * ensureLoaded() is also independently guarded for other early callers.
     */
    @Override
    public void onTick(MinecraftServer server) {
        if (!FakePlayerDistanceCompat.supportedVersion() || !FakePlayerDistanceCompat.isOverworldReady(server)) return;
        if (FakePlayerDistanceFailSafe.isFaulted()) {
            FakePlayerDistanceFailSafe.recoverOnce(() -> FakePlayerDistanceCompat.restoreVanilla(server));
            return;
        }
        try {
            FakePlayerDistance.ensureLoaded(server);
            // Saved Carpet rules may already be enabled when the first client HELLO is handled.
            // Re-advertise after the Overworld is ready so clients receive the persisted capability.
            if (capabilitiesRefreshedServer != server) {
                DdsServerNetwork.refreshCapabilities(server);
                capabilitiesRefreshedServer = server;
            }
        } catch (RuntimeException error) {
            FakePlayerDistanceFailSafe.onFailure("world-profile-load", error);
        }
    }

    @Override
    public void onServerClosed(MinecraftServer server) {
        capabilitiesRefreshedServer = null;
        FakePlayerDistanceServerNetwork.reset();
        FakePlayerDistanceSpawnFeedback.onServerClosed(server);
        FakePlayerDistanceSavedData.resetRuntimeState();
        FakePlayerDistanceStore.clearForWorldChange();
        FakePlayerDistanceFailSafe.resetForNewServer();
    }
}
