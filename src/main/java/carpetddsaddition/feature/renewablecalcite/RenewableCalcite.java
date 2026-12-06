/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.renewablecalcite;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the renewable calcite rule state.
 * 提供可再生方解石规则状态。
 */
public final class RenewableCalcite {
    private RenewableCalcite() {}
    public static boolean enabled() { return DDSRules.renewableCalcite(); }
}
