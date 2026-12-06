/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12104 && MC < 12105
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingTrackerAccess;
//$$ import net.minecraft.server.level.ChunkTracker;
//$$ import net.minecraft.server.level.DistanceManager;
//$$ import it.unimi.dsi.fastutil.longs.Long2IntMap;
//$$ import it.unimi.dsi.fastutil.longs.LongSet;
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

/** 1.21.4 PlayerTicketTracker bridge; its owner is bound by DistanceManager after construction. */
/** 1.21.4 PlayerTicketTracker 适配；由 DistanceManager 在构造完成后绑定所属对象。 */
//#if MC >= 12104 && MC < 12105
//$$ @Mixin(targets = "net.minecraft.server.level.DistanceManager$PlayerTicketTracker")
//$$ public abstract class PlayerTicketTrackerLegacyLoadingMixin implements FakePlayerLoadingTrackerAccess {
//$$    @Unique private DistanceManager dds$owner;
//$$     @Shadow private int viewDistance;
//$$     @Shadow @Final private Long2IntMap queueLevels;
//$$     @Shadow @Final private LongSet toUpdate;
//$$     @Shadow public abstract void updateViewDistance(int distance);
//$$     @Unique private int dds$baseViewDistance;
//$$     @Unique private boolean dds$internalUpdate;
//$$
//$$     @Inject(method = "<init>", at = @At("TAIL"))
//$$     private void dds$attach(DistanceManager owner, int maxDistance, CallbackInfo ci) {
//$$         dds$owner = owner;
//$$         dds$baseViewDistance = viewDistance;
//$$         ((FakePlayerLoadingGraphAccess) dds$owner).dds$bindLoadingTracker(this);
//$$     }
//$$
//$$     @Override public int dds$viewThreshold() { return viewDistance; }
//$$     @Override public int dds$baseViewThreshold() { return dds$baseViewDistance; }
//$$     @Override public int dds$queueLevel(long chunk) { return queueLevels.get(chunk); }
//$$     @Override public boolean dds$hasPendingUpdate(long chunk) { return toUpdate.contains(chunk); }
//$$
//$$     @Override
//$$     public boolean dds$setEffectiveThreshold(int threshold) {
//$$         if (viewDistance == threshold) return false;
//$$         dds$internalUpdate = true;
//$$         try { updateViewDistance(threshold); }
//$$         finally { dds$internalUpdate = false; }
//$$         return true;
//$$     }
//$$
//$$     @Inject(method = "updateViewDistance(I)V", at = @At("TAIL"))
//$$     private void dds$nativeThresholdChanged(int threshold, CallbackInfo ci) {
//$$         if (dds$internalUpdate) return;
//$$         dds$baseViewDistance = threshold;
//$$         ((FakePlayerLoadingGraphAccess) dds$owner).dds$refreshAllSources();
//$$     }
//$$
//$$     @Override
//$$     public void dds$refreshSource(long chunk, int sourceLevel) {
//$$         ((ChunkTracker) (Object) this).update(chunk, sourceLevel, false);
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceLegacyPlayerTicketTracker")
public abstract class PlayerTicketTrackerLegacyLoadingMixin {}
//#endif
