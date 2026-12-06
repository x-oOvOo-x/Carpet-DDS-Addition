/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.bettertotemofundying.compat;

import carpetddsaddition.feature.bettertotemofundying.BetterTotemOfUndying;
import carpetddsaddition.feature.playershulkerrestock.compat.PlayerShulkerRestockBundleCompat;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessItems;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessLease;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.function.BooleanSupplier;
//#if MC >= 12005
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.item.component.ItemContainerContents;
//#else
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
//#endif

/** The version-aware, server-authoritative lookup and commit for stored totems. */
public final class BetterTotemCompat {
    private static final int MAIN_INVENTORY_SIZE = 36;
    private BetterTotemCompat() {}

    public static boolean hasHandProtection(ServerPlayer player) {
        return isHandProtection(player.getMainHandItem()) || isHandProtection(player.getOffhandItem());
    }

    public static BetterTotemOfUndying.PendingUse find(ServerPlayer player) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (isTotem(head)) return new Source(head, () -> {
            if (player.getItemBySlot(EquipmentSlot.HEAD) != head || !isTotem(head)) return false;
            player.setItemSlot(EquipmentSlot.HEAD, minusOne(head));
            sync(player);
            return true;
        });

        Container inventory = playerInventory(player);
        int size = Math.min(MAIN_INVENTORY_SIZE, inventory.getContainerSize());
        Source found = findLoose(player, inventory, size);
        if (found != null) return found;
        found = findBundles(player, inventory, size);
        if (found != null) return found;
        found = findBoxes(player, inventory, size, false);
        if (found != null) return found;
        found = findBoxes(player, inventory, size, true);
        if (found != null) return found;

