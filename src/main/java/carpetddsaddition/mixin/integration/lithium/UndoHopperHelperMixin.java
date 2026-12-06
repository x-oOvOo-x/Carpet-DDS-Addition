/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.integration.lithium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.compat.UndoContainerCompat;
//$$ import net.minecraft.core.Direction;
//$$ import net.minecraft.world.Container;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Desc;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//$$
//$$ @Pseudo
//$$ @Mixin(targets = "net.caffeinemc.mods.lithium.common.hopper.HopperHelper", remap = false)
//$$ public abstract class UndoHopperHelperMixin {
//$$     // Class literals in @Desc remain remappable when Lithium's helper name is not.
//$$     // @Desc 中的类字面量可随 MC 映射变化，而 Lithium 方法名保持不变。
//$$     @Inject(target = @Desc(value = "tryMoveSingleItem", args = {Container.class, ItemStack.class, Direction.class},
//$$             ret = boolean.class), at = @At("HEAD"), remap = false)
//$$     private static void dds$beforeOptimizedInsertion(Container destination, ItemStack stack, Direction direction,
//$$                                                       CallbackInfoReturnable<Boolean> cir) {
//$$         UndoContainerCompat.captureBefore(destination);
//$$     }
//$$     @Inject(target = @Desc(value = "tryMoveSingleItem", args = {Container.class, ItemStack.class, Direction.class},
//$$             ret = boolean.class), at = @At("RETURN"), remap = false)
//$$     private static void dds$afterOptimizedInsertion(Container destination, ItemStack stack, Direction direction,
//$$                                                      CallbackInfoReturnable<Boolean> cir) {
//$$         if (cir.getReturnValue()) UndoContainerCompat.captureAfter(destination);
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.LithiumUndoHopperHelperTarget")
public abstract class UndoHopperHelperMixin {}
//#endif
