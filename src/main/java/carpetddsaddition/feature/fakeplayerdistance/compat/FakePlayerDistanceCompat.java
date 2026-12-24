/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceCapabilities;
import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;
//#if MC >= 12104
//$$ import net.minecraft.world.level.ChunkPos;
//#endif

//#if MC < 11601
import net.minecraft.world.level.dimension.DimensionType;
//#endif

//#if MC >= 12104 && MC <= 260401
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import carpetddsaddition.mixin.feature.fakeplayerdistance.ServerChunkCacheAccessor;
//$$ import net.minecraft.server.level.ChunkMap;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerSimulationTicketAccess;
//#endif
//#if MC >= 12105
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceTrackingAccess;
//#endif

/**
 * Narrow Vanilla refresh bridge. Native hooks are source-ported on 1.21.5+
 * but only runtime-accepted versions advertise native contributions.
 * 已移植源码不等于通过实机验收，旧版本暂不挂接原生票据。
 */
public final class FakePlayerDistanceCompat {
    private FakePlayerDistanceCompat() {}

    /** Current release boundary; earlier adapters are intentionally inactive. */
    public static boolean supportedVersion() {
        //#if MC >= 12111 && MC <= 260401
        //$$ return true;
        //#else
        return false;
        //#endif
    }

    /** Avoid world-storage access before the Overworld is constructed. */
    public static boolean isOverworldReady(MinecraftServer server) {
        if (server == null) return false;
        //#if MC >= 11601
        //$$ return server.overworld() != null;
        //#else
        return server.getLevel(DimensionType.OVERWORLD) != null;
        //#endif
    }

    /** Version-gated report; does not mistake tracking for PLAYER_LOADING. */
    public static FakePlayerDistanceCapabilities capabilities() {
        //#if MC >= 260400
        //#if MC >= 260401
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(260401);
        //#else
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(260400);
        //#endif
        //#elseif MC >= 260300
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(260300);
        //#elseif MC >= 260200
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(260200);
        //#elseif MC >= 260102
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(260102);
        //#elseif MC >= 12111
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(12111);
        //#elseif MC >= 12110
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(12110);
        //#elseif MC >= 12109
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(12109);
        //#elseif MC >= 12108
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(12108);
        //#elseif MC >= 12105
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(12105);
        //#elseif MC >= 12104
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(12104);
        //#elseif MC >= 11802
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(11802);
        //#elseif MC >= 11601
        //$$ return FakePlayerDistanceCapabilities.forMinecraft(11601);
        //#else
        return FakePlayerDistanceCapabilities.forMinecraft(11404);
        //#endif
    }

    /**
     * ServerPlayer's server-level accessor differs by Minecraft generation.
     * Matched to the existing, build-verified DirectDropPlayerCompat boundary:
     * 1.14.4–1.19.4 getLevel; 1.20.x–1.21.5 serverLevel;
     * 1.21.8+ level. Do not call ServerPlayer.getServer().
     */
    public static ServerLevel levelOf(ServerPlayer player) {
        //#if MC >= 12106
        //$$ return player.level();
        //#elseif MC >= 12000
        //$$ return player.serverLevel();
        //#else
        return player.getLevel();
        //#endif
    }

    public static MinecraftServer serverOf(ServerPlayer player) {
        return levelOf(player).getServer();
    }

    /** Native ChunkPos accessor layout differs between 1.21.5–1.21.11 and 26.x. */
    //#if MC >= 12104
    //$$ public static long chunkKey(ChunkPos pos) {
    //#if MC >= 260102
    //$$     return pos.pack();
    //#else
    //$$     return pos.toLong();
    //#endif
    //$$ }
    //$$ public static int chunkX(ChunkPos pos) {
    //#if MC >= 260102
    //$$     return pos.x();
    //#else
    //$$     return pos.x;
    //#endif
    //$$ }
    //$$ public static int chunkZ(ChunkPos pos) {
    //#if MC >= 260102
    //$$     return pos.z();
    //#else
    //$$     return pos.z;
    //#endif
    //$$ }
    //#endif

