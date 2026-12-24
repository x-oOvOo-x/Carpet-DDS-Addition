/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

/**
 * Non-mutating pending-loot state exposed by the vanilla loot-container mixin.
 * The remote scanner must not generate unopened chest loot tables.
 */
public interface MaterialSupplyLootTableState {
    boolean dds$hasPendingLootTable();
}
