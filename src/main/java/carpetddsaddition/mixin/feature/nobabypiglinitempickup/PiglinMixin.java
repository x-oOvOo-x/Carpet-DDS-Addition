/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  DDS and contributors
 *
 * Carpet DDS Addition is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Carpet DDS Addition is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Carpet DDS Addition.  If not, see <https://www.gnu.org/licenses/>.
 */

package carpetddsaddition.mixin.feature.nobabypiglinitempickup;

import carpetddsaddition.feature.nobabypiglinitempickup.NoBabyPiglinItemPickup;
//#if MC >= 11601
//$$ import net.minecraft.world.entity.monster.piglin.Piglin;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//#if MC >= 11601
//$$ // Prevents baby piglin pickups when configured.
//$$ // 按规则阻止幼年猪灵拾取物品。
//$$ @Mixin(Piglin.class)
//#else
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.monster.piglin.Piglin")
//#endif
public abstract class PiglinMixin {
    @Shadow public abstract boolean isBaby();

    @Inject(
            method = "wantsToPickUp",
            at = @At("HEAD"),
            cancellable = true
    )
    private void carpetDDSAddition$noBabyPiglinItemPickup(CallbackInfoReturnable<Boolean> cir) {
        if (NoBabyPiglinItemPickup.enabled() && isBaby()) cir.setReturnValue(false);
    }
}