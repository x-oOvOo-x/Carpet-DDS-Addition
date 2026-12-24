package carpetddsaddition.feature.materialsupply.network;

import carpetddsaddition.feature.materialsupply.MaterialSupplyProfileNetwork;
import carpetddsaddition.feature.materialsupply.MaterialSupplySelection;
import carpetddsaddition.feature.materialsupply.MaterialSupplySmsPolicy;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyInventoryTransfer;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplySmsItemCompat;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyAvailability;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyProfileNbtCompat;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyWorldScan;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplySourceWorlds;
import carpetddsaddition.feature.playershulkerrestock.compat.PlayerShulkerRestockCompat;
import carpetddsaddition.feature.playershulkerrestock.compat.PlayerShulkerRestockStorage;
import carpetddsaddition.network.DdsPacketRegistry;
import carpetddsaddition.network.DdsServerNetwork;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//#if MC >= 11904
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.server.MinecraftServer;
//#endif
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * One-item, server-authoritative request path for Litematica Easy Place.
 * The active source group and destination inventory slot are always resolved server-side.
 */
public final class MaterialSupplySmsNetwork {
    public static final String REQUEST_C2S = "material_supply_sms_request_c2s";
    public static final String RESULT_S2C = "material_supply_sms_result_s2c";
    public static final String BATCH_REQUEST_C2S = "material_supply_sms_batch_request_c2s";
    public static final String BATCH_RESULT_S2C = "material_supply_sms_batch_result_s2c";
    private static final int MAX_BATCH_COUNT = 64;

    private static final Logger LOGGER = LogManager.getLogger("Carpet DDS Addition");
    // Trial: 50ms for a previously confirmed same-item source, 100ms for scans.
    private static final long MIN_REQUEST_INTERVAL_NANOS = 100_000_000L;
    private static final long FAST_REQUEST_INTERVAL_NANOS = 50_000_000L;
    private static final long MAX_REQUEST_NANOS = 15_000_000L;
    private static final long MAX_FAST_REQUEST_NANOS = 2_000_000L;
    private static final int MAX_CONTAINERS_PER_REQUEST = 16;
    private static final int MAX_FAST_CONTAINERS_PER_REQUEST = 2;
    private static final int MAX_RECENT_ITEMS_PER_PLAYER = 8;
    private static final Map<ServerGamePacketListenerImpl, RequestState> REQUESTS = new WeakHashMap<>();
//#if MC >= 11904
//$$     private static final Map<ServerGamePacketListenerImpl, ScanProgress> PROGRESS = new WeakHashMap<>();
//$$     private static final Map<ServerGamePacketListenerImpl, Long> LAST_MISS_LOG = new WeakHashMap<>();
//#endif

    private static final class RequestState {
        final int requestId;
        final long processedAt;
        final String fingerprint;
        final String status;
        final int requested;
        final int moved;

