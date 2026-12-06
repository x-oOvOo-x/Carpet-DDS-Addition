package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceFailSafeTest {
    @AfterEach void reset() { FakePlayerDistanceFailSafe.resetForNewServer(); }

    @Test void oneFaultAndOneRecoveryOnly() {
        FakePlayerDistanceFailSafe.onFailure("synthetic", new IllegalStateException("fault"));
        assertEquals(FakePlayerDistanceFailSafe.Status.PENDING, FakePlayerDistanceFailSafe.status());
        FakePlayerDistanceFailSafe.onFailure("other", new IllegalStateException("duplicate"));
        AtomicInteger count = new AtomicInteger();
        FakePlayerDistanceFailSafe.recoverOnce(count::incrementAndGet);
        FakePlayerDistanceFailSafe.recoverOnce(count::incrementAndGet);
        assertEquals(1, count.get());
        assertEquals(FakePlayerDistanceFailSafe.Status.ATTEMPTED, FakePlayerDistanceFailSafe.status());
        assertTrue(FakePlayerDistanceFailSafe.isFaulted());
    }

    @Test void rollbackErrorsRemainLatchedWithoutRetry() {
        FakePlayerDistanceFailSafe.onFailure("synthetic", new IllegalStateException("fault"));
        AtomicInteger count = new AtomicInteger();
        FakePlayerDistanceFailSafe.recoverOnce(() -> {
            count.incrementAndGet();
            throw new IllegalStateException("rollback");
        });
        FakePlayerDistanceFailSafe.recoverOnce(count::incrementAndGet);
        assertEquals(1, count.get());
        assertEquals(FakePlayerDistanceFailSafe.Status.FAILED, FakePlayerDistanceFailSafe.status());
    }

    @Test void nestedFaultPropagatesFromRecovery() {
        FakePlayerDistanceFailSafe.onFailure("synthetic", new IllegalStateException("fault"));
        FakePlayerDistanceFailSafe.recoverOnce(() ->
                FakePlayerDistanceFailSafe.onFailure("native", new IllegalStateException("native")));
        assertEquals(FakePlayerDistanceFailSafe.Status.FAILED, FakePlayerDistanceFailSafe.status());
    }

    @Test void savedProfileRemainsUnmodifiedUnderFallback() {
        var profile = new FakePlayerDistanceProfile(2, 3);
        FakePlayerDistanceFailSafe.onFailure("synthetic", new IllegalStateException("fault"));
        var effective = FakePlayerDistanceResolver.resolve(!FakePlayerDistanceFailSafe.isFaulted(),
                true, profile, 12, 5, true);
        assertEquals(2, effective.loadingConfigured());
        assertEquals(12, effective.loadingEffective());
        assertEquals(5, effective.simulationEffective());
        assertFalse(effective.loadingFromSaved());
        assertFalse(effective.simulationFromSaved());
    }
}
