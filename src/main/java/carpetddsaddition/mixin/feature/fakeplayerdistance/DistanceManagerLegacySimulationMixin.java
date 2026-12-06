package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12104 && MC < 12105
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLegacySimulationGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLegacySimulationOwnerAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerSimulationTicketAccess;
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
//$$ import it.unimi.dsi.fastutil.objects.ObjectSet;
//$$ import net.minecraft.core.SectionPos;
//$$ import net.minecraft.server.level.DistanceManager;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.level.TickingTracker;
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

/** Legacy Simulation reconciles the native TickingTracker PLAYER source. */
//#if MC >= 12104 && MC < 12105
//$$ @Mixin(DistanceManager.class)
//$$ public abstract class DistanceManagerLegacySimulationMixin
//$$         implements FakePlayerSimulationTicketAccess, FakePlayerLegacySimulationOwnerAccess {
//$$     @Shadow @Final private Long2ObjectMap<ObjectSet<ServerPlayer>> playersPerChunk;
//$$     @Shadow @Final private TickingTracker tickingTicketsTracker;
//$$     @Shadow private int simulationDistance;
//$$     @Unique private int dds$previousSimulationDistance;
//$$
//$$     @Inject(method = "<init>", at = @At("TAIL"))
//$$     private void dds$bindSimulationGraph(CallbackInfo ci) {
//$$         ((FakePlayerLegacySimulationGraphAccess) tickingTicketsTracker).dds$bindOwner(this);
//$$     }
//$$
//$$     @Override public Long2ObjectMap<ObjectSet<ServerPlayer>> dds$playersPerChunk() { return playersPerChunk; }
//$$     @Override public int dds$serverSimulationDistance() { return simulationDistance; }
//$$
//$$     @Override
//$$     public void dds$refreshSimulationSource(long chunk) {
//$$         ((FakePlayerLegacySimulationGraphAccess) tickingTicketsTracker).dds$refreshSource(chunk);
//$$     }
//$$
//$$     @Override
//$$     public void dds$refreshAllSimulationSources() {
//$$         ((FakePlayerLegacySimulationGraphAccess) tickingTicketsTracker).dds$refreshAllSources();
//$$     }
//$$
//$$     @Inject(method = "addPlayer(Lnet/minecraft/core/SectionPos;Lnet/minecraft/server/level/ServerPlayer;)V",
//$$             at = @At("TAIL"))
//$$     private void dds$onPlayerAdded(SectionPos pos, ServerPlayer player, CallbackInfo ci) {
//$$         dds$refreshSimulationSource(FakePlayerDistanceCompat.chunkKey(pos.chunk()));
//$$     }
//$$
//$$     @Inject(method = "removePlayer(Lnet/minecraft/core/SectionPos;Lnet/minecraft/server/level/ServerPlayer;)V",
//$$             at = @At("TAIL"))
//$$     private void dds$onPlayerRemoved(SectionPos pos, ServerPlayer player, CallbackInfo ci) {
//$$         dds$refreshSimulationSource(FakePlayerDistanceCompat.chunkKey(pos.chunk()));
//$$     }
//$$
//$$     @Inject(method = "updateSimulationDistance(I)V", at = @At("HEAD"))
//$$     private void dds$beforeSimulationDistanceChanged(int distance, CallbackInfo ci) {
//$$         dds$previousSimulationDistance = simulationDistance;
//$$         if (distance != simulationDistance)
//$$             ((FakePlayerLegacySimulationGraphAccess) tickingTicketsTracker).dds$restoreManagedSources();
//$$     }
//$$
//$$     @Inject(method = "updateSimulationDistance(I)V", at = @At("TAIL"))
//$$     private void dds$onSimulationDistanceChanged(int distance, CallbackInfo ci) {
//$$         if (dds$previousSimulationDistance != simulationDistance)
//$$             dds$refreshAllSimulationSources();
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerLegacySimulationManager")
public abstract class DistanceManagerLegacySimulationMixin {}
//#endif
