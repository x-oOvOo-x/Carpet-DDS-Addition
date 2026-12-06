package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class UndoQueueCheckpointPolicyTest {
    @Test
    void mixedOwnedAndUnrelatedBlockEventsRefuseBeforeDetach() {
        assertThrows(IllegalStateException.class,
                () -> UndoQueueCheckpoint.requireUnmixedBlockEvents(1, 2));
    }

    @Test
    void emptyAllOwnedAndAllUnrelatedQueuesAreUnambiguous() {
        assertDoesNotThrow(() -> UndoQueueCheckpoint.requireUnmixedBlockEvents(0, 0));
        assertDoesNotThrow(() -> UndoQueueCheckpoint.requireUnmixedBlockEvents(2, 2));
        assertDoesNotThrow(() -> UndoQueueCheckpoint.requireUnmixedBlockEvents(0, 2));
    }
}
