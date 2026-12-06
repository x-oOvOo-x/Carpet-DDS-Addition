/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.novillagerwitchconversion;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the villager lightning-conversion protection rule.
 * 提供村民防雷击变女巫的规则状态。
 */
public final class NoVillagerWitchConversion {
    private NoVillagerWitchConversion() {}
    public static boolean enabled() { return DDSRules.noVillagerWitchConversion(); }
}
