/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12105
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistance;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceTrackingAccess;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//$$ import net.minecraft.server.level.ChunkMap;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.injection.At;
//#if MC >= 12105 && MC <= 260300
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/**
 * 26.x: replaces only a Carpet fake's Vanilla per-player tracked view
 * distance. When the rule is off or the profile inherits the server value,
 * retain the original return value, including Vanilla client/view clamps.
 */
//#if MC >= 12105
//$$ @Mixin(ChunkMap.class)
//$$ public abstract class ChunkMapMixin implements FakePlayerDistanceTrackingAccess {
//$$     @Shadow private int serverViewDistance;
//$$     @Shadow protected abstract void updateChunkTracking(ServerPlayer player);
//$$ //
//$$     @ModifyReturnValue(method = "getPlayerViewDistance(Lnet/minecraft/server/level/ServerPlayer;)I",
//$$             at = @At("RETURN"))
//$$     private int dds$fakePlayerLoading(int vanilla, ServerPlayer player) {
//$$         if (!FakePlayerDistanceFailSafe.controlEnabled()
//$$                 || !(player instanceof EntityPlayerMPFake)) return vanilla;
//$$         try {
//$$             FakePlayerDistance.ensureLoaded(FakePlayerDistanceCompat.serverOf(player));
//$$             FakePlayerDistanceProfile profile = FakePlayerDistance.profile(player.getUUID());
//$$             if (!profile.hasLoadingOverride()) return vanilla;
//$$             return Math.max(FakePlayerDistanceProfile.MIN_DISTANCE,
//$$                     Math.min(profile.loadingDistance(), serverViewDistance));
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("tracking-view", error);
//$$             return vanilla;
//$$         }
//$$     }
//$$ //
//$$     @Override
//$$     public void dds$refreshTrackedDistance(ServerPlayer player) { updateChunkTracking(player); }
//$$ //
//$$     @Override
//$$     public int dds$nativeServerViewDistance() { return serverViewDistance; }
//$$ //
//#if MC >= 12105 && MC <= 260300
//$$     /**
//$$      * PlayerList view can change while the native ticket baseline stays
//$$      * unchanged (e.g. 12 -> 6 while its baseline remains 5).
//$$      * Reconcile the fake-expanded graph after Vanilla updates the world's
//$$      * actual view distance and player tracking.
//$$      */
//$$     @Inject(method = "setServerViewDistance(I)V", at = @At("TAIL"))
//$$     private void dds$refreshLoadingAfterServerViewChange(int newViewDistance, CallbackInfo ci) {
//$$         ((FakePlayerLoadingGraphAccess) ((ChunkMap) (Object) this)
//$$                 .getDistanceManager()).dds$refreshAllSources();
//$$     }
//#endif
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceChunkMap")
public abstract class ChunkMapMixin {}
//#endif
