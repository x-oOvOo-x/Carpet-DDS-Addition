/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Opt-in, bounded M0 observability. Never influences event ownership or execution.
 * 可选启用的有界 M0 诊断，不参与事件归属或执行。
 * All callers run on the server thread; no world/entity references are retained.
 * 所有调用均在服务端线程执行，且不保留世界或实体引用。
 */
public final class UndoEventTrace {
    private static final boolean ENABLED = Boolean.getBoolean("dds.undoredo.trace");
    private static final Logger LOGGER = LogManager.getLogger("dds.undoredo.trace");
    private static final int MAX_PER_TICK = 96;
    private static final int MAX_TNT_STACKS = 9;
    private static final int MAX_TNT_STACKS_PER_TYPE = 3;
    private static final int EVENT_OUTPUT_LIMIT = 384;
    private static final int PRE_TNT_LIMIT = 64;
    private static final int RESTORE_STACK_LIMIT = 10;
    private static final int RESTORE_STACKS_PER_TYPE = 5;
    private static final long NO_RECORD = -1L;
    private static final int WINDOW_TICKS = Math.max(40,
            Math.min(1200, Integer.getInteger("dds.undoredo.trace.windowTicks", 200)));
    private static final BoundedRing EVENTS = new BoundedRing(2048);
    // TNT lifecycle and snapshot restoration must not compete with noisy observer/piston traces.
    // TNT 生命周期与快照恢复不与高频侦测器/活塞事件争夺每刻诊断配额。
    private static final BoundedRing TNT_EVENTS = new BoundedRing(512);
    private static final BoundedRing TNT_RESTORE_EVENTS = new BoundedRing(512);
    private static final BoundedRing CONFLICT_EVENTS = new BoundedRing(64);
    private static final BoundedRing ASYNC_EVENTS = new BoundedRing(128);
    private static final SampledRing ASYNC_RESCHEDULE = new SampledRing(24, 128);
    private static final SampledRing ASYNC_PISTON = new SampledRing(24, 128);
    private static final List<String> PRE_UNDO = new ArrayList<>();
    private static final List<String> PRE_TNT = new ArrayList<>();
    private static final List<String> PRE_CONFLICTS = new ArrayList<>();
    private static final List<String> RESTORE_STACKS = new ArrayList<>();
    private static final Map<String, Integer> RESTORE_STACK_COUNTS = new HashMap<>();
    private static final List<String> TNT_STACKS = new ArrayList<>();
    private static final Map<String, Integer> TNT_STACK_COUNTS = new HashMap<>();

    private static long epoch;
    private static long reportAt = -1;
    private static long windowStartEpoch = -1;
    private static long operationRecordId = NO_RECORD;
    private static String windowStartAction;
    private static long observed;
    private static long dropped;
    private static long tntEvents;
    private static long tntRestoreEvents;
    private static long asyncEvents;
    private static long tickAcceptedCallbacks;
    private static long preConflictOverwritten;
    private static Object restoreNeighborSource;
    private static int thisTick;
    private static String lastAction;
    private static boolean startupStatusLogged;

    private UndoEventTrace() {}

    public static boolean enabled() { return ENABLED; }

    /**
     * Report diagnostic flags once per integrated/dedicated server startup, even
     * when the undoRedo rule or the optional trace is disabled.
     */
    public static void logStartupStatus(boolean ruleEnabled) {
        if (startupStatusLogged) return;
        startupStatusLogged = true;
        LOGGER.info("[CDA/Undo/M0] startup ruleEnabled={} traceEnabled={} windowTicks={} restoreTntGuardEnabled={}",
                ruleEnabled, ENABLED, WINDOW_TICKS, UndoRestoreTntGuard.enabled());
    }

    public static void resetStartupStatus() {
        startupStatusLogged = false;
    }

    /**
     * Avoid allocating event descriptions after the per-tick budget is exhausted.
     * 达到每刻限额后，不再构建事件描述。
     */
    public static boolean canRecord() {
        if (!ENABLED) return false;
        if (thisTick >= MAX_PER_TICK) {
            observed++;
            dropped++;
            return false;
        }
        return true;
    }

    public static void onServerTick(long serverTick) {
        if (!ENABLED) return;
        epoch = serverTick;
        thisTick = 0;
    }

