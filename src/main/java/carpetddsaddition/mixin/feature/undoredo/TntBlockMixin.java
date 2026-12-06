/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.compat.UndoEventTrace;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoRestoreTntGuard;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.world.level.Level;
//$$ import net.minecraft.world.level.block.Block;
//$$ import net.minecraft.world.level.block.TntBlock;
//$$ import net.minecraft.world.level.block.state.BlockState;
//$$ import net.minecraft.world.level.redstone.Orientation;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12109
//$$ @Mixin(TntBlock.class)
//$$ public abstract class TntBlockMixin {
//$$     @Inject(method = "neighborChanged", at = @At("HEAD"), cancellable = true)
//$$     private void dds$preserveSnapshotTntDuringRestore(BlockState state, Level level, BlockPos pos,
//$$                                                       Block neighbor, Orientation orientation,
//$$                                                       boolean movedByPiston, CallbackInfo ci) {
//$$         if (!UndoRestoreTntGuard.shouldSuppress(level, pos)) return;
//$$         if (UndoEventTrace.enabled()) UndoEventTrace.tntRestore("tnt.restore.neighbor.suppressed",
//$$                 "dim=" + level.dimension().location() + " pos=" + pos
//$$                         + " restoreNeighborSource=" + UndoEventTrace.neighborSource());
//$$         ci.cancel();
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoTntBlockTarget")
public abstract class TntBlockMixin {}
//#endif
