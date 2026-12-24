/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.network;

import carpetddsaddition.core.bootstrap.DdsNetworkBootstrap;
import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
import carpetddsaddition.feature.fakeplayerdistance.network.FakePlayerDistanceServerNetwork;
import carpetddsaddition.feature.playershulkerrestock.compat.PlayerShulkerRestockNetworkCompat;
import carpetddsaddition.feature.materialsupply.MaterialSupplyProfileNetwork;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyAvailability;
import carpetddsaddition.feature.inventoryquery.network.InventoryQueryNetwork;
import carpetddsaddition.feature.materialsupply.network.MaterialSupplySmsNetwork;
import carpetddsaddition.network.DdsFakePlayerIdentitySync;
import carpetddsaddition.feature.quickcontaineraccess.network.QuickContainerAccessPackets;
import carpetddsaddition.feature.undoredo.network.UndoRedoPackets;
import carpetddsaddition.integration.gca.fakeplayer.network.DdsFakePlayerPackets;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

final class DdsPacketRegistryContractTest {
    @BeforeAll static void initializeRegistry() { DdsNetworkBootstrap.initialize(); }

    @Test void protocolV1CapabilityOrderIsStable() {
        java.util.List<String> c2s = new java.util.ArrayList<>(Arrays.asList(
                QuickContainerAccessPackets.OPEN_SLOT_C2S,
                QuickContainerAccessPackets.OPEN_INVENTORY_SLOT_C2S,
                QuickContainerAccessPackets.STORAGE_CLICK_C2S,
                QuickContainerAccessPackets.CREATIVE_STORAGE_C2S,
                QuickContainerAccessPackets.NAVIGATE_BACK_C2S,
                QuickContainerAccessPackets.OPEN_OWNER_ENDER_C2S,
                PlayerShulkerRestockNetworkCompat.PREFERENCES_C2S,
                MaterialSupplyProfileNetwork.PROFILE_C2S,
                MaterialSupplySmsNetwork.REQUEST_C2S,
                UndoRedoPackets.UNDO_C2S,
                UndoRedoPackets.REDO_C2S,
                DdsFakePlayerPackets.ACTION_C2S,
                DdsFakePlayerPackets.PROVIDER_ACTION_C2S,
                DdsFakePlayerPackets.CANONICAL_ENDER_C2S,
                DdsFakePlayerPackets.RETURN_PARENT_C2S,
                CarpetRuleMetadataSync.REQUEST_C2S,
                VanillaGameRuleSync.REQUEST_C2S));
        java.util.List<String> s2c = new java.util.ArrayList<>(Arrays.asList(
                QuickContainerAccessPackets.CREATIVE_STORAGE_RESULT_S2C,
                QuickContainerAccessPackets.NAVIGATION_STATE_S2C,
                PlayerShulkerRestockNetworkCompat.STATUS_S2C,
                MaterialSupplyProfileNetwork.STATUS_S2C,
                MaterialSupplySmsNetwork.RESULT_S2C,
                DdsFakePlayerPackets.CONTEXT_S2C,
                DdsFakePlayerPackets.STATE_S2C,
                DdsFakePlayerPackets.SESSION_V3_CAPABILITY_S2C,
                DdsFakePlayerPackets.STRUCTURE_RESULT_S2C,
                DdsFakePlayerIdentitySync.SNAPSHOT_S2C,
                CarpetRuleMetadataSync.PAGE_S2C,
                VanillaGameRuleSync.PAGE_S2C));
        boolean batchC2S=DdsPacketRegistry.localC2SPackets().contains(MaterialSupplySmsNetwork.BATCH_REQUEST_C2S);
        boolean batchS2C=DdsPacketRegistry.localS2CPackets().contains(MaterialSupplySmsNetwork.BATCH_RESULT_S2C);
        assertEquals(batchC2S,batchS2C);
        if(batchC2S){
            c2s.add(c2s.indexOf(MaterialSupplySmsNetwork.REQUEST_C2S)+1,MaterialSupplySmsNetwork.BATCH_REQUEST_C2S);
            s2c.add(s2c.indexOf(MaterialSupplySmsNetwork.RESULT_S2C)+1,MaterialSupplySmsNetwork.BATCH_RESULT_S2C);
        }
        if (FakePlayerDistanceCompat.supportedVersion()) {
            c2s.add(FakePlayerDistanceServerNetwork.REQUEST_C2S);
            s2c.add(FakePlayerDistanceServerNetwork.STATE_S2C);
            c2s.add(FakePlayerDistanceServerNetwork.PREVIEW_C2S);
            s2c.add(FakePlayerDistanceServerNetwork.PREVIEW_S2C);
            s2c.add(FakePlayerDistanceServerNetwork.DIRECTORY_S2C);
        }
        if (MaterialSupplyAvailability.isSupported()) {
            c2s.add(InventoryQueryNetwork.REQUEST_C2S);
            s2c.add(InventoryQueryNetwork.RESULT_S2C);
            s2c.add(InventoryQueryNetwork.FULL_STOCK_S2C);
        }
        assertIterableEquals(c2s, DdsPacketRegistry.localC2SPackets());
        assertIterableEquals(s2c, DdsPacketRegistry.localS2CPackets());
    }

