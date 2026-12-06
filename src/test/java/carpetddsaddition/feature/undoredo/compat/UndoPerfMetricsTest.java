/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class UndoPerfMetricsTest {
    @Test
    void aggregatesSamplesAndExhaustiveMeasurementsSeparately() {
        UndoPerfMetrics.Window window = new UndoPerfMetrics.Window();
        assertFalse(window.hasMeasurements());

        window.causalCalls = 32;
        window.recordCausalSample(120L, 7);
        window.recordCausalSample(80L, 3);
        window.cutoffRepeat = 2;
        window.cutoffDepth = 1;
        window.blockCalls = 16;
        window.recordBlockSample(350L);
        window.entityCalls = 16;
        window.recordEntitySample(90L);
        window.historyTrimCalls = 2;
        window.recordHistoryTrim(900L);
        window.recordHistoryTrim(600L);
        window.recordHistoryEstimate(650L, 5, 4096L);
        window.recordHistoryEstimate(400L, 6, 2048L);
        window.recordUndoRestore(2300L);
        window.recordRedoRestore(3100L);

        assertTrue(window.hasMeasurements());
        assertEquals(32L, window.causalCalls);
        assertEquals(2L, window.causalSamples);
        assertEquals(200L, window.causalNs);
        assertEquals(120L, window.causalNsMax);
        assertEquals(10L, window.causalScanNodes);
        assertEquals(7L, window.causalScanNodesMax);
        assertEquals(2L, window.cutoffRepeat);
        assertEquals(1L, window.cutoffDepth);
        assertEquals(16L, window.blockCalls);
        assertEquals(1L, window.blockSamples);
        assertEquals(350L, window.blockNs);
        assertEquals(16L, window.entityCalls);
        assertEquals(1L, window.entitySamples);
        assertEquals(90L, window.entityNs);
        assertEquals(2L, window.historyTrimCalls);
        assertEquals(1500L, window.historyTrimNs);
        assertEquals(900L, window.historyTrimNsMax);
        assertEquals(2L, window.historyEstimateCalls);
        assertEquals(1050L, window.historyEstimateNs);
        assertEquals(650L, window.historyEstimateNsMax);
        assertEquals(11L, window.historyRecordsScanned);
        assertEquals(4096L, window.historyStackBytesMax);
        assertEquals(1L, window.undoRestoreCalls);
        assertEquals(2300L, window.undoRestoreNs);
        assertEquals(1L, window.redoRestoreCalls);
        assertEquals(3100L, window.redoRestoreNs);
    }

    @Test
    void resetClearsEveryCounterBetweenIndependentWindows() {
        UndoPerfMetrics.Window window = new UndoPerfMetrics.Window();
        window.causalCalls = 17;
        window.recordCausalSample(150L, 9);
        window.cutoffRepeat = 3;
        window.cutoffDepth = 1;
        window.blockCalls = 20;
        window.recordBlockSample(300L);
        window.entityCalls = 20;
        window.recordEntitySample(400L);
        window.historyTrimCalls = 1;
        window.recordHistoryTrim(500L);
        window.recordHistoryEstimate(200L, 2, 800L);
        window.recordUndoRestore(600L);
        window.recordRedoRestore(700L);

        window.clear();

        assertFalse(window.hasMeasurements());
        assertEquals(0L, window.causalCalls);
        assertEquals(0L, window.causalSamples);
        assertEquals(0L, window.causalNs);
        assertEquals(0L, window.causalNsMax);
        assertEquals(0L, window.causalScanNodes);
        assertEquals(0L, window.causalScanNodesMax);
        assertEquals(0L, window.cutoffRepeat);
        assertEquals(0L, window.cutoffDepth);
        assertEquals(0L, window.blockCalls);
        assertEquals(0L, window.blockSamples);
        assertEquals(0L, window.blockNs);
        assertEquals(0L, window.blockNsMax);
        assertEquals(0L, window.entityCalls);
        assertEquals(0L, window.entitySamples);
        assertEquals(0L, window.entityNs);
        assertEquals(0L, window.entityNsMax);
        assertEquals(0L, window.historyTrimCalls);
        assertEquals(0L, window.historyTrimNs);
        assertEquals(0L, window.historyTrimNsMax);
        assertEquals(0L, window.historyEstimateCalls);
        assertEquals(0L, window.historyEstimateNs);
        assertEquals(0L, window.historyEstimateNsMax);
        assertEquals(0L, window.historyRecordsScanned);
        assertEquals(0L, window.historyStackBytesMax);
        assertEquals(0L, window.undoRestoreCalls);
        assertEquals(0L, window.undoRestoreNs);
        assertEquals(0L, window.undoRestoreNsMax);
        assertEquals(0L, window.redoRestoreCalls);
        assertEquals(0L, window.redoRestoreNs);
        assertEquals(0L, window.redoRestoreNsMax);
    }
}
