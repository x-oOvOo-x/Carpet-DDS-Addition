package carpetddsaddition.feature.materialsupply.compat;

import carpetddsaddition.feature.playershulkerrestock.AutoRestockTransfer;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class MaterialSupplyInventorySlotPolicyTest {
    @Test
    void printerReserveRequiresNetNewLooseStock() {
        int[] inventory = new int[36];
        inventory[9] = 4;
        int[] stored = { 10 };
        // SMART asks for 8, then 16. Only two remain on the second pass.
        // 智能模式依次请求 8、16 件，第二次仅余 2 件，耗尽后不能搬运保留物品。
        for (int requested : new int[]{8, 16, 32}) {
            int before = Arrays.stream(inventory).sum();
            int available = stored[0];
            int target = MaterialSupplyInventorySlotPolicy.findStableBatchSlot(36, 0,
                    slot -> inventory[slot] == 0, slot -> inventory[slot] > 0 && inventory[slot] < 64);
            int moved = AutoRestockTransfer.commitChecked(
                    Math.min(requested, 64 - inventory[target]), available, () -> true, amount -> {
                        stored[0] -= amount;
                        inventory[target] += amount;
                        return true;
                    });
            int after = Arrays.stream(inventory).sum();
            assertEquals(Math.min(requested, available), moved);
            assertEquals(moved, after - before);
            assertEquals(4, inventory[9]);
            assertEquals(14, after + stored[0]);
        }
        assertEquals(0, stored[0]);
    }

    @Test
    void prefersEmptyMainInventoryOverTheSelectedHotbarStack() {
        boolean[] empty = new boolean[36];
        boolean[] compatible = new boolean[36];
        compatible[0] = true;
        empty[12] = true;

        assertEquals(12, MaterialSupplyInventorySlotPolicy.findStableBatchSlot(
                36, 0, slot -> empty[slot], slot -> compatible[slot]));
    }

    @Test
    void prefersCompatibleMainInventoryBeforeHotbarFallback() {
        boolean[] empty = new boolean[36];
        boolean[] compatible = new boolean[36];
        empty[2] = true;
        compatible[10] = true;

        assertEquals(10, MaterialSupplyInventorySlotPolicy.findStableBatchSlot(
                36, 2, slot -> empty[slot], slot -> compatible[slot]));
    }

    @Test
    void avoidsSelectedHotbarWhenOnlyHotbarDestinationsRemain() {
        boolean[] empty = new boolean[36];
        boolean[] compatible = new boolean[36];
        empty[4] = true;

        assertEquals(4, MaterialSupplyInventorySlotPolicy.findStableBatchSlot(
                9, 2, slot -> empty[slot], slot -> compatible[slot]));
    }

    @Test
    void fallsBackToSelectedStackOnlyWhenNoSaferSlotExists() {
        boolean[] empty = new boolean[36];
        boolean[] compatible = new boolean[36];
        compatible[2] = true;

        assertEquals(2, MaterialSupplyInventorySlotPolicy.findStableBatchSlot(
                9, 2, slot -> empty[slot], slot -> compatible[slot]));
    }

    @Test
    void returnsNoSlotWhenInventoryHasNoCapacity() {
        boolean[] empty = new boolean[36];
        boolean[] compatible = new boolean[36];

        assertEquals(-1, MaterialSupplyInventorySlotPolicy.findStableBatchSlot(
                36, 4, slot -> empty[slot], slot -> compatible[slot]));
    }
}
