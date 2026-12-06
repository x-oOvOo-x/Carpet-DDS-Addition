/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Opt-in, server-thread-only performance counters. Timing high-frequency paths
 * is sampled to avoid turning instrumentation into the measured bottleneck.
 * Neither this class nor the reporting window changes execution or ownership.
 */
public final class UndoPerfMetrics {
    private static final boolean ENABLED = Boolean.getBoolean("dds.undoredo.perf");
    private static final int SAMPLE_RATE = 16;
    private static final int INTERVAL_TICKS = Math.max(40,
            Math.min(2400, Integer.getInteger("dds.undoredo.perf.intervalTicks", 200)));
    private static final Logger LOGGER = LogManager.getLogger("dds.undoredo.perf");
    private static final Window WINDOW = new Window();

    private static long windowStart = -1L;
    private static boolean startupLogged;

    private UndoPerfMetrics() {}

    public static boolean enabled() { return ENABLED; }

    public static void logStartupStatus() {
        if (!ENABLED || startupLogged) return;
        startupLogged = true;
        LOGGER.info("[CDA/Undo/Perf] startup enabled=true intervalTicks={} sampleRate={}",
                INTERVAL_TICKS, SAMPLE_RATE);
    }

    public static long beginCausalExtend() {
        if (!ENABLED) return 0L;
        return ++WINDOW.causalCalls % SAMPLE_RATE == 1 ? System.nanoTime() : 0L;
    }

    public static void endCausalExtend(long started, int scannedNodes) {
        if (started != 0L) WINDOW.recordCausalSample(System.nanoTime() - started, scannedNodes);
    }

    public static void cutoffRepeat() {
        if (ENABLED) WINDOW.cutoffRepeat++;
    }

    public static void cutoffDepth() {
        if (ENABLED) WINDOW.cutoffDepth++;
    }

    public static long beginBlockCapture() {
        if (!ENABLED) return 0L;
        return ++WINDOW.blockCalls % SAMPLE_RATE == 1 ? System.nanoTime() : 0L;
    }

    public static void endBlockCapture(long started) {
        if (started != 0L) WINDOW.recordBlockSample(System.nanoTime() - started);
    }

    public static long beginEntityCapture() {
        if (!ENABLED) return 0L;
        return ++WINDOW.entityCalls % SAMPLE_RATE == 1 ? System.nanoTime() : 0L;
    }

    public static void endEntityCapture(long started) {
        if (started != 0L) WINDOW.recordEntitySample(System.nanoTime() - started);
    }

    public static long beginHistoryTrim() {
        if (!ENABLED) return 0L;
        WINDOW.historyTrimCalls++;
        return System.nanoTime();
    }

    public static void endHistoryTrim(long started) {
        if (started != 0L) WINDOW.recordHistoryTrim(System.nanoTime() - started);
    }

    public static long beginHistoryEstimate() {
        return ENABLED ? System.nanoTime() : 0L;
    }

    public static void endHistoryEstimate(long started, int recordCount, long bytes) {
        if (started != 0L) WINDOW.recordHistoryEstimate(System.nanoTime() - started, recordCount, bytes);
    }

    public static long beginRestore() {
        return ENABLED ? System.nanoTime() : 0L;
    }

    public static void endRestore(long started, boolean redo) {
        if (started == 0L) return;
        long nanos = System.nanoTime() - started;
        if (redo) WINDOW.recordRedoRestore(nanos);
        else WINDOW.recordUndoRestore(nanos);
    }

    public static void onServerTickEnd(long tick) {
        if (!ENABLED) return;
        if (windowStart < 0L) windowStart = tick;
        if (tick - windowStart + 1L < INTERVAL_TICKS) return;
        if (WINDOW.hasMeasurements()) report(tick - windowStart + 1L);
        WINDOW.clear();
        windowStart = tick + 1L;
    }

    public static void reset() {
        if (!ENABLED) return;
        if (WINDOW.hasMeasurements()) report(Math.max(0L, windowStart < 0L ? 0L
                : UndoAsyncFreeze.currentServerTick() - windowStart + 1L));
        WINDOW.clear();
        windowStart = -1L;
    }

    public static void resetStartupStatus() {
        startupLogged = false;
    }

