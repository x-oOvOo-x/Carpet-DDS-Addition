/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/**
 * Exposes the undo record associated with a burn origin.
 * 暴露燃烧操作关联的撤销记录来源。
 */
public interface UndoBurnOriginAccess {
    //#if MC >= 12109
    //$$ long dds$getUndoBurnOriginId();
    //$$ void dds$setUndoBurnOriginId(long recordId);
    //#endif
}
