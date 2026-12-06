/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.bettertotemofundying;

import carpetddsaddition.feature.bettertotemofundying.compat.BetterTotemCompat;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Adds server-side totem sources without modifying the player's real hands. */
public final class BetterTotemOfUndying {
    private BetterTotemOfUndying() {}

    public static boolean enabled() { return DDSRules.betterTotemOfUndying(); }

    public static PendingUse prepare(ServerPlayer player) {
        return enabled() && !BetterTotemCompat.hasHandProtection(player)
                ? BetterTotemCompat.find(player) : null;
    }

    public interface PendingUse {
        /** Detached one-count stack offered only inside vanilla's protection check. */
        ItemStack preview();
        /** Consume exactly one totem from the selected authoritative source. */
        boolean consume();
    }
}
