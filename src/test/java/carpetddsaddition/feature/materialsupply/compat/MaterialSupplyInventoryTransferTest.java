/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyInventoryTransfer.Status;
import static org.junit.jupiter.api.Assertions.*;

final class MaterialSupplyInventoryTransferTest {
    @BeforeAll static void initializeMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static final class HookedSlot extends SimpleContainer {
        private int mutations;

        HookedSlot(int initialCount, int mutations) {
            super(1);
            super.setItem(0, new ItemStack(Items.STONE, initialCount));
            this.mutations = mutations;
        }

        @Override public void setItem(int slot, ItemStack stack) {
            if (mutations > 0) {
                mutations--;
                stack.shrink(1);
            }
            super.setItem(slot, stack);
        }
    }

    private static MaterialSupplyInventoryTransfer.Result transfer(HookedSlot source, HookedSlot target) {
        return MaterialSupplyInventoryTransfer.commitSlots(target, 0, source, 0,
                new ItemStack(Items.STONE, 6), new ItemStack(Items.STONE, 6), 4);
    }

    @Test void successfulTransferConservesItems() {
        HookedSlot source = new HookedSlot(10, 0);
        HookedSlot target = new HookedSlot(2, 0);
        MaterialSupplyInventoryTransfer.Result result = transfer(source, target);
        assertEquals(Status.MOVED, result.status);
        assertEquals(4, result.moved);
        assertEquals(6, source.getItem(0).getCount());
        assertEquals(6, target.getItem(0).getCount());
    }

    @Test void mutationOfEitherWriteRestoresBothSlots() {
        for (int sourceMutations = 0; sourceMutations <= 1; sourceMutations++) {
            HookedSlot source = new HookedSlot(10, sourceMutations);
            HookedSlot target = new HookedSlot(2, 1 - sourceMutations);
            MaterialSupplyInventoryTransfer.Result result = transfer(source, target);
            assertEquals(Status.SOURCE_BLOCKED, result.status);
            assertEquals(0, result.moved);
            assertEquals(10, source.getItem(0).getCount());
            assertEquals(2, target.getItem(0).getCount());
        }
    }

    @Test void mutationDuringRollbackCannotPassVerification() {
        assertThrows(IllegalStateException.class, () -> transfer(new HookedSlot(10, 2), new HookedSlot(2, 0)));
        assertThrows(IllegalStateException.class, () -> transfer(new HookedSlot(10, 0), new HookedSlot(2, 2)));
    }
}
