/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.noairborneminingpenalty;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the airborne mining penalty rule state.
 * 提供空中挖掘惩罚规则状态。
 */
public final class NoAirborneMiningPenalty {
    private NoAirborneMiningPenalty() {}
    public static boolean enabled() { return DDSRules.noAirborneMiningPenalty(); }
}
