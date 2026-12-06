package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class UndoEntityRecreationTest {
    @Test
    void missingFactoryResultFailsWithoutLoadingOrInserting() {
        assertThrows(IllegalStateException.class, () -> UndoEntityRecreation.restore(() -> null,
                entity -> fail("No entity to load"), entity -> { fail("No entity to insert"); return true; }));
    }

    @Test
    void worldRejectionReachesTheTransactionAndPreservesHistory() {
        var world = new ArrayList<String>(List.of("before"));
        var history = new ArrayList<String>(List.of("undo"));
        var queue = new ArrayList<String>();
        assertThrows(IllegalStateException.class, () -> UndoRestoreTransaction.run(() -> {
            world.clear();
            UndoEntityRecreation.restore(Object::new, entity -> {}, entity -> false);
        }, () -> fail("Rejected insertion cannot reach verification"), () -> queue.add("tick"),
                () -> world.add("before"), () -> history.clear()));
        assertEquals(List.of("before"), world);
        assertEquals(List.of("undo"), history);
        assertTrue(queue.isEmpty());
    }

    @Test
    void loadFailurePreventsInsertion() {
        var failure = new IllegalArgumentException("invalid saved data");
        assertSame(failure, assertThrows(IllegalArgumentException.class, () -> UndoEntityRecreation.restore(Object::new,
                entity -> { throw failure; }, entity -> { fail("Do not insert partially loaded entities"); return true; })));
    }

    @Test
    void acceptedEntityIsLoadedBeforeTheSameInstanceIsInserted() {
        var entity = new ArrayList<String>();
        UndoEntityRecreation.restore(() -> entity, value -> value.add("loaded"), value -> {
            assertSame(entity, value);
            assertEquals(List.of("loaded"), value);
            value.add("inserted");
            return true;
        });
        assertEquals(List.of("loaded", "inserted"), entity);
    }
}
