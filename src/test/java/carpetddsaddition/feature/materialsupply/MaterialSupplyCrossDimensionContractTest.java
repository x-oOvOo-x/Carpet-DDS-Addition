package carpetddsaddition.feature.materialsupply;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Cross-dimension source/authority contract; runtime worlds and claims require game tests.
 * 跨维度授权与扫描的静态合同；实际世界、领地和多人仍需实测。
 */
final class MaterialSupplyCrossDimensionContractTest {
    private static String read(String name) throws Exception {
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve("src/main/rules/rules.json")))
            root=root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve("src/main/java/carpetddsaddition/"+name));
    }

    @Test void onlyServerResolvedSelectedSourceDimensionsCanBeUsed() throws Exception {
        String selection=read("feature/materialsupply/MaterialSupplySelection.java");
        String levels=read("feature/materialsupply/compat/MaterialSupplySourceWorlds.java");
        String world=read("feature/materialsupply/compat/MaterialSupplyWorldScan.java");
        assertTrue(selection.contains("activeDimensions()"));
        assertTrue(levels.contains("selection.activeDimensions()"));
        assertTrue(levels.contains("playerLevel.getServer().getAllLevels()"));
        assertTrue(levels.contains("MaterialSupplyWorldScan.dimensionId(level)"));
        assertFalse(levels.contains("getChunk("));
        assertTrue(world.contains("hasChunk(cx,cz)"));
        assertTrue(world.contains("getChunkNow(cx,cz)"));
        assertTrue(world.contains("chunk.getBlockEntitiesPos()"));
        assertTrue(world.contains("positions.size()>512"));
        assertTrue(world.contains("MaterialSupplyScan.findIndexed("));
        assertTrue(world.contains("level.hasChunkAt(pos)"));
    }

    @Test void SmsDoesNotTurnPlacementReachIntoWithdrawalAuthority() throws Exception {
        String network=read("feature/materialsupply/network/MaterialSupplySmsNetwork.java");
        String transfer=read("feature/materialsupply/compat/MaterialSupplyInventoryTransfer.java");
        assertTrue(network.contains("MaterialSupplyProfileNbtCompat.hasLong(data, \"target_pos\")"));
        assertFalse(network.contains("targetWithinReach("));
        assertTrue(network.contains("MaterialSupplyProfileNetwork.activeSelection(player) == selection"));
        assertTrue(network.contains("progress.nextIncompleteWorld()"));
        assertTrue(network.contains("progress.cursors[index]"));
        assertTrue(network.contains("progress.nextWorldIndex = (index + 1) % progress.levels.size()"));
        assertTrue(network.contains("MAX_CONTAINERS_PER_REQUEST = 16"));
        assertTrue(network.contains("MAX_REQUEST_NANOS = 15_000_000L"));
        assertTrue(transfer.contains("player,ServerLevel sourceLevel"));
        assertTrue(transfer.contains("level.getServer()!=levelOf(player).getServer()"));
        assertTrue(transfer.contains("storage.setItem(sourceSlot,sourceAfter.copy())"));
        assertFalse(network.contains("getChunk("));
    }

    @Test void oneItemV2PrefersOnlySafeServerSelectedHotbarSlot() throws Exception {
        String network=read("feature/materialsupply/network/MaterialSupplySmsNetwork.java");
        String transfer=read("feature/materialsupply/compat/MaterialSupplyInventoryTransfer.java");
        assertTrue(network.contains("batch && requested == 1"));
        assertTrue(transfer.contains("PlayerShulkerRestockCompat.selectedSlot(inventory)"));
        assertTrue(transfer.contains("held.isEmpty()"));
        assertTrue(transfer.contains("QuickContainerAccessItems.sameItemAndData(held,expected)"));
        assertTrue(transfer.contains("selected<Math.min(9,end)"));
        assertTrue(transfer.contains("return findAvailablePlayerSlot(player,expected,false)"));
        assertTrue(network.contains("MIN_REQUEST_INTERVAL_NANOS = 100_000_000L"));
        assertTrue(network.contains("FAST_REQUEST_INTERVAL_NANOS = 50_000_000L"));
        assertTrue(network.contains("MAX_FAST_REQUEST_NANOS = 2_000_000L"));
        assertTrue(network.contains("MAX_FAST_CONTAINERS_PER_REQUEST = 2"));
        assertTrue(network.contains("MAX_RECENT_ITEMS_PER_PLAYER = 8"));
        assertTrue(network.contains("recentByItem.containsKey("));
        assertTrue(network.contains("progress.recentByItem.put(itemId,"));
        assertTrue(network.contains("progress.recentByItem.remove(itemId)"));
        assertTrue(network.contains("return size() > MAX_RECENT_ITEMS_PER_PLAYER"));
    }

    @Test void changingRequestedItemOrLosingCachedSourceRestartsTheBoundedSearch() throws Exception {
        String network=read("feature/materialsupply/network/MaterialSupplySmsNetwork.java");
        int begin=network.indexOf("progress.beginSearch(itemId);");
        int fast=network.indexOf("if (fast) {",begin);
        assertTrue(begin>=0&&fast>begin);
        assertTrue(network.contains("if (!itemId.equals(searchItem)) resetSearch(itemId);"));
        assertTrue(network.contains("Arrays.fill(cursors, 0L)"));
        assertTrue(network.contains("Arrays.fill(complete, false)"));
        assertTrue(network.contains("nextWorldIndex = sourceWorldIndex = sourceIndex = 0"));
        assertTrue(network.contains("progress.resetSearch(itemId);"));
        assertTrue(network.contains("candidate.isPlacedShulker()"));
        assertTrue(network.contains("LAST_MISS_LOG.remove(connection)"));
    }

    @Test void fastSourceContinuationAndItemLocalMissPreserveOtherHints() throws Exception {
        String network=read("feature/materialsupply/network/MaterialSupplySmsNetwork.java");
        int fast=network.indexOf("if (fast) {",network.indexOf("progress.beginSearch(itemId);"));
        int more=network.indexOf("transfer.status == MaterialSupplyInventoryTransfer.Status.MORE_SHULKERS",fast);
        int remove=network.indexOf("progress.recentByItem.remove(itemId)",more);
        assertTrue(fast>=0&&fast<more&&more<remove);
        String continuation=network.substring(more,remove);
        assertTrue(continuation.contains("cached.source,transfer.shulkerSlot"));
        assertTrue(continuation.contains("new Response(\"continue\", 0)"));
        int finish=network.indexOf("private static Response finishSearch(");
        int parse=network.indexOf("private static List<String> parseIds",finish);
        assertTrue(finish>=0&&finish<parse);
        String miss=network.substring(finish,parse);
        assertTrue(miss.contains("progress.recentByItem.remove(itemId)"));
        assertTrue(miss.contains("progress.resetSearch(itemId)"));
        assertFalse(miss.contains("PROGRESS.remove(connection)"));
        assertFalse(network.contains("previous != null && \"no_material\".equals(previous.status)"));
    }

    @Test void v2SingleOverfetchIsVetoedByActualServerStateBeforeStockWithdrawal() throws Exception {
        String network=read("feature/materialsupply/network/MaterialSupplySmsNetwork.java");
        String transfer=read("feature/materialsupply/compat/MaterialSupplyInventoryTransfer.java");
        assertTrue(network.contains("if (batch && requested == 1)"));
        assertTrue(network.contains("MaterialSupplyInventoryTransfer.hasPlayerMaterial(player, expected)"));
        assertTrue(network.contains("new Response(\"already_available\", 0)"));
        assertTrue(network.contains("MaterialSupplyProfileNbtCompat.longOr(data, \"target_pos\", 0L)"));
        assertTrue(network.contains("level.hasChunkAt(requestedPos)"));
        assertTrue(network.contains("state.is(((BlockItem)item).getBlock())"));
        assertTrue(network.contains("state.isCollisionShapeFullBlock(level,requestedPos)"));
        assertTrue(network.contains("new Response(\"already_placed\", 0)"));
        assertTrue(transfer.contains("QuickContainerAccessItems.sameItemAndData(stack,expected)"));
        assertTrue(transfer.contains("player.getOffhandItem()"));
        assertFalse(network.contains("level.getChunk("));
    }

    @Test void RealConsumptionFallbackRetainsIndependentConsentAndBoundedWork() throws Exception {
        String remote=read("feature/materialsupply/compat/MaterialSupplyRemoteRestock.java");
        assertTrue(remote.contains("MaterialSupplyProfileNetwork.activeRemoteSelection(player)"));
        assertTrue(remote.contains("MaterialSupplySourceWorlds.forSelection(playerLevel,selection)")
                ||remote.contains("MaterialSupplySourceWorlds.forSelection(playerLevel, selection)"));
        assertTrue(remote.contains("progress.cursors[index]"));
        assertTrue(remote.contains("MAX_REQUEST_NANOS=15_000_000L"));
        assertTrue(remote.contains("visited<MAX_CONTAINERS_PER_ATTEMPT"));
        assertFalse(remote.contains("getChunk("));
    }
}
