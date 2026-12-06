/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo;

/**
 * Identifies the origin of a recorded undoable change.
 * 标识可撤销变更的触发来源。
 */
public enum UndoCause {
    BREAK_BLOCK,
    USE_BLOCK,
    USE_ITEM,
    USE_ENTITY,
    ATTACK_ENTITY,
    CONTAINER_MENU,
    COMMAND,
    UNKNOWN
}
