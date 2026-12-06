/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$
//$$ import carpetddsaddition.feature.undoredo.compat.UndoQueueAccess;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoQueueCheckpoint;
//$$ import net.minecraft.world.level.ChunkPos;
//$$ import it.unimi.dsi.fastutil.longs.Long2LongMap;
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
//$$ import net.minecraft.world.ticks.LevelChunkTicks;
//$$ import net.minecraft.world.ticks.LevelTicks;
//$$ import net.minecraft.world.ticks.ScheduledTick;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.Unique;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import java.util.List;
//$$ import java.util.Queue;
//$$ import java.util.Set;
//$$
//$$ @Mixin(LevelTicks.class)
//$$ public abstract class LevelTicksQueueAccessor<T> implements UndoQueueAccess<T> {
//$$     @Shadow @Final private Long2ObjectMap<LevelChunkTicks<T>> allContainers;
//$$     @Shadow @Final private Long2LongMap nextTickForContainer;
//$$     @Shadow @Final private Queue<LevelChunkTicks<T>> containersToTick;
//$$     @Shadow @Final private Queue<ScheduledTick<T>> toRunThisTick;
//$$     @Shadow @Final private List<ScheduledTick<T>> alreadyRunThisTick;
//$$     @Shadow @Final private Set<ScheduledTick<?>> toRunThisTickSet;
//$$     @Unique private boolean dds$undoTicking;
//$$
//$$     @Inject(method = "removeContainer(Lnet/minecraft/world/level/ChunkPos;)V", at = @At("HEAD"))
//$$     private void dds$invalidateUnloadedQueue(ChunkPos pos, CallbackInfo ci) {
    //#if MC >= 260000
    //$$         long key = pos.pack();
    //#else
    //$$         long key = pos.toLong();
    //#endif
//$$         UndoQueueCheckpoint.onContainerRemoved(this, key);
//$$     }
//$$
//$$     @Inject(method = "tick(JILjava/util/function/BiConsumer;)V", at = @At("HEAD"))
//$$     private void dds$beginQueueDispatch(CallbackInfo ci) { dds$undoTicking = true; }
//$$
//$$     @Inject(method = "tick(JILjava/util/function/BiConsumer;)V", at = @At("RETURN"))
//$$     private void dds$endQueueDispatch(CallbackInfo ci) { dds$undoTicking = false; }
//$$
//$$     @Override public Long2ObjectMap<LevelChunkTicks<T>> dds$undoContainers() { return allContainers; }
//$$     @Override public Long2LongMap dds$undoNextTicks() { return nextTickForContainer; }
//$$     @Override public boolean dds$undoQueueIdle() {
//$$         return !dds$undoTicking && containersToTick.isEmpty() && toRunThisTick.isEmpty()
//$$                 && alreadyRunThisTick.isEmpty() && toRunThisTickSet.isEmpty();
//$$     }
//$$ }
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoLevelTicksQueueAccessorTarget")
public abstract class LevelTicksQueueAccessor {}
//#endif
