/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/**
 * Exposes mutation record identifiers for undo provenance.
 * 暴露实体或对象的撤销变更记录标识。
 */
public interface UndoMutationAccess {
    long dds$getUndoMutationId();

    void dds$setUndoMutationId(long recordId);
}
