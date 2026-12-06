package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

final class UndoConflictCheckTest {
    @Test
    void lateConflictPreservesEverySnapshotAndDiscardsEarlierRefreshes() {
        Map<String, String> snapshots = new LinkedHashMap<>(Map.of("block", "old", "entity", "old"));
        UndoConflictCheck check = new UndoConflictCheck();
        check.refresh(() -> snapshots.put("block", "current"));
        check.require(false);
        check.refresh(() -> snapshots.put("entity", "current"));
        assertEquals(1, check.conflicts());
        assertFalse(check.commitRefreshes());
        assertEquals(Map.of("block", "old", "entity", "old"), snapshots);
    }

    @Test
    void completeValidationIsReadOnlyUntilExplicitCommit() {
        AtomicInteger refreshed = new AtomicInteger();
        UndoConflictCheck check = new UndoConflictCheck();
        assertTrue(check.requireSnapshots("before", "after"));
        check.refresh(refreshed::incrementAndGet);
        check.refresh(refreshed::incrementAndGet);
        assertEquals(0, check.conflicts());
        assertEquals(0, refreshed.get());
        assertTrue(check.commitRefreshes());
        assertEquals(2, refreshed.get());
        assertTrue(check.commitRefreshes());
        assertEquals(2, refreshed.get());
    }

    @Test
    void missingSnapshotsCannotBeRepairedByPermissiveOriginMatching() {
        AtomicInteger refreshed = new AtomicInteger();
        UndoConflictCheck check = new UndoConflictCheck();
        if (check.requireSnapshots("before", null)) check.refresh(refreshed::incrementAndGet);
        if (check.requireSnapshots(null, "after")) check.refresh(refreshed::incrementAndGet);
        check.require(false); // Missing world | 缺少维度。
        assertEquals(3, check.conflicts());
        assertFalse(check.commitRefreshes());
        assertEquals(0, refreshed.get());
    }
}
