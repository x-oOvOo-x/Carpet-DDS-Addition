/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/** Sticky recording completeness; releasing memory cannot repair a missing history.
 *  记录完整性一旦失效便保持失效；释放内存不能补回遗漏历史。 */
final class UndoRecordingBudget {
    private final long limit;
    private String reason;

    UndoRecordingBudget(long limit) {
        if (limit < 0L) throw new IllegalArgumentException("Negative snapshot limit");
        this.limit = limit;
    }

    boolean observe(long bytes) {
        if (bytes < 0L || bytes > limit) invalidate("snapshot budget exceeded");
        return isComplete();
    }

    void invalidate(String cause) {
        if (cause == null || cause.trim().isEmpty()) throw new IllegalArgumentException("Missing incomplete-history cause");
        if (reason == null) reason = cause;
    }

    boolean isComplete() { return reason == null; }
    String reason() { return reason; }
}
