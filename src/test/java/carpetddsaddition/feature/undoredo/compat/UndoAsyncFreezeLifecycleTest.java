package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class UndoAsyncFreezeLifecycleTest {
    @BeforeEach
    @AfterEach
    void reset() {
        UndoAsyncFreeze.clear();
    }

    @Test
    void parkedEventsResumeOnceAfterLongUndoInterval() {
        long recordId = 17L;
        UndoAsyncFreeze.freeze(recordId);
        for (int i = 0; i < 7298; i++) UndoAsyncFreeze.advanceServerTick();

        AtomicInteger replayed = new AtomicInteger();
        assertTrue(UndoAsyncFreeze.park(recordId, replayed::incrementAndGet));
        assertTrue(UndoAsyncFreeze.isFrozen(recordId));
        assertEquals(7298L, UndoAsyncFreeze.pauseTicks(recordId));

        UndoAsyncFreeze.beginRedoAttempt(recordId);
        UndoAsyncFreeze.resume(recordId);
        assertFalse(UndoAsyncFreeze.isFrozen(recordId));
        assertEquals(7298L, UndoAsyncFreeze.pauseTicks(recordId));
        assertEquals(0, replayed.get());

        UndoAsyncFreeze.flushDeferred();
        UndoAsyncFreeze.flushDeferred();
        assertEquals(1, replayed.get());
    }

    @Test
    void discardedRecordNeverReplaysParkedEvents() {
        long recordId = 18L;
        AtomicInteger replayed = new AtomicInteger();
        UndoAsyncFreeze.freeze(recordId);
        assertTrue(UndoAsyncFreeze.park(recordId, replayed::incrementAndGet));
        UndoAsyncFreeze.discard(recordId);

        UndoAsyncFreeze.flushDeferred();
        assertEquals(0, replayed.get());
        assertFalse(UndoAsyncFreeze.isFrozen(recordId));
        assertEquals(0L, UndoAsyncFreeze.pauseTicks(recordId));
    }

    @Test
    void multiplePausesAccumulateWithoutDoubleCounting() {
        long recordId = 19L;
        UndoAsyncFreeze.freeze(recordId);
        for (int i = 0; i < 20; i++) UndoAsyncFreeze.advanceServerTick();
        UndoAsyncFreeze.resume(recordId);
        assertEquals(20L, UndoAsyncFreeze.pauseTicks(recordId));

        UndoAsyncFreeze.freeze(recordId);
        for (int i = 0; i < 10; i++) UndoAsyncFreeze.advanceServerTick();
        assertEquals(30L, UndoAsyncFreeze.pauseTicks(recordId));
        UndoAsyncFreeze.resume(recordId);
        assertEquals(30L, UndoAsyncFreeze.pauseTicks(recordId));
    }
}
