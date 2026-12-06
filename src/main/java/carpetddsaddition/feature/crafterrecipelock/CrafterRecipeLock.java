/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.crafterrecipelock;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the rule controlling crafter recipe locking.
 * 提供合成器配方锁定规则入口。
 */
public final class CrafterRecipeLock {
    private CrafterRecipeLock() {}
    public static boolean enabled() { return DDSRules.crafterRecipeLock(); }
}
