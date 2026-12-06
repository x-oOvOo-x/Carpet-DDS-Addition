/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.directblockdrops;

import carpetddsaddition.generated.DDSRules;

/**
 * Controls direct-block-drop enablement and runtime reset.
 * 管理直接方块掉落规则及运行时状态清理。
 */
public final class DirectBlockDrops {
    private DirectBlockDrops() {}
    public static boolean enabled() { return DDSRules.directBlockDrops(); }
    public static void onRuleChanged() { if (!enabled()) resetRuntimeState(); }
    public static void resetRuntimeState() {
        DirectDropAttribution.revokeAll();
        PendingDirectDropTicks.clearAll();
        PendingDirectDropSupportCascade.clearAll();
        DirectDropContext.clear();
        ScheduledDirectDropContext.clear();
        DirectDropFallingContext.clear();
    }
}
