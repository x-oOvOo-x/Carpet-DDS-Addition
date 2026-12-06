/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.hat.compat;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
//#if MC >= 260300
//$$ import net.minecraft.util.Prediction;
//#endif
//#if MC >= 12100
//$$ import net.minecraft.core.Holder;
//$$ import net.minecraft.world.item.enchantment.Enchantment;
//#else
import net.minecraft.world.item.enchantment.EnchantmentHelper;
//#endif
//#if MC >= 12005
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.item.component.ItemContainerContents;
//#else
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
//#endif

/**
 * Isolates Minecraft API differences in equipment, inventory and stored shulker data.
 * 隔离不同游戏版本的装备、背包及潜影盒数据接口。
 */
public final class HatItemCompat {
    private HatItemCompat() {}

    public static boolean hasBindingCurse(ItemStack stack) {
        if (stack.isEmpty()) return false;
        //#if MC >= 12100
        //$$ for (Holder<Enchantment> enchantment : stack.getEnchantments().keySet()) {
        //$$     if (enchantment.is(Enchantments.BINDING_CURSE)) return true;
        //$$ }
        //$$ return false;
        //#else
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BINDING_CURSE, stack) > 0;
        //#endif
    }

    public static boolean isNonEmptyShulker(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)
                || !(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock)) return false;
        NonNullList<ItemStack> contents = NonNullList.withSize(54, ItemStack.EMPTY);
        //#if MC >= 12005
        //$$ stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(contents);
        //#else
        CompoundTag tag = stack.getTagElement("BlockEntityTag");
        if (tag != null) ContainerHelper.loadAllItems(tag, contents);
        //#endif
        for (ItemStack item : contents) if (!item.isEmpty()) return true;
        return false;
    }

    public static ItemStack takeOne(ItemStack hand, boolean creative) {
        if (!creative) return hand.split(1);
        //#if MC >= 11903
        //$$ return hand.copyWithCount(1);
        //#else
        ItemStack copy = hand.copy();
        copy.setCount(1);
        return copy;
        //#endif
    }

    public static void returnOrDrop(ServerPlayer player, ItemStack previous) {
        if (previous.isEmpty()) return;
        // Inventory.add mutates the remaining stack; only the remainder may be dropped.
        // 背包添加过程会缩减剩余物品堆；仅掉落未成功插入的部分。
        //#if MC >= 11700
        //$$ player.getInventory().add(previous);
        //#else
        player.inventory.add(previous);
        //#endif
        if (previous.isEmpty()) return;
        //#if MC >= 260300
        //$$ player.drop(previous, false, Prediction.SERVER_ONLY);
        //#else
        player.drop(previous, false, true);
        //#endif
    }

    public static void sync(ServerPlayer player) {
        //#if MC >= 11700
        //$$ player.getInventory().setChanged();
        //#else
        player.inventory.setChanged();
        //#endif
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != player.inventoryMenu) player.containerMenu.broadcastChanges();
    }
}

