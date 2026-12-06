/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.compat.UndoScheduledTickCompat;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoManager;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoEventTrace;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoOriginAccess;
//$$ import net.minecraft.world.ticks.LevelChunkTicks;
//$$ import net.minecraft.world.ticks.ScheduledTick;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.ModifyVariable;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import java.util.function.BiConsumer;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12109
//$$ // Attaches undo origins after scheduled ticks enter a chunk queue.
//$$ // 计划刻进入区块队列时关联撤销来源。
//$$ @Mixin(LevelChunkTicks.class)
//$$ public abstract class LevelChunkTicksMixin<T> {
//$$     // Restore uses a native queue checkpoint, never events synthesized by callbacks.
//$$     // 恢复使用原版队列后像，不接受恢复回调额外产生的事件。
//$$     @Inject(method = "schedule(Lnet/minecraft/world/ticks/ScheduledTick;)V", at = @At("HEAD"), cancellable = true)
//$$     private void dds$blockSyntheticRestoreTick(ScheduledTick<T> tick, CallbackInfo ci) {
//$$         UndoScheduledTickCompat.traceRequest(tick, this);
//$$         if (UndoManager.isRestoring()) ci.cancel();
//$$     }
//$$
//$$     @Inject(method = "scheduleUnchecked(Lnet/minecraft/world/ticks/ScheduledTick;)V", at = @At("HEAD"), cancellable = true)
//$$     private void dds$attachUndoOriginVanilla(ScheduledTick<T> tick, CallbackInfo ci) {
//$$         if (UndoManager.isRestoring()) { ci.cancel(); return; }
//$$         UndoScheduledTickCompat.attachOrigin(tick, this);
//$$     }
//$$
//$$     @ModifyVariable(method = "setOnTickAdded(Ljava/util/function/BiConsumer;)V", at = @At("HEAD"), argsOnly = true)
//$$     private BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> dds$wrapOnTickAdded(
//$$             BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> consumer) {
//$$         if (consumer == null) return null;
//$$         return (container, tick) -> {
//$$             UndoScheduledTickCompat.attachOrigin(tick, this);
//$$             consumer.accept(container, tick);
//$$             if (UndoEventTrace.enabled()) UndoEventTrace.tickAccepted(tick,
//$$                     ((UndoOriginAccess) (Object) tick).dds$getUndoOriginId(),
//$$                     tick.pos(), tick.type(), tick.triggerTick());
//$$         };
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoLevelChunkTicksTarget")
public abstract class LevelChunkTicksMixin {}
//#endif
