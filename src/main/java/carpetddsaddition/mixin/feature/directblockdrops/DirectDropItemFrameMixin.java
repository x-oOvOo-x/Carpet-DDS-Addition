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
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Covers frame destruction and removal of the displayed item, including glow frames.
 * 覆盖普通与荧光展示框的框体破坏及展示物打落。
 */
@Mixin(ItemFrame.class)
public abstract class DirectDropItemFrameMixin {
    //#if MC >= 12102
    //$$ @WrapMethod(method = "hurtServer")
    //$$ private boolean dds$collectDirectFrameDamage(ServerLevel level, DamageSource source,
    //$$                                             float amount, Operation<Boolean> original) {
    //$$     try (DirectDropContext.Scope ignored = DirectDropEntityDamage.enter(source)) {
    //$$         return original.call(level, source, amount);
    //$$     }
    //$$ }
    //#else
    @WrapMethod(method = "hurt")
    private boolean dds$collectDirectFrameDamage(DamageSource source, float amount,
                                                  Operation<Boolean> original) {
        try (DirectDropContext.Scope ignored = DirectDropEntityDamage.enter(source)) {
            return original.call(source, amount);
        }
    }
    //#endif
}
