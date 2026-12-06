/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.hat;

import carpetddsaddition.feature.hat.compat.HatItemCompat;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Server-authoritative, single-item /hat equipment transfer.
 * 服务端权威执行单个物品的帽子更换。
 */
public final class Hat {
    private Hat() {}

    /** Shared eligibility for command and direct head-slot insertion.
     * 命令与头盔槽直接放入共用的物品校验。
     */
    public static boolean canWear(ItemStack stack) {
        return !stack.isEmpty() && !HatItemCompat.isNonEmptyShulker(stack);
    }

    public static int equipOne(ServerPlayer player) {
        if (!DDSRules.hat() || player.isSpectator()) return 0;

        ItemStack hand = player.getMainHandItem();
        if (!canWear(hand)) return 0;

        ItemStack previous = player.getItemBySlot(EquipmentSlot.HEAD);
        boolean creative = player.isCreative();
        if (!creative && HatItemCompat.hasBindingCurse(previous)) return 0;

        // Transfer only one held item; Creative deliberately retains its source stack.
        // 仅转移主手的一个物品；创造模式保留原物品堆。
        ItemStack equipped = HatItemCompat.takeOne(hand, creative);
        player.setItemSlot(EquipmentSlot.HEAD, equipped);
        HatItemCompat.returnOrDrop(player, previous);
        HatItemCompat.sync(player);
        return 1;
    }
}

