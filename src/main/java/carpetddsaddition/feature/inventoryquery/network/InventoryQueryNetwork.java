/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.inventoryquery.network;

import carpetddsaddition.feature.inventoryquery.InventoryQueryRequest;
import net.minecraft.server.MinecraftServer;
//#if MC >= 12111
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import carpetddsaddition.feature.inventoryquery.compat.InventoryQueryStorage;
//$$ import carpetddsaddition.feature.inventoryquery.compat.InventoryQueryMaterialCounts;
//$$ import carpetddsaddition.feature.inventoryquery.InventoryQueryTotals;
//$$ import carpetddsaddition.feature.inventoryquery.InventoryQueryFullStock;
//$$ import carpetddsaddition.feature.materialsupply.MaterialSupplyRegion;
//$$ import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyInventoryTransfer;
//$$ import carpetddsaddition.feature.materialsupply.compat.MaterialSupplySourceWorlds;
//$$ import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyWorldScan;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import carpetddsaddition.network.DdsPacketRegistry;
//$$ import carpetddsaddition.network.DdsServerNetwork;
//$$ import java.util.ArrayDeque;
//$$ import java.util.Collections;
//$$ import java.util.HashMap;
//$$ import java.util.List;
//$$ import java.util.Map;
//$$ import java.util.WeakHashMap;
//#if MC >= 260400
//$$ import net.minecraft.commands.CommandPermissionLevels;
//#else
//$$ import net.minecraft.commands.Commands;
//#endif
//$$ import net.minecraft.core.registries.BuiltInRegistries;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.network.ServerGamePacketListenerImpl;
//$$ import net.minecraft.world.item.Item;
//$$ import net.minecraft.world.item.Items;
//#endif

/**
 * Independent, rate-limited material inventory query; no SMS state is read or written.
 * 独立限额查询材料库存，不读取或修改智能取材连接状态。
 */
public final class InventoryQueryNetwork {
    public static final String REQUEST_C2S = "inventory_query_request_v2";
    public static final String RESULT_S2C = "inventory_query_result_v2";
    public static final String FULL_STOCK_S2C = "inventory_query_full_stock_v1";

    private InventoryQueryNetwork() {}

    public static void registerPackets() {
        //#if MC >= 12111
        //$$ DdsPacketRegistry.registerC2S(REQUEST_C2S, InventoryQueryNetwork::receive,
        //$$         true, false, false, InventoryQueryNetwork::available);
        //$$ DdsPacketRegistry.registerS2C(RESULT_S2C, false);
        //$$ DdsPacketRegistry.registerS2C(FULL_STOCK_S2C, false);
        //#endif
    }

    public static void reset() {
        //#if MC >= 12111
        //$$ JOBS.clear();
        //$$ LAST.clear();
        //#endif
    }

    public static void tick(MinecraftServer server) {
        //#if MC >= 12111
        //$$ Job job = JOBS.pollFirst();
        //$$ if (job == null) return;
        //$$ if (server.getPlayerList().getPlayer(job.player.getUUID()) != job.player
        //$$         || !available(job.player)
        //$$         || !DdsServerNetwork.doesClientSupport(job.player, REQUEST_C2S)
        //$$         || !DdsServerNetwork.doesClientSupportS2C(job.player, RESULT_S2C)) return;
        //$$ long timeout = job.request.nearby ? NEARBY_TIMEOUT : TIMEOUT;
        //$$ if (System.nanoTime() - job.started > timeout) {
        //$$     reply(job.player, job.id, "timeout", null);
        //$$     return;
        //$$ }
        //$$ try {
        //$$     if (job.step()) {
        //$$         replyFullStock(job);
        //$$         reply(job.player, job.id, job.incomplete ? "partial" : "complete", job.totals);
        //$$     }
        //$$     else JOBS.addLast(job);
        //$$ } catch (RuntimeException error) {
        //$$     reply(job.player, job.id, "unavailable", null);
        //$$ }
        //#endif
    }

