/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import carpetddsaddition.feature.materialsupply.MaterialSupplyProfileNetwork;
import carpetddsaddition.feature.materialsupply.MaterialSupplySelection;
import carpetddsaddition.feature.playershulkerrestock.PlayerShulkerRestockNetwork;
import carpetddsaddition.feature.playershulkerrestock.compat.PlayerShulkerRestockCompat;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessItems;
import carpetddsaddition.network.DdsServerNetwork;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Optional final source after all existing personal restock sources have failed.
 * Only a player's negotiated active group can be searched, on the server thread,
 * after an actual vanilla item-consumption event. Nothing runs on client requests.
 * 仅在原有随身来源失败后，按真实物品消耗触发活跃区域的远程候补补货。
 */
public final class MaterialSupplyRemoteRestock {
    private static final Logger LOGGER=LogManager.getLogger("Carpet DDS Addition");
    private static final long MIN_SCAN_INTERVAL_NANOS=300_000_000L;
    private static final long MAX_REQUEST_NANOS=15_000_000L;
    private static final int MAX_CONTAINERS_PER_ATTEMPT=16;
    private static final Map<ServerGamePacketListenerImpl,Long> LAST_SCAN=new WeakHashMap<>();
    private static final Map<ServerGamePacketListenerImpl,ScanProgress> SCAN_PROGRESS=new WeakHashMap<>();

    private static final class ScanProgress {
        final MaterialSupplySelection selection;
        final net.minecraft.server.MinecraftServer server;
        final List<ServerLevel> levels;
        final long[] cursors;
        final ItemStack item;
        int nextLevelIndex,sourceWorld,sourceIndex,shulkerSlot;
        List<MaterialSupplyWorldScan.Source> sources=Collections.emptyList();
        ScanProgress(MaterialSupplySelection selection,ServerLevel playerLevel,ItemStack expected){
            this.selection=selection;
            this.item=expected.copy();
            this.server=playerLevel.getServer();
            this.levels=MaterialSupplySourceWorlds.forSelection(playerLevel,selection);
            this.cursors=new long[levels.size()];
        }
    }

    private MaterialSupplyRemoteRestock(){}

    public static void reset(){
        LAST_SCAN.clear();
        SCAN_PROGRESS.clear();
    }

    /** Clear revoked source hints without resetting the connection's rate limit.
     * 立即丢弃已撤销的来源缓存，但保留连接限流。
     */
    public static void clearSources(ServerGamePacketListenerImpl connection){
        SCAN_PROGRESS.remove(connection);
    }