    /** Read the native per-world player loading baseline without loading any chunk.
     * 只读当前维度原生加载图基准，不触发区块加载。 */
    public static int nativeLoadingBaseline(ServerPlayer player) {
        //#if MC >= 12111 && MC <= 260401
        //$$ ChunkMap map = ((ServerChunkCacheAccessor) levelOf(player).getChunkSource()).dds$getChunkMap();
        //$$ return ((FakePlayerLoadingGraphAccess) map.getDistanceManager()).dds$playerBaseThreshold();
        //#else
        return -1;
        //#endif
    }

    /** Immediate source reweighting following a UUID profile update. */
    public static void refresh(MinecraftServer server, UUID playerId) {
        if (!supportedVersion()) return;
        //#if MC >= 12104 && MC <= 260401
        //$$ if (server == null || playerId == null) return;
        //$$ ServerPlayer player = server.getPlayerList().getPlayer(playerId);
        //$$ if (!(player instanceof EntityPlayerMPFake)) return;
        //$$ ServerLevel level = levelOf(player);
        //$$ ChunkMap map = ((ServerChunkCacheAccessor) level.getChunkSource()).dds$getChunkMap();
        //#if MC >= 12105
        //$$ ((FakePlayerDistanceTrackingAccess) map).dds$refreshTrackedDistance(player);
        //#endif
        //$$ long source = chunkKey(player.chunkPosition());
        //$$ ((FakePlayerLoadingGraphAccess) map.getDistanceManager()).dds$refreshSource(source);
        //$$ ((FakePlayerSimulationTicketAccess) map.getDistanceManager()).dds$refreshSimulationSource(source);
        //#endif
    }

    public static void refreshAll(MinecraftServer server) {
        if (!supportedVersion()) return;
        //#if MC >= 12104 && MC <= 260401
        //$$ if (server == null) return;
        //$$ for (ServerPlayer player : server.getPlayerList().getPlayers()) {
        //$$     if (!(player instanceof EntityPlayerMPFake)) continue;
        //$$     try { refresh(server, player.getUUID()); }
        //$$     catch (RuntimeException error) {
        //$$         FakePlayerDistanceFailSafe.onFailure("rule-refresh", error);
        //$$         return;
        //$$     }
        //$$ }
        //#endif
    }

    /** Best-effort Vanilla graph rollback after a latched failure. */
    public static void restoreVanilla(MinecraftServer server) {
        if (!supportedVersion()) return;
        //#if MC >= 12104 && MC <= 260401
        //$$ java.util.List<RuntimeException> failures = new java.util.ArrayList<>();
        //$$ for (ServerLevel level : server.getAllLevels()) {
        //$$     try {
        //$$         ChunkMap map = ((ServerChunkCacheAccessor) level.getChunkSource()).dds$getChunkMap();
        //$$         try {
        //$$             ((FakePlayerLoadingGraphAccess) map.getDistanceManager()).dds$refreshAllSources();
        //$$         } catch (RuntimeException failure) { failures.add(failure); }
        //$$         try {
        //$$             ((FakePlayerSimulationTicketAccess) map.getDistanceManager()).dds$refreshAllSimulationSources();
        //$$         } catch (RuntimeException failure) { failures.add(failure); }
        //$$     } catch (RuntimeException failure) { failures.add(failure); }
        //$$ }
        //#if MC >= 12105
        //$$ for (ServerPlayer player : server.getPlayerList().getPlayers()) {
        //$$     if (!(player instanceof EntityPlayerMPFake)) continue;
        //$$     try {
        //$$         ChunkMap map = ((ServerChunkCacheAccessor) levelOf(player).getChunkSource()).dds$getChunkMap();
        //$$         ((FakePlayerDistanceTrackingAccess) map).dds$refreshTrackedDistance(player);
        //$$     } catch (RuntimeException failure) { failures.add(failure); }
        //$$ }
        //#endif
        //$$ if (!failures.isEmpty()) {
        //$$     RuntimeException first = failures.get(0);
        //$$     for (int i = 1; i < failures.size(); i++) first.addSuppressed(failures.get(i));
        //$$     throw first;
        //$$ }
        //#endif
    }
}