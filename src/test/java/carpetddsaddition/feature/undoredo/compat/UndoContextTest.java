package carpetddsaddition.feature.undoredo.compat;

import carpetddsaddition.feature.undoredo.UndoCause;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

final class UndoContextTest {
    @AfterEach
    void clear() { UndoContext.clear(); }

    private static UndoRecord record(long id) {
        return new UndoRecord(id, UUID.randomUUID(), UndoCause.USE_BLOCK);
    }

    @Test
    void sequentialAndNestedScopesNeverRetainAnOwner() {
        UndoRecord first = record(1), second = record(2);
        for (int i = 0; i < 1000; i++) {
            assertNull(UndoContext.current());
            UndoContext.push(first);
            UndoContext.push(second);
            assertSame(second, UndoContext.current());
            UndoContext.pop(second);
            assertSame(first, UndoContext.current());
            UndoContext.pop(first);
        }
        assertNull(UndoContext.current());
    }

    @Test
    void mismatchedPopAndLifecycleClearDiscardTheEntireStack() {
        UndoRecord first = record(1), second = record(2);
        UndoContext.push(first);
        UndoContext.push(second);
        UndoContext.pop(first);
        assertNull(UndoContext.current());
        UndoContext.push(second);
        UndoContext.clear();
        assertNull(UndoContext.current());
        UndoContext.push(first);
        assertSame(first, UndoContext.current());
        UndoContext.pop(first);
        assertNull(UndoContext.current());
    }

    @Test
    void anotherThreadCannotInheritOrClearTheOwner() throws Exception {
        UndoRecord owner = record(1);
        UndoContext.push(owner);
        AtomicReference<UndoRecord> seen = new AtomicReference<>();
        Thread thread = new Thread(() -> {
            seen.set(UndoContext.current());
            UndoContext.push(record(2));
            UndoContext.clear();
        });
        thread.start();
        thread.join();
        assertNull(seen.get());
        assertSame(owner, UndoContext.current());
    }
}
