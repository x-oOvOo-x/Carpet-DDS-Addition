/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo;

import carpetddsaddition.feature.undoredo.compat.UndoActionRecorder;
import carpetddsaddition.feature.undoredo.compat.UndoAsyncFreeze;
import carpetddsaddition.feature.undoredo.compat.UndoEntityLifecycle;
import carpetddsaddition.feature.undoredo.compat.UndoEventTrace;
import carpetddsaddition.feature.undoredo.compat.UndoManager;
import carpetddsaddition.feature.undoredo.compat.UndoPerfMetrics;
import carpetddsaddition.feature.undoredo.compat.UndoSourceDiagnostics;
import carpetddsaddition.generated.DDSRules;

/**
 * Coordinates Undo/Redo activation and server-tick lifecycle events.
 * 协调撤销重做的规则状态与服务端刻生命周期。
 */
public final class UndoRedo {

    private UndoRedo() {
    }

    public static boolean enabled() {
        return DDSRules.undoRedo();
    }


    /*
     * ============================================================
     * Rule lifecycle
     * ============================================================
     */

    public static void onRuleChanged() {
        if (enabled()) {
            return;
        }

        resetRuntimeState();
    }


    /*
     * ============================================================
     * Server lifecycle
     * ============================================================
     */

    /**
     * Expires dangling actions and advances the freeze clock at tick start.
     * 服务端刻开始时清理残留操作并推进冻结计时。
     */
    public static void onServerTickStart() {
        boolean ruleEnabled = enabled();
        UndoEventTrace.logStartupStatus(ruleEnabled);
        UndoPerfMetrics.logStartupStatus();
        if (!ruleEnabled) {
            return;
        }

        UndoAsyncFreeze.advanceServerTick();
        UndoEventTrace.onServerTick(UndoAsyncFreeze.currentServerTick());
        UndoActionRecorder.abortDanglingActions();
        UndoEntityLifecycle.clear();
    }

    /**
     * Flushes deferred requeues after the tick's recorded work has finished.
     * 服务端刻结束时清理记录状态并恢复延迟任务。
     */
    public static void onServerTickEnd() {
        if (!enabled()) {
            return;
        }

        UndoActionRecorder.abortDanglingActions();
        UndoEntityLifecycle.clear();
        UndoAsyncFreeze.flushDeferred();
        UndoEventTrace.onServerTickEnd(UndoAsyncFreeze.currentServerTick());
        UndoPerfMetrics.onServerTickEnd(UndoAsyncFreeze.currentServerTick());
    }

    public static void onServerStop() {
        resetRuntimeState();
        UndoEventTrace.resetStartupStatus();
        UndoPerfMetrics.resetStartupStatus();
    }


    /*
     * ============================================================
     * Runtime state
     * ============================================================
     */

    public static void resetRuntimeState() {
        UndoEventTrace.reset();
        UndoSourceDiagnostics.clear();
        UndoPerfMetrics.reset();
        UndoManager.clearAll();
        UndoEntityLifecycle.clear();
        UndoAsyncFreeze.clear();
    }
}
