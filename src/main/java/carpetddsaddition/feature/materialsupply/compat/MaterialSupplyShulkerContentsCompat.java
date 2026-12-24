/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import carpetddsaddition.feature.materialsupply.MaterialSupplyTransfer;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessItems;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessLease;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
//#if MC >= 12005
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.item.component.ItemContainerContents;
//#else
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
//#endif

/**
 * Builds a replacement for a chest-contained shulker WITHOUT mutating the original stack.
 * A caller must commit the replacement to the original physical slot on the server thread.
 * 只读取直接存放的潜影盒，生成独立的新物品堆；此方法不会提前修改真实库存。
 */
public final class MaterialSupplyShulkerContentsCompat {
    public static final int MAX_BOXES_PER_SOURCE=8;
    private MaterialSupplyShulkerContentsCompat(){}

    public static final class Prepared {
        public final ItemStack replacement;
        public final int moved;
        private Prepared(ItemStack replacement,int moved){
            this.replacement=replacement;this.moved=moved;
        }
    }

    /**
     * Reject unsupported AMS capacity, corrupt overflow, leased boxes and nested shulkers.
     * No recursive lookup and no in-place NBT/component updates are allowed.
     */
    public static Prepared prepare(ItemStack box,ItemStack expected,int targetCount,int requested){
        if(box==null||expected==null||box.isEmpty()||expected.isEmpty()
                ||box.getCount()!=1||!QuickContainerAccessItems.isShulker(box)
                ||QuickContainerAccessItems.isShulker(expected)
                ||QuickContainerAccessLease.isHeldByAnyone(box))return null;
        int capacity=QuickContainerAccessLease.shulkerCapacity();
        if(capacity!=27&&capacity!=54)return null;
        NonNullList<ItemStack> contents=NonNullList.withSize(54,ItemStack.EMPTY);
        //#if MC >= 12005
        //$$ box.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(contents);
        //#else
        CompoundTag tag=box.getTagElement("BlockEntityTag");
        if(tag!=null)ContainerHelper.loadAllItems(tag,contents);
        //#endif
        for(int i=capacity;i<contents.size();i++)
            if(!contents.get(i).isEmpty())return null;

        for(int i=0;i<capacity;i++){
            ItemStack candidate=contents.get(i);
            if(candidate.isEmpty()||QuickContainerAccessItems.isShulker(candidate)
                    ||QuickContainerAccessLease.isHeldByAnyone(candidate)
                    ||!QuickContainerAccessItems.sameItemAndData(candidate,expected))continue;
            MaterialSupplyTransfer.Plan plan=MaterialSupplyTransfer.plan(
                    candidate.getCount(),targetCount,expected.getMaxStackSize(),requested);
            if(plan==null)continue;
            ItemStack nextBox=box.copy();
            ItemStack remainder=candidate.copy();
            remainder.setCount(plan.sourceAfter);
            contents.set(i,plan.sourceAfter==0?ItemStack.EMPTY:remainder);
            //#if MC >= 12005
            //$$ nextBox.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(contents));
            //#else
            CompoundTag updated=nextBox.getOrCreateTagElement("BlockEntityTag");
            updated.remove("Items");
            ContainerHelper.saveAllItems(updated,contents);
            //#endif
            return new Prepared(nextBox,plan.moved);
        }
        return null;
    }
}
