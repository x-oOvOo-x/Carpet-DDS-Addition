/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.sneaktoggleirontrapdoor;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the sneak-to-toggle iron trapdoor rule.
 * 提供潜行切换铁活板门规则状态。
 */
public final class SneakToggleIronTrapdoor {
    private SneakToggleIronTrapdoor() {}
    public static boolean enabled() { return DDSRules.sneakToggleIronTrapdoor(); }
}
