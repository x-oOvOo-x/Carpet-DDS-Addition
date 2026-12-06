/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.directblockdrops;

import carpetddsaddition.feature.directblockdrops.DirectDropContext;
import carpetddsaddition.feature.directblockdrops.DirectDropEntityDamage;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//#if MC >= 12102
//$$ import net.minecraft.server.level.ServerLevel;
//#endif
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.decoration.Painting;
//#if MC >= 12100
//$$ import net.minecraft.world.entity.decoration.BlockAttachedEntity;
//#else
import net.minecraft.world.entity.decoration.HangingEntity;
//#endif
import org.spongepowered.asm.mixin.Mixin;

/**
 * Scopes painting damage without attributing unrelated attached entities.
 * 只对画的直接伤害建立掉落作用域，不扩展至其他悬挂实体。
 */
//#if MC >= 12100
//$$ @Mixin(BlockAttachedEntity.class)
//#else
@Mixin(HangingEntity.class)
//#endif
public abstract class DirectDropHangingEntityMixin {
    //#if MC >= 12102
    //$$ @WrapMethod(method = "hurtServer")
    //$$ private boolean dds$collectDirectPaintingDamage(ServerLevel level, DamageSource source,
    //$$                                                float amount, Operation<Boolean> original) {
    //$$     if (!((Object) this instanceof Painting))
    //$$         return original.call(level, source, amount);
    //$$     try (DirectDropContext.Scope ignored = DirectDropEntityDamage.enter(source)) {
    //$$         return original.call(level, source, amount);
    //$$     }
    //$$ }
    //#else
    @WrapMethod(method = "hurt")
    private boolean dds$collectDirectPaintingDamage(DamageSource source, float amount,
                                                     Operation<Boolean> original) {
        if (!((Object) this instanceof Painting))
            return original.call(source, amount);
        try (DirectDropContext.Scope ignored = DirectDropEntityDamage.enter(source)) {
            return original.call(source, amount);
        }
    }
    //#endif
}
