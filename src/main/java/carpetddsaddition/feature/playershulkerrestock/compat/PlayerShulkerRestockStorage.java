/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.playershulkerrestock.compat;

import carpetddsaddition.feature.playershulkerrestock.AutoRestockTransfer;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyRemoteRestock;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyInventoryTransfer;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyAvailability;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessItems;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessLease;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
//#if MC >= 11404 && MC <= 260401
import net.minecraft.core.NonNullList;
//#if MC >= 12005
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.item.component.ItemContainerContents;
//#else
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
//#endif
//#endif

/**
 * Server-authoritative refill using one source stack, with carried inventory preferred.
 * 由服务端权威背包与随身存储执行补货。
 */
public final class PlayerShulkerRestockStorage {
    private static final Logger LOGGER=LogManager.getLogger("Carpet DDS Addition");
    private PlayerShulkerRestockStorage() {}

    public static boolean restock(ServerPlayer player, int targetSlot, ItemStack expected, int observedCount) {
        //#if MC >= 11404 && MC <= 260401
        Inventory inv = PlayerShulkerRestockCompat.inventory(player);
        if (targetSlot < 0 || targetSlot >= inv.getContainerSize() || !player.isAlive()
                || player.connection == null || player.containerMenu == null
                || !targetMatches(inv, targetSlot, expected, observedCount)) return false;
        int room = expected.getMaxStackSize() - observedCount;
        if (room <= 0) return false;
        // Only consumption restock may consolidate loose stacks. SMS must increase usable stock.
        // 仅普通补货可合并背包散装物品，投影取材必须增加可用库存。
        if (fromLoose(player, inv, inv, 36, targetSlot, expected, observedCount, room) > 0) return true;
        if (fromPersonal(player, inv, targetSlot, expected, observedCount, room) > 0) return true;
        // Never change the existing personal-source order or the vanilla consumption trigger.
        // 仅作为最后候补来源，未配置活跃仓库或协议不支持时保持原有补货行为。
        return MaterialSupplyRemoteRestock.restock(player, targetSlot, expected, observedCount);
        //#else
        //$$ return false;
        //#endif
    }

    //#if MC >= 11404 && MC <= 260401
    private static int fromPersonal(ServerPlayer player, Inventory inv, int targetSlot,
                                    ItemStack expected, int observedCount, int room) {
        int capacity = QuickContainerAccessLease.shulkerCapacity();
        int moved = fromBundles(player, inv, inv, 36, targetSlot, expected, observedCount, room);
        if (moved > 0) return moved;
        moved = fromShulkers(player, inv, inv, 36, targetSlot, expected, observedCount, room, capacity);
        if (moved > 0) return moved;
        moved = fromShulkerBundles(player, inv, inv, 36, targetSlot, expected, observedCount, room, capacity);
        if (moved > 0) return moved;
        Container ender = player.getEnderChestInventory();
        moved = fromLoose(player, inv, ender, ender.getContainerSize(), targetSlot, expected, observedCount, room);
        if (moved > 0) return moved;
        moved = fromBundles(player, inv, ender, ender.getContainerSize(), targetSlot, expected, observedCount, room);
        if (moved > 0) return moved;
        moved = fromShulkers(player, inv, ender, ender.getContainerSize(),
                targetSlot, expected, observedCount, room, capacity);
        if (moved > 0) return moved;
        return fromShulkerBundles(player, inv, ender, ender.getContainerSize(),
                targetSlot, expected, observedCount, room, capacity);
    }
    //#endif

    /**
     * SMS supplies at most one source stack and never invokes the consumption-triggered remote fallback.
     * 投影缺料按请求数量使用个人库存，不触发自动补货的远程候补逻辑。
     */
    public static int withdrawForSms(ServerPlayer player, int targetSlot, ItemStack expected, int requested) {
        //#if MC >= 11404 && MC <= 260401
        if (!MaterialSupplyAvailability.isSupported() || player == null || !player.isAlive()
                || player.connection == null || player.containerMenu == null
                || !PlayerShulkerRestockCompat.isSurvival(player) || expected == null || expected.isEmpty()
                || requested <= 0 || requested > 64) return 0;
        Inventory inv = PlayerShulkerRestockCompat.inventory(player);
        if (targetSlot < 0 || targetSlot >= Math.min(36, inv.getContainerSize())) return 0;
        ItemStack target = inv.getItem(targetSlot);
        int observedCount = target.isEmpty() ? 0 : target.getCount();
        if (!targetMatches(inv, targetSlot, expected, observedCount)) return 0;
        int room = Math.min(requested, expected.getMaxStackSize() - observedCount);
        return room <= 0 ? 0 : fromPersonal(player, inv, targetSlot, expected, observedCount, room);
        //#else
        //$$ return 0;
        //#endif
    }

