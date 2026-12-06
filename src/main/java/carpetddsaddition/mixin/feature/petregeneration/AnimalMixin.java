/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.petregeneration;

import carpetddsaddition.feature.petregeneration.PetRegeneration;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs eligible pet regeneration after animal AI ticks.
 * 动物 AI 刻结束后处理符合条件的宠物回血。
 */
@Mixin(Animal.class)
public abstract class AnimalMixin {
    @Inject(method = "aiStep", at = @At("TAIL"))
    private void carpetDDSAddition$petRegeneration(CallbackInfo ci) { PetRegeneration.tick(this); }
}
