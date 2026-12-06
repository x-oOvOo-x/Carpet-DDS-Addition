/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class UndoScheduledTickCausalityTest {
    @Test
    void finiteSixCycleCounterKeepsTheOriginalSource() {
        Object scheduler = new Object(), type = new Object();
        UndoScheduledTickCausality.Trace trace = null;
        for (int cycle = 0; cycle < 6; cycle++) {
            trace = UndoScheduledTickCausality.extend(trace, scheduler, type, 42L);
            assertNotNull(trace, "A repeat is not evidence that the causal operation ended");
        }
    }

    @Test
    void aLongFiniteChainIsNotTruncatedAt2048Nodes() {
        Object scheduler = new Object(), type = new Object();
        UndoScheduledTickCausality.Trace trace = null;
        for (int pos = 0; pos < 10000; pos++) {
            trace = UndoScheduledTickCausality.extend(trace, scheduler, type, pos);
            assertNotNull(trace, "Every supported successor retains its source");
        }
    }

    @Test
    void continuingSourcesReuseBoundedIdentityWithoutRetainingAncestors() {
        Object scheduler = new Object(), type = new Object();
        var source = UndoScheduledTickCausality.extend(null, scheduler, type, 1L);
        var trace = source;
        for (int event = 0; event < 100000; event++) {
            trace = UndoScheduledTickCausality.extend(trace, scheduler, type, event);
            assertSame(source, trace, "Source bookkeeping must not allocate an ancestor per event");
        }
    }

    @Test
    void independentSourcesRemainIndependentWhileBranchesKeepTheirSource() {
        Object scheduler = new Object(), type = new Object();
        var first = UndoScheduledTickCausality.extend(null, scheduler, type, 1L);
        var second = UndoScheduledTickCausality.extend(null, scheduler, type, 1L);
        assertNotSame(first, second);
        assertSame(first, UndoScheduledTickCausality.extend(first, scheduler, type, 2L));
        assertSame(first, UndoScheduledTickCausality.extend(first, new Object(), type, 3L));
        assertSame(second, UndoScheduledTickCausality.extend(second, scheduler, new Object(), 2L));
    }
}
