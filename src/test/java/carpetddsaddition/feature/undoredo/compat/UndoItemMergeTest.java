package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class UndoItemMergeTest {
    @Test
    void sameSourceDropsCanContinueOutsideTheirOriginalAction() {
        assertTrue(UndoItemMerge.sameSource(17L, 17L, 0L));
        assertTrue(UndoItemMerge.sameSource(17L, 17L, 17L));
    }

    @Test
    void unownedAndForeignDropsNeverBecomePartOfTheLastAction() {
        assertFalse(UndoItemMerge.sameSource(0L, 0L, 17L));
        assertFalse(UndoItemMerge.sameSource(17L, 0L, 0L));
        assertFalse(UndoItemMerge.sameSource(0L, 17L, 0L));
        assertFalse(UndoItemMerge.sameSource(17L, 18L, 0L));
        assertFalse(UndoItemMerge.sameSource(17L, 17L, 18L));
    }
}
