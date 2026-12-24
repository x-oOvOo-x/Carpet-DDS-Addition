/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery;

import carpetddsaddition.feature.materialsupply.MaterialSupplyProfileWire;
import carpetddsaddition.feature.materialsupply.MaterialSupplyRegion;
import carpetddsaddition.feature.materialsupply.MaterialSupplySelection;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * Bounded independent query geometry and ordered material identifiers.
 * 独立校验查询区域和材料标识；附近定位由服务端以请求玩家的位置确定范围。
 */
public final class InventoryQueryRequest {
    public static final int SCHEMA = 2, MAX_ITEMS = 128, MAX_ITEM_TEXT = 8192;
    private static final String GROUP = "00000000-0000-4000-8000-000000000001";
    public final MaterialSupplySelection selection;
    public final List<String> items;
    public final boolean nearby;

    private InventoryQueryRequest(MaterialSupplySelection selection, List<String> items, boolean nearby) {
        this.selection = selection;
        this.items = Collections.unmodifiableList(items);
        this.nearby = nearby;
    }

    public static InventoryQueryRequest decode(String regions, String scope, String items) {
        if (regions == null || scope == null || items == null
                || items.isEmpty() || items.length() > MAX_ITEM_TEXT)
            throw new IllegalArgumentException("Invalid query size");

        boolean nearby = regions.isEmpty() && scope.isEmpty();
        MaterialSupplySelection selection = null;
        if (!nearby) {
            if (regions.isEmpty() || scope.isEmpty() || scope.length() > 32 * 37)
                throw new IllegalArgumentException("Invalid query scope");
            MaterialSupplySelection accepted = MaterialSupplyProfileWire.decode(
                    MaterialSupplyProfileWire.FORMAT, GROUP, regions).selection;
            selection = InventoryQueryScope.restrict(accepted, Arrays.asList(scope.split(",", -1)));
            for (String dimension : selection.activeDimensions()) {
                for (MaterialSupplyRegion region : selection.activeRegions(dimension)) {
                    if (region.minX < -30000000 || region.maxX > 30000000
                            || region.minZ < -30000000 || region.maxZ > 30000000
                            || region.minY < -2048 || region.maxY > 2047)
                        throw new IllegalArgumentException("Region outside encodable world bounds");
                }
            }
        }

        List<String> targets = Arrays.asList(items.split(",", -1));
        if (targets.size() > MAX_ITEMS || new HashSet<>(targets).size() != targets.size())
            throw new IllegalArgumentException("Invalid item count or duplicate");
        for (String id : targets) {
            if (id.length() > 128 || !id.matches("[a-z0-9._-]+:[a-z0-9/._-]+"))
                throw new IllegalArgumentException("Invalid item identifier");
        }
        return new InventoryQueryRequest(selection, targets, nearby);
    }
}
