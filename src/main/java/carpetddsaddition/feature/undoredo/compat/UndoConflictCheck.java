/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import java.util.ArrayList;
import java.util.List;

/** Record-wide read-only validation before snapshot refresh. | 全记录只读校验，成功后才刷新快照。 */
final class UndoConflictCheck {
    private final List<Runnable> refreshes = new ArrayList<>();
    private int conflicts;

    boolean require(boolean valid) {
        if (!valid) conflicts++;
        return valid;
    }

    boolean requireSnapshots(Object before, Object after) {
        return require(before != null && after != null);
    }

    void refresh(Runnable refresh) { refreshes.add(refresh); }
    int conflicts() { return conflicts; }

    boolean commitRefreshes() {
        if (conflicts != 0) {
            refreshes.clear();
            return false;
        }
        for (Runnable refresh : refreshes) refresh.run();
        refreshes.clear();
        return true;
    }
}
