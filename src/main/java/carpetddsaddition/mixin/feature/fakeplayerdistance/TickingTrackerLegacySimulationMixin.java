package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12104 && MC < 12105
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistance;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerSimulationSourcePlanner;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLegacySimulationGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLegacySimulationOwnerAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerSimulationTicketReconciler;
//$$ import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
//$$ import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
//$$ import net.minecraft.server.level.ChunkLevel;
//$$ import net.minecraft.server.level.FullChunkStatus;
//$$ import net.minecraft.world.level.ChunkPos;
//$$ import it.unimi.dsi.fastutil.objects.ObjectSet;
//$$ import java.util.ArrayList;
//$$ import java.util.List;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.level.Ticket;
//$$ import net.minecraft.server.level.TicketType;
//$$ import net.minecraft.server.level.TickingTracker;
//$$ import net.minecraft.util.SortedArraySet;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.Unique;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/** Reconciles native simulation PLAYER tickets only; loading and foreign ticket keys stay untouched. */
//#if MC >= 12104 && MC < 12105
//$$ @Mixin(TickingTracker.class)
//$$ public abstract class TickingTrackerLegacySimulationMixin implements FakePlayerLegacySimulationGraphAccess {
//$$     @Shadow @Final private Long2ObjectOpenHashMap<SortedArraySet<Ticket<?>>> tickets;
//$$     @Unique private FakePlayerLegacySimulationOwnerAccess dds$owner;
//$$     @Unique private final Long2IntOpenHashMap dds$managedLevels = new Long2IntOpenHashMap();
//$$
//$$     @Override public void dds$bindOwner(FakePlayerLegacySimulationOwnerAccess owner) { dds$owner = owner; }
//$$     @Override public void dds$refreshSource(long chunk) {
//$$         dds$reconcile(chunk, FakePlayerDistanceFailSafe.controlEnabled());
//$$     }
//$$     @Override public void dds$refreshAllSources() {
//$$         if (dds$owner == null) return;
//$$         LongOpenHashSet sources = new LongOpenHashSet(dds$owner.dds$playersPerChunk().keySet());
//$$         sources.addAll(dds$managedLevels.keySet());
//$$         for (long chunk : sources) dds$refreshSource(chunk);
//$$     }
//$$     @Override public void dds$restoreManagedSources() {
//$$         // Restore old levels before Vanilla replaces the global PLAYER level.
//$$         // 原版替换全局模拟等级前，先归还已管理的票据。
//$$         for (long chunk : dds$managedLevels.keySet().toLongArray()) dds$reconcile(chunk, false);
//$$     }
//$$
//$$     @Unique
//$$     private void dds$reconcile(long chunk, boolean enabled) {
//$$         if (dds$owner == null) return;
//$$         int none = FakePlayerSimulationTicketReconciler.NO_LEVEL;
//$$         int recorded = dds$managedLevels.getOrDefault(chunk, none);
//$$         if (!enabled && recorded == none) return;
//$$         try {
//$$             ObjectSet<ServerPlayer> players = dds$owner.dds$playersPerChunk().get(chunk);
//$$             boolean occupied = players != null && !players.isEmpty();
//$$             int radius = dds$owner.dds$serverSimulationDistance();
//$$             int entityLevel = ChunkLevel.byStatus(FullChunkStatus.ENTITY_TICKING);
//$$             int baseline = FakePlayerSimulationSourcePlanner.ticketLevel(entityLevel, radius);
//$$             int desired = baseline;
//$$             if (occupied && enabled) {
//$$                 List<FakePlayerSimulationSourcePlanner.Contributor> sources = new ArrayList<>(players.size());
//$$                 for (ServerPlayer player : players) {
//$$                     boolean fake = player instanceof EntityPlayerMPFake;
//$$                     int override = FakePlayerDistanceProfile.INHERIT;
//$$                     if (fake) {
//$$                         FakePlayerDistance.ensureLoaded(FakePlayerDistanceCompat.serverOf(player));
//$$                         override = FakePlayerDistance.profile(player.getUUID()).simulationDistance();
//$$                     }
//$$                     sources.add(new FakePlayerSimulationSourcePlanner.Contributor(fake, override));
//$$                 }
//$$                 desired = FakePlayerSimulationSourcePlanner.desiredTicketLevel(entityLevel, radius, true, sources)
//$$                         .orElse(baseline);
//$$             }
//$$             if (recorded == none && (!occupied || desired == baseline)) return;
//$$             ChunkPos pos = new ChunkPos(chunk);
//$$             List<Integer> levels = new ArrayList<>();
//$$             SortedArraySet<Ticket<?>> at = tickets.get(chunk);
//$$             if (at != null) for (Ticket<?> ticket : at) {
//$$                 if (ticket.getType() == TicketType.PLAYER
//$$                         && pos.equals(((LegacySimulationTicketKeyAccessor) (Object) ticket).dds$getKey()))
//$$                     levels.add(ticket.getTicketLevel());
//$$             }
//$$             FakePlayerSimulationTicketReconciler.Decision decision = FakePlayerSimulationTicketReconciler.reconcile(
//$$                     occupied, baseline, desired, recorded, levels);
//$$             if (decision.blockedByUnknown())
//$$                 throw new IllegalStateException("Cannot attribute legacy simulation PLAYER source at " + pos);
//$$             TickingTracker tracker = (TickingTracker) (Object) this;
//$$             // Native add/remove updates and source reads must use the same ticket level.
//$$             // 使用原生增删路径，使传播队列与来源等级一致。
//$$             // Record the in-flight level before mutation so a partial failure can restore the baseline.
//$$             // 先登记变更中的等级，避免异常发生在移除和新增之间时无法恢复。
//$$             if (occupied && recorded == none) dds$managedLevels.put(chunk, baseline);
//$$             for (int level : decision.levelsToRemove())
//$$                 tracker.removeTicket(TicketType.PLAYER, pos, level, pos);
//$$             if (decision.levelToAdd() != none) {
//$$                 dds$managedLevels.put(chunk, decision.levelToAdd());
//$$                 tracker.addTicket(TicketType.PLAYER, pos, decision.levelToAdd(), pos);
//$$             }
//$$             if (decision.nextRecordedLevel() == none || decision.nextRecordedLevel() == baseline)
//$$                 dds$managedLevels.remove(chunk);
//$$             else dds$managedLevels.put(chunk, decision.nextRecordedLevel());
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("legacy-simulation-reconcile", error);
//$$         }
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerLegacySimulationTracker")
public abstract class TickingTrackerLegacySimulationMixin {}
//#endif
