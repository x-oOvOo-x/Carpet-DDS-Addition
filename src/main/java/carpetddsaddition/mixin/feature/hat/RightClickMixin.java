/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.hat;

import carpetddsaddition.feature.hat.Hat;
import carpetddsaddition.feature.hat.compat.HatRightClickCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
//#if MC < 11600
import net.minecraft.world.entity.player.Player;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Equip only after vanilla passes; QCA and item-use success are never replaced.
 * 仅在原版 PASS 后佩戴，不覆盖 QCA 与有效物品使用。
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class RightClickMixin {
    @Unique private long dds$lastHatAttempt = Long.MIN_VALUE;

    @Inject(method = "useItem", at = @At("RETURN"), cancellable = true)
    private void dds$equipHatAfterPass(
            //#if MC < 11600
            Player player,
            //#else
            //$$ ServerPlayer player,
            //#endif
            Level level, ItemStack stack, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() != InteractionResult.PASS || hand != InteractionHand.MAIN_HAND) return;
        //#if MC < 11600
        if (!(player instanceof ServerPlayer)) return;
        ServerPlayer serverPlayer = (ServerPlayer) player;
        //#else
        //$$ ServerPlayer serverPlayer = player;
        //#endif
        if (!HatRightClickCompat.eligible(serverPlayer)) return;
        if (!HatRightClickCompat.targetsAir(serverPlayer, level)) return;

        // Debounce repeated requests, not a claim of exact physical key release.
        // 抑制连续请求，不假设能够识别物理按键释放。
        long now = level.getGameTime();
        long previous = dds$lastHatAttempt;
        if (previous != Long.MIN_VALUE && now >= previous && now - previous < 10L) return;
        dds$lastHatAttempt = now;
        if (Hat.equipOne(serverPlayer) != 0) cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
