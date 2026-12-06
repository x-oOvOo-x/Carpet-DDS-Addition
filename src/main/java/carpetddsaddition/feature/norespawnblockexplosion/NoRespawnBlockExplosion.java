/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.norespawnblockexplosion;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the bed and respawn-anchor explosion protection rule.
 * 提供床与重生锚的爆炸保护规则状态。
 */
public final class NoRespawnBlockExplosion {
    private NoRespawnBlockExplosion() {}
    public static boolean enabled() { return DDSRules.noRespawnBlockExplosion(); }
}
