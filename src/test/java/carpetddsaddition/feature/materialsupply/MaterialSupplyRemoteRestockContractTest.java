/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Cross-version source contract; live consumption, menu ownership and protected
 * containers still need a dedicated server runtime acceptance matrix.
 */
final class MaterialSupplyRemoteRestockContractTest {
    private static String source(String path) throws Exception {
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve("src/main/rules/rules.json")))
            root=root.getParent();
        if(root==null)throw new IllegalStateException("Missing source root");
        return Files.readString(root.resolve("src/main/java/carpetddsaddition/"+path));
    }

    @Test void personalSourceOrderIsPreservedBeforeTheRemoteFallback() throws Exception {
        String text=source("feature/playershulkerrestock/compat/PlayerShulkerRestockStorage.java");
        int start=text.indexOf("public static boolean restock(");
        int shared=text.indexOf("private static int fromPersonal(");
        int sms=text.indexOf("public static int withdrawForSms(");
        assertTrue(start>=0&&start<shared&&shared<sms);
        String restock=text.substring(start,shared);
        int inventoryLoose=restock.indexOf("fromLoose(player, inv, inv, 36");
        int personal=restock.indexOf("fromPersonal(");
        int remote=restock.indexOf("MaterialSupplyRemoteRestock.restock(");
        assertTrue(inventoryLoose>=0&&inventoryLoose<personal&&personal<remote);

        String sources=text.substring(shared,sms);
        int inventoryBundle=sources.indexOf("fromBundles(player, inv, inv, 36");
        int inventoryShulker=sources.indexOf("fromShulkers(player, inv, inv, 36");
        int inventoryBundleInBox=sources.indexOf("fromShulkerBundles(player, inv, inv, 36");
        int enderLoose=sources.indexOf("fromLoose(player, inv, ender");
        int enderBundle=sources.indexOf("fromBundles(player, inv, ender");
        int enderShulker=sources.indexOf("fromShulkers(player, inv, ender");
        int enderBundleInBox=sources.indexOf("fromShulkerBundles(player, inv, ender");
        assertTrue(inventoryBundle>=0);
        assertTrue(inventoryBundle<inventoryShulker&&inventoryShulker<inventoryBundleInBox);
        assertTrue(inventoryBundleInBox<enderLoose&&enderLoose<enderBundle);
        assertTrue(enderBundle<enderShulker&&enderShulker<enderBundleInBox);
        assertEquals(1,text.split("MaterialSupplyRemoteRestock.restock\\(", -1).length-1);
    }

    @Test void provenanceAuditSeparatesAcceptedProfilePersonalAndRemoteWithdrawals() throws Exception {
        String profile=source("feature/materialsupply/MaterialSupplyProfileNetwork.java");
        String personal=source("feature/playershulkerrestock/compat/PlayerShulkerRestockStorage.java");
        String remote=source("feature/materialsupply/compat/MaterialSupplyRemoteRestock.java");
        assertTrue(profile.contains("[CDA/MaterialSupply] profile=stored regions={} remoteConsent={}"));
        assertTrue(personal.contains("[CDA/AutoRestock] source={} targetSlot={} before={} moved={} after={}"));
        assertTrue(personal.contains("source==inv?\"player_inventory\":\"ender_chest\""));
        assertTrue(remote.contains("source=remote pos=({},{},{}) targetSlot={} before={} moved={} after={}"));
        assertTrue(remote.contains("progress.cursors[index]"));
        assertTrue(remote.contains("dimensionsScanned>=progress.levels.size()"));
        assertTrue(remote.contains("source=remote status=no_transfer candidates={} examined={}"));
        assertTrue(remote.indexOf("MaterialSupplyInventoryTransfer.Status.MOVED")
                <remote.indexOf("source=remote pos=({},{},{})"));
    }

    @Test void remoteSourceIsBoundedByAConnectionAndARealConsumption() throws Exception {
        String text=source("feature/materialsupply/compat/MaterialSupplyRemoteRestock.java");
        assertTrue(text.contains("MaterialSupplyProfileNetwork.activeRemoteSelection(player)"));
        assertTrue(text.contains("PlayerShulkerRestockNetwork.allows(player,expected)"));
        assertTrue(text.contains("MAX_CONTAINERS_PER_ATTEMPT=16"));
        assertTrue(text.contains("MAX_REQUEST_NANOS=15_000_000L"));
        assertTrue(text.contains("visited<MAX_CONTAINERS_PER_ATTEMPT"));
        assertTrue(text.contains("MIN_SCAN_INTERVAL_NANOS=300_000_000L"));
        assertTrue(text.contains("progress.sourceIndex++"));
        assertTrue(text.contains("progress.shulkerSlot=result.shulkerSlot"));
        assertTrue(text.contains("player.connection==connection&&player.containerMenu==menu"));
        assertTrue(text.contains("MaterialSupplyProfileNetwork.activeRemoteSelection(player)==selection"));
        assertTrue(text.contains("if(result.status==MaterialSupplyInventoryTransfer.Status.DENIED"));
        assertFalse(text.contains("registerC2S("));
        assertFalse(text.contains("getChunk("));
    }

    @Test void serverAcknowledgementEchoesActualConnectionConsent() throws Exception {
        String network=source("feature/materialsupply/MaterialSupplyProfileNetwork.java");
        assertTrue(network.contains("REMOTE_CONSENT.put(connection,consent)"));
        assertTrue(network.contains("response.putInt(\"remote_restock\",Boolean.TRUE.equals(REMOTE_CONSENT.get(player.connection))?1:0)"));
        assertTrue(network.contains("sendStatus(player,id,true,\"stored\",snapshot.regionCount)"));
        assertTrue(network.contains("REMOTE_CONSENT.remove(connection)"));
    }

    @Test void remoteConsentOptOutRevokesEvenWhenGeometryUpdateIsRateLimited() throws Exception {
        String network=source("feature/materialsupply/MaterialSupplyProfileNetwork.java");
        int begin=network.indexOf("private static void receive(");
        int revoke=network.indexOf("REMOTE_CONSENT.remove(connection)",begin);
        int cooldown=network.indexOf("now-last<MIN_UPDATE_NANOS",begin);
        assertTrue(begin>=0&&revoke>begin&&revoke<cooldown);
        assertTrue(network.contains("data.contains(\"remote_restock\")"));
        assertTrue(network.contains("REMOTE_CONSENT.put(connection,consent)"));
        assertTrue(network.contains("public static MaterialSupplySelection activeRemoteSelection("));
    }

    @Test void scanContinuationIsSessionBoundAndResetWithProfileChanges() throws Exception {
        String remote=source("feature/materialsupply/compat/MaterialSupplyRemoteRestock.java");
        String world=source("feature/materialsupply/compat/MaterialSupplyWorldScan.java");
        String pure=source("feature/materialsupply/MaterialSupplyScan.java");
        assertTrue(remote.contains("SCAN_PROGRESS.clear()"));
        assertTrue(remote.contains("progress.selection!=selection||progress.server!=level.getServer()"));
        assertTrue(remote.contains("MaterialSupplySourceWorlds.forSelection"));
        assertTrue(remote.contains("MaterialSupplyWorldScan.discover("));
        assertTrue(remote.contains("sourceLevel,selection,progress.cursors[index]"));
        assertTrue(remote.contains("progress.nextLevelIndex=(index+1)%progress.levels.size()"));
        assertTrue(world.contains("scan.nextCursor"));
        assertTrue(pure.contains("examined>=MAX_POSITIONS"));
        assertTrue(pure.contains("startCursor%total"));
        assertFalse(remote.contains("getChunk("));
    }

    @Test void remoteRetainsOnlyTheCurrentBoundedWindowForTheSameItem() throws Exception {
        String remote=source("feature/materialsupply/compat/MaterialSupplyRemoteRestock.java");
        int exhausted=remote.indexOf("if(progress.sourceIndex>=progress.sources.size())");
        int discover=remote.indexOf("MaterialSupplyWorldScan.discover(",exhausted);
        int probe=remote.indexOf("MaterialSupplyInventoryTransfer.move(",discover);
        assertTrue(exhausted>=0&&exhausted<discover&&discover<probe);
        assertTrue(remote.contains("!QuickContainerAccessItems.sameItemAndData(progress.item,expected)"));
        assertTrue(remote.contains("progress=new ScanProgress(selection,level,expected)"));
        assertTrue(remote.contains("progress.sources=scan.sources"));
        int moved=remote.indexOf("if(result.status==MaterialSupplyInventoryTransfer.Status.MOVED)",probe);
        int more=remote.indexOf("if(result.status==MaterialSupplyInventoryTransfer.Status.MORE_SHULKERS)",moved);
        int advance=remote.indexOf("progress.sourceIndex++",more);
        assertTrue(probe<moved&&moved<more&&more<advance);
        assertTrue(remote.substring(moved,more).contains("return result.moved>0"));
        assertTrue(remote.substring(more,advance).contains("continue;"));
        assertFalse(remote.contains("NEXT_SOURCE"));
    }

    @Test void revocationAndProfileReplacementImmediatelyDiscardRemoteHintsWithoutResettingPacing() throws Exception {
        String profile=source("feature/materialsupply/MaterialSupplyProfileNetwork.java");
        String remote=source("feature/materialsupply/compat/MaterialSupplyRemoteRestock.java");
        int revoke=profile.indexOf("REMOTE_CONSENT.remove(connection)");
        int clear=profile.indexOf("MaterialSupplyRemoteRestock.clearSources(connection)",revoke);
        int limiter=profile.indexOf("now-last<MIN_UPDATE_NANOS");
        assertTrue(revoke>=0&&revoke<clear&&clear<limiter);
        int stored=profile.indexOf("ACTIVE.put(connection,snapshot);");
        int cleared=profile.indexOf("MaterialSupplyRemoteRestock.clearSources(connection);",stored);
        int acknowledged=profile.indexOf("sendStatus(player,id,true",stored);
        assertTrue(stored>=0&&stored<cleared&&cleared<acknowledged);
        assertTrue(profile.substring(stored,cleared).replaceAll("\\s+","")
                .equals("ACTIVE.put(connection,snapshot);"));
        int start=remote.indexOf("public static void clearSources(");
        int end=remote.indexOf("public static boolean restock(",start);
        assertTrue(start>=0&&start<end);
        String method=remote.substring(start,end);
        assertTrue(method.contains("SCAN_PROGRESS.remove(connection)"));
        assertFalse(method.contains("LAST_SCAN"));
    }

    @Test void warehouseProtocolAndAuthorityAreRestrictedToModernTargets() throws Exception {
        String profile=source("feature/materialsupply/MaterialSupplyProfileNetwork.java");
        String sms=source("feature/materialsupply/network/MaterialSupplySmsNetwork.java");
        String bootstrap=source("core/bootstrap/DdsNetworkBootstrap.java");
        String availability=source("feature/materialsupply/compat/MaterialSupplyAvailability.java");
        int version=availability.indexOf("//#if MC >= 12111");
        int supported=availability.indexOf("return true;",version);
        int fallback=availability.indexOf("//#else",supported);
        int denied=availability.indexOf("return false;",fallback);
        assertTrue(version>=0&&version<supported&&supported<fallback&&fallback<denied);
        int registration=profile.indexOf("public static void registerPackets()");
        int gate=profile.indexOf("if(!MaterialSupplyAvailability.isSupported())return;",registration);
        int packet=profile.indexOf("DdsPacketRegistry.registerC2S(PROFILE_C2S",gate);
        assertTrue(registration>=0&&registration<gate&&gate<packet);
        int active=profile.indexOf("public static MaterialSupplySelection activeSelection(");
        int authority=profile.indexOf("if(!MaterialSupplyAvailability.isSupported()",active);
        int lookup=profile.indexOf("ACTIVE.get(player.connection)",authority);
        assertTrue(active>=0&&active<authority&&authority<lookup);
        int smsRegister=sms.indexOf("public static void registerPackets()");
        int smsGate=sms.indexOf("if (!MaterialSupplyAvailability.isSupported()) return;",smsRegister);
        int first=sms.indexOf("DdsPacketRegistry.registerC2S(REQUEST_C2S",smsGate);
        int batch=sms.indexOf("DdsPacketRegistry.registerS2C(BATCH_RESULT_S2C",first);
        assertTrue(smsRegister>=0&&smsRegister<smsGate&&smsGate<first&&first<batch);
        assertFalse(profile.contains("//#if"));
        assertTrue(bootstrap.contains("PlayerShulkerRestockNetwork.registerPackets();"));
    }

    @Test void activeProfileResetClearsPendingRemoteScanState() throws Exception {
        String text=source("feature/materialsupply/MaterialSupplyProfileNetwork.java");
        assertTrue(text.contains("MaterialSupplyRemoteRestock.reset()"));
        assertTrue(text.contains("REMOTE_CONSENT.clear()"));
        assertTrue(text.contains("REMOTE_CONSENT.put(connection,consent)"));
        assertTrue(text.contains("format==MaterialSupplyProfileWire.LEGACY_FORMAT"));
        assertTrue(text.contains("consent=false"));
        assertTrue(text.contains("data.contains(") && text.contains("remote_restock"));
        assertTrue(text.contains("PlayerShulkerRestock.Mode.OFF"));
        assertTrue(text.contains("DdsServerNetwork.doesClientSupport(player,PROFILE_C2S)"));
        assertTrue(text.contains("DdsServerNetwork.doesClientSupportS2C(player,STATUS_S2C)"));
    }
}
