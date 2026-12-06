package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

final class UndoRollbackSnapshotTest {
    @Test
    void failedRedoRestoresStateAtAttemptRatherThanHistoricalBeforeState() {
        Map<String, String> entities = new LinkedHashMap<>();
        entities.put("item", "position=4 age=100");
        // Natural movement and aging do not change the causal mutation marker.
        entities.put("item", "position=9 age=130");
        Runnable rollback = UndoRollbackSnapshot.capture(entities.keySet(), entities::get,
                value -> 16L, entities::put, 1024L);

        assertThrows(IllegalStateException.class, () -> UndoRestoreTransaction.run(() -> {
            entities.put("item", "redo checkpoint");
            throw new IllegalStateException("native queue insertion failed");
        }, rollback, () -> fail("History must remain unchanged")));

        assertEquals("position=9 age=130", entities.get("item"));
    }

    @Test
    void captureBudgetRefusesBeforeAnyRestoreActionRuns() {
        Map<String, String> entities = new LinkedHashMap<>();
        entities.put("first", "current");
        entities.put("second", "current");
        assertThrows(IllegalStateException.class, () -> UndoRollbackSnapshot.capture(
                entities.keySet(), entities::get, value -> 512L,
                (key, value) -> fail("Capture must be read only"), 1024L));
        assertEquals(Map.of("first", "current", "second", "current"), entities);
    }
}