        RequestState(int requestId, long processedAt, String fingerprint,
                     String status, int requested, int moved) {
            this.requestId = requestId;
            this.processedAt = processedAt;
            this.fingerprint = fingerprint;
            this.status = status;
            this.requested = requested;
            this.moved = moved;
        }
    }

//#if MC >= 11904
//$$     private static final class CachedSource {
//$$         final int worldIndex, shulkerSlot;
//$$         final MaterialSupplyWorldScan.Source source;
//$$
//$$         CachedSource(int worldIndex, MaterialSupplyWorldScan.Source source, int shulkerSlot) {
//$$             this.worldIndex = worldIndex;
//$$             this.source = source;
//$$             this.shulkerSlot = shulkerSlot;
//$$         }
//$$     }
//$$
//$$     private static final class ScanProgress {
//$$         final MaterialSupplySelection selection;
//$$         final MinecraftServer server;
//$$         final List<ServerLevel> levels;
//$$         final long[] cursors;
//$$         final boolean[] complete;
//$$         int nextWorldIndex, sourceWorldIndex;
//$$         List<MaterialSupplyWorldScan.Source> sources = Collections.emptyList();
//$$         int sourceIndex, shulkerSlot;
//$$         boolean qcaBusy;
//$$         String searchItem;
//$$         int discovered, placedShulkers, probed, blocked, stale, unmatched;
//$$         final Map<String, CachedSource> recentByItem = new LinkedHashMap<String, CachedSource>(
//$$                 MAX_RECENT_ITEMS_PER_PLAYER, 0.75f, true) {
//$$             @Override protected boolean removeEldestEntry(Map.Entry<String, CachedSource> eldest) {
//$$                 return size() > MAX_RECENT_ITEMS_PER_PLAYER;
//$$             }
//$$         };
//$$
//$$         ScanProgress(MaterialSupplySelection selection, ServerLevel playerLevel) {
//$$             this.selection = selection;
//$$             this.server = playerLevel.getServer();
//$$             this.levels = MaterialSupplySourceWorlds.forSelection(playerLevel, selection);
//$$             this.cursors = new long[levels.size()];
//$$             this.complete = new boolean[levels.size()];
//$$         }
//$$
//$$         void beginSearch(String itemId) {
//$$             if (!itemId.equals(searchItem)) resetSearch(itemId);
//$$         }
//$$
//$$         void resetSearch(String itemId) {
//$$             searchItem = itemId;
//$$             Arrays.fill(cursors, 0L);
//$$             Arrays.fill(complete, false);
//$$             nextWorldIndex = sourceWorldIndex = sourceIndex = 0;
//$$             shulkerSlot = 0;
//$$             sources = Collections.emptyList();
//$$             qcaBusy = false;
//$$             discovered = placedShulkers = probed = blocked = stale = unmatched = 0;
//$$         }
//$$
//$$         int nextIncompleteWorld() {
//$$             for(int i=0;i<levels.size();i++){
//$$                 int index=(nextWorldIndex+i)%levels.size();
//$$                 if(!complete[index])return index;
//$$             }
//$$             return -1;
//$$         }
//$$     }
//#endif

    private static final class Response {
        final String status;
        final int moved;

        Response(String status, int moved) {
            this.status = status;
            this.moved = moved;
        }
    }

    private MaterialSupplySmsNetwork() {}

    public static void registerPackets() {
        if (!MaterialSupplyAvailability.isSupported()) return;
        DdsPacketRegistry.registerC2S(REQUEST_C2S, MaterialSupplySmsNetwork::receive,
                true, false, false);
        DdsPacketRegistry.registerS2C(RESULT_S2C, false);
//#if MC >= 12100
//$$         DdsPacketRegistry.registerC2S(BATCH_REQUEST_C2S, MaterialSupplySmsNetwork::receiveBatch,
//$$                 true, false, false);
//$$         DdsPacketRegistry.registerS2C(BATCH_RESULT_S2C, false);
//#endif
    }

    public static void reset() {
        REQUESTS.clear();
//#if MC >= 11904
//$$         PROGRESS.clear();
//$$         LAST_MISS_LOG.clear();
//#endif
    }

    /** Profile edits invalidate discovery hints, not connection-scoped replay protection or pacing.
     * 来源配置更新只清理搜索状态，不重置同一连接的请求去重及限流。
     */
    public static void clearSources(ServerGamePacketListenerImpl connection) {
        if (connection == null) return;
//#if MC >= 11904
//$$         PROGRESS.remove(connection);
//$$         LAST_MISS_LOG.remove(connection);
//#endif
    }

    private static void receive(ServerPlayer player, CompoundTag data) {
        receive(player, data, false);
    }

    private static void receiveBatch(ServerPlayer player, CompoundTag data) {
        receive(player, data, true);
    }

