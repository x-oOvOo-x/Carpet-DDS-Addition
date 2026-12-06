/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.compat.UndoContext;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoEventTrace;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoManager;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoMutationRecorder;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.util.RandomSource;
//$$ import net.minecraft.world.level.block.DispenserBlock;
//$$ import net.minecraft.world.level.block.entity.DispenserBlockEntity;
//$$ import net.minecraft.world.level.block.state.BlockState;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/**
 * DispenserBlock.tick is inherited by DropperBlock. Capture inventory before
 * dispenseFrom mutates it; BlockEntity.setChanged() runs too late to do that.
 */
//#if MC >= 12109
//$$ @Mixin(DispenserBlock.class)
//$$ public abstract class DispenserBlockMixin {
//$$     @Inject(method = "tick", at = @At("HEAD"))
//$$     private void dds$captureInventoryBeforeDispense(BlockState state, ServerLevel level, BlockPos pos,
//$$                                                     RandomSource random, CallbackInfo ci) {
//$$         if (UndoEventTrace.canRecord()) UndoEventTrace.record("dispenser.tick",
//$$                 "pos=" + pos + " record="
//$$                         + (UndoContext.current() == null ? 0L : UndoContext.current().id()));
//$$         if (UndoContext.current() == null || UndoManager.isRestoring()) return;
//$$         if (level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenser && !dispenser.isEmpty())
//$$             UndoMutationRecorder.recordBlockBefore(level, pos);
//$$     }
//$$
//$$     @Inject(method = "tick", at = @At("RETURN"))
//$$     private void dds$captureInventoryAfterDispense(BlockState state, ServerLevel level, BlockPos pos,
//$$                                                    RandomSource random, CallbackInfo ci) {
//$$         if (UndoContext.current() == null || UndoManager.isRestoring()) return;
//$$         UndoMutationRecorder.recordBlockAfter(level, pos);
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoDispenserBlockTarget")
public abstract class DispenserBlockMixin {}
//#endif
