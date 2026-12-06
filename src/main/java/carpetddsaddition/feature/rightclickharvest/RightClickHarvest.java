/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.rightclickharvest;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the right-click crop harvesting rule.
 * 提供右键收获作物规则状态。
 */
public final class RightClickHarvest {
    private RightClickHarvest() {}
    public static boolean enabled() { return DDSRules.rightClickHarvest(); }
}
