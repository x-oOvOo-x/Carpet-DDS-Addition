/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.easymining;

import carpetddsaddition.feature.easymining.EasyMining;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
//#if MC >= 11600
//$$ import net.minecraft.world.level.block.state.BlockBehaviour;
//#else
import net.minecraft.world.level.block.Block;
//#endif
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//#if MC >= 11600
//$$ @Mixin(BlockBehaviour.class)
//#else
@Mixin(Block.class)
//#endif
public abstract class BlockHardnessMixin {
    // Only replace the hardness operand, not the block state's global hardness.
    // 仅替换挖掘公式的硬度参数，不修改方块全局硬度。
    @ModifyExpressionValue(
            method = "getDestroyProgress",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float carpetDDSAddition$easyMining(float hardness, BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return EasyMining.adjustHardness(state, player.getMainHandItem(), hardness);
    }
}
