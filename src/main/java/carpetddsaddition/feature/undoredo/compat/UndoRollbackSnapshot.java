/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import java.util.LinkedHashMap;
import java.util.Map;

final class UndoRollbackSnapshot {
    private UndoRollbackSnapshot() {}

    static <K, V> Runnable capture(Iterable<K> keys, Function<K, V> capture,
                                  ToLongFunction<V> estimate, BiConsumer<K, V> restore, long maxBytes) {
        Map<K, V> values = new LinkedHashMap<>();
        long bytes = 64L;
        for (K key : keys) {
            V value = capture.apply(key);
            bytes = Math.addExact(bytes, Math.addExact(24L, estimate.applyAsLong(value)));
            if (bytes > maxBytes) throw new IllegalStateException("Rollback checkpoint exceeds history budget");
            values.put(key, value);
        }
        return () -> values.forEach(restore);
    }
}
