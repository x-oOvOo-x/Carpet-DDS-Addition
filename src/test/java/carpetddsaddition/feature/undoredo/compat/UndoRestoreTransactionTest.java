package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

final class UndoRestoreTransactionTest {
    @Test
    void failedVerificationLeavesQueuesDetachedAndRedoCanRetry() {
        var world = new ArrayList<String>(List.of("before"));
        var queue = new ArrayList<String>();
        var history = new ArrayList<String>(List.of("redo"));
        Runnable apply = () -> { world.clear(); world.add("after"); };
        Runnable rollback = () -> { world.clear(); world.add("before"); };
        Runnable resume = () -> queue.add("pending tick");
        Runnable commit = () -> { history.clear(); history.add("undo"); };

        assertThrows(IllegalStateException.class, () -> UndoRestoreTransaction.run(apply,
                () -> { throw new IllegalStateException("injected verification failure"); }, resume, rollback, commit));
        assertEquals(List.of("before"), world);
        assertTrue(queue.isEmpty(), "No native work may escape an unverified restore");
        assertEquals(List.of("redo"), history);

        UndoRestoreTransaction.run(apply, () -> assertEquals(List.of("after"), world), resume, rollback, commit);
        assertEquals(List.of("after"), world);
        assertEquals(List.of("pending tick"), queue);
        assertEquals(List.of("undo"), history);
    }

    @Test
    void queueFailureRollsWorldBackAndKeepsHistoryForRetry() {
        var actions = new ArrayList<String>();
        var queue = new ArrayList<String>();
        assertThrows(IllegalStateException.class, () -> UndoRestoreTransaction.run(
                () -> actions.add("apply"), () -> actions.add("verify"), () -> {
                    // UndoQueueCheckpoint.restore compensates partial native insertion before throwing.
                    queue.add("partial tick");
                    queue.clear();
                    throw new IllegalStateException("injected queue rejection");
                }, () -> actions.add("rollback"), () -> actions.add("history")));
        assertEquals(List.of("apply", "verify", "rollback"), actions);
        assertTrue(queue.isEmpty());
    }

    @Test
    void queuesResumeAfterVerificationAndBeforeHistoryCommit() {
        var actions = new ArrayList<String>();
        UndoRestoreTransaction.run(() -> actions.add("apply"), () -> actions.add("verify"),
                () -> actions.add("queues"), () -> fail("No rollback"), () -> actions.add("history"));
        assertEquals(List.of("apply", "verify", "queues", "history"), actions);
    }

    @Test
    void silentWriteFailureCannotPublishSuccessOrMoveHistory() {
        var actions = new ArrayList<String>();
        assertThrows(IllegalStateException.class, () -> UndoRestoreTransaction.run(
                () -> actions.add("apply-returned"),
                () -> { actions.add("verify"); throw new IllegalStateException("target unchanged"); },
                () -> actions.add("rollback"), () -> actions.add("history")));
        assertEquals(List.of("apply-returned", "verify", "rollback"), actions);
    }

    @Test
    void verifiedWorldRestorePrecedesHistoryCommit() {
        var actions = new ArrayList<String>();
        UndoRestoreTransaction.run(() -> actions.add("apply"), () -> actions.add("verify"),
                () -> fail("No rollback"), () -> actions.add("history"));
        assertEquals(List.of("apply", "verify", "history"), actions);
    }

    @Test
    void failureRollsBackBeforeItCanCommitHistory() {
        var actions = new ArrayList<String>();
        var original = new IllegalStateException("world write");
        assertSame(original, assertThrows(IllegalStateException.class, () -> UndoRestoreTransaction.run(
                () -> { actions.add("apply"); throw original; },
                () -> actions.add("rollback"), () -> actions.add("history"))));
        assertEquals(List.of("apply", "rollback"), actions);
    }

    @Test
    void rollbackFailureRemainsVisibleAndCannotCommit() {
        var original = new IllegalStateException("apply");
        var rollback = new IllegalStateException("rollback");
        assertSame(original, assertThrows(IllegalStateException.class, () -> UndoRestoreTransaction.run(
                () -> { throw original; }, () -> { throw rollback; },
                () -> fail("No history commit on failure"))));
        assertArrayEquals(new Throwable[]{rollback}, original.getSuppressed());
    }

    @Test
    void successfulWorldRestorePrecedesHistoryCommit() {
        var actions = new ArrayList<String>();
        UndoRestoreTransaction.run(() -> actions.add("apply"), () -> fail("No rollback"),
                () -> actions.add("history"));
        assertEquals(List.of("apply", "history"), actions);
    }
}