    /**
     * Report only after the complete server tick, so actions at the window boundary are included.
     * 在完整服务端刻结束后报告，确保窗口边界刻内的操作也被记录。
     */
    public static void onServerTickEnd(long serverTick) {
        if (!ENABLED) return;
        epoch = serverTick;
        if (isReportDue(serverTick, reportAt)) report();
    }

    static boolean isReportDue(long serverTick, long reportAt) {
        return reportAt >= 0 && serverTick >= reportAt;
    }

    static boolean startsNewWindow(String phase, long reportAt) {
        return "undo.begin".equals(phase)
                || ("redo.begin".equals(phase) && reportAt < 0);
    }

    private static void startWindow(String phase, long recordId) {
        PRE_UNDO.clear();
        PRE_UNDO.addAll(EVENTS.last(128));
        PRE_TNT.clear();
        PRE_TNT.addAll(TNT_EVENTS.last(PRE_TNT_LIMIT));
        PRE_TNT.addAll(TNT_RESTORE_EVENTS.last(PRE_TNT_LIMIT));
        PRE_CONFLICTS.clear();
        PRE_CONFLICTS.addAll(CONFLICT_EVENTS.last(64));
        preConflictOverwritten = CONFLICT_EVENTS.overwritten();
        CONFLICT_EVENTS.clear();
        EVENTS.clear();
        TNT_EVENTS.clear();
        TNT_RESTORE_EVENTS.clear();
        ASYNC_EVENTS.clear();
        ASYNC_RESCHEDULE.clear();
        ASYNC_PISTON.clear();
        TNT_STACKS.clear();
        TNT_STACK_COUNTS.clear();
        RESTORE_STACKS.clear();
        RESTORE_STACK_COUNTS.clear();
        restoreNeighborSource = null;
        observed = 0;
        dropped = 0;
        tntEvents = 0;
        tntRestoreEvents = 0;
        asyncEvents = 0;
        tickAcceptedCallbacks = 0;
        windowStartAction = phase;
        windowStartEpoch = epoch;
        operationRecordId = recordId;
    }

    public static void action(String phase, long recordId, long gameTime, int conflicts) {
        // Command results stay available even when high-frequency tracing is disabled.
        // 关闭高频追踪时，仍保留命令结果与有限冲突详情。
        if (phase.endsWith(".refused") || phase.endsWith(".complete")) {
            LOGGER.info("[CDA/Undo/Result] action={} record={} gameTime={} conflicts={}",
                    phase, recordId, gameTime, conflicts);
            if (phase.endsWith(".refused")) {
                for (String conflict : conflictSamples()) LOGGER.warn("[CDA/Undo/Result] {}", conflict);
            }
        }
        if (!ENABLED) return;
        if (startsNewWindow(phase, reportAt)) startWindow(phase, recordId);
        if ("undo.begin".equals(phase) || "redo.begin".equals(phase)) {
            operationRecordId = recordId;
            reportAt = epoch + WINDOW_TICKS;
        }
        lastAction = phase + " record=" + recordId + " gameTime=" + gameTime;
        // Operation markers must survive even if this tick exhausted the event budget.
        observed++;
        EVENTS.add("epoch=" + epoch + " " + phase + " record=" + recordId
                + " gameTime=" + gameTime + " conflicts=" + conflicts);
    }

    /**
     * @return true when the event was retained in the current diagnostic ring.
     *         事件成功写入当前诊断环形缓存时返回 true。
     */
    public static boolean record(String type, String detail) {
        if (!ENABLED) return false;
        observed++;
        if (thisTick++ >= MAX_PER_TICK) {
            dropped++;
            return false;
        }
        EVENTS.add("epoch=" + epoch + " " + type + " " + detail);
        return true;
    }

    /**
     * Record genuine TNT lifecycle events in a separate, bounded priority ring.
     * 真实 TNT 事件使用独立有界缓存，不受普通事件的每刻限额影响。
     */
    public static void tnt(String type, String detail) {
        if (!ENABLED) return;
        String event = "epoch=" + epoch + " " + type + " " + withOperationRecord(detail);
        TNT_EVENTS.add(event);
        if (reportAt < 0) return;

        observed++;
        tntEvents++;
        if (TNT_STACKS.size() >= MAX_TNT_STACKS
                || TNT_STACK_COUNTS.getOrDefault(type, 0) >= MAX_TNT_STACKS_PER_TYPE) return;

        TNT_STACKS.add(callStack(event));
        TNT_STACK_COUNTS.merge(type, 1, Integer::sum);
    }

