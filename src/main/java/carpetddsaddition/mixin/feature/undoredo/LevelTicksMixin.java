/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$ import carpetddsaddition.platform.minecraft.tick.DdsExecutingScheduledTick;
//$$ import carpetddsaddition.feature.directblockdrops.DirectDropScheduledTickOwner;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoAsyncFreeze;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoEventTrace;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoAsyncOrigin;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoOriginAccess;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoScheduledTickAccess;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoScope;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoSourceDiagnostics;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.world.ticks.LevelTicks;
//$$ import net.minecraft.world.ticks.ScheduledTick;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Redirect;
//$$ import java.util.List;
//$$ import java.util.function.BiConsumer;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12109
//$$ // Propagates scheduled-tick provenance and frozen-work handling.
//$$ // 传递计划刻因果来源并处理冻结任务。
//$$ @Mixin(LevelTicks.class)
//$$ public abstract class LevelTicksMixin<T> {
//$$     @Shadow @Final private List<ScheduledTick<T>> alreadyRunThisTick;
//$$
//$$     @Redirect(method = "runCollectedTicks(Ljava/util/function/BiConsumer;)V",
//$$             at = @At(value = "INVOKE", target = "Ljava/util/function/BiConsumer;accept(Ljava/lang/Object;Ljava/lang/Object;)V"))
//$$     @SuppressWarnings("unchecked")
//$$     private void dds$runWithUndoOrigin(BiConsumer<BlockPos, T> output, Object pos, Object type) {
//$$         if (alreadyRunThisTick.isEmpty()) {
//$$             output.accept((BlockPos) pos, (T) type);
//$$             return;
//$$         }
//$$         ScheduledTick<T> tick = alreadyRunThisTick.get(alreadyRunThisTick.size() - 1);
//$$         try (DdsExecutingScheduledTick.Scope tickScope = DdsExecutingScheduledTick.enter(tick)) {
//$$         long recordId = ((UndoOriginAccess) (Object) tick).dds$getUndoOriginId();
//$$         if (UndoSourceDiagnostics.near(tick.pos().getX(), tick.pos().getY(), tick.pos().getZ()))
//$$             UndoSourceDiagnostics.record("dispatch tick=" + System.identityHashCode(tick)
//$$                     + " pos=" + tick.pos() + " type=" + tick.type() + " record=" + recordId
//$$                     + " registered=" + UndoAsyncOrigin.isRegistered(recordId));
//$$         if (UndoEventTrace.canRecord()) UndoEventTrace.record("tick.dispatch",
//$$                 "record=" + recordId + " pos=" + tick.pos() + " type=" + tick.type()
//$$                         + " due=" + tick.triggerTick() + " priority=" + tick.priority()
//$$                         + " order=" + tick.subTickOrder());
//$$         if (recordId == 0L) {
//$$             output.accept((BlockPos) pos, (T) type);
//$$             return;
//$$         }
//$$         if (UndoAsyncOrigin.shouldSuppressAsyncOrigin(recordId)) {
//$$             if (UndoEventTrace.canRecord()) UndoEventTrace.record("tick.suppress",
//$$                     "record=" + recordId + " pos=" + tick.pos() + " frozen=" + UndoAsyncFreeze.isFrozen(recordId));
//$$             if (UndoAsyncFreeze.isFrozen(recordId)) {
//$$                 LevelTicks<T> scheduler = (LevelTicks<T>) (Object) this;
//$$                 UndoAsyncFreeze.park(recordId,
//$$                         () -> dds$rescheduleWithPauseCompensation(scheduler, tick, recordId));
//$$                 if (UndoEventTrace.canRecord()) UndoEventTrace.record("tick.park", "record=" + recordId + " pos=" + tick.pos());
//$$             }
//$$             return;
//$$         }
//$$         if (dds$rescheduleWithPauseCompensation((LevelTicks<T>) (Object) this, tick, recordId)) return;
//$$         try (UndoScope ignored = UndoAsyncOrigin.enterRecord(recordId)) {
//$$             output.accept((BlockPos) pos, (T) type);
//$$         }
//$$         }
//$$     }
//$$
//$$     private boolean dds$rescheduleWithPauseCompensation(LevelTicks<T> scheduler, ScheduledTick<T> tick,
//$$                                                         long recordId) {
//$$         if (recordId == 0L) return false;
//$$         UndoScheduledTickAccess timing = (UndoScheduledTickAccess) (Object) tick;
//$$         long accumulatedPause = UndoAsyncFreeze.pauseTicks(recordId);
//$$         long shift = accumulatedPause - timing.dds$getUndoPauseBaseline();
//$$         if (shift <= 0L) return false;
//$$         ScheduledTick<T> shifted = new ScheduledTick<>(tick.type(), tick.pos(), tick.triggerTick() + shift,
//$$                 tick.priority(), tick.subTickOrder());
//$$         ((UndoOriginAccess) (Object) shifted).dds$setUndoOriginId(recordId);
//$$         ((UndoScheduledTickAccess) (Object) shifted).dds$setUndoPauseBaseline(accumulatedPause);
//$$         ((UndoScheduledTickAccess) (Object) shifted).dds$setUndoCausalTrace(timing.dds$getUndoCausalTrace());
//$$         DirectDropScheduledTickOwner.copy(tick, shifted);
//$$         scheduler.schedule(shifted);
//$$         if (UndoEventTrace.enabled()) UndoEventTrace.async("tick.reschedule",
//$$                 "record=" + recordId + " pos=" + tick.pos() + " type=" + tick.type()
//$$                         + " shift=" + shift + " oldDue=" + tick.triggerTick()
//$$                         + " newDue=" + shifted.triggerTick());
//$$         return true;
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoLevelTicksTarget")
public abstract class LevelTicksMixin {}
//#endif

