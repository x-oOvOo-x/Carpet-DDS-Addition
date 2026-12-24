package carpetddsaddition.feature.inventoryquery;

import carpetddsaddition.feature.materialsupply.MaterialSupplyRegion;
import carpetddsaddition.feature.materialsupply.MaterialSupplySelection;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class InventoryQueryScopeTest {
    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";

    private final MaterialSupplyRegion a = region(OVERWORLD);
    private final MaterialSupplyRegion b = region(NETHER);
    private final MaterialSupplyRegion inactive = region(OVERWORLD);

    private MaterialSupplySelection accepted() {
        String group = UUID.randomUUID().toString();
        return new MaterialSupplySelection(Arrays.asList(a, b, inactive),
                Collections.singletonList(new MaterialSupplySelection.Group(group, Arrays.asList(a.id, b.id))), group);
    }

    @Test void subsetPreservesServerGeometryAndDimension() {
        MaterialSupplySelection result = InventoryQueryScope.restrict(accepted(), Collections.singletonList(b.id));
        assertEquals(Collections.singletonList(NETHER), result.activeDimensions());
        assertSame(b, result.activeRegions(NETHER).get(0));
        assertTrue(result.activeRegions(OVERWORLD).isEmpty());
    }

    @Test void rejectsUnknownInactiveDuplicateAndEmptyScopes() {
        MaterialSupplySelection accepted = accepted();
        for (List<String> ids : Arrays.asList(Collections.singletonList(inactive.id),
                Collections.singletonList(UUID.randomUUID().toString()), Arrays.asList(a.id, a.id),
                Collections.<String>emptyList(), Collections.<String>singletonList(null))) {
            assertThrows(IllegalArgumentException.class, () -> InventoryQueryScope.restrict(accepted, ids));
        }
        assertThrows(IllegalArgumentException.class, () -> InventoryQueryScope.restrict(null, Collections.singletonList(a.id)));
    }

    private static MaterialSupplyRegion region(String dimension) {
        return new MaterialSupplyRegion(UUID.randomUUID().toString(), dimension, 0, 0, 0, 1, 1, 1);
    }
}