        Container ender = player.getEnderChestInventory();
        size = ender.getContainerSize();
        found = findLoose(player, ender, size);
        if (found != null) return found;
        found = findBundles(player, ender, size);
        if (found != null) return found;
        found = findBoxes(player, ender, size, false);
        return found != null ? found : findBoxes(player, ender, size, true);
    }

    private static Container playerInventory(ServerPlayer player) {
        //#if MC >= 11700
        //$$ return player.getInventory();
        //#else
        return player.inventory;
        //#endif
    }

    private static Source findLoose(ServerPlayer player, Container storage, int size) {
        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = storage.getItem(slot);
            if (!isTotem(stack) || QuickContainerAccessLease.isHeldByAnyone(stack)) continue;
            final int index = slot;
            return new Source(stack, () -> {
                if (storage.getItem(index) != stack || !isTotem(stack)
                        || QuickContainerAccessLease.isHeldByAnyone(stack)) return false;
                storage.setItem(index, minusOne(stack));
                storage.setChanged();
                sync(player);
                return true;
            });
        }
        return null;
    }

    private static Source findBundles(ServerPlayer player, Container storage, int size) {
        for (int slot = 0; slot < size; slot++) {
            ItemStack bundle = storage.getItem(slot);
            if (bundle.isEmpty() || QuickContainerAccessLease.isHeldByAnyone(bundle)) continue;
            ItemStack match = PlayerShulkerRestockBundleCompat.findFirst(bundle, BetterTotemCompat::isTotem);
            if (match.isEmpty()) continue;
            final int index = slot;
            return new Source(match, () -> PlayerShulkerRestockBundleCompat.withdraw(bundle, match, 1,
                    () -> storage.getItem(index) == bundle
                            && !QuickContainerAccessLease.isHeldByAnyone(bundle),
                    (updated, moved) -> {
                        storage.setItem(index, updated);
                        storage.setChanged();
                        sync(player);
                    }));
        }
        return null;
    }

    private static Source findBoxes(ServerPlayer player, Container storage, int size, boolean bundles) {
        int capacity = QuickContainerAccessLease.shulkerCapacity();
        if (capacity != 27 && capacity != 54) return null;
        for (int boxSlot = 0; boxSlot < size; boxSlot++) {
            ItemStack box = storage.getItem(boxSlot);
            if (box.getCount() != 1 || !QuickContainerAccessItems.isShulker(box)) continue;
            Container opened = QuickContainerAccessLease.openedOwnedShulker(player, box);
            if (QuickContainerAccessLease.isHeldByAnyone(box) && opened == null) continue;
            NonNullList<ItemStack> items = opened == null ? readBox(box) : null;
            if (opened == null && overflow(items, capacity)) continue;
            if (opened != null && opened.getContainerSize() < capacity) continue;

            for (int itemSlot = 0; itemSlot < capacity; itemSlot++) {
                ItemStack contained = opened == null ? items.get(itemSlot) : opened.getItem(itemSlot);
                if (contained.isEmpty()) continue;
                ItemStack match = bundles
                        ? PlayerShulkerRestockBundleCompat.findFirst(contained, BetterTotemCompat::isTotem)
                        : isTotem(contained) ? contained : ItemStack.EMPTY;
                if (match.isEmpty()) continue;
                final int outer = boxSlot, inner = itemSlot;
                return bundles
                        ? new Source(match, () -> consumeBundleInBox(player, storage, outer, box, opened, inner, contained, match))
                        : new Source(match, () -> consumeTotemInBox(player, storage, outer, box, opened, inner, contained));
            }
        }
        return null;
    }

    private static boolean boxValid(ServerPlayer player, Container storage, int boxSlot,
                                    ItemStack box, Container opened) {
        if (storage.getItem(boxSlot) != box || box.getCount() != 1
                || !QuickContainerAccessItems.isShulker(box)) return false;
        boolean leased = QuickContainerAccessLease.isHeldByAnyone(box);
        return opened == null ? !leased : leased
                && QuickContainerAccessLease.openedOwnedShulker(player, box) == opened;
    }

    private static boolean consumeTotemInBox(ServerPlayer player, Container storage, int outer,
                                             ItemStack box, Container opened, int inner, ItemStack expected) {
        if (!boxValid(player, storage, outer, box, opened)) return false;
        if (opened != null) {
            ItemStack current = opened.getItem(inner);
            if (current != expected || !isTotem(current)) return false;
            opened.setItem(inner, minusOne(current));
            opened.setChanged(); // QCA writes the actual shulker item on setChanged.
        } else {
            NonNullList<ItemStack> items = readBox(box);
            ItemStack current = items.get(inner);
            if (!isTotem(current) || !QuickContainerAccessItems.sameItemAndData(current, expected)) return false;
            items.set(inner, minusOne(current));
            writeBox(box, items);
        }
        storage.setChanged();
        sync(player);
        return true;
    }

    private static boolean consumeBundleInBox(ServerPlayer player, Container storage, int outer,
                                              ItemStack box, Container opened, int inner,
                                              ItemStack expectedBundle, ItemStack expectedTotem) {
        if (!boxValid(player, storage, outer, box, opened)) return false;
        NonNullList<ItemStack> contents = opened == null ? readBox(box) : null;
        ItemStack current = opened == null ? contents.get(inner) : opened.getItem(inner);
        if (opened != null ? current != expectedBundle
                : !QuickContainerAccessItems.sameItemAndData(current, expectedBundle)) return false;
        return PlayerShulkerRestockBundleCompat.withdraw(current, expectedTotem, 1,
                () -> boxValid(player, storage, outer, box, opened)
                        && (opened == null ? QuickContainerAccessItems.sameItemAndData(
                                readBox(box).get(inner), expectedBundle)
                                : opened.getItem(inner) == expectedBundle),
                (updated, moved) -> {
                    if (opened != null) {
                        opened.setItem(inner, updated);
                        opened.setChanged();
                    } else {
                        contents.set(inner, updated);
                        writeBox(box, contents);
                    }
                    storage.setChanged();
                    sync(player);
                });
    }

    private static boolean isHandProtection(ItemStack stack) {
        //#if MC >= 12103
        //$$ return !stack.isEmpty() && stack.has(DataComponents.DEATH_PROTECTION);
        //#else
        return isTotem(stack);
        //#endif
    }

    private static boolean isTotem(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING;
    }

    private static ItemStack minusOne(ItemStack original) {
        if (original.getCount() <= 1) return ItemStack.EMPTY;
        ItemStack copy = original.copy();
        copy.shrink(1);
        return copy;
    }

    private static boolean overflow(NonNullList<ItemStack> items, int capacity) {
        for (int slot = capacity; slot < items.size(); slot++)
            if (!items.get(slot).isEmpty()) return true;
        return false;
    }

    private static NonNullList<ItemStack> readBox(ItemStack box) {
        NonNullList<ItemStack> items = NonNullList.withSize(54, ItemStack.EMPTY);
        //#if MC >= 12005
        //$$ box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        //#else
        CompoundTag tag = box.getTagElement("BlockEntityTag");
        if (tag != null) ContainerHelper.loadAllItems(tag, items);
        //#endif
        return items;
    }

    private static void writeBox(ItemStack box, NonNullList<ItemStack> items) {
        //#if MC >= 12005
        //$$ box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        //#else
        CompoundTag tag = box.getOrCreateTagElement("BlockEntityTag");
        tag.remove("Items");
        ContainerHelper.saveAllItems(tag, items);
        //#endif
    }

    private static void sync(ServerPlayer player) {
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != player.inventoryMenu) player.containerMenu.broadcastChanges();
    }

    private static final class Source implements BetterTotemOfUndying.PendingUse {
        private final ItemStack preview;
        private final BooleanSupplier commit;

        Source(ItemStack source, BooleanSupplier commit) {
            this.preview = source.copy();
            this.preview.setCount(1);
            this.commit = commit;
        }

        @Override public ItemStack preview() { return preview.copy(); }
        @Override public boolean consume() { return commit.getAsBoolean(); }
    }
}
