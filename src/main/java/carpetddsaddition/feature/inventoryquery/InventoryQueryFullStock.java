/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery;

import java.util.Map;
import java.util.TreeMap;

/**
 * Optional bounded all-item result of the same authorized scan.
 * 同一次授权扫描的可选全物品汇总，超限时整体降级而非截断。
 */
public final class InventoryQueryFullStock {
    public static final int MAX_ITEMS = 8192, MAX_TEXT = 24000;
    private Map<String, Long> counts = new TreeMap<>();

    public void add(Map<String, Long> container) {
        if (counts == null) return;
        try {
            for (Map.Entry<String, Long> entry : container.entrySet()) {
                counts.merge(entry.getKey(), entry.getValue(), Math::addExact);
                if (counts.size() > MAX_ITEMS) {
                    counts = null;
                    return;
                }
            }
        } catch (ArithmeticException error) {
            counts = null;
        }
    }

    /** Null means unavailable; an empty string means an observed empty scope. */
    public String encode() {
        if (counts == null) return null;
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            if (entry.getKey().length() > 128 || entry.getValue() <= 0) return null;
            if (text.length() != 0) text.append(';');
            text.append(entry.getKey()).append(',').append(entry.getValue());
            if (text.length() > MAX_TEXT) return null;
        }
        return text.toString();
    }
}
