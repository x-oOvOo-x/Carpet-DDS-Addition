/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12105 && MC <= 260300
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphLevels;
//$$ import it.unimi.dsi.fastutil.longs.Long2ByteMap;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingTrackerAccess;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//$$ import net.minecraft.server.level.DistanceManager;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.Unique;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import org.spongepowered.asm.mixin.injection.At;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/**
 * Source-level override for the Vanilla player-loading tracker ONLY.
 * Natural spawning also extends FixedPlayerDistanceChunkTracker and must
 * always retain its unmodified Vanilla source levels.
 */
//#if MC >= 12105 && MC <= 260300
//$$ @Mixin(targets = "net.minecraft.server.level.DistanceManager$FixedPlayerDistanceChunkTracker")
//$$ public abstract class FixedPlayerDistanceChunkTrackerLoadingMixin implements FakePlayerLoadingGraphLevels {
//#if MC >= 12105 && MC <= 12111
//$$     @Unique private DistanceManager dds$owner;
//#else
//$$     @Shadow(remap = false) @Final private DistanceManager this$0;
//#endif
//$$     @Shadow @Final protected Long2ByteMap chunks;
//$$ //
//#if MC >= 12105 && MC <= 12111
//$$     // 1.21.11 does not expose the captured-outer synthetic field to Mixin.
//$$     // Bind from the actual constructor parameter instead of shadowing this$0.
//$$     @Inject(method = "<init>", at = @At("TAIL"))
//$$     private void dds$bindOwner(DistanceManager owner, int maxDistance, CallbackInfo ci) {
//$$         dds$owner = owner;
//$$     }
//#endif
//$$
//$$     @Override
//$$     public int dds$graphLevel(long chunk) {
//$$         return chunks.get(chunk) & 0xff;
//$$     }
//$$ //
//$$     @Unique
//$$     private FakePlayerLoadingGraphAccess dds$loadingGraph() {
//#if MC >= 12105 && MC <= 12111
//$$         return (FakePlayerLoadingGraphAccess) dds$owner;
//#else
//$$         return (FakePlayerLoadingGraphAccess) this$0;
//#endif
//$$     }
//$$ //
//$$     @ModifyReturnValue(method = "getLevelFromSource(J)I", at = @At("RETURN"))
//$$     private int dds$playerOnlySourceLevel(int original, long chunk) {
//$$         if (!((Object) this instanceof FakePlayerLoadingTrackerAccess)) return original;
//$$         try {
//$$             if (!FakePlayerDistanceFailSafe.controlEnabled()
//$$                     && !FakePlayerDistanceFailSafe.isFaulted()) return original;
//$$             FakePlayerLoadingGraphAccess graph = dds$loadingGraph();
//$$             if (!FakePlayerDistanceFailSafe.controlEnabled()) return graph.dds$vanillaSourceLevel(chunk);
//$$             return graph.dds$sourceLevel(chunk);
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("loading-source-hook", error);
//$$             try {
//$$                 return dds$loadingGraph().dds$vanillaSourceLevel(chunk);
//$$             } catch (RuntimeException fallbackError) {
//$$                 error.addSuppressed(fallbackError);
//$$                 return original;
//$$             }
//$$         }
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceFixedPlayerTracker")
public abstract class FixedPlayerDistanceChunkTrackerLoadingMixin {}
//#endif