    private static void receive(ServerPlayer player, CompoundTag data, boolean batch) {
        if (player == null || player.connection == null || data == null) return;
        int requestId = MaterialSupplyProfileNbtCompat.intOr(data, "request_id", 0);
        if (requestId <= 0) return;

        String resultChannel = batch ? BATCH_RESULT_S2C : RESULT_S2C;
        String requestChannel = batch ? BATCH_REQUEST_C2S : REQUEST_C2S;
        int requested = batch ? MaterialSupplyProfileNbtCompat.intOr(data, "count", 0) : 1;
        String fingerprint = (batch ? "v2|" : "v1|") + data.toString();
        ServerGamePacketListenerImpl connection = player.connection;
        RequestState previous = REQUESTS.get(connection);
        if (previous != null && requestId == previous.requestId) {
            // A timeout retry is idempotent only for the identical wire request.
            // 超时重试必须请求内容一致，不允许复用 ID 改变取货数量或来源条件。
            if (!previous.fingerprint.equals(fingerprint)) {
                sendResult(player, resultChannel, requestId, "invalid_request", requested, 0);
                return;
            }
            sendResult(player, resultChannel, requestId, previous.status, previous.requested,
                    previous.moved);
            return;
        }
        if (previous != null && requestId < previous.requestId) {
            sendResult(player, resultChannel, requestId, "stale_request", requested, 0);
            return;
        }

        long now = System.nanoTime();
        boolean fast = false;
        //#if MC >= 11904
        //$$ ScanProgress progress = PROGRESS.get(connection);
        //$$ MaterialSupplySelection selection = MaterialSupplyProfileNetwork.activeSelection(player);
        //$$ fast = progress != null && progress.selection == selection
        //$$         && progress.server == MaterialSupplyInventoryTransfer.levelOf(player).getServer()
        //$$         && progress.recentByItem.containsKey(
        //$$                 MaterialSupplyProfileNbtCompat.stringOr(data, "item_id", ""));
        //#endif
        long minInterval = fast ? FAST_REQUEST_INTERVAL_NANOS : MIN_REQUEST_INTERVAL_NANOS;
        if (previous != null && now - previous.processedAt < minInterval) {
            // BUSY is deliberately not cached: the same ID may be retried after pacing.
            // 限速只延迟请求，不消耗请求 ID，也不触发库存修改。
            sendResult(player, resultChannel, requestId, "busy", requested, 0);
            return;
        }
        if (!DdsServerNetwork.doesClientSupportS2C(player, resultChannel)) return;

        Response result;

//#if MC >= 11904
//$$         result = process(player, data, connection, requestChannel, resultChannel, batch, requested, fast);
//#else
        result = new Response("unsupported", 0);
//#endif
        if (!"busy".equals(result.status))
            REQUESTS.put(connection, new RequestState(requestId, now, fingerprint,
                    result.status, requested, result.moved));
        if (LOGGER.isDebugEnabled())
            LOGGER.debug("[CDA/SMS] request_result id={} status={} requested={} moved={}",
                    requestId, result.status, requested, result.moved);
        sendResult(player, resultChannel, requestId, result.status, requested, result.moved);
    }

//#if MC >= 11904
//$$     private static Response process(ServerPlayer player, CompoundTag data,
//$$                                     ServerGamePacketListenerImpl connection,
//$$                                     String requestChannel, String resultChannel,
//$$                                     boolean batch, int requested, boolean fast) {
//$$         if (data.size() != (batch ? 9 : 8)
//$$                 || !MaterialSupplyProfileNbtCompat.hasInt(data, "request_id")
//$$                 || !MaterialSupplyProfileNbtCompat.hasLong(data, "target_pos")
//$$                 || !MaterialSupplyProfileNbtCompat.hasString(data, "item_id")
//$$                 || !MaterialSupplyProfileNbtCompat.hasString(data, "mode")
//$$                 || !MaterialSupplyProfileNbtCompat.hasString(data, "filter_mode")
//$$                 || !MaterialSupplyProfileNbtCompat.hasString(data, "filter_ids")
//$$                 || !MaterialSupplyProfileNbtCompat.hasInt(data, "allow_tools")
//$$                 || !MaterialSupplyProfileNbtCompat.hasInt(data, "allow_nonstackable")
//$$                 || (batch && (requested < 1 || requested > MAX_BATCH_COUNT
//$$                         || !MaterialSupplyProfileNbtCompat.hasInt(data, "count"))))
//$$             return new Response("invalid_request", 0);
//$$
//$$         String mode = MaterialSupplyProfileNbtCompat.stringOr(data, "mode", "");
//$$         if (!"single".equals(mode)) return new Response("unsupported_mode", 0);
//$$         String filterMode = MaterialSupplyProfileNbtCompat.stringOr(data, "filter_mode", "");
//$$         String encodedIds = MaterialSupplyProfileNbtCompat.stringOr(data, "filter_ids", "");
//$$         List<String> ids = parseIds(encodedIds);
//$$         if (ids == null) return new Response("invalid_request", 0);
//$$         int allowToolsValue = MaterialSupplyProfileNbtCompat.intOr(data, "allow_tools", -1);
//$$         int allowNonStackableValue = MaterialSupplyProfileNbtCompat.intOr(data, "allow_nonstackable", -1);
//$$         if ((allowToolsValue != 0 && allowToolsValue != 1)
//$$                 || (allowNonStackableValue != 0 && allowNonStackableValue != 1))
//$$             return new Response("invalid_request", 0);
//$$
//$$         String itemId = MaterialSupplyProfileNbtCompat.stringOr(data, "item_id", "");
//$$         Item item = MaterialSupplySmsItemCompat.resolve(itemId);
//$$         if (item == null || !(item instanceof BlockItem)) return new Response("invalid_item", 0);
//$$         ItemStack expected = new ItemStack(item, 1);
//$$         if (!MaterialSupplySmsPolicy.allows(itemId, item instanceof BlockItem,
//$$                 expected.getMaxDamage() > 0, expected.getMaxStackSize(),
//$$                 allowToolsValue == 1, allowNonStackableValue == 1, filterMode, ids))
//$$             return new Response("filtered", 0);
//$$
//$$         if (!player.isAlive() || !PlayerShulkerRestockCompat.isSurvival(player))
//$$             return new Response("denied", 0);
//$$         MaterialSupplySelection selection = MaterialSupplyProfileNetwork.activeSelection(player);
//$$         if (selection == null || !DdsServerNetwork.doesClientSupport(player, requestChannel))
//$$             return new Response("denied", 0);
//$$
//$$         ServerLevel level = MaterialSupplyInventoryTransfer.levelOf(player);
//$$         if (level == null || level.getServer() == null || !level.getServer().isSameThread())
//$$             return new Response("unavailable", 0);
//$$         // target_pos never grants source access. On V2 single-piece
//$$         // requests it can only veto a stale overfetch after the final
//$$         // placement, including when the client world has not synced yet.
//$$         if (batch && requested == 1) {
//$$             if (MaterialSupplyInventoryTransfer.hasPlayerMaterial(player, expected))
//$$                 return new Response("already_available", 0);
//$$             BlockPos requestedPos = BlockPos.of(
//$$                     MaterialSupplyProfileNbtCompat.longOr(data, "target_pos", 0L));
//$$             // Only a confirmed full-collision block is treated as
//$$             // complete. Partial slabs, stacked snow layers, sea pickles
//$$             // and other addable blocks may need a second item at the
//$$             // SAME position, so they must not be rejected merely
//$$             // because the existing block type matches.
//$$             if (level.hasChunkAt(requestedPos)) {
//$$                 net.minecraft.world.level.block.state.BlockState state =
//$$                         level.getBlockState(requestedPos);
//$$                 if (state.is(((BlockItem)item).getBlock())
//$$                         && state.isCollisionShapeFullBlock(level,requestedPos))
//$$                     return new Response("already_placed", 0);
//$$             }
//$$         }
//$$
//$$         // V2 count=1 may fill the selected hand; larger batches avoid the actively consumed stack.
//$$         // V2 单件请求可填充当前手持槽；批量请求避开打印机正在消耗的堆叠。
//$$         int targetSlot = MaterialSupplyInventoryTransfer.findAvailablePlayerSlot(
//$$                 player, expected, batch && requested == 1, batch && requested > 1);
//$$         if (targetSlot < 0) return new Response("inventory_full", 0);
//$$         int personalMoved = PlayerShulkerRestockStorage.withdrawForSms(player, targetSlot, expected, requested);
//$$         if (personalMoved > 0) return new Response("moved", personalMoved);
//$$         if (selection.activeDimensions().isEmpty()) return new Response("no_material", 0);
//$$         return scanAndTransfer(player, connection, level, selection,
//$$                 targetSlot, expected, requested, requestChannel, resultChannel, itemId, fast);
//$$     }
//$$
//$$     private static Response scanAndTransfer(ServerPlayer player,
//$$                                             ServerGamePacketListenerImpl connection,
//$$                                             ServerLevel playerLevel, MaterialSupplySelection selection,
//$$                                             int targetSlot, ItemStack expected, int requested,
//$$                                             String requestChannel, String resultChannel,
//$$                                             String itemId, boolean fast) {
//$$         ScanProgress progress = PROGRESS.get(connection);
//$$         if (progress == null || progress.selection != selection
//$$                 || progress.server != playerLevel.getServer()) {
//$$             progress = new ScanProgress(selection, playerLevel);
//$$             PROGRESS.put(connection, progress);
//$$         }
//$$         // Scan continuation belongs to the requested item, not merely the selected warehouse.
//$$         progress.beginSearch(itemId);
//$$         long started = System.nanoTime();
//$$         if (fast) {
//$$             CachedSource cached = progress.recentByItem.get(itemId);
//$$             if (cached != null && cached.worldIndex >= 0
//$$                     && cached.worldIndex < progress.levels.size()) {
//$$                 MaterialSupplyInventoryTransfer.Result transfer =
//$$                         MaterialSupplyInventoryTransfer.move(
//$$                                 player, progress.levels.get(cached.worldIndex), cached.source,
//$$                                 targetSlot, expected, requested, cached.shulkerSlot,
//$$                                 () -> player.connection == connection && player.isAlive()
//$$                                         && PlayerShulkerRestockCompat.isSurvival(player)
//$$                                         && MaterialSupplyProfileNetwork.activeSelection(player) == selection
//$$                                         && DdsServerNetwork.doesClientSupport(player, requestChannel)
//$$                                         && DdsServerNetwork.doesClientSupportS2C(player, resultChannel));
//$$                 if (transfer.status == MaterialSupplyInventoryTransfer.Status.MOVED) {
//$$                     progress.recentByItem.put(itemId,new CachedSource(cached.worldIndex,cached.source,transfer.shulkerSlot));
//$$                     return new Response("moved", transfer.moved);
//$$                 }
//$$                 if (transfer.status == MaterialSupplyInventoryTransfer.Status.MORE_SHULKERS) {
//$$                     // Resume the same bounded source before launching another warehouse scan.
//$$                     // 箱内还有未检查的潜影盒时，优先续扫当前来源。
//$$                     progress.qcaBusy |= transfer.busy;
//$$                     progress.recentByItem.put(itemId,new CachedSource(cached.worldIndex,cached.source,transfer.shulkerSlot));
//$$                     return new Response("continue", 0);
//$$                 }
//$$                 progress.recentByItem.remove(itemId);
//$$                 if (transfer.status == MaterialSupplyInventoryTransfer.Status.DENIED) {
//$$                     PROGRESS.remove(connection);
//$$                     return new Response("denied", 0);
//$$                 }
//$$                 if (transfer.status == MaterialSupplyInventoryTransfer.Status.INVALID_TARGET) {
//$$                     // Printer may consume or swap the chosen destination stack while
//$$                     // this cached-source transfer is in flight. No credit was committed;
//$$                     // retry with a new request ID so the destination slot is selected again.
//$$                     return new Response("continue", 0);
//$$                 }
//$$                 // A failed cached source must not make earlier containers unreachable.
//$$                 boolean busy = progress.qcaBusy || transfer.busy
//$$                         || transfer.status == MaterialSupplyInventoryTransfer.Status.QCA_BUSY;
//$$                 progress.resetSearch(itemId);
//$$                 progress.qcaBusy = busy;
//$$             }
//$$             return new Response("continue", 0);
//$$         }
//$$         int visited = 0;
//$$         boolean scanned = false;
//$$         while (visited < (fast ? MAX_FAST_CONTAINERS_PER_REQUEST : MAX_CONTAINERS_PER_REQUEST)
//$$                 && System.nanoTime() - started < (fast ? MAX_FAST_REQUEST_NANOS : MAX_REQUEST_NANOS)) {
//$$             if (progress.sourceIndex >= progress.sources.size()) {
//$$                 // A fast refill never launches a new discovery scan.
//$$                 if (fast) return new Response("continue", 0);
//$$                 progress.sources = Collections.emptyList();
//$$                 progress.sourceIndex = 0;
//$$                 progress.shulkerSlot = 0;
//$$                 int index = progress.nextIncompleteWorld();
//$$                 if (index < 0) {
//$$                     return finishSearch(connection, progress, itemId);
//$$                 }
//$$                 // Rotate dimensions after each bounded scan; retain each world's cursor.
//$$                 // 跨维度轮转扫描，每个维度独立续扫，防止大型仓库饿死其他维度。
//$$                 if (scanned) return new Response("continue", 0);
//$$                 progress.sourceWorldIndex = index;
//$$                 progress.nextWorldIndex = (index + 1) % progress.levels.size();
//$$                 ServerLevel sourceLevel = progress.levels.get(index);
//$$                 MaterialSupplyWorldScan.Result scan =
//$$                         MaterialSupplyWorldScan.discover(sourceLevel, selection, progress.cursors[index]);
//$$                 scanned = true;
//$$                 progress.cursors[index] = scan.nextCursor;
//$$                 progress.complete[index] =
//$$                         scan.status != MaterialSupplyWorldScan.Status.BUDGET_EXHAUSTED;
//$$                 progress.sources = scan.sources;
//$$                 progress.discovered += scan.sources.size();
//$$                 for (MaterialSupplyWorldScan.Source candidate : scan.sources)
//$$                     if (candidate.isPlacedShulker()) progress.placedShulkers++;
//$$                 if (progress.sources.isEmpty()) continue;
//$$             }
//$$             ServerLevel sourceLevel = progress.levels.get(progress.sourceWorldIndex);
//$$             MaterialSupplyWorldScan.Source source = progress.sources.get(progress.sourceIndex);
//$$             visited++;
//$$             MaterialSupplyInventoryTransfer.Result transfer =
//$$                     MaterialSupplyInventoryTransfer.move(
//$$                             player, sourceLevel, source, targetSlot, expected, requested, progress.shulkerSlot,
//$$                             () -> player.connection == connection && player.isAlive()
//$$                                     && PlayerShulkerRestockCompat.isSurvival(player)
//$$                                     && MaterialSupplyProfileNetwork.activeSelection(player) == selection
//$$                                     && DdsServerNetwork.doesClientSupport(player, requestChannel)
//$$                                     && DdsServerNetwork.doesClientSupportS2C(player, resultChannel));
//$$             if (transfer.status == MaterialSupplyInventoryTransfer.Status.MOVED) {
//$$                 progress.shulkerSlot = transfer.shulkerSlot;
//$$                 progress.recentByItem.put(itemId,
//$$                         new CachedSource(progress.sourceWorldIndex, source, transfer.shulkerSlot));
//$$                 LOGGER.debug("[CDA/SMS] status=moved dimension={} item={} moved={}",
//$$                         MaterialSupplyWorldScan.dimensionId(sourceLevel),
//$$                         expected.getItem(), transfer.moved);
//$$                 return new Response("moved", transfer.moved);
//$$             }
//$$             if (transfer.status == MaterialSupplyInventoryTransfer.Status.DENIED) {
//$$                 PROGRESS.remove(connection);
//$$                 return new Response("denied", 0);
//$$             }
//$$             if (transfer.status == MaterialSupplyInventoryTransfer.Status.INVALID_TARGET) {
//$$                 // The printer can consume or move the chosen stack while warehouse
//$$                 // discovery runs. Nothing was transferred; let DT retry with a new ID
//$$                 // and reselect a valid destination slot without restarting the source cursor.
//$$                 return new Response("continue", 0);
//$$             }
//$$             progress.probed++;
//$$             progress.qcaBusy |= transfer.busy;
//$$             if (transfer.status == MaterialSupplyInventoryTransfer.Status.MORE_SHULKERS) {
//$$                 progress.shulkerSlot = transfer.shulkerSlot;
//$$                 continue;
//$$             }
//$$             progress.sourceIndex++;
//$$             progress.shulkerSlot = 0;
//$$             switch (transfer.status) {
//$$                 case SOURCE_BLOCKED: progress.blocked++; break;
//$$                 case STALE_SOURCE: progress.stale++; break;
//$$                 case NO_MATERIAL: progress.unmatched++; break;
//$$                 case QCA_BUSY: progress.qcaBusy = true; break;
//$$                 default: break;
//$$             }
//$$         }
//$$         boolean more = progress.sourceIndex < progress.sources.size()
//$$                 || progress.nextIncompleteWorld() >= 0;
//$$         if (more) return new Response("continue", 0);
//$$         return finishSearch(connection, progress, itemId);
//$$     }
//$$
//$$     private static Response finishSearch(ServerGamePacketListenerImpl connection,
//$$                                          ScanProgress progress, String itemId) {
//$$         // A miss invalidates only this item's search; keep other confirmed source hints.
//$$         // 某种材料缺货不清除其他材料的已确认来源。
//$$         progress.recentByItem.remove(itemId);
//$$         long now = System.nanoTime();
//$$         Long last = LAST_MISS_LOG.get(connection);
//$$         if (last == null || now - last >= 5_000_000_000L) {
//$$             LAST_MISS_LOG.put(connection, now);
//$$             LOGGER.debug("[CDA/SMS] search_miss item={} worlds={} discovered={} placed_shulkers={} probed={} blocked={} stale={} unmatched={} qca_busy={}",
//$$                     itemId, progress.levels.size(), progress.discovered, progress.placedShulkers,
//$$                     progress.probed, progress.blocked, progress.stale, progress.unmatched, progress.qcaBusy);
//$$         }
//$$         Response result = new Response(progress.qcaBusy ? "qca_busy" : "no_material", 0);
//$$         progress.resetSearch(itemId);
//$$         return result;
//$$     }
//$$     private static List<String> parseIds(String encoded) {
//$$         if (encoded == null || encoded.length() > MaterialSupplySmsPolicy.MAX_ENCODED_LENGTH)
//$$             return null;
//$$         if (encoded.isEmpty()) return Collections.emptyList();
//$$         List<String> ids = Arrays.asList(encoded.split(",", -1));
//$$         return MaterialSupplySmsPolicy.validIds(ids) ? new ArrayList<>(ids) : null;
//$$     }
//#endif

    private static void sendResult(ServerPlayer player, String resultChannel,
                                   int requestId, String status, int requested, int moved) {
        CompoundTag response = new CompoundTag();
        response.putInt("request_id", requestId);
        response.putString("status", status);
        response.putInt("moved", moved);
        if (BATCH_RESULT_S2C.equals(resultChannel))
            response.putInt("requested", requested);
        DdsServerNetwork.send(player, resultChannel, response);
    }
}