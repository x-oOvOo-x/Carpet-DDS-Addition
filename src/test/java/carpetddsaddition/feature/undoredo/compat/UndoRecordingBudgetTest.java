package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class UndoRecordingBudgetTest {
    @Test
    void exactLimitIsAllowedButExcessRemainsExplicitlyIncomplete() {
        var budget = new UndoRecordingBudget(1024L);
        assertTrue(budget.observe(1024L));
        assertFalse(budget.observe(1025L));
        assertFalse(budget.isComplete());
        assertEquals("snapshot budget exceeded", budget.reason());
        assertFalse(budget.observe(0L), "Clearing snapshots cannot turn a partial record complete");
    }

    @Test
    void explicitInvalidationPreservesTheFirstCause() {
        var budget = new UndoRecordingBudget(1024L);
        budget.invalidate("unsupported event phase");
        budget.invalidate("later failure");
        assertEquals("unsupported event phase", budget.reason());
        assertFalse(budget.isComplete());
    }
}
