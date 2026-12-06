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
 * The client must not offer a distance editor until native loading and
 * (where applicable) simulation contributions are implemented and verified.
 */
public final class FakePlayerDistanceCapabilities {
    private final boolean persistentProfiles;
    private final boolean simulationSettingExists;
    private final boolean trackingHookAvailable;
    private final boolean loadingContributionImplemented;
    private final boolean simulationContributionImplemented;
    private final boolean clientProtocolImplemented;

    private FakePlayerDistanceCapabilities(boolean persistentProfiles,
                                           boolean simulationSettingExists,
                                           boolean trackingHookAvailable,
                                           boolean loadingContributionImplemented,
                                           boolean simulationContributionImplemented,
                                           boolean clientProtocolImplemented) {
        this.persistentProfiles = persistentProfiles;
        this.simulationSettingExists = simulationSettingExists;
        this.trackingHookAvailable = trackingHookAvailable;
        this.loadingContributionImplemented = loadingContributionImplemented;
        this.simulationContributionImplemented = simulationContributionImplemented;
        this.clientProtocolImplemented = clientProtocolImplemented;
    }

    /**
     * Version codes match DDS preprocessing (e.g. 12111, 260102).
     * Only advertise code that is actually wired to the runtime.
     */
    public static FakePlayerDistanceCapabilities forMinecraft(int mc) {
        // All four scoped versions passed user native runtime acceptance.
        // 本期四个目标版本均已完成用户原生机制实机验收。
        boolean scoped = mc >= 12111 && mc <= 260300;
        boolean verifiedNative = mc == 12111 || mc == 260102 || mc == 260200 || mc == 260300;
        return new FakePlayerDistanceCapabilities(
                scoped,
                mc >= 11802,
                scoped,
                verifiedNative,
                verifiedNative,
                scoped);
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
    public boolean editorAvailable() { return serverControlAvailable() && clientProtocolImplemented(); }
}
