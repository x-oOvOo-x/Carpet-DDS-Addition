/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance;

import carpetddsaddition.generated.DDSRules;
import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Latched fault isolation for Vanilla's shared loading and simulation graph.
 * Runs at most one rollback, without modifying persisted UUID profiles.
 * A successful invocation is not proof async native ticket tasks settled.
 */
public final class FakePlayerDistanceFailSafe {
    public enum Status { ACTIVE, PENDING, RECOVERING, ATTEMPTED, FAILED }

    private static final Logger LOGGER = Logger.getLogger("CDA/FakePlayerDistance");
    private static volatile Status status = Status.ACTIVE;

    private FakePlayerDistanceFailSafe() {}

    public static Status status() { return status; }
    public static boolean isFaulted() { return status != Status.ACTIVE; }
    public static boolean controlEnabled() {
        return FakePlayerDistanceCompat.supportedVersion() && !isFaulted() && DDSRules.fakePlayerChunkDistanceControl();
    }

    /** Catch only recoverable RuntimeExceptions, never linkage/VM Errors. */
    public static void onFailure(String phase, RuntimeException error) {
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(error, "error");
        synchronized (FakePlayerDistanceFailSafe.class) {
            if (status == Status.RECOVERING) throw error;
            if (status != Status.ACTIVE) return;
            status = Status.PENDING;
        }
        LOGGER.log(Level.SEVERE, "Fake-player distance fault (" + phase
                + "); disabling custom distance until server restart. "
                + "One Vanilla recovery attempt is scheduled.", error);
    }

    /** One shot only, no repeated per-tick mutation and no success overclaim. */
    public static void recoverOnce(Runnable rollback) {
        Objects.requireNonNull(rollback, "rollback");
        synchronized (FakePlayerDistanceFailSafe.class) {
            if (status != Status.PENDING) return;
            status = Status.RECOVERING;
        }
        try {
            rollback.run();
            synchronized (FakePlayerDistanceFailSafe.class) { status = Status.ATTEMPTED; }
            LOGGER.warning("Vanilla rollback attempted. Verify shared ticket levels after "
                    + "async stabilization; same-type third-party ownership cannot be proven.");
        } catch (RuntimeException error) {
            synchronized (FakePlayerDistanceFailSafe.class) { status = Status.FAILED; }
            LOGGER.log(Level.SEVERE, "Vanilla rollback FAILED. Native shared tickets may "
                    + "remain inconsistent; automatic retry disabled.", error);
        }
    }

    /** Call only at server close. */
    public static synchronized void resetForNewServer() { status = Status.ACTIVE; }
}
