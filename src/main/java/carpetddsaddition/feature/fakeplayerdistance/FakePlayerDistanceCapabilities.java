/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

/**
 * Server-authoritative feature availability, intentionally separate from
 * Minecraft's existence of a simulation-distance setting.
 *
 * A tracking/sending hook cannot be advertised as a loading-ticket hook.
 * Native implementation and gameplay acceptance are recorded separately.
 * Editor availability requires version-specific native runtime acceptance.
 * 编辑能力要求对应版本通过原生运行验收。
 */
public final class FakePlayerDistanceCapabilities {
    private final boolean persistentProfiles;
    private final boolean simulationSettingExists;
    private final boolean trackingHookAvailable;
    private final boolean loadingContributionImplemented;
    private final boolean simulationContributionImplemented;
    private final boolean clientProtocolImplemented;
    private final boolean nativeRuntimeVerified;

    private FakePlayerDistanceCapabilities(boolean persistentProfiles,
                                           boolean simulationSettingExists,
                                           boolean trackingHookAvailable,
                                           boolean loadingContributionImplemented,
                                           boolean simulationContributionImplemented,
                                           boolean clientProtocolImplemented,
                                           boolean nativeRuntimeVerified) {
        this.persistentProfiles = persistentProfiles;
        this.simulationSettingExists = simulationSettingExists;
        this.trackingHookAvailable = trackingHookAvailable;
        this.loadingContributionImplemented = loadingContributionImplemented;
        this.simulationContributionImplemented = simulationContributionImplemented;
        this.clientProtocolImplemented = clientProtocolImplemented;
        this.nativeRuntimeVerified = nativeRuntimeVerified;
    }

    /**
     * Version codes match DDS preprocessing (e.g. 12111, 260102).
     * Only advertise code that is actually wired to the runtime.
     */
    public static FakePlayerDistanceCapabilities forMinecraft(int mc) {
        // Native gameplay acceptance is recorded per exact Minecraft version.
        // 原生机制实机验收按具体 Minecraft 版本记录。
        boolean scoped = mc >= 12111 && mc <= 260401;
        boolean verifiedNative = mc == 12111 || mc == 260102 || mc == 260200 || mc == 260300 || mc == 260400 || mc == 260401;
        return new FakePlayerDistanceCapabilities(
                scoped,
                mc >= 11802,
                scoped,
                verifiedNative,
                verifiedNative,
                scoped,
                verifiedNative);
    }

    public boolean persistentProfiles() { return persistentProfiles; }
    public boolean simulationSettingExists() { return simulationSettingExists; }
    public boolean trackingHookAvailable() { return trackingHookAvailable; }
    public boolean loadingContributionImplemented() { return loadingContributionImplemented; }
    public boolean simulationContributionImplemented() { return simulationContributionImplemented; }

    public int distanceMin() { return FakePlayerDistanceProfile.MIN_DISTANCE; }
    public int distanceMax() { return FakePlayerDistanceProfile.MAX_DISTANCE; }

    /** Only versions with a reviewed real contribution can be controlled by a server caller. */
    public boolean serverControlAvailable() {
        return loadingContributionImplemented &&
                (!simulationSettingExists || simulationContributionImplemented);
    }

    /** Server-side feature transport exists; each DT connection still has to negotiate it. */
    public boolean clientProtocolImplemented() { return clientProtocolImplemented; }
    public boolean nativeRuntimeVerified() { return nativeRuntimeVerified; }
    public boolean editorAvailable() {
        return nativeRuntimeVerified() && serverControlAvailable() && clientProtocolImplemented();
    }
}
