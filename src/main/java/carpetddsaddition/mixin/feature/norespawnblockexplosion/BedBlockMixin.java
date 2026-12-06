/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.norespawnblockexplosion;

import carpetddsaddition.feature.norespawnblockexplosion.NoRespawnBlockExplosion;
import carpetddsaddition.feature.explosionnoblockdamage.ExplosionNoBlockDamage;
import carpetddsaddition.feature.explosionnoblockdamage.ExplosionNoBlockDamage.Type;
import carpetddsaddition.feature.norespawnblockexplosion.compat.NoRespawnBlockExplosionInteraction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
//#if MC < 12005
import net.minecraft.world.InteractionHand;
//#endif
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
// Prevents disallowed bed explosions without changing ordinary bed use.
// 阻止不允许的床爆炸，保留正常使用。

@Mixin(BedBlock.class)
public abstract class BedBlockMixin {
    //#if MC >= 260300
    //$$ @Inject(method = "destroyOnUse", at = @At("HEAD"), cancellable = true)
    //$$ private void carpetDDSAddition$preventBedExplosion26x(BlockState state, Level level, BlockPos pos,
    //$$         Player player, CallbackInfoReturnable<InteractionResult> cir) {
    //$$     carpetDDSAddition$tryPreventExplosion(level, player, cir);
    //$$ }
    //#elseif MC >= 12005
    //$$ @Inject(
    //$$         method = "useWithoutItem",
    //$$         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z", ordinal = 0),
    //$$         cancellable = true
    //$$ )
    //$$ private void carpetDDSAddition$preventBedExplosion(BlockState state, Level level, BlockPos pos, Player player,
    //$$         BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
    //$$     carpetDDSAddition$tryPreventExplosion(level, player, cir);
    //$$ }
    //#elseif MC >= 11502
    @Inject(
            method = "use",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z", ordinal = 0),
            cancellable = true
    )
    private void carpetDDSAddition$preventBedExplosionLegacy(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        carpetDDSAddition$tryPreventExplosion(level, player, cir);
    }
    //#else
    //$$ @Inject(
    //$$         method = "use",
    //$$         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z", ordinal = 0),
    //$$         cancellable = true
    //$$ )
    //$$ private void carpetDDSAddition$preventBedExplosion1144(BlockState state, Level level, BlockPos pos, Player player,
    //$$         InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<Boolean> cir) {
    //$$     if (NoRespawnBlockExplosion.enabled()) {
    //$$         NoRespawnBlockExplosionInteraction.blocked(level, player);
    //$$         cir.setReturnValue(true);
    //$$     }
    //$$ }
    //#endif


    // Scope vanilla bed interaction to classify null-entity explosions.
    // 仅在原版床交互期间标记爆炸来源。
    //#if MC >= 260300
    //$$ @WrapMethod(method = "destroyOnUse")
    //$$ private InteractionResult carpetDDSAddition$protectBedExplosion26x(BlockState state, Level level, BlockPos pos,
    //$$         Player player, Operation<InteractionResult> original) {
    //$$     return ExplosionNoBlockDamage.withBlockSource(Type.BED, () -> original.call(state, level, pos, player));
    //$$ }
    //#elseif MC >= 12005
    //$$ @WrapMethod(method = "useWithoutItem")
    //$$ private InteractionResult carpetDDSAddition$protectBedExplosionModern(BlockState state, Level level, BlockPos pos,
    //$$         Player player, BlockHitResult hitResult, Operation<InteractionResult> original) {
    //$$     return ExplosionNoBlockDamage.withBlockSource(Type.BED,
    //$$             () -> original.call(state, level, pos, player, hitResult));
    //$$ }
    //#elseif MC >= 11502
    @WrapMethod(method = "use")
    private InteractionResult carpetDDSAddition$protectBedExplosionLegacy(BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult, Operation<InteractionResult> original) {
        return ExplosionNoBlockDamage.withBlockSource(Type.BED,
                () -> original.call(state, level, pos, player, hand, hitResult));
    }
    //#else
    //$$ // 1.14.4's BedBlock.use returns boolean; preserve its exact descriptor.
    //$$ // 1.14.4 的床交互返回布尔值，包装方法必须与原始签名一致。
    //$$ @WrapMethod(method = "use")
    //$$ private boolean carpetDDSAddition$protectBedExplosion1144(BlockState state, Level level, BlockPos pos,
    //$$         Player player, InteractionHand hand, BlockHitResult hitResult, Operation<Boolean> original) {
    //$$     return ExplosionNoBlockDamage.withBlockSource(Type.BED,
    //$$             () -> original.call(state, level, pos, player, hand, hitResult));
    //$$ }
    //#endif

    private static void carpetDDSAddition$tryPreventExplosion(Level level, Player player,
            CallbackInfoReturnable<InteractionResult> cir) {
        if (NoRespawnBlockExplosion.enabled())
            cir.setReturnValue(NoRespawnBlockExplosionInteraction.blocked(level, player));
    }
}
