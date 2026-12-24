/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import java.util.function.IntPredicate;

/**
 * Chooses a destination less likely to change while the printer consumes materials.
 * 选择打印机消耗材料期间较不容易变化的目标槽位。
 */
final class MaterialSupplyInventorySlotPolicy {
    private MaterialSupplyInventorySlotPolicy() {
    }

    static int findStableBatchSlot(int size, int selectedSlot,
                                   IntPredicate isEmpty, IntPredicate isCompatible) {
        if (size <= 0) return -1;
        int hotbarEnd = Math.min(9, size);
        int selected = selectedSlot >= 0 && selectedSlot < hotbarEnd ? selectedSlot : -1;

        for (int slot = hotbarEnd; slot < size; slot++) {
            if (isEmpty.test(slot)) return slot;
        }
        for (int slot = hotbarEnd; slot < size; slot++) {
            if (isCompatible.test(slot)) return slot;
        }
        for (int slot = 0; slot < hotbarEnd; slot++) {
            if (slot != selected && isEmpty.test(slot)) return slot;
        }
        for (int slot = 0; slot < hotbarEnd; slot++) {
            if (slot != selected && isCompatible.test(slot)) return slot;
        }
        if (selected >= 0 && (isEmpty.test(selected) || isCompatible.test(selected))) {
            return selected;
        }
        return -1;
    }
}
