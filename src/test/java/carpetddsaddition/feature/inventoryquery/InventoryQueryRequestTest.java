package carpetddsaddition.feature.inventoryquery;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class InventoryQueryRequestTest {
    private final String a = UUID.randomUUID().toString();
    private final String b = UUID.randomUUID().toString();
    private final String geometry = a + ",minecraft:overworld,0,0,0,1,1,1;"
            + b + ",minecraft:the_nether,0,0,0,1,1,1";

    @Test void queryUsesOnlySelectedIdsAndKeepsTargetOrder() {
        InventoryQueryRequest query = InventoryQueryRequest.decode(geometry, b, "minecraft:stone,minecraft:iron_ingot");
        assertEquals(Collections.singletonList("minecraft:the_nether"), query.selection.activeDimensions());
        assertEquals(Arrays.asList("minecraft:stone", "minecraft:iron_ingot"), query.items);
    }

    @Test void emptyGeometrySelectsOnlyServerDerivedNearbyLocationMode() {
        InventoryQueryRequest nearby = InventoryQueryRequest.decode("", "", "minecraft:stone,minecraft:iron_ingot");
        assertTrue(nearby.nearby);
        assertNull(nearby.selection);
        assertEquals(Arrays.asList("minecraft:stone", "minecraft:iron_ingot"), nearby.items);
        assertThrows(IllegalArgumentException.class,
                () -> InventoryQueryRequest.decode("", a, "minecraft:stone"));
        assertThrows(IllegalArgumentException.class,
                () -> InventoryQueryRequest.decode(geometry, "", "minecraft:stone"));
    }

    @Test void rejectsUnknownScopesInvalidItemsAndUnsafeCoordinates() {
        assertThrows(IllegalArgumentException.class, () -> InventoryQueryRequest.decode(geometry, UUID.randomUUID().toString(), "minecraft:stone"));
        assertThrows(IllegalArgumentException.class, () -> InventoryQueryRequest.decode(geometry, a, "minecraft:stone,minecraft:stone"));
        assertThrows(IllegalArgumentException.class, () -> InventoryQueryRequest.decode(geometry, a, "STONE"));
        assertThrows(IllegalArgumentException.class, () -> InventoryQueryRequest.decode(a + ",minecraft:overworld,2147483647,0,0,2147483647,0,0", a, "minecraft:stone"));
        assertThrows(IllegalArgumentException.class, () -> InventoryQueryRequest.decode(geometry, a, ""));
    }
}
