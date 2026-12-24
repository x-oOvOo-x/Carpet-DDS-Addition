/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery;

import carpetddsaddition.feature.materialsupply.MaterialSupplyRegion;
import carpetddsaddition.feature.materialsupply.MaterialSupplySelection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Restricts a read-only query to a subset of a server-accepted region snapshot.
 * 只读查询仅使用服务端已接受的区域子集，不接受客户端替换坐标。
 */
public final class InventoryQueryScope {
    private static final String GROUP_ID = "00000000-0000-4000-8000-000000000001";

    private InventoryQueryScope() {}

    public static MaterialSupplySelection restrict(MaterialSupplySelection accepted, List<String> ids) {
        if (accepted == null || ids == null || ids.isEmpty()
                || ids.size() > MaterialSupplySelection.MAX_AREAS)
            throw new IllegalArgumentException("Invalid inventory query scope");

        Set<String> remaining = new HashSet<>(ids);
        if (remaining.contains(null) || remaining.size() != ids.size())
            throw new IllegalArgumentException("Invalid region IDs");

        List<MaterialSupplyRegion> regions = new ArrayList<>();
        List<String> members = new ArrayList<>();
        for (String dimension : accepted.activeDimensions()) {
            for (MaterialSupplyRegion region : accepted.activeRegions(dimension)) {
                if (remaining.remove(region.id)) {
                    regions.add(region);
                    members.add(region.id);
                }
            }
        }
        if (!remaining.isEmpty())
            throw new IllegalArgumentException("Region is not in the accepted snapshot");

        return new MaterialSupplySelection(regions,
                Collections.singletonList(new MaterialSupplySelection.Group(GROUP_ID, members)), GROUP_ID);
    }
}
