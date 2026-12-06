package carpetddsaddition.feature.fakeplayerdistance;

import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerTicketMutationJournal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerTicketMutationJournalTest {
    @Test void watchingStartsEmptyAndDoesNotBackfillUnwatchedMutations() {
        FakePlayerTicketMutationJournal journal = new FakePlayerTicketMutationJournal();
        assertFalse(journal.isWatched(42));
        journal.record(42, "ADD #1");
        assertEquals("WATCHING", journal.last(42));
        assertTrue(journal.isWatched(42));
        journal.record(42, "ADD #2");
        journal.record(42, "REMOVE_MISSING #3");
        assertEquals("REMOVE_MISSING #3", journal.last(42));
        assertEquals("ADD #2 | REMOVE_MISSING #3", journal.history(42));
    }

    @Test void historyIsOldestFirstAndRetainsOnlyEightLatestEvents() {
        FakePlayerTicketMutationJournal journal = new FakePlayerTicketMutationJournal();
        journal.history(42);
        for (int i = 1; i <= 10; i++) journal.record(42, "ADD #" + i);
        assertEquals("ADD #3 | ADD #4 | ADD #5 | ADD #6 | ADD #7 | ADD #8 | ADD #9 | ADD #10",
                journal.history(42));
        assertEquals("ADD #10", journal.last(42));
    }

    @Test void watchedChunksUseBoundedAccessOrderedLru() {
        FakePlayerTicketMutationJournal journal = new FakePlayerTicketMutationJournal();
        for (long chunk = 1; chunk <= 32; chunk++) {
            journal.last(chunk);
            journal.record(chunk, "ADD #" + chunk);
        }
        journal.last(1); // keep the first target active
        journal.last(33); // evicts chunk 2, not chunk 1
        assertEquals("ADD #1", journal.last(1));
        assertEquals("WATCHING", journal.last(2));
        assertTrue(journal.isWatched(2));
        assertFalse(journal.isWatched(999));
    }
}
