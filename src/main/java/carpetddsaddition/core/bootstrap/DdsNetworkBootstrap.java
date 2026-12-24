/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.core.bootstrap;

import carpetddsaddition.feature.playershulkerrestock.PlayerShulkerRestockNetwork;
import carpetddsaddition.feature.materialsupply.MaterialSupplyProfileNetwork;
import carpetddsaddition.feature.materialsupply.network.MaterialSupplySmsNetwork;
import carpetddsaddition.feature.inventoryquery.network.InventoryQueryNetwork;
import carpetddsaddition.feature.fakeplayerdistance.network.FakePlayerDistanceServerNetwork;
import carpetddsaddition.feature.quickcontaineraccess.network.QuickContainerAccessServerNetwork;
import carpetddsaddition.feature.undoredo.network.UndoRedoServerNetwork;
import carpetddsaddition.integration.gca.fakeplayer.network.DdsFakePlayerServerNetwork;
import carpetddsaddition.integration.playerinventory.DdsPlayerInventoryEnderNetwork;
import carpetddsaddition.network.DdsPacketRegistry;
import carpetddsaddition.network.DdsFakePlayerIdentitySync;
import carpetddsaddition.network.CarpetRuleMetadataSync;
import carpetddsaddition.network.VanillaGameRuleSync;

/**
 * Composition root for feature and integration packet registration.
 * 集中注册功能与集成模块的网络消息处理器。
 */
public final class DdsNetworkBootstrap {
    private static boolean initialized;
    private DdsNetworkBootstrap() {}

    public static synchronized void initialize() {
        if (initialized) return;
        QuickContainerAccessServerNetwork.registerPackets();
        PlayerShulkerRestockNetwork.registerPackets();
        MaterialSupplyProfileNetwork.registerPackets();
        MaterialSupplySmsNetwork.registerPackets();
        UndoRedoServerNetwork.registerPackets();
        DdsFakePlayerServerNetwork.registerPackets();
        DdsPlayerInventoryEnderNetwork.registerPackets();
        DdsFakePlayerIdentitySync.registerPackets();
        CarpetRuleMetadataSync.registerPackets();
        VanillaGameRuleSync.registerPackets();
        FakePlayerDistanceServerNetwork.registerPackets();
        InventoryQueryNetwork.registerPackets();
        DdsPacketRegistry.freeze();
        initialized = true;
    }
}