    /**
     * Preserve async lifecycle and replay timing without competing with
     * piston/observer events. No world/entity references are retained.
     */
    public static void async(String type, String detail) {
        if (!ENABLED || reportAt < 0) return;
        observed++;
        asyncEvents++;
        String event = "epoch=" + epoch + " " + type + " " + withOperationRecord(detail);
        if ("tick.reschedule".equals(type)) ASYNC_RESCHEDULE.add(event);
        else if ("blockevent.piston.dispatch".equals(type)) ASYNC_PISTON.add(event);
        else ASYNC_EVENTS.add(event);
    }

    /**
     * Retain pruned conflicts outside the ordinary per-tick event budget.
     * Conflict pruning occurs before the Undo/Redo diagnostic window opens.
     */
    public static void beginConflictScan() {
        CONFLICT_EVENTS.clear();
    }

    public static boolean canRecordConflict() { return ENABLED || CONFLICT_EVENTS.size() < 8; }

    static List<String> conflictSamples() { return CONFLICT_EVENTS.last(CONFLICT_EVENTS.size()); }

    public static void conflict(String type, String detail) {
        if (canRecordConflict()) CONFLICT_EVENTS.add((ENABLED ? "epoch=" + epoch + " " : "") + type + " " + detail);
    }

    /**
     * Tracks the current neighbor-update source only while its synchronous call runs.
     * This does not retain world or entity references or affect neighbor execution.
     */
    public static void neighborSource(Object pos) {
        if (ENABLED) restoreNeighborSource = pos;
    }

    public static void clearNeighborSource() {
        if (ENABLED) restoreNeighborSource = null;
    }

    public static String neighborSource() {
        return restoreNeighborSource == null ? "none" : restoreNeighborSource.toString();
    }

    /**
     * Record snapshot restoration separately from genuine gameplay events.
     * 将恢复流程触及的 TNT 独立记录，不误判为游戏内点燃。
     */
    public static void tntRestore(String type, String detail) {
        tntRestore(type, detail, false);
    }

    /**
     * Capture a few restoration-path call stacks only for explicitly flagged,
     * unexpected TNT creation and TNT-block removal during restoration.
     */
    public static void tntRestore(String type, String detail, boolean sampleStack) {
        if (!ENABLED) return;
        String event = "epoch=" + epoch + " " + type + " " + withOperationRecord(detail);
        TNT_RESTORE_EVENTS.add(event);
        if (reportAt < 0) return;
        observed++;
        tntRestoreEvents++;
        if (!sampleStack || RESTORE_STACKS.size() >= RESTORE_STACK_LIMIT
                || RESTORE_STACK_COUNTS.getOrDefault(type, 0) >= RESTORE_STACKS_PER_TYPE) return;
        RESTORE_STACKS.add(callStack(event));
        RESTORE_STACK_COUNTS.merge(type, 1, Integer::sum);
    }

    private static String callStack(String event) {
        StringBuilder sample = new StringBuilder(event);
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (int i = 3; i < Math.min(stack.length, 21); i++)
            sample.append("\n  at ").append(stack[i]);
        return sample.toString();
    }

    /**
     * This callback proves only that LevelChunkTicks invoked its successful-add listener.
     * 仅证明 LevelChunkTicks 触发成功添加回调；不能代表全部原版队列或去重结果。
     */
    public static void tickAccepted(Object tick, long recordId, Object pos, Object type, long due) {
        if (!ENABLED) return;
        if (reportAt >= 0) tickAcceptedCallbacks++;
        if (canRecord()) record("tick.accepted.callback",
                "record=" + recordId + " pos=" + pos + " type=" + type + " due=" + due
                        + " tickIdentity=" + System.identityHashCode(tick));
    }

    private static String withOperationRecord(String detail) {
        return detail + " operationRecord=" + operationRecordId;
    }

