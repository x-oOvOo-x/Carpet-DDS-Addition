/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/**
 * Exposes the causal undo origin stored by an object.
 * 暴露对象保存的撤销因果来源。
 */
public interface UndoOriginAccess {
    long dds$getUndoOriginId();

    void dds$setUndoOriginId(long recordId);
}
