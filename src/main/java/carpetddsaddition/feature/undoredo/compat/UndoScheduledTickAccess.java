/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/**
 * Exposes scheduled-tick provenance for undo tracking.
 * 提供计划刻的撤销因果来源接口。
 */
public interface UndoScheduledTickAccess {
    long dds$getUndoPauseBaseline();

    void dds$setUndoPauseBaseline(long pauseTicks);

    UndoScheduledTickCausality.Trace dds$getUndoCausalTrace();

    void dds$setUndoCausalTrace(UndoScheduledTickCausality.Trace trace);
}

