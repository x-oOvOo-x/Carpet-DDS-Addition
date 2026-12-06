package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class UndoEventTraceBufferTest {
    @Test
    void commandConflictEvidenceDoesNotRequireTheHighFrequencyTraceFlag() {
        UndoEventTrace.beginConflictScan();
        UndoEventTrace.conflict("inventory.conflict", "record=16 firstDifferentSlot=3");
        List<String> saved = UndoEventTrace.conflictSamples();
        assertEquals(1, saved.size());
        assertTrue(saved.getFirst().contains("record=16 firstDifferentSlot=3"));
        UndoEventTrace.beginConflictScan();
        assertEquals(List.of(), UndoEventTrace.conflictSamples());
        assertEquals(1, saved.size(), "Starting another scan must not mutate the saved evidence");
    }

    @Test
    void commandConflictEvidenceRemainsBoundedWhenManyResourcesDisagree() {
        UndoEventTrace.beginConflictScan();
        for (int i = 0; i < 1000; i++) UndoEventTrace.conflict("block.conflict", "pos=" + i);
        assertEquals(UndoEventTrace.enabled() ? 64 : 8, UndoEventTrace.conflictSamples().size());
        UndoEventTrace.reset();
        assertEquals(List.of(), UndoEventTrace.conflictSamples());
    }

    @Test
    void overwritesOldestEventsInOrder() {
        UndoEventTrace.BoundedRing ring = new UndoEventTrace.BoundedRing(3);
        ring.add("A");
        ring.add("B");
        ring.add("C");
        ring.add("D");
        assertEquals(List.of("B", "C", "D"), ring.last(10));
        assertEquals(List.of("C", "D"), ring.last(2));
        assertEquals(3, ring.size());
        assertEquals(1L, ring.overwritten());
    }

    @Test
    void emptyAndResetAreSafe() {
        UndoEventTrace.BoundedRing ring = new UndoEventTrace.BoundedRing(2);
        assertEquals(List.of(), ring.last(5));
        ring.add("A");
        assertEquals(List.of(), ring.last(0));
        ring.clear();
        assertEquals(List.of(), ring.last(2));
        assertEquals(0L, ring.overwritten());
        ring.add("B");
        assertEquals(List.of("B"), ring.last(2));
    }

    @Test
    void tntPriorityRingSurvivesNormalEventFlood() {
        UndoEventTrace.BoundedRing normal = new UndoEventTrace.BoundedRing(2);
        UndoEventTrace.BoundedRing tnt = new UndoEventTrace.BoundedRing(3);
        tnt.add("spawn:uuid-1");
        for (int i = 0; i < 1000; i++) normal.add("observer:" + i);
        tnt.add("explode:uuid-1");
        assertEquals(List.of("spawn:uuid-1", "explode:uuid-1"), tnt.last(3));
        assertEquals(0L, tnt.overwritten());
        assertEquals(998L, normal.overwritten());
    }

    @Test
    void priorityRingExposesTrueOverflowWithoutLosingOrder() {
        UndoEventTrace.BoundedRing tnt = new UndoEventTrace.BoundedRing(2);
        tnt.add("spawn:1");
        tnt.add("spawn:2");
        tnt.add("explode:1");
        assertEquals(List.of("spawn:2", "explode:1"), tnt.last(2));
        assertEquals(1L, tnt.overwritten());
    }
    @Test
    void asyncSamplesRetainFirstAndLastUnderEventFlood() {
        UndoEventTrace.SampledRing ring = new UndoEventTrace.SampledRing(2, 3);
        for (int i = 0; i < 100; i++) ring.add("event-" + i);
        assertEquals(List.of("event-0", "event-1", "event-97", "event-98", "event-99"),
                ring.samples());
        assertEquals(100L, ring.total());
        assertEquals(95L, ring.omitted());
        ring.clear();
        assertEquals(List.of(), ring.samples());
        assertEquals(0L, ring.total());
        assertEquals(0L, ring.omitted());
    }

    @Test
    void asyncSampleOverlapNeverDuplicatesEvents() {
        UndoEventTrace.SampledRing ring = new UndoEventTrace.SampledRing(3, 4);
        for (int i = 0; i < 5; i++) ring.add("event-" + i);
        assertEquals(List.of("event-0", "event-1", "event-2", "event-3", "event-4"),
                ring.samples());
        assertEquals(0L, ring.omitted());
    }

    @Test
    void rejectsZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new UndoEventTrace.BoundedRing(0));
    }

    @Test
    void reportDeadlineIncludesBoundaryTick() {
        assertTrue(UndoEventTrace.isReportDue(400, 400));
        assertTrue(UndoEventTrace.isReportDue(401, 400));
        assertFalse(UndoEventTrace.isReportDue(399, 400));
        assertFalse(UndoEventTrace.isReportDue(400, -1));
    }

    @Test
    void undoAlwaysStartsANewWindow() {
        assertTrue(UndoEventTrace.startsNewWindow("undo.begin", -1));
        assertTrue(UndoEventTrace.startsNewWindow("undo.begin", 500));
    }

    @Test
    void redoStartsAWindowOnlyWhenNoWindowIsActive() {
        assertTrue(UndoEventTrace.startsNewWindow("redo.begin", -1));
        assertFalse(UndoEventTrace.startsNewWindow("redo.begin", 500));
        assertFalse(UndoEventTrace.startsNewWindow("redo.complete", -1));
    }
}
