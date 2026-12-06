package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class UndoSourceDiagnosticsTest {
    @Test
    void focusIncludesBoundaryAcrossNegativeChunksButExcludesDistantMachines() {
        assertTrue(UndoSourceDiagnostics.within(-2080, 80, -2659, -2076, 80, -2656, 64));
        assertTrue(UndoSourceDiagnostics.within(-64, 64, 64, 0, 0, 0, 64));
        assertFalse(UndoSourceDiagnostics.within(-126, -25, -246, -2076, 80, -2656, 64));
    }

    @Test
    void coordinateSubtractionCannotOverflowIntoTheFocusedRegion() {
        assertFalse(UndoSourceDiagnostics.within(Integer.MIN_VALUE, 0, 0, Integer.MAX_VALUE, 0, 0, 64));
    }
}
