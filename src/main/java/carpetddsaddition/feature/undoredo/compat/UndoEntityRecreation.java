/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** A failed factory or insertion must reach the restore transaction, not publish success.
 *  创建或插入失败必须进入恢复事务的异常路径，不得被当作成功。 */
final class UndoEntityRecreation {
    private UndoEntityRecreation() {}

    static <T> void restore(Supplier<T> create, Consumer<T> load, Predicate<T> insert) {
        T entity = create.get();
        if (entity == null) throw new IllegalStateException("Entity factory rejected restore");
        load.accept(entity);
        if (!insert.test(entity)) throw new IllegalStateException("World rejected restored entity");
    }
}
