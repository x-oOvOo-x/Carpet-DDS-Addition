/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class UndoQueueTimingTest {
    @Test
    void frozenClockRetainsRemainingDelayAndExactOrder() {
        UndoQueueTiming timing = UndoQueueTiming.capture(125L, 100L, 19L);
        assertEquals(7323L, timing.triggerAt(7298L));
        assertEquals(19L, timing.subTickOrder());
    }

    @Test
    void overdueTickRemainsOverdueInsteadOfGainingAnExtraTick() {
        UndoQueueTiming timing = UndoQueueTiming.capture(98L, 100L, -3L);
        assertEquals(998L, timing.triggerAt(1000L));
        assertEquals(-3L, timing.subTickOrder());
    }

    @Test
    void clockOverflowIsRejectedBeforeQueueMutation() {
        assertThrows(ArithmeticException.class,
                () -> UndoQueueTiming.capture(Long.MAX_VALUE, -1L, 0L));
        UndoQueueTiming timing = UndoQueueTiming.capture(10L, 0L, 0L);
        assertThrows(ArithmeticException.class, () -> timing.triggerAt(Long.MAX_VALUE));
    }
}
