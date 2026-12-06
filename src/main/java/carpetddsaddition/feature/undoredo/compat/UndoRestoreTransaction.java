/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/** Publish history only after restore; preserve both failures when recovery fails.
 *  恢复成功后才提交历史；恢复与回退同时失败时保留两个异常。 */
final class UndoRestoreTransaction {
    private UndoRestoreTransaction() {}

    static void run(Runnable apply, Runnable rollback, Runnable commit) {
        run(apply, () -> {}, rollback, commit);
    }

    static void run(Runnable apply, Runnable verify, Runnable rollback, Runnable commit) {
        run(apply, verify, () -> {}, rollback, commit);
    }

    // Resume native work only after verification. Queue restoration compensates its own partial failures.
    // 全部验证通过后才恢复原生队列；队列恢复负责撤销自身的部分插入。
    static void run(Runnable apply, Runnable verify, Runnable restoreQueues, Runnable rollback, Runnable commit) {
        try {
            apply.run();
            verify.run();
            restoreQueues.run();
        } catch (RuntimeException failure) {
            try { rollback.run(); }
            catch (RuntimeException rollbackFailure) { failure.addSuppressed(rollbackFailure); }
            throw failure;
        }
        commit.run();
    }
}
