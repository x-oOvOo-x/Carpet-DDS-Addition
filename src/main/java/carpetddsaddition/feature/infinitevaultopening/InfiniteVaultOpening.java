/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.infinitevaultopening;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the repeatable vault reward rule state.
 * 提供宝库重复领取奖励的规则状态。
 */
public final class InfiniteVaultOpening {
    private InfiniteVaultOpening() {}
    public static boolean enabled() { return DDSRules.infiniteVaultOpening(); }
}
