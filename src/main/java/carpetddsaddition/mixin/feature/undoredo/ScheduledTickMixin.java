/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.compat.UndoOriginAccess;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoScheduledTickAccess;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoScheduledTickCausality;
//$$ import net.minecraft.world.ticks.ScheduledTick;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Unique;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12109
//$$ // Stores undo provenance and pause baselines on scheduled ticks.
//$$ // 在计划刻中保存撤销来源与暂停基线。
//$$ @Mixin(ScheduledTick.class)
//$$ public abstract class ScheduledTickMixin implements UndoOriginAccess, UndoScheduledTickAccess {
//$$     @Unique private long dds$undoOriginId;
//$$     @Unique private long dds$undoPauseBaseline;
//$$     @Unique private UndoScheduledTickCausality.Trace dds$undoCausalTrace;
//$$     @Override public long dds$getUndoOriginId() { return dds$undoOriginId; }
//$$     @Override public void dds$setUndoOriginId(long recordId) { dds$undoOriginId = recordId; }
//$$     @Override public long dds$getUndoPauseBaseline() { return dds$undoPauseBaseline; }
//$$     @Override public void dds$setUndoPauseBaseline(long pauseTicks) { dds$undoPauseBaseline = pauseTicks; }
//$$     @Override public UndoScheduledTickCausality.Trace dds$getUndoCausalTrace() { return dds$undoCausalTrace; }
//$$     @Override public void dds$setUndoCausalTrace(UndoScheduledTickCausality.Trace trace) { dds$undoCausalTrace = trace; }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoScheduledTickTarget")
public abstract class ScheduledTickMixin {}
//#endif

