/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.playershulkerrestock;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

/**
 * Shared one-source quantity transfer, used by both loose and box-backed storage.
 * 仅在校验通过后执行单一来源的补货转移。
 */
public final class AutoRestockTransfer {
    private AutoRestockTransfer() {}

    public static boolean commit(int room, int available, BooleanSupplier valid, IntConsumer apply) {
        return commitChecked(room, available, valid, amount -> {
            apply.accept(amount);
            return true;
        }) > 0;
    }

    public static int commitChecked(int room, int available, BooleanSupplier valid, IntPredicate apply) {
        int amount = Math.min(room, available);
        return amount > 0 && valid.getAsBoolean() && apply.test(amount) ? amount : 0;
    }
}
