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
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerSimulationSourcePlanner;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerSimulationTicketReconciler;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerSimulationTicketAccess;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
//$$ import it.unimi.dsi.fastutil.objects.ObjectSet;
//$$ import net.minecraft.core.SectionPos;
//$$ import net.minecraft.server.level.ChunkLevel;
//$$ import net.minecraft.server.level.DistanceManager;
//$$ import net.minecraft.server.level.FullChunkStatus;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.level.Ticket;
//$$ import net.minecraft.server.level.TicketType;
//$$ import net.minecraft.world.level.TicketStorage;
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

/** Only the Vanilla simulation source ticket is reconciled, never PORTAL/FORCED. */
//#if MC >= 12105 && MC <= 260401
//$$ @Mixin(DistanceManager.class)
//$$ public abstract class DistanceManagerSimulationMixin implements FakePlayerSimulationTicketAccess {
//$$     @Shadow @Final private Long2ObjectMap<ObjectSet<ServerPlayer>> playersPerChunk;
//$$     @Shadow @Final private TicketStorage ticketStorage;
//$$     @Shadow private int simulationDistance;
//$$     @Unique private final Long2IntOpenHashMap dds$sourceLevels = new Long2IntOpenHashMap();
//$$     @Unique private int dds$simulationDistanceBeforeUpdate;
//$$
//$$     @Unique
//$$     private int dds$desiredLevel(ObjectSet<ServerPlayer> players) {
//$$         java.util.List<FakePlayerSimulationSourcePlanner.Contributor> sources = new java.util.ArrayList<>();
//$$         for (ServerPlayer player : players) {
//$$             boolean fake = player instanceof EntityPlayerMPFake;
//$$             int configured = FakePlayerDistanceProfile.INHERIT;
//$$             if (fake && FakePlayerDistanceFailSafe.controlEnabled()) {
//$$                 FakePlayerDistance.ensureLoaded(FakePlayerDistanceCompat.serverOf(player));
//$$                 configured = FakePlayerDistance.profile(player.getUUID()).simulationDistance();
//$$             }
//$$             sources.add(new FakePlayerSimulationSourcePlanner.Contributor(fake, configured));
//$$         }
//$$         return FakePlayerSimulationSourcePlanner.desiredTicketLevel(
//$$                 ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING),
//$$                 simulationDistance, FakePlayerDistanceFailSafe.controlEnabled(), sources).orElseThrow();
//$$     }
//$$
//$$     /**
//$$      * Vanilla remains authoritative for membership, initial add and final
//$$      * remove. Reconcile the shared ticket after the original operation.
//$$      * Refuse unknown same-type levels rather than erase third-party tickets.
//$$      */
//$$     @Override
//$$     public void dds$refreshSimulationSource(long chunk) {
//#if MC >= 260400
//$$         if (!FakePlayerDistanceCompat.supportedVersion()) return;
//#endif
//$$         try {
//$$         ObjectSet<ServerPlayer> players = playersPerChunk.get(chunk);
//$$         boolean occupied = players != null && !players.isEmpty();
//$$         int baseline = Math.max(0, ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING) - simulationDistance);
//$$         int recorded = dds$sourceLevels.containsKey(chunk)
//$$                 ? dds$sourceLevels.get(chunk) : FakePlayerSimulationTicketReconciler.NO_LEVEL;
//$$         // Do not intercept ordinary Vanilla PLAYER_SIMULATION tickets when
//$$         // the feature is disabled and CDA has no contribution to retire.
//$$         if (!FakePlayerDistanceFailSafe.isFaulted()
//$$                 && !DDSRules.fakePlayerChunkDistanceControl()
//$$                 && recorded == FakePlayerSimulationTicketReconciler.NO_LEVEL) return;
//$$         int desired = occupied && FakePlayerDistanceFailSafe.controlEnabled()
//$$                 ? dds$desiredLevel(players) : baseline;
//$$         // Even with the rule ON, normal real players and inheriting fakes
//$$         // require no reconciliation or ledger entry at the native baseline.
//$$         if (!FakePlayerDistanceFailSafe.isFaulted()
//$$                 && recorded == FakePlayerSimulationTicketReconciler.NO_LEVEL
//$$                 && desired == baseline) return;
//$$         java.util.List<Integer> levels = new java.util.ArrayList<>();
//$$         for (Ticket ticket : ticketStorage.getTickets(chunk)) {
//$$             if (ticket.getType() == TicketType.PLAYER_SIMULATION)
//$$                 levels.add(ticket.getTicketLevel());
//$$         }
//$$         // An interrupted previous reconciliation may have removed the
//$$         // Vanilla baseline before it could add its replacement. During
//$$         // fault recovery only, restore the baseline for occupied sources.
//$$         // Never remove unknown foreign levels to force that baseline.
//$$         if (occupied && FakePlayerDistanceFailSafe.isFaulted() && !levels.contains(baseline)) {
//$$             ticketStorage.addTicket(chunk, new Ticket(TicketType.PLAYER_SIMULATION, baseline));
//$$             levels.add(baseline);
//$$         }
//$$
//$$         FakePlayerSimulationTicketReconciler.Decision decision =
//$$                 FakePlayerSimulationTicketReconciler.reconcile(occupied, baseline,
//$$                         desired, recorded, levels);
//$$         if (decision.blockedByUnknown() && FakePlayerDistanceFailSafe.status()
//$$                 == FakePlayerDistanceFailSafe.Status.RECOVERING)
//$$             throw new IllegalStateException("Cannot safely restore shared simulation Ticket at chunk " + chunk);
//$$         for (int level : decision.levelsToRemove())
//$$             ticketStorage.removeTicket(chunk, new Ticket(TicketType.PLAYER_SIMULATION, level));
//$$         if (decision.levelToAdd() != FakePlayerSimulationTicketReconciler.NO_LEVEL)
//$$             ticketStorage.addTicket(chunk,
//$$                     new Ticket(TicketType.PLAYER_SIMULATION, decision.levelToAdd()));
//$$
//$$         // Even when foreign levels are present, release our managed level
//$$         // and clear the ledger when the source no longer has a player.
//$$         // Once Vanilla's level is restored there is nothing left to own.
//$$         // Drop the ledger so Rule OFF resumes a pure Vanilla fast path.
//$$         if (decision.nextRecordedLevel() == FakePlayerSimulationTicketReconciler.NO_LEVEL
//$$                 || (decision.nextRecordedLevel() == baseline
//$$                     && !FakePlayerDistanceFailSafe.isFaulted()))
//$$             dds$sourceLevels.remove(chunk);
//$$         else
//$$             dds$sourceLevels.put(chunk, decision.nextRecordedLevel());
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("simulation-source", error);
//$$         }
//$$     }
//$$
//$$     @Override
//$$     public void dds$refreshAllSimulationSources() {
//$$         // Include recorded but now empty source chunks: a failed departure
//$$         // must not leave an orphaned custom PLAYER_SIMULATION ticket.
//$$         it.unimi.dsi.fastutil.longs.LongOpenHashSet sources =
//$$                 new it.unimi.dsi.fastutil.longs.LongOpenHashSet(playersPerChunk.keySet());
//$$         sources.addAll(dds$sourceLevels.keySet());
//$$         for (long chunk : sources) dds$refreshSimulationSource(chunk);
//$$     }
//$$
//$$     @Inject(method = "addPlayer(Lnet/minecraft/core/SectionPos;Lnet/minecraft/server/level/ServerPlayer;)V",
//$$             at = @At("TAIL"))
//$$     private void dds$afterSimulationPlayerAdded(SectionPos pos, ServerPlayer player, CallbackInfo ci) {
//$$         dds$refreshSimulationSource(FakePlayerDistanceCompat.chunkKey(pos.chunk()));
//$$     }
//$$
//$$     @Inject(method = "removePlayer(Lnet/minecraft/core/SectionPos;Lnet/minecraft/server/level/ServerPlayer;)V",
//$$             at = @At("TAIL"))
//$$     private void dds$afterSimulationPlayerRemoved(SectionPos pos, ServerPlayer player, CallbackInfo ci) {
//$$         dds$refreshSimulationSource(FakePlayerDistanceCompat.chunkKey(pos.chunk()));
//$$     }
//$$
//$$     /**
//$$      * Vanilla replaceTicketLevelOfType rewrites all PLAYER_SIMULATION levels
//$$      * before this callback. Rebase the known levels then reapply overrides.
//$$      */
//$$     @Inject(method = "updateSimulationDistance(I)V", at = @At("HEAD"))
//$$     private void dds$beforeNativeSimulationDistanceChanged(int distance, CallbackInfo ci) {
//$$         dds$simulationDistanceBeforeUpdate = simulationDistance;
//$$     }
//$$
//$$     @Inject(method = "updateSimulationDistance(I)V", at = @At("TAIL"))
//$$     private void dds$afterNativeSimulationDistanceChanged(int distance, CallbackInfo ci) {
//$$         // Native replaceTicketLevelOfType is a no-op for identical distances.
//$$         // Rebasing on that path would misclassify our still-live custom ticket.
//$$         if (dds$simulationDistanceBeforeUpdate == simulationDistance) return;
//$$         int baseline = Math.max(0, ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING) - simulationDistance);
//$$         for (long chunk : playersPerChunk.keySet()) {
//$$             if (dds$sourceLevels.containsKey(chunk))
//$$                 dds$sourceLevels.put(chunk, baseline);
//$$         }
//$$         dds$refreshAllSimulationSources();
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceSimulation")
public abstract class DistanceManagerSimulationMixin {}
//#endif
