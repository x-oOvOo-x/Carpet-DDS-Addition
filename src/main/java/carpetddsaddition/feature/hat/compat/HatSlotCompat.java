/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.hat.compat;

import carpet.patches.EntityPlayerMPFake;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.Slot;

/**
 * Restricts relaxed insertion to the server player's own inventory head slot.
 * 仅放宽服务端玩家自身普通背包的头盔槽。
 */
public final class HatSlotCompat {
    private HatSlotCompat() {}

    public static boolean applies(LivingEntity owner, Slot slot) {
        if (!DDSRules.hat() || !(owner instanceof ServerPlayer) || owner instanceof EntityPlayerMPFake) return false;
        ServerPlayer player = (ServerPlayer) owner;
        return !player.isSpectator() && player.containerMenu == player.inventoryMenu
                && player.inventoryMenu.getSlot(5) == slot;
    }
}
