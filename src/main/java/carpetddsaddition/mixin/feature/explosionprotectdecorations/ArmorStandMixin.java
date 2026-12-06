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
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorStand.class)
public abstract class ArmorStandMixin {
    //#if MC >= 12102
    //$$ // Armor stands override ignoreExplosion independently of attached decorations.
    //$$ // 盔甲架独立重写爆炸免疫判断，需单独拦截。
    //$$ @Inject(method = "ignoreExplosion", at = @At("HEAD"), cancellable = true)
    //$$ private void carpetDDSAddition$ignoreArmorStandExplosion(Explosion explosion, CallbackInfoReturnable<Boolean> cir) {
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
