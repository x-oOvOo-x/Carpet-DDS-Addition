/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.nobeeanger;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the bee anger suppression rule.
 * 提供蜜蜂愤怒抑制规则状态。
 */
public final class NoBeeAnger {
    private NoBeeAnger() {}
    public static boolean enabled() { return DDSRules.noBeeAnger(); }
}
