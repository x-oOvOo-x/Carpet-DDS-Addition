package carpetddsaddition.feature.undoredo.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class UndoBlockEntityDataTest {
    private static CompoundTag hopper(int count, int cooldown) {
        CompoundTag item = new CompoundTag();
        item.putByte("Slot", (byte) 0);
        item.putString("id", "minecraft:target");
        item.putInt("count", count);
        ListTag items = new ListTag();
        items.add(item);
        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);
        tag.putInt("TransferCooldown", cooldown);
        return tag;
    }

    @Test
    void naturalCountdownDoesNotConflictOrMutateTheSavedCheckpoint() {
        CompoundTag expected = hopper(1, 8), actual = hopper(1, 6);
        CompoundTag saved = expected.copy(), live = actual.copy();
        assertTrue(UndoBlockEntityData.matches(true, expected, actual));
        assertEquals(saved, expected);
        assertEquals(live, actual);
        assertTrue(UndoBlockEntityData.matches(true, hopper(1, 0), hopper(1, -10)));
    }

    @Test
    void foreignItemsAndOtherDataStillRefuseTheWholeRecord() {
        assertFalse(UndoBlockEntityData.matches(true, hopper(1, 8), hopper(2, 6)));
        CompoundTag changed = hopper(1, 6);
        changed.putString("CustomName", "external edit");
        assertFalse(UndoBlockEntityData.matches(true, hopper(1, 8), changed));
        assertFalse(UndoBlockEntityData.matches(false, hopper(1, 8), hopper(1, 6)));
        assertFalse(UndoBlockEntityData.matches(true, hopper(1, 8), null));
    }
}