    //#if MC >= 12111
    //$$ private static final int MAX_JOBS = 8, READS_PER_TICK = 16;
    //$$ private static final int MAX_NEARBY_CONTAINERS = 512;
    //$$ private static final long MIN_INTERVAL = 1_000_000_000L, TIMEOUT = 30_000_000_000L;
    //$$ private static final long NEARBY_TIMEOUT = 60_000_000_000L;
    //$$ private static final ArrayDeque<Job> JOBS = new ArrayDeque<>();
    //$$ private static final Map<ServerGamePacketListenerImpl, Long> LAST = new WeakHashMap<>();
    //$$
    //$$ private static boolean available(ServerPlayer player) {
    //$$     return player != null && player.connection != null && player.isAlive()
    //$$             && !player.isSpectator() && !(player instanceof EntityPlayerMPFake)
    //$$             && DDSRules.schematicInventoryQuery()
    //$$             && mayRead(player);
    //$$ }
    //$$
    //$$ private static boolean mayRead(ServerPlayer player) {
    //$$     // Match the vanilla gamemaster permission across the 26.4 API migration.
    //$$     // 沿用原版管理员权限，适配 26.4 权限 API 迁移。
    //#if MC >= 260400
    //$$     return CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions());
    //#else
    //$$     return Commands.LEVEL_GAMEMASTERS.check(player.permissions());
    //#endif
    //$$ }
    //$$
    //$$ private static void receive(ServerPlayer player, CompoundTag data) {
    //$$     if (!available(player) || !DdsServerNetwork.doesClientSupport(player, REQUEST_C2S)
    //$$             || !DdsServerNetwork.doesClientSupportS2C(player, RESULT_S2C)) return;
    //$$     int id = data.getIntOr("request_id", 0);
    //$$     if (id <= 0) return;
    //$$     long now = System.nanoTime();
    //$$     Long last = LAST.get(player.connection);
    //$$     if (last != null && now - last < MIN_INTERVAL) return;
    //$$     LAST.put(player.connection, now);
    //$$     if (JOBS.size() >= MAX_JOBS || JOBS.stream().anyMatch(job -> job.player == player)) {
    //$$         reply(player, id, "busy", null);
    //$$         return;
    //$$     }
    //$$     try {
    //$$         int locate = data.getIntOr("locate", -1);
    //$$         if (data.size() != 6 || data.getIntOr("schema", 0) != InventoryQueryRequest.SCHEMA
    //$$                 || (locate != 0 && locate != 1))
    //$$             throw new IllegalArgumentException("Invalid schema");
    //$$         InventoryQueryRequest request = InventoryQueryRequest.decode(data.getStringOr("regions", ""),
    //$$                 data.getStringOr("scope", ""), data.getStringOr("items", ""));
    //$$         if (request.nearby && locate != 1) throw new IllegalArgumentException("Nearby queries must locate");
    //$$         Job job = new Job(player, id, request, now, locate == 1);
    //$$         JOBS.addLast(job);
    //$$     } catch (IllegalArgumentException error) {
    //$$         reply(player, id, "invalid", null);
    //$$     }
    //$$ }
    //$$
    //$$ private static void reply(ServerPlayer player, int id, String status, InventoryQueryTotals totals) {
    //$$     CompoundTag result = new CompoundTag();
    //$$     result.putInt("schema", InventoryQueryRequest.SCHEMA);
    //$$     result.putInt("request_id", id);
    //$$     result.putString("status", status);
    //$$     result.putString("counts", totals == null ? "" : totals.counts());
    //$$     result.putString("locations", totals == null ? "" : totals.locations());
    //$$     result.putInt("locations_truncated", totals != null && totals.locationsTruncated() ? 1 : 0);
    //$$     DdsServerNetwork.send(player, RESULT_S2C, result);
    //$$ }
    //$$
    //$$ private static void replyFullStock(Job job) {
    //$$     if (job.fullStock == null || !available(job.player)
    //$$             || !DdsServerNetwork.doesClientSupportS2C(job.player, FULL_STOCK_S2C)) return;
    //$$     String encoded = job.fullStock.encode();
    //$$     if (encoded == null) return;
    //$$     CompoundTag result = new CompoundTag();
    //$$     result.putInt("schema", 1);
    //$$     result.putInt("request_id", job.id);
    //$$     result.putString("items", encoded);
    //$$     DdsServerNetwork.send(job.player, FULL_STOCK_S2C, result);
    //$$ }
    //$$
    //$$ private static final class Job {
    //$$     final ServerPlayer player;
    //$$     final int id;
    //$$     final InventoryQueryRequest request;
    //$$     final long started;
    //$$     final List<ServerLevel> worlds;
    //$$     final Map<Item, Integer> indices = new HashMap<>();
    //$$     final InventoryQueryTotals totals;
    //$$     final InventoryQueryFullStock fullStock;
    //$$     int worldIndex, sourceIndex, nearbyCandidates;
    //$$     final double centerX, centerY, centerZ;
    //$$     long cursor;
    //$$     boolean incomplete, scanComplete;
    //$$     List<MaterialSupplyWorldScan.Source> sources = Collections.emptyList();
    //$$
    //$$     Job(ServerPlayer player, int id, InventoryQueryRequest request, long started, boolean locate) {
    //$$         this.player = player;
    //$$         this.id = id;
    //$$         this.request = request;
    //$$         this.started = started;
    //$$         this.centerX = player.getX();
    //$$         this.centerY = player.getY();
    //$$         this.centerZ = player.getZ();
    //$$         ServerLevel playerLevel = MaterialSupplyInventoryTransfer.levelOf(player);
    //$$         this.worlds = request.nearby
    //$$                 ? playerLevel == null ? Collections.emptyList() : Collections.singletonList(playerLevel)
    //$$                 : MaterialSupplySourceWorlds.forSelection(playerLevel, request.selection);
    //$$         incomplete = request.nearby ? worlds.isEmpty()
    //$$                 : worlds.size() != request.selection.activeDimensions().size();
    //$$         totals = new InventoryQueryTotals(request.items.size(), locate);
    //$$         fullStock = !locate && DdsServerNetwork.doesClientSupportS2C(player, FULL_STOCK_S2C)
    //$$                 ? new InventoryQueryFullStock() : null;
    //$$         for (int i = 0; i < request.items.size(); i++) {
    //$$             Identifier key = Identifier.tryParse(request.items.get(i));
    //$$             Item item = key == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(key);
    //$$             if (item == Items.AIR || indices.put(item, i) != null)
    //$$                 throw new IllegalArgumentException("Unknown or duplicate item");
    //$$         }
    //$$     }
    //$$
    //$$     // Coverage is separate from discovery completion: unloaded chunks are not empty stock.
    //$$     // 扫描完成不代表区块齐全；未加载区块必须标记库存不完整。
    //$$     private void checkCoverage(ServerLevel level) {
    //$$         if (request.nearby) return;
    //$$         String dimension = MaterialSupplyWorldScan.dimensionId(level);
    //$$         for (MaterialSupplyRegion region : request.selection.activeRegions(dimension)) {
    //$$             for (int cx = region.minX >> 4; cx <= region.maxX >> 4; cx++) {
    //$$                 for (int cz = region.minZ >> 4; cz <= region.maxZ >> 4; cz++) {
    //$$                     if (level.getChunkSource().getChunkNow(cx, cz) == null) incomplete = true;
    //$$                 }
    //$$             }
    //$$         }
    //$$     }
    //$$
    //$$     boolean step() {
    //$$         if (worldIndex >= worlds.size()) return true;
    //$$         ServerLevel level = worlds.get(worldIndex);
    //$$         if (sourceIndex >= sources.size()) {
    //$$             if (scanComplete || request.nearby && nearbyCandidates >= MAX_NEARBY_CONTAINERS) {
    //$$                 if (!request.nearby) checkCoverage(level);
    //$$                 if (request.nearby && nearbyCandidates >= MAX_NEARBY_CONTAINERS) incomplete = true;
    //$$                 worldIndex++;
    //$$                 cursor = 0;
    //$$                 scanComplete = false;
    //$$                 sources = Collections.emptyList();
    //$$                 sourceIndex = 0;
    //$$                 return worldIndex >= worlds.size();
    //$$             }
    //$$             if (request.nearby) {
    //$$                 MaterialSupplyWorldScan.Result scan = MaterialSupplyWorldScan.discoverNearby(
    //$$                         level, centerX, centerY, centerZ, cursor);
    //$$                 cursor = scan.nextCursor;
    //$$                 sources = scan.sources;
    //$$                 int remaining = MAX_NEARBY_CONTAINERS - nearbyCandidates;
    //$$                 if (sources.size() > remaining) {
    //$$                     sources = new java.util.ArrayList<>(sources.subList(0, remaining));
    //$$                     incomplete = true;
    //$$                     scanComplete = true;
    //$$                 } else {
    //$$                     scanComplete = scan.status != MaterialSupplyWorldScan.Status.BUDGET_EXHAUSTED;
    //$$                 }
    //$$                 nearbyCandidates += sources.size();
    //$$                 incomplete |= scan.incomplete || scan.status == MaterialSupplyWorldScan.Status.UNSUPPORTED_DIMENSION;
    //$$             } else {
    //$$                 checkCoverage(level);
    //$$                 MaterialSupplyWorldScan.Result scan = MaterialSupplyWorldScan.discover(level, request.selection, cursor);
    //$$                 cursor = scan.nextCursor;
    //$$                 sources = scan.sources;
    //$$                 scanComplete = scan.status != MaterialSupplyWorldScan.Status.BUDGET_EXHAUSTED;
    //$$                 incomplete |= scan.incomplete || scan.status == MaterialSupplyWorldScan.Status.UNSUPPORTED_DIMENSION;
    //$$             }
    //$$             sourceIndex = 0;
    //$$             return false;
    //$$         }
    //$$         long tickStarted = System.nanoTime();
    //$$         for (int n = 0; n < READS_PER_TICK && sourceIndex < sources.size()
    //$$                 && System.nanoTime() - tickStarted < 2_000_000L; n++) {
    //$$             MaterialSupplyWorldScan.Source source = sources.get(sourceIndex++);
    //$$             InventoryQueryStorage.Result result = InventoryQueryStorage.read(player, level, source, request.nearby);
    //$$             if (result.status != InventoryQueryStorage.Status.READ) {
    //$$                 incomplete = true;
    //$$                 continue;
    //$$             }
    //$$             long[] counts = new long[request.items.size()];
    //$$             Map<Item, Long> all = fullStock == null ? null : new HashMap<>();
    //$$             if (!InventoryQueryMaterialCounts.count(result.stacks, indices, counts, all)) {
    //$$                 incomplete = true;
    //$$                 continue;
    //$$             }
    //$$             totals.add(MaterialSupplyWorldScan.dimensionId(level), source.position.x, source.position.y,
    //$$                     source.position.z, counts);
    //$$             if (all != null) {
    //$$                 Map<String, Long> keyed = new HashMap<>();
    //$$                 all.forEach((item, count) -> keyed.put(BuiltInRegistries.ITEM.getKey(item).toString(), count));
    //$$                 fullStock.add(keyed);
    //$$             }
    //$$         }
    //$$         return false;
    //$$     }
    //$$ }
    //#endif
}
