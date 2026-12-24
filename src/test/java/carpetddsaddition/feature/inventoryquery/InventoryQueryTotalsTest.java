package carpetddsaddition.feature.inventoryquery;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class InventoryQueryTotalsTest {
    @Test void sourceLocationsKeepOnlyPositiveMatches() {
        InventoryQueryTotals totals = new InventoryQueryTotals(3, true);
        totals.add("minecraft:overworld", 1, 2, 3, new long[]{4, 0, 7});
        totals.add("minecraft:overworld", 2, 2, 3, new long[]{0, 0, 0});
        totals.add("minecraft:the_nether", 4, 5, 6, new long[]{0, 8, 0});
        assertEquals("4,8,7", totals.counts());
        assertEquals("minecraft:overworld,1,2,3,0:4,2:7;minecraft:the_nether,4,5,6,1:8", totals.locations());
        assertFalse(totals.locationsTruncated());
    }

    @Test void locationLimitDoesNotChangeAggregate() {
        InventoryQueryTotals totals = new InventoryQueryTotals(1, true);
        for (int i = 0; i <= InventoryQueryTotals.MAX_LOCATIONS; i++)
            totals.add("minecraft:overworld", i, 0, 0, new long[]{1});
        assertEquals("257", totals.counts());
        assertEquals(256, totals.locations().split(";").length);
        assertTrue(totals.locationsTruncated());
    }

    @Test void statisticsOnlyDoesNotGenerateLocationData() {
        InventoryQueryTotals totals = new InventoryQueryTotals(1, false);
        totals.add("minecraft:overworld", 0, 0, 0, new long[]{3_000_000_000L});
        assertEquals("3000000000", totals.counts());
        assertEquals("", totals.locations());
        assertFalse(totals.locationsTruncated());
    }
}
