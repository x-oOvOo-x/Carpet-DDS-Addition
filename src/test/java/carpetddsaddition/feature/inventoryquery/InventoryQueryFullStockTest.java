package carpetddsaddition.feature.inventoryquery;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class InventoryQueryFullStockTest {
    @Test void countsMergeAndEmptyIsDistinctFromOverflow() {
        InventoryQueryFullStock stock = new InventoryQueryFullStock();
        assertEquals("", stock.encode());
        stock.add(Map.of("minecraft:stone", 64L, "minecraft:dirt", 1L));
        stock.add(Map.of("minecraft:stone", 32L));
        assertEquals("minecraft:dirt,1;minecraft:stone,96", stock.encode());
        stock.add(Map.of("minecraft:stone", Long.MAX_VALUE));
        assertNull(stock.encode());
    }

    @Test void oversizedResponseIsNeverTruncated() {
        InventoryQueryFullStock stock = new InventoryQueryFullStock();
        for (int i = 0; i < 300; i++)
            stock.add(Map.of("minecraft:" + "a".repeat(100) + i, 1L));
        assertNull(stock.encode());
    }
}
