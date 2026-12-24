/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery;

import carpetddsaddition.core.lifecycle.DdsLifecycleComponent;
import carpetddsaddition.feature.inventoryquery.network.InventoryQueryNetwork;
import net.minecraft.server.MinecraftServer;

/**
 * Owns query scheduling and clears unfinished work at world boundaries.
 * 管理查询调度，切换世界时清除未完成任务。
 */
public final class InventoryQueryLifecycle implements DdsLifecycleComponent {
    public static final InventoryQueryLifecycle INSTANCE = new InventoryQueryLifecycle();
    private InventoryQueryLifecycle() {}

    @Override public void onServerLoaded(MinecraftServer server) { InventoryQueryNetwork.reset(); }
    @Override public void onServerClosed(MinecraftServer server) { InventoryQueryNetwork.reset(); }
    @Override public void onTick(MinecraftServer server) { InventoryQueryNetwork.tick(server); }
}
