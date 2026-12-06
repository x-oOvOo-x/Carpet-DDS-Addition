/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.nobabypiglinitempickup;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the baby-piglin pickup restriction rule.
 * 提供幼年猪灵拾取限制的规则状态。
 */
public final class NoBabyPiglinItemPickup {
    private NoBabyPiglinItemPickup() {}
    public static boolean enabled() { return DDSRules.noBabyPiglinItemPickup(); }
}