    @Test void inventoryQueryIsIndependentOptionalAndServerOnly() {
        DdsPacketRegistry.C2SPacket request = DdsPacketRegistry.getC2S(InventoryQueryNetwork.REQUEST_C2S);
        assertEquals(MaterialSupplyAvailability.isSupported(), request != null);
        assertEquals(MaterialSupplyAvailability.isSupported(),
                DdsPacketRegistry.localS2CPackets().contains(InventoryQueryNetwork.RESULT_S2C));
        if (request != null) {
            assertTrue(request.requireClientAdvertisement());
            assertFalse(request.allowDisabledGrace());
            assertTrue(request.hasAvailabilityPredicate());
        }
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(InventoryQueryNetwork.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(InventoryQueryNetwork.RESULT_S2C));
        assertEquals(MaterialSupplyAvailability.isSupported(), DdsPacketRegistry.localS2CPackets().contains(InventoryQueryNetwork.FULL_STOCK_S2C));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(InventoryQueryNetwork.FULL_STOCK_S2C));
    }

    @Test void distanceProtocolIsOptionalVersionGatedAndServerAuthoritative() {
        DdsPacketRegistry.C2SPacket request = DdsPacketRegistry.getC2S(FakePlayerDistanceServerNetwork.REQUEST_C2S);
        assertEquals(FakePlayerDistanceCompat.supportedVersion(), request != null);
        assertEquals(FakePlayerDistanceCompat.supportedVersion(),
                DdsPacketRegistry.localS2CPackets().contains(FakePlayerDistanceServerNetwork.STATE_S2C));
        if (request != null) {
            assertTrue(request.requireClientAdvertisement());
            assertFalse(request.allowDisabledGrace());
            assertTrue(request.hasAvailabilityPredicate());
        }
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(FakePlayerDistanceServerNetwork.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(FakePlayerDistanceServerNetwork.STATE_S2C));
    }

    @Test void previewIsIndependentlyNegotiatedAndNotBundled() {
        var request = DdsPacketRegistry.getC2S(FakePlayerDistanceServerNetwork.PREVIEW_C2S);
        assertEquals(FakePlayerDistanceCompat.supportedVersion(), request != null);
        assertEquals(FakePlayerDistanceCompat.supportedVersion(),
                DdsPacketRegistry.localS2CPackets().contains(FakePlayerDistanceServerNetwork.PREVIEW_S2C));
        if (request != null) {
            assertTrue(request.requireClientAdvertisement());
            assertFalse(request.allowDisabledGrace());
            assertTrue(request.hasAvailabilityPredicate());
        }
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(FakePlayerDistanceServerNetwork.PREVIEW_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(FakePlayerDistanceServerNetwork.PREVIEW_S2C));
        assertEquals(FakePlayerDistanceCompat.supportedVersion(), DdsPacketRegistry.localS2CPackets().contains(FakePlayerDistanceServerNetwork.DIRECTORY_S2C));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(FakePlayerDistanceServerNetwork.DIRECTORY_S2C));
    }

    @Test void bundledClientDoesNotAdvertiseTweakOwnedFakePlayerPackets() {
        assertIterableEquals(Arrays.asList(
                QuickContainerAccessPackets.OPEN_SLOT_C2S,
                QuickContainerAccessPackets.OPEN_INVENTORY_SLOT_C2S,
                QuickContainerAccessPackets.STORAGE_CLICK_C2S,
                QuickContainerAccessPackets.CREATIVE_STORAGE_C2S,
                QuickContainerAccessPackets.NAVIGATE_BACK_C2S,
                UndoRedoPackets.UNDO_C2S,
                UndoRedoPackets.REDO_C2S), DdsPacketRegistry.clientC2SPackets());
        assertIterableEquals(Arrays.asList(
                QuickContainerAccessPackets.CREATIVE_STORAGE_RESULT_S2C,
                QuickContainerAccessPackets.NAVIGATION_STATE_S2C), DdsPacketRegistry.clientS2CPackets());
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(PlayerShulkerRestockNetworkCompat.PREFERENCES_C2S));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(MaterialSupplySmsNetwork.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(MaterialSupplySmsNetwork.RESULT_S2C));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(PlayerShulkerRestockNetworkCompat.STATUS_S2C));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(DdsFakePlayerPackets.ACTION_C2S));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(DdsFakePlayerPackets.PROVIDER_ACTION_C2S));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(DdsFakePlayerPackets.CANONICAL_ENDER_C2S));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(DdsFakePlayerPackets.RETURN_PARENT_C2S));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(QuickContainerAccessPackets.OPEN_OWNER_ENDER_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(DdsFakePlayerPackets.CONTEXT_S2C));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(DdsFakePlayerPackets.STATE_S2C));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(DdsFakePlayerPackets.SESSION_V3_CAPABILITY_S2C));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(DdsFakePlayerPackets.STRUCTURE_RESULT_S2C));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(DdsFakePlayerIdentitySync.SNAPSHOT_S2C));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(CarpetRuleMetadataSync.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(CarpetRuleMetadataSync.PAGE_S2C));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(VanillaGameRuleSync.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(VanillaGameRuleSync.PAGE_S2C));
    }

    @Test void qcaLegacyAndNavigationPacketsKeepDisabledGracePolicy() {
        for (String id : Arrays.asList(QuickContainerAccessPackets.OPEN_SLOT_C2S,
                QuickContainerAccessPackets.OPEN_INVENTORY_SLOT_C2S,
                QuickContainerAccessPackets.STORAGE_CLICK_C2S,
                QuickContainerAccessPackets.NAVIGATE_BACK_C2S,
                QuickContainerAccessPackets.OPEN_OWNER_ENDER_C2S)) {
            DdsPacketRegistry.C2SPacket packet = DdsPacketRegistry.getC2S(id);
            assertFalse(packet.requireClientAdvertisement()); assertTrue(packet.allowDisabledGrace());
        }
    }

    @Test void creativeStorageRequiresNegotiationWithoutDisabledGrace() {
        DdsPacketRegistry.C2SPacket packet = DdsPacketRegistry.getC2S(QuickContainerAccessPackets.CREATIVE_STORAGE_C2S);
        assertTrue(packet.requireClientAdvertisement()); assertFalse(packet.allowDisabledGrace());
    }

    @Test void undoRedoRequireNeitherAdvertisementNorDisabledGrace() {
        for (String id : Arrays.asList(UndoRedoPackets.UNDO_C2S, UndoRedoPackets.REDO_C2S)) {
            DdsPacketRegistry.C2SPacket packet = DdsPacketRegistry.getC2S(id);
            assertFalse(packet.requireClientAdvertisement()); assertFalse(packet.allowDisabledGrace());
        }
    }

    @Test void restockPreferencesRequireOptInAndNeverUseDisabledProtocolGrace() {
        DdsPacketRegistry.C2SPacket packet = DdsPacketRegistry.getC2S(
                PlayerShulkerRestockNetworkCompat.PREFERENCES_C2S);
        assertNotNull(packet);
        assertTrue(packet.requireClientAdvertisement());
        assertFalse(packet.allowDisabledGrace());
    }

    @Test void materialProfileSyncUsesNegotiatedServerOnlyCapabilities() {
        DdsPacketRegistry.C2SPacket packet =
                DdsPacketRegistry.getC2S(MaterialSupplyProfileNetwork.PROFILE_C2S);
        assertNotNull(packet);
        assertTrue(packet.requireClientAdvertisement());
        assertFalse(packet.allowDisabledGrace());
        assertTrue(DdsPacketRegistry.localS2CPackets().contains(MaterialSupplyProfileNetwork.STATUS_S2C));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(MaterialSupplyProfileNetwork.PROFILE_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(MaterialSupplyProfileNetwork.STATUS_S2C));
    }

    @Test void smsSingleRequestsRequireExplicitNegotiationAndNoDisabledGrace() {
        DdsPacketRegistry.C2SPacket packet=DdsPacketRegistry.getC2S(MaterialSupplySmsNetwork.REQUEST_C2S);
        assertNotNull(packet);
        assertTrue(packet.requireClientAdvertisement());
        assertFalse(packet.allowDisabledGrace());
        assertFalse(packet.hasAvailabilityPredicate());
        assertTrue(DdsPacketRegistry.localS2CPackets().contains(MaterialSupplySmsNetwork.RESULT_S2C));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(MaterialSupplySmsNetwork.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(MaterialSupplySmsNetwork.RESULT_S2C));
    }

    @Test void fakePlayerActionsRequireExplicitClientAdvertisement() {
        for(String id:Arrays.asList(DdsFakePlayerPackets.ACTION_C2S,DdsFakePlayerPackets.PROVIDER_ACTION_C2S)){
            DdsPacketRegistry.C2SPacket packet = DdsPacketRegistry.getC2S(id);
            assertTrue(packet.requireClientAdvertisement()); assertFalse(packet.allowDisabledGrace());
        }
    }

    @Test void strictStructurePacketsRequireNegotiationAndExtensionAvailability() {
        for(String id:Arrays.asList(DdsFakePlayerPackets.CANONICAL_ENDER_C2S,DdsFakePlayerPackets.RETURN_PARENT_C2S)){
            DdsPacketRegistry.C2SPacket packet=DdsPacketRegistry.getC2S(id);
            assertTrue(packet.requireClientAdvertisement()); assertFalse(packet.allowDisabledGrace());
            assertTrue(packet.hasAvailabilityPredicate());
        }
    }

    @Test void qcaAndUndoPacketsHaveFeatureAvailabilityPredicates() {
        for (String id : Arrays.asList(
                QuickContainerAccessPackets.OPEN_SLOT_C2S,
                QuickContainerAccessPackets.OPEN_INVENTORY_SLOT_C2S,
                QuickContainerAccessPackets.STORAGE_CLICK_C2S,
                QuickContainerAccessPackets.CREATIVE_STORAGE_C2S,
                QuickContainerAccessPackets.NAVIGATE_BACK_C2S,
                QuickContainerAccessPackets.OPEN_OWNER_ENDER_C2S,
                UndoRedoPackets.UNDO_C2S,
                UndoRedoPackets.REDO_C2S))
            assertTrue(DdsPacketRegistry.getC2S(id).hasAvailabilityPredicate(), id);
        assertFalse(DdsPacketRegistry.getC2S(DdsFakePlayerPackets.ACTION_C2S).hasAvailabilityPredicate());
        assertFalse(DdsPacketRegistry.getC2S(DdsFakePlayerPackets.PROVIDER_ACTION_C2S).hasAvailabilityPredicate());
    }

    @Test void metadataReadOnlyCapabilityRequiresNegotiation(){
        DdsPacketRegistry.C2SPacket request=DdsPacketRegistry.getC2S(CarpetRuleMetadataSync.REQUEST_C2S);
        assertNotNull(request);
        assertTrue(request.requireClientAdvertisement());
        assertFalse(request.allowDisabledGrace());
        assertTrue(DdsPacketRegistry.localS2CPackets().contains(CarpetRuleMetadataSync.PAGE_S2C));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(CarpetRuleMetadataSync.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(CarpetRuleMetadataSync.PAGE_S2C));
    }

    @Test void gameruleReadOnlyCapabilityRequiresAdminAndExplicitNegotiation(){
        DdsPacketRegistry.C2SPacket request=
                DdsPacketRegistry.getC2S(VanillaGameRuleSync.REQUEST_C2S);
        assertNotNull(request);
        assertTrue(request.requireClientAdvertisement());
        assertFalse(request.allowDisabledGrace());
        assertTrue(request.hasAvailabilityPredicate(),
                "Gamerule snapshots must not be advertised to unauthorized users");
        assertTrue(DdsPacketRegistry.localS2CPackets().contains(VanillaGameRuleSync.PAGE_S2C));
        assertFalse(DdsPacketRegistry.clientC2SPackets().contains(VanillaGameRuleSync.REQUEST_C2S));
        assertFalse(DdsPacketRegistry.clientS2CPackets().contains(VanillaGameRuleSync.PAGE_S2C));
    }

    @Test void retiredWireIdsAreNotRegisteredOrAcceptedDuringHello() {
        String oldAction = "qca_owner_ender_action_c2s";
        String oldMenu = "fake_player_open_menu_s2c";
        assertNull(DdsPacketRegistry.getC2S(oldAction));
        assertFalse(DdsPacketRegistry.localC2SPackets().contains(oldAction));
        assertFalse(DdsPacketRegistry.localS2CPackets().contains(oldMenu));
        assertFalse(DdsProtocol.decodeKnownIds(oldAction, DdsPacketRegistry.localC2SPackets()).contains(oldAction));
        assertFalse(DdsProtocol.decodeKnownIds(oldMenu, DdsPacketRegistry.localS2CPackets()).contains(oldMenu));
        assertNotNull(DdsPacketRegistry.getC2S(QuickContainerAccessPackets.OPEN_OWNER_ENDER_C2S));
        assertTrue(DdsPacketRegistry.localS2CPackets().contains(QuickContainerAccessPackets.NAVIGATION_STATE_S2C));
        assertTrue(DdsPacketRegistry.localS2CPackets().contains(DdsFakePlayerPackets.CONTEXT_S2C));
        assertTrue(DdsPacketRegistry.localS2CPackets().contains(DdsFakePlayerPackets.STATE_S2C));
    }

    @Test void transportReservedIdsCannotBeRegisteredAsFeaturePackets() {
        assertThrows(IllegalArgumentException.class, () -> DdsPacketRegistry.registerC2S(DdsProtocol.HELLO_C2S, (player, data) -> {}, false, false));
        assertThrows(IllegalArgumentException.class, () -> DdsPacketRegistry.registerS2C(DdsProtocol.HELLO_S2C));
    }

    @Test void ambiguousCapabilityIdsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> DdsPacketRegistry.registerC2S(" leading_space", (player, data) -> {}, false, false));
        assertThrows(IllegalArgumentException.class, () -> DdsPacketRegistry.registerS2C("contains,comma"));
    }

    @Test void registryIsFrozenAfterBootstrap() {
        int c2s = DdsPacketRegistry.localC2SPackets().size(), s2c = DdsPacketRegistry.localS2CPackets().size();
        assertThrows(IllegalStateException.class, () -> DdsPacketRegistry.registerC2S("late_test_c2s", (player, data) -> {}, false, false));
        assertThrows(IllegalStateException.class, () -> DdsPacketRegistry.registerS2C("late_test_s2c"));
        assertEquals(c2s, DdsPacketRegistry.localC2SPackets().size());
        assertEquals(s2c, DdsPacketRegistry.localS2CPackets().size());
    }

    @Test void duplicateFeaturePacketRegistrationIsRejectedWithoutMutation() {
        java.util.Set<String> c2s = new java.util.LinkedHashSet<>(DdsPacketRegistry.localC2SPackets());
        java.util.Set<String> s2c = new java.util.LinkedHashSet<>(DdsPacketRegistry.localS2CPackets());
        assertThrows(IllegalStateException.class, () -> DdsPacketRegistry.registerC2S(
                QuickContainerAccessPackets.STORAGE_CLICK_C2S, (player, data) -> {}, false, true));
        assertThrows(IllegalStateException.class, () -> DdsPacketRegistry.registerS2C(QuickContainerAccessPackets.CREATIVE_STORAGE_RESULT_S2C));
        assertEquals(c2s, DdsPacketRegistry.localC2SPackets());
        assertEquals(s2c, DdsPacketRegistry.localS2CPackets());
    }
}
