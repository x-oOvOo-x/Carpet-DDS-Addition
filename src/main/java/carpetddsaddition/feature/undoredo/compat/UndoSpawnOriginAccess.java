/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/**
 * Exposes the undo record associated with entity spawning.
 * 提供实体生成对应的撤销来源记录。
 */
public interface UndoSpawnOriginAccess {
    long dds$getUndoSpawnOriginId();

    void dds$setUndoSpawnOriginId(long recordId);
}
