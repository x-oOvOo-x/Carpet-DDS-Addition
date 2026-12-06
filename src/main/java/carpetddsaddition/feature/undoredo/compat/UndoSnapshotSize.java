/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/** Incremental retained snapshot bytes. Null means an absent entry. | 增量统计快照占用；null 表示条目不存在。 */
final class UndoSnapshotSize {
    private final long containerBytes;
    private final long entryBytes;
    private long bytes;

    UndoSnapshotSize(long containerBytes, long entryBytes) {
        this.containerBytes = containerBytes;
        this.entryBytes = entryBytes;
    }

    void addContainer() { bytes += containerBytes; }
    void removeContainer() { bytes -= containerBytes; }
    void replace(Long previous, Long next) {
        bytes += (next == null ? 0L : entryBytes + next) - (previous == null ? 0L : entryBytes + previous);
    }
    void clear() { bytes = 0L; }
    long bytes() { return bytes; }
}