    public static void reset() {
        if (!ENABLED) { CONFLICT_EVENTS.clear(); return; }
        if (reportAt >= 0) report();
        EVENTS.clear();
        TNT_EVENTS.clear();
        TNT_RESTORE_EVENTS.clear();
        ASYNC_EVENTS.clear();
        ASYNC_RESCHEDULE.clear();
        ASYNC_PISTON.clear();
        PRE_UNDO.clear();
        PRE_TNT.clear();
        PRE_CONFLICTS.clear();
        CONFLICT_EVENTS.clear();
        TNT_STACKS.clear();
        TNT_STACK_COUNTS.clear();
        RESTORE_STACKS.clear();
        RESTORE_STACK_COUNTS.clear();
        preConflictOverwritten = 0;
        restoreNeighborSource = null;
        reportAt = -1;
        windowStartEpoch = -1;
        windowStartAction = null;
        operationRecordId = NO_RECORD;
        epoch = 0;
        thisTick = 0;
        observed = 0;
        dropped = 0;
        tntEvents = 0;
        tntRestoreEvents = 0;
        asyncEvents = 0;
        tickAcceptedCallbacks = 0;
        lastAction = null;
    }

    private static void report() {
        reportAt = -1;
        int eventBufferSize = EVENTS.size();
        long eventBufferOverwritten = EVENTS.overwritten();
        int eventOutputOmitted = Math.max(0, eventBufferSize - EVENT_OUTPUT_LIMIT);
        long tntStackOmitted = Math.max(0L, tntEvents - TNT_STACKS.size());

        LOGGER.warn("[CDA/Undo/M0] BEGIN windowStartAction={} windowStartEpoch={} operationRecord={} lastAction={} epoch={} observed={} dropped={} eventBufferSize={} eventBufferOverwritten={} eventOutputLimit={} eventOutputOmitted={} tickAcceptedCallbacks={} tntEvents={} tntDropped={} tntBufferSize={} tntStackSamples={} tntStackOmitted={} tntRestoreEvents={} tntRestoreDropped={} tntRestoreBufferSize={} windowTicks={} preConflictCount={} preConflictOverwritten={} conflictCount={} conflictOverwritten={} restoreStackSamples={} asyncEvents={} asyncDropped={} asyncBufferSize={} asyncRescheduleEvents={} asyncRescheduleOmitted={} asyncPistonEvents={} asyncPistonOmitted={}",
                windowStartAction, windowStartEpoch, operationRecordId, lastAction, epoch, observed, dropped,
                eventBufferSize, eventBufferOverwritten, EVENT_OUTPUT_LIMIT, eventOutputOmitted,
                tickAcceptedCallbacks, tntEvents, TNT_EVENTS.overwritten(), TNT_EVENTS.size(),
                TNT_STACKS.size(), tntStackOmitted, tntRestoreEvents,
                TNT_RESTORE_EVENTS.overwritten(), TNT_RESTORE_EVENTS.size(), WINDOW_TICKS,
                PRE_CONFLICTS.size(), preConflictOverwritten, CONFLICT_EVENTS.size(),
                CONFLICT_EVENTS.overwritten(), RESTORE_STACKS.size(),
                asyncEvents, ASYNC_EVENTS.overwritten() + ASYNC_RESCHEDULE.omitted() + ASYNC_PISTON.omitted(),
                ASYNC_EVENTS.size() + ASYNC_RESCHEDULE.size() + ASYNC_PISTON.size(),
                ASYNC_RESCHEDULE.total(), ASYNC_RESCHEDULE.omitted(),
                ASYNC_PISTON.total(), ASYNC_PISTON.omitted());
        for (String event : PRE_UNDO) LOGGER.warn("[CDA/Undo/M0] before {}", event);
        for (String event : PRE_TNT) LOGGER.warn("[CDA/Undo/M0] before.tnt {}", event);
        for (String conflict : PRE_CONFLICTS) LOGGER.warn("[CDA/Undo/M0] before.conflict {}", conflict);
        for (String conflict : CONFLICT_EVENTS.last(CONFLICT_EVENTS.size()))
            LOGGER.warn("[CDA/Undo/M0] conflict {}", conflict);
        for (String event : EVENTS.last(EVENT_OUTPUT_LIMIT)) LOGGER.warn("[CDA/Undo/M0] event {}", event);
        for (String event : TNT_EVENTS.last(TNT_EVENTS.size())) LOGGER.warn("[CDA/Undo/M0] tnt {}", event);
        for (String event : ASYNC_EVENTS.last(ASYNC_EVENTS.size()))
            LOGGER.warn("[CDA/Undo/M0] async {}", event);
        for (String event : ASYNC_RESCHEDULE.samples())
            LOGGER.warn("[CDA/Undo/M0] async {}", event);
        for (String event : ASYNC_PISTON.samples())
            LOGGER.warn("[CDA/Undo/M0] async {}", event);
        for (String event : TNT_RESTORE_EVENTS.last(TNT_RESTORE_EVENTS.size()))
            LOGGER.warn("[CDA/Undo/M0] tnt.restore {}", event);
        for (String trace : TNT_STACKS) LOGGER.warn("[CDA/Undo/M0] TNT_CALL_STACK\n{}", trace);
        for (String trace : RESTORE_STACKS) LOGGER.warn("[CDA/Undo/M0] TNT_RESTORE_CALL_STACK\n{}", trace);
        LOGGER.warn("[CDA/Undo/M0] END");

        PRE_UNDO.clear();
        PRE_TNT.clear();
        PRE_CONFLICTS.clear();
        TNT_STACKS.clear();
        TNT_STACK_COUNTS.clear();
        RESTORE_STACKS.clear();
        RESTORE_STACK_COUNTS.clear();
        preConflictOverwritten = 0;
        restoreNeighborSource = null;
        CONFLICT_EVENTS.clear();
        EVENTS.clear();
        TNT_EVENTS.clear();
        TNT_RESTORE_EVENTS.clear();
        ASYNC_EVENTS.clear();
        ASYNC_RESCHEDULE.clear();
        ASYNC_PISTON.clear();
        asyncEvents = 0;
        windowStartAction = null;
        windowStartEpoch = -1;
        operationRecordId = NO_RECORD;
    }

