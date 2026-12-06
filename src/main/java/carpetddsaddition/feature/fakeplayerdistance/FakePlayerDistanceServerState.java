/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import java.util.Objects;
import java.util.UUID;

/**
 * Immutable, transport-independent server state for a single fake player.
 * The optional client protocol encodes this state, not infer it
 * from localized commands or client configuration.
 *
 * <p>Construction is server-side only; this class does not authorize updates,
 * register packets, or control a client screen.</p>
 */
public final class FakePlayerDistanceServerState {
    private final UUID targetUuid;
    private final FakePlayerDistanceResolver.Result resolved;
    private final FakePlayerDistanceCapabilities capabilities;
    private final int serverLoading, serverSimulation, loadingPreview;
    private final boolean ruleEnabled, fake;

    private FakePlayerDistanceServerState(UUID targetUuid,
                                          FakePlayerDistanceResolver.Result resolved,
                                          FakePlayerDistanceCapabilities capabilities,
                                          int serverLoading, int serverSimulation, int loadingPreview,
                                          boolean ruleEnabled, boolean fake) {
        this.targetUuid = targetUuid;
        this.resolved = resolved;
        this.capabilities = capabilities;
        this.serverLoading = serverLoading;
        this.serverSimulation = serverSimulation;
        this.loadingPreview = loadingPreview;
        this.ruleEnabled = ruleEnabled;
        this.fake = fake;
    }

    /** Server caller must verify target identity and permission independently. */
    public static FakePlayerDistanceServerState snapshot(
            UUID targetUuid, FakePlayerDistanceProfile saved,
            FakePlayerDistanceCapabilities capabilities,
            boolean ruleEnabled, boolean carpetFake,
            int serverLoading, int serverSimulation) {
        return snapshot(targetUuid, saved, capabilities, ruleEnabled, carpetFake,
                serverLoading, serverSimulation, serverLoading);
    }

    /** Native loading baseline is separate from the server's tracking/view limit.
     * 原生加载图基准与服务器视距上限独立。 */
    public static FakePlayerDistanceServerState snapshot(
            UUID targetUuid, FakePlayerDistanceProfile saved,
            FakePlayerDistanceCapabilities capabilities,
            boolean ruleEnabled, boolean carpetFake,
            int serverLoading, int serverSimulation, int nativeLoadingBaseline) {
        Objects.requireNonNull(targetUuid, "targetUuid");
        Objects.requireNonNull(capabilities, "capabilities");
        FakePlayerDistanceResolver.Result resolved = FakePlayerDistanceResolver.resolve(
                ruleEnabled && !FakePlayerDistanceFailSafe.isFaulted(),
                carpetFake, saved, serverLoading, serverSimulation,
                capabilities.simulationSettingExists());
        int loadingPreview = resolved.loadingFromSaved() || nativeLoadingBaseline < 0
                ? resolved.loadingEffective() : nativeLoadingBaseline;
        return new FakePlayerDistanceServerState(targetUuid, resolved, capabilities,
                serverLoading, serverSimulation, loadingPreview, ruleEnabled, carpetFake);
    }

    public UUID targetUuid() { return targetUuid; }
    public FakePlayerDistanceResolver.Result resolved() { return resolved; }
    public FakePlayerDistanceCapabilities capabilities() { return capabilities; }
    public int serverLoading() { return serverLoading; }
    public int serverSimulation() { return serverSimulation; }
    public int loadingPreview() { return loadingPreview; }
    public boolean ruleEnabled() { return ruleEnabled; }
    public boolean carpetFake() { return fake; }

    /** This is a server runtime feature, not a claim of client-network availability. */
    public boolean serverEditable() {
        return ruleEnabled && fake && !FakePlayerDistanceFailSafe.isFaulted()
                && capabilities.serverControlAvailable();
    }
}
