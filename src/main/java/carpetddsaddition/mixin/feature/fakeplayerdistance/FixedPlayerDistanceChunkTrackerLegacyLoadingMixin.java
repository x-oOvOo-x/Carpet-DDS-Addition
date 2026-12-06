/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12104 && MC < 12105
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphLevels;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingTrackerAccess;
//$$ import it.unimi.dsi.fastutil.longs.Long2ByteMap;
//$$ import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import net.minecraft.server.level.DistanceManager;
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
 * Legacy source-level override applies only to PlayerTicketTracker.
 * The natural-spawn tracker shares this superclass but is never modified.
 * 旧版只修改 PlayerTicketTracker；共享父类的自然生成跟踪器保持原样。
 */
//#if MC >= 12104 && MC < 12105
//$$ @Mixin(targets = "net.minecraft.server.level.DistanceManager$FixedPlayerDistanceChunkTracker")
//$$ public abstract class FixedPlayerDistanceChunkTrackerLegacyLoadingMixin
//$$         implements FakePlayerLoadingGraphLevels {
//$$     @Shadow @Final protected Long2ByteMap chunks;
//$$    @Unique private DistanceManager dds$owner;
//$$
//$$     @Inject(method = "<init>", at = @At("TAIL"))
//$$     private void dds$bindOwner(DistanceManager owner, int maxDistance, CallbackInfo ci) {
//$$         dds$owner = owner;
//$$     }
//$$
//$$     @Override public int dds$graphLevel(long chunk) { return chunks.get(chunk) & 0xff; }
//$$
//$$     @ModifyReturnValue(method = "getLevelFromSource(J)I", at = @At("RETURN"))
//$$     private int dds$playerOnlySourceLevel(int original, long chunk) {
//$$         if (!((Object) this instanceof FakePlayerLoadingTrackerAccess)) return original;
//$$         if (!FakePlayerDistanceFailSafe.controlEnabled()
//$$                 && !FakePlayerDistanceFailSafe.isFaulted()) return original;
//$$         try {
//$$             FakePlayerLoadingGraphAccess graph = (FakePlayerLoadingGraphAccess) dds$owner;
//$$             if (!FakePlayerDistanceFailSafe.controlEnabled()) return graph.dds$vanillaSourceLevel(chunk);
//$$             return graph.dds$sourceLevel(chunk);
//$$         } catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("legacy-loading-source-hook", error);
//$$             try {
//$$                 return ((FakePlayerLoadingGraphAccess) dds$owner).dds$vanillaSourceLevel(chunk);
//$$             } catch (RuntimeException fallbackError) {
//$$                 error.addSuppressed(fallbackError);
//$$                 return original;
//$$             }
//$$         }
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceLegacyFixedPlayerTracker")
public abstract class FixedPlayerDistanceChunkTrackerLegacyLoadingMixin {}
//#endif
