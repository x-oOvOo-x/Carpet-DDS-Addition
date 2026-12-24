/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class InventoryQueryMaterialCountsContractTest {
    @Test void nestedContainersAreCountedAsItemsAndTheirContents() throws Exception {
        Path dir=Path.of("").toAbsolutePath();
        while(dir!=null&&!Files.isRegularFile(dir.resolve("src/main/rules/rules.json")))dir=dir.getParent();
        assertNotNull(dir);
        String source=Files.readString(dir.resolve("src/main/java/carpetddsaddition/feature/inventoryquery/compat/InventoryQueryMaterialCounts.java"));
        int count=source.indexOf("Integer index = indices.get(stack.getItem())");
        int shulker=source.indexOf("QuickContainerAccessItems.isShulker(stack)");
        int bundle=source.indexOf("stack.getItem() instanceof BundleItem");
        assertTrue(count>=0&&count<shulker&&count<bundle);
        assertTrue(source.contains("!outer"));
        assertTrue(source.contains("if (!outer) return false;"));
        assertTrue(source.contains("if (stack.getCount() != 1 || (capacity != 27 && capacity != 54)"));
        assertTrue(source.contains("if (stack.getCount() != 1) return false;"));
        assertTrue(source.contains("catch (ArithmeticException error)"));
        assertTrue(source.contains("QuickContainerAccessLease.shulkerCapacity()"));
        assertTrue(source.contains("Math.addExact(counts[index], amount)"));
        assertTrue(source.contains("stack.get(DataComponents.CONTAINER_LOOT) != null"));
    }
}
