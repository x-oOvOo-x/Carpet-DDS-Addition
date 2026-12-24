/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery.compat;

import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyContainerAccess;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyWorldScan;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessLease;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * Copies one physical storage inventory without transferring items.
 * 仅复制单个物理容器库存，不执行取材；调用方仍须独立校验查询权限与限额。
 */
public final class InventoryQueryStorage {
    public enum Status { READ, UNAVAILABLE, DENIED, BUSY }
    public static final class Result {
        public final Status status;
        public final List<ItemStack> stacks;

        private Result(Status status, List<ItemStack> stacks) {
            this.status = status;
            this.stacks = Collections.unmodifiableList(stacks);
        }
    }

    private InventoryQueryStorage() {}

    public static Result read(ServerPlayer player, ServerLevel level, MaterialSupplyWorldScan.Source source) {
        return read(player, level, source, false);
    }

    public static Result read(ServerPlayer player, ServerLevel level, MaterialSupplyWorldScan.Source source,
                              boolean nearbyLocation) {
        if (player == null || level == null || source == null)
            return unavailable(Status.UNAVAILABLE);

        Container storage = source.resolve(level);
        if (storage == null) return unavailable(Status.UNAVAILABLE);
        // Preserve existing vanilla lock and pending loot-table checks before reading a slot.
        // 读取槽位前沿用原版锁箱和未生成战利品检查。
        boolean permitted = nearbyLocation
                ? MaterialSupplyContainerAccess.canReadInventory(player, storage)
                : MaterialSupplyContainerAccess.canWithdraw(player, storage);
        if (!permitted)
            return unavailable(Status.DENIED);

        int size = storage.getContainerSize();
        if (size < 0 || size > 54) return unavailable(Status.UNAVAILABLE);
        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = storage.getItem(slot);
            if (stack.isEmpty()) continue;
            if (QuickContainerAccessLease.isHeldByAnyone(stack))
                return unavailable(Status.BUSY);
            stacks.add(stack.copy());
        }
        return new Result(Status.READ, stacks);
    }

    private static Result unavailable(Status status) {
        return new Result(status, Collections.emptyList());
    }
}
