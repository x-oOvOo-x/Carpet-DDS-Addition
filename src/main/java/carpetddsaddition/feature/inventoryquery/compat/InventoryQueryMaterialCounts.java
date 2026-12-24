/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery.compat;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//#if MC>=12111
//$$ import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessItems;
//$$ import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessLease;
//$$ import net.minecraft.core.NonNullList;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.item.BundleItem;
//$$ import net.minecraft.world.item.component.BundleContents;
//$$ import net.minecraft.world.item.component.ItemContainerContents;
//#if MC>=260102
//$$ import net.minecraft.world.item.ItemStackTemplate;
//#endif
//#endif
import java.util.List;
import java.util.Map;

/**
 * Counts the same registry item identity as the native material list. No mutation.
 * 按投影原生材料表的物品 ID 匹配，只读展开潜影盒和收纳袋。
 */
public final class InventoryQueryMaterialCounts {
    private InventoryQueryMaterialCounts() {}

    public static boolean count(List<ItemStack> stacks, Map<Item, Integer> indices, long[] counts) {
        return count(stacks, indices, counts, null);
    }

    public static boolean count(List<ItemStack> stacks, Map<Item, Integer> indices, long[] counts,
                                Map<Item, Long> allItems) {
        //#if MC>=12111
        //$$ try {
        //$$     Counter counter = new Counter(indices, counts, allItems);
        //$$     for (ItemStack stack : stacks) if (!counter.visit(stack, 1L, 0, true)) return false;
        //$$     return true;
        //$$ } catch (ArithmeticException error) {
        //$$     // A malformed stack invalidates this physical container, not the whole query.
        //$$     // 异常叠堆只使当前物理容器不可计数，不应终止整次查询。
        //$$     return false;
        //$$ }
        //#else
        return false;
        //#endif
    }

    //#if MC>=12111
    //$$ private static boolean hasUnresolvedLoot(ItemStack stack) {
    //$$     return stack.get(DataComponents.CONTAINER_LOOT) != null;
    //$$ }
    //$$
    //$$ private static final int MAX_DEPTH = 16, MAX_ENTRIES = 4096;
    //$$
    //$$ private static final class Counter {
    //$$     private final Map<Item, Integer> indices;
    //$$     private final long[] counts;
    //$$     private final Map<Item, Long> allItems;
    //$$     private int remaining = MAX_ENTRIES;
    //$$
    //$$     Counter(Map<Item, Integer> indices, long[] counts, Map<Item, Long> allItems) {
    //$$         this.indices = indices;
    //$$         this.counts = counts;
    //$$         this.allItems = allItems;
    //$$     }
    //$$
    //$$     private boolean visit(ItemStack stack, long multiplier, int depth, boolean outer) {
    //$$         if (stack.isEmpty()) return true;
    //$$         if (--remaining < 0 || depth > MAX_DEPTH
    //$$                 || QuickContainerAccessLease.isHeldByAnyone(stack)
    //$$                 || hasUnresolvedLoot(stack)) return false;
    //$$
    //$$         long amount = Math.multiplyExact(multiplier, stack.getCount());
    //$$         Integer index = indices.get(stack.getItem());
    //$$         if (index != null) counts[index] = Math.addExact(counts[index], amount);
    //$$         if (allItems != null) allItems.merge(stack.getItem(), amount, Math::addExact);
    //$$
    //$$         if (QuickContainerAccessItems.isShulker(stack)) {
    //$$             // Empty top-level shulkers may stack; only filled shulkers require a single item.
    //$$             // 顶层空潜影盒允许堆叠；有内容的潜影盒仍必须是单件。
    //$$             if (!outer) return false;
    //$$             ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
    //$$             if (contents != null) {
    //$$                 NonNullList<ItemStack> slots = NonNullList.withSize(256, ItemStack.EMPTY);
    //$$                 contents.copyInto(slots);
    //$$                 int capacity = QuickContainerAccessLease.shulkerCapacity();
    //$$                 for (int i = 0; i < slots.size(); i++) {
    //$$                     ItemStack child = slots.get(i);
    //$$                     if (child.isEmpty()) continue;
    //$$                     if (stack.getCount() != 1 || (capacity != 27 && capacity != 54)
    //$$                             || i >= capacity || !visit(child, amount, depth + 1, false)) return false;
    //$$                 }
    //$$             }
    //$$             return true;
    //$$         }
    //$$
    //$$         if (stack.getItem() instanceof BundleItem) {
    //$$             // Bundles are also single-item containers, including empty bundles.
    //$$             // 收纳袋同样只能单个堆叠，包括空收纳袋。
    //$$             if (stack.getCount() != 1) return false;
    //$$             BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
    //$$             if (contents != null && !contents.isEmpty()) {
    //#if MC>=260102
    //$$                 for (ItemStackTemplate template : contents.items()) {
    //$$                     if (!visit(template.create(), amount, depth + 1, false)) return false;
    //$$                 }
    //#else
    //$$                 for (ItemStack child : contents.items()) {
    //$$                     if (!visit(child, amount, depth + 1, false)) return false;
    //$$                 }
    //#endif
    //$$             }
    //$$         }
    //$$         return true;
    //$$     }
    //$$ }
    //#endif
}
