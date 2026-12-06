/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.snifferegg;

import carpetddsaddition.generated.DDSRules;

/** Server-side switch; the allow-list is a data-pack block tag. */
public final class SnifferEggHatchingRestriction {
    private SnifferEggHatchingRestriction() {}

    public static boolean enabled() {
        return DDSRules.snifferEggHatchingRestriction();
    }
}
