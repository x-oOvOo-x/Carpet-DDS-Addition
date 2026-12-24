/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.bettertotemofundying;

import carpetddsaddition.feature.bettertotemofundying.BetterTotemOfUndying;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Offer a detached candidate to the vanilla hand check. No actual inventory
 * slot is changed until the vanilla check succeeds. Unlike the original PR,
 * this does not temporarily replace the player's real offhand.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique private BetterTotemOfUndying.PendingUse dds$pendingTotem;
    @Unique private ItemStack dds$handTotem;
    @Unique private int dds$handTotemCount;

    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"))
    private void dds$resetTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        dds$pendingTotem = null;
        Object entity = this;
        dds$handTotem = entity instanceof ServerPlayer
                ? BetterTotemOfUndying.handTotemBeforeUse((ServerPlayer) entity) : ItemStack.EMPTY;
        dds$handTotemCount = dds$handTotem.getCount();
    }

    @WrapOperation(method = "checkTotemDeathProtection",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"),
            require = 1)
    private ItemStack dds$offerStoredTotem(LivingEntity entity, InteractionHand hand, Operation<ItemStack> original) {
        ItemStack held = original.call(entity, hand);
        if (hand != InteractionHand.OFF_HAND || !(entity instanceof ServerPlayer)
                || dds$pendingTotem != null || !BetterTotemOfUndying.enabled()) return held;
        BetterTotemOfUndying.PendingUse pending = BetterTotemOfUndying.prepare((ServerPlayer) entity);
        if (pending == null) return held;
        dds$pendingTotem = pending;
        return pending.preview();
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void dds$finishTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        BetterTotemOfUndying.PendingUse pending = dds$pendingTotem;
        ItemStack handTotem = dds$handTotem;
        int before = dds$handTotemCount;
        dds$pendingTotem = null;
        dds$handTotem = null;
        dds$handTotemCount = 0;
        Object entity = this;
        if (Boolean.TRUE.equals(cir.getReturnValue()) && entity instanceof ServerPlayer)
            BetterTotemOfUndying.finish((ServerPlayer) entity, pending, handTotem, before);
    }
}
