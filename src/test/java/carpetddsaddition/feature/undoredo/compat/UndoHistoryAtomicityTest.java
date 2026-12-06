package carpetddsaddition.feature.undoredo.compat;

import carpetddsaddition.feature.undoredo.UndoCause;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

final class UndoHistoryAtomicityTest {
    @AfterEach
    void clearRuntime() { UndoRuntimeState.clearAll(); UndoAsyncFreeze.clear(); }

    @Test
    void rejectedTopRecordRemainsAboveEarlierHistory() {
        var history = new UndoHistoryStack();
        var first = new UndoRecord(1001L, UUID.randomUUID(), UndoCause.USE_BLOCK);
        var rejected = new UndoRecord(1002L, UUID.randomUUID(), UndoCause.USE_BLOCK);
        history.commit(first);
        history.commit(rejected);
        rejected.invalidate("missing causal source");
        assertTrue(rejected.countUndoConflicts(null) > 0);
        assertSame(rejected, history.peekUndo());
        assertSame(rejected, history.peekUndo(), "Preflight cannot pop or skip a rejected record");
        assertFalse(rejected.isEmpty(), "Incomplete history is an explicit refusal, not a silently skipped empty record");
        assertSame(rejected, history.pollUndo());
        assertSame(first, history.peekUndo());
    }

    @Test
    void peekingRedoDoesNotStartOrReleaseThePause() {
        var history = new UndoHistoryStack();
        var record = new UndoRecord(1003L, UUID.randomUUID(), UndoCause.USE_BLOCK);
        history.pushRedo(record);
        for (int i = 0; i < 10; i++) {
            assertSame(record, history.peekRedo());
            UndoAsyncFreeze.advanceServerTick();
            UndoAsyncFreeze.flushDeferred();
            assertTrue(UndoAsyncFreeze.isFrozen(record.id()));
        }
        assertSame(record, history.peekRedo());
    }
}
