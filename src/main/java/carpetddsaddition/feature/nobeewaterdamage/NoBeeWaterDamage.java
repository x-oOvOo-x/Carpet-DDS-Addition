/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.nobeewaterdamage;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the bee water-damage suppression rule.
 * 提供蜜蜂免受水伤害的规则状态。
 */
public final class NoBeeWaterDamage {
    private NoBeeWaterDamage() {}
    public static boolean enabled() { return DDSRules.noBeeWaterDamage(); }
}