    public static boolean restock(ServerPlayer player,int targetSlot,ItemStack expected,int observedCount){
        if(player==null||player.connection==null||expected==null||expected.isEmpty()
                ||observedCount<0||targetSlot<0||!player.isAlive()
                ||!PlayerShulkerRestockCompat.isSurvival(player)
                ||!PlayerShulkerRestockNetwork.allows(player,expected))return false;
        // PlayerShulkerRestock.capture/complete already enforce the consumption trigger.
        // No client can send a source slot or arbitrary inventory move to this endpoint.
        MaterialSupplySelection selection=MaterialSupplyProfileNetwork.activeRemoteSelection(player);
        if(selection==null){
            clearSources(player.connection);
            return false;
        }
        ServerLevel level=MaterialSupplyInventoryTransfer.levelOf(player);
        if(level==null||level.getServer()==null||!level.getServer().isSameThread())
            throw new IllegalStateException("Remote restock requires server main thread");

        ServerGamePacketListenerImpl connection=player.connection;
        long start=System.nanoTime();
        Long last=LAST_SCAN.get(connection);
        if(last!=null&&start-last<MIN_SCAN_INTERVAL_NANOS)return false;
        LAST_SCAN.put(connection,start);
        AbstractContainerMenu menu=player.containerMenu;
        if(menu==null)return false;

        ScanProgress progress=SCAN_PROGRESS.get(connection);
        if(progress==null||progress.selection!=selection||progress.server!=level.getServer()
                ||!QuickContainerAccessItems.sameItemAndData(progress.item,expected)){
            progress=new ScanProgress(selection,level,expected);
            SCAN_PROGRESS.put(connection,progress);
        }
        if(progress.levels.isEmpty())return false;

        // Share the 15ms/16-source budget across all dimensions in this consumption.
        // 在一次真实消耗中共享15ms与16个容器预算，跨维度补货不能倍增开销。
        int dimensionsScanned=0,visited=0;
        while(visited<MAX_CONTAINERS_PER_ATTEMPT
                &&System.nanoTime()-start<MAX_REQUEST_NANOS){
            // Keep at most one discovery window, including unexamined candidates.
            // 保留单轮候选及未完成的槽位游标，避免下次消耗重复发现。
            if(progress.sourceIndex>=progress.sources.size()){
                if(dimensionsScanned>=progress.levels.size())break;
                int index=progress.nextLevelIndex;
                progress.nextLevelIndex=(index+1)%progress.levels.size();
                dimensionsScanned++;
                ServerLevel sourceLevel=progress.levels.get(index);
                MaterialSupplyWorldScan.Result scan=MaterialSupplyWorldScan.discover(
                        sourceLevel,selection,progress.cursors[index]);
                progress.cursors[index]=scan.status==MaterialSupplyWorldScan.Status.BUDGET_EXHAUSTED
                        ?scan.nextCursor:0L;
                progress.sourceWorld=index;
                progress.sources=scan.sources;
                progress.sourceIndex=0;
                progress.shulkerSlot=0;
                if(progress.sources.isEmpty())continue;
                if(System.nanoTime()-start>=MAX_REQUEST_NANOS)break;
            }
            ServerLevel sourceLevel=progress.levels.get(progress.sourceWorld);
            MaterialSupplyWorldScan.Source source=progress.sources.get(progress.sourceIndex);
            visited++;
            MaterialSupplyInventoryTransfer.Result result=MaterialSupplyInventoryTransfer.move(
                    player,sourceLevel,source,targetSlot,expected,
                    expected.getMaxStackSize()-observedCount,progress.shulkerSlot,
                    ()->player.connection==connection&&player.containerMenu==menu
                            &&MaterialSupplyProfileNetwork.activeRemoteSelection(player)==selection
                            &&PlayerShulkerRestockNetwork.allows(player,expected)
                            &&DdsServerNetwork.doesClientSupport(player,
                                    MaterialSupplyProfileNetwork.PROFILE_C2S));
            if(result.status==MaterialSupplyInventoryTransfer.Status.MOVED){
                // Reuse the successful physical source for the next real consumption.
                // 下次真实消耗优先重验并复用本次成功的容器。
                progress.shulkerSlot=result.shulkerSlot;
                carpetddsaddition.feature.materialsupply.MaterialSupplyScan.Position location=source.position;
                LOGGER.debug("[CDA/AutoRestock] source=remote pos=({},{},{}) targetSlot={} before={} moved={} after={} dimension={}",
                        location.x,location.y,location.z,targetSlot,observedCount,
                        result.moved,observedCount+result.moved,
                        MaterialSupplyWorldScan.dimensionId(sourceLevel));
                return result.moved>0;
            }
            if(result.status==MaterialSupplyInventoryTransfer.Status.DENIED
                    ||result.status==MaterialSupplyInventoryTransfer.Status.INVALID_TARGET)
                return false;
            if(result.status==MaterialSupplyInventoryTransfer.Status.MORE_SHULKERS){
                progress.shulkerSlot=result.shulkerSlot;
                continue;
            }
            // Source-local failure advances without discarding other candidates.
            // 单来源失败只推进游标，不丢弃其余候选。
            progress.sourceIndex++;
            progress.shulkerSlot=0;
            if(result.status==MaterialSupplyInventoryTransfer.Status.SOURCE_BLOCKED)continue;
        }
        if(visited>0)
            LOGGER.debug("[CDA/AutoRestock] source=remote status=no_transfer candidates={} examined={}",
                    dimensionsScanned,visited);
        return false;
    }
}
