package carpetddsaddition.feature.inventoryquery;

import java.util.List;
import java.util.Map;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
//#if MC >= 260102
//$$ import net.minecraft.world.item.ItemStackTemplate;
//#endif
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessLease;
import carpetddsaddition.feature.inventoryquery.compat.InventoryQueryMaterialCounts;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class InventoryQueryMaterialCountsTest {
    @Test void componentsDoNotSplitNativeMaterialIdentity() {
        ItemStack plain = new ItemStack(Items.STONE, 2);
        ItemStack named = new ItemStack(Items.STONE, 3);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("named stone"));

        long[] counts = new long[1];
        assertTrue(InventoryQueryMaterialCounts.count(List.of(plain, named), Map.of(Items.STONE, 0), counts));
        assertEquals(5L, counts[0]);
    }

    @Test void bundleCountsItsOwnItemAndNestedContents() {
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        bundle.set(DataComponents.BUNDLE_CONTENTS, bundleContents(List.of(new ItemStack(Items.DIAMOND, 3))));

        long[] counts = new long[2];
        assertTrue(InventoryQueryMaterialCounts.count(List.of(bundle),
                Map.of(Items.BUNDLE, 0, Items.DIAMOND, 1), counts));
        assertArrayEquals(new long[]{1L, 3L}, counts);
    }

    @Test void shulkerUsesTheActiveQcaAmsCapacityAndRejectsOverflow() {
        int capacity = QuickContainerAccessLease.shulkerCapacity();
        NonNullList<ItemStack> acceptedSlots = NonNullList.withSize(256, ItemStack.EMPTY);
        ItemStack acceptedBox = new ItemStack(Items.SHULKER_BOX);
        if (capacity == 27 || capacity == 54) {
            acceptedSlots.set(capacity - 1, new ItemStack(Items.DIAMOND, 2));
            acceptedBox.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(acceptedSlots));
            long[] acceptedCounts = new long[2];
            assertTrue(InventoryQueryMaterialCounts.count(List.of(acceptedBox),
                    Map.of(Items.SHULKER_BOX, 0, Items.DIAMOND, 1), acceptedCounts));
            assertArrayEquals(new long[]{1L, 2L}, acceptedCounts);

            NonNullList<ItemStack> overflowSlots = NonNullList.withSize(256, ItemStack.EMPTY);
            overflowSlots.set(capacity, new ItemStack(Items.DIAMOND));
            ItemStack overflowBox = new ItemStack(Items.SHULKER_BOX);
            overflowBox.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(overflowSlots));
            assertFalse(InventoryQueryMaterialCounts.count(List.of(overflowBox),
                    Map.of(Items.SHULKER_BOX, 0, Items.DIAMOND, 1), new long[2]));
        } else {
            acceptedSlots.set(0, new ItemStack(Items.DIAMOND));
            acceptedBox.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(acceptedSlots));
            assertFalse(InventoryQueryMaterialCounts.count(List.of(acceptedBox),
                    Map.of(Items.SHULKER_BOX, 0, Items.DIAMOND, 1), new long[2]));
        }
    }

    @Test void countsStackedEmptyShulkersWithAndWithoutContainerComponent() {
        ItemStack empty = new ItemStack(Items.SHULKER_BOX, 16);
        empty.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(ItemStack.EMPTY)));
        ItemStack colored = new ItemStack(Items.WHITE_SHULKER_BOX, 8);
        ItemStack stone = new ItemStack(Items.STONE, 64);
        long[] counts = new long[3];
        Map<Item, Long> allItems = new java.util.HashMap<>();

        assertTrue(InventoryQueryMaterialCounts.count(List.of(empty, colored, stone),
                Map.of(Items.SHULKER_BOX, 0, Items.WHITE_SHULKER_BOX, 1, Items.STONE, 2), counts, allItems));
        assertArrayEquals(new long[]{16L, 8L, 64L}, counts);
        assertEquals(Map.of(Items.SHULKER_BOX, 16L, Items.WHITE_SHULKER_BOX, 8L, Items.STONE, 64L), allItems);
    }

    @Test void nestedAndAbnormallyStackedContainersAreRejected() {
        NonNullList<ItemStack> nestedSlots = NonNullList.withSize(256, ItemStack.EMPTY);
        nestedSlots.set(0, new ItemStack(Items.SHULKER_BOX));
        ItemStack nestedBox = new ItemStack(Items.SHULKER_BOX);
        nestedBox.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(nestedSlots));
        assertFalse(InventoryQueryMaterialCounts.count(List.of(nestedBox),
                Map.of(Items.SHULKER_BOX, 0), new long[1]));

        NonNullList<ItemStack> filledSlots = NonNullList.withSize(256, ItemStack.EMPTY);
        filledSlots.set(0, new ItemStack(Items.DIAMOND));
        ItemStack stackedBox = new ItemStack(Items.SHULKER_BOX, 2);
        stackedBox.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(filledSlots));
        assertFalse(InventoryQueryMaterialCounts.count(List.of(stackedBox),
                Map.of(Items.SHULKER_BOX, 0, Items.DIAMOND, 1), new long[2]));

        ItemStack stackedBundle = new ItemStack(Items.BUNDLE, 2);
        stackedBundle.set(DataComponents.BUNDLE_CONTENTS, bundleContents(List.of(new ItemStack(Items.DIAMOND))));
        assertFalse(InventoryQueryMaterialCounts.count(List.of(stackedBundle),
                Map.of(Items.BUNDLE, 0, Items.DIAMOND, 1), new long[2]));
    }

    private static BundleContents bundleContents(List<ItemStack> stacks) {
        //#if MC >= 260102
        //$$ return new BundleContents(stacks.stream().map(ItemStackTemplate::fromNonEmptyStack).toList());
        //#else
        return new BundleContents(stacks);
        //#endif
    }
}