    //#if MC >= 11404 && MC <= 260401
    private static int fromLoose(ServerPlayer player, Inventory inv, Container storage, int size,
                                     int targetSlot, ItemStack expected, int observedCount, int room) {
        for (int index = 0; index < size; index++) {
            // For the carried inventory, use main storage (9-35) before other hotbar slots (0-8).
            int slot = storage == inv ? (index + 9) % 36 : index;
            if (storage == inv && slot == targetSlot) continue;
            ItemStack source = storage.getItem(slot);
            if (source.isEmpty() || QuickContainerAccessLease.isHeldByAnyone(source)
                    || !QuickContainerAccessItems.sameItemAndData(source, expected)) continue;
            int transferred = AutoRestockTransfer.commitChecked(room, source.getCount(),
                    () -> storage.getItem(slot) == source && !QuickContainerAccessLease.isHeldByAnyone(source)
                            && targetMatches(inv, targetSlot, expected, observedCount),
                    moved -> {
                        ItemStack remainder = copyCount(source, source.getCount() - moved);
                        return finish(player, inv, storage, slot, source,
                                remainder.isEmpty() ? ItemStack.EMPTY : remainder,
                                targetSlot, expected, observedCount, moved);
                    });
            if (transferred > 0) return transferred;
        }
        return 0;
    }

    /** Bundle sources are considered after loose stacks, before unopened shulker boxes. */
    private static int fromBundles(ServerPlayer player, Inventory inv, Container storage, int size,
                                       int targetSlot, ItemStack expected, int observedCount, int room) {
        for (int index = 0; index < size; index++) {
            int slot = storage == inv ? (index + 9) % 36 : index;
            if (storage == inv && slot == targetSlot) continue;
            ItemStack bundle = storage.getItem(slot);
            if (bundle.isEmpty() || QuickContainerAccessLease.isHeldByAnyone(bundle)) continue;
            final int sourceSlot = slot;
            int transferred = PlayerShulkerRestockBundleCompat.withdrawChecked(bundle, expected, room,
                    () -> storage.getItem(sourceSlot) == bundle
                            && !QuickContainerAccessLease.isHeldByAnyone(bundle)
                            && targetMatches(inv, targetSlot, expected, observedCount),
                    (updated, moved) -> finish(player, inv, storage, sourceSlot, bundle, updated,
                            targetSlot, expected, observedCount, moved));
            if (transferred > 0) return transferred;
        }
        return 0;
    }

    /** One-level bundle-in-shulker lookup, with the same AMS overflow/lease guards. */
    private static int fromShulkerBundles(ServerPlayer player, Inventory inv, Container storage, int size,
                                              int targetSlot, ItemStack expected, int observedCount,
                                              int room, int capacity) {
    //#if MC >= 12005
    //$$ if (capacity != 27 && capacity != 54) return 0;
    //$$ for (int boxSlot = 0; boxSlot < size; boxSlot++) {
    //$$     if (storage == inv && boxSlot == targetSlot) continue;
    //$$     ItemStack box = storage.getItem(boxSlot);
    //$$     if (box.isEmpty() || box.getCount() != 1 || !QuickContainerAccessItems.isShulker(box)
    //$$             || QuickContainerAccessLease.isHeldByAnyone(box)) continue;
    //$$     NonNullList<ItemStack> contents = NonNullList.withSize(54, ItemStack.EMPTY);
    //$$     box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(contents);
    //$$     if (capacity < 54 && overflow(contents, capacity)) continue;
    //$$     for (int sourceSlot = 0; sourceSlot < capacity; sourceSlot++) {
    //$$         ItemStack bundle = contents.get(sourceSlot);
    //$$         if (bundle.isEmpty() || QuickContainerAccessLease.isHeldByAnyone(bundle)) continue;
    //$$         final int containerSlot = boxSlot, itemSlot = sourceSlot;
    //$$         int transferred = PlayerShulkerRestockBundleCompat.withdrawChecked(bundle, expected, room,
    //$$                 () -> storage.getItem(containerSlot) == box
    //$$                         && contents.get(itemSlot) == bundle
    //$$                         && !QuickContainerAccessLease.isHeldByAnyone(box)
    //$$                         && !QuickContainerAccessLease.isHeldByAnyone(bundle)
    //$$                         && targetMatches(inv, targetSlot, expected, observedCount),
    //$$                 (updated, moved) -> {
    //$$                     contents.set(itemSlot, updated);
    //$$                     ItemStack replacement = box.copy();
    //$$                     replacement.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
    //$$                     boolean committed = finish(player, inv, storage, containerSlot, box, replacement,
    //$$                             targetSlot, expected, observedCount, moved);
    //$$                     if (!committed) contents.set(itemSlot, bundle);
    //$$                     return committed;
    //$$                 });
    //$$         if (transferred > 0) return transferred;
    //$$     }
    //$$ }
    //#endif
        return 0;
    }

