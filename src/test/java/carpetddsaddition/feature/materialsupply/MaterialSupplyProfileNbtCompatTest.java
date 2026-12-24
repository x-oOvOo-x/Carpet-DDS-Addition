package carpetddsaddition.feature.materialsupply;

import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyProfileNbtCompat;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class MaterialSupplyProfileNbtCompatTest {
    @Test
    void typedFieldChecksAcceptOnlyTheirExpectedNbtTypes() {
        CompoundTag data = new CompoundTag();
        data.putInt("int", 7);
        data.putLong("long", 42L);
        data.putString("string", "minecraft:stone");
        data.putInt("min_int", Integer.MIN_VALUE);
        data.putLong("min_long", Long.MIN_VALUE);
        data.putString("sentinel", "__dds_invalid_nbt_string_type__");

        assertTrue(MaterialSupplyProfileNbtCompat.hasInt(data, "int"));
        assertTrue(MaterialSupplyProfileNbtCompat.hasLong(data, "long"));
        assertTrue(MaterialSupplyProfileNbtCompat.hasString(data, "string"));
        assertTrue(MaterialSupplyProfileNbtCompat.hasInt(data, "min_int"));
        assertTrue(MaterialSupplyProfileNbtCompat.hasLong(data, "min_long"));
        assertTrue(MaterialSupplyProfileNbtCompat.hasString(data, "sentinel"));

        assertFalse(MaterialSupplyProfileNbtCompat.hasInt(data, "long"));
        assertFalse(MaterialSupplyProfileNbtCompat.hasLong(data, "int"));
        assertFalse(MaterialSupplyProfileNbtCompat.hasString(data, "int"));
        assertFalse(MaterialSupplyProfileNbtCompat.hasInt(data, "missing"));
        assertFalse(MaterialSupplyProfileNbtCompat.hasLong(data, "missing"));
        assertFalse(MaterialSupplyProfileNbtCompat.hasString(data, "missing"));
    }
}
