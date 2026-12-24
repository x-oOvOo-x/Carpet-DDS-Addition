/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12105 && MC <= 260401
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingTrackerAccess;
//$$ import net.minecraft.server.level.ChunkTracker;
//$$ import net.minecraft.server.level.DistanceManager;
//$$ import it.unimi.dsi.fastutil.longs.Long2IntMap;
//#if MC < 260400
//$$ import it.unimi.dsi.fastutil.longs.LongSet;
//#endif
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
 * Bind ONLY Vanilla's private PlayerTicketTracker. The natural-spawn tracker
 * shares its parent but never receives this interface or source offset.
 */
//#if MC >= 12105 && MC <= 260401
//$$ @Mixin(targets = "net.minecraft.server.level.DistanceManager$PlayerTicketTracker")
//$$ public abstract class PlayerTicketTrackerLoadingMixin implements FakePlayerLoadingTrackerAccess {
//#if MC >= 12105 && MC <= 12111
//$$     @Unique private DistanceManager dds$owner;
//#else
//$$     @Shadow(remap = false) @Final private DistanceManager this$0;
//#endif
//$$     @Shadow private int viewDistance;
//$$     @Shadow @Final private Long2IntMap queueLevels;
//#if MC >= 260400
//$$     @Shadow @Final private Long2IntMap toUpdateFromLevel;
//#else
//$$     @Shadow @Final private LongSet toUpdate;
//#endif
//$$     @Shadow public abstract void updateViewDistance(int distance);
//$$     @Unique private int dds$baseViewDistance;
//$$     @Unique private boolean dds$internalUpdate;
//$$ //
//$$     @Override
//$$     public int dds$viewThreshold() { return viewDistance; }
//$$ //
//$$     @Override
//$$     public int dds$baseViewThreshold() { return dds$baseViewDistance; }
//$$ //
//$$     @Override
//$$     public int dds$queueLevel(long chunk) { return queueLevels.get(chunk); }
//$$ //
//$$     @Override
//#if MC >= 260400
//$$     public boolean dds$hasPendingUpdate(long chunk) { return toUpdateFromLevel.containsKey(chunk); }
//#else
//$$     public boolean dds$hasPendingUpdate(long chunk) { return toUpdate.contains(chunk); }
//#endif
//$$ //
//$$     @Override
//$$     public boolean dds$setEffectiveThreshold(int threshold) {
//$$         if (viewDistance == threshold) return false;
//$$         dds$internalUpdate = true;
//$$         try { updateViewDistance(threshold); }
//$$         finally { dds$internalUpdate = false; }
//$$         return true;
//$$     }
//$$ //
//$$     @Inject(method = "<init>", at = @At("TAIL"))
//#if MC >= 12105 && MC <= 12111
//$$     private void dds$attach(DistanceManager owner, int maxDistance, CallbackInfo ci) {
//$$         dds$owner = owner;
//#else
//$$     private void dds$attach(CallbackInfo ci) {
//#endif
//$$         dds$baseViewDistance = viewDistance;
//#if MC >= 12105 && MC <= 12111
//$$         ((FakePlayerLoadingGraphAccess) dds$owner).dds$bindLoadingTracker(this);
//#else
//$$         ((FakePlayerLoadingGraphAccess) this$0).dds$bindLoadingTracker(this);
//#endif
//$$     }
//$$ //
//$$     @Inject(method = "updateViewDistance(I)V", at = @At("TAIL"))
//$$     private void dds$nativeThresholdChanged(int threshold, CallbackInfo ci) {
//$$         if (dds$internalUpdate) return;
//$$         dds$baseViewDistance = threshold;
//#if MC >= 12105 && MC <= 12111
//$$         ((FakePlayerLoadingGraphAccess) dds$owner).dds$refreshAllSources();
//#else
//$$         ((FakePlayerLoadingGraphAccess) this$0).dds$refreshAllSources();
//#endif
//$$     }
//$$ //
//$$     @Override
//$$     public void dds$refreshSource(long chunk, int sourceLevel) {
//$$         ((ChunkTracker) (Object) this).update(chunk, sourceLevel, false);
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistancePlayerTicketTracker")
public abstract class PlayerTicketTrackerLoadingMixin {}
//#endif