    private static void report(long ticks) {
        // Sampled nanoseconds are NOT total execution time; restore and trim
        // measurements are exhaustive. Trim includes estimate (do not add both).
        LOGGER.info("[CDA/Undo/Perf] ticks={} sampleRate={} causalCalls={} causalSamples={} causalExtendNsSampled={} causalExtendNsMax={} causalScanNodesSampled={} causalScanNodesMax={} cutoffRepeat={} cutoffDepth={} blockCaptureCalls={} blockCaptureSamples={} blockCaptureNsSampled={} blockCaptureNsMax={} entityCaptureCalls={} entityCaptureSamples={} entityCaptureNsSampled={} entityCaptureNsMax={} historyTrimCalls={} historyTrimNs={} historyTrimNsMax={} historyEstimateCalls={} historyEstimateNs={} historyEstimateNsMax={} historyRecordsScanned={} historyStackBytesMax={} undoRestoreCalls={} undoRestoreNs={} undoRestoreNsMax={} redoRestoreCalls={} redoRestoreNs={} redoRestoreNsMax={}",
                ticks, SAMPLE_RATE,
                WINDOW.causalCalls, WINDOW.causalSamples, WINDOW.causalNs, WINDOW.causalNsMax,
                WINDOW.causalScanNodes, WINDOW.causalScanNodesMax, WINDOW.cutoffRepeat, WINDOW.cutoffDepth,
                WINDOW.blockCalls, WINDOW.blockSamples, WINDOW.blockNs, WINDOW.blockNsMax,
                WINDOW.entityCalls, WINDOW.entitySamples, WINDOW.entityNs, WINDOW.entityNsMax,
                WINDOW.historyTrimCalls, WINDOW.historyTrimNs, WINDOW.historyTrimNsMax,
                WINDOW.historyEstimateCalls, WINDOW.historyEstimateNs, WINDOW.historyEstimateNsMax,
                WINDOW.historyRecordsScanned, WINDOW.historyStackBytesMax,
                WINDOW.undoRestoreCalls, WINDOW.undoRestoreNs, WINDOW.undoRestoreNsMax,
                WINDOW.redoRestoreCalls, WINDOW.redoRestoreNs, WINDOW.redoRestoreNsMax);
    }

    /** Package-private and allocation-free so aggregate/reset semantics can be unit-tested. */
    static final class Window {
        long causalCalls, causalSamples, causalNs, causalNsMax, causalScanNodes, causalScanNodesMax;
        long cutoffRepeat, cutoffDepth;
        long blockCalls, blockSamples, blockNs, blockNsMax;
        long entityCalls, entitySamples, entityNs, entityNsMax;
        long historyTrimCalls, historyTrimNs, historyTrimNsMax;
        long historyEstimateCalls, historyEstimateNs, historyEstimateNsMax;
        long historyRecordsScanned, historyStackBytesMax;
        long undoRestoreCalls, undoRestoreNs, undoRestoreNsMax;
        long redoRestoreCalls, redoRestoreNs, redoRestoreNsMax;

        void recordCausalSample(long nanos, int scanned) {
            causalSamples++;
            causalNs += Math.max(0L, nanos);
            causalNsMax = Math.max(causalNsMax, nanos);
            causalScanNodes += scanned;
            causalScanNodesMax = Math.max(causalScanNodesMax, scanned);
        }

        void recordBlockSample(long nanos) {
            blockSamples++;
            blockNs += Math.max(0L, nanos);
            blockNsMax = Math.max(blockNsMax, nanos);
        }

        void recordEntitySample(long nanos) {
            entitySamples++;
            entityNs += Math.max(0L, nanos);
            entityNsMax = Math.max(entityNsMax, nanos);
        }

        void recordHistoryTrim(long nanos) {
            historyTrimNs += Math.max(0L, nanos);
            historyTrimNsMax = Math.max(historyTrimNsMax, nanos);
        }

        void recordHistoryEstimate(long nanos, int records, long bytes) {
            historyEstimateCalls++;
            historyEstimateNs += Math.max(0L, nanos);
            historyEstimateNsMax = Math.max(historyEstimateNsMax, nanos);
            historyRecordsScanned += records;
            historyStackBytesMax = Math.max(historyStackBytesMax, bytes);
        }

        void recordUndoRestore(long nanos) {
            undoRestoreCalls++;
            undoRestoreNs += Math.max(0L, nanos);
            undoRestoreNsMax = Math.max(undoRestoreNsMax, nanos);
        }

        void recordRedoRestore(long nanos) {
            redoRestoreCalls++;
            redoRestoreNs += Math.max(0L, nanos);
            redoRestoreNsMax = Math.max(redoRestoreNsMax, nanos);
        }

        boolean hasMeasurements() {
            return causalCalls != 0L || cutoffRepeat != 0L || cutoffDepth != 0L
                    || blockCalls != 0L || entityCalls != 0L || historyTrimCalls != 0L
                    || undoRestoreCalls != 0L || redoRestoreCalls != 0L;
        }

        void clear() {
            causalCalls = causalSamples = causalNs = causalNsMax = causalScanNodes = causalScanNodesMax = 0L;
            cutoffRepeat = cutoffDepth = 0L;
            blockCalls = blockSamples = blockNs = blockNsMax = 0L;
            entityCalls = entitySamples = entityNs = entityNsMax = 0L;
            historyTrimCalls = historyTrimNs = historyTrimNsMax = 0L;
            historyEstimateCalls = historyEstimateNs = historyEstimateNsMax = 0L;
            historyRecordsScanned = historyStackBytesMax = 0L;
            undoRestoreCalls = undoRestoreNs = undoRestoreNsMax = 0L;
            redoRestoreCalls = redoRestoreNs = redoRestoreNsMax = 0L;
        }
    }
}
