/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Bounded source diagnostics around the player's recent action, independent of noisy global trace.
 *  玩家近期操作附近的有界来源诊断，不与全服高频日志争用缓存。 */
public final class UndoSourceDiagnostics {
    private static final Logger LOGGER = LogManager.getLogger("dds.undoredo.source");
    private static final UndoEventTrace.SampledRing EVENTS = new UndoEventTrace.SampledRing(32, 480);
    private static final int RADIUS = 64;
    private static boolean armed;
    private static int focusX, focusY, focusZ;
    private static long reportedRecord = Long.MIN_VALUE, reportedTotal = -1L;

    private UndoSourceDiagnostics() {}

    public static void arm(int x, int y, int z) {
        if (!UndoEventTrace.enabled()) return;
        if (!armed || !near(x, y, z)) {
            EVENTS.clear();
            focusX = x; focusY = y; focusZ = z;
            armed = true;
        }
    }

    public static boolean near(int x, int y, int z) {
        return UndoEventTrace.enabled() && armed
                && within(x, y, z, focusX, focusY, focusZ, RADIUS);
    }

    static boolean within(int x, int y, int z, int cx, int cy, int cz, int radius) {
        return Math.abs((long) x - cx) <= radius && Math.abs((long) y - cy) <= radius
                && Math.abs((long) z - cz) <= radius;
    }

    public static void record(String detail) {
        if (UndoEventTrace.enabled()) EVENTS.add("epoch=" + UndoAsyncFreeze.currentServerTick() + " " + detail);
    }

    public static void report(long recordId) {
        if (!UndoEventTrace.enabled()) return;
        if (reportedRecord == recordId && reportedTotal == EVENTS.total()) return;
        reportedRecord = recordId;
        reportedTotal = EVENTS.total();
        LOGGER.warn("[CDA/Undo/Source] BEGIN record={} focus=({},{},{}) radius={} total={} omitted={}",
                recordId, focusX, focusY, focusZ, RADIUS, EVENTS.total(), EVENTS.omitted());
        for (String event : EVENTS.samples()) LOGGER.warn("[CDA/Undo/Source] {}", event);
        LOGGER.warn("[CDA/Undo/Source] END");
    }

    public static void clear() {
        EVENTS.clear();
        armed = false;
        reportedRecord = Long.MIN_VALUE;
        reportedTotal = -1L;
    }
}
