package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class UndoSnapshotSizeTest {
    @Test
    void replacementRemovalAndClearKeepTheCacheEqualToRetainedSnapshots() {
        UndoSnapshotSize size = new UndoSnapshotSize(64L, 16L);
        Map<Integer, Long> retained = new LinkedHashMap<>();
        size.addContainer();
        for (int i = 0; i < 500; i++) {
            int key = i % 17;
            long payloadBytes = i * 31L;
            Long previous = retained.put(key, payloadBytes);
            size.replace(previous, payloadBytes);
            assertEquals(64L + retained.values().stream().mapToLong(bytes -> 16L + bytes).sum(), size.bytes());
        }
        for (int key = 0; key < 17; key++) {
            size.replace(retained.remove(key), null);
            assertEquals(64L + retained.values().stream().mapToLong(bytes -> 16L + bytes).sum(), size.bytes());
        }
        size.removeContainer();
        assertEquals(0L, size.bytes());
        size.addContainer();
        size.replace(null, 500L);
        size.clear();
        assertEquals(0L, size.bytes());
    }

    @Test
    void emptyPayloadEntriesStillRetainEntryAndContainerOverhead() {
        UndoSnapshotSize size = new UndoSnapshotSize(32L, 8L);
        size.addContainer();
        size.replace(null, 0L);
        size.replace(null, 0L);
        assertEquals(48L, size.bytes());
        size.replace(0L, null);
        assertEquals(40L, size.bytes());
    }
}
