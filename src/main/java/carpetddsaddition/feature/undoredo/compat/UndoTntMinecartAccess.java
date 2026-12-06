/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

/**
 * Exposes TNT minecart state required by undo tracking.
 * 提供 TNT 矿车撤销记录所需的状态。
 */
public interface UndoTntMinecartAccess {
    void dds$armUndoFromActivator(long recordId);

    void dds$armUndoFromSupport(long recordId);
}
