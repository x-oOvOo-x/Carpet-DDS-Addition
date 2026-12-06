/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/**
 * Compact continuity token; the scheduled tick separately carries its record ID.
 * 紧凑的来源连续性标记；计划刻另外保存所属记录 ID。
 *
 * Repetition cannot distinguish a finite counter from a persistent clock. Keep
 * source identity without retaining an ancestor graph or scheduler references.
 * 重复次数无法区分有限计数器和持续时钟；保留来源，不保存祖先图或调度器引用。
 */
public final class UndoScheduledTickCausality {
    private UndoScheduledTickCausality() {}

    public static Trace extend(Trace parent, Object scheduler, Object type, long position) {
        long started = UndoPerfMetrics.beginCausalExtend();
        Trace source = parent == null ? new Trace() : parent;
        UndoPerfMetrics.endCausalExtend(started, 0);
        return source;
    }

    public static final class Trace {
        private Trace() {}
    }
}