    private static int fromShulkers(ServerPlayer player, Inventory inv, Container storage, int size,
                                         int targetSlot, ItemStack expected, int observedCount,
                                         int room, int capacity) {
        // QCA's AMS detector returns 0 when an installed AMS capacity is unknown.
        if (capacity != 27 && capacity != 54) return 0;
        for (int boxSlot = 0; boxSlot < size; boxSlot++) {
            if (storage == inv && boxSlot == targetSlot) continue;
            ItemStack box = storage.getItem(boxSlot);
            if (box.isEmpty() || box.getCount() != 1 || !QuickContainerAccessItems.isShulker(box)
                    || QuickContainerAccessLease.isHeldByAnyone(box)) continue;
            NonNullList<ItemStack> contents = NonNullList.withSize(54, ItemStack.EMPTY);
    //#if MC >= 12005
    //$$             box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(contents);
        //#else
                CompoundTag blockEntityTag = box.getTagElement("BlockEntityTag");
                if (blockEntityTag != null) ContainerHelper.loadAllItems(blockEntityTag, contents);
        //#endif
            if (capacity < 54 && overflow(contents, capacity)) continue;
            for (int sourceSlot = 0; sourceSlot < capacity; sourceSlot++) {
                ItemStack source = contents.get(sourceSlot);
                if (source.isEmpty() || !QuickContainerAccessItems.sameItemAndData(source, expected)) continue;
                final int containerSlot = boxSlot;
                final int itemSlot = sourceSlot;
                int transferred = AutoRestockTransfer.commitChecked(room, source.getCount(),
                        () -> storage.getItem(containerSlot) == box && !QuickContainerAccessLease.isHeldByAnyone(box)
                                && targetMatches(inv, targetSlot, expected, observedCount),
                        moved -> {
                            ItemStack remainder = copyCount(source, source.getCount() - moved);
                            contents.set(itemSlot, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
                            ItemStack replacement = box.copy();
    //#if MC >= 12005
    //$$                     replacement.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
                        //#else
                            CompoundTag updatedTag = replacement.getOrCreateTagElement("BlockEntityTag");
                            updatedTag.remove("Items");
                            ContainerHelper.saveAllItems(updatedTag, contents);
                        //#endif
                            boolean committed = finish(player, inv, storage, containerSlot, box, replacement,
                                    targetSlot, expected, observedCount, moved);
                            if (!committed) contents.set(itemSlot, source);
                            return committed;
                        });
                if (transferred > 0) return transferred;
            }
        }
        return 0;
    }

    private static boolean finish(ServerPlayer player, Inventory inv, Container source,
                                  int sourceSlot, ItemStack sourceBefore, ItemStack replacement,
                                  int targetSlot, ItemStack expected, int observedCount, int moved) {
        if (!MaterialSupplyInventoryTransfer.commitPersonal(player, inv, targetSlot, source, sourceSlot,
                sourceBefore, replacement, expected, observedCount, moved)) return false;
        LOGGER.debug("[CDA/AutoRestock] source={} targetSlot={} before={} moved={} after={}",
                source==inv?"player_inventory":"ender_chest",
                targetSlot,observedCount,moved,observedCount+moved);
        return true;
    }

    private static boolean targetMatches(Inventory inv, int slot, ItemStack expected, int observedCount) {
        ItemStack target = inv.getItem(slot);
        return target.isEmpty() ? observedCount == 0
                : target.getCount() == observedCount && QuickContainerAccessItems.sameItemAndData(target, expected);
    }

    private static boolean overflow(NonNullList<ItemStack> contents, int capacity) {
        for (int i = capacity; i < contents.size(); i++) if (!contents.get(i).isEmpty()) return true;
        return false;
    }

    private static ItemStack copyCount(ItemStack source, int count) {
    //#if MC >= 11903
    //$$     return source.copyWithCount(count);
    //#else
        ItemStack copy = source.copy();
        copy.setCount(count);
        return copy;
    //#endif
    }
    //#endif
}