    /**
     * Keep the first causal events and a bounded trailing sample of a noisy stream,
     * without duplicating the overlapping prefix and tail in the report.
     */
    static final class SampledRing {
        private final List<String> first = new ArrayList<>();
        private final int firstLimit;
        private final BoundedRing last;
        private long total;

        SampledRing(int firstLimit, int lastLimit) {
            if (firstLimit <= 0) throw new IllegalArgumentException("firstLimit");
            this.firstLimit = firstLimit;
            this.last = new BoundedRing(lastLimit);
        }

        void add(String value) {
            total++;
            if (first.size() < firstLimit) first.add(value);
            last.add(value);
        }

        long total() { return total; }

        List<String> samples() {
            List<String> tail = last.last(last.size());
            int overlap = (int) Math.max(0L, (long) first.size() + tail.size() - total);
            List<String> result = new ArrayList<>(first.size() - overlap + tail.size());
            result.addAll(first.subList(0, first.size() - overlap));
            result.addAll(tail);
            return result;
        }

        int size() { return samples().size(); }

        long omitted() { return total - size(); }

        void clear() {
            first.clear();
            last.clear();
            total = 0;
        }
    }

    /**
     * Simple overwrite ring for bounded diagnostics; intentionally not a rollback event store.
     * 有界诊断专用的覆盖式环形缓存，不作为回滚事件存储。
     */
    static final class BoundedRing {
        private final String[] entries;
        private int next;
        private int size;
        private long overwritten;

        BoundedRing(int capacity) {
            if (capacity <= 0) throw new IllegalArgumentException("capacity");
            entries = new String[capacity];
        }

        void add(String value) {
            if (size == entries.length) overwritten++;
            else size++;
            entries[next] = value;
            next = (next + 1) % entries.length;
        }

        int size() { return size; }

        long overwritten() { return overwritten; }

        List<String> last(int limit) {
            int count = Math.min(size, Math.max(0, limit));
            List<String> result = new ArrayList<>(count);
            for (int i = count; i > 0; i--)
                result.add(entries[(next - i + entries.length) % entries.length]);
            return result;
        }

        void clear() {
            java.util.Arrays.fill(entries, null);
            next = 0;
            size = 0;
            overwritten = 0;
        }
    }
}
