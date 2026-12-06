/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.explosionprotectdecorations;

import carpetddsaddition.feature.explosionprotectdecorations.ExplosionProtectDecorations;
//#if MC >= 12102
//$$ import net.minecraft.server.level.ServerLevel;
//#endif
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
//#if MC >= 12102
//$$ import net.minecraft.world.level.Explosion;
//#endif
//#if MC >= 12100
//$$ import net.minecraft.world.entity.decoration.BlockAttachedEntity;
//#else
import net.minecraft.world.entity.decoration.HangingEntity;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//#if MC >= 12100
//$$ @Mixin(BlockAttachedEntity.class)
//#else
@Mixin(HangingEntity.class)
//#endif
public abstract class HangingEntityMixin {
    //#if MC >= 12102
    //$$ /**
    //$$  * On 1.21.2+, explosion processing can continue after hurtServer.
    //$$  * Ignore the full direct interaction; support loss remains vanilla.
    //$$  * 在 1.21.2+ 跳过直接爆炸处理，失去支撑仍按原版处理。
    //$$  */
    //$$ @Inject(method = "ignoreExplosion", at = @At("HEAD"), cancellable = true)
    //$$ private void carpetDDSAddition$ignoreDecorationExplosion(Explosion explosion, CallbackInfoReturnable<Boolean> cir) {
    //$$     if (ExplosionProtectDecorations.shouldIgnoreExplosion((Entity) (Object) this)) cir.setReturnValue(true);
    //$$ }
    //#endif
    //#if MC >= 12102
    //$$ @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    //$$ private void carpetDDSAddition$protectDecoration(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    //$$     if (ExplosionProtectDecorations.shouldIgnoreDamage((Entity) (Object) this, source)) cir.setReturnValue(false);
    //$$ }
    //#else
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void carpetDDSAddition$protectDecoration(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (ExplosionProtectDecorations.shouldIgnoreDamage((Entity) (Object) this, source)) cir.setReturnValue(false);
    }
    //#endif
}
