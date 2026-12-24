/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12105 && MC <= 260401
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistance;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceCoverage;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphLevels;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingTrackerAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerTicketMutationAccess;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
//$$ import it.unimi.dsi.fastutil.objects.ObjectSet;
//$$ import net.minecraft.core.SectionPos;
//$$ import net.minecraft.server.level.DistanceManager;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.world.level.TicketStorage;
//$$ import net.minecraft.server.level.TicketType;
//$$ import net.minecraft.server.level.Ticket;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.Unique;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/**
 * 26.2 source graph integration: Vanilla still owns all PLAYER_LOADING tickets.
 * Only the existing player ticket tracker is refreshed, never natural spawning.
 */
//#if MC >= 12105 && MC <= 260401
//$$ @Mixin(DistanceManager.class)
//$$ public abstract class DistanceManagerLoadingMixin implements FakePlayerLoadingGraphAccess {
//$$     @Shadow @Final private Long2ObjectMap<ObjectSet<ServerPlayer>> playersPerChunk;
//$$     @Shadow @Final private TicketStorage ticketStorage;
//$$     @Unique private FakePlayerLoadingTrackerAccess dds$loadingTracker;
//$$ //
//$$     @Override
//$$     public void dds$bindLoadingTracker(FakePlayerLoadingTrackerAccess tracker) {
//$$         dds$loadingTracker = tracker;
//$$     }
//$$ //
//$$     @Override
//$$     public int dds$vanillaSourceLevel(long sourceChunk) {
//$$         ObjectSet<ServerPlayer> players = playersPerChunk.get(sourceChunk);
//$$         if (players == null || players.isEmpty()) return Integer.MAX_VALUE;
//$$         int graphThreshold = dds$playerGraphThreshold();
//$$         int baseline = dds$playerBaseThreshold();
//$$         if (graphThreshold < 0 || baseline < 0) return 0;
//$$         return FakePlayerDistanceCoverage.offsetForNativeTicketGraph(graphThreshold, baseline);
//$$     }
//$$ //
//$$     @Override
//$$     public int dds$sourceLevel(long sourceChunk) {
//$$         try {
//$$         if (FakePlayerDistanceFailSafe.isFaulted()) return dds$vanillaSourceLevel(sourceChunk);
//$$         ObjectSet<ServerPlayer> players = playersPerChunk.get(sourceChunk);
//$$         if (players == null || players.isEmpty()) return Integer.MAX_VALUE;
//$$         if (!FakePlayerDistanceFailSafe.controlEnabled()) return dds$vanillaSourceLevel(sourceChunk);
//$$         int graphThreshold = dds$playerGraphThreshold();
//$$         int baseline = dds$playerBaseThreshold();
//$$         if (graphThreshold <= 0 || baseline < 0) return dds$vanillaSourceLevel(sourceChunk);
//$$         int result = Integer.MAX_VALUE;
//$$         for (ServerPlayer player : players) {
//$$             int requested = baseline;
//$$             if (player instanceof EntityPlayerMPFake) {
//$$                 FakePlayerDistance.ensureLoaded(FakePlayerDistanceCompat.serverOf(player));
//$$                 FakePlayerDistanceProfile profile = FakePlayerDistance.profile(player.getUUID());
//$$                 if (profile.hasLoadingOverride()) {
//$$                     int serverView = FakePlayerDistanceCompat.serverOf(player)
//$$                             .getPlayerList().getViewDistance();
//$$                     requested = Math.min(serverView, profile.loadingDistance());
//$$                 }
//$$             }
//$$             result = Math.min(result,
//$$                     FakePlayerDistanceCoverage.offsetForNativeTicketGraph(graphThreshold, requested));
//$$             if (result == 0) return 0;
//$$         }
//$$         return result;
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("loading-source", error);
//$$             // Let the outer ModifyReturnValue hook retain Vanilla's original source level.
//$$             throw error;
//$$         }
//$$     }
//$$ //
//$$     @Override
//$$     public boolean dds$hasPlayerLoadingTicket(long chunk) {
//$$         return ticketStorage.getTickets(chunk).stream()
//$$                 .anyMatch(ticket -> ticket.getType() == TicketType.PLAYER_LOADING);
//$$     }
//$$ //
//$$ @Override
//$$ public String dds$nativeTicketSnapshot(long chunk) {
//$$     java.util.List<Ticket> tickets = ticketStorage.getTickets(chunk);
//$$     StringBuilder snapshot = new StringBuilder();
//$$     for (int i = 0; i < Math.min(12, tickets.size()); i++) {
//$$         if (i > 0) snapshot.append(" | ");
//$$         snapshot.append(tickets.get(i));
//$$     }
//$$     if (tickets.size() > 12) snapshot.append(" | +").append(tickets.size() - 12);
//$$     return snapshot.toString();
//$$ }
//$$ //
//$$     @Override
//$$     public int dds$playerGraphLevel(long chunk) {
//$$         return dds$loadingTracker == null ? -1
//$$                 : ((FakePlayerLoadingGraphLevels) dds$loadingTracker).dds$graphLevel(chunk);
//$$     }
//$$ //
//$$     @Override
//$$     public int dds$playerGraphThreshold() {
//$$         return dds$loadingTracker == null ? -1 : dds$loadingTracker.dds$viewThreshold();
//$$     }
//$$ //
//$$     @Override
//$$     public int dds$playerBaseThreshold() {
//$$         return dds$loadingTracker == null ? -1 : dds$loadingTracker.dds$baseViewThreshold();
//$$     }
//$$ //
//$$     @Override
//$$     public int dds$playerQueueLevel(long chunk) {
//$$         return dds$loadingTracker == null ? -1 : dds$loadingTracker.dds$queueLevel(chunk);
//$$     }
//$$ //
//$$     @Override
//$$     public boolean dds$playerPendingLevelUpdate(long chunk) {
//$$         return dds$loadingTracker != null && dds$loadingTracker.dds$hasPendingUpdate(chunk);
//$$     }
//$$ //
//$$     @Override
//$$     public String dds$lastPlayerTicketMutation(long chunk) {
//$$         return ((FakePlayerTicketMutationAccess) ticketStorage).dds$lastPlayerTicketMutation(chunk);
//$$     }
//$$ //
//$$     @Override
//$$     public String dds$playerTicketMutationHistory(long chunk) {
//$$         return ((FakePlayerTicketMutationAccess) ticketStorage).dds$playerTicketMutationHistory(chunk);
//$$     }
//$$ //
//$$     /** Only explicit online fake overrides can enlarge the working graph. */
//$$     @Unique
//$$     private int dds$desiredThreshold() {
//$$         int result = dds$playerBaseThreshold();
//$$         if (!FakePlayerDistanceFailSafe.controlEnabled() || result < 0) return result;
//$$         for (ObjectSet<ServerPlayer> players : playersPerChunk.values()) {
//$$             for (ServerPlayer player : players) {
//$$                 if (!(player instanceof EntityPlayerMPFake)) continue;
//$$                 FakePlayerDistance.ensureLoaded(FakePlayerDistanceCompat.serverOf(player));
//$$                 FakePlayerDistanceProfile profile = FakePlayerDistance.profile(player.getUUID());
//$$                 if (!profile.hasLoadingOverride()) continue;
//$$                 int serverView = FakePlayerDistanceCompat.serverOf(player)
//$$                         .getPlayerList().getViewDistance();
//$$                 result = FakePlayerDistanceCoverage.expandedGraphThreshold(
//$$                         result, serverView, profile.loadingDistance());
//$$             }
//$$         }
//$$         return result;
//$$     }
//$$ //
//$$     @Unique
//$$     private void dds$refreshOccupiedSources() {
//$$         for (long chunk : playersPerChunk.keySet()) {
//$$             dds$loadingTracker.dds$refreshSource(chunk, dds$sourceLevel(chunk));
//$$         }
//$$     }
//$$ //
//$$     @Override
//$$     public void dds$refreshSource(long sourceChunk) {
//#if MC >= 260400
//$$         if (!FakePlayerDistanceCompat.supportedVersion()) return;
//#endif
//$$         if (dds$loadingTracker == null) return;
//$$         try {
//$$             if (dds$loadingTracker.dds$setEffectiveThreshold(dds$desiredThreshold())) {
//$$                 dds$refreshOccupiedSources();
//$$             } else {
//$$                 dds$loadingTracker.dds$refreshSource(sourceChunk, dds$sourceLevel(sourceChunk));
//$$             }
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("loading-refresh", error);
//$$         }
//$$     }
//$$ //
//$$     @Override
//$$     public void dds$refreshAllSources() {
//#if MC >= 260400
//$$         if (!FakePlayerDistanceCompat.supportedVersion()) return;
//#endif
//$$         if (dds$loadingTracker == null) {
//$$             if (FakePlayerDistanceFailSafe.status() == FakePlayerDistanceFailSafe.Status.RECOVERING)
//$$                 throw new IllegalStateException("Cannot restore player loading graph: Vanilla tracker is not bound");
//$$             return;
//$$         }
//$$         try {
//$$             dds$loadingTracker.dds$setEffectiveThreshold(dds$desiredThreshold());
//$$             dds$refreshOccupiedSources();
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("loading-refresh-all", error);
//$$         }
//$$     }
//$$ //
//$$     @Inject(method = "addPlayer(Lnet/minecraft/core/SectionPos;Lnet/minecraft/server/level/ServerPlayer;)V",
//$$             at = @At("TAIL"))
//$$     private void dds$addedPlayer(SectionPos position, ServerPlayer player, CallbackInfo ci) {
//$$         if (FakePlayerDistanceFailSafe.controlEnabled()) dds$refreshSource(FakePlayerDistanceCompat.chunkKey(position.chunk()));
//$$     }
//$$ //
//$$     @Inject(method = "removePlayer(Lnet/minecraft/core/SectionPos;Lnet/minecraft/server/level/ServerPlayer;)V",
//$$             at = @At("TAIL"))
//$$     private void dds$removedPlayer(SectionPos position, ServerPlayer player, CallbackInfo ci) {
//$$         if (FakePlayerDistanceFailSafe.controlEnabled()) dds$refreshSource(FakePlayerDistanceCompat.chunkKey(position.chunk()));
//$$     }
//$$ //
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceManagerLoading")
public abstract class DistanceManagerLoadingMixin {}
//#endif
